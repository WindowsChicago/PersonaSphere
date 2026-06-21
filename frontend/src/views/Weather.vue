<template>
  <div class="weather-page" :class="{ 'is-liquid': isLiquid, 'is-dark': isDark }">
    <!-- 加载中 -->
    <div v-if="loading" class="weather-loading">
      <div class="loading-spinner"></div>
      <span>获取天气中...</span>
    </div>

    <!-- 错误 -->
    <div v-else-if="error" class="weather-error">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
      <p>{{ error }}</p>
      <button class="retry-btn" @click="loadWeather(true)">重试</button>
    </div>

    <template v-else>
      <!-- ──────── 顶部：城市 + 操作按钮 ──────── -->
      <div class="weather-header">
        <div class="header-city-row">
          <h2 class="city-name">{{ currentCityName || '当前位置' }}</h2>
          <div class="header-actions">
            <button class="action-btn" @click="refreshWeather" :disabled="loading" title="刷新天气">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>
            </button>
            <button class="action-btn" @click="openCityManager" title="管理城市">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2L2 7l10 5 10-5-10-5z"/><path d="M2 17l10 5 10-5"/><path d="M2 12l10 5 10-5"/></svg>
            </button>
          </div>
        </div>

        <!-- ──────── 城市切换标签 ──────── -->
        <div class="city-tabs" :class="{ 'lg-tabs': isLiquid }">
          <button
            class="city-tab"
            :class="{ active: activeCityIndex === -1, 'lg-tab': isLiquid }"
            @click="switchCity(-1)"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="12" cy="12" r="3"/><path d="M12 2v4m0 12v4M2 12h4m12 0h4"/></svg>
            <span>当前位置</span>
          </button>
          <button
            v-for="(city, idx) in savedCities"
            :key="city.adcode"
            class="city-tab"
            :class="{ active: activeCityIndex === idx, 'lg-tab': isLiquid }"
            @click="switchCity(idx)"
          >
            {{ city.name }}
          </button>
          <button
            v-if="savedCities.length < 4"
            class="city-tab city-tab-add"
            :class="{ 'lg-tab': isLiquid }"
            @click="openCityManager"
            title="添加城市"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          </button>
        </div>
      </div>

      <!-- ──────── 今日天气英雄区 ──────── -->
      <div class="hero-section" :class="{ 'lg-hero': isLiquid }">
        <div class="hero-main">
          <div class="hero-icon">{{ todayWeather.icon }}</div>
          <div class="hero-temp-row">
            <span class="hero-temp">{{ todayWeather.dayTemp }}°</span>
            <span class="hero-temp-divider">/</span>
            <span class="hero-temp-low">{{ todayWeather.nightTemp }}°</span>
          </div>
          <div class="hero-desc">{{ todayWeather.dayDesc }}</div>
          <div class="hero-date">{{ todayWeather.dateStr }} {{ todayWeather.week }}</div>
        </div>
        <!-- 装饰圆环 -->
        <div class="hero-ring hero-ring-1"></div>
        <div class="hero-ring hero-ring-2"></div>
      </div>

      <!-- ──────── 详细信息卡片 ──────── -->
      <div class="detail-grid">
        <!-- 风力 -->
        <div class="detail-item" :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }">
          <div class="detail-icon-wrap">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"><path d="M9.59 4.59A2 2 0 1 1 11 8H2m10.59 11.41A2 2 0 1 0 14 16H2m15.73-8.27A2.5 2.5 0 1 1 19.5 12H2"/></svg>
          </div>
          <div class="detail-label">白天风力</div>
          <div class="detail-value">{{ todayWeather.dayWind || '--' }} {{ todayWeather.dayPower || '' }}</div>
        </div>
        <!-- 夜间风力 -->
        <div class="detail-item" :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }">
          <div class="detail-icon-wrap">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"><path d="M17.66 7.93A10 10 0 0 0 2.83 17.17M2 12a10 10 0 0 1 15.66-2.07"/><path d="M20.6 16.6A4 4 0 0 0 18 8"/></svg>
          </div>
          <div class="detail-label">夜间风力</div>
          <div class="detail-value">{{ todayWeather.nightWind || '--' }} {{ todayWeather.nightPower || '' }}</div>
        </div>
        <!-- 白天天气 -->
        <div class="detail-item" :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }">
          <div class="detail-icon-wrap">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>
          </div>
          <div class="detail-label">白天天气</div>
          <div class="detail-value">{{ todayWeather.dayDesc || '--' }}</div>
        </div>
        <!-- 夜间天气 -->
        <div class="detail-item" :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }">
          <div class="detail-icon-wrap">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
          </div>
          <div class="detail-label">夜间天气</div>
          <div class="detail-value">{{ todayWeather.nightDesc || '--' }}</div>
        </div>
      </div>

      <!-- ──────── 四天预报 ──────── -->
      <div class="forecast-section">
        <h3 class="section-title">未来预报</h3>
        <div class="forecast-list" :class="{ 'lg-forecast': isLiquid }">
          <div
            v-for="(day, idx) in forecastDays"
            :key="idx"
            class="forecast-card"
            :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid, 'today-forecast': idx === 0 }"
          >
            <div class="fc-day">{{ day.label }}</div>
            <div class="fc-date">{{ day.dateStr }} {{ day.week }}</div>
            <div class="fc-icon">{{ day.icon }}</div>
            <div class="fc-temps">
              <span class="fc-high">{{ day.dayTemp }}°</span>
              <span class="fc-low">{{ day.nightTemp }}°</span>
            </div>
            <div class="fc-desc">{{ day.desc }}</div>
            <div class="fc-wind">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M9.59 4.59A2 2 0 1 1 11 8H2m10.59 11.41A2 2 0 1 0 14 16H2m15.73-8.27A2.5 2.5 0 1 1 19.5 12H2"/></svg>
              {{ day.dayWind }} {{ day.dayPower }}
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- ──────── 城市管理面板 ──────── -->
    <div v-if="showCityManager" class="modal-overlay" @click.self="showCityManager = false">
      <div class="city-manager-card" :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }">
        <div class="city-picker-header">
          <span>管理城市（最多4个）</span>
          <button class="city-picker-close" @click="showCityManager = false">✕</button>
        </div>

        <!-- 搜索栏 -->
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

        <!-- 搜索结果 -->
        <div class="city-picker-list" v-if="citySearchKeyword && citySearchResults.length > 0">
          <div
            v-for="item in citySearchResults"
            :key="item.adcode"
            class="city-picker-item"
            @click="addCity(item)"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            <div class="city-picker-info">
              <div class="city-picker-name">{{ item.name }}</div>
              <div class="city-picker-district">{{ item.district || '' }}</div>
            </div>
            <span v-if="isCitySaved(item.adcode)" class="city-picker-check saved">已添加</span>
          </div>
        </div>

        <!-- 已保存城市列表 -->
        <div class="city-manager-divider" v-if="savedCities.length > 0 && !citySearchKeyword">已保存</div>
        <div class="city-picker-list" v-if="savedCities.length > 0 && !citySearchKeyword">
          <div
            v-for="(city, idx) in savedCities"
            :key="city.adcode"
            class="city-picker-item saved-item"
            :class="{ active: activeCityIndex === idx }"
            @click="switchCity(idx); showCityManager = false"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
            <div class="city-picker-info">
              <div class="city-picker-name">{{ city.name }}</div>
            </div>
            <button class="city-remove-btn" @click.stop="removeCity(idx)" title="移除">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
            </button>
          </div>
        </div>

        <div v-if="citySearchKeyword && citySearchResults.length === 0 && !citySearchLoading" class="city-picker-empty">
          未找到匹配的城市
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { theme } from '../store/theme'

