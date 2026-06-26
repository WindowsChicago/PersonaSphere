// ============================================
// 多选浮动栏 — 全局状态管理
// Layout.vue 读取此状态渲染浮动栏，
// 各页面组件设置此状态来控制显示与操作按钮
// ============================================
import { reactive } from 'vue'

export const multiSelectState = reactive({
  /** 是否显示浮动栏 */
  visible: false,
  /** 已选数量 */
  selectedCount: 0,
  /** 是否全选 */
  allSelected: false,
  /** 全选/取消全选回调 */
  onToggleAll: null,
  /** 退出多选模式回调 */
  onExit: null,
  /** 操作按钮列表 */
  actions: []
})

/**
 * 设置浮动栏状态（由各页面调用）
 */
export function setMultiSelectBar(config) {
  multiSelectState.visible = config.visible ?? false
  multiSelectState.selectedCount = config.selectedCount ?? 0
  multiSelectState.allSelected = config.allSelected ?? false
  multiSelectState.onToggleAll = config.onToggleAll ?? null
  multiSelectState.onExit = config.onExit ?? null
  multiSelectState.actions = config.actions ?? []
}

/**
 * 隐藏浮动栏
 */
export function hideMultiSelectBar() {
  multiSelectState.visible = false
  multiSelectState.selectedCount = 0
  multiSelectState.allSelected = false
  multiSelectState.onToggleAll = null
  multiSelectState.onExit = null
  multiSelectState.actions = []
}
