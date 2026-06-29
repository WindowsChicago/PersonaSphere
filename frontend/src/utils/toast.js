// ============================================
// 全局 Toast 通知系统
// 替换 alert() 和页面顶部 alert 横幅
// ============================================
import { reactive } from 'vue'
import { hapticSuccess, hapticError } from './haptic'

const toasts = reactive([])
let _id = 0

function remove(id) {
  const idx = toasts.findIndex(t => t.id === id)
  if (idx >= 0) toasts.splice(idx, 1)
}

export const toast = {
  get list() { return toasts },

  show(message, type = 'info', duration = 3000) {
    const id = ++_id
    toasts.push({ id, message, type, duration })
    if (duration > 0) {
      setTimeout(() => remove(id), duration)
    }
    // 触觉反馈
    if (type === 'success') hapticSuccess()
    else if (type === 'error') hapticError()
    return id
  },

  success(message, duration) {
    return this.show(message, 'success', duration ?? 1500)
  },

  error(message, duration) {
    return this.show(message, 'error', duration ?? 2500)
  },

  info(message, duration) {
    return this.show(message, 'info', duration ?? 1500)
  },

  dismiss(id) {
    remove(id)
  }
}