const SAVED_CITIES_KEY = 'weatherSavedCities'
const ACTIVE_INDEX_KEY = 'weatherActiveCityIndex'
const WEATHER_CACHE_PREFIX = 'weatherCache_'

export default {
  name: 'WeatherView',
  data() {
    return {
      themeStore: theme,
      loading: true,
      error: '',
      savedCities: [],
      activeCityIndex: -1,
      forecastDays: [],
      showCityManager: false,
      citySearchKeyword: '',
      citySearchResults: [],
      citySearchLoading: false,
      citySearchTimer: null,
      _autoLocationName: ''
    }
  },
  computed: {
    isLiquid() {
      return this.themeStore.themeMode === 'liquidGlass'
    },
    isDark() {
      return this.themeStore.darkMode
    },
    currentCity() {
      if (this.activeCityIndex >= 0 && this.activeCityIndex < this.savedCities.length) {
        return this.savedCities[this.activeCityIndex]
      }
      return null
    },
    currentCityName() {
      if (this.currentCity) return this.currentCity.name
      return this._autoLocationName || ''
    },
    currentCityAdcode() {
      if (this.currentCity) return this.currentCity.adcode
      return ''
    },
    todayWeather() {
      return this.forecastDays[0] || {
        icon: '🌤️', dayTemp: '--', nightTemp: '--',
        dayDesc: '--', nightDesc: '--',
        dayWind: '--', nightWind: '--',
        dayPower: '', nightPower: '',
        dateStr: '', week: ''
      }
    }
  },
  created() {
    this._loadSavedCities()
    this.initWeather()
  },
  methods: {
    _loadSavedCities() {
      try {
        const raw = localStorage.getItem(SAVED_CITIES_KEY)
        if (raw) {
          this.savedCities = JSON.parse(raw)
        } else {
          const oldName = localStorage.getItem('weatherCityName')
          const oldAdcode = localStorage.getItem('weatherAdcode')
          if (oldAdcode) {
            this.savedCities = [{ name: oldName || oldAdcode, adcode: oldAdcode }]
          }
        }
        const idx = localStorage.getItem(ACTIVE_INDEX_KEY)
        this.activeCityIndex = idx !== null ? parseInt(idx) : (this.savedCities.length > 0 ? 0 : -1)
      } catch (e) {
        this.savedCities = []
        this.activeCityIndex = -1
      }
    },
    _saveCities() {
      localStorage.setItem(SAVED_CITIES_KEY, JSON.stringify(this.savedCities))
      localStorage.setItem(ACTIVE_INDEX_KEY, String(this.activeCityIndex))
    },
    _cacheKey() {
      return WEATHER_CACHE_PREFIX + (this.currentCityAdcode || '__auto__')
    },
    _getCache() {
      try {
        const data = localStorage.getItem(this._cacheKey())
        if (!data) return null
        const parsed = JSON.parse(data)
        if (Date.now() - parsed.time > 60 * 60 * 1000) return null
        return parsed
      } catch (e) { return null }
    },
    _setCache(days) {
      try {
        localStorage.setItem(this._cacheKey(), JSON.stringify({
          days, time: Date.now(), cityName: this.currentCityName
        }))
      } catch (e) { /* ignore */ }
    },
    switchCity(index) {
      if (this.activeCityIndex === index && !this.loading) return
      this.activeCityIndex = index
      this._saveCities()
      this.loadWeather()
    },
    addCity(item) {
      if (this.savedCities.length >= 4) return
      if (this.isCitySaved(item.adcode)) return
      this.savedCities.push({ name: item.name, adcode: item.adcode })
      this.activeCityIndex = this.savedCities.length - 1
      this._saveCities()
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this.showCityManager = false
      this.loadWeather(true)
    },
    removeCity(index) {
      this.savedCities.splice(index, 1)
      if (this.activeCityIndex >= this.savedCities.length) {
        this.activeCityIndex = this.savedCities.length > 0 ? this.savedCities.length - 1 : -1
      }
      this._saveCities()
      this.loadWeather()
    },
    isCitySaved(adcode) {
      return this.savedCities.some(c => c.adcode === adcode)
    },
    openCityManager() {
      this.showCityManager = true
      this.citySearchKeyword = ''
      this.citySearchResults = []
    },
    onCitySearchInput() {
      if (this.citySearchTimer) clearTimeout(this.citySearchTimer)
      const kw = this.citySearchKeyword.trim()
      if (!kw) { this.citySearchResults = []; return }
      this.citySearchTimer = setTimeout(() => this.doCitySearch(kw), 300)
    },
    async doCitySearch(keywords) {
      this.citySearchLoading = true
      try {
        const res = await api.searchCity(keywords)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        this.citySearchResults = (data.tips || []).slice(0, 8)
      } catch (e) {
        this.citySearchResults = []
      } finally {
        this.citySearchLoading = false
      }
    },
    async refreshWeather() {
      try { localStorage.removeItem(this._cacheKey()) } catch (e) { /* ignore */ }
      await this.loadWeather(true)
    },
    initWeather() {
      const cached = this._getCache()
      if (cached) {
        this.forecastDays = cached.days
        this.loading = false
        if (this.activeCityIndex === -1 && cached.cityName) {
          this._autoLocationName = cached.cityName
        }
        return
      }
      this.loadWeather()
    },
    async loadWeather(forceRefresh) {
      if (!forceRefresh) {
        const cached = this._getCache()
        if (cached) {
          this.forecastDays = cached.days
          this.loading = false
          if (this.activeCityIndex === -1 && cached.cityName) {
            this._autoLocationName = cached.cityName
          }
          return
        }
      }
      this.loading = true
      this.error = ''
      this.forecastDays = []
      try {
        const res = await api.getWeather(this.currentCityAdcode || undefined)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.error) { this.error = data.error; return }

        if (data.city && this.activeCityIndex === -1) {
          this._autoLocationName = data.city
        }

        const forecastArr = data.forecast || []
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

        for (let i = 0; i < Math.min(forecastArr.length, 4); i++) {
          const day = forecastArr[i]
          let dateStr = ''
          if (day.date) {
            const parts = day.date.split('-')
            if (parts.length === 3) dateStr = `${parseInt(parts[1])}/${parseInt(parts[2])}`
          }
          const dayDesc = day.dayDesc || ''
          const nightDesc = day.nightDesc || ''
          let desc = dayDesc
          if (nightDesc && nightDesc !== dayDesc) {
            desc = dayDesc + '转' + nightDesc
          }
          this.forecastDays.push({
            label: i < 3 ? labels[i] : '大后天',
            dateStr,
            week: day.week || '',
            icon: emojiMap(dayDesc),
            dayTemp: day.dayTemp ?? '--',
            nightTemp: day.nightTemp ?? '--',
            desc,
            dayDesc,
            nightDesc,
            dayWind: day.dayWind || '--',
            nightWind: day.nightWind || '--',
            dayPower: day.dayPower || '--',
            nightPower: day.nightPower || '--'
          })
        }
        this._setCache(this.forecastDays)
      } catch (e) {
        console.error('天气加载失败:', e)
        this.error = '天气加载失败，请检查网络连接'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
/* ============================================
   天气页面 - 全局基础
   ============================================ */
.weather-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 8px 16px 24px;
  color: var(--text-primary);
  position: relative;
}

/* ── 加载/错误状态 ── */
.weather-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  gap: 16px;
  color: var(--text-muted);
  font-size: 14px;
}
.loading-spinner {
  width: 36px;
  height: 36px;
  border: 3px solid var(--border-light);
  border-top-color: var(--theme-primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

.weather-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  gap: 16px;
  color: var(--text-muted);
  text-align: center;
}
.retry-btn {
  padding: 8px 20px;
  border: 1px solid var(--theme-primary);
  background: transparent;
  color: var(--theme-primary);
  font-size: 13px;
  cursor: pointer;
  transition: background 0.15s;
}
.retry-btn:hover { background: var(--theme-primary-glass); }

/* ── 顶部 ── */
.weather-header {
  margin-bottom: 12px;
}
.header-city-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.city-name {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 1px;
}
.header-actions {
  display: flex;
  gap: 8px;
}

/* ===== Metro 主题：扁平矩形，硬朗风格 ===== */
.action-btn {
  width: 42px;
  height: 42px;
  border-radius: 4px;
  border: 1px solid var(--border-light);
  background: var(--bg-card);
  color: var(--text-secondary);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: background 0.15s, border-color 0.15s, color 0.15s, box-shadow 0.15s;
}
.action-btn:hover {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12);
}
.action-btn:active {
  transform: scale(0.95);
}
/* Metro 深色模式 */
.is-dark .action-btn {
  background: var(--bg-card);
  border-color: var(--border-color);
  color: var(--text-muted);
}
.is-dark .action-btn:hover {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}

/* ============================================
   Metro 主题 - 英雄区
   ============================================ */
.hero-section {
  position: relative;
  text-align: center;
  padding: 32px 20px 28px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, var(--theme-primary) 0%, color-mix(in srgb, var(--theme-primary) 60%, #000) 100%);
  color: #fff;
  overflow: hidden;
}
.hero-ring {
  position: absolute;
  border-radius: 50%;
  border: 2px solid rgba(255,255,255,0.12);
  pointer-events: none;
}
.hero-ring-1 {
  width: 260px;
  height: 260px;
  top: -80px;
  right: -60px;
}
.hero-ring-2 {
  width: 180px;
  height: 180px;
  bottom: -60px;
  left: -40px;
  border-color: rgba(255,255,255,0.08);
}
.hero-main {
  position: relative;
  z-index: 1;
}
.hero-icon {
  font-size: 72px;
  line-height: 1;
  margin-bottom: 8px;
  filter: drop-shadow(0 2px 8px rgba(0,0,0,0.15));
}
.hero-temp-row {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 8px;
  margin-bottom: 4px;
}
.hero-temp {
  font-size: 64px;
  font-weight: 200;
  line-height: 1;
  letter-spacing: -2px;
}
.hero-temp-divider {
  font-size: 28px;
  font-weight: 300;
  opacity: 0.6;
}
.hero-temp-low {
  font-size: 32px;
  font-weight: 300;
  opacity: 0.75;
}
.hero-desc {
  font-size: 16px;
  font-weight: 500;
  opacity: 0.9;
  letter-spacing: 1px;
}
.hero-date {
  font-size: 13px;
  opacity: 0.7;
  margin-top: 4px;
}

/* ============================================
   详细信息网格
   ============================================ */
.detail-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin-bottom: 20px;
}
.detail-item {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 12px 10px;
  text-align: center;
  transition: background 0.3s, border-color 0.3s;
}
.detail-icon-wrap {
  color: var(--theme-primary);
  margin-bottom: 6px;
  display: flex;
  justify-content: center;
}
.detail-label {
  font-size: 11px;
  color: var(--text-muted);
  margin-bottom: 3px;
  white-space: nowrap;
}
.detail-value {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.3;
}

/* ============================================
   预报卡片区
   ============================================ */
.forecast-section {
  margin-top: 4px;
}
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 12px;
  padding-left: 4px;
}
.forecast-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}
.forecast-card {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 14px 8px;
  text-align: center;
  transition: background 0.3s, border-color 0.3s, transform 0.15s;
}
.forecast-card:hover {
  transform: translateY(-2px);
}
.forecast-card.today-forecast {
  border-color: var(--theme-primary);
  background: var(--theme-primary-glass);
}
.fc-day {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 2px;
}
.fc-date {
  font-size: 10px;
  color: var(--text-muted);
  margin-bottom: 8px;
}
.fc-icon {
  font-size: 36px;
  margin-bottom: 6px;
}
.fc-temps {
  display: flex;
  justify-content: center;
  gap: 6px;
  margin-bottom: 4px;
}
.fc-high {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}
.fc-low {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-muted);
}
.fc-desc {
  font-size: 11px;
  color: var(--text-secondary);
  margin-bottom: 6px;
  line-height: 1.3;
  min-height: 30px;
}
.fc-wind {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 3px;
  font-size: 11px;
  color: var(--text-muted);
}

