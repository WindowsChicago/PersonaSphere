// ============================================
// 全局确认对话框系统
// 替换 confirm() — 支持 Metro 和液态玻璃双主题
// ============================================
import { reactive } from 'vue'
import { hapticSuccess, hapticError } from './haptic'

let _resolve = null
let _id = 0

/**
 * 当前显示的对话框状态
 * @type {{
 *   show: boolean,
 *   id: number,
 *   message: string,
 *   title?: string,
 *   type?: 'info' | 'danger' | 'warning',
 *   confirmText?: string,
 *   cancelText?: string
 * }}
 */
const dialogState = reactive({
  show: false,
  id: 0,
  message: '',
  title: '',
  type: 'info',
  confirmText: '确定',
  cancelText: '取消'
})

export const confirm = {
  get current() {
    return dialogState
  },

  /**
   * 显示确认对话框
   * @param {string|{ message: string, title?: string, type?: 'info'|'danger'|'warning', confirmText?: string, cancelText?: string }} options
   * @returns {Promise<boolean>} true=确认, false=取消
   *
   * @example
   * // 简单用法
   * const ok = await confirm('确定要删除吗？')
   *
   * @example
   * // 高级用法
   * const ok = await confirm({
   *   message: '永久删除后不可恢复！',
   *   title: '删除确认',
   *   type: 'danger',
   *   confirmText: '删除',
   *   cancelText: '取消'
   * })
   */
  show(options) {
    // 如果已有对话框在显示，先关闭旧的
    if (dialogState.show && _resolve) {
      _resolve(false)
      _resolve = null
    }

    // 归一化参数
    const opts = typeof options === 'string'
      ? { message: options }
      : options

    dialogState.id = ++_id
    dialogState.message = opts.message || ''
    dialogState.title = opts.title || ''
    dialogState.type = opts.type || 'info'
    dialogState.confirmText = opts.confirmText || '确定'
    dialogState.cancelText = opts.cancelText || '取消'
    dialogState.show = true

    return new Promise((resolve) => {
      _resolve = resolve
    })
  },

  /**
   * 解析当前对话框
   * @param {boolean} value true=确认, false=取消
   */
  resolve(value) {
    dialogState.show = false
    const cb = _resolve
    _resolve = null
    if (cb) {
      if (value) hapticSuccess()
      else hapticError()
      cb(value)
    }
  },

  /**
   * 强制关闭对话框（等同于取消）
   */
  dismiss() {
    this.resolve(false)
  }
}
