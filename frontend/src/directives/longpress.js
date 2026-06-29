// ============================================
// 长按指令 — 支持触控反馈
// 用法：v-longpress="handler"
// 可选修饰符：.prevent（阻止默认菜单）、.stop（停止传播）
// ============================================
import { hapticLongPress } from '../utils/haptic'

export default {
  beforeMount(el, binding) {
    let timer = null
    let isLongPress = false
    let startX = 0
    let startY = 0

    const LONG_PRESS_MS = 500 // 长按阈值（毫秒）
    const MOVE_THRESHOLD = 10  // 移动容差（像素）

    function start(e) {
      isLongPress = false
      const point = e.touches ? e.touches[0] : e
      startX = point.clientX
      startY = point.clientY

      timer = setTimeout(() => {
        isLongPress = true
        // 触觉反馈
        hapticLongPress()

        // 执行绑定的处理函数
        if (typeof binding.value === 'function') {
          binding.value(e)
        }

        // 如果设置了 .prevent 修饰符，阻止默认行为（如上下文菜单）
        if (binding.modifiers?.prevent) {
          e.preventDefault()
        }
      }, LONG_PRESS_MS)
    }

    function move(e) {
      if (!timer) return
      const point = e.touches ? e.touches[0] : e
      const dx = Math.abs(point.clientX - startX)
      const dy = Math.abs(point.clientY - startY)
      // 移动超过容差则取消长按
      if (dx > MOVE_THRESHOLD || dy > MOVE_THRESHOLD) {
        clearTimeout(timer)
        timer = null
      }
    }

    function end(e) {
      clearTimeout(timer)
      timer = null
      // 长按后的 touchend 阻止触发 click
      if (isLongPress) {
        e.preventDefault()
        if (binding.modifiers?.stop) {
          e.stopPropagation()
        }
      }
    }

    // 保存清理函数
    el.__longPressCleanup = () => {
      el.removeEventListener('touchstart', start, { passive: true })
      el.removeEventListener('touchmove', move, { passive: true })
      el.removeEventListener('touchend', end)
      el.removeEventListener('touchcancel', end)
      el.removeEventListener('mousedown', start)
      el.removeEventListener('mousemove', move)
      el.removeEventListener('mouseup', end)
      el.removeEventListener('mouseleave', end)
    }

    // 注册事件
    el.addEventListener('touchstart', start, { passive: true })
    el.addEventListener('touchmove', move, { passive: true })
    el.addEventListener('touchend', end)
    el.addEventListener('touchcancel', end)
    // 桌面端鼠标回退
    el.addEventListener('mousedown', start)
    el.addEventListener('mousemove', move)
    el.addEventListener('mouseup', end)
    el.addEventListener('mouseleave', end)
  },

  unmounted(el) {
    if (el.__longPressCleanup) {
      el.__longPressCleanup()
    }
  }
}
