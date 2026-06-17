<template>
  <div class="page-container">
    <!-- 仪表盘：天气 + 统计 -->
    <div class="dashboard-row">
      <!-- 天气信息 -->
      <div class="weather-card">
        <div v-if="weatherLoading" style="font-size:13px;opacity:0.8;flex:1;text-align:center;">获取天气中...</div>
        <div v-else-if="weatherError" style="font-size:13px;opacity:0.8;flex:1;text-align:center;">{{ weatherError }}</div>
        <template v-else>
          <div style="display:flex;align-items:center;justify-content:center;gap:6px;margin-bottom:6px;">
            <span style="font-size:13px;font-weight:600;opacity:0.9;">{{ weatherCityName || '当前位置' }}</span>
            <button @click="refreshWeather" :disabled="weatherLoading" style="background:none;border:none;cursor:pointer;opacity:0.6;padding:2px 4px;" title="重新定位"><span v-html="$icons.refresh" style="vertical-align:middle;"></span></button>
          </div>
          <div v-for="(day, idx) in weatherDays" :key="idx" class="weather-day">
            <div style="font-size:13px;">{{ day.label }}</div>
            <div class="weather-icon">{{ day.icon }}</div>
            <div class="weather-temp">{{ day.temp }}</div>
            <div style="font-size:10px;opacity:0.8;">{{ day.desc }}</div>
          </div>
        </template>
      </div>

      <!-- 统计面板 - 桌面6项 / 手机4项（隐藏黑名单、已完成） -->
      <div class="card stats-panel">
        <div class="stats-grid">
          <div v-for="s in visibleStatsCards" :key="s.label" class="stat-item" :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }" @click="navigateStat(s.key)" title="点击查看详情">
            <div class="stat-icon" :class="['stat-' + s.key, { 'lg-rounded': themeStore.themeMode === 'liquidGlass' }]" :style="{ background: s.color }">
              <!-- Metro SVG 图标 -->
              <svg v-if="s.key==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
              <svg v-else-if="s.key==='favorites'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
              <svg v-else-if="s.key==='pending'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
              <svg v-else-if="s.key==='today'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
              <svg v-else-if="s.key==='completed'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
              <svg v-else-if="s.key==='blocked'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ s.value }}</div>
              <div class="stat-label">{{ s.label }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="card quick-actions-card">
      <div class="section-title">快捷操作</div>
      <div class="quick-actions-row">
        <button class="btn btn-primary" @click="$router.push('/ContactList')">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>联系人列表
        </button>
        <button class="btn btn-success" @click="$router.push('/AddNewCt')">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/><line x1="19" y1="2" x2="19" y2="8"/><line x1="16" y1="5" x2="22" y2="5"/></svg>添加联系人
        </button>
        <button class="btn btn-warning" @click="$router.push('/Matter')">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>事项提醒
        </button>
        <button class="btn btn-accent" @click="$router.push('/AddMatter')">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>添加事项
        </button>
      </div>
    </div>

    <!-- 最近联系人和近期事项 双栏布局 -->
    <div class="home-two-col">
      <!-- 最近联系人 -->
      <div class="card recent-section">
        <div class="section-title">
          <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>最近联系人</span>
          <button class="btn btn-sm btn-outline" @click="$router.push('/ContactList')">查看全部</button>
        </div>
        <div v-if="recentContacts.length === 0" class="empty-hint">暂无联系人，快去添加吧~</div>
        <div v-else class="recent-contact-list">
          <div v-for="ct in recentContacts" :key="ct.ctId" class="recent-contact-item" :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }" @click="$router.push({ path: '/DetailCt', query: { ctId: ct.ctId } })">
            <img :src="getContactAvatar(ct)" class="avatar avatar-sm" alt="头像" @error="e => e.target.src = $contactAvatar(ct.ctName)" />
            <div class="recent-contact-info">
              <div class="recent-contact-name">{{ ct.ctName }}</div>
              <div class="recent-contact-phone">{{ ct.ctPhone }}</div>
            </div>
            <svg v-if="ct.ctFavorite === 1" width="16" height="16" viewBox="0 0 24 24" fill="#fbbc04" stroke="#fbbc04" stroke-width="1.5" style="flex-shrink:0;"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
          </div>
        </div>
      </div>

      <!-- 近期事项提醒 -->
      <div class="card upcoming-section">
        <div class="section-title">
          <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>近期事项</span>
          <button class="btn btn-sm btn-outline" @click="$router.push('/Matter')">查看全部</button>
        </div>
        <div v-if="upcomingMatters.length === 0" class="empty-hint">暂无待办事项~</div>
        <div v-else class="upcoming-list">
          <div v-for="m in upcomingMatters" :key="m.matterId" class="upcoming-item" :class="{ urgent: isUrgent(m.matterTime), 'lg-rounded': themeStore.themeMode === 'liquidGlass' }" @click="goToMatterContact(m.ctId)" style="cursor:pointer" title="查看联系人详情">
            <div class="upcoming-dot" :class="{ urgent: isUrgent(m.matterTime) }"></div>
            <div class="upcoming-info">
              <div class="upcoming-text">{{ m.matter }}</div>
              <div class="upcoming-meta">
                <span class="upcoming-time">{{ formatTime(m.matterTime) }}</span>
                <span v-if="m.ctName" class="upcoming-ct">· {{ m.ctName }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 生日提醒 -->
    <div v-if="birthdayContacts.length > 0" class="card birthday-section">
      <div class="section-title">
        <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>近期生日</span>
      </div>
      <div class="birthday-list">
        <div
          v-for="b in birthdayContacts"
          :key="b.ctId"
          class="birthday-item"
          :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass', 'today-birthday': b._days === 0 }"
          @click="$router.push({ path: '/DetailCt', query: { ctId: b.ctId } })"
        >
          <img
            :src="getContactAvatar(b)"
            class="avatar avatar-sm"
            alt="头像"
            @error="e => e.target.src = $contactAvatar(b.ctName)"
          />
          <div class="birthday-info">
            <div class="birthday-name">
              {{ b.ctName }}
              <svg v-if="b.ctFavorite === 1" width="14" height="14" viewBox="0 0 24 24" fill="#fbbc04" stroke="#fbbc04" stroke-width="1.5" style="vertical-align:middle;margin-left:2px;"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
            </div>
            <div class="birthday-date">{{ formatBirthday(b.ctBirth) }}</div>
          </div>
          <span class="birthday-badge" :class="{ today: b._days === 0 }">
            {{ b._days === 0 ? '今天' : (b._days === 1 ? '明天' : b._days + '天后') }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { theme } from '../store/theme'

export default {
  name: 'HomeView',
  data() {
    return {
      themeStore: theme,
      userId: '',
      weatherCityName: '',
      weatherDays: [],
      weatherLoading: true,
      weatherError: '',
      statsCards: [],
      recentContacts: [],
      upcomingMatters: [],
      birthdayContacts: [],
      isMobile: false
    }
  },
  computed: {
    visibleStatsCards() {
      // 手机模式隐藏"黑名单"和"已完成"
      if (this.isMobile) {
        return this.statsCards.filter(s => s.key !== 'blocked' && s.key !== 'completed')
      }
      return this.statsCards
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    this.checkScreenSize()
    this.initWeather()
    this.loadStats()
    this.loadRecentContacts()
    this.loadUpcomingMatters()
    this.loadBirthdays()
  },
  mounted() {
    this._resizeHandler = () => this.checkScreenSize()
    window.addEventListener('resize', this._resizeHandler)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this._resizeHandler)
  },
  methods: {
    checkScreenSize() {
      this.isMobile = window.innerWidth < 768
    },
    getContactAvatar(ct) {
      if (ct.picName) {
        return `/uploads/${ct.picName}`
      }
      return this.$contactAvatar(ct.ctName)
    },
    navigateStat(key) {
      const map = {
        contacts: '/ContactList',
        favorites: '/ContactList',
        pending: '/Matter',
        today: '/Matter',
        completed: '/Matter',
        blocked: '/BlackCtList'
      }
      const path = map[key]
      if (path) this.$router.push(path)
    },
    goToMatterContact(ctId) {
      if (ctId) {
        this.$router.push({ path: '/DetailCt', query: { ctId } })
      }
    },
    async loadStats() {
      try {
        const res = await api.getStats(this.userId)
        if (res.code === 200) {
          const d = res.data
          this.statsCards = [
            { key: 'contacts',  label: '联系人',   value: d.activeContacts || 0,    color: '#e3f2fd' },
            { key: 'favorites', label: '收藏',     value: d.favoriteContacts || 0,  color: '#fff8e1' },
            { key: 'pending',   label: '待办事项', value: d.pendingMatters || 0,    color: '#fff3e0' },
            { key: 'today',     label: '今日事项', value: d.todayMatters || 0,      color: '#fce4ec' },
            { key: 'completed', label: '已完成',   value: d.completedMatters || 0,  color: '#e8f5e9' },
            { key: 'blocked',   label: '黑名单',   value: d.blockedContacts || 0,   color: '#f3e5f5' }
          ]
        }
      } catch (e) { /* ignore */ }
    },
    async loadRecentContacts() {
      try {
        const res = await api.getContactList(this.userId, 1, 4, 0)
        if (res.code === 200) {
          this.recentContacts = res.data.list || []
        }
      } catch (e) { /* ignore */ }
    },
    async loadUpcomingMatters() {
      try {
        const res = await api.getUpcomingMatters(this.userId)
        if (res.code === 200) {
          // 只取前5条
          this.upcomingMatters = (res.data || []).slice(0, 5)
          return
        }
      } catch (e) { /* ignore */ }
      // 降级：获取所有待完成事项，取前5条
      try {
        const res2 = await api.getMattersByUser(this.userId, 0)
        if (res2.code === 200) {
          const matters = (res2.data || []).sort((a, b) => (a.matterTime || '').localeCompare(b.matterTime || ''))
          this.upcomingMatters = matters.slice(0, 5)
        }
      } catch (e2) { /* ignore */ }
    },
    isUrgent(timeStr) {
      if (!timeStr) return false
      const target = new Date(timeStr.replace(' ', 'T'))
      const now = new Date()
      const diff = target - now
      return diff > 0 && diff < 24 * 60 * 60 * 1000 // 24小时内
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      const parts = timeStr.split(' ')
      if (parts.length === 2) {
        const dateParts = parts[0].split('-')
        const timePart = parts[1].substring(0, 5)
        if (dateParts.length === 3) {
          return `${parseInt(dateParts[1])}/${parseInt(dateParts[2])} ${timePart}`
        }
      }
      return timeStr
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
    formatBirthday(dateStr) {
      if (!dateStr) return ''
      const parts = dateStr.split('-')
      if (parts.length === 3) {
        return `${parseInt(parts[1])}月${parseInt(parts[2])}日`
      }
      return dateStr
    },
    async initWeather() {
      this.weatherCityName = localStorage.getItem('weatherCityName') || ''
      this.loadWeather()
    },
    async fetchLocationName() {
      try {
        const res = await api.getLocationName()
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.name) {
          this.weatherCityName = data.name
          localStorage.setItem('weatherCityName', data.name)
        }
      } catch (e) { console.log('获取地名失败') }
    },
    async refreshWeather() {
      localStorage.removeItem('weatherCityName')
      this.weatherCityName = ''
      await this.initWeather()
    },
    async loadWeather() {
      this.weatherLoading = true
      this.weatherError = ''
      this.weatherDays = []
      try {
        const res = await api.getWeather()
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.error) { this.weatherError = data.error; return }

        // 更新城市名
        if (data.city) {
          this.weatherCityName = data.city
          localStorage.setItem('weatherCityName', data.city)
        }

        const forecastArr = data.forecast || []
        // ── 中文天气 → emoji 映射 ──
        const emojiMap = (desc) => {
          if (!desc) return '🌤️'
          if (/雷/.test(desc)) return '⛈️'
          if (/雨/.test(desc)) return '🌧️'
          if (/雪/.test(desc)) return '🌨️'
          if (/暴/.test(desc) || /沙尘|扬沙|浮尘/.test(desc)) return '🌪️'
          if (/雾|霾|烟/.test(desc)) return '🌫️'
          if (/多云/.test(desc)) return '⛅'
          if (/阴/.test(desc)) return '☁️'
          if (/晴/.test(desc)) return '☀️'
          if (/风/.test(desc)) return '💨'
          if (/冰雹/.test(desc)) return '🧊'
          return '🌤️'
        }

        const labels = ['今天', '明天', '后天']

        for (let i = 0; i < Math.min(forecastArr.length, 3); i++) {
          const day = forecastArr[i]
          // 日期格式化: "2024-01-15" → "1/15"
          let dateStr = ''
          if (day.date) {
            const parts = day.date.split('-')
            if (parts.length === 3) dateStr = `${parseInt(parts[1])}/${parseInt(parts[2])}`
          }
          // 描述：优先用白天，如果有差异则展示"白天转夜间"
          const dayDesc = day.dayDesc || ''
          const nightDesc = day.nightDesc || ''
          let desc = dayDesc
          if (nightDesc && nightDesc !== dayDesc) {
            desc = dayDesc + '转' + nightDesc
          }
          // 温度
          const dayTemp = day.dayTemp ?? 0
          const nightTemp = day.nightTemp ?? 0

          this.weatherDays.push({
            label: dateStr ? `${labels[i]} ${dateStr}` : labels[i],
            icon: emojiMap(dayDesc),
            temp: `${dayTemp}°/${nightTemp}°`,
            desc: desc
          })
        }
      } catch (e) {
        console.error('天气加载失败:', e)
        this.weatherError = '天气加载失败'
      } finally {
        this.weatherLoading = false
      }
    }
  }
}
</script>

<style scoped>
.dashboard-row {
  display: flex;
  gap: 16px;
  align-items: stretch;
  margin-bottom: 16px;
}
.dashboard-row .weather-card {
  flex: 1;
  min-width: 0;
  margin-bottom: 0;
}
.dashboard-row .stats-panel {
  flex: 1.5;
  margin-bottom: 0;
}

/* ===== 统计面板网格 ===== */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.stat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: var(--bg-card-alt);
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.3s;
}
.stat-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.stat-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #1565c0;
}
.stat-icon.stat-contacts  { color: #1565c0; }
.stat-icon.stat-favorites { color: #f9a825; }
.stat-icon.stat-pending   { color: #e65100; }
.stat-icon.stat-today     { color: #c62828; }
.stat-icon.stat-completed { color: #2e7d32; }
.stat-icon.stat-blocked   { color: #7b1fa2; }
.stat-info {
  min-width: 0;
}
.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #1a73e8;
  line-height: 1.2;
}
.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
  white-space: nowrap;
}

/* ===== 快捷操作 ===== */
.quick-actions-card {
  margin-bottom: 16px;
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.quick-actions-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.btn-icon {
  font-size: 16px;
  margin-right: 4px;
}

/* 快捷操作第四按钮 —— 紫色填充 */
.btn-accent {
  background: #7c3aed; color: #fff;
}
.btn-accent:hover {
  background: #6d28d9;
}

/* ===== 双栏布局 ===== */
.home-two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  align-items: start;
  margin-bottom: 16px;
}

/* ===== 最近联系人 ===== */
.recent-section, .upcoming-section {
  margin-bottom: 0;
}
.empty-hint {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
  padding: 20px 0;
}
.recent-contact-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.recent-contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.recent-contact-item:hover {
  background: var(--bg-card-alt);
}
.recent-contact-info {
  flex: 1;
  min-width: 0;
}
.recent-contact-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}
.recent-contact-phone {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

/* ===== 液态玻璃胶囊式圆角 ===== */
.lg-rounded.stat-item {
  border-radius: 20px;
}
.lg-rounded.stat-icon {
  border-radius: 12px;
}
.lg-rounded.recent-contact-item {
  border-radius: 20px;
}
.lg-rounded.upcoming-item {
  border-radius: 20px;
}

/* ===== 近期事项 ===== */
.upcoming-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.upcoming-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 8px 10px;
  transition: background 0.15s ease;
}
.upcoming-item:hover {
  background: var(--bg-card-alt);
}
.upcoming-item.urgent {
  background: #fff8e1;
}
.upcoming-item.urgent:hover {
  background: #ffecb3;
}
.upcoming-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1a73e8;
  margin-top: 6px;
  flex-shrink: 0;
}
.upcoming-dot.urgent {
  background: #fbbc04;
  animation: pulse-dot 1.5s ease-in-out infinite;
}
@keyframes pulse-dot {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}
.upcoming-info {
  flex: 1;
  min-width: 0;
}
.upcoming-text {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.upcoming-meta {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 3px;
}
.upcoming-time {
  color: #1a73e8;
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .dashboard-row {
    flex-direction: column;
  }
  .dashboard-row .weather-card {
    min-width: 0;
    margin-bottom: 16px;
  }
  .dashboard-row .stats-panel {
    margin-bottom: 16px;
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .home-two-col {
    grid-template-columns: 1fr;
  }
  .quick-actions-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }
  .quick-actions-row .btn {
    width: 100%;
  }
}

/* ============================================
   生日提醒卡片
   ============================================ */
.birthday-section {
  margin-bottom: 0;
}
.birthday-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.birthday-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: var(--bg-card-alt);
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.3s;
  flex: 1;
  min-width: 200px;
}
.birthday-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}
.birthday-item.today-birthday {
  background: linear-gradient(135deg, #fff3e0, #ffe0b2);
  border: 1px solid #ff9800;
}
.dark-mode .birthday-item.today-birthday {
  background: linear-gradient(135deg, rgba(255,152,0,0.15), rgba(255,152,0,0.08));
  border-color: rgba(255,152,0,0.4);
}
.birthday-info {
  flex: 1;
  min-width: 0;
}
.birthday-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.birthday-date {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}
.birthday-badge {
  font-size: 11px;
  font-weight: 600;
  padding: 3px 10px;
  border-radius: 100px;
  background: var(--bg-card);
  color: var(--text-secondary);
  flex-shrink: 0;
}
.birthday-badge.today {
  background: #ff9800;
  color: #fff;
}
</style>
