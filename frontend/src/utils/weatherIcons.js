// ============================================
// Metro 风格天气 SVG 图标集
// 配合 v-html 使用，width/height 用 1em 自动适配父级字号
// ============================================

// Metro 风格 SVG — 多色配色
// 主干线（云廓等）用 currentColor 继承文字色，
// 天气特征元素用主题色丰富视觉（金色=太阳，蓝色=雨，亮黄=闪电，浅蓝=雪/冰）
const METRO = {
  // ☀️ 晴 — 纯金色太阳（全部光线 + 日轮均为金色）
  sunny:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><circle cx="12" cy="12" r="5" stroke="#FFB300"/><line x1="12" y1="2" x2="12" y2="5" stroke="#FFB300"/><line x1="12" y1="19" x2="12" y2="22" stroke="#FFB300"/><line x1="4.93" y1="4.93" x2="7.05" y2="7.05" stroke="#FFB300"/><line x1="19.07" y1="19.07" x2="16.95" y2="16.95" stroke="#FFB300"/><line x1="2" y1="12" x2="5" y2="12" stroke="#FFB300"/><line x1="22" y1="12" x2="19" y2="12" stroke="#FFB300"/><line x1="4.93" y1="19.07" x2="7.05" y2="16.95" stroke="#FFB300"/><line x1="19.07" y1="4.93" x2="16.95" y2="7.05" stroke="#FFB300"/></svg>',

  // ⛅ 多云 — 金色太阳 + 灰白云层
  cloudy:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><circle cx="8.5" cy="8.5" r="3.5" stroke="#FFB300"/><line x1="8.5" y1="2.5" x2="8.5" y2="4" stroke="#FFB300"/><line x1="4.3" y1="4.3" x2="5.3" y2="5.3" stroke="#FFB300"/><line x1="2.5" y1="8.5" x2="4" y2="8.5" stroke="#FFB300"/><path d="M6 14c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 8.5 17 10 17 12"/><path d="M5 14a2 2 0 0 0 0 4h11a2 2 0 0 0 0-4h-.5"/><path d="M6 15c0-1.5.8-2.5 2-2.5.7 0 1.2.4 1.5.8.3-1.3 1.2-2.3 2.5-2.3C14 11 15 12 15 13.5" fill="currentColor" fill-opacity="0.06"/></svg>',

  // ☁️ 阴 — 纯灰云层
  overcast:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M6 13c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 7.5 17 9 17 11"/><path d="M5 13a2 2 0 0 0 0 4h11a2 2 0 0 0 0-4h-.5"/><path d="M6 14c0-1.5.8-2.5 2-2.5.7 0 1.2.4 1.5.8.3-1.3 1.2-2.3 2.5-2.3C14 10 15 11 15 12.5" fill="currentColor" fill-opacity="0.08"/></svg>',

  // 🌧️ 雨 — 蓝色雨滴
  rainy:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M6 12c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 6.5 17 8 17 10"/><path d="M5 12a2 2 0 0 0 0 4h11a2 2 0 0 0 0-4h-.5"/><line x1="8" y1="17" x2="8" y2="20" stroke="#42A5F5"/><line x1="12" y1="18" x2="12" y2="21" stroke="#42A5F5"/><line x1="16" y1="17" x2="16" y2="20" stroke="#42A5F5"/></svg>',

  // ⛈️ 雷雨 — 蓝色雨滴 + 金色闪电
  thunderstorm:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M6 12c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 6.5 17 8 17 10"/><path d="M5 12a2 2 0 0 0 0 4h11a2 2 0 0 0 0-4h-.5"/><polyline points="11 16 10 19 12 19 11 22" stroke="#FFD740"/><line x1="8" y1="17" x2="8" y2="19" stroke="#42A5F5"/><line x1="16" y1="17" x2="16" y2="19" stroke="#42A5F5"/></svg>',

  // 🌨️ 雪 — 浅蓝雪花点
  snowy:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M6 12c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 6.5 17 8 17 10"/><path d="M5 12a2 2 0 0 0 0 4h11a2 2 0 0 0 0-4h-.5"/><circle cx="8" cy="18" r=".8" fill="#81D4FA" stroke="#81D4FA"/><circle cx="12" cy="19" r=".8" fill="#81D4FA" stroke="#81D4FA"/><circle cx="16" cy="18" r=".8" fill="#81D4FA" stroke="#81D4FA"/></svg>',

  // 🌫️ 雾/霾 — 渐变透明度层次
  foggy:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><line x1="3" y1="7" x2="21" y2="7" stroke-opacity="0.4"/><line x1="3" y1="11" x2="18" y2="11" stroke-opacity="0.6"/><line x1="3" y1="15" x2="21" y2="15" stroke-opacity="0.8"/><line x1="3" y1="19" x2="16" y2="19"/></svg>',

  // 💨 风 — 动态流线
  windy:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M9.59 4.59A2 2 0 1 1 11 8H2" stroke-opacity="0.5"/><path d="M15.73 8.27A2.5 2.5 0 1 1 17.5 12H2"/><path d="M10.59 18.41A2 2 0 1 0 12 16H2" stroke-opacity="0.7"/></svg>',

  // 🌪️ 暴/沙尘 — 橙色沙点
  sandstorm:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M9.59 4.59A2 2 0 1 1 11 8H2" stroke-opacity="0.4"/><path d="M15.73 8.27A2.5 2.5 0 1 1 17.5 12H2"/><path d="M10.59 18.41A2 2 0 1 0 12 16H2" stroke-opacity="0.6"/><circle cx="5" cy="14" r=".6" fill="#FFA726" stroke="#FFA726"/><circle cx="8" cy="16.5" r=".5" fill="#FFA726" stroke="#FFA726"/><circle cx="3.5" cy="11" r=".4" fill="#FFA726" stroke="#FFA726"/><circle cx="14" cy="14" r=".4" fill="#FFA726" stroke="#FFA726"/></svg>',

  // 🧊 冰雹 — 浅蓝冰方块
  haily:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><path d="M6 12c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 6.5 17 8 17 10"/><path d="M5 12a2 2 0 0 0 0 4h11a2 2 0 0 0 0-4h-.5"/><rect x="7" y="17" width="2" height="2" fill="#81D4FA" stroke="#81D4FA"/><rect x="11" y="18" width="2" height="2" fill="#81D4FA" stroke="#81D4FA"/><rect x="15" y="17" width="2" height="2" fill="#81D4FA" stroke="#81D4FA"/></svg>',

  // 默认 — 柔和过渡
  default:
    '<svg viewBox="0 0 24 24" width="1.15em" height="1.15em" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="square"><circle cx="12" cy="12" r="5" stroke-opacity="0.5"/><path d="M6 14c0-2 1-3.5 3-3.5 1 0 1.5.5 2 1 .5-2 2-3 3.5-3C16 8.5 17 10 17 12"/></svg>'
}

