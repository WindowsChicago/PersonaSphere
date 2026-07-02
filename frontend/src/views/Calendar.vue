<template>
  <div class="page-container calendar-page" :class="{ 'is-liquid': isLiquid }">
    <div class="card calendar-card">

      <!-- ══════ 顶部工具栏 ══════ -->
      <div class="calendar-toolbar">
        <div class="toolbar-left">
          <button class="btn btn-sm btn-secondary" @click="goToday" title="回到今天">今天</button>
            <button class="btn btn-icon-only" @click="prevNav" title="上一步">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
            </button>
            <button class="btn btn-icon-only" @click="nextNav" title="下一步">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </button>
          <h2 class="calendar-title">{{ pageTitle }}</h2>
        </div>
        <div class="toolbar-right">
          <div class="view-toggle">
            <button class="toggle-btn" :class="{ active: viewMode === 'year' }" @click="switchView('year')">年</button>
            <button class="toggle-btn" :class="{ active: viewMode === 'month' }" @click="switchView('month')">月</button>
            <button class="toggle-btn" :class="{ active: viewMode === 'week' }" @click="switchView('week')">周</button>
          </div>
        </div>
      </div>

      <!-- ══════ 年视图：4×3 缩略月历 ══════ -->
      <div v-if="viewMode === 'year'" class="year-view">
        <div
          v-for="m in 12"
          :key="m"
          class="year-month-card"
          :class="{ 'is-current': year === currentYear && m === currentMonth }"
          @click="goToMonth(m)"
        >
          <div class="ym-header">
            <span class="ym-month">{{ m }}月</span>
            <span class="ym-count">{{ getMonthMatterCount(m) }}项</span>
          </div>
          <div class="ym-grid">
            <div
              v-for="d in getMonthDays(year, m)"
              :key="d.day"
              class="ym-cell"
              :class="{
                'ym-today': d.isToday,
                'ym-has': d.hasMatter,
                'ym-weekend': d.isWeekend
              }"
            >
              <span v-if="d.day <= 7 || d.isToday" class="ym-num">{{ d.day }}</span>
              <span v-if="d.hasMatter && d.day > 7" class="ym-dot">·</span>
            </div>
          </div>
        </div>
      </div>

      <!-- ══════ 月历视图 ══════ -->
      <template v-if="viewMode === 'month'">
        <div class="calendar-weekdays">
          <div v-for="day in weekdays" :key="day" class="weekday">{{ day }}</div>
        </div>
        <div class="calendar-grid">
          <div
            v-for="(day, idx) in calendarDays"
            :key="idx"
            class="calendar-cell"
            :class="{
              'other-month': !day.isCurrentMonth,
              'is-today': day.isToday,
              'is-weekend': day.isWeekend && day.isCurrentMonth,
              'has-matters': day.matters.length > 0
            }"
            @click="onDayClick(day)"
            @dragover.prevent="onDragOver"
            @drop="onDrop($event, day)"
          >
            <span class="cell-date">{{ day.day }}</span>
            <!-- 事项指示点（手机端精简） -->
            <div v-if="isMobile && day.matters.length > 0" class="cell-dots">
              <span
                v-for="m in Math.min(day.matters.length, 4)"
                :key="m"
                class="cell-dot"
                :class="'dot-' + day.matters[m - 1].matterDelete"
              ></span>
            </div>
            <!-- 桌面端事项列表 -->
            <div v-if="!isMobile" class="cell-matters">
              <div
                v-for="(matter, mi) in day.matters.slice(0, maxVisible)"
                :key="matter.matterId + '-' + (matter.recurringInstance ? mi : '')"
                class="cell-matter"
                :class="['status-' + matter.matterDelete, { 'is-recurring': matter.recurringInstance }]"
                :title="matter.matter + ' - ' + matter.ctName"
                draggable="true"
                @dragstart="onDragStart($event, matter)"
                @click.stop="onMatterClick(matter)"
              >
                <span class="matter-dot"></span>
                <span class="matter-text">{{ matter.matter }}</span>
                <span v-if="matter.recurringInstance" class="recurring-icon" title="重复事项">↻</span>
              </div>
              <div v-if="day.matters.length > maxVisible" class="cell-more">
                +{{ day.matters.length - maxVisible }} 更多
              </div>
            </div>
          </div>
        </div>
      </template>

      <!-- ══════ 周历视图 ══════ -->
      <div v-else-if="viewMode === 'week'" class="week-view">
        <div class="week-grid">
          <div
            v-for="(day, idx) in weekDays"
            :key="idx"
            class="week-cell"
            :class="{ 'is-today': day.isToday, 'is-weekend': day.isWeekend }"
            @click="onDayClick(day)"
            @dragover.prevent="onDragOver"
            @drop="onDrop($event, day)"
          >
            <div class="week-cell-header">
              <span class="week-day-name">{{ weekdaysShort[day.weekday] }}</span>
              <span class="week-date-num" :class="{ 'today-badge': day.isToday }">{{ day.day }}</span>
            </div>
            <div class="week-cell-matters" v-if="day.matters.length > 0">
              <div
                v-for="(matter, mi) in day.matters"
                :key="matter.matterId + '-' + (matter.recurringInstance ? mi : '')"
                class="week-matter"
                :class="['status-' + matter.matterDelete, { 'is-recurring': matter.recurringInstance }]"
                :title="matter.matter + ' - ' + matter.ctName"
                draggable="true"
                @dragstart="onDragStart($event, matter)"
                @click.stop="onMatterClick(matter)"
              >
                <span class="wm-time">{{ formatTime(matter.matterTime) }}</span>
                <span class="wm-text">{{ matter.matter }}<span v-if="matter.recurringInstance" class="recurring-icon" title="重复事项">↻</span></span>
                <span class="wm-contact">{{ matter.ctName }}</span>
              </div>
            </div>
            <div v-else class="week-cell-empty">无事项</div>
          </div>
        </div>
      </div>

      <!-- ══════ 加载指示 ══════ -->
      <div v-if="loading" class="calendar-loading">
        <div class="loading-spinner"></div>
      </div>
    </div>

    <!-- ══════ 事项预览弹窗 ══════ -->
    <Transition name="modal-fade">
      <div v-if="showDetail" class="modal-overlay preview-overlay" style="z-index: 1100" @click.self="showDetail = false">
        <div class="modal-card">
          <div class="modal-header">
            <h3>
              <span class="modal-status-dot" :class="'dot-' + (detailMatter?.matterDelete ?? 0)"></span>
              事项预览
            </h3>
            <button class="btn-close" @click="showDetail = false">&times;</button>
          </div>
          <div class="modal-body" v-if="detailMatter">
            <div class="detail-row">
              <span class="detail-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7"/></svg>
              </span>
              <div class="detail-content">
                <span class="detail-label">联系人</span>
                <span class="detail-value">{{ detailMatter.ctName }}</span>
              </div>
            </div>
            <div class="detail-row">
              <span class="detail-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
              </span>
              <div class="detail-content">
                <span class="detail-label">时间</span>
                <span class="detail-value">{{ detailMatter.matterTime }}</span>
              </div>
            </div>
            <div class="detail-row">
              <span class="detail-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
              </span>
              <div class="detail-content">
                <span class="detail-label">内容</span>
                <span class="detail-value">{{ detailMatter.matter }}</span>
              </div>
            </div>
            <div class="detail-row">
              <span class="detail-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
              </span>
              <div class="detail-content">
                <span class="detail-label">状态</span>
                <span class="detail-value">
                  <span class="status-badge" :class="'badge-' + statusClass(detailMatter.matterDelete)">
                    {{ statusText(detailMatter.matterDelete) }}
                  </span>
                </span>
              </div>
            </div>
            <div class="detail-row" v-if="detailMatter.repeatType && detailMatter.repeatType !== 'none'">
              <span class="detail-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>
              </span>
              <div class="detail-content">
                <span class="detail-label">重复</span>
                <span class="detail-value">{{ repeatText(detailMatter.repeatType) }}</span>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-primary btn-sm" @click="goToDetail">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
              编辑事项
            </button>
            <button class="btn btn-secondary btn-sm" @click="showDetail = false">关闭</button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- ══════ 手机端：某日事项列表弹窗 ══════ -->
    <Transition name="modal-fade">
      <div v-if="showDayDetail && selectedDay" class="modal-overlay preview-overlay" :class="{ 'modal-mobile-bottom': isMobile }" @click.self="showDayDetail = false">
        <div class="modal-card day-detail-card" :class="{ 'is-mobile': isMobile }">
          <div class="modal-header">
            <h3>{{ selectedDay.month }}月{{ selectedDay.day }}日 的事项</h3>
            <button class="btn-close" @click="showDayDetail = false">&times;</button>
          </div>
          <div class="modal-body">
            <div v-if="selectedDay.matters.length === 0" class="day-empty">
              <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" opacity="0.3"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="16"/><line x1="8" y1="12" x2="16" y2="12"/></svg>
              <p>该日暂无事项</p>
            </div>
            <div v-else class="day-matter-list">
              <div
                v-for="(matter, mi) in selectedDay.matters"
                :key="matter.matterId + '-' + (matter.recurringInstance ? mi : '')"
                class="day-matter-item"
                :class="['status-' + matter.matterDelete, { 'is-recurring': matter.recurringInstance }]"
                @click="onMatterClick(matter)"
              >
                <span class="dm-status-dot" :class="'dot-' + matter.matterDelete"></span>
                <div class="dm-info">
                  <span class="dm-time">{{ formatTime(matter.matterTime) }}</span>
                  <span class="dm-text">{{ matter.matter }}</span>
                </div>
                <span class="dm-contact">{{ matter.ctName }}</span>
                <span v-if="matter.recurringInstance" class="recurring-icon" title="重复事项">↻</span>
                <svg class="dm-arrow" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-primary btn-sm" @click="addMatterForDay">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
              添加事项
            </button>
            <button class="btn btn-secondary btn-sm" @click="showDayDetail = false">关闭</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { theme } from '../store/theme'

