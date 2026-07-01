// ============================================
// 首页桌面小组件 — 状态管理
// 支持布局、编辑模式、拖拽缩放、设置持久化
// ============================================
import { reactive, watch } from 'vue'

const STORAGE_KEY = 'app-dashboard-widgets'

// 所有可用的小组件类型定义
export const WIDGET_TYPES = {
  weather: {
    type: 'weather',
    title: '天气',
    icon: 'sunny',
    defaultSize: 'short',  // short | medium | long
    desktopOnly: false,
    removable: true
  },
  stats: {
    type: 'stats',
    title: '统计面板',
    icon: 'stats',
    defaultSize: 'medium',
    desktopOnly: false,
    removable: true
  },
  quickActions: {
    type: 'quickActions',
    title: '快捷操作',
    icon: 'quick',
    defaultSize: 'long',
    desktopOnly: false,
    removable: true
  },
  recentContacts: {
    type: 'recentContacts',
    title: '最近联系人',
    icon: 'contacts',
    defaultSize: 'short',
    desktopOnly: false,
    removable: true
  },
  upcomingMatters: {
    type: 'upcomingMatters',
    title: '近期事项',
    icon: 'bell',
    defaultSize: 'short',
    desktopOnly: false,
    removable: true
  },
  birthdays: {
    type: 'birthdays',
    title: '近期生日',
    icon: 'birthday',
    defaultSize: 'long',
    desktopOnly: false,
    removable: true
  },
  groupOverview: {
    type: 'groupOverview',
    title: '分组概览',
    icon: 'group',
    defaultSize: 'short',
    desktopOnly: false,
    removable: true
  },
  calendarMini: {
    type: 'calendarMini',
    title: '日历预览',
    icon: 'calendar',
    defaultSize: 'medium',
    desktopOnly: false,
    removable: true
  }
}

// 桌面端宽度等级映射 (flex-basis 百分比)
export const SIZE_MAP = {
  short: { basis: 1, maxPerRow: 4, label: '短', flexBasis: 'calc(25% - 12px)' },
  medium: { basis: 2, maxPerRow: 2, label: '中', flexBasis: 'calc(50% - 8px)' },
  long: { basis: 4, maxPerRow: 1, label: '长', flexBasis: '100%' }
}

// 手机端宽度等级映射
export const MOBILE_SIZE_MAP = {
  short: { basis: 1, maxPerRow: 2, label: '短', flexBasis: 'calc(50% - 6px)' },
  medium: { basis: 2, maxPerRow: 1, label: '中', flexBasis: '100%' },
  long: { basis: 2, maxPerRow: 1, label: '长', flexBasis: '100%' }
}

