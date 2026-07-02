// ============================================
// 主题系统 — 全局状态管理（支持账户绑定）
// 设置按账户存储到服务端，同时保留 localStorage 作为离线缓存
// ============================================
import { reactive, watch } from 'vue'
import api from '../api'
import * as SunCalc from 'suncalc'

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

// ============================================
// 默认壁纸映射表
// ============================================
const DEFAULT_WALLPAPERS = {
  metro: {
    light: '/wallpaper/metro.jpg',
    dark: '/wallpaper/metro-dark.jpg'
  },
  liquidGlass: {
    light: {
      mobile: '/wallpaper/liquid-glass-mobile.jpg',
      desktop: '/wallpaper/liquid-glass-desktop.jpg'
    },
    dark: {
      mobile: '/wallpaper/liquid-glass-mobile-dark.jpg',
      desktop: '/wallpaper/liquid-glass-desktop-dark.jpg'
    }
  }
}

// 默认配置
const defaults = {
  accentColor: '#1a73e8',
  acrylicBlur: 24,
  acrylicOpacity: 0.65,
  acrylicBgImage: '',
  colorMode: 'custom',
  themeMode: 'metro',       // 'metro' | 'liquidGlass'
  darkMode: false,
  darkModeAuto: false,
  darkModeAutoMode: 'time',     // 'time' | 'sunrise' | 'system'
  darkModeStart: '20:00',
  darkModeEnd: '06:00',
  darkModeLat: 39.9042,         // 默认北京纬度
  darkModeLng: 116.4074,        // 默认北京经度
  wallpaper: '',            // 自定义壁纸 URL（用户上传的）
  wallpaperMode: 'default', // 'default' | 'custom'
  liquidGlassBlurLevel: 'auto',  // 'auto' | 'high' | 'medium' | 'low'
  hapticFeedback: true      // 触控振动反馈（仅手机端有效）
}

function loadSettings() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) {
      const parsed = JSON.parse(saved)
      // 向后兼容：旧版有 wallpaper 但无 wallpaperMode 时，自动设为 custom
      if (parsed.wallpaper && !parsed.wallpaperMode) {
        parsed.wallpaperMode = 'custom'
      }
      return { ...defaults, ...parsed }
    }
  } catch (e) { /* ignore */ }
  return { ...defaults }
}

export const theme = reactive(loadSettings())

// 设备类型（非持久化，运行时动态检测）
theme.isMobile = window.innerWidth < 768
theme.isUltraSmall = window.innerWidth <= 480

// 持久化本地 + 服务端同步（排除运行时字段）
let _syncTimer = null
const SYNC_DEBOUNCE = 800 // 800ms 防抖

function _persistLocal() {
  const { isMobile, isUltraSmall, _weatherCities, _weatherActiveIdx, ...toSave } = theme
  localStorage.setItem(STORAGE_KEY, JSON.stringify(toSave))
}

function _syncToServer() {
  const userId = theme._userId
  if (!userId || theme._loadingSettings) return
  clearTimeout(_syncTimer)
  _syncTimer = setTimeout(() => {
    const settings = _buildSettingsPayload()
    api.saveUserSettings(userId, JSON.stringify(settings)).catch(() => {
      // 静默失败，localStorage 已有缓存
    })
  }, SYNC_DEBOUNCE)
}

function _buildSettingsPayload() {
  const { isMobile, isUltraSmall, _userId, _weatherCities, _weatherActiveIdx, ...themePart } = theme
  // 从 localStorage 读取小组件布局（桌面和移动端均独立保存）
  let widgetsData = []
  try {
    const saved = localStorage.getItem('app-dashboard-widgets')
    if (saved) widgetsData = JSON.parse(saved)
  } catch (e) { /* ignore */ }
  return {
    theme: themePart,
    weather: {
      savedCities: _weatherCities || [],
      activeCityIndex: _weatherActiveIdx != null ? _weatherActiveIdx : -1
    },
    widgets: widgetsData
  }
}