export default {
  name: 'CalendarView',
  data() {
    return {
      userId: '',
      year: 0,
      month: 0,
      viewMode: 'month',
      matters: [],
      yearMatters: [],
      weekStart: null,
      showDetail: false,
      detailMatter: null,
      showDayDetail: false,
      selectedDay: null,
      draggedMatter: null,
      loading: false,
      windowWidth: window.innerWidth,
      weekdays: ['日', '一', '二', '三', '四', '五', '六'],
      weekdaysShort: ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    }
  },
  computed: {
    isMobile() {
      return this.windowWidth < 768
    },
    isDark() {
      return theme.darkMode
    },
    isLiquid() {
      return theme.themeMode === 'liquidGlass'
    },
    currentYear() {
      return new Date().getFullYear()
    },
    currentMonth() {
      return new Date().getMonth() + 1
    },
    pageTitle() {
      if (this.viewMode === 'year') return `${this.year}年`
      if (this.viewMode === 'month') return `${this.year}年${this.month}月`
      return this.weekRangeText
    },
    firstDayOfMonth() {
      return new Date(this.year, this.month - 1, 1)
    },
    lastDayOfMonth() {
      return new Date(this.year, this.month, 0)
    },
    calendarDays() {
      const first = this.firstDayOfMonth
      const last = this.lastDayOfMonth
      const startWeekday = first.getDay()
      const daysInMonth = last.getDate()
      const today = new Date()
      const todayStr = this._dateStr(today)
      const days = []
      const prevLast = new Date(this.year, this.month - 1, 0)
      const prevDays = prevLast.getDate()
      for (let i = startWeekday - 1; i >= 0; i--) {
        days.push(this._makeDay(this.year, this.month - 1, prevDays - i, false, todayStr))
      }
      for (let d = 1; d <= daysInMonth; d++) {
        days.push(this._makeDay(this.year, this.month, d, true, todayStr))
      }
      const remaining = 42 - days.length
      for (let d = 1; d <= remaining; d++) {
        days.push(this._makeDay(this.year, this.month + 1, d, false, todayStr))
      }
      return days
    },
    weekDays() {
      const start = new Date(this.weekStart)
      const today = new Date()
      const todayStr = this._dateStr(today)
      const days = []
      for (let i = 0; i < 7; i++) {
        const d = new Date(start)
        d.setDate(start.getDate() + i)
        days.push(this._makeDay(d.getFullYear(), d.getMonth() + 1, d.getDate(), true, todayStr))
      }
      return days
    },
    weekRangeText() {
      if (!this.weekDays.length) return ''
      const f = this.weekDays[0]
      const l = this.weekDays[6]
      return `${f.month}/${f.day} - ${l.month}/${l.day}`
    },
    maxVisible() {
      return this.isMobile ? 2 : 3
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) { this.$router.push('/Login'); return }
    const now = new Date()
    this.year = now.getFullYear()
    this.month = now.getMonth() + 1
    this.weekStart = this._getWeekStart(now)
    this.loadData()
    this._onResize = () => { this.windowWidth = window.innerWidth }
    window.addEventListener('resize', this._onResize)
  },
  beforeDestroy() {
    if (this._onResize) window.removeEventListener('resize', this._onResize)
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await api.getCalendarMatters(this.userId, this.year, this.month)
        if (res.code === 200) this.matters = res.data || []
        else this.matters = []
      } catch (e) {
        console.error('加载日历数据失败:', e)
        this.matters = []
      } finally {
        this.loading = false
      }
    },
    async loadYearData() {
      this.loading = true
      try {
        const promises = []
        for (let m = 1; m <= 12; m++) {
          promises.push(api.getCalendarMatters(this.userId, this.year, m))
        }
        const results = await Promise.all(promises)
        this.yearMatters = results.map(r => (r.code === 200 ? (r.data || []) : []))
      } catch (e) {
        console.error('加载年视图数据失败:', e)
        this.yearMatters = Array(12).fill([])
      } finally {
        this.loading = false
      }
    },
    switchView(mode) {
      this.viewMode = mode
      if (mode === 'year') this.loadYearData()
      else this.loadData()
    },
    goToMonth(m) {
      this.month = m
      this.viewMode = 'month'
      this.loadData()
    },
    _dateStr(date) {
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    },
    _makeDay(year, month, day, isCurrentMonth, todayStr) {
      const date = new Date(year, month - 1, day)
      const dateStr = this._dateStr(date)
      const weekday = date.getDay()
      return {
        year, month, day, dateStr, isCurrentMonth,
        isToday: dateStr === todayStr,
        isWeekend: weekday === 0 || weekday === 6,
        weekday,
        matters: this.getMattersForDate(dateStr)
      }
    },
    _getWeekStart(date) {
      const d = new Date(date)
      const day = d.getDay()
      d.setDate(d.getDate() - day + (day === 0 ? -6 : 1))
      d.setHours(0, 0, 0, 0)
      return d
    },
    getMattersForDate(dateStr) {
      return this.matters.filter(m => (m.matterTime || '').substring(0, 10) === dateStr)
    },
    getMonthDays(year, month) {
      const total = new Date(year, month, 0).getDate()
      const today = new Date()
      const todayStr = this._dateStr(today)
      const monthData = this.yearMatters[month - 1] || []
      const days = []
      for (let d = 1; d <= total; d++) {
        const date = new Date(year, month - 1, d)
        const dateStr = this._dateStr(date)
        days.push({
          day: d,
          isToday: dateStr === todayStr,
          isWeekend: date.getDay() === 0 || date.getDay() === 6,
          hasMatter: monthData.some(m => (m.matterTime || '').substring(0, 10) === dateStr)
        })
      }
      return days
    },
    getMonthMatterCount(month) {
      return (this.yearMatters[month - 1] || []).length
    },
    prevNav() {
      if (this.viewMode === 'year') {
        this.year--
        this.loadYearData()
      } else if (this.viewMode === 'month') {
        if (this.month === 1) { this.year--; this.month = 12 }
        else this.month--
        this.loadData()
      } else if (this.viewMode === 'week') {
        const d = new Date(this.weekStart)
        d.setDate(d.getDate() - 7)
        this.weekStart = d
        this._syncMonthFromWeek()
      }
    },
    nextNav() {
      if (this.viewMode === 'year') {
        this.year++
        this.loadYearData()
      } else if (this.viewMode === 'month') {
        if (this.month === 12) { this.year++; this.month = 1 }
        else this.month++
        this.loadData()
      } else if (this.viewMode === 'week') {
        const d = new Date(this.weekStart)
        d.setDate(d.getDate() + 7)
        this.weekStart = d
        this._syncMonthFromWeek()
      }
    },
    goToday() {
      const now = new Date()
      if (this.viewMode === 'year') {
        this.year = now.getFullYear()
        this.loadYearData()
        return
      }
      this.year = now.getFullYear()
      this.month = now.getMonth() + 1
      this.weekStart = this._getWeekStart(now)
      this.loadData()
    },
    _syncMonthFromWeek() {
      const mid = new Date(this.weekStart)
      mid.setDate(mid.getDate() + 3)
      if (mid.getFullYear() !== this.year || (mid.getMonth() + 1) !== this.month) {
        this.year = mid.getFullYear()
        this.month = mid.getMonth() + 1
        this.loadData()
      }
    },
    onDragStart(e, matter) {
      this.draggedMatter = matter
      e.dataTransfer.effectAllowed = 'move'
      e.dataTransfer.setData('text/plain', matter.matterId)
    },
    onDragOver(e) {
      e.dataTransfer.dropEffect = 'move'
    },
    async onDrop(e, day) {
      if (!this.draggedMatter) return
      const matter = this.draggedMatter
      this.draggedMatter = null
      const oldTime = matter.matterTime || ''
      if (oldTime.substring(0, 10) === day.dateStr) return
      const timePart = oldTime.length >= 16 ? oldTime.substring(11) : '10:00:00'
      const newDateTime = day.dateStr + ' ' + timePart
      try {
        const res = await api.updateMatterTime(matter.matterId, newDateTime)
        if (res.code === 200) {
          toast.success('事项时间已更新')
          this.loadData()
        } else {
          toast.error(res.message || '更新失败')
        }
      } catch (e) {
        toast.error('更新失败，请检查服务器连接')
      }
    },
    onDayClick(day) {
      if (this.isMobile && this.viewMode === 'month') {
        this.selectedDay = day
        this.showDayDetail = true
        return
      }
      this.$router.push({ path: '/AddMatter', query: { date: day.dateStr } })
    },
    addMatterForDay() {
      if (this.selectedDay) {
        const date = this.selectedDay.dateStr
        this.showDayDetail = false
        this.$router.push({ path: '/AddMatter', query: { date } })
      }
    },
    onMatterClick(matter) {
      this.detailMatter = matter
      this.showDetail = true
    },
    goToDetail() {
      if (this.detailMatter) {
        this.showDetail = false
        this.$router.push({ path: '/DetailMatter', query: { matterId: this.detailMatter.matterId } })
      }
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      return timeStr.substring(11, 16)
    },
    statusClass(s) {
      if (s === 0) return 'pending'
      if (s === 1) return 'cancelled'
      if (s === 2) return 'done'
      return ''
    },
    statusText(s) {
      if (s === 0) return '待完成'
      if (s === 1) return '已取消'
      if (s === 2) return '已完成'
      return '未知'
    },
    repeatText(type) {
      const map = { daily: '每天', weekly: '每周', monthly: '每月', yearly: '每年' }
      return map[type] || type
    }
  }
}
</script>