/* ============================================
   液态玻璃 覆盖
   ============================================ */
/* ===== 液态玻璃主题：圆形毛玻璃，柔光风格 ===== */
.is-liquid .action-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255,255,255,0.35);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid rgba(255,255,255,0.45);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.7),
    inset 0 -1px 0 rgba(0,0,0,0.03),
    0 2px 12px rgba(0,0,0,0.05);
  color: var(--text-secondary);
}
.is-liquid .action-btn:hover {
  background: rgba(255,255,255,0.55);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    inset 0 -1px 0 rgba(0,0,0,0.02),
    0 4px 20px var(--theme-primary-glow);
  transform: translateY(-1px);
}
.is-liquid .action-btn:active {
  transform: scale(0.95);
}
/* 液态玻璃深色模式 */
.is-dark.is-liquid .action-btn {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.03),
    inset 0 -1px 0 rgba(0,0,0,0.3),
    0 2px 12px rgba(0,0,0,0.25);
  color: #999;
}
.is-dark.is-liquid .action-btn:hover {
  background: rgba(255,255,255,0.12);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.05),
    0 4px 20px rgba(0,0,0,0.35);
  transform: translateY(-1px);
}

/* 英雄区 */
.hero-section.lg-hero {
  border-radius: 28px;
  background: rgba(255,255,255,0.25);
  backdrop-filter: blur(40px) saturate(180%);
  -webkit-backdrop-filter: blur(40px) saturate(180%);
  border: 1px solid rgba(255,255,255,0.35);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.5),
    0 8px 32px rgba(0,0,0,0.06);
  color: var(--text-primary);
}
.is-dark .hero-section.lg-hero {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 8px 32px rgba(0,0,0,0.3);
  color: #e0e0e0;
}
.hero-section.lg-hero .hero-ring {
  display: none;
}

