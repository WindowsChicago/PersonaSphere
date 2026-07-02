// ============================================
// 联系人详情页 — 表单修改状态管理
// DetailCt.vue 设置脏状态和保存回调，
// Layout.vue 读取状态来切换标题栏右侧按钮
// ============================================
import { reactive } from 'vue'

export const detailFormState = reactive({
  /** 表单是否已被用户修改 */
  isDirty: false,
  /** 保存回调（指向 DetailCt.handleUpdate） */
  saveHandler: null
})

/** 重置状态 */
export function resetDetailFormState() {
  detailFormState.isDirty = false
  detailFormState.saveHandler = null
}
