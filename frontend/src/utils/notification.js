/**
 * 浏览器桌面通知工具
 * 基于 Notification API，在事项到期前推送桌面通知
 * 自动去重（通过 localStorage 记录已通知的事项ID）
 */

const NOTIFIED_IDS_KEY = '_notifiedMatterIds'
const BIRTHDAY_NOTIFIED_KEY = '_notifiedBirthdayIds'
const CHECK_INTERVAL = 60 * 1000 // 60秒轮询间隔

/**
 * 请求浏览器通知权限
 * @returns {Promise<boolean>} 是否获得授权
 */
export async function requestPermission() {
  if (!('Notification' in window)) {
    console.log('此浏览器不支持 Notification API')
    return false
  }
  if (Notification.permission === 'granted') return true
  if (Notification.permission === 'denied') return false

  const result = await Notification.requestPermission()
  return result === 'granted'
}

/**
 * 发送浏览器桌面通知
 * @param {string} title - 通知标题
 * @param {string} body - 通知正文
 * @param {string} [tag] - 通知标签（用于去重分组）
 * @param {string} [icon] - 图标 URL
 */
export function sendNotification(title, body, tag, icon) {
  if (!('Notification' in window)) return
  if (Notification.permission !== 'granted') return
  try {
    const options = { body, tag: tag || 'matter-reminder' }
    if (icon) options.icon = icon
    new Notification(title, options)
  } catch (e) {
    console.warn('发送通知失败:', e)
  }
}

/**
 * 从 localStorage 读取已通知的集合
 * @param {string} key
 * @returns {Set<string>}
 */
function getNotifiedSet(key) {
  try {
    const raw = localStorage.getItem(key)
    return new Set(raw ? JSON.parse(raw) : [])
  } catch { return new Set() }
}

/**
 * 保存已通知的集合到 localStorage
 * @param {string} key
 * @param {Set<string>} ids
 */
function saveNotifiedSet(key, ids) {
  try {
    localStorage.setItem(key, JSON.stringify([...ids]))
  } catch { /* 存储空间满时静默失败 */ }
}

/**
 * 检查今日/即将到期事项并发起通知
 * @param {Array} matters - 事项列表（来自 getUpcomingMatters API）
 * @param {string} [userId] - 当前用户ID（可选，用于图标）
 */
export function checkAndNotify(matters, userId) {
  if (!matters || matters.length === 0) return

  const notifiedIds = getNotifiedSet(NOTIFIED_IDS_KEY)
  const now = new Date()
  const todayStart = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const todayEnd = new Date(todayStart.getTime() + 24 * 60 * 60 * 1000)
  let hasNew = false

  for (const m of matters) {
    // 跳过已通知过的事项
    if (notifiedIds.has(m.matterId)) continue

    const matterTime = new Date(m.matterTime.replace(' ', 'T'))
    const timeUntil = matterTime.getTime() - now.getTime()

    // 通知条件：
    // 1. 事项时间在 24 小时内（即将到期）
    // 2. 事项时间距现在不超过 24 小时
    // 3. 事项尚未过期（timeUntil > -5分钟，允许5分钟误差）

    if (timeUntil < -5 * 60 * 1000) {
      // 已过期超过5分钟，标记为已通知不再提醒
      notifiedIds.add(m.matterId)
      hasNew = true
      continue
    }

    if (timeUntil <= 24 * 60 * 60 * 1000) {
      // 即将到期 → 发通知
      const isToday = matterTime >= todayStart && matterTime < todayEnd
      const hourMin = `${String(matterTime.getHours()).padStart(2, '0')}:${String(matterTime.getMinutes()).padStart(2, '0')}`

      let title, body
      if (timeUntil <= 0) {
        // 已到期
        title = '⏰ 事项已到期！'
        body = `「${m.matter}」${m.ctName ? ' · 联系人：' + m.ctName : ''}`
      } else if (timeUntil < 60 * 60 * 1000) {
        // 不到1小时
        const mins = Math.ceil(timeUntil / (60 * 1000))
        title = `⏰ ${mins}分钟后有事项！`
        body = `「${m.matter}」${m.ctName ? ' · 联系人：' + m.ctName : ''}`
      } else if (isToday) {
        title = '📋 今日事项提醒'
        body = `${hourMin} 「${m.matter}」${m.ctName ? ' · ' + m.ctName : ''}`
      } else {
        title = '📋 事项即将到期'
        body = `${hourMin} 「${m.matter}」${m.ctName ? ' · ' + m.ctName : ''}`
      }

      sendNotification(title, body, 'matter-' + m.matterId)
      notifiedIds.add(m.matterId)
      hasNew = true
    }
  }

  if (hasNew) {
    saveNotifiedSet(NOTIFIED_IDS_KEY, notifiedIds)
  }
}

