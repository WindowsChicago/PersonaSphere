// ============================================
// 主题系统 — 全局状态管理
// ============================================
import { reactive, watch } from 'vue'

const STORAGE_KEY = 'app-theme'

// 预设主题色
export const PRESET_COLORS = [
  { name: '海蓝', value: '#1a73e8' },
  { name: '翠绿', value: '#16a34a' },
  { name: '橙黄', value: '#ea580c' },
  { name: '玫红', value: '#db2777' },
  { name: '紫罗兰', value: '#7c3aed' },
  { name: '青蓝', value: '#0891b2' },
  { name: '石墨', value: '#4b5563' }
]

// 默认配置
const defaults = {
  accentColor: '#1a73e8',
  acrylicBlur: 24,
  acrylicOpacity: 0.65,
  acrylicBgImage: '',
  colorMode: 'colorful',
  darkMode: false,
  darkModeAuto: false,
  darkModeStart: '20:00',
  darkModeEnd: '06:00'
}

function loadSettings() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) return { ...defaults, ...JSON.parse(saved) }
  } catch (e) { /* ignore */ }
  return { ...defaults }
}

export const theme = reactive(loadSettings())

// 持久化
watch(theme, (val) => {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(val))
}, { deep: true })

// ============================================
// 应用 CSS 变量到 :root
// ============================================
function applyCSSVariables() {
  const root = document.documentElement
  const isDark = theme.darkMode

  // 主题色
  root.style.setProperty('--theme-primary', theme.accentColor)
  root.style.setProperty('--theme-primary-hover', adjustBrightness(theme.accentColor, -12))

  // 侧边栏亚克力
  root.style.setProperty('--sidebar-blur', theme.acrylicBlur + 'px')
  root.style.setProperty('--sidebar-opacity', theme.acrylicOpacity)
  root.style.setProperty('--sidebar-bg-image', theme.acrylicBgImage ? `url(${theme.acrylicBgImage})` : 'none')

  // 多彩/自定义模式
  if (theme.colorMode === 'custom') {
    root.classList.add('color-mode-custom')
  } else {
    root.classList.remove('color-mode-custom')
  }

  // 深色/浅色模式
  root.style.setProperty('--bg-main', isDark ? '#1a1a2e' : '#f0f2f5')
  root.style.setProperty('--bg-card', isDark ? '#252540' : '#ffffff')
  root.style.setProperty('--bg-card-alt', isDark ? '#1e1e35' : '#f8fafc')
  root.style.setProperty('--text-primary', isDark ? '#e0e0e0' : '#1a1a1a')
  root.style.setProperty('--text-secondary', isDark ? '#aaa' : '#666')
  root.style.setProperty('--text-muted', isDark ? '#777' : '#999')
  root.style.setProperty('--border-color', isDark ? '#333' : '#e8e8e8')
  root.style.setProperty('--border-light', isDark ? '#2a2a3a' : '#e0e0e0')
  root.style.setProperty('--input-bg', isDark ? '#1a1a30' : '#fafafa')
  root.style.setProperty('--header-bg', isDark ? '#1e1e35' : '#ffffff')
  root.style.setProperty('--sidebar-bg-solid', isDark ? '#0f0f1a' : '#1a1a1a')
  root.style.setProperty('--sidebar-text', isDark ? '#ccc' : '#fff')
  root.style.setProperty('--sidebar-text-dim', isDark ? '#888' : '#aaa')
  root.style.setProperty('--sidebar-hover', isDark ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.05)')
  root.style.setProperty('--sidebar-active', isDark ? 'rgba(255,255,255,0.1)' : 'rgba(26,115,232,0.2)')

  // 深色模式 class
  if (isDark) {
    root.classList.add('dark-mode')
  } else {
    root.classList.remove('dark-mode')
  }
}

// 简易亮度调节
function adjustBrightness(hex, amount) {
  let r, g, b
  if (hex.startsWith('#')) {
    const h = hex.slice(1)
    if (h.length === 3) {
      r = parseInt(h[0] + h[0], 16)
      g = parseInt(h[1] + h[1], 16)
      b = parseInt(h[2] + h[2], 16)
    } else {
      r = parseInt(h.slice(0, 2), 16)
      g = parseInt(h.slice(2, 4), 16)
      b = parseInt(h.slice(4, 6), 16)
    }
  } else {
    return hex
  }
  r = Math.max(0, Math.min(255, r + amount))
  g = Math.max(0, Math.min(255, g + amount))
  b = Math.max(0, Math.min(255, b + amount))
  return '#' + [r, g, b].map(c => c.toString(16).padStart(2, '0')).join('')
}

// ============================================
// 深色模式自动切换
// ============================================
let autoTimer = null

function checkAutoDarkMode() {
  if (!theme.darkModeAuto) return
  const now = new Date()
  const [sh, sm] = theme.darkModeStart.split(':').map(Number)
  const [eh, em] = theme.darkModeEnd.split(':').map(Number)
  const nowMin = now.getHours() * 60 + now.getMinutes()
  const startMin = sh * 60 + sm
  const endMin = eh * 60 + em

  let shouldDark
  if (startMin <= endMin) {
    shouldDark = nowMin >= startMin && nowMin < endMin
  } else {
    // 跨午夜
    shouldDark = nowMin >= startMin || nowMin < endMin
  }
  theme.darkMode = shouldDark
}

function startAutoSwitch() {
  stopAutoSwitch()
  if (!theme.darkModeAuto) return
  checkAutoDarkMode()
  autoTimer = setInterval(checkAutoDarkMode, 30000)
}

function stopAutoSwitch() {
  if (autoTimer) {
    clearInterval(autoTimer)
    autoTimer = null
  }
}

// 监听变化并应用
watch(() => theme.accentColor, applyCSSVariables)
watch(() => theme.acrylicBlur, applyCSSVariables)
watch(() => theme.acrylicOpacity, applyCSSVariables)
watch(() => theme.acrylicBgImage, applyCSSVariables)
watch(() => theme.colorMode, applyCSSVariables)
watch(() => theme.darkMode, applyCSSVariables)
watch(() => theme.darkModeAuto, (val) => {
  if (val) startAutoSwitch()
  else { stopAutoSwitch(); theme.darkMode = false }
})

// ============================================
// 初始化
// ============================================
export function initTheme() {
  applyCSSVariables()
  if (theme.darkModeAuto) startAutoSwitch()
}

// ============================================
// 方法
// ============================================
export function setAccentColor(color) {
  theme.accentColor = color
}

export function resetTheme() {
  Object.assign(theme, defaults)
  stopAutoSwitch()
  applyCSSVariables()
}
