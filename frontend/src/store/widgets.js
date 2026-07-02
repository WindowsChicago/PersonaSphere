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

// 桌面端宽度等级映射 → CSS Grid 列数 (grid-column: span N)
export const SIZE_MAP = {
  short: { basis: 1, maxPerRow: 4, label: '短', span: 1 },
  medium: { basis: 2, maxPerRow: 2, label: '中', span: 2 },
  threeQuarter: { basis: 3, maxPerRow: 1, label: '¾', span: 3 },
  long: { basis: 4, maxPerRow: 1, label: '长', span: 4 }
}

// 手机端宽度等级映射
export const MOBILE_SIZE_MAP = {
  short: { basis: 1, maxPerRow: 2, label: '短', span: 1 },
  medium: { basis: 2, maxPerRow: 1, label: '中', span: 2 },
  long: { basis: 2, maxPerRow: 1, label: '长', span: 2 }
}

// 默认布局（自由桌面：每行4个卡位，可空置）
const DEFAULT_WIDGETS = [
  {
    id: 'weather',
    type: 'weather',
    title: '天气',
    desktop: { row: 0, column: 0, widthLevel: 'short', flexBasis: null, order: 0, visible: true },
    mobile: { row: 0, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    settings: { forecastDays: 3 }
  },
  {
    id: 'stats',
    type: 'stats',
    title: '统计面板',
    desktop: { row: 0, column: 1, widthLevel: 'medium', flexBasis: null, order: 1, visible: true },
    mobile: { row: 1, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    settings: { visibleCapsules: ['contacts', 'favorites', 'pending', 'today', 'completed', 'blocked'], capsuleOrder: ['contacts', 'favorites', 'pending', 'today', 'completed', 'blocked'] }
  },
  {
    id: 'quickActions',
    type: 'quickActions',
    title: '快捷操作',
    desktop: { row: 1, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    mobile: { row: 2, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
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
    desktop: { row: 2, column: 0, widthLevel: 'short', flexBasis: null, order: 0, visible: true },
    mobile: { row: 3, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    settings: { maxRows: 4 }
  },
  {
    id: 'upcomingMatters',
    type: 'upcomingMatters',
    title: '近期事项',
    desktop: { row: 2, column: 1, widthLevel: 'short', flexBasis: null, order: 1, visible: true },
    mobile: { row: 4, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    settings: { maxRows: 5, maxDays: 30 }
  },
  {
    id: 'birthdays',
    type: 'birthdays',
    title: '近期生日',
    desktop: { row: 3, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    mobile: { row: 5, column: 0, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    settings: { maxRows: 10, maxDays: 30 }
  }
]

function loadLayout() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) {
      const data = JSON.parse(saved)
      if (Array.isArray(data)) {
        // 迁移旧数据：补充 column 字段 + 清理旧 flexBasis + 迁移 visible 到各模式
        data.forEach(w => {
          // 旧版顶层 visible → 迁移到 desktop/mobile 子对象
          if (w.visible != null) {
            ;['desktop', 'mobile'].forEach(model => {
              if (w[model]) {
                w[model].visible = w.visible
              }
            })
            delete w.visible
          }
          ;['desktop', 'mobile'].forEach(model => {
            const m = w[model]
            if (!m) return
            // 旧版像素 flexBasis → 清除
            if (m.flexBasis != null && typeof m.flexBasis === 'number') {
              delete m.flexBasis
            }
            // 若没有 column，标记为 -1 让 _autoAssignAllColumns 统一计算
            if (m.column == null) {
              m.column = -1
            }
            // 若没有 visible，默认 true
            if (m.visible == null) {
              m.visible = true
            }
          })
        })
        // Fix 2: 只在有未分配 column 的 widget 时才执行自动分配，
        // 避免每次都覆盖用户手动调整的 column 位置
        const needsDesktopAssign = data.some(w => w.desktop?.column === -1)
        const needsMobileAssign = data.some(w => w.mobile?.column === -1)
        if (needsDesktopAssign) _autoAssignAllColumns(data, false)
        if (needsMobileAssign) _autoAssignAllColumns(data, true)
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

// ============================================
// 栅格（Grid）辅助函数 — 自由桌面 4 列卡位
// ============================================

// 获取小组件的栅格列跨越数
function _getGridColumnSpan(w, isMobile) {
  const model = isMobile ? 'mobile' : 'desktop'
  const level = w[model]?.widthLevel || 'short'
  const sizeMap = isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
  return sizeMap[level]?.span || 1
}

// 获取最大列数
function _getMaxColumns(isMobile) {
  return isMobile ? 2 : 4
}

// 计算某行中每个列位的占用状态
function _getOccupiedColumns(rowWidgets, model) {
  const occupied = new Set()
  rowWidgets.forEach(w => {
    const col = w[model].column ?? 0
    const span = _getGridColumnSpan(w, model === 'mobile')
    for (let i = col; i < col + span; i++) occupied.add(i)
  })
  return occupied
}

// 查找可用的列位置
function _findFreeColumns(occupied, maxCols, span) {
  const freeSlots = []
  for (let start = 0; start <= maxCols - span; start++) {
    let canFit = true
    for (let c = start; c < start + span; c++) {
      if (occupied.has(c)) { canFit = false; break }
    }
    if (canFit) freeSlots.push(start)
  }
  return freeSlots
}

// 自动为所有 widgets 计算 column（按 order 顺序从左到右填充）
function _autoAssignAllColumns(data, isMobile) {
  const model = isMobile ? 'mobile' : 'desktop'
  const maxCols = _getMaxColumns(isMobile)
  const visible = data.filter(w => w[model]?.visible && w[model] != null)
  const rowMap = {}
  visible.forEach(w => {
    const r = w[model].row ?? 0
    if (!rowMap[r]) rowMap[r] = []
    rowMap[r].push(w)
  })
  Object.keys(rowMap).forEach(rk => {
    const row = rowMap[Number(rk)]
    row.sort((a, b) => (a[model].order || 0) - (b[model].order || 0))
    const occupied = new Set()
    row.forEach(w => {
      const span = _getGridColumnSpan(w, isMobile)
      if (w[model].column != null && w[model].column >= 0) {
        // 已有 column，检查冲突；若冲突则重新分配
        let conflict = false
        for (let c = w[model].column; c < w[model].column + span; c++) {
          if (occupied.has(c)) { conflict = true; break }
        }
        if (!conflict) {
          for (let c = w[model].column; c < w[model].column + span; c++) occupied.add(c)
          return
        }
      }
      // 重新分配：找第一个空闲位置
      const freeSlots = _findFreeColumns(occupied, maxCols, span)
      if (freeSlots.length > 0) {
        w[model].column = freeSlots[0]
        for (let c = freeSlots[0]; c < freeSlots[0] + span; c++) occupied.add(c)
      } else {
        w[model].column = 0 // fallback
      }
    })
  })
}

// 检测并解决栅格重叠（拖拽/切档后调用）
function _resolveOverlaps(data, isMobile) {
  const model = isMobile ? 'mobile' : 'desktop'
  const maxCols = _getMaxColumns(isMobile)
  const visible = data.filter(w => w[model]?.visible && w[model] != null)
  // 按行分组
  const rowMap = {}
  visible.forEach(w => {
    const r = w[model].row ?? 0
    if (!rowMap[r]) rowMap[r] = []
    rowMap[r].push(w)
  })
  let changed = false
  // 找出当前最大行号
  let maxRow = data.reduce((m, w) => Math.max(m, w[model]?.row ?? 0), 0)
  Object.keys(rowMap).forEach(rk => {
    const row = rowMap[Number(rk)]
    // 按 column 排序
    row.sort((a, b) => (a[model].column ?? 0) - (b[model].column ?? 0))
    const occupied = new Set()
    row.forEach(w => {
      const span = _getGridColumnSpan(w, isMobile)
      let col = w[model].column ?? 0
      // 检查是否与已占用的列冲突
      let conflict = false
      for (let c = col; c < col + span; c++) {
        if (occupied.has(c)) { conflict = true; break }
      }
      if (conflict) {
        const currentRow = w[model].row
        // 找下一个空闲位置
        const freeSlots = _findFreeColumns(occupied, maxCols, span)
        if (freeSlots.length > 0) {
          col = freeSlots[0]
          w[model].column = col
          changed = true
        } else if (span === maxCols) {
          // long 组件放不下 → 覆盖全行，将该行中其他组件移到下一行
          changed = true
          const later = row.filter(x => {
            if (x.id === w.id) return false
            const xCol = x[model].column ?? 0
            for (let c = xCol; c < xCol + _getGridColumnSpan(x, isMobile); c++) {
              if (c < col + span && c >= col) return true
            }
            return false
          })
          if (later.length > 0) {
            // 在 currentRow 正下方插入新行，将之后所有行下移
            const insertRow = currentRow + 1
            _shiftRowsDown(data, model, insertRow)
            maxRow++
            later.forEach(x => {
              x[model].row = insertRow
              x[model].column = 0
              // Fix: 被推到新行时清除 flexBasis，防止百分比字符串在 CSS Grid 中计算出错误宽度
              if (x[model]?.flexBasis != null) x[model].flexBasis = null
            })
          }
          // 重新占位
          for (let c = col; c < col + span; c++) occupied.add(c)
          return
        } else {
          // 当前行没有空闲位 → 在 currentRow 正下方插入新行
          changed = true
          const insertRow = currentRow + 1
          _shiftRowsDown(data, model, insertRow)
          maxRow++
          w[model].row = insertRow
          w[model].column = 0
          // Fix: 被推到新行时清除 flexBasis
          if (w[model]?.flexBasis != null) w[model].flexBasis = null
          // 重新占位（在新行）
          for (let c = 0; c < span; c++) occupied.add(c)
          return
        }
      }
      for (let c = col; c < col + span; c++) occupied.add(c)
    })
  })
  if (changed) saveLayout()
}

// 将 model 中所有 row >= fromRow 的组件下移一行
function _shiftRowsDown(data, model, fromRow) {
  data.forEach(w => {
    const r = w[model]?.row
    if (r != null && r >= fromRow) {
      w[model].row = r + 1
      // Fix: 被下移推走时清除 flexBasis
      if (w[model]?.flexBasis != null) w[model].flexBasis = null
    }
  })
}

// ============================================
// 导出函数
// ============================================

// 获取所有可见小组件，按行分组，每行按 column 排序
export function getWidgetsByRow(isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const visible = widgets.list.filter(w => w[model]?.visible)
  const rows = {}
  visible.forEach(w => {
    // Fix 4: null 安全检查，防止缺失 model 数据时崩溃
    const model = isMobile ? 'mobile' : 'desktop'
    const pos = w[model]
    if (!pos) return
    const rowKey = pos.row
    if (rowKey == null) return
    if (!rows[rowKey]) rows[rowKey] = []
    rows[rowKey].push(w)
  })
  const sorted = Object.keys(rows).sort((a, b) => a - b).map(k => rows[k])
  sorted.forEach(row => {
    row.sort((a, b) => {
      const model = isMobile ? 'mobile' : 'desktop'
      const colA = a[model].column ?? 0
      const colB = b[model].column ?? 0
      if (colA !== colB) return colA - colB
      return (a[model].order || 0) - (b[model].order || 0)
    })
  })
  return sorted
}

// 检查某行指定列位是否可放置
export function canAddToRow(row, sizeWidth, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const maxCols = _getMaxColumns(isMobile)
  const sizeMap = isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
  const need = sizeMap[sizeWidth]?.span || 1
  // 收集当前占用
  const rowWidgets = row.filter(w => w[model] != null)
  const occupied = _getOccupiedColumns(rowWidgets, model)
  const free = _findFreeColumns(occupied, maxCols, need)
  return free.length > 0
}

// 转换小组件尺寸（Grid版：切换后自动解决重叠）
export function changeWidgetSize(id, newWidthLevel, isMobile = false) {
  const w = getWidget(id)
  if (!w || w._locked) return
  const model = isMobile ? 'mobile' : 'desktop'
  if (w[model].widthLevel === newWidthLevel) return

  const oldSpan = _getGridColumnSpan(w, isMobile)
  w[model].widthLevel = newWidthLevel
  w[model].flexBasis = null
  saveLayout()
  // 解决可能的栅格重叠（仅当前模式，两端布局完全独立）
  _resolveOverlaps(widgets.list, isMobile)
}

// 设置自定义 flex-basis（Grid版：转为 column 调整）
export function setCustomWidth(id, flexBasis, isMobile = false) {
  const w = getWidget(id)
  if (!w) return
  const model = isMobile ? 'mobile' : 'desktop'
  w[model].flexBasis = flexBasis
  saveLayout()
}

// 设置自定义行高（含小组件类型感知的最小高度计算）
export function setRowHeight(rowIndex, height, isMobile = false, themeMode) {
  const rows = getWidgetsByRow(isMobile)
  const model = isMobile ? 'mobile' : 'desktop'
  const row = rows[rowIndex]
  if (!row) return
  // Fix 10: 与 Home.vue onRowHeightChanged 逻辑合并，统一在 store 中
  const lgBonus = themeMode === 'liquidGlass' ? 24 : 0
  const WEATHER_MINS = { short: 160, medium: 180, threeQuarter: 190, long: 200 }
  const ROW_MIN_HEIGHTS = {
    stats: 130, quickActions: 120, birthdays: 120,
    upcomingMatters: 120, groupOverview: 120, recentContacts: 120
  }
  let minH = 100
  row.forEach(w => {
    if (w.type === 'calendarMini') {
      minH = Math.max(minH, 280 + lgBonus)
    } else if (w.type === 'weather') {
      const level = w[model]?.widthLevel || 'short'
      minH = Math.max(minH, WEATHER_MINS[level] || 160)
    } else if (ROW_MIN_HEIGHTS[w.type]) {
      minH = Math.max(minH, ROW_MIN_HEIGHTS[w.type] + lgBonus)
    }
  })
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

// 重排行（Grid版：只解决栅格重叠，仅当前模式）
function _reflowRows(isMobile) {
  _resolveOverlaps(widgets.list, isMobile)
}

// 移动小组件到新行（指定目标列）
export function moveWidgetToRow(id, targetRow, targetColumn, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  const oldRow = w[model].row
  // Fix: 跨行移动时清除 flexBasis
  if (oldRow !== targetRow && w[model]?.flexBasis != null) {
    w[model].flexBasis = null
  }
  w[model].row = targetRow
  w[model].column = targetColumn ?? 0
  saveLayout()
  _resolveOverlaps(widgets.list, isMobile)
}

// 设置小组件的列位置
export function setWidgetColumn(id, column, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  const maxCols = _getMaxColumns(isMobile)
  const span = _getGridColumnSpan(w, isMobile)
  const clampedCol = Math.max(0, Math.min(column, maxCols - span))
  w[model].column = clampedCol
  saveLayout()
  _resolveOverlaps(widgets.list, isMobile)
}

// 交换两个小组件的位置（栅格版：交换 row + column）
export function swapWidgets(sourceId, targetId, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const src = getWidget(sourceId)
  const tgt = getWidget(targetId)
  if (!src || !tgt) return

  const srcRow = src[model].row
  const srcCol = src[model].column ?? 0
  const tgtRow = tgt[model].row
  const tgtCol = tgt[model].column ?? 0

  // Fix: 跨行交换时清除双方的 flexBasis，避免百分比字符串在 CSS Grid 中
  // 相对于网格单元格而非整行宽度计算出错误宽度
  if (srcRow !== tgtRow) {
    if (src[model]?.flexBasis != null) src[model].flexBasis = null
    if (tgt[model]?.flexBasis != null) tgt[model].flexBasis = null
  }

  src[model].row = tgtRow
  src[model].column = tgtCol
  tgt[model].row = srcRow
  tgt[model].column = srcCol

  // Fix 3: 同步交换 order，确保 _autoAssignAllColumns 按新顺序排列
  const srcOrder = src[model].order ?? 0
  const tgtOrder = tgt[model].order ?? 0
  src[model].order = tgtOrder
  tgt[model].order = srcOrder

  saveLayout()
  _resolveOverlaps(widgets.list, isMobile)
}

// 将小组件插入到某行（Grid版：自动找空闲列位）
export function insertWidgetAtRow(id, targetRow, targetColumn, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  const oldRow = w[model].row
  if (oldRow === targetRow && (w[model].column ?? 0) === targetColumn) return

  const maxCols = _getMaxColumns(isMobile)
  const span = _getGridColumnSpan(w, isMobile)

  // 检查目标行是否有空闲列位
  const all = widgets.list.filter(x => x[model]?.visible)
  const rowTarget = all.filter(x => x.id !== id && x[model].row === targetRow)
  const occupied = _getOccupiedColumns(rowTarget, model)
  const freeSlots = _findFreeColumns(occupied, maxCols, span)

  if (freeSlots.length === 0) return // 放不下

  // 若指定了有效的 targetColumn 且可用，则使用；否则用第一个空闲位
  let targetCol = targetColumn ?? freeSlots[0]
  if (targetCol >= 0 && targetCol + span <= maxCols) {
    let canUse = true
    for (let c = targetCol; c < targetCol + span; c++) {
      if (occupied.has(c)) { canUse = false; break }
    }
    if (!canUse) targetCol = freeSlots[0]
  } else {
    targetCol = freeSlots[0]
  }

  // Fix: 跨行移动时清除旧的 flexBasis，避免百分比字符串在 CSS Grid 中
  // 相对于网格单元格（而非整行宽度）计算出错误宽度
  if (oldRow !== targetRow && w[model]?.flexBasis != null) {
    w[model].flexBasis = null
  }

  w[model].row = targetRow
  w[model].column = targetCol
  saveLayout()
  _resolveOverlaps(widgets.list, isMobile)
}

// 在行内重新排序（Grid版：重新分配 column）
export function reorderInRow(id, newOrder, isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const w = getWidget(id)
  if (!w) return
  w[model].order = newOrder
  saveLayout()
  _autoAssignAllColumns(widgets.list, isMobile)
}

// 切换小组件可见性（按模式）
export function toggleWidgetVisibility(id, isMobile = false) {
  const w = getWidget(id)
  if (!w) return
  const model = isMobile ? 'mobile' : 'desktop'
  w[model].visible = !w[model].visible
  saveLayout()
}

// 获取不可见的小组件（按模式）
export function getInvisibleWidgets(isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const allTypes = Object.keys(WIDGET_TYPES)
  const invisible = []
  allTypes.forEach(type => {
    const existing = widgets.list.find(w => w.type === type)
    if (!existing) {
      const tpl = WIDGET_TYPES[type]
      invisible.push({
        id: type,
        type: type,
        title: tpl.title,
        visible: false
      })
    } else if (!existing[model]?.visible) {
      invisible.push(existing)
    }
  })
  return invisible
}

// 添加小组件（Grid版：自动找空闲行和列，两端均可见）
export function addWidget(type) {
  const existing = widgets.list.find(w => w.type === type)
  if (existing) {
    // 重新添加：重置为默认尺寸并找新的空闲位置，而不是沿用旧的位置和大小
    const tpl = WIDGET_TYPES[type]
    if (tpl) {
      const desktopAll = widgets.list.filter(x => x.desktop?.visible && x.id !== existing.id)
      const mobileAll = widgets.list.filter(x => x.mobile?.visible && x.id !== existing.id)

      // 桌面端：找空闲位置
      const maxCols = 4
      let targetRow = -1
      let targetCol = 0
      for (let r = 0; r <= 10; r++) {
        const rowWidgets = desktopAll.filter(x => (x.desktop?.row ?? 0) === r)
        const occupied = _getOccupiedColumns(rowWidgets, 'desktop')
        const span = _getGridColumnSpan({ desktop: { widthLevel: tpl.defaultSize } }, false)
        const free = _findFreeColumns(occupied, maxCols, span)
        if (free.length > 0) {
          targetRow = r
          targetCol = free[0]
          break
        }
      }
      if (targetRow < 0) {
        const maxRow = widgets.list.reduce((max, w) => Math.max(max, w.desktop?.row ?? 0, w.mobile?.row ?? 0), -1)
        targetRow = maxRow + 1
      }

      // 手机端：找空闲位置
      const mobileMaxCols = 2
      let mobileTargetRow = 0
      let mobileTargetCol = 0
      for (let r = 0; r <= 10; r++) {
        const rowWidgets = mobileAll.filter(x => (x.mobile?.row ?? 0) === r)
        const occupied = _getOccupiedColumns(rowWidgets, 'mobile')
        const span = _getGridColumnSpan({ mobile: { widthLevel: 'long' } }, true)
        const free = _findFreeColumns(occupied, mobileMaxCols, span)
        if (free.length > 0) {
          mobileTargetRow = r
          mobileTargetCol = free[0]
          break
        }
      }
      if (mobileTargetRow === 0 && mobileTargetCol === 0) {
        const rowWidgets = mobileAll.filter(x => (x.mobile?.row ?? 0) === 0)
        const occupied = _getOccupiedColumns(rowWidgets, 'mobile')
        const span = _getGridColumnSpan({ mobile: { widthLevel: 'long' } }, true)
        const free = _findFreeColumns(occupied, mobileMaxCols, span)
        if (free.length === 0) {
          mobileTargetRow = widgets.list.reduce((max, w) => Math.max(max, w.mobile?.row ?? 0), -1) + 1
        }
      }

      // 应用新的布局（全新开始）
      existing.desktop.row = targetRow
      existing.desktop.column = targetCol
      existing.desktop.widthLevel = tpl.defaultSize
      existing.desktop.flexBasis = null
      existing.desktop.order = 0
      delete existing.desktop.rowHeight

      existing.mobile.row = mobileTargetRow
      existing.mobile.column = mobileTargetCol
      existing.mobile.widthLevel = 'long'
      existing.mobile.flexBasis = null
      existing.mobile.order = 0
      delete existing.mobile.rowHeight
    }

    existing.desktop.visible = true
    existing.mobile.visible = true
    saveLayout()
    return existing
  }
  const tpl = WIDGET_TYPES[type]
  if (!tpl) return null

  // 找有空闲列位的行，或新行（桌面端，仅考虑桌面可见组件）
  const maxCols = 4
  const desktopAll = widgets.list.filter(x => x.desktop?.visible)
  let targetRow = -1
  let targetCol = 0
  for (let r = 0; r <= 10; r++) {
    const rowWidgets = desktopAll.filter(x => (x.desktop?.row ?? 0) === r)
    const occupied = _getOccupiedColumns(rowWidgets, 'desktop')
    const span = _getGridColumnSpan({ desktop: { widthLevel: tpl.defaultSize } }, false)
    const free = _findFreeColumns(occupied, maxCols, span)
    if (free.length > 0) {
      targetRow = r
      targetCol = free[0]
      break
    }
  }
  if (targetRow < 0) {
    const maxRow = widgets.list.reduce((max, w) => Math.max(max, w.desktop?.row ?? 0, w.mobile?.row ?? 0), -1)
    targetRow = maxRow + 1
  }

  // Fix 4: 同时计算手机端的行和列位置（仅考虑手机可见组件）
  const mobileMaxCols = 2
  const mobileAll = widgets.list.filter(x => x.mobile?.visible)
  let mobileTargetRow = 0
  let mobileTargetCol = 0
  for (let r = 0; r <= 10; r++) {
    const rowWidgets = mobileAll.filter(x => (x.mobile?.row ?? 0) === r)
    const occupied = _getOccupiedColumns(rowWidgets, 'mobile')
    const span = _getGridColumnSpan({ mobile: { widthLevel: 'long' } }, true)
    const free = _findFreeColumns(occupied, mobileMaxCols, span)
    if (free.length > 0) {
      mobileTargetRow = r
      mobileTargetCol = free[0]
      break
    }
  }
  if (mobileTargetRow === 0 && mobileTargetCol === 0) {
    // 检查第0行是否真的有空位
    const rowWidgets = mobileAll.filter(x => (x.mobile?.row ?? 0) === 0)
    const occupied = _getOccupiedColumns(rowWidgets, 'mobile')
    const span = _getGridColumnSpan({ mobile: { widthLevel: 'long' } }, true)
    const free = _findFreeColumns(occupied, mobileMaxCols, span)
    if (free.length === 0) {
      mobileTargetRow = widgets.list.reduce((max, w) => Math.max(max, w.mobile?.row ?? 0), -1) + 1
    }
  }

  const newWidget = {
    id: type + '_' + Date.now(),
    type: type,
    title: tpl.title,
    desktop: { row: targetRow, column: targetCol, widthLevel: tpl.defaultSize, flexBasis: null, order: 0, visible: true },
    mobile: { row: mobileTargetRow, column: mobileTargetCol, widthLevel: 'long', flexBasis: null, order: 0, visible: true },
    settings: {}
  }
  widgets.list.push(newWidget)
  saveLayout()
  return newWidget
}

// 删除小组件（仅隐藏当前模式）
export function removeWidget(id, isMobile = false) {
  const w = getWidget(id)
  if (!w) return
  const model = isMobile ? 'mobile' : 'desktop'
  w[model].visible = false
  saveLayout()
}

// 更新小组件设置
export function updateWidgetSettings(id, settings) {
  const w = getWidget(id)
  if (!w) return
  Object.assign(w.settings, settings)
  saveLayout()
}

// 获取小组件设置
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

// 对外暴露的重排
export function reflowRows(isMobile = false) {
  _reflowRows(isMobile)
}

// 重置为默认布局
export function resetLayout() {
  widgets.list = JSON.parse(JSON.stringify(DEFAULT_WIDGETS))
  saveLayout()
}

// 按模式恢复默认布局（PC/手机独立，互不影响）
export function resetLayoutForMode(isMobile = false) {
  const model = isMobile ? 'mobile' : 'desktop'
  const defaults = JSON.parse(JSON.stringify(DEFAULT_WIDGETS))

  // 构建默认 widgets 的 id→默认配置 映射
  const defaultMap = {}
  defaults.forEach(dw => { defaultMap[dw.id] = dw })

  // 更新当前列表中每个 widget 的对应模式属性
  widgets.list.forEach(w => {
    const def = defaultMap[w.id]
    if (def && def[model]) {
      w[model] = JSON.parse(JSON.stringify(def[model]))
    }
  })

  // 移除当前列表中多余的 widget（默认布局中没有的），只删除当前模式可见的
  const defaultIds = new Set(defaults.map(d => d.id))
  widgets.list = widgets.list.filter(w => {
    if (!defaultIds.has(w.id)) {
      // 如果该 widget 在另一个模式中可见，保留（只清除当前模式数据）
      const otherModel = isMobile ? 'desktop' : 'mobile'
      if (w[otherModel]?.visible) {
        // 在当前模式标记为不可见
        if (w[model]) w[model].visible = false
        return true
      }
      return false
    }
    return true
  })

  // 补充默认布局中有但当前列表中没有的 widget
  defaults.forEach(dw => {
    if (!widgets.list.find(w => w.id === dw.id)) {
      const newWidget = JSON.parse(JSON.stringify(dw))
      // 另一个模式标记为不可见（因为该 widget 只在此模式恢复）
      const otherModel = isMobile ? 'desktop' : 'mobile'
      if (newWidget[otherModel]) newWidget[otherModel].visible = false
      widgets.list.push(newWidget)
    }
  })

  // 自动分配 column
  _autoAssignAllColumns(widgets.list, isMobile)
  saveLayout()
}

function saveLayout() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(widgets.list))
    // 通知 theme.js 同步到服务端
    window.dispatchEvent(new CustomEvent('widgets-changed'))
  } catch (e) { /* ignore */ }
}

// 暴露为全局响应式对象
export function useWidgets() {
  return widgets
}