/**
 * 检查今日联系人生日并发起通知
 * @param {Array} birthdays - 生日列表（来自 getUpcomingBirthdays API）
 *                          每个元素有 ctId, ctName, ctBirth, _days(距生日天数)
 */
export function checkBirthdayNotify(birthdays) {
  if (!birthdays || birthdays.length === 0) return

  const notifiedIds = getNotifiedSet(BIRTHDAY_NOTIFIED_KEY)
  let hasNew = false

  for (const b of birthdays) {
    const days = typeof b._days === 'number' ? b._days : (parseInt(b.ctAd) || 0)
    // 只通知今天过生日的
    if (days !== 0) continue
    // 跳过已通知过的
    if (notifiedIds.has(b.ctId)) continue

    const birthDate = b.ctBirth || ''
    const dateParts = birthDate.split('-')
    const dateStr = dateParts.length === 3
      ? `${parseInt(dateParts[1])}月${parseInt(dateParts[2])}日`
      : ''

    sendNotification(
      '生日提醒',
      `今天是 ${b.ctName}${dateStr ? ' (' + dateStr + ')' : ''} 的生日，快去送上祝福吧！`,
      'birthday-' + b.ctId
    )
    notifiedIds.add(b.ctId)
    hasNew = true
  }

  if (hasNew) {
    saveNotifiedSet(BIRTHDAY_NOTIFIED_KEY, notifiedIds)
  }
}

/**
 * 清理过期的已通知记录（保留最近N条，其余清除）
 * 防止 localStorage 无限增长
 * @param {number} [maxAgeDays=7] - 保留最大天数
 */
export function cleanupNotifiedIds(maxAgeDays = 7) {
  // 简单策略：如果记录超过500条，只保留最近200条
  for (const key of [NOTIFIED_IDS_KEY, BIRTHDAY_NOTIFIED_KEY]) {
    try {
      const raw = localStorage.getItem(key)
      if (!raw) continue
      const ids = JSON.parse(raw)
      if (Array.isArray(ids) && ids.length > 500) {
        localStorage.setItem(key, JSON.stringify(ids.slice(-200)))
      }
    } catch { /* ignore */ }
  }
}

/**
 * 在 Layout 中启动定时轮询
 * 返回清除函数，用于在组件销毁时停止
 * @param {Function} fetchFn - 获取事项列表的异步函数
 * @param {Function} onCountUpdate - 更新角标计数的回调
 * @param {Function} [onNotify] - 额外的通知回调
 * @returns {Function} cleanup 函数
 */
export function startPolling(fetchFn, onCountUpdate, onNotify) {
  // 先请求权限
  requestPermission()

  // 立即执行一次
  const poll = async () => {
    try {
      const matters = await fetchFn()
      if (matters && matters.length > 0) {
        onCountUpdate(matters.length)
        checkAndNotify(matters)
        if (onNotify) onNotify(matters)
      } else {
        onCountUpdate(0)
      }
    } catch { /* 静默失败 */ }
  }

  poll()

  // 定时间隔
  const timer = setInterval(poll, CHECK_INTERVAL)

  // 返回清理函数
  return () => {
    clearInterval(timer)
  }
}