watch(theme, () => {
  _persistLocal()
  _syncToServer()
}, { deep: true })

// 小组件布局变更时同步到服务端（widgets.js 通过事件通知）
window.addEventListener('widgets-changed', () => {
  _syncToServer()
})

// ============================================
// 获取当前有效壁纸 URL
// ============================================
export function getEffectiveWallpaper() {
  // 用户自定义壁纸优先
  if (theme.wallpaperMode === 'custom' && theme.wallpaper) {
    return theme.wallpaper
  }
  // 默认壁纸：根据主题、深色模式、设备类型选择
  const isMobile = theme.isMobile
  const isDark = theme.darkMode
  const isLiquid = theme.themeMode === 'liquidGlass'

  if (isLiquid) {
    const device = isMobile ? 'mobile' : 'desktop'
    const mode = isDark ? 'dark' : 'light'
    return DEFAULT_WALLPAPERS.liquidGlass[mode][device]
  } else {
    return isDark ? DEFAULT_WALLPAPERS.metro.dark : DEFAULT_WALLPAPERS.metro.light
  }
}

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
  // 全局玻璃模糊缩放系数：acrylicBlur / 24（24=中性点，scale=1.0）
  root.style.setProperty('--glass-blur-scale', (theme.acrylicBlur / 24).toFixed(3))
  // 全局玻璃透明度缩放系数：acrylicOpacity / 0.65（0.65=中性点，scale=1.0）
  root.style.setProperty('--glass-opacity-scale', (theme.acrylicOpacity / 0.65).toFixed(3))
  // 亚克力背景图：使用有效壁纸
  const effWallpaper = getEffectiveWallpaper()
  root.style.setProperty('--sidebar-bg-image', isLiquid ? `url(${effWallpaper})` : 'none')

  // 多彩/自定义模式（仅 Metro 主题下生效）
  if (!isLiquid && theme.colorMode === 'custom') {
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
  // 液态玻璃采用底部栏同款配色：纯黑/纯白高对比
  root.style.setProperty('--text-primary', isDark ? '#fff' : (isLiquid ? '#000' : '#1a1a1a'))
  root.style.setProperty('--text-secondary', isDark ? '#ccc' : (isLiquid ? '#1a1a1a' : '#666'))
  root.style.setProperty('--text-muted', isDark ? '#999' : (isLiquid ? '#555' : '#999'))
  root.style.setProperty('--border-color', isDark ? '#3a3a3a' : '#e8e8e8')
  root.style.setProperty('--border-light', isDark ? '#333333' : '#e0e0e0')
  root.style.setProperty('--input-bg', isDark ? '#1e1e1e' : '#fafafa')

  // 侧边栏配色
  if (!isLiquid && theme.colorMode === 'custom') {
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

  // 全局壁纸：默认壁纸始终生效，若用户设置了自定义壁纸则优先使用
  root.style.setProperty('--wallpaper-url', `url(${effWallpaper})`)
  root.classList.add('has-wallpaper')

  // 液态玻璃模糊等级 class（仅在液态玻璃主题下生效）
  const blurClasses = ['lg-blur-high', 'lg-blur-medium', 'lg-blur-low']
  blurClasses.forEach(c => root.classList.remove(c))
  if (isLiquid) {
    let effectiveBlur = theme.liquidGlassBlurLevel
    if (effectiveBlur === 'auto') {
      // 自动模式：根据屏幕尺寸选择
      if (theme.isUltraSmall) effectiveBlur = 'low'
      else if (theme.isMobile) effectiveBlur = 'medium'
      else effectiveBlur = 'high'
    }
    root.classList.add('lg-blur-' + effectiveBlur)

    // ── 移动端卡片玻璃特效分级变量 ──
    // High：完整液态玻璃（当前效果） | Medium：轻度模糊 | Low：纯半透明无模糊
    const isDarkMode = isDark
    if (effectiveBlur === 'high') {
      root.style.setProperty('--card-backdrop', `blur(calc(20px * var(--glass-blur-scale)))`)
      root.style.setProperty('--card-bg', isDarkMode ? 'rgba(255,255,255,0.04)' : `rgba(255,255,255,calc(0.48 * var(--glass-opacity-scale)))`)
      root.style.setProperty('--card-border', isDarkMode ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.35)')
      root.style.setProperty('--card-shadow', '0 1px 3px rgba(0,0,0,0.03)')
      root.style.setProperty('--btn-backdrop', `blur(calc(12px * var(--glass-blur-scale)))`)
      root.style.setProperty('--btn-bg', isDarkMode ? 'rgba(255,255,255,0.06)' : `rgba(255,255,255,calc(0.35 * var(--glass-opacity-scale)))`)
      root.style.setProperty('--btn-border', isDarkMode ? 'rgba(255,255,255,0.08)' : 'rgba(255,255,255,0.45)')
      root.style.setProperty('--btn-shadow', isDarkMode ? '0 1px 2px rgba(0,0,0,0.15)' : '0 1px 2px rgba(0,0,0,0.04)')
      root.style.setProperty('--card-radius', '16px')
      root.style.setProperty('--container-shadow', isDarkMode ? '0 4px 20px rgba(0,0,0,0.3)' : '0 4px 20px rgba(0,0,0,0.06)')
    } else if (effectiveBlur === 'medium') {
      root.style.setProperty('--card-backdrop', 'blur(4px)')
      root.style.setProperty('--card-bg', isDarkMode ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.52)')
      root.style.setProperty('--card-border', isDarkMode ? 'rgba(255,255,255,0.08)' : 'rgba(255,255,255,0.22)')
      root.style.setProperty('--card-shadow', '0 1px 2px rgba(0,0,0,0.03)')
      root.style.setProperty('--btn-backdrop', 'none')
      root.style.setProperty('--btn-bg', isDarkMode ? 'rgba(255,255,255,0.08)' : 'rgba(255,255,255,0.48)')
      root.style.setProperty('--btn-border', isDarkMode ? 'rgba(255,255,255,0.1)' : 'rgba(255,255,255,0.28)')
      root.style.setProperty('--btn-shadow', 'none')
      root.style.setProperty('--card-radius', '12px')
      root.style.setProperty('--container-shadow', isDarkMode ? '0 2px 10px rgba(0,0,0,0.25)' : '0 2px 10px rgba(0,0,0,0.04)')
    } else {
      // low — 零模糊半透明玻璃（rgba 开销极小，仅移除 backdrop-filter）
      root.style.setProperty('--card-backdrop', 'none')
      root.style.setProperty('--card-bg', isDarkMode ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.68)')
      root.style.setProperty('--card-border', isDarkMode ? 'rgba(255,255,255,0.08)' : 'rgba(255,255,255,0.3)')
      root.style.setProperty('--card-shadow', 'none')
      root.style.setProperty('--btn-backdrop', 'none')
      root.style.setProperty('--btn-bg', isDarkMode ? 'rgba(255,255,255,0.05)' : 'rgba(255,255,255,0.42)')
      root.style.setProperty('--btn-border', isDarkMode ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.28)')
      root.style.setProperty('--btn-shadow', 'none')
      root.style.setProperty('--card-radius', '10px')
      root.style.setProperty('--container-shadow', 'none')
    }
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
// 日出日落计算
// ============================================

/**
 * 获取当天日出和日落时间（本地时区）
 * @returns {{ sunrise: Date|null, sunset: Date|null, solarNoon: Date|null }}
 */
export function getSunTimes(lat, lng) {
  const now = new Date()
  const times = SunCalc.getTimes(now, lat, lng)
  return {
    sunrise: times.sunrise,
    sunset: times.sunset,
    solarNoon: times.solarNoon
  }
}

/** 根据太阳时间判断当前是否为夜间 */
function isNightBySun(lat, lng) {
  const { sunrise, sunset } = getSunTimes(lat, lng)
  if (!sunrise || !sunset) return false
  const now = Date.now()
  // 夜间 = 当前时间在日落之后 或 在日出之前
  return now >= sunset.getTime() || now < sunrise.getTime()
}

/** 格式化 Date 为 HH:MM 字符串 */
function formatTime(date) {
  if (!date) return '--:--'
  const h = String(date.getHours()).padStart(2, '0')
  const m = String(date.getMinutes()).padStart(2, '0')
  return `${h}:${m}`
}

// ============================================
// 深色模式自动切换
// ============================================
let autoTimer = null
let _systemMediaQuery = null

/** 根据操作系统 prefers-color-scheme 判断当前是否为深色 */
function isSystemDark() {
  try {
    return window.matchMedia('(prefers-color-scheme: dark)').matches
  } catch (e) {
    return false
  }
}

function checkAutoDarkMode() {
  if (!theme.darkModeAuto) return

  if (theme.darkModeAutoMode === 'sunrise') {
    // 日出日落模式
    theme.darkMode = isNightBySun(theme.darkModeLat, theme.darkModeLng)
    return
  }

  if (theme.darkModeAutoMode === 'system') {
    // 跟随系统模式
    theme.darkMode = isSystemDark()
    return
  }

  // 自定义时间模式（原逻辑）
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

/**
 * 获取日出日落模式的显示信息
 * @returns {{ sunriseStr: string, sunsetStr: string, isNight: boolean }}
 */
export function getSunriseInfo() {
  const { sunrise, sunset } = getSunTimes(theme.darkModeLat, theme.darkModeLng)
  return {
    sunriseStr: formatTime(sunrise),
    sunsetStr: formatTime(sunset),
    isNight: isNightBySun(theme.darkModeLat, theme.darkModeLng)
  }
}

/**
 * 使用浏览器定位自动获取坐标
 * @returns {Promise<{lat: number, lng: number}>}
 */
export function autoDetectLocation() {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('浏览器不支持地理定位'))
      return
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        resolve({ lat: pos.coords.latitude, lng: pos.coords.longitude })
      },
      (err) => {
        reject(new Error('定位失败: ' + err.message))
      },
      { enableHighAccuracy: false, timeout: 10000 }
    )
  })
}