// 默认布局（与现有 Home.vue 完全一致）
const DEFAULT_WIDGETS = [
  {
    id: 'weather',
    type: 'weather',
    title: '天气',
    visible: true,
    desktop: { row: 0, widthLevel: 'short', flexBasis: null, order: 0 },
    mobile: { row: 0, widthLevel: 'long', flexBasis: null, order: 0 },
    settings: { forecastDays: 3 }
  },
  {
    id: 'stats',
    type: 'stats',
    title: '统计面板',
    visible: true,
    desktop: { row: 0, widthLevel: 'medium', flexBasis: null, order: 1 },
    mobile: { row: 1, widthLevel: 'long', flexBasis: null, order: 1 },
    settings: { visibleCapsules: ['contacts', 'favorites', 'pending', 'today', 'completed', 'blocked'], capsuleOrder: ['contacts', 'favorites', 'pending', 'today', 'completed', 'blocked'] }
  },
  {
    id: 'quickActions',
    type: 'quickActions',
    title: '快捷操作',
    visible: true,
    desktop: { row: 1, widthLevel: 'long', flexBasis: null, order: 0 },
    mobile: { row: 2, widthLevel: 'long', flexBasis: null, order: 0 },
    settings: {
      actions: [
        { id: 'contactList', label: '联系人列表', icon: 'contacts', color: '#1a73e8', router: '/ContactList' },
        { id: 'addContact', label: '添加联系人', icon: 'add', color: '#34a853', router: '/AddNewCt' },
        { id: 'matters', label: '事项提醒', icon: 'bell', color: '#fbbc04', router: '/Matter' },
        { id: 'addMatter', label: '添加事项', icon: 'addMatter', color: '#7c3aed', router: '/AddMatter' }
      ]
    }
  },
  {
    id: 'recentContacts',
    type: 'recentContacts',
    title: '最近联系人',
    visible: true,
    desktop: { row: 2, widthLevel: 'short', flexBasis: null, order: 0 },
    mobile: { row: 3, widthLevel: 'long', flexBasis: null, order: 0 },
    settings: { maxRows: 4 }
  },
  {
    id: 'upcomingMatters',
    type: 'upcomingMatters',
    title: '近期事项',
    visible: true,
    desktop: { row: 2, widthLevel: 'short', flexBasis: null, order: 1 },
    mobile: { row: 4, widthLevel: 'long', flexBasis: null, order: 0 },
    settings: { maxRows: 5, maxDays: 30 }
  },
  {
    id: 'birthdays',
    type: 'birthdays',
    title: '近期生日',
    visible: true,
    desktop: { row: 3, widthLevel: 'long', flexBasis: null, order: 0 },
    mobile: { row: 5, widthLevel: 'long', flexBasis: null, order: 0 },
    settings: { maxRows: 10, maxDays: 30 }
  }
]

function loadLayout() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) {
      const data = JSON.parse(saved)
      // 迁移：将旧的像素数字 flexBasis 转成百分比字符串
      if (Array.isArray(data)) {
        data.forEach(w => {
          ;['desktop', 'mobile'].forEach(model => {
            const fb = w[model]?.flexBasis
            if (fb != null && typeof fb === 'number') {
              // 旧版像素值 → 转为基于等级的百分比
              delete w[model].flexBasis
            }
          })
        })
      }
      return data
    }
  } catch (e) { /* ignore */ }
  return JSON.parse(JSON.stringify(DEFAULT_WIDGETS))
}

export const widgets = reactive({
  // 小组件列表
  list: loadLayout(),
  // 编辑模式
  editMode: false,
  // 是否正在拖拽
  dragging: false,
  // 是否显示添加面板
  showAddPanel: false,
  // 当前打开设置的小组件 id
  activeSettingsId: null
})

// 获取小组件的完整配置
export function getWidget(id) {
  return widgets.list.find(w => w.id === id)
}

// 获取所有可见小组件，按行分组
export function getWidgetsByRow(isMobile = false) {
  const visible = widgets.list.filter(w => w.visible)
  const rows = {}
  visible.forEach(w => {
    const rowKey = isMobile ? w.mobile.row : w.desktop.row
    if (!rows[rowKey]) rows[rowKey] = []
    rows[rowKey].push(w)
  })
  // 按行号排序
  const sorted = Object.keys(rows).sort((a, b) => a - b).map(k => rows[k])
  // 每行内按 order 排序
  sorted.forEach(row => {
    row.sort((a, b) => {
      const model = isMobile ? 'mobile' : 'desktop'
      return (a[model].order || 0) - (b[model].order || 0)
    })
  })
  return sorted
}

// 获取某行的宽度配额使用情况
export function getRowWidthUsage(row, isMobile = false) {
  const sizeMap = isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
  let used = 0
  row.forEach(w => {
    const model = isMobile ? 'mobile' : 'desktop'
    const level = w[model].widthLevel || 'short'
    used += sizeMap[level].basis || 1
  })
  return used
}

// 检查某行能否放下指定尺寸的小组件
export function canAddToRow(row, sizeWidth, isMobile = false) {
  const sizeMap = isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
  const current = getRowWidthUsage(row, isMobile)
  const need = sizeMap[sizeWidth].basis || 1
  const maxUnits = isMobile ? 2 : 4
  return current + need <= maxUnits
}

