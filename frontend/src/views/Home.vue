<template>
  <div class="page-container">
    <!-- 仪表盘：天气 + 统计 -->
    <div class="dashboard-row">
      <!-- 天气信息 -->
      <div class="weather-card" @click="$router.push('/Weather')" title="点击查看详细天气 · 长按管理城市" @touchstart="onCardTouchStart" @touchmove="onCardTouchMove" @touchend="onCardTouchEnd">
        <div v-if="weatherLoading" style="font-size:13px;opacity:0.8;flex:1;text-align:center;">获取天气中...</div>
        <div v-else-if="weatherError" style="font-size:13px;opacity:0.8;flex:1;text-align:center;">{{ weatherError }}</div>
        <template v-else>
          <div style="text-align:center;margin-bottom:6px;">
            <div style="font-size:13px;font-weight:600;opacity:0.9;margin-bottom:4px;">{{ weatherCityName || '当前位置' }}</div>
            <div style="display:flex;align-items:center;justify-content:center;gap:2px;">
              <button @click.stop="refreshWeather" :disabled="weatherLoading" v-html="$icons.refresh" class="weather-action-btn" title="刷新天气"></button>
              <button @click.stop="openCityPicker" class="weather-action-btn" title="更换城市">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              </button>
            </div>
          </div>
          <div v-for="(day, idx) in weatherDays.slice(0, 3)" :key="idx" class="weather-day">
            <div style="font-size:13px;">{{ day.label }}</div>
            <div class="weather-icon" v-html="day.icon"></div>
            <div class="weather-temp">{{ day.temp }}</div>
            <div style="font-size:10px;opacity:0.8;">{{ day.desc }}</div>
          </div>
          <!-- 上下箭头（预报卡片右边） -->
          <div class="weather-card-arrows" v-if="weatherCityCount > 0" @click.stop>
            <button class="weather-arrow-btn" @click="prevWeatherCity" title="上一个城市">
              <span class="arrow-icon arrow-up">▲</span>
            </button>
            <button class="weather-arrow-btn" @click="nextWeatherCity" title="下一个城市">
              <span class="arrow-icon arrow-down">▼</span>
            </button>
          </div>
        </template>
      </div>

      <!-- 城市选择弹窗 -->
      <div v-if="showCityPicker" class="modal-overlay" :class="{ 'modal-mobile-top': isMobile }" @click.self="_closeCityPicker()">
        <div class="city-picker-card" :class="{ 'lg-glass': themeStore.themeMode === 'liquidGlass' }">
          <div class="city-picker-header">
            <span>管理城市</span>
            <button class="city-picker-close" @click="_closeCityPicker()">✕</button>
          </div>
          <div class="metro-search city-picker-search">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              ref="citySearchInput"
              v-model="citySearchKeyword"
              class="form-input metro-search-input"
              placeholder="搜索城市..."
              @input="onCitySearchInput"
              @focus="onCitySearchFocus"
              autofocus
            />
            <button v-if="citySearchKeyword" class="search-clear" @click="citySearchKeyword='';citySearchResults=[]">✕</button>
          </div>
          <div class="city-picker-list">
            <!-- 自动定位（非搜索模式） -->
            <div v-if="!citySearchKeyword" class="city-picker-item auto-locate" :class="{ active: weatherActiveIndex === -1 }" @click="selectAutoLocation">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/></svg>
              <div class="city-picker-info">
                <div class="city-picker-name">自动定位</div>
                <div class="city-picker-district">根据IP自动获取当前位置</div>
              </div>
              <span v-if="weatherActiveIndex === -1" class="city-picker-check">✓</span>
            </div>
            <!-- 已保存城市（非搜索模式） -->
            <template v-if="!citySearchKeyword">
              <div
                v-for="(city, idx) in weatherSavedCities"
                :key="city.adcode"
                class="city-picker-item saved-item"
                :class="{ active: weatherActiveIndex === idx }"
                @click="switchToCity(idx)"
              >
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
                <div class="city-picker-info">
                  <div class="city-picker-name">{{ city.name }}</div>
                </div>
                <button class="city-remove-btn" @click.stop="removeWeatherCity(idx)" title="移除">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
                </button>
              </div>
            </template>
            <!-- 搜索结果 -->
            <div
              v-for="item in citySearchResults"
              :key="item.adcode"
              class="city-picker-item"
              @click="addWeatherCity(item)"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
              <div class="city-picker-info">
                <div class="city-picker-name">{{ item.name }}</div>
                <div class="city-picker-district">{{ item.district || '' }}</div>
              </div>
              <span v-if="isCityInList(item.adcode)" class="city-picker-check saved">已添加</span>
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
import { theme, getWeatherSettings, saveWeatherSettings } from '../store/theme'
import { getWeatherIcon } from '../utils/weatherIcons'
import { hapticLongPress, hapticLight } from '../utils/haptic'
import { requestPermission, checkAndNotify, checkBirthdayNotify } from '../utils/notification'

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
      weatherActiveIndex: -1,
      weatherAutoName: '',
      weatherSavedCities: [],
      showCityPicker: false,
      citySearchKeyword: '',
      citySearchResults: [],
      citySearchLoading: false,
      citySearchTimer: null,
      _lastAutoCityName: (() => { try { return localStorage.getItem('weather_last_auto_city') || '' } catch(e) { return '' } })(),
      touchStartX: 0,
      touchStartY: 0,
      longPressTimer: null,
      longPressTriggered: false,
      statsCards: [],
      recentContacts: [],
      upcomingMatters: [],
      birthdayContacts: [],
      isMobile: false,
      _weatherVersionSeen: 0   // 跟踪已处理的天气设置版本
    }
  },
  computed: {
    visibleStatsCards() {
      // 手机模式隐藏"黑名单"和"已完成"
      if (this.isMobile) {
        return this.statsCards.filter(s => s.key !== 'blocked' && s.key !== 'completed')
      }
      return this.statsCards
    },
    weatherCityCount() {
      return this.weatherSavedCities.length
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    // 进入首页时请求通知权限（静默请求，用户可拒绝）
    requestPermission()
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
    this._detachKeyboardListener()
  },
  watch: {
    // 监听天气设置版本号：当 loadUserSettings 从服务端拉回天气数据后，自动重新初始化
    'themeStore._weatherVersion'(newVer) {
      if (newVer <= this._weatherVersionSeen) return
      this._weatherVersionSeen = newVer
      // 仅在首页天气尚未初始化或城市列表为空时重新加载
      const ws = getWeatherSettings()
      const hasCities = (ws.savedCities || []).length > 0
      if (hasCities || this.weatherSavedCities.length === 0) {
        this._loadSharedCities()
        this.loadWeather()
      }
    },
    // 主题切换时重新处理天气图标（从缓存读取原始数据，无需网络请求）
    'themeStore.themeMode'() {
      const cached = this._getWeatherCache()
      if (cached && cached.raw) {
        this.weatherDays = this._processCardDays(cached.raw)
      }
    }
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
        // 获取较多联系人以便按最近访问排序，取前4条
        const res = await api.getContactList(this.userId, 1, 50, 0)
        if (res.code === 200) {
          let list = res.data.list || []
          // 按 localStorage 中的最近访问时间降序排列
          list.sort((a, b) => {
            const ta = parseInt(localStorage.getItem('recentAccess_' + a.ctId) || '0')
            const tb = parseInt(localStorage.getItem('recentAccess_' + b.ctId) || '0')
            return tb - ta
          })
          this.recentContacts = list.slice(0, 4)
        }
      } catch (e) { /* ignore */ }
    },
    async loadUpcomingMatters() {
      try {
        const res = await api.getUpcomingMatters(this.userId)
        if (res.code === 200) {
          const matters = res.data || []
          this.upcomingMatters = matters.map(m => ({
            ...m,
            _days: this.calcDaysUntil(m.matterTime)
          })).slice(0, 5)
          // 首页加载时也检查今日事项并推送通知
          checkAndNotify(matters, this.userId)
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
          checkAndNotify(matters, this.userId)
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
          const birthdays = (res.data || []).map(b => ({
            ...b,
            _days: parseInt(b.ctAd) || 0
          }))
          this.birthdayContacts = birthdays
          // 加载时同时检查生日通知
          checkBirthdayNotify(birthdays)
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
      // 从共享 localStorage 读取城市列表和当前索引
      this._loadSharedCities()
      this._weatherVersionSeen = theme._weatherVersion
      this.loadWeather()
    },
    _loadSharedCities() {
      // 从账户绑定设置中加载（theme store 负责服务端同步）
      const ws = getWeatherSettings()
      this.weatherSavedCities = ws.savedCities || []
      this.weatherActiveIndex = ws.activeCityIndex != null ? ws.activeCityIndex : -1
      // 同步当前城市信息
      this._syncCurrentCity()
    },
    _saveCities() {
      saveWeatherSettings(this.weatherSavedCities, this.weatherActiveIndex)
    },
    _syncCurrentCity() {
      if (this.weatherActiveIndex >= 0 && this.weatherActiveIndex < this.weatherSavedCities.length) {
        const city = this.weatherSavedCities[this.weatherActiveIndex]
        this.weatherCityName = city.name
        this.weatherAdcode = city.adcode
      } else {
        this.weatherAdcode = ''
        // 自动定位时保留现有名称，避免因 weatherAutoName 为空而显示"当前位置"
        // 如果所有数据都为空，从 localStorage 取最后已知的定位名作为兜底
        this.weatherCityName = this.weatherAutoName || this.weatherCityName || this._lastAutoCityName
        this.weatherActiveIndex = -1
      }
    },
    prevWeatherCity() {
      if (this.weatherSavedCities.length === 0) return
      if (this.weatherActiveIndex <= -1) {
        this.weatherActiveIndex = this.weatherSavedCities.length - 1
      } else {
        this.weatherActiveIndex = this.weatherActiveIndex - 1
      }
      this._applyCityChange()
    },
    nextWeatherCity() {
      if (this.weatherSavedCities.length === 0) return
      if (this.weatherActiveIndex >= this.weatherSavedCities.length - 1) {
        this.weatherActiveIndex = -1
      } else {
        this.weatherActiveIndex = this.weatherActiveIndex + 1
      }
      this._applyCityChange()
    },
    _applyCityChange() {
      this._saveCities()
      this._syncCurrentCity()
      this.loadWeather()
    },
    onCardTouchStart(e) {
      this.touchStartX = e.changedTouches[0].clientX
      this.touchStartY = e.changedTouches[0].clientY
      this.longPressTriggered = false
      this.longPressTimer = setTimeout(() => {
        this.longPressTriggered = true
        // 触觉反馈：长按打开城市管理
        hapticLongPress()
        this.openCityPicker()
      }, 500)
    },
    onCardTouchMove() {
      if (this.longPressTimer) { clearTimeout(this.longPressTimer); this.longPressTimer = null }
    },
    onCardTouchEnd(e) {
      if (this.longPressTimer) { clearTimeout(this.longPressTimer); this.longPressTimer = null }
      if (this.longPressTriggered) return
      if (this.weatherSavedCities.length === 0) return
      const dx = e.changedTouches[0].clientX - this.touchStartX
      const dy = e.changedTouches[0].clientY - this.touchStartY
      if (Math.abs(dx) < 40 || Math.abs(dx) < Math.abs(dy)) return
      if (dx > 0) { this.prevWeatherCity() } else { this.nextWeatherCity() }
    },
    _getWeatherCache() {
      try {
        const key = 'weatherCache_' + (this.weatherAdcode || '__auto__')
        const raw = localStorage.getItem(key)
        if (!raw) return null
        const data = JSON.parse(raw)
        if (Date.now() - data.time > 60 * 60 * 1000) return null
        return data
      } catch (e) { return null }
    },
    _setWeatherCache(rawForecast, cityName, ipCity) {
      try {
        const key = 'weatherCache_' + (this.weatherAdcode || '__auto__')
        localStorage.setItem(key, JSON.stringify({
          raw: rawForecast, time: Date.now(),
          cityName: cityName || this.weatherCityName,
          ipCity: ipCity || ''
        }))
      } catch (e) { /* ignore */ }
    },
    _processCardDays(rawForecast) {
      const arr = rawForecast || []
      const labels = ['今天', '明天', '后天', '大后天']
      const isMetro = this.themeStore.themeMode !== 'liquidGlass'
      const mapIcon = (d) => getWeatherIcon(d, isMetro)
      const result = []
      for (let i = 0; i < Math.min(arr.length, 4); i++) {
        const d = arr[i]
        let dateStr = ''
        if (d.date) { const p = d.date.split('-'); if (p.length === 3) dateStr = `${parseInt(p[1])}/${parseInt(p[2])}` }
        const dayD = d.dayDesc || ''; const nightD = d.nightDesc || ''
        const desc = (nightD && nightD !== dayD) ? dayD + '转' + nightD : dayD
        result.push({
          label: dateStr ? `${labels[i]} ${dateStr}` : labels[i],
          icon: mapIcon(dayD),
          temp: `${d.dayTemp ?? 0}°/${d.nightTemp ?? 0}°`,
          desc
        })
      }
      return result
    },
    async openCityPicker() {
      this.showCityPicker = true
      this.citySearchKeyword = ''
      this.citySearchResults = []
      // 移动端：监听键盘弹起，自适应滚动
      this._attachKeyboardListener()
    },
    onCitySearchFocus() {
      // 手机输入法适配：延迟滚动确保键盘弹出后再将搜索框移至可见区域
      if (!this.isMobile) return
      this._scrollSearchIntoView()
    },
    _scrollSearchIntoView() {
      this.$nextTick(() => {
        setTimeout(() => {
          const el = this.$refs.citySearchInput
          if (el && this.showCityPicker) {
            el.scrollIntoView({ block: 'center', behavior: 'smooth' })
          }
        }, 350)
      })
    },
    _attachKeyboardListener() {
      if (!this.isMobile || !window.visualViewport) return
      this._onViewportResize = () => {
        if (this.showCityPicker) {
          this._scrollSearchIntoView()
        }
      }
      window.visualViewport.addEventListener('resize', this._onViewportResize)
    },
    _detachKeyboardListener() {
      if (this._onViewportResize && window.visualViewport) {
        window.visualViewport.removeEventListener('resize', this._onViewportResize)
        this._onViewportResize = null
      }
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
    _closeCityPicker() {
      this.showCityPicker = false
      this._detachKeyboardListener()
    },
    switchToCity(idx) {
      if (idx >= 0 && idx < this.weatherSavedCities.length) {
        this.weatherActiveIndex = idx
        this._syncCurrentCity()
        this._saveCities()
      }
      this._closeCityPicker()
      this.loadWeather(true)
    },
    selectAutoLocation() {
      this.weatherActiveIndex = -1
      this.weatherAdcode = ''
      this.weatherCityName = ''
      this._saveCities()
      this._closeCityPicker()
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this.loadWeather(true)
    },
    addWeatherCity(item) {
      if (this.isCityInList(item.adcode)) {
        // 已存在，直接切过去
        const idx = this.weatherSavedCities.findIndex(c => c.adcode === item.adcode)
        this.switchToCity(idx)
        return
      }
      this.weatherSavedCities.push({ name: item.name, adcode: item.adcode })
      this.weatherActiveIndex = this.weatherSavedCities.length - 1
      this._saveCities()
      this._syncCurrentCity()
      this._closeCityPicker()
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this.loadWeather(true)
    },
    removeWeatherCity(idx) {
      this.weatherSavedCities.splice(idx, 1)
      if (this.weatherActiveIndex >= this.weatherSavedCities.length) {
        this.weatherActiveIndex = this.weatherSavedCities.length > 0 ? this.weatherSavedCities.length - 1 : -1
      }
      this._saveCities()
      this._syncCurrentCity()
      this.loadWeather(true)
    },
    isCityInList(adcode) {
      return this.weatherSavedCities.some(c => c.adcode === adcode)
    },
    async refreshWeather() {
      // 同步城市列表，但保留当前选中状态（不被天气页的设置覆盖）
      const savedIndex = this.weatherActiveIndex
      const savedAdcode = this.weatherAdcode
      const savedCityName = this.weatherCityName
      this._loadSharedCities()
      this.weatherActiveIndex = savedIndex
      this.weatherAdcode = savedAdcode
      this.weatherCityName = savedCityName
      try { localStorage.removeItem('weatherCache_' + (this.weatherAdcode || '__auto__')) } catch (e) { /* ignore */ }
      await this.loadWeather(true)
    },
    async loadWeather(forceRefresh) {
      // 非强制刷新时，检查缓存
      if (!forceRefresh) {
        const cached = this._getWeatherCache()
        if (cached) {
          this.weatherDays = this._processCardDays(cached.raw)
          // 自动定位时优先用ipCity（更精确的区/县名）
          if (!this.weatherAdcode) {
            this.weatherCityName = cached.ipCity || cached.cityName || this.weatherCityName
            if (this.weatherCityName) {
              this._lastAutoCityName = this.weatherCityName
              try { localStorage.setItem('weather_last_auto_city', this.weatherCityName) } catch (e) { /* ignore */ }
            }
          } else {
            this.weatherCityName = cached.cityName || this.weatherCityName
          }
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

        // 自动定位：优先用IP定位名（更精确的区/县），没有则降级为天气API市名
        if (!this.weatherAdcode) {
          this.weatherAutoName = data.ipCity || data.city || ''
          this.weatherCityName = data.ipCity || data.city || ''
          // 持久化最后定位城市，防止后续数据丢失时显示"当前位置"
          if (this.weatherCityName) {
            this._lastAutoCityName = this.weatherCityName
            try { localStorage.setItem('weather_last_auto_city', this.weatherCityName) } catch (e) { /* ignore */ }
          }
        }

        const forecastArr = data.forecast || []
        // 缓存原始数据（同时保存ipCity供自动定位时精确显示）
        this._setWeatherCache(forecastArr, data.city, data.ipCity)
        this.weatherDays = this._processCardDays(forecastArr)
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

/* ===== 天气卡片右侧上下箭头 ===== */
.weather-card-arrows {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
  margin-left: 2px;
}
.weather-arrow-btn {
  width: 30px;
  height: 30px;
  border: 1px solid rgba(255,255,255,0.25);
  background: rgba(255,255,255,0.1);
  color: rgba(255,255,255,0.7);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background 0.2s, border-color 0.2s, color 0.2s, transform 0.15s;
  -webkit-tap-highlight-color: transparent;
  padding: 0;
}
.arrow-icon {
  font-size: 12px;
  line-height: 1;
  display: flex;
}
.arrow-up { transform: translateY(-2px); }
.arrow-down { transform: translateY(2px); }
.weather-arrow-btn:hover {
  background: rgba(255,255,255,0.25);
  border-color: rgba(255,255,255,0.5);
  color: #fff;
}
.weather-arrow-btn:active {
  transform: scale(0.88);
  background: rgba(255,255,255,0.35);
}

/* ===== 天气卡片顶部操作按钮（刷新 + 定位）===== */
.weather-action-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 2px 4px;
  display: inline-flex;
  align-items: center;
  color: #fff;
  opacity: 0.7;
  transition: opacity 0.2s;
  -webkit-tap-highlight-color: transparent;
}
.weather-action-btn:hover {
  opacity: 1;
}
.weather-action-btn:active {
  opacity: 0.5;
}
.weather-action-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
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
  position: relative;
  border-radius: 14px;
  background: rgba(255,255,255,0.38) !important;
  border: 1px solid rgba(255,255,255,0.5);
  background-clip: padding-box;
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    inset 0 -1px 0 rgba(0,0,0,0.03),
    0 2px 10px rgba(0,0,0,0.06);
  transition: all 0.3s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.lg-rounded.stat-icon::after {
  content: '';
  position: absolute;
  top: 2px; left: 4px; right: 4px; height: 10px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%, rgba(255,255,255,0.5) 0%, transparent 70%);
  pointer-events: none;
  z-index: 2;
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
  border-radius: 0;
  background: var(--bg-card);
  color: var(--text-secondary);
  flex-shrink: 0;
  align-self: center;
}
/* 液态玻璃：胶囊圆角 */
.theme-liquid-glass .upcoming-days-badge {
  border-radius: 100px;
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
    gap: 10px;
    margin-bottom: 10px;
  }
  .dashboard-row .weather-card {
    min-width: 0;
    margin-bottom: 0;
  }
  .dashboard-row .stats-panel {
    margin-bottom: 0;
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }
  .home-two-col {
    grid-template-columns: 1fr;
    gap: 10px;
    margin-bottom: 10px;
  }
  .quick-actions-card {
    margin-bottom: 10px;
  }
  .quick-actions-row {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;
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
  border-radius: 0;
  background: var(--bg-card);
  color: var(--text-secondary);
  flex-shrink: 0;
}
/* 液态玻璃：胶囊圆角 */
.theme-liquid-glass .birthday-badge {
  border-radius: 100px;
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
/* 手机端：弹窗靠顶对齐，键盘弹出时搜索框不被遮挡 */
.modal-overlay.modal-mobile-top {
  align-items: flex-start;
  padding-top: 12vh;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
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
.city-picker-item.saved-item { justify-content: space-between; }
.city-picker-item.saved-item.active {
  background: var(--theme-primary-glass);
}
.city-remove-btn {
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: 8px;
  display: flex;
  align-items: center;
  border-radius: 50%;
  transition: color 0.15s, background 0.15s;
  min-width: 36px; min-height: 36px;
  justify-content: center;
  -webkit-tap-highlight-color: transparent;
}
.city-remove-btn:hover { color: #ea4335; background: rgba(234,67,53,0.08); }
.city-picker-check.saved {
  font-size: 12px;
  font-weight: 600;
  color: var(--theme-primary);
}

/* ============================================
   响应式：城市选择弹窗宽度（对齐 Weather.vue）
   ============================================ */
@media (min-width: 480px) {
  .city-picker-card { width: 420px; }
}
@media (min-width: 1024px) {
  .city-picker-card { width: 460px; }
}
@media (min-width: 1400px) {
  .city-picker-card { width: 500px; }
}
</style>

<style>
/* 液态玻璃统计图标 — 深色模式 */
.theme-liquid-glass.dark-mode .lg-rounded.stat-icon {
  background: rgba(255,255,255,0.08) !important;
  border-color: rgba(255,255,255,0.1);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.05),
    inset 0 -1px 0 rgba(0,0,0,0.35),
    0 2px 10px rgba(0,0,0,0.25);
}
.theme-liquid-glass.dark-mode .lg-rounded.stat-icon::after {
  background: radial-gradient(ellipse at 50% 0%, rgba(255,255,255,0.06) 0%, transparent 70%);
}

/* 液态玻璃 — 城市管理面板 */
.theme-liquid-glass .city-picker-card.lg-glass {
  border-radius: 24px;
  background: rgba(255,255,255,0.72);
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale))) saturate(200%);
  border: 1px solid rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    0 8px 40px rgba(0,0,0,0.1);
}
.theme-liquid-glass.dark-mode .city-picker-card.lg-glass {
  background: rgba(28,28,32,0.82);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 8px 40px rgba(0,0,0,0.5);
}
</style>