<style scoped>
/* ════════════════════════════════════════════
   日历页面 — 全局样式
   使用 CSS 变量适配 Metro / Liquid Glass 两套主题
   ════════════════════════════════════════════ */
.calendar-page {
  max-width: 1100px;
  margin: 0 auto;
}
.calendar-card {
  padding: 20px;
  position: relative;
}

/* ── 加载指示器 ── */
.calendar-loading {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(128,128,128,0.08);
  border-radius: 0;
  z-index: 5;
}
.loading-spinner {
  width: 28px;
  height: 28px;
  border: 3px solid var(--border-light);
  border-top-color: var(--theme-primary);
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* ══════ 工具栏 ══════ */
.calendar-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 8px;
}
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 6px;
}
.calendar-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 0 4px;
  white-space: nowrap;
  color: var(--text-primary);
}
.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}
.view-toggle {
  display: flex;
  border: 1px solid var(--border-color);
  border-radius: 0;
  overflow: hidden;
  background: var(--bg-card);
}
.toggle-btn {
  padding: 5px 16px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  transition: all 0.2s ease;
  position: relative;
}
.toggle-btn:not(:last-child)::after {
  content: '';
  position: absolute;
  right: 0;
  top: 20%;
  height: 60%;
  width: 1px;
  background: var(--border-color);
}
.toggle-btn.active {
  background: var(--theme-primary);
  color: #fff;
  border-radius: 0;
}
.toggle-btn.active::after { display: none; }
.toggle-btn:not(.active):hover {
  color: var(--theme-primary);
  background: var(--theme-primary-glass);
}