/* 液态玻璃 - 详情卡片 */
.detail-item.lg-glass {
  border-radius: 18px;
  background: rgba(255,255,255,0.35);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border: 1px solid rgba(255,255,255,0.4);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.6),
    0 2px 12px rgba(0,0,0,0.04);
}
.is-dark .detail-item.lg-glass {
  background: rgba(255,255,255,0.05);
  border-color: rgba(255,255,255,0.06);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.03),
    0 2px 12px rgba(0,0,0,0.25);
}

/* 液态玻璃 - 预报卡片 */
.forecast-card.lg-glass {
  border-radius: 20px;
  background: rgba(255,255,255,0.28);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid rgba(255,255,255,0.35);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.5),
    0 2px 10px rgba(0,0,0,0.03);
}
.is-dark .forecast-card.lg-glass {
  background: rgba(255,255,255,0.04);
  border-color: rgba(255,255,255,0.06);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.02),
    0 2px 10px rgba(0,0,0,0.2);
}
.forecast-card.today-forecast.lg-glass {
  border-color: var(--theme-primary);
  background: var(--theme-primary-glass);
  box-shadow: 0 4px 20px var(--theme-primary-glow);
}
.is-dark .forecast-card.today-forecast.lg-glass {
  background: rgba(255,255,255,0.08);
  border-color: var(--theme-primary);
  box-shadow: 0 4px 20px rgba(0,0,0,0.3);
}

