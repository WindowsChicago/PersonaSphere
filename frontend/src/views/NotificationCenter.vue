<template>
  <div class="notif-ios-wrapper">
    <!-- iOS 通知中心遮罩背景（仅手机模式） -->
    <div class="notif-ios-backdrop" @click.self="closeOnBackdrop"></div>
    <div class="page-container">
    <!-- 拖动指示条（手机模式 iOS 风格） -->
    <div class="notif-ios-handle-bar"></div>
    <!-- 汇总统计条 -->
    <div class="notif-summary-row">
      <div class="notif-stat-card" :class="['stat-today', { 'lg-rounded': themeStore.themeMode === 'liquidGlass' }]" @click="scrollToSection('today')">
        <div class="notif-stat-value" style="color:#e74c3c">{{ todayCount }}</div>
        <div class="notif-stat-label">今日事项</div>
      </div>
      <div class="notif-stat-card" :class="['stat-upcoming', { 'lg-rounded': themeStore.themeMode === 'liquidGlass' }]" @click="scrollToSection('upcoming')">
        <div class="notif-stat-value" style="color:#f39c12">{{ upcomingCount }}</div>
        <div class="notif-stat-label">近期事项</div>
      </div>
      <div class="notif-stat-card" :class="['stat-birthday', { 'lg-rounded': themeStore.themeMode === 'liquidGlass' }]" @click="scrollToSection('birthday')">
        <div class="notif-stat-value" style="color:#9b59b6">{{ birthdayCount }}</div>
        <div class="notif-stat-label">近期生日</div>
      </div>
    </div>

    <!-- ─── 今日事项 ─── -->
    <div ref="section-today" class="card notif-section">
      <div class="section-title">
        <span>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:middle;margin-right:6px;"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
          今日事项
        </span>
        <span class="section-subtitle" v-if="todayMatters.length > 0">共 {{ todayMatters.length }} 项</span>
      </div>
      <div v-if="todayMatters.length === 0" class="empty-hint">今日暂无待办事项</div>
      <div v-else class="timeline-list">
        <div
          v-for="m in todayMatters"
          :key="m.matterId"
          class="timeline-item"
          :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
          @click="goMatterDetail(m.matterId)"
        >
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-time">{{ formatTimeHM(m.matterTime) }}</div>
            <div class="timeline-text">{{ m.matter }}</div>
            <div class="timeline-meta">
              <span class="tl-contact" @click.stop="goContactDetail(m.ctId)">
                <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:middle;margin-right:2px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
                {{ m.ctName || '未关联' }}
              </span>
              <span v-if="m.repeatType && m.repeatType !== 'none' && m.repeatType !== 'null'" class="tl-repeat">{{ repeatLabel(m.repeatType) }}</span>
            </div>
          </div>
          <button class="btn btn-success btn-sm tl-action" @click.stop="completeMatter(m.matterId)" title="标记完成">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
          </button>
        </div>
      </div>
    </div>

    <!-- ─── 近期事项（2-7天） ─── -->
    <div ref="section-upcoming" class="card notif-section">
      <div class="section-title">
        <span>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:middle;margin-right:6px;"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>
          近期事项
        </span>
        <button class="btn btn-sm btn-outline" @click="$router.push('/Matter')">查看全部</button>
      </div>
      <div v-if="upcomingMatters.length === 0" class="empty-hint">最近7天没有其他待办事项</div>
      <div v-else class="upcoming-grid">
        <div
          v-for="m in upcomingMatters"
          :key="m.matterId"
          class="upcoming-card"
          :class="{ tomorrow: m._days === 1, 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
          @click="goMatterDetail(m.matterId)"
        >
          <div class="uc-header">
            <span class="uc-days-badge" :class="{ tomorrow: m._days === 1 }">
              {{ m._days === 1 ? '明天' : m._days + '天后' }}
            </span>
            <span class="uc-time">{{ formatTimeHM(m.matterTime) }}</span>
          </div>
          <div class="uc-body">{{ m.matter }}</div>
          <div class="uc-footer">
            <span class="uc-contact" @click.stop="goContactDetail(m.ctId)">
              <svg width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:middle;margin-right:2px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
              {{ m.ctName || '未关联' }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- ─── 近期生日 ─── -->
    <div ref="section-birthday" class="card notif-section">
      <div class="section-title">
        <span>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="vertical-align:middle;margin-right:6px;"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
          近期生日
        </span>
        <span class="section-subtitle" v-if="birthdayContacts.length > 0">共 {{ birthdayContacts.length }} 人</span>
      </div>
      <div v-if="birthdayContacts.length === 0" class="empty-hint">最近7天没有联系人过生日 🎂</div>
      <div v-else class="birthday-list-h">
        <div
          v-for="b in birthdayContacts"
          :key="b.ctId"
          class="birthday-card"
          :class="{ 'today-birthday': b._days === 0, 'tomorrow-birthday': b._days === 1, 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
          @click="goContactDetail(b.ctId)"
        >
          <div class="bc-avatar">
            <img
              :src="getAvatar(b)"
              class="avatar"
              alt="头像"
              @error="e => e.target.src = $contactAvatar(b.ctName)"
            />
          </div>
          <div class="bc-info">
            <div class="bc-name">{{ b.ctName }}</div>
            <div class="bc-date">{{ formatBirthDate(b.ctBirth) }}</div>
          </div>
          <span class="bc-badge" :class="{ today: b._days === 0, tomorrow: b._days === 1 }">
            {{ b._days === 0 ? '🎉 今天' : (b._days === 1 ? '明天' : b._days + '天后') }}
          </span>
        </div>
      </div>
    </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { theme } from '../store/theme'

export default {
  name: 'NotificationCenter',
  data() {
    return {
      themeStore: theme,
      userId: '',
      todayMatters: [],
      upcomingMatters: [],
      birthdayContacts: [],
      isMobile: window.innerWidth < 768
    }
  },
  computed: {
    todayCount() { return this.todayMatters.length },
    upcomingCount() { return this.upcomingMatters.length },
    birthdayCount() { return this.birthdayContacts.length }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) { this.$router.push('/Login'); return }
    this.loadData()
  },
  mounted() {
    this._resizeHandler = () => { this.isMobile = window.innerWidth < 768 }
    window.addEventListener('resize', this._resizeHandler)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this._resizeHandler)
  },
  methods: {
    closeOnBackdrop() {
      // 手机模式下点击遮罩背景返回上一页
      if (window.innerWidth < 768) {
        this.$router.back()
      }
    },
    async loadData() {
      await Promise.all([
        this.loadUpcomingMatters(),
        this.loadBirthdays()
      ])
    },
    async loadUpcomingMatters() {
      try {
        const res = await api.getUpcomingMatters(this.userId)
        if (res.code === 200) {
          const all = (res.data || []).map(m => ({
            ...m,
            _days: this.calcDays(m.matterTime)
          }))
          all.sort((a, b) => a._days - b._days)
          this.todayMatters = all.filter(m => m._days === 0)
          this.upcomingMatters = all.filter(m => m._days > 0)
        }
      } catch (e) { /* ignore */ }
    },
    async loadBirthdays() {
      try {
        const res = await api.getUpcomingBirthdays(this.userId)
        if (res.code === 200) {
          this.birthdayContacts = (res.data || []).map(b => ({
            ...b,
            _days: parseInt(b.ctAd) || 0
          }))
        }
      } catch (e) { /* ignore */ }
    },
    calcDays(timeStr) {
      if (!timeStr) return 99
      // 提取事项日期（仅日期部分，忽略具体时间）
      const target = new Date(timeStr.replace(' ', 'T'))
      const td = new Date(target.getFullYear(), target.getMonth(), target.getDate())
      // 今天日期（仅日期部分）
      const today = new Date()
      const tdToday = new Date(today.getFullYear(), today.getMonth(), today.getDate())
      const diff = td - tdToday
      return Math.max(0, Math.round(diff / (1000 * 60 * 60 * 24)))
    },
    formatTimeHM(timeStr) {
      if (!timeStr) return ''
      const parts = timeStr.split(' ')
      if (parts.length === 2) return parts[1].substring(0, 5)
      return timeStr.length >= 16 ? timeStr.substring(11, 16) : timeStr
    },
    formatBirthDate(dateStr) {
      if (!dateStr) return ''
      const parts = dateStr.split('-')
      if (parts.length === 3) return `${parseInt(parts[1])}月${parseInt(parts[2])}日`
      return dateStr
    },
    repeatLabel(type) {
      const map = { daily: '每天', weekly: '每周', monthly: '每月', yearly: '每年' }
      return map[type] || type
    },
    getAvatar(ct) {
      if (ct.picName) return `/uploads/${ct.picName}`
      return this.$contactAvatar(ct.ctName)
    },
    goMatterDetail(matterId) {
      this.$router.push({ path: '/DetailMatter', query: { matterId } })
    },
    goContactDetail(ctId) {
      if (ctId) this.$router.push({ path: '/DetailCt', query: { ctId } })
    },
    async completeMatter(matterId) {
      try {
        const res = await api.completeMatter(matterId)
        if (res.code === 200) {
          this.todayMatters = this.todayMatters.filter(m => m.matterId !== matterId)
        }
      } catch (e) { /* ignore */ }
    },
    scrollToSection(refName) {
      const el = this.$refs['section-' + refName]
      if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
    }
  }
}
</script>