// 转换小组件尺寸
export function changeWidgetSize(id, newWidthLevel, isMobile = false) {
  const w = getWidget(id)
  if (!w || w._locked) return
  const model = isMobile ? 'mobile' : 'desktop'
  const sizeMap = isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
  const oldLevel = w[model].widthLevel
  if (oldLevel === newWidthLevel) return

  // 检查同行能否放下
  const rows = getWidgetsByRow(isMobile)
  const row = rows.find(r => r.some(item => item.id === id))
  if (!row) return

  // 暂时移除该组件后检查
  const others = row.filter(item => item.id !== id)
  const sizeMapForCalc = isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
  let used = 0
  others.forEach(item => {
    const lvl = item[model].widthLevel || 'short'
    used += sizeMapForCalc[lvl].basis || 1
  })
  const maxUnits = isMobile ? 2 : 4
  const need = sizeMapForCalc[newWidthLevel].basis || 1
  if (used + need > maxUnits) return // 放不下

  w[model].widthLevel = newWidthLevel
  w[model].flexBasis = null // 重置自定义宽度
  saveLayout()
  _reflowRows(isMobile)
}

// 设置自定义 flex-basis (无极调节，桌面/手机独立)
export function setCustomWidth(id, flexBasis, isMobile = false) {
  const w = getWidget(id)
  if (!w) return
  const model = isMobile ? 'mobile' : 'desktop'
  w[model].flexBasis = flexBasis
  // TODO: 调整同一行相邻组件宽度
  saveLayout()
  _reflowRows(isMobile)
}

// 设置自定义行高 - 设置整行高度
export function setRowHeight(rowIndex, height, isMobile = false) {
  const rows = getWidgetsByRow(isMobile)
  const model = isMobile ? 'mobile' : 'desktop'
  const row = rows[rowIndex]
  if (!row) return
  const hasCalendar = row.some(w => w.type === 'calendarMini')
  const minH = hasCalendar ? 280 : 100
  row.forEach(w => {
    w[model].rowHeight = Math.max(minH, height)
  })
  saveLayout()
}

// 获取行的最大高度
export function getRowHeight(row, isMobile = false, defaultHeight = 240) {
  if (!row || row.length === 0) return defaultHeight
  const model = isMobile ? 'mobile' : 'desktop'
  const heights = row.map(w => w[model]?.rowHeight).filter(h => h != null)
  return heights.length > 0 ? Math.max(...heights) : defaultHeight
}

