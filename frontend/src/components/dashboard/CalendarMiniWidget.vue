<template>
  <div class="calendar-mini-widget" ref="widgetRef">
    <div class="section-title">
      <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>日历预览</span>
      <button class="btn btn-sm btn-outline" @click.stop="goToCalendar">详情</button>
    </div>

    <!-- 月份导航 -->
    <div class="cal-header">
      <button class="cal-nav-btn" @click="prevMonth" title="上个月">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
      </button>
      <span class="cal-title">{{ year }} 年 {{ month }} 月</span>
      <button class="cal-nav-btn" @click="nextMonth" title="下个月">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
      </button>
    </div>

    <!-- 星期头 -->
    <div class="cal-weekdays">
      <span v-for="d in weekDays" :key="d" class="cal-weekday">{{ d }}</span>
    </div>

    <!-- 日期网格 -->
    <div class="cal-grid">
      <div
        v-for="(day, idx) in dayCells"
        :key="idx"
        class="cal-cell"
        :class="dayClasses(day)"
        @click="onDayClick(day, $event)"
      >
        <span class="cal-day-num">{{ day.text }}</span>
        <div v-if="day.matters && day.matters.length > 0" class="cal-dots">
          <span
            v-for="(m, mi) in day.matters.slice(0, 3)"
            :key="mi"
            class="cal-dot"
            :class="{ 'cal-dot-done': m.matterDelete === 2, 'cal-dot-cancelled': m.matterDelete === 1 }"
          ></span>
        </div>
      </div>
    </div>

    <!-- 选中日期的事项弹窗 -->
    <Teleport to="body">
      <Transition name="folder-expand">
        <div v-if="selectedDay" class="folder-overlay" @click.self="selectedDay = null">
          <div
            class="folder-card day-matters-card"
            :class="{ 'lg-glass-folder': themeStore.themeMode === 'liquidGlass' }"
            :style="folderOriginStyle"
            ref="folderCardRef"
            @click.stop
          >
            <div class="folder-header">
              <span class="folder-title">{{ selectedDayText }}</span>
              <button class="folder-close-btn" @click="selectedDay = null" title="关闭">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
              </button>
            </div>
            <div v-if="selectedMatters.length === 0" class="empty-hint" style="padding:20px 0;">
              当天没有事项
            </div>
            <div v-else class="day-matters-list">
              <div
                v-for="m in selectedMatters"
                :key="m.matterId"
                class="day-matter-item"
                :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
                @click="goToMatter(m)"
              >
                <div class="day-matter-status" :class="'matter-status-' + (m.matterDelete || 0)"></div>
                <div class="day-matter-info">
                  <div class="day-matter-text">{{ m.matter }}</div>
                  <div class="day-matter-meta">
                    <span>{{ m.matterTime ? m.matterTime.substring(11, 16) : '' }}</span>
                    <span v-if="m.ctName" class="day-matter-contact"> · {{ m.ctName }}</span>
                  </div>
                </div>
                <span v-if="m.matterDelete === 0" class="day-matter-badge pending">待办</span>
                <span v-else-if="m.matterDelete === 2" class="day-matter-badge done">已完成</span>
                <span v-else class="day-matter-badge cancelled">已取消</span>
              </div>
            </div>
            <div v-if="selectedMatters.length > 0" class="folder-footer">
              <button class="btn btn-primary folder-footer-btn" @click="goToCalendar">详情</button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script>
import api from '../../api'
import { theme } from '../../store/theme'

const WEEK_DAYS = ['日', '一', '二', '三', '四', '五', '六']