/**
 * 根据天气描述获取对应图标
 * @param {string} desc 天气描述文字
 * @param {boolean} isMetro 是否为 Metro 主题（true=返回 SVG，false=返回 emoji）
 * @returns {string} SVG HTML 字符串 或 emoji 字符
 */
export function getWeatherIcon(desc, isMetro = true) {
  if (!isMetro) {
    // Liquid Glass 主题保持 emoji
    if (!desc) return '🌤️'
    if (/雷/.test(desc)) return '⛈️'
    if (/雨/.test(desc)) return '🌧️'
    if (/雪/.test(desc)) return '🌨️'
    if (/暴|沙尘|扬沙|浮尘/.test(desc)) return '🌪️'
    if (/雾|霾|烟/.test(desc)) return '🌫️'
    if (/多云/.test(desc)) return '⛅'
    if (/阴/.test(desc)) return '☁️'
    if (/晴/.test(desc)) return '☀️'
    if (/风/.test(desc)) return '💨'
    if (/冰雹/.test(desc)) return '🧊'
    return '🌤️'
  }

  // Metro 主题返回 SVG
  if (!desc) return METRO.default
  if (/雷/.test(desc)) return METRO.thunderstorm
  if (/雨/.test(desc)) return METRO.rainy
  if (/雪/.test(desc)) return METRO.snowy
  if (/暴|沙尘|扬沙|浮尘/.test(desc)) return METRO.sandstorm
  if (/雾|霾|烟/.test(desc)) return METRO.foggy
  if (/多云/.test(desc)) return METRO.cloudy
  if (/阴/.test(desc)) return METRO.overcast
  if (/晴/.test(desc)) return METRO.sunny
  if (/风/.test(desc)) return METRO.windy
  if (/冰雹/.test(desc)) return METRO.haily
  return METRO.default
}