// 获取某组件在行内所占的近似百分比宽度
function _widgetPct(w, model, isMobile) {
  const fb = w[model]?.flexBasis
  if (fb != null) {
    if (typeof fb === 'string') {
      const m = fb.match(/calc\(([\d.]+)%/)
      if (m) return parseFloat(m[1])
    }
    // 数字 flexBasis（旧版像素值）：保守估计为 100%，触发重排
    return 100
  }
  const level = w[model]?.widthLevel || 'short'
  if (isMobile) {
    if (level === 'long' || level === 'medium') return 100
    return 50 // short
  }
  if (level === 'long') return 100
  if (level === 'medium') return 50
  return 25 // short
}

// 检测每行宽度是否超限，超限则将最尾部部件移至下一行
function _reflowRows(isMobile) {
  const model = isMobile ? 'mobile' : 'desktop'
  let changed = false
  let maxRow = widgets.list.reduce((m, x) => Math.max(m, x[model]?.row ?? 0), 0)

  // 反复扫描：每行总 pct > 100 时把最后一个移到新行，直至全部合规
  for (let pass = 0; pass < 50; pass++) {
    let overflowFound = false
    const rows = {}
    widgets.list.filter(x => x.visible).forEach(w => {
      const r = w[model]?.row ?? 0
      if (!rows[r]) rows[r] = []
      rows[r].push(w)
    })
    const rowKeys = Object.keys(rows).map(Number).sort((a, b) => a - b)

    for (const ri of rowKeys) {
      const row = rows[ri]
      let total = 0
      row.forEach(w => { total += _widgetPct(w, model, isMobile) })
      // 总百分比 > 100 时尾部组件换行
      if (total > 100) {
        // 把最后一个移出
        const last = row[row.length - 1]
        maxRow++
        last[model].row = maxRow
        last[model].order = 0
        overflowFound = true
        changed = true
        break // 跳出 for 循环，重新扫描
      }
    }
    if (!overflowFound) break
  }

  if (changed) saveLayout()
}

// 移动小组件到新行和位置
export function moveWidgetToRow(id, targetRow, targetOrder, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  w[model].row = targetRow
  w[model].order = targetOrder
  saveLayout()
  _reflowRows(isMobile)
}

// 将组件宽度设为指定百分比（保留等级标识兼容性）
function _setWidgetToPct(w, model, pct, isMobile) {
  const clamped = Math.min(Math.max(pct, isMobile ? 50 : 25), 100)
  const ratio = clamped / 100

  // 接近标准等级时清除自定义宽度，直接用等级
  if (!isMobile) {
    if (clamped >= 99) { w[model].widthLevel = 'long'; w[model].flexBasis = null; return }
    if (clamped >= 45 && clamped <= 55) { w[model].widthLevel = 'medium'; w[model].flexBasis = null; return }
    if (clamped >= 20 && clamped <= 30) { w[model].widthLevel = 'short'; w[model].flexBasis = null; return }
    // 非标准宽度 → 设置精确 flexBasis
    const gap = 16
    const gapCorr = (gap * (1 - ratio)).toFixed(0)
    w[model].flexBasis = `calc(${clamped.toFixed(1)}% - ${gapCorr}px)`
    if (ratio < 0.375) w[model].widthLevel = 'short'
    else if (ratio < 0.75) w[model].widthLevel = 'medium'
    else w[model].widthLevel = 'long'
  } else {
    if (clamped >= 99) { w[model].widthLevel = 'long'; w[model].flexBasis = null; return }
    if (clamped >= 45 && clamped <= 55) { w[model].widthLevel = 'short'; w[model].flexBasis = null; return }
    const gap = 10
    const gapCorr = (gap * (1 - ratio)).toFixed(0)
    w[model].flexBasis = `calc(${clamped.toFixed(1)}% - ${gapCorr}px)`
    w[model].widthLevel = ratio < 0.75 ? 'short' : 'long'
  }
}

// 智能适配：检查卡片能否放入目标行，能则自动调整自身宽度填满剩余空间
// 返回 true=可以放入, false=空间不足拒绝移动
function _smartFitPlace(id, targetRow, isMobile) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return false

  const all = widgets.list.filter(x => x.visible)
  const rowTarget = all.filter(x => x.id !== id && x[model].row === targetRow)

  // 空行 → 直接放入，保持原始宽度
  if (rowTarget.length === 0) return true

  // 计算目标行现有卡片的总百分比宽度（支持非标准自定义宽度）
  let totalPct = 0
  rowTarget.forEach(x => { totalPct += _widgetPct(x, model, isMobile) })

  const remaining = 100 - totalPct
  const minPct = isMobile ? 50 : 25  // 最小宽度 = short 等级

  // 剩余空间连最小宽度都放不下 → 拒绝移动
  if (remaining < minPct - 0.5) return false

  // ✅ 自适应：将移动卡片的宽度设为恰好填满剩余空间
  _setWidgetToPct(w, model, remaining, isMobile)
  return true
}

// 交换两个小组件的位置（拖拽放置时调用，双向检查能否适配）
export function swapWidgets(sourceId, targetId, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const src = getWidget(sourceId)
  const tgt = getWidget(targetId)
  if (!src || !tgt) return

  const srcRow = src[model].row
  const tgtRow = tgt[model].row

  // 双向智能适配检查
  if (!_smartFitPlace(sourceId, tgtRow, isMobile)) return
  if (!_smartFitPlace(targetId, srcRow, isMobile)) return

  // 交换 row 和 order
  const srcOrder = src[model].order
  src[model].row = tgtRow
  src[model].order = tgt[model].order
  tgt[model].row = srcRow
  tgt[model].order = srcOrder
  saveLayout()
  _reflowRows(isMobile)
}