function startAutoSwitch() {
  stopAutoSwitch()
  if (!theme.darkModeAuto) return

  // 跟随系统模式：添加 matchMedia 监听，OS 切换时即时响应
  if (theme.darkModeAutoMode === 'system') {
    try {
      _systemMediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
      const handler = () => { checkAutoDarkMode() }
      _systemMediaQuery.addEventListener('change', handler)
      _systemMediaQuery._handler = handler
    } catch (e) { /* ignore */ }
  }

  checkAutoDarkMode()
  autoTimer = setInterval(checkAutoDarkMode, 30000)
}

function stopAutoSwitch() {
  if (autoTimer) {
    clearInterval(autoTimer)
    autoTimer = null
  }
  // 清理 matchMedia 监听
  if (_systemMediaQuery) {
    if (_systemMediaQuery._handler) {
      _systemMediaQuery.removeEventListener('change', _systemMediaQuery._handler)
    }
    _systemMediaQuery = null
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
watch(() => theme.wallpaperMode, applyCSSVariables)
watch(() => theme.liquidGlassBlurLevel, applyCSSVariables)
watch(() => theme.isMobile, applyCSSVariables)
watch(() => theme.isUltraSmall, applyCSSVariables)
watch(() => theme.darkModeAuto, (val) => {
  if (val) startAutoSwitch()
  else { stopAutoSwitch(); theme.darkMode = false }
})
watch(() => theme.darkModeAutoMode, () => {
  if (theme.darkModeAuto) startAutoSwitch()
})
watch(() => theme.darkModeLat, () => {
  if (theme.darkModeAuto && theme.darkModeAutoMode === 'sunrise') startAutoSwitch()
})
watch(() => theme.darkModeLng, () => {
  if (theme.darkModeAuto && theme.darkModeAutoMode === 'sunrise') startAutoSwitch()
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

// ============================================
// 账户绑定：从服务端加载 / 保存用户设置
// ============================================

/** 非响应式内部字段（不会触发 watch） */
theme._userId = null
theme._weatherCities = []
theme._weatherActiveIdx = -1
theme._weatherVersion = 0   // 版本号：组件 watch 此值即可感知天气设置变更
theme._loadingSettings = false

/**
 * 登录后调用：从服务端拉取当前账户的设置并应用
 * @param {string} userId 当前登录用户ID
 */
export async function loadUserSettings(userId) {
  if (!userId) return
  theme._loadingSettings = true
  theme._userId = userId

  try {
    const res = await api.getUserSettings(userId)
    // api 拦截器已解包 response.data，res 直接是 { code, data: { userId, settings } }
    if (res.code === 200 && res.data && res.data.settings) {
      const serverSettings = JSON.parse(res.data.settings)
      if (serverSettings) {
        // 应用主题设置：有则加载，无则恢复默认（防止新用户继承上一个用户的主题）
        if (serverSettings.theme) {
          Object.assign(theme, defaults, serverSettings.theme)
        } else {
          Object.assign(theme, defaults)
        }
        // 加载天气设置
        if (serverSettings.weather) {
          theme._weatherCities = serverSettings.weather.savedCities || []
          theme._weatherActiveIdx = serverSettings.weather.activeCityIndex != null
            ? serverSettings.weather.activeCityIndex : -1
          theme._weatherVersion++  // 通知组件天气设置已变更
        }
        // 恢复小组件布局（桌面和移动端数据均在其中）
        if (serverSettings.widgets && Array.isArray(serverSettings.widgets) && serverSettings.widgets.length > 0) {
          try {
            localStorage.setItem('app-dashboard-widgets', JSON.stringify(serverSettings.widgets))
          } catch (e) { /* ignore */ }
        } else {
          // 服务端无小组件数据：清除旧缓存，恢复默认布局
          try { localStorage.removeItem('app-dashboard-widgets') } catch (e) { /* ignore */ }
        }
        applyCSSVariables()
        if (theme.darkModeAuto) startAutoSwitch()
        _persistLocal()
        theme._loadingSettings = false
        return
      }
    }
    // 服务端无设置数据（新用户）：重置为默认主题并同步到服务端
    Object.assign(theme, defaults)
    _persistLocal()
    // 清除旧小组件缓存，恢复默认布局
    try { localStorage.removeItem('app-dashboard-widgets') } catch (e) { /* ignore */ }
    applyCSSVariables()
  } catch (e) {
    console.warn('加载用户设置失败，使用本地缓存:', e)
  }
  theme._loadingSettings = false
  _syncToServer()
}

/**
 * 获取天气设置（非响应式，由 Weather.vue 调用）
 */
export function getWeatherSettings() {
  return {
    savedCities: theme._weatherCities || [],
    activeCityIndex: theme._weatherActiveIdx != null ? theme._weatherActiveIdx : -1
  }
}

/**
 * 保存天气设置（Weather.vue 调用后自动同步到服务端）
 */
export function saveWeatherSettings(cities, activeIndex) {
  theme._weatherCities = cities
  theme._weatherActiveIdx = activeIndex
  theme._weatherVersion++
  _syncToServer()
}

/**
 * 退出登录时：清除账户绑定，恢复默认主题
 */
export function clearUserTheme() {
  theme._userId = null
  theme._weatherCities = []
  theme._weatherActiveIdx = -1
  theme._weatherVersion++
  // 清除小组件布局缓存，防止切换账号后残留上一个用户的布局
  try { localStorage.removeItem('app-dashboard-widgets') } catch (e) { /* ignore */ }
}

/**
 * 供 widgets.js 调用：widget 布局变更后同步到服务端
 */
export function syncUserSettingsNow() {
  _syncToServer()
}