/* 液态玻璃 - 城市选择弹窗（保留兼容） */
.city-picker-card.lg-glass,
.city-manager-card.lg-glass {
  border-radius: 24px;
  background: rgba(255,255,255,0.65);
  backdrop-filter: blur(44px) saturate(200%);
  -webkit-backdrop-filter: blur(44px) saturate(200%);
  border: 1px solid rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    0 16px 48px rgba(0,0,0,0.1);
}
.is-dark .city-picker-card.lg-glass,
.is-dark .city-manager-card.lg-glass {
  background: rgba(28,28,32,0.75);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 16px 48px rgba(0,0,0,0.5);
}

/* ============================================
   城市选择弹窗（基础布局，主题样式见 global.css）
   ============================================ */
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

/* ============================================
   城市切换标签
   ============================================ */
.city-tabs {
  display: flex;
  gap: 6px;
  margin-top: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}
.city-tabs::-webkit-scrollbar { display: none; }

.city-tab {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 14px;
  border: 1px solid var(--border-light);
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.15s, border-color 0.15s, color 0.15s;
  border-radius: 4px;
}
.city-tab:hover {
  background: var(--bg-card-alt);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}
.city-tab.active {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}
.city-tab-add {
  border-style: dashed;
  opacity: 0.7;
}
.city-tab-add:hover {
  opacity: 1;
}