/* ── 导航箭头按钮（← →） ── */
.btn-icon-only {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  border: 1px solid transparent;
  background: transparent;
  cursor: pointer;
  border-radius: 0;
  color: var(--text-secondary);
  flex-shrink: 0;
  transition: background 0.15s, color 0.15s, border-color 0.15s;
}
.btn-icon-only:hover {
  background: var(--bg-card-alt);
  color: var(--text-primary);
  border-color: var(--border-light);
}

/* ══════ 星期行 ══════ */
.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  font-weight: 600;
  font-size: 13px;
  color: var(--text-muted);
  padding: 8px 0;
  border-bottom: 1px solid var(--border-light);
  margin-bottom: 4px;
}

/* ══════ 月历网格 ══════ */
.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 2px;
}
.calendar-cell {
  min-height: 90px;
  padding: 4px 5px;
  border: 1px solid var(--border-light);
  border-radius: 0;
  cursor: pointer;
  transition: all 0.15s ease;
  background: var(--bg-card);
}
.calendar-cell:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  box-shadow: 0 0 0 1px var(--theme-primary);
}
.calendar-cell.other-month {
  opacity: 0.3;
  pointer-events: none;
}
.calendar-cell.is-today {
  border-color: var(--theme-primary);
  background: var(--theme-primary-glass);
}
.calendar-cell.is-weekend {
  background: var(--bg-card-alt);
}