export default {
  name: 'CalendarMiniWidget',
  props: {
    settings: { type: Object, default: () => ({}) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    const now = new Date()
    return {
      themeStore: theme,
      userId: '',
      year: now.getFullYear(),
      month: now.getMonth() + 1,
      matters: [],
      selectedDay: null,
      selectedDateStr: null,
      selectedDayMatters: [],
      folderOriginStyle: {}
    }
  },
  computed: {
    weekDays() {
      return this.widthLevel === 'short' && !this.isMobile
        ? WEEK_DAYS.map(d => ({'日':'日','一':'一','二':'二','三':'三','四':'四','五':'五','六':'六'}[d]))
        : WEEK_DAYS
    },
    dayCells() {
      const firstDay = new Date(this.year, this.month - 1, 1).getDay()
      const daysInMonth = new Date(this.year, this.month, 0).getDate()
      const today = new Date()
      const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`

      // 按日期分组事项
      const mattersByDate = {}
      this.matters.forEach(m => {
        if (!m.matterTime) return
        const dateKey = m.matterTime.substring(0, 10)
        if (!mattersByDate[dateKey]) mattersByDate[dateKey] = []
        mattersByDate[dateKey].push(m)
      })

      const cells = []
      // 空白占位
      for (let i = 0; i < firstDay; i++) {
        cells.push({ text: '', empty: true })
      }
      // 日期
      for (let d = 1; d <= daysInMonth; d++) {
        const dateStr = `${this.year}-${String(this.month).padStart(2, '0')}-${String(d).padStart(2, '0')}`
        cells.push({
          text: d,
          fullDate: dateStr,
          isToday: dateStr === todayStr,
          isPast: dateStr < todayStr,
          matters: mattersByDate[dateStr] || []
        })
      }
      return cells
    },
    selectedDayText() {
      if (!this.selectedDateStr) return ''
      const d = new Date(this.selectedDateStr)
      const weekDay = WEEK_DAYS[d.getDay()]
      return `${this.selectedDateStr} 星期${weekDay}`
    },
    selectedMatters() {
      if (!this.selectedDateStr) return []
      return this.matters.filter(m => m.matterTime && m.matterTime.startsWith(this.selectedDateStr))
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    this.loadMatters()
  },
  methods: {
    loadMatters() {
      if (!this.userId) return
      api.getCalendarMatters(this.userId, this.year, this.month)
        .then(res => {
          if (res?.data && Array.isArray(res.data)) {
            this.matters = res.data
          }
        })
        .catch(() => {})
    },
    prevMonth() {
      if (this.month === 1) {
        this.year--
        this.month = 12
      } else {
        this.month--
      }
      this.selectedDay = null
      this.loadMatters()
    },
    nextMonth() {
      if (this.month === 12) {
        this.year++
        this.month = 1
      } else {
        this.month++
      }
      this.selectedDay = null
      this.loadMatters()
    },
    dayClasses(day) {
      return {
        'cal-cell-empty': day.empty,
        'cal-cell-today': day.isToday,
        'cal-cell-past': day.isPast,
        'cal-cell-has-matters': day.matters && day.matters.length > 0
      }
    },
    onDayClick(day, e) {
      if (day.empty) return
      this.selectedDateStr = day.fullDate
      this.selectedDay = day
      if (e && e.clientX != null) {
        this.$nextTick(() => {
          const card = this.$refs.folderCardRef
          if (!card) return
          const rect = card.getBoundingClientRect()
          const ox = ((e.clientX - rect.left) / rect.width * 100).toFixed(2)
          const oy = ((e.clientY - rect.top) / rect.height * 100).toFixed(2)
          this.folderOriginStyle = {
            '--folder-origin-x': ox + '%',
            '--folder-origin-y': oy + '%'
          }
        })
      }
    },
    goToCalendar() {
      this.$router.push('/Calendar')
    },
    goToMatter(m) {
      this.$router.push({ path: '/DetailMatter', query: { matterId: m.matterId } })
    }
  }
}
</script>

<style scoped>
.calendar-mini-widget {
  height: 100%;
  min-height: 280px;
  display: flex;
  flex-direction: column;
  cursor: default;
  position: relative;
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  gap: 8px;
}
.section-title > span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  min-width: 0;
}
.section-title > button {
  flex-shrink: 0;
}
.empty-hint {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
  padding: 20px 0;
}

/* 月份导航 */
.cal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 2px;
  gap: 4px;
  overflow: hidden;
}
.cal-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  min-width: 0;
}
.cal-nav-btn {
  flex-shrink: 0;
  background: none;
  border: none;
  cursor: pointer;
  color: var(--text-muted);
  padding: 4px 6px;
  display: flex;
  align-items: center;
  transition: color 0.15s;
}
.cal-nav-btn:hover { color: var(--theme-primary); }

/* 星期头 */
.cal-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  font-size: 11px;
  color: var(--text-muted);
  padding: 2px 0;
}

/* 日期网格 */
.cal-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 1px;
  flex: 1;
  align-content: start;
}
.cal-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 3px 0;
  cursor: pointer;
  border-radius: 6px;
  min-height: 32px;
  position: relative;
  transition: background 0.12s;
}
.cal-cell:hover:not(.cal-cell-empty) {
  background: var(--bg-card-alt);
}
.cal-cell-empty {
  cursor: default;
}
.cal-cell-today .cal-day-num {
  background: var(--theme-primary);
  color: #fff;
  border-radius: 50%;
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}
.cal-cell-past:not(.cal-cell-today) .cal-day-num {
  opacity: 0.5;
}
.cal-day-num {
  font-size: 12px;
  color: var(--text-primary);
  line-height: 1;
}

/* 事项小圆点 */
.cal-dots {
  display: flex;
  gap: 2px;
  margin-top: 1px;
  justify-content: center;
  flex-wrap: wrap;
  max-width: 22px;
}
.cal-dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--theme-primary);
  flex-shrink: 0;
}
.cal-dot-done {
  background: var(--success, #34a853);
}
.cal-dot-cancelled {
  background: var(--text-muted);
}

/* 选中日期事项弹窗 */
.day-matters-card {
  max-width: 380px;
  width: 88vw;
}
.day-matters-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 4px 0;
}
.day-matter-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.12s;
}
.day-matter-item:hover {
  background: var(--bg-card-alt);
}
.day-matter-status {
  width: 4px;
  height: 28px;
  border-radius: 2px;
  flex-shrink: 0;
}
.matter-status-0 { background: var(--theme-primary); }
.matter-status-1 { background: var(--text-muted); }
.matter-status-2 { background: var(--success, #34a853); }
.day-matter-info {
  flex: 1;
  min-width: 0;
}
.day-matter-text {
  font-size: 13px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.day-matter-meta {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 1px;
}
.day-matter-contact {
  font-size: 11px;
}
.day-matter-badge {
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 10px;
  flex-shrink: 0;
}
.day-matter-badge.pending {
  background: rgba(26, 115, 232, 0.12);
  color: var(--theme-primary);
}
.day-matter-badge.done {
  background: rgba(52, 168, 83, 0.12);
  color: var(--success, #34a853);
}
.day-matter-badge.cancelled {
  background: rgba(128, 128, 128, 0.12);
  color: var(--text-muted);
}

/* ========== 文件夹覆盖层 ========== */
.folder-overlay {
  position: fixed;
  inset: 0;
  z-index: 10000;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}
.folder-card {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 16px 20px;
  min-width: 320px;
  max-width: 500px;
  width: 90vw;
  animation: folder-in 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}
.folder-card.lg-glass-folder {
  position: relative;
  background: rgba(255,255,255,calc(0.58 * var(--glass-opacity-scale)));
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  border-radius: 28px !important;
  border: 1px solid transparent !important;
  background-clip: padding-box;
  box-shadow:
    0 8px 56px rgba(0,0,0,0.06),
    0 2px 8px rgba(0,0,0,0.03),
    inset 0 1px 0 rgba(255,255,255,0.95),
    inset 1px 0 0 rgba(255,255,255,0.45),
    inset 0 -1px 0 rgba(0,0,0,0.03),
    inset -1px 0 0 rgba(0,0,0,0.015);
  transition: transform 0.5s cubic-bezier(0.22, 0.61, 0.36, 1),
              box-shadow 0.5s cubic-bezier(0.22, 0.61, 0.36, 1);
  transform: translateZ(0);
  will-change: transform;
}
.folder-card.lg-glass-folder > * {
  position: relative;
  z-index: 2;
}
.folder-card.lg-glass-folder::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 28px;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255,255,255,0.75) 0%,
    rgba(255,255,255,0.35) 20%,
    rgba(255,255,255,0.06) 45%,
    rgba(0,0,0,0.04) 70%,
    rgba(0,0,0,0.1) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
.folder-card.lg-glass-folder::after {
  content: '';
  position: absolute;
  top: -25%;
  left: 8%;
  width: 50%;
  height: 80%;
  background: radial-gradient(ellipse at center,
    rgba(255,255,255,0.3) 0%,
    rgba(255,255,255,0.08) 35%,
    transparent 65%);
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
  transform: rotate(-6deg);
}
.folder-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 12px;
  flex-shrink: 0;
}
.folder-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--text-primary, #1a1a2e);
}
.folder-header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}
.folder-close-btn {
  background: none;
  border: none;
  color: var(--text-muted, #999);
  cursor: pointer;
  padding: 6px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s, color 0.2s;
}
.folder-close-btn:hover {
  background: rgba(0,0,0,0.06);
  color: var(--text-primary);
}
.folder-footer {
  flex-shrink: 0;
  margin-top: 14px;
  padding-top: 12px;
}
.folder-footer-btn {
  width: 100%;
}
@keyframes folder-in {
  from {
    opacity: 0;
    transform: scale(0.85) translateY(10px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
</style>

<style>
.dark-mode .cal-cell:hover:not(.cal-cell-empty) {
  background: rgba(255,255,255,0.05);
}
.dark-mode .day-matter-item:hover {
  background: rgba(255,255,255,0.05);
}

/* ── Metro 主题：文件夹 ── */
.theme-metro .folder-card {
  border-radius: 0 !important;
  border: 2px solid var(--theme-primary) !important;
  box-shadow: none !important;
  background: var(--bg-card,#fff) !important;
}
.theme-metro .folder-card.lg-glass-folder {
  background: var(--bg-card,#fff) !important;
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
}
.theme-metro .folder-close-btn {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
  background: transparent !important;
}
.theme-metro .folder-close-btn:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
  border-color: var(--theme-primary) !important;
}
.theme-metro .folder-header {
  border-bottom-color: var(--theme-primary) !important;
}
.theme-metro .folder-footer-btn {
  border-radius: 0 !important;
}

/* ── 液态玻璃主题：文件夹按钮 ── */
.theme-liquid-glass .folder-close-btn {
  background: rgba(255,255,255,0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: var(--text-secondary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.6), 0 2px 8px rgba(0,0,0,0.05);
}
.theme-liquid-glass .folder-close-btn:hover {
  background: rgba(255,255,255,0.5);
  color: var(--text-primary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), 0 4px 16px rgba(0,0,0,0.08);
}
.theme-liquid-glass.dark-mode .folder-close-btn {
  background: rgba(255,255,255,0.06);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 2px 8px rgba(0,0,0,0.3);
}
.theme-liquid-glass.dark-mode .folder-close-btn:hover {
  background: rgba(255,255,255,0.1);
  color: #eee;
}

/* ── 手机模式 ── */
@media (max-width: 768px) {
  .folder-card {
    border-radius: 16px;
    padding: 18px;
    min-width: 280px;
  }
}
</style>
