// ============================================
// 触觉反馈工具 (Haptic Feedback)
// 基于 Vibration API，提供移动端触摸振动反馈
// 受 theme.hapticFeedback 设置控制开关
// ============================================
import { theme } from '../store/theme'

/**
 * 检查设备是否支持 Vibration API
 */
export function supportsVibration() {
  return 'vibrate' in navigator || 'webkitVibrate' in navigator
}

/**
 * 检查是否允许振动（桌面端 / 设置关闭时均不振动）
 */
function isEnabled() {
  if (!supportsVibration()) return false
  if (window.innerWidth >= 768) return false // 仅手机端
  return theme.hapticFeedback !== false
}

/**
 * 执行振动
 * @param {number|number[]} pattern - 振动模式
 *   单个数字：持续毫秒数
 *   数组：[振动毫秒, 暂停毫秒, 振动毫秒, ...]
 */
function vibrate(pattern) {
  if (!isEnabled()) return
  try {
    navigator.vibrate(pattern)
  } catch {
    // 静默失败
  }
}

/**
 * 轻触反馈 — 短促轻柔（按钮点击、列表项点击）
 */
export function hapticLight() {
  vibrate(10)
}

/**
 * 中等反馈 — 确认操作（收藏、删除确认、操作成功）
 */
export function hapticMedium() {
  vibrate(20)
}

/**
 * 重反馈 — 重要操作（长按触发、批量操作）
 */
export function hapticHeavy() {
  vibrate([30, 20, 20])
}

/**
 * 操作成功反馈 — 短促两段式（✓ 感觉）
 */
export function hapticSuccess() {
  vibrate([15, 10, 15])
}

/**
 * 操作失败/错误反馈 — 三段急促（✗ 感觉）
 */
export function hapticError() {
  vibrate([30, 20, 50])
}

/**
 * 长按开始反馈（触发进入多选等）
 */
export function hapticLongPress() {
  vibrate(40)
}

/**
 * 通知提醒反馈（事项到期等）
 */
export function hapticNotification() {
  vibrate([50, 30, 50, 30, 50])
}

/**
 * 清除/重置反馈（取消选择、退出模式）
 */
export function hapticClear() {
  vibrate([10, 10, 10])
}
