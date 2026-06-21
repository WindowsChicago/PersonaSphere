<template>
  <div class="page-container">
    <!-- 仪表盘：天气 + 统计 -->
    <div class="dashboard-row">
      <!-- 天气信息 -->
      <div class="weather-card" @click="$router.push('/Weather')" title="点击查看详细天气">
        <div v-if="weatherLoading" style="font-size:13px;opacity:0.8;flex:1;text-align:center;">获取天气中...</div>
        <div v-else-if="weatherError" style="font-size:13px;opacity:0.8;flex:1;text-align:center;">{{ weatherError }}</div>
        <template v-else>
          <div style="text-align:center;margin-bottom:6px;">
            <div style="font-size:13px;font-weight:600;opacity:0.9;margin-bottom:4px;">{{ weatherCityName || '当前位置' }}</div>
            <div style="display:flex;align-items:center;justify-content:center;gap:2px;">
              <button @click.stop="refreshWeather" :disabled="weatherLoading" v-html="$icons.refresh" style="background:none;border:none;cursor:pointer;opacity:0.6;padding:2px 4px;display:inline-flex;align-items:center;" title="刷新天气"></button>
              <button @click.stop="openCityPicker" style="background:none;border:none;cursor:pointer;opacity:0.6;padding:2px 4px;display:inline-flex;align-items:center;" title="更换城市">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              </button>
            </div>
          </div>
          <div v-for="(day, idx) in weatherDays" :key="idx" class="weather-day">
            <div style="font-size:13px;">{{ day.label }}</div>
            <div class="weather-icon">{{ day.icon }}</div>
            <div class="weather-temp">{{ day.temp }}</div>
            <div style="font-size:10px;opacity:0.8;">{{ day.desc }}</div>
          </div>
        </template>
      </div>

      <!-- 城市选择弹窗 -->
      <div v-if="showCityPicker" class="modal-overlay" @click.self="showCityPicker = false">
        <div class="city-picker-card">
          <div class="city-picker-header">
            <span>选择城市</span>
            <button class="city-picker-close" @click="showCityPicker = false">✕</button>
          </div>
          <div class="metro-search city-picker-search">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              v-model="citySearchKeyword"
              class="form-input metro-search-input"
              placeholder="搜索城市..."
              @input="onCitySearchInput"
              autofocus
            />
            <button v-if="citySearchKeyword" class="search-clear" @click="citySearchKeyword='';citySearchResults=[]">✕</button>
          </div>
          <div class="city-picker-list">
            <!-- 自动定位选项 -->
            <div class="city-picker-item auto-locate" @click="selectAutoLocation">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/></svg>
              <div class="city-picker-info">
                <div class="city-picker-name">自动定位</div>
                <div class="city-picker-district">根据IP自动获取当前位置</div>
              </div>
              <span v-if="!weatherAdcode" class="city-picker-check">✓</span>
            </div>
            <!-- 搜索结果 -->
            <div
              v-for="item in citySearchResults"
              :key="item.adcode"
              class="city-picker-item"
              :class="{ active: weatherAdcode === item.adcode }"
              @click="selectCity(item)"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              <div class="city-picker-info">
                <div class="city-picker-name">{{ item.name }}</div>
                <div class="city-picker-district">{{ item.district || '' }}</div>
              </div>
              <span v-if="weatherAdcode === item.adcode" class="city-picker-check">✓</span>
            </div>
            <div v-if="citySearchKeyword && citySearchResults.length === 0 && !citySearchLoading" class="city-picker-empty">
              未找到匹配的城市
            </div>
          </div>
        </div>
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
          <div v-for="m in upcomingMatters" :key="m.matterId" class="upcoming-item" :class="{ urgent: isUrgent(m.matterTime), tomorrow: m._days === 1, 'lg-rounded': themeStore.themeMode === 'liquidGlass' }" @click="goToMatterContact(m.ctId)" style="cursor:pointer" title="查看联系人详情">
            <div class="upcoming-dot" :class="{ urgent: isUrgent(m.matterTime), tomorrow: m._days === 1 }"></div>
            <div class="upcoming-info">
              <div class="upcoming-text">{{ m.matter }}</div>
              <div class="upcoming-meta">
                <span class="upcoming-time">{{ formatTime(m.matterTime) }}</span>
                <span v-if="m.ctName" class="upcoming-ct">· {{ m.ctName }}</span>
              </div>
            </div>
            <span class="upcoming-days-badge" :class="{ urgent: m._days === 0, tomorrow: m._days === 1 }">{{ m._days === 0 ? '今天' : (m._days === 1 ? '明天' : m._days + '天后') }}</span>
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
          :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass', 'today-birthday': b._days === 0, 'tomorrow-birthday': b._days === 1 }"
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
          <span class="birthday-badge" :class="{ today: b._days === 0, tomorrow: b._days === 1 }">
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
      weatherAdcode: '',
      weatherDays: [],
      weatherLoading: true,
      weatherError: '',
      showCityPicker: false,
      citySearchKeyword: '',
      citySearchResults: [],
      citySearchLoading: false,
      citySearchTimer: null,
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
          this.upcomingMatters = (res.data || []).map(m => ({
            ...m,
            _days: this.calcDaysUntil(m.matterTime)
          })).slice(0, 5)
          return
        }
      } catch (e) { /* ignore */ }
      // 降级：获取所有待完成事项，取前5条
      try {
        const res2 = await api.getMattersByUser(this.userId, 0)
        if (res2.code === 200) {
          const matters = (res2.data || []).sort((a, b) => (a.matterTime || '').localeCompare(b.matterTime || ''))
          this.upcomingMatters = matters.map(m => ({
            ...m,
            _days: this.calcDaysUntil(m.matterTime)
          })).slice(0, 5)
        }
      } catch (e2) { /* ignore */ }
    },
    calcDaysUntil(timeStr) {
      if (!timeStr) return 99
      const target = new Date(timeStr.replace(' ', 'T'))
      const now = new Date()
      const diff = target - now
      return Math.max(0, Math.ceil(diff / (1000 * 60 * 60 * 24)))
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
      this.weatherAdcode = localStorage.getItem('weatherAdcode') || ''
      // 优先使用缓存（30分钟内有效），避免每次进入首页都重新请求
      const cached = this._getWeatherCache()
      if (cached) {
        this.weatherDays = cached.days
        this.weatherCityName = cached.cityName || this.weatherCityName
        this.weatherLoading = false
        return
      }
      this.loadWeather()
    },
    _getWeatherCache() {
      try {
        const data = localStorage.getItem('weatherCacheData')
        const time = localStorage.getItem('weatherCacheTime')
        const adcode = localStorage.getItem('weatherCacheAdcode') || ''
        if (!data || !time) return null
        // 缓存1小时有效
        if (Date.now() - parseInt(time) > 60 * 60 * 1000) return null
        // 城市编码变了则缓存失效
        if (adcode !== (this.weatherAdcode || '__auto__')) return null
        return JSON.parse(data)
      } catch (e) {
        return null
      }
    },
    _setWeatherCache(days, cityName) {
      try {
        localStorage.setItem('weatherCacheData', JSON.stringify({ days, cityName }))
        localStorage.setItem('weatherCacheTime', Date.now().toString())
        localStorage.setItem('weatherCacheAdcode', this.weatherAdcode || '__auto__')
      } catch (e) { /* ignore */ }
    },
    async openCityPicker() {
      this.showCityPicker = true
      this.citySearchKeyword = ''
      this.citySearchResults = []
    },
    onCitySearchInput() {
      if (this.citySearchTimer) clearTimeout(this.citySearchTimer)
      const kw = this.citySearchKeyword.trim()
      if (!kw) {
        this.citySearchResults = []
        return
      }
      this.citySearchTimer = setTimeout(() => {
        this.doCitySearch(kw)
      }, 300)
    },
    async doCitySearch(keywords) {
      this.citySearchLoading = true
      try {
        const res = await api.searchCity(keywords)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        this.citySearchResults = data.tips || []
      } catch (e) {
        this.citySearchResults = []
      } finally {
        this.citySearchLoading = false
      }
    },
    selectCity(item) {
      this.weatherCityName = item.name
      this.weatherAdcode = item.adcode
      localStorage.setItem('weatherCityName', item.name)
      localStorage.setItem('weatherAdcode', item.adcode)
      this.showCityPicker = false
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this.loadWeather(true)
    },
    selectAutoLocation() {
      this.weatherCityName = ''
      this.weatherAdcode = ''
      localStorage.removeItem('weatherCityName')
      localStorage.removeItem('weatherAdcode')
      this.showCityPicker = false
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this.loadWeather(true)
    },
    async refreshWeather() {
      // 强制刷新，绕过缓存
      await this.loadWeather(true)
    },
    async loadWeather(forceRefresh) {
      // 非强制刷新时，检查缓存
      if (!forceRefresh) {
        const cached = this._getWeatherCache()
        if (cached) {
          this.weatherDays = cached.days
          this.weatherCityName = cached.cityName || this.weatherCityName
          this.weatherLoading = false
          return
        }
      }
      this.weatherLoading = true
      this.weatherError = ''
      this.weatherDays = []
      try {
        const res = await api.getWeather(this.weatherAdcode || undefined)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.error) { this.weatherError = data.error; return }

        // 更新城市名（自动定位时存储，指定城市时以API返回为准）
        if (data.city) {
          this.weatherCityName = data.city
          if (!this.weatherAdcode) {
            // 自动定位模式：存储城市名
            localStorage.setItem('weatherCityName', data.city)
          } else {
            // 已指定城市：也更新localStorage以保持一致
            localStorage.setItem('weatherCityName', data.city)
          }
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
        // 缓存天气数据
        this._setWeatherCache(this.weatherDays, this.weatherCityName)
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
.lg-rounded.birthday-item {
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
/* 明天 —— 浅蓝遮罩 */
.upcoming-item.tomorrow {
  background: #e3f2fd;
}
.upcoming-item.tomorrow:hover {
  background: #bbdefb;
}
/* 深色模式：今天 & 明天遮罩 */
.dark-mode .upcoming-item.urgent {
  background: rgba(255,152,0,0.12);
}
.dark-mode .upcoming-item.urgent:hover {
  background: rgba(255,152,0,0.2);
}
.dark-mode .upcoming-item.tomorrow {
  background: rgba(66,133,244,0.1);
}
.dark-mode .upcoming-item.tomorrow:hover {
  background: rgba(66,133,244,0.18);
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
.upcoming-dot.tomorrow {
  background: #4285f4;
}
.dark-mode .upcoming-dot.tomorrow {
  background: #669df6;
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
.upcoming-days-badge {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 100px;
  background: var(--bg-card);
  color: var(--text-secondary);
  flex-shrink: 0;
  align-self: center;
}
.upcoming-days-badge.urgent {
  background: #ff9800;
  color: #fff;
}
.upcoming-days-badge.tomorrow {
  background: #4285f4;
  color: #fff;
}
.dark-mode .upcoming-days-badge.urgent {
  background: #e68900;
}
.dark-mode .upcoming-days-badge.tomorrow {
  background: #5b9cf5;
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
/* 明天生日 */
.birthday-item.tomorrow-birthday {
  background: linear-gradient(135deg, #e8f0fe, #d2e3fc);
  border: 1px solid #4285f4;
}
.dark-mode .birthday-item.tomorrow-birthday {
  background: linear-gradient(135deg, rgba(66,133,244,0.12), rgba(66,133,244,0.06));
  border-color: rgba(66,133,244,0.35);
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
.birthday-badge.tomorrow {
  background: #4285f4;
  color: #fff;
}
.dark-mode .birthday-badge.today {
  background: #e68900;
}
.dark-mode .birthday-badge.tomorrow {
  background: #5b9cf5;
}

/* ===== 城市选择弹窗（仅布局，主题样式见 global.css）===== */
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
}
.city-picker-card {
  width: 380px;
  max-width: 90vw;
  max-height: 70vh;
  display: flex;
  flex-direction: column;
}
.city-picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  font-size: 15px;
  font-weight: 600;
}
.city-picker-close {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  padding: 0 4px;
  line-height: 1;
}
.city-picker-search {
  margin: 12px 16px;
  flex-shrink: 0;
}
/* Metro 搜索框（复用样式） */
.city-picker-search.metro-search {
  position: relative;
  display: flex;
  align-items: center;
}
.city-picker-search .search-icon {
  position: absolute;
  left: 10px;
  width: 16px;
  height: 16px;
  color: #aaa;
  pointer-events: none;
  z-index: 1;
}
.city-picker-search .metro-search-input {
  padding-left: 32px !important;
  padding-right: 32px !important;
}
.city-picker-search .search-clear {
  position: absolute;
  right: 4px;
  border: none;
  background: none;
  color: #999;
  cursor: pointer;
  font-size: 14px;
  padding: 4px 6px;
  line-height: 1;
  z-index: 1;
}
.city-picker-search .search-clear:hover {
  color: #555;
}
.city-picker-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px 8px;
}
.city-picker-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.city-picker-item.auto-locate {
  padding-bottom: 14px;
}
.city-picker-info {
  flex: 1;
  min-width: 0;
}
.city-picker-name {
  font-size: 14px;
  font-weight: 500;
}
.city-picker-district {
  font-size: 12px;
  margin-top: 1px;
}
.city-picker-check {
  font-weight: 700;
  font-size: 16px;
  flex-shrink: 0;
}
.city-picker-empty {
  text-align: center;
  padding: 30px 0;
  font-size: 13px;
}
</style>
