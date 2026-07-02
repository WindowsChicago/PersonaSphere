<template>
  <div class="page-container">
    <div class="card">
      <!-- 统计信息 -->
      <div class="timeline-stats" v-if="timelineGroups.length > 0">
        共 <strong>{{ timelineTotal }}</strong> 条事项记录
      </div>

      <!-- 空状态 -->
      <div v-if="timelineGroups.length === 0" class="timeline-empty">
        <div class="empty-icon">
          <svg viewBox="0 0 24 24" width="64" height="64" fill="none" stroke="currentColor" stroke-width="1.5" opacity="0.3">
            <circle cx="12" cy="12" r="10"/>
            <polyline points="12 6 12 12 16 14"/>
          </svg>
        </div>
        <p>{{ ctId ? '该联系人暂无事项记录' : '暂无事项记录' }}</p>
      </div>

      <!-- 时间线主体 -->
      <div v-else class="timeline-body">
        <div v-for="(dayGroup, di) in timelineGroups" :key="di" class="timeline-day-group">
          <!-- 日期分隔标题 -->
          <div class="timeline-date-header">
            <span class="timeline-date-badge">{{ formatDateHeader(dayGroup.date) }}</span>
            <span class="timeline-date-count">{{ dayGroup.items.length }} 项</span>
          </div>

          <!-- 该日期下的时间线项 -->
          <div class="timeline-items">
            <div
              v-for="(item, ii) in dayGroup.items"
              :key="item.matterId"
              class="timeline-item"
              :class="{
                'status-pending': item.matterDelete === 0,
                'status-cancelled': item.matterDelete === 1,
                'status-done': item.matterDelete === 2
              }"
            >
              <!-- 时间线连接线和节点 -->
              <div class="tl-line-col">
                <div class="tl-dot" :class="{
                  'dot-pending': item.matterDelete === 0,
                  'dot-cancelled': item.matterDelete === 1,
                  'dot-done': item.matterDelete === 2
                }"></div>
                <div v-if="!(di === timelineGroups.length - 1 && ii === dayGroup.items.length - 1)" class="tl-line"></div>
              </div>

              <!-- 内容卡片 -->
              <div class="tl-card" @click="viewDetail(item.matterId)">
                <div class="tl-card-header">
                  <span class="tl-time">{{ formatTimelineTime(item.matterTime) }}</span>
                  <span v-if="!ctId && item.ctName" class="tl-contact-name">{{ item.ctName }}</span>
                  <span v-if="item.repeatType && item.repeatType !== 'none' && item.repeatType !== 'null'" class="repeat-badge">{{ repeatLabel(item.repeatType) }}</span>
                  <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                  <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                  <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
                </div>
                <div class="tl-card-body">
                  <p class="tl-matter-text">{{ item.matter }}<span v-if="item.recurringInstance" class="recurring-icon" title="重复展开">↻</span></p>
                </div>
                <div class="tl-card-actions" @click.stop>
                  <button class="btn btn-sm btn-outline" @click="viewDetail(item.matterId)" title="查看详情">
                    <span v-html="$icons.detail"></span> 详情
                  </button>
                  <button
                    v-if="item.matterDelete === 0"
                    class="btn btn-sm btn-success"
                    @click="completeMatter(item.matterId)"
                    title="标记完成"
                  >
                    <span v-html="$icons.complete"></span> 完成
                  </button>
                  <button
                    v-if="item.matterDelete === 0"
                    class="btn btn-sm btn-warning"
                    @click="cancelMatter(item.matterId)"
                    title="取消事项"
                  >
                    <span v-html="$icons.cancel"></span> 取消
                  </button>
                  <button
                    v-if="item.matterDelete !== 0"
                    class="btn btn-sm btn-danger"
                    @click="hardDeleteMatter(item.matterId)"
                    title="删除"
                  >
                    <span v-html="$icons.trash"></span> 删除
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { confirm } from '../utils/confirm'