/* ── 日期数字 ── */
.cell-date {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 500;
  width: 26px;
  height: 26px;
  margin-bottom: 2px;
  border-radius: 0;
  color: var(--text-primary);
}
.is-today .cell-date {
  background: var(--theme-primary);
  color: #fff;
  font-weight: 700;
}

/* ── 手机端：事项指示点 ── */
.cell-dots {
  display: flex;
  gap: 3px;
  flex-wrap: wrap;
  padding: 2px 0;
}
.cell-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--theme-primary);
}
.cell-dot.dot-1 { background: #e53935; }
.cell-dot.dot-2 { background: #43a047; }

/* ── 桌面端：事项列表 ── */
.cell-matters {
  display: flex;
  flex-direction: column;
  gap: 1px;
}
.cell-matter {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 5px;
  border-radius: 0;
  font-size: 11px;
  cursor: grab;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  background: var(--theme-primary-glass);
  color: var(--theme-primary);
  transition: all 0.15s;
  border-left: 2px solid var(--theme-primary);
}
.cell-matter:hover {
  background: var(--theme-primary-glass-heavy);
  transform: translateX(1px);
}
.cell-matter:active { cursor: grabbing; }
.cell-matter.status-1 {
  background: rgba(229,57,53,0.1);
  color: #e53935;
  border-left-color: #e53935;
  text-decoration: line-through;
}
.cell-matter.status-2 {
  background: rgba(67,160,71,0.1);
  color: #2e7d32;
  border-left-color: #43a047;
  text-decoration: line-through;
}
.matter-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--theme-primary);
  flex-shrink: 0;
}
.cell-matter.status-1 .matter-dot { background: #e53935; }
.cell-matter.status-2 .matter-dot { background: #43a047; }
.matter-text {
  overflow: hidden;
  text-overflow: ellipsis;
}
/* 重复事项图标 */
.recurring-icon {
  font-size: 11px;
  margin-left: 2px;
  color: var(--theme-primary);
  opacity: 0.85;
  flex-shrink: 0;
  transition: transform 0.3s ease, opacity 0.2s;
}
.recurring-icon:hover {
  transform: rotate(180deg);
  opacity: 1;
}
.cell-matter.is-recurring,
.week-matter.is-recurring {
  border-left-color: var(--theme-primary) !important;
  background: var(--theme-primary-glass);
}
:root.theme-liquid-glass .cell-matter.is-recurring,
:root.theme-liquid-glass .week-matter.is-recurring {
  background: rgba(255,255,255,0.15);
  border-left-width: 3px;
}
.cell-more {
  font-size: 11px;
  color: var(--theme-primary);
  padding: 1px 4px;
  cursor: pointer;
  font-weight: 500;
}
.cell-more:hover { text-decoration: underline; }

/* ══════ 年视图 ══════ */
.year-view {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  padding: 8px 0;
}
.year-month-card {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: 0;
  padding: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}
.year-month-card:hover {
  border-color: var(--theme-primary);
  box-shadow: 0 4px 16px var(--theme-primary-glow);
  transform: translateY(-2px);
}
.year-month-card.is-current {
  border-color: var(--theme-primary);
  background: var(--theme-primary-glass);
}
.ym-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  padding-bottom: 6px;
  border-bottom: 1px solid var(--border-light);
}
.ym-month {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}
.ym-count {
  font-size: 11px;
  color: var(--text-muted);
  background: var(--bg-card-alt);
  padding: 1px 8px;
  border-radius: 0;
}
.ym-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 1px;
}
.ym-cell {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  border-radius: 0;
  color: var(--text-muted);
}
.ym-cell.ym-weekend { color: var(--text-muted); opacity: 0.6; }
.ym-num { font-size: 10px; font-weight: 400; }
.ym-today { background: var(--theme-primary); color: #fff !important; border-radius: 0; font-weight: 600; }
.ym-has .ym-dot { color: var(--theme-primary); font-weight: 700; font-size: 12px; line-height: 1; }
.ym-today.ym-has .ym-dot { color: #fff; }

/* ══════ 周视图 ══════ */
.week-view { margin-top: 4px; }
.week-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
  min-height: 400px;
}
.week-cell {
  border: 1px solid var(--border-light);
  border-radius: 0;
  padding: 8px 6px;
  cursor: pointer;
  background: var(--bg-card);
  min-height: 380px;
  transition: all 0.15s;
}
.week-cell:hover {
  border-color: var(--theme-primary);
  box-shadow: 0 0 0 1px var(--theme-primary);
}
.week-cell.is-weekend { background: var(--bg-card-alt); }
.week-cell-header {
  text-align: center;
  padding-bottom: 6px;
  border-bottom: 1px solid var(--border-light);
  margin-bottom: 6px;
}
.week-day-name {
  display: block;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 2px;
}
.week-date-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 600;
  width: 34px;
  height: 34px;
  border-radius: 0;
  color: var(--text-primary);
}
.week-date-num.today-badge {
  background: var(--theme-primary);
  color: #fff;
}
.week-cell-matters {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.week-matter {
  padding: 6px 8px;
  border-radius: 0;
  font-size: 12px;
  cursor: grab;
  background: var(--theme-primary-glass);
  border-left: 3px solid var(--theme-primary);
  transition: all 0.15s;
}
.week-matter:hover {
  background: var(--theme-primary-glass-heavy);
  transform: translateX(2px);
}
.week-matter:active { cursor: grabbing; }
.week-matter.status-1 {
  background: rgba(229,57,53,0.08);
  border-left-color: #e53935;
  text-decoration: line-through;
}
.week-matter.status-2 {
  background: rgba(67,160,71,0.08);
  border-left-color: #43a047;
  text-decoration: line-through;
}
.wm-time {
  font-weight: 600;
  font-size: 11px;
  color: var(--theme-primary);
  display: block;
}
.week-matter.status-1 .wm-time { color: #e53935; }
.week-matter.status-2 .wm-time { color: #2e7d32; }
.wm-text {
  display: block;
  margin: 2px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--text-primary);
}
.wm-contact {
  font-size: 11px;
  color: var(--text-muted);
}
.week-cell-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60px;
  color: var(--text-muted);
  font-size: 12px;
}

/* ══════ 详情弹窗 ══════ */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(2px);
}
.modal-overlay.preview-overlay {
  background: transparent;
  backdrop-filter: none;
}
.modal-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 0;
  width: 400px;
  max-width: 92vw;
  box-shadow: 0 8px 40px rgba(0,0,0,0.2);
  overflow: hidden;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
}
.modal-header h3 {
  margin: 0;
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-primary);
}
.modal-status-dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: var(--theme-primary);
}
.modal-status-dot.dot-1 { background: #e53935; }
.modal-status-dot.dot-2 { background: #43a047; }
.btn-close {
  border: none;
  background: none;
  font-size: 24px;
  cursor: pointer;
  color: var(--text-muted);
  padding: 0 4px;
  line-height: 1;
  transition: color 0.15s;
}
.btn-close:hover { color: var(--text-primary); }
.modal-body { padding: 16px 20px; }
.detail-row {
  display: flex;
  gap: 12px;
  margin-bottom: 14px;
  align-items: flex-start;
}
.detail-icon {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 0;
  background: var(--theme-primary-glass);
  color: var(--theme-primary);
}
.detail-content { flex: 1; min-width: 0; }
.detail-label {
  display: block;
  font-size: 11px;
  color: var(--text-muted);
  margin-bottom: 2px;
}
.detail-value {
  font-size: 14px;
  color: var(--text-primary);
  word-break: break-all;
}
.status-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 0;
  font-size: 12px;
  font-weight: 500;
}
.badge-pending { background: var(--theme-primary-glass); color: var(--theme-primary); }
.badge-cancelled { background: rgba(229,57,53,0.1); color: #e53935; }
.badge-done { background: rgba(67,160,71,0.1); color: #2e7d32; }
.modal-footer {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  padding: 12px 20px 16px;
  border-top: 1px solid var(--border-light);
}

/* ── 弹窗过渡 ── */
.modal-fade-enter-active,
.modal-fade-leave-active { transition: opacity 0.2s, transform 0.2s; }
.modal-fade-enter-from,
.modal-fade-leave-to { opacity: 0; transform: scale(0.95); }

/* ══════ 手机端响应式 ══════ */
@media (max-width: 768px) {
  .calendar-card { padding: 12px; }
  .calendar-cell {
    min-height: 56px;
    padding: 3px 3px;
  }
  .cell-date {
    width: 22px; height: 22px;
    font-size: 11px;
  }
  .cell-matters { display: none; }
  .cell-dots { gap: 2px; }
  .cell-dot { width: 5px; height: 5px; }
  .year-view {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
  .week-view {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
    margin-left: -12px;
    margin-right: -12px;
    padding-left: 12px;
    padding-right: 12px;
  }
  .week-grid {
    min-width: 560px;
    gap: 4px;
  }
  .week-cell { min-height: 160px; padding: 6px 4px; }
  .week-matter { font-size: 11px; padding: 4px 6px; }
  .week-date-num { width: 28px; height: 28px; font-size: 14px; }
  .calendar-title { font-size: 17px; }
  .week-cell-empty { min-height: 40px; font-size: 11px; }
}

@media (max-width: 480px) {
  .year-view { grid-template-columns: repeat(2, 1fr); gap: 8px; }
  .year-month-card { padding: 8px; }
  .ym-month { font-size: 13px; }
  .ym-grid { gap: 0; }
  .week-view {
    margin-left: -10px;
    margin-right: -10px;
    padding-left: 10px;
    padding-right: 10px;
  }
  .week-grid { min-width: 520px; gap: 2px; }
  .week-cell { min-height: 120px; }
}

/* ══════ 液态玻璃模式：恢复圆角（不影响 Metro 直角） ══════ */
.is-liquid .view-toggle {
  border-radius: 8px;
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  -webkit-backdrop-filter: var(--card-backdrop);
  border-color: var(--card-border);
}
.is-liquid .toggle-btn.active {
  border-radius: 6px;
}
.is-liquid .btn-icon-only {
  width: 32px;
  height: 32px;
  padding: 0;
  border-radius: 8px;
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  -webkit-backdrop-filter: var(--card-backdrop);
  border: 1px solid var(--card-border);
  box-shadow: var(--card-shadow);
  transition: background 0.25s, border-color 0.25s, box-shadow 0.25s, transform 0.2s;
}
.is-liquid .btn-icon-only:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  box-shadow: 0 0 10px var(--theme-primary-glow);
  transform: scale(1.05);
}
.is-liquid .btn-icon-only::before {
  display: none;
}
.is-liquid .btn-icon-only:active {
  transform: scale(0.95);
}
.is-liquid .calendar-cell {
  border-radius: 6px;
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  -webkit-backdrop-filter: var(--card-backdrop);
  border-color: var(--card-border);
  box-shadow: var(--card-shadow);
}
.is-liquid .calendar-cell.is-weekend {
  background: var(--bg-card-alt);
  border-color: var(--card-border);
  box-shadow: none;
}
.is-liquid .calendar-cell:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  box-shadow: 0 0 12px var(--theme-primary-glow);
}
.is-liquid .calendar-cell.is-today {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  box-shadow: 0 0 12px var(--theme-primary-glow);
}
.is-liquid .cell-date {
  border-radius: 50%;
}
.is-liquid .cell-dot {
  border-radius: 50%;
}
.is-liquid .cell-matter {
  border-radius: 4px;
}
.is-liquid .matter-dot {
  border-radius: 50%;
}
.is-liquid .year-month-card {
  border-radius: 10px;
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  -webkit-backdrop-filter: var(--card-backdrop);
  border-color: var(--card-border);
  box-shadow: var(--card-shadow);
}
.is-liquid .year-month-card:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  box-shadow: 0 4px 20px var(--theme-primary-glow);
}
.is-liquid .year-month-card.is-current {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  box-shadow: 0 0 12px var(--theme-primary-glow);
}
.is-liquid .ym-header {
  border-color: var(--card-border);
}
.is-liquid .ym-count {
  border-radius: 10px;
}
.is-liquid .ym-cell {
  border-radius: 3px;
}
.is-liquid .ym-today {
  border-radius: 50%;
}
.is-liquid .week-cell {
  border-radius: 8px;
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  -webkit-backdrop-filter: var(--card-backdrop);
  border-color: var(--card-border);
  box-shadow: var(--card-shadow);
}
.is-liquid .week-cell.is-weekend {
  background: var(--bg-card-alt);
  box-shadow: none;
}
.is-liquid .week-cell:hover {
  border-color: var(--theme-primary);
  box-shadow: 0 0 12px var(--theme-primary-glow);
}
.is-liquid .week-date-num {
  border-radius: 50%;
}
.is-liquid .week-matter {
  border-radius: 6px;
}
.is-liquid .modal-card {
  border-radius: 14px;
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  -webkit-backdrop-filter: var(--card-backdrop);
  border-color: var(--card-border);
  box-shadow: 0 8px 40px rgba(0,0,0,0.15);
}
.is-liquid .modal-header {
  border-color: var(--card-border);
}
.is-liquid .modal-footer {
  border-color: var(--card-border);
}
.is-liquid .modal-status-dot {
  border-radius: 50%;
}
.is-liquid .detail-icon {
  border-radius: 8px;
}
.is-liquid .status-badge {
  border-radius: 100px;
}

/* ══════ 手机端：日事项弹窗 ══════ */
.day-detail-card {
  max-height: 70vh;
  display: flex;
  flex-direction: column;
}
.day-detail-card.is-mobile {
  width: 100%;
  max-width: 100vw;
  max-height: 60vh;
  border-radius: 0;
  margin-top: auto;
}
.modal-mobile-bottom {
  align-items: flex-end;
}
.day-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 32px 0;
  gap: 8px;
  color: var(--text-muted);
}
.day-empty p {
  margin: 0;
  font-size: 14px;
}
.day-matter-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.day-matter-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 0;
  cursor: pointer;
  transition: all 0.15s ease;
  background: var(--theme-primary-glass);
  border-left: 3px solid var(--theme-primary);
}
.day-matter-item:hover {
  background: var(--theme-primary-glass-heavy);
  transform: translateX(2px);
}
.day-matter-item.status-1 {
  background: rgba(229,57,53,0.08);
  border-left-color: #e53935;
}
.day-matter-item.status-2 {
  background: rgba(67,160,71,0.08);
  border-left-color: #43a047;
}
.dm-status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--theme-primary);
  flex-shrink: 0;
}
.dm-status-dot.dot-1 { background: #e53935; }
.dm-status-dot.dot-2 { background: #43a047; }
.dm-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.dm-time {
  font-size: 11px;
  font-weight: 600;
  color: var(--theme-primary);
}
.day-matter-item.status-1 .dm-time { color: #e53935; }
.day-matter-item.status-2 .dm-time { color: #2e7d32; }
.dm-text {
  font-size: 13px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.dm-contact {
  font-size: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
}
.dm-arrow {
  flex-shrink: 0;
  color: var(--text-muted);
  opacity: 0.5;
}
.is-liquid .day-matter-item {
  border-radius: 8px;
}
.is-liquid .dm-status-dot {
  border-radius: 50%;
}
</style>