// 将小组件插入到某行的指定位置（推挤后续组件，永远不建新行，自动缩容适配）
export function insertWidgetAtRow(id, targetRow, targetOrder, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  const oldRow = w[model].row
  const oldOrder = w[model].order

  if (oldRow === targetRow && oldOrder === targetOrder) return

  // 智能适配：检查能否放入目标行，能则自动调整宽度填满剩余空间
  if (!_smartFitPlace(id, targetRow, isMobile)) return

  // 重新读取（缩容可能改变了 order 分布）
  const all = widgets.list.filter(x => x.visible)

  // 从原行取出，调整原行剩余组件的 order
  all.forEach(x => {
    if (x.id !== id && x[model].row === oldRow && x[model].order > oldOrder) {
      x[model].order--
    }
  })

  // 插入目标行：目标位置及之后的 order +1
  all.forEach(x => {
    if (x.id !== id && x[model].row === targetRow && x[model].order >= targetOrder) {
      x[model].order++
    }
  })

  w[model].row = targetRow
  w[model].order = targetOrder
  saveLayout()
  _reflowRows(isMobile)
}

// 在行内重新排序
export function reorderInRow(id, newOrder, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  w[model].order = newOrder
  saveLayout()
}

// 切换小组件可见性
export function toggleWidgetVisibility(id) {
  const w = getWidget(id)
  if (!w) return
  w.visible = !w.visible
  saveLayout()
}

// 获取不可见的小组件（可添加）
export function getInvisibleWidgets() {
  const allTypes = Object.keys(WIDGET_TYPES)
  const invisible = []
  allTypes.forEach(type => {
    const existing = widgets.list.find(w => w.type === type)
    if (!existing) {
      // 从未添加过的，返回模板
      const tpl = WIDGET_TYPES[type]
      invisible.push({
        id: type,
        type: type,
        title: tpl.title,
        visible: false
      })
    } else if (!existing.visible) {
      invisible.push(existing)
    }
  })
  return invisible
}

// 添加小组件到桌面
export function addWidget(type) {
  const existing = widgets.list.find(w => w.type === type)
  if (existing) {
    existing.visible = true
    saveLayout()
    return existing
  }
  // 创建新实例
  const tpl = WIDGET_TYPES[type]
  if (!tpl) return null
  // 找一个空行或最后一行
  const lastRow = widgets.list.reduce((max, w) => Math.max(max, w.desktop.row, w.mobile.row), -1)
  const newWidget = {
    id: type + '_' + Date.now(),
    type: type,
    title: tpl.title,
    visible: true,
    desktop: { row: lastRow + 1, widthLevel: tpl.defaultSize, flexBasis: null, order: 0 },
    mobile: { row: lastRow + 1, widthLevel: 'long', flexBasis: null, order: 0 },
    settings: {}
  }
  widgets.list.push(newWidget)
  saveLayout()
  return newWidget
}

// 删除小组件（隐藏）
export function removeWidget(id) {
  const w = getWidget(id)
  if (!w) return
  w.visible = false
  saveLayout()
}

// 更新小组件设置
export function updateWidgetSettings(id, settings) {
  const w = getWidget(id)
  if (!w) return
  Object.assign(w.settings, settings)
  saveLayout()
}

// 获取桌面所有小组件的设置按钮回调
export function getWidgetSettings(id) {
  const w = getWidget(id)
  return w ? w.settings : {}
}

// 切换编辑模式
export function toggleEditMode() {
  widgets.editMode = !widgets.editMode
  if (!widgets.editMode) {
    widgets.activeSettingsId = null
    widgets.showAddPanel = false
  }
}

// 对外暴露的行宽校验：检查每行是否超限，超限自动重排
export function reflowRows(isMobile = false) {
  _reflowRows(isMobile)
}

// 重置为默认布局
export function resetLayout() {
  widgets.list = JSON.parse(JSON.stringify(DEFAULT_WIDGETS))
  saveLayout()
}

function saveLayout() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(widgets.list))
  } catch (e) { /* ignore */ }
}

// 暴露为全局响应式对象
export function useWidgets() {
  return widgets
}