/* 液态玻璃标签 */
.city-tab.lg-tab {
  border-radius: 20px;
  background: rgba(255,255,255,0.25);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255,255,255,0.3);
  color: var(--text-secondary);
}
.city-tab.lg-tab:hover {
  background: rgba(255,255,255,0.4);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}
.city-tab.lg-tab.active {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  box-shadow: 0 2px 12px var(--theme-primary-glow);
}
.is-dark .city-tab.lg-tab {
  background: rgba(255,255,255,0.05);
  border-color: rgba(255,255,255,0.08);
  color: #999;
}
.is-dark .city-tab.lg-tab:hover {
  background: rgba(255,255,255,0.08);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}
.is-dark .city-tab.lg-tab.active {
  background: rgba(255,255,255,0.1);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

/* ============================================
   城市管理面板 额外样式
   ============================================ */
.city-manager-card {
  width: 400px;
  max-width: 92vw;
  max-height: 72vh;
  display: flex;
  flex-direction: column;
}
.city-manager-divider {
  padding: 8px 16px 4px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
  text-transform: uppercase;
  letter-spacing: 1px;
}
.city-picker-item.saved-item {
  justify-content: space-between;
}
.city-picker-item.saved-item.active {
  background: var(--theme-primary-glass);
  border-radius: 4px;
}
.city-remove-btn {
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  border-radius: 4px;
  transition: color 0.15s, background 0.15s;
}
.city-remove-btn:hover {
  color: #ea4335;
  background: rgba(234,67,53,0.08);
}
.city-picker-check.saved {
  font-size: 12px;
  font-weight: 600;
  color: var(--theme-primary);
}

/* 液态玻璃 - 城市管理面板 */
.city-manager-card.lg-glass {
  border-radius: 24px;
  background: rgba(255,255,255,0.65);
  backdrop-filter: blur(44px) saturate(200%);
  -webkit-backdrop-filter: blur(44px) saturate(200%);
  border: 1px solid rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    0 16px 48px rgba(0,0,0,0.1);
}
.is-dark .city-manager-card.lg-glass {
  background: rgba(28,28,32,0.75);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 16px 48px rgba(0,0,0,0.5);
}

/* ============================================
   响应式
   ============================================ */
@media (max-width: 768px) {
  .weather-page { padding: 8px 12px 16px; }
  .hero-section { padding: 24px 16px 22px; }
  .hero-icon { font-size: 56px; }
  .hero-temp { font-size: 48px; }
  .hero-temp-low { font-size: 26px; }
  .detail-grid { grid-template-columns: repeat(2, 1fr); gap: 8px; }
  .forecast-list { grid-template-columns: repeat(2, 1fr); gap: 8px; }
}
@media (max-width: 480px) {
  .weather-page { padding: 4px 8px 12px; }
  .hero-section { padding: 20px 12px 18px; border-radius: 14px; }
  .hero-icon { font-size: 44px; }
  .hero-temp { font-size: 38px; }
  .hero-temp-low { font-size: 20px; }
  .hero-temp-divider { font-size: 20px; }
  .hero-desc { font-size: 14px; }
  .detail-grid { grid-template-columns: repeat(2, 1fr); gap: 6px; }
  .detail-item { padding: 10px 6px; }
  .forecast-list { grid-template-columns: repeat(2, 1fr); gap: 6px; }
  .fc-icon { font-size: 28px; }
  .fc-high { font-size: 16px; }
  .fc-low { font-size: 12px; }
}
</style>