<style scoped>
/* ─── 排版 ─── */
.page-container { max-width: 800px; margin: 0 auto; padding: 20px 16px; }

/* ─── 汇总统计条（独立卡片，非 .card 内）─ 参照 Home.vue .stat-item ─── */
.notif-summary-row {
  display: flex; gap: 12px; margin-bottom: 20px;
}
.notif-stat-card {
  flex: 1; padding: 16px; cursor: pointer;
  text-align: center; transition: transform 0.15s, box-shadow 0.15s;
  background: var(--bg-card-alt);
}
.notif-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.notif-stat-card.stat-today { border-left: 3px solid #e74c3c; }
.notif-stat-card.stat-upcoming { border-left: 3px solid #f39c12; }
.notif-stat-card.stat-birthday { border-left: 3px solid #9b59b6; }
.notif-stat-value { font-size: 28px; font-weight: 700; line-height: 1.2; }
.notif-stat-label { font-size: 12px; color: var(--text-secondary); margin-top: 4px; }

/* ─── 区块 ─── */
.notif-section { margin-bottom: 16px; padding: 16px 18px; }
.section-title {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 14px; font-size: 15px; font-weight: 600;
}
.section-subtitle { font-size: 12px; font-weight: 400; color: var(--text-secondary); }

/* ─── 空状态 ─── */
.empty-hint { text-align: center; padding: 24px 0; color: var(--text-secondary); font-size: 14px; }

/* ─── 时间线（透明背景，让 .card 玻璃穿透）─── */
.timeline-list { position: relative; padding-left: 24px; }
.timeline-list::before {
  content: ''; position: absolute; left: 9px; top: 6px; bottom: 6px;
  width: 2px; background: var(--border-light);
}
.timeline-item {
  position: relative; display: flex; align-items: flex-start; gap: 12px;
  padding: 10px 12px; margin-bottom: 4px; cursor: pointer;
  transition: background 0.15s;
}
.timeline-item:hover { background: var(--bg-card-alt); }
.timeline-item:last-child { margin-bottom: 0; }
.timeline-dot {
  position: absolute; left: -20px; top: 14px; width: 10px; height: 10px;
  background: #e74c3c; border-radius: 50%;
  border: 2px solid var(--bg-card); z-index: 1;
}
.timeline-content { flex: 1; min-width: 0; }
.timeline-time { font-size: 12px; font-weight: 600; color: #e74c3c; margin-bottom: 2px; }
.timeline-text { font-size: 14px; font-weight: 500; color: var(--text-primary); word-break: break-word; }
.timeline-meta { margin-top: 4px; display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.tl-contact { font-size: 11px; color: var(--theme-primary); cursor: pointer; }
.tl-contact:hover { text-decoration: underline; }
.tl-repeat { font-size: 10px; background: var(--bg-card-alt); padding: 1px 6px; color: var(--text-secondary); }
.tl-action { flex-shrink: 0; }

/* ─── 近期事项卡片（透明背景，让 .card 玻璃穿透）─── */
.upcoming-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 10px; }
.upcoming-card {
  padding: 12px 14px; cursor: pointer;
  border: 1px solid var(--border-light);
  transition: transform 0.15s, box-shadow 0.15s;
}
.upcoming-card:hover { transform: translateY(-2px); box-shadow: 0 3px 10px rgba(0,0,0,0.06); }
.upcoming-card.tomorrow { border-color: #f39c12; }
.uc-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 6px; }
.uc-days-badge { font-size: 11px; font-weight: 600; color: #f39c12; }
.uc-days-badge.tomorrow { color: #e67e22; }
.uc-time { font-size: 11px; color: var(--text-secondary); }
.uc-body { font-size: 13px; font-weight: 500; color: var(--text-primary); margin-bottom: 6px; word-break: break-word; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; line-clamp: 2; overflow: hidden; }
.uc-footer { font-size: 11px; }
.uc-contact { color: var(--theme-primary); cursor: pointer; }
.uc-contact:hover { text-decoration: underline; }

/* ─── 生日列表（透明背景，让 .card 玻璃穿透）─── */
.birthday-list-h { display: flex; flex-direction: column; gap: 8px; }
.birthday-card {
  display: flex; align-items: center; gap: 12px; padding: 10px 14px;
  cursor: pointer; transition: background 0.15s, border-color 0.15s;
  border: 1px solid transparent;
}
.birthday-card:hover { background: var(--bg-card-alt); }
.birthday-card.today-birthday { border-color: #e74c3c; }
.birthday-card.tomorrow-birthday { border-color: #f39c12; }
.bc-avatar .avatar { width: 40px; height: 40px; object-fit: cover; }
.bc-info { flex: 1; min-width: 0; }
.bc-name { font-size: 14px; font-weight: 600; color: var(--text-primary); }
.bc-date { font-size: 12px; color: var(--text-secondary); margin-top: 2px; }
.bc-badge { font-size: 12px; font-weight: 600; flex-shrink: 0; padding: 3px 10px; background: var(--bg-card-alt); color: var(--text-secondary); }
.bc-badge.today { background: #ffe0e0; color: #c0392b; }
.bc-badge.tomorrow { background: #fff3e0; color: #e67e22; }

/* ─── 液态玻璃圆角（只在 liquidGlass 模式下生效）─── */
.lg-rounded.notif-stat-card { border-radius: 28px; border-left-width: 0; }
.lg-rounded.timeline-item { border-radius: 28px; }
.lg-rounded.upcoming-card { border-radius: 28px; }
.lg-rounded.birthday-card { border-radius: 28px; }
.lg-rounded .tl-repeat { border-radius: 6px; }
.lg-rounded .bc-badge { border-radius: 12px; }
.lg-rounded .bc-avatar .avatar { border-radius: 50%; }

/* ─── 手机适配 ─── */
@media (max-width: 767px) {
  .page-container { padding: 12px 10px; }
  .notif-summary-row { gap: 8px; }
  .notif-stat-card { padding: 12px 8px; }
  .notif-stat-value { font-size: 22px; }
  .upcoming-grid { grid-template-columns: 1fr; }
}

/* ═══════════════════════════════════════════════
   iOS 通知中心 — 背景遮罩 & 拖动条
   ═══════════════════════════════════════════════ */

/* 遮罩背景：手机模式下出现在页面背后，半透明模糊 */
.notif-ios-backdrop {
  display: none;
}

@media (max-width: 767px) {
  .notif-ios-backdrop {
    display: block;
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.35);
    backdrop-filter: blur(6px);
    -webkit-backdrop-filter: blur(6px);
    z-index: 1;
    pointer-events: auto;
  }

  /* 通知中心容器需要高于遮罩 */
  .page-container {
    position: relative;
    z-index: 2;
  }

  /* iOS 风格顶部拖动指示条 */
  .notif-ios-handle-bar {
    display: block;
    width: 36px;
    height: 5px;
    border-radius: 3px;
    background: rgba(128, 128, 128, 0.4);
    margin: 8px auto 12px;
    position: relative;
    z-index: 2;
  }
}
</style>
