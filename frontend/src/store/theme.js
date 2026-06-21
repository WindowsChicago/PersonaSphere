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
  themeMode: 'metro',       // 'metro' | 'liquidGlass'
  darkMode: false,
  darkModeAuto: false,
  darkModeStart: '20:00',
  darkModeEnd: '06:00',
  wallpaper: ''             // 全局壁纸 URL（空 = 无壁纸）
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
  const isLiquid = theme.themeMode === 'liquidGlass'

  // 主题色
  root.style.setProperty('--theme-primary', theme.accentColor)
  root.style.setProperty('--theme-primary-hover', adjustBrightness(theme.accentColor, -12))
  root.style.setProperty('--theme-primary-light', adjustBrightness(theme.accentColor, 40))
  root.style.setProperty('--theme-primary-glow', hexToRgba(theme.accentColor, 0.3))
  root.style.setProperty('--theme-primary-glass', hexToRgba(theme.accentColor, 0.18))
  root.style.setProperty('--theme-primary-glass-heavy', hexToRgba(theme.accentColor, 0.28))

  // 主题模式 class
  if (isLiquid) {
    root.classList.add('theme-liquid-glass')
    root.classList.remove('theme-metro')
  } else {
    root.classList.add('theme-metro')
    root.classList.remove('theme-liquid-glass')
  }

  // 侧边栏亚克力
  root.style.setProperty('--sidebar-blur', theme.acrylicBlur + 'px')
  // 亚克力背景图：仅液态玻璃随壁纸，Metro 不显示
  root.style.setProperty('--sidebar-bg-image', (isLiquid && theme.wallpaper) ? `url(${theme.wallpaper})` : 'none')

  // 多彩/自定义模式
  if (theme.colorMode === 'custom') {
    root.classList.add('color-mode-custom')
  } else {
    root.classList.remove('color-mode-custom')
  }

  // 深色/浅色模式 —— 液态玻璃模式下主背景和顶栏归零，由 CSS 玻璃样式接管
  if (isLiquid) {
    root.style.setProperty('--bg-main', 'transparent')
    root.style.setProperty('--header-bg', 'transparent')
    // 液态玻璃模式下使用半透明背景，避免不透明白块被顶栏 backdrop-filter 采样时产生合成边界
    root.style.setProperty('--bg-card-alt', isDark ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.35)')
  } else {
    root.style.setProperty('--bg-main', isDark ? '#1b1b1b' : '#f0f2f5')
    root.style.setProperty('--header-bg', isDark ? '#252525' : '#ffffff')
    root.style.setProperty('--bg-card-alt', isDark ? '#252525' : '#f8fafc')
  }
  root.style.setProperty('--bg-card', isDark ? '#2d2d2d' : '#ffffff')
  root.style.setProperty('--text-primary', isDark ? '#e8e8e8' : '#1a1a1a')
  root.style.setProperty('--text-secondary', isDark ? '#a0a0a0' : (isLiquid ? '#222' : '#666'))
  root.style.setProperty('--text-muted', isDark ? '#6e6e6e' : (isLiquid ? '#444' : '#999'))
  root.style.setProperty('--border-color', isDark ? '#3a3a3a' : '#e8e8e8')
  root.style.setProperty('--border-light', isDark ? '#333333' : '#e0e0e0')
  root.style.setProperty('--input-bg', isDark ? '#1e1e1e' : '#fafafa')

  // 侧边栏配色
  if (theme.colorMode === 'custom') {
    // 自定义颜色模式：基底使用主题色，文字/hover/分割线跟随深色/浅色
    const accentRgb = hexToRgbString(theme.accentColor)
    root.style.setProperty('--sidebar-acrylic-base', accentRgb)
    root.style.setProperty('--sidebar-bg-solid', adjustBrightness(theme.accentColor, -40))
    root.style.setProperty('--sidebar-text', isDark ? '#e0e0e0' : '#1a1a1a')
    root.style.setProperty('--sidebar-text-dim', isDark ? '#999' : '#444')
    root.style.setProperty('--sidebar-hover', isDark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.04)')
    root.style.setProperty('--sidebar-active', isDark ? 'rgba(255,255,255,0.14)' : hexToRgba(theme.accentColor, 0.12))
    root.style.setProperty('--sidebar-border', isDark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.05)')
    root.style.setProperty('--sidebar-image-opacity', isDark ? '0.12' : '0.06')
    root.style.setProperty('--sidebar-opacity', theme.acrylicOpacity)
  } else {
    // 多彩模式：Win10 1903+ 浅色/深色操作中心配色
    root.style.setProperty('--sidebar-acrylic-base', isDark ? '20, 20, 20' : '243, 243, 247')
    root.style.setProperty('--sidebar-bg-solid', isDark ? '#0c0c0c' : '#e8ecf0')
    root.style.setProperty('--sidebar-text', isDark ? '#e0e0e0' : '#1a1a1a')
    root.style.setProperty('--sidebar-text-dim', isDark ? '#999' : '#444')
    root.style.setProperty('--sidebar-hover', isDark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.04)')
    root.style.setProperty('--sidebar-active', isDark ? 'rgba(255,255,255,0.14)' : hexToRgba(theme.accentColor, 0.12))
    root.style.setProperty('--sidebar-border', isDark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.05)')
    root.style.setProperty('--sidebar-image-opacity', isDark ? '0.12' : '0.06')
    root.style.setProperty('--sidebar-opacity', theme.acrylicOpacity)
  }

  // 深色模式 class
  if (isDark) {
    root.classList.add('dark-mode')
  } else {
    root.classList.remove('dark-mode')
  }

  // 全局壁纸
  if (theme.wallpaper) {
    root.style.setProperty('--wallpaper-url', `url(${theme.wallpaper})`)
    root.classList.add('has-wallpaper')
  } else {
    root.style.setProperty('--wallpaper-url', 'none')
    root.classList.remove('has-wallpaper')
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

/** hex 颜色转 rgba */
function hexToRgba(hex, alpha) {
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
  return `rgba(${r},${g},${b},${alpha})`
}

/** hex 颜色转 "r, g, b" 字符串（用于 CSS rgba() 的逗号分隔值） */
function hexToRgbString(hex) {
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
    return '20, 20, 20'
  }
  return `${r}, ${g}, ${b}`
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
watch(() => theme.themeMode, applyCSSVariables)
watch(() => theme.darkMode, applyCSSVariables)
watch(() => theme.wallpaper, applyCSSVariables)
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
