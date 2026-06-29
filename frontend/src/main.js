import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import metroIcons from './utils/metroIcons'
import { initTheme, theme } from './store/theme'
import { hapticLight } from './utils/haptic'
import longpress from './directives/longpress'
import './assets/global.css'

const app = createApp(App)
app.use(router)

// 注册全局长按指令
app.directive('longpress', longpress)

// 初始化主题系统
initTheme()

// ─── 移动端触摸反馈：给 .clickable-row 添加 touch-pressed 类 ───
// CSS :active 在 <tr> 上触发不可靠，改用 JS 事件委托确保触摸可见
document.addEventListener('touchstart', (e) => {
  const row = e.target.closest('tr.clickable-row')
  if (row) row.classList.add('touch-pressed')
}, { passive: true })

document.addEventListener('touchend', (e) => {
  const row = e.target.closest('tr.clickable-row')
  if (row) row.classList.remove('touch-pressed')
}, { passive: true })

document.addEventListener('touchmove', (e) => {
  const row = e.target.closest('tr.clickable-row')
  if (row) row.classList.remove('touch-pressed')
}, { passive: true })

// ─── 全局触控反馈：按钮点击轻振动 ───
// 对移动端 .btn、.mc-btn、.header-tool-btn 等可点击元素提供触觉反馈
document.addEventListener('touchstart', (e) => {
  if (window.innerWidth >= 768) return // 仅移动端
  const btn = e.target.closest('.btn, .mc-btn, .header-tool-btn, .btn-fav, .bottom-tab-item, .sp-result, .city-picker-item, .weather-card')
  if (btn) hapticLight()
}, { passive: true })

// 全局 Metro 图标
app.config.globalProperties.$icons = metroIcons

// 全局默认头像（用户使用）
app.config.globalProperties.defaultAvatar =
  "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' rx='50' fill='%23e2e8f0'/%3E%3Ccircle cx='50' cy='38' r='24' fill='%2394a3b8'/%3E%3Cellipse cx='50' cy='88' rx='34' ry='20' fill='%2394a3b8'/%3E%3C/svg%3E"

// 联系人默认字母头像 —— 姓或首字母 + 彩色背景
// 多彩模式：20 色调色板；自定义模式：使用用户设定的主题色
const AVATAR_COLORS = [
  '#1a73e8', '#34a853', '#fbbc04', '#ea4335', '#7c3aed',
  '#0891b2', '#db2777', '#ea580c', '#16a34a', '#4f46e5',
  '#9333ea', '#dc2626', '#2563eb', '#c026d3', '#65a30d',
  '#0d9488', '#d946ef', '#0284c7', '#ca8a04', '#be123c'
]
function getLetterAvatar(name) {
  if (!name) name = '?'
  const first = name.trim().charAt(0)
  let color
  if (theme.themeMode !== 'liquidGlass' && theme.colorMode === 'custom') {
    color = theme.accentColor
  } else {
    const hash = name.split('').reduce((h, c) => (h * 31 + c.charCodeAt(0)) & 0x7fffffff, 0)
    color = AVATAR_COLORS[Math.abs(hash) % AVATAR_COLORS.length]
  }
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
  <rect width="100" height="100" rx="50" fill="${color}"/>
  <text x="50" y="68" font-size="42" font-family="Segoe UI, PingFang SC, Microsoft YaHei, sans-serif" font-weight="500" fill="white" text-anchor="middle">${first}</text>
</svg>`
  return 'data:image/svg+xml,' + encodeURIComponent(svg)
}
app.config.globalProperties.$contactAvatar = getLetterAvatar

app.mount('#app')