export default {
  name: 'MatterTimeline',
  data() {
    return {
      userId: '',
      ctId: '',
      matterList: []
    }
  },
  computed: {
    /** 时间线分组数据（按日期分组、时间倒序） */
    timelineGroups() {
      const grouped = {}
      const items = [...this.matterList]
      if (items.length === 0) return []
      items.sort((a, b) => {
        const ta = a.matterTime || ''
        const tb = b.matterTime || ''
        return tb.localeCompare(ta)
      })
      for (const item of items) {
        let dateKey = item.matterTime
        if (dateKey && dateKey.length >= 10) {
          dateKey = dateKey.substring(0, 10)
        } else {
          dateKey = '未知日期'
        }
        if (!grouped[dateKey]) grouped[dateKey] = []
        grouped[dateKey].push(item)
      }
      const sortedDates = Object.keys(grouped).sort((a, b) => {
        if (a === '未知日期') return 1
        if (b === '未知日期') return -1
        return b.localeCompare(a)
      })
      return sortedDates.map(date => ({ date, items: grouped[date] }))
    },
    timelineTotal() {
      return this.timelineGroups.reduce((sum, g) => sum + g.items.length, 0)
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    this.ctId = this.$route.query.ctId || ''
    this.loadMatters()
  },
  methods: {
    async loadMatters() {
      try {
        this.matterList = []
        // 时间线始终加载全部状态
        const statuses = [0, 1, 2]
        for (const s of statuses) {
          const r = this.ctId
            ? await api.getMattersByContact(this.ctId, s)
            : await api.getMattersByUser(this.userId, s)
          if (r.code === 200) {
            this.matterList.push(...(r.data || []))
          }
        }
        // 展开重复事项
        this.matterList = this.expandRecurringMatters(this.matterList)
      } catch (e) {
        console.error('加载事项失败:', e)
      }
    },

    /** 展开重复事项，为待完成的重复事项生成虚拟实例 */
    expandRecurringMatters(list) {
      const result = []
      const now = new Date()
      const maxEnd = new Date(now)
      maxEnd.setDate(maxEnd.getDate() + 30)

      for (const m of list) {
        result.push(m)
        const repeatType = m.repeatType
        if (!repeatType || repeatType === 'none' || repeatType === 'null') continue
        if (m.matterDelete !== 0) continue
        if (!m.matterTime || m.matterTime.length < 10) continue

        const startDate = new Date(m.matterTime.substring(0, 10))
        const repeatEnd = m.repeatEnd ? new Date(m.repeatEnd.substring(0, 10)) : null
        const effectiveEnd = repeatEnd && repeatEnd < maxEnd ? repeatEnd : maxEnd

        const timePart = m.matterTime.length >= 11 ? m.matterTime.substring(11) : '00:00:00'
        let cursor = new Date(startDate)
        let step = 0
        const maxSteps = 400

        while (step++ < maxSteps) {
          let next = null
          switch (repeatType) {
            case 'daily': next = new Date(cursor); next.setDate(next.getDate() + 1); break
            case 'weekly': next = new Date(cursor); next.setDate(next.getDate() + 7); break
            case 'monthly': next = new Date(cursor); next.setMonth(next.getMonth() + 1); break
            case 'yearly': next = new Date(cursor); next.setFullYear(next.getFullYear() + 1); break
            default: next = null
          }
          if (!next || next > effectiveEnd) break
          cursor = next
          const y = cursor.getFullYear()
          const mo = String(cursor.getMonth() + 1).padStart(2, '0')
          const d = String(cursor.getDate()).padStart(2, '0')
          result.push({
            ...m,
            matterTime: `${y}-${mo}-${d} ${timePart}`,
            recurringInstance: true
          })
        }
      }
      return result
    },

    repeatLabel(type) {
      const map = { daily: '每天', weekly: '每周', monthly: '每月', yearly: '每年' }
      return map[type] || type
    },

    /** 格式化日期头部（今天/昨天/N天前/完整日期） */
    formatDateHeader(dateStr) {
      if (!dateStr || dateStr === '未知日期') return '未知日期'
      const d = new Date(dateStr)
      const now = new Date()
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
      const target = new Date(d.getFullYear(), d.getMonth(), d.getDate())
      const diffDays = Math.floor((today - target) / (1000 * 60 * 60 * 24))

      if (diffDays === 0) return '今天'
      if (diffDays === 1) return '昨天'
      if (diffDays === -1) return '明天'
      if (diffDays > 0 && diffDays < 7) return `${diffDays}天前`

      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      const weekdays = ['日', '一', '二', '三', '四', '五', '六']
      const weekday = weekdays[d.getDay()]
      return `${year}年${month}月${day}日 周${weekday}`
    },

    /** 格式化时间（仅显示 HH:mm） */
    formatTimelineTime(timeStr) {
      if (!timeStr) return ''
      if (timeStr.length >= 16) return timeStr.substring(11, 16)
      return timeStr
    },

    viewDetail(matterId) {
      this.$router.push({ path: '/DetailMatter', query: { matterId } })
    },

    async completeMatter(matterId) {
      if (!await confirm.show('确定要将此事项标记为已完成吗？')) return
      try {
        const res = await api.completeMatter(matterId)
        if (res.code === 200) {
          toast.success('事项已完成')
          this.loadMatters()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
    },

    async cancelMatter(matterId) {
      if (!await confirm.show({ message: '确定要取消此事项吗？', type: 'warning' })) return
      try {
        const res = await api.cancelMatter(matterId)
        if (res.code === 200) {
          toast.success('事项已取消')
          this.loadMatters()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
    },

    async hardDeleteMatter(matterId) {
      if (!await confirm.show({ message: '永久删除后不可恢复，确定吗？', type: 'danger' })) return
      try {
        const res = await api.hardDeleteMatter(matterId)
        if (res.code === 200) {
          toast.success('已永久删除')
          this.loadMatters()
        } else {
          toast.error(res.message || '失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
    }
  }
}
</script>

<style scoped>
/* 时间线容器 */
.timeline-container {
  margin-top: 0;
}

/* 时间线统计 */
.timeline-stats {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-light);
}

/* 空状态 */
.timeline-empty {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted);
}
.timeline-empty p {
  margin: 16px 0;
  font-size: 15px;
}

/* 日期分组 */
.timeline-day-group {
  margin-bottom: 24px;
}
.timeline-date-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-light);
}
.timeline-date-badge {
  font-size: 15px;
  font-weight: 600;
  color: var(--theme-primary);
}
.timeline-date-count {
  font-size: 12px;
  color: var(--text-muted);
}

/* 时间线项目（垂直时间轴） */
.timeline-items {
  position: relative;
}
.timeline-item {
  display: flex;
  gap: 16px;
  margin-bottom: 4px;
}

/* 时间线列（竖线和圆点） */
.tl-line-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 24px;
  flex-shrink: 0;
  padding-top: 6px;
}
.tl-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2.5px solid;
  background: var(--bg-card);
  z-index: 1;
  flex-shrink: 0;
  transition: background 0.3s, border-color 0.3s;
}
.dot-pending { border-color: var(--theme-primary, #0078D4); }
.dot-cancelled { border-color: #f39c12; }
.dot-done { border-color: #27ae60; }
.tl-line {
  width: 2px;
  flex: 1;
  min-height: 20px;
  background: var(--border-light);
}

/* 内容卡片 */
.tl-card {
  flex: 1;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 12px 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: background 0.3s, border-color 0.3s, box-shadow 0.2s;
}
.tl-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.tl-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 6px;
}
.tl-time {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}
.tl-contact-name {
  font-size: 12px;
  font-weight: 500;
  color: var(--theme-primary);
  padding: 0 6px;
  background: var(--bg-card-alt);
  line-height: 20px;
  border-radius: 0;
}
.tl-card-body {
  margin-bottom: 8px;
}
.tl-matter-text {
  font-size: 14px;
  line-height: 1.5;
  color: var(--text-primary);
  word-break: break-word;
  margin: 0;
}
.tl-card-actions {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

/* 状态样式 */
.status-cancelled .tl-card {
  opacity: 0.65;
}
.status-cancelled .tl-matter-text,
.status-done .tl-matter-text {
  text-decoration: line-through;
}

/* 徽章 */
.badge { font-size: 11px; padding: 0 8px; line-height: 20px; display: inline-block; border-radius: 0; }
.badge-pending { background: var(--theme-primary, #0078D4); color: #fff; }
.badge-cancelled { background: #f39c12; color: #fff; }
.badge-done { background: #27ae60; color: #fff; }

/* 重复徽章 */
.repeat-badge {
  display: inline-block;
  font-size: 11px;
  padding: 0 6px;
  line-height: 20px;
  border-radius: 0;
  background: var(--theme-primary, #1a73e8);
  color: #fff;
  white-space: nowrap;
}

/* 重复图标 */
.recurring-icon {
  display: inline-block;
  margin-left: 4px;
  font-size: 13px;
  color: var(--theme-primary);
  opacity: 0.7;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .tl-card {
    padding: 10px 12px;
  }
  .tl-card-actions .btn .btn-text {
    display: none;
  }
}
</style>
