<template>
  <div class="weather-page" :class="{ 'is-liquid': isLiquid, 'is-dark': isDark }" @touchstart="onSwipeStart" @touchend="onSwipeEnd">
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
            <!-- 已收藏城市 → 星形取消收藏按钮 -->
            <button
              v-if="currentCity"
              class="action-btn action-btn-fav"
              :class="{ 'is-fav': currentCity }"
              @click="unfavoriteCity"
              title="取消收藏"
            >
              <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="1.5"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
            </button>
            <!-- 当前位置 → 定位图标（占位装饰，无交互） -->
            <button
              v-else
              class="action-btn action-btn-locate"
              title="当前定位"
            >
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M12 2v4m0 12v4M2 12h4m12 0h4"/></svg>
            </button>
            <button class="action-btn" @click="refreshWeather" :disabled="loading" title="刷新天气">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/></svg>
            </button>
            <button class="action-btn" @click="openCityManager" title="添加城市">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            </button>
          </div>
        </div>

        <!-- ──────── 桌面端：城市切换标签（带箭头滚动）──────── -->
        <div class="city-tabs-wrapper desktop-only" ref="tabsWrapper">
          <button
            v-if="showLeftArrow"
            class="tab-arrow tab-arrow-left"
            :class="{ 'lg-arrow': isLiquid }"
            @click="scrollTabs(-1)"
            title="向左滚动"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
          </button>
          <div
            class="city-tabs-scroll"
            ref="tabsScroll"
            @scroll="updateArrows"
          >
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
            </div>
          </div>
          <button
            v-if="showRightArrow"
            class="tab-arrow tab-arrow-right"
            :class="{ 'lg-arrow': isLiquid }"
            @click="scrollTabs(1)"
            title="向右滚动"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
          </button>
        </div>
      </div>

      <!-- ──────── 手机端：圆点指示器（液态玻璃时浮动到底部胶囊）─────── -->
      <div
        class="city-dots mobile-only"
        :class="{ 'city-dots-floating': isLiquid }"
      >
        <span
          class="city-dot"
          :class="{ active: activeCityIndex === -1 }"
          @click="switchCity(-1)"
          title="当前位置"
        ></span>
        <span
          v-for="(city, idx) in savedCities"
          :key="city.adcode"
          class="city-dot"
          :class="{ active: activeCityIndex === idx }"
          @click="switchCity(idx)"
          :title="city.name"
        ></span>
      </div>

      <!-- ════════ iOS 风格切换动画容器 ════════ -->
      <Transition :name="'weather-slide-' + slideDirection" mode="out-in">
        <div class="weather-content-pane" :key="activeCityIndex">

          <!-- ──────── 今日天气英雄区 ──────── -->
          <div class="hero-section" :class="{ 'lg-hero': isLiquid }">
            <div class="hero-main">
              <div class="hero-icon" v-html="todayWeather.icon"></div>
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
                :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }"
              >
                <div class="fc-day">{{ day.label }}</div>
                <div class="fc-date">{{ day.dateStr }} <span class="fc-week">{{ day.week }}</span></div>
                <div class="fc-icon" v-html="day.icon"></div>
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

        </div>
      </Transition>
    </template>

    <!-- ──────── 城市管理面板 ──────── -->
    <div v-if="showCityManager" class="modal-overlay" :class="{ 'modal-mobile-top': isMobile }" @click.self="closeCityManager()">
      <div class="city-picker-card" :class="{ 'lg-rounded': isLiquid, 'lg-glass': isLiquid }">
        <div class="city-picker-header">
          <span>管理城市</span>
          <button class="city-picker-close" @click="closeCityManager()">✕</button>
        </div>

        <!-- 搜索栏 -->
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
          <div v-if="!citySearchKeyword" class="city-picker-item auto-locate" :class="{ active: activeCityIndex === -1 }" @click="switchCity(-1); showCityManager = false">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/></svg>
            <div class="city-picker-info">
              <div class="city-picker-name">自动定位</div>
              <div class="city-picker-district">根据IP自动获取当前位置</div>
            </div>
            <span v-if="activeCityIndex === -1" class="city-picker-check">✓</span>
          </div>
          <!-- 已保存城市（非搜索模式） -->
          <template v-if="!citySearchKeyword">
            <div
              v-for="(city, idx) in savedCities"
              :key="city.adcode"
              class="city-picker-item saved-item"
              :class="{ active: activeCityIndex === idx }"
              @click="switchCity(idx); closeCityManager()"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              <div class="city-picker-info">
                <div class="city-picker-name">{{ city.name }}</div>
              </div>
              <button class="city-remove-btn" @click.stop="removeCity(idx)" title="移除">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
              </button>
            </div>
          </template>
          <!-- 搜索结果 -->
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
          <div v-if="citySearchKeyword && citySearchResults.length === 0 && !citySearchLoading" class="city-picker-empty">
            未找到匹配的城市
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { theme, getWeatherSettings, saveWeatherSettings } from '../store/theme'
import { getWeatherIcon } from '../utils/weatherIcons'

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
      _autoLocationName: '',
      _apiCityName: '',
      _ipCityName: '',
      _lastAutoCityName: (() => { try { return localStorage.getItem('weather_last_auto_city') || '' } catch(e) { return '' } })(),
      showLeftArrow: false,
      showRightArrow: false,
      touchStartX: 0,
      touchStartY: 0,
      slideDirection: 'left',  // 'left' | 'right' — iOS 风格滑动方向
      isMobile: false,
      _weatherVersionSeen: 0   // 跟踪已处理的天气设置版本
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
      // 拼接完整地址：市 · 区/县，不含省
      const rawCity = this._apiCityName || this._autoLocationName || ''
      const city = this._isProvince(rawCity) ? '' : rawCity
      const sub = this._getSubdivision()
      if (city && sub && sub !== city) {
        return city + ' · ' + sub
      }
      // 自动定位下所有数据为空时，兜底使用最后已知的定位名称，避免显示"当前位置"
      if (!city && !sub && this.activeCityIndex === -1 && this._lastAutoCityName) {
        return this._lastAutoCityName
      }
      return city || sub || this.currentCity?.name || ''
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
    this.checkScreenSize()
    this._loadSavedCities()
    this._weatherVersionSeen = theme._weatherVersion
    this.initWeather()
  },
  mounted() {
    this.checkScreenSize()
    this.updateArrows()
    window.addEventListener('resize', this.updateArrows)
    this._resizeHandler = () => this.checkScreenSize()
    window.addEventListener('resize', this._resizeHandler)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.updateArrows)
    window.removeEventListener('resize', this._resizeHandler)
    this._detachKeyboardListener()
  },
  watch: {
    // 监听天气设置版本号：当 loadUserSettings 从服务端拉回天气数据后，自动重新初始化
    'themeStore._weatherVersion'(newVer) {
      if (newVer <= this._weatherVersionSeen) return
      this._weatherVersionSeen = newVer
      // 仅在天气页的城市列表为空时重新加载（服务端数据首次到达）
      const ws = getWeatherSettings()
      const hasCities = (ws.savedCities || []).length > 0
      if (hasCities || this.savedCities.length === 0) {
        this._loadSavedCities()
        this.loadWeather()
      }
    },
    // 主题切换时重新处理天气图标（从缓存读取原始数据，无需网络请求）
    'themeStore.themeMode'() {
      const cached = this._getCache()
      if (cached && cached.raw) {
        this.forecastDays = this._processForecastDays(cached.raw)
      }
    }
  },
  updated() {
    this.updateArrows()
  },
  methods: {
    checkScreenSize() {
      this.isMobile = window.innerWidth < 768
    },
    _loadSavedCities() {
      // 从账户绑定设置中加载（theme store 负责服务端同步）
      const ws = getWeatherSettings()
      this.savedCities = ws.savedCities || []
      this.activeCityIndex = ws.activeCityIndex != null ? ws.activeCityIndex : (this.savedCities.length > 0 ? 0 : -1)
    },
    _saveCities() {
      // 保存到账户绑定设置（theme store 自动同步到服务端）
      saveWeatherSettings(this.savedCities, this.activeCityIndex)
    },
    // 持久化自动定位的最后一个城市名称，防止后续因缓存/API问题丢失
    _saveLastAutoCity(name) {
      if (!name) return
      this._lastAutoCityName = name
      try { localStorage.setItem('weather_last_auto_city', name) } catch (e) { /* ignore */ }
    },
    // 判断是否为省级名称
    _isProvince(name) {
      return /省|自治区|特别行政区/.test(name)
    },
    // 获取市以下的区/县名（过滤掉省名），用于拼接完整地址
    _getSubdivision() {
      const raw = this.currentCity ? this.currentCity.name : this._ipCityName
      if (!raw || this._isProvince(raw)) return ''
      return raw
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
    _setCache(rawForecast, cityName, ipCity) {
      try {
        localStorage.setItem(this._cacheKey(), JSON.stringify({
          raw: rawForecast, time: Date.now(),
          cityName: cityName || this.currentCityName,
          ipCity: ipCity || ''
        }))
      } catch (e) { /* ignore */ }
    },
    switchCity(index) {
      if (this.activeCityIndex === index && !this.loading) return
      // 追踪滑动方向：新 index > 旧 index → 向左滑（下一个），反之向右滑（上一个）
      this.slideDirection = index > this.activeCityIndex ? 'left' : 'right'
      this.activeCityIndex = index
      this._saveCities()
      this.loadWeather()
    },
    addCity(item) {
      if (this.isCitySaved(item.adcode)) return
      this.savedCities.push({ name: item.name, adcode: item.adcode })
      this.activeCityIndex = this.savedCities.length - 1
      this._saveCities()
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this.closeCityManager()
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
    unfavoriteCity() {
      if (this.activeCityIndex >= 0) {
        this.removeCity(this.activeCityIndex)
      }
    },
    isCitySaved(adcode) {
      return this.savedCities.some(c => c.adcode === adcode)
    },
    openCityManager() {
      this.showCityManager = true
      this.citySearchKeyword = ''
      this.citySearchResults = []
      // 移动端：监听键盘弹起，自适应滚动
      this._attachKeyboardListener()
    },
    closeCityManager() {
      this.showCityManager = false
      this._detachKeyboardListener()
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
          if (el && this.showCityManager) {
            el.scrollIntoView({ block: 'center', behavior: 'smooth' })
          }
        }, 350)
      })
    },
    _attachKeyboardListener() {
      if (!this.isMobile || !window.visualViewport) return
      this._onViewportResize = () => {
        if (this.showCityManager) {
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
      if (!kw) { this.citySearchResults = []; return }
      this.citySearchTimer = setTimeout(() => this.doCitySearch(kw), 300)
    },
    updateArrows() {
      this.$nextTick(() => {
        const el = this.$refs.tabsScroll
        if (!el) { this.showLeftArrow = false; this.showRightArrow = false; return }
        const threshold = 2
        this.showLeftArrow = el.scrollLeft > threshold
        this.showRightArrow = el.scrollLeft + el.clientWidth < el.scrollWidth - threshold
      })
    },
    scrollTabs(direction) {
      const el = this.$refs.tabsScroll
      if (!el) return
      const scrollAmount = el.clientWidth * 0.7
      el.scrollBy({ left: direction * scrollAmount, behavior: 'smooth' })
    },
    onSwipeStart(e) {
      this.touchStartX = e.changedTouches[0].clientX
      this.touchStartY = e.changedTouches[0].clientY
    },
    onSwipeEnd(e) {
      const dx = e.changedTouches[0].clientX - this.touchStartX
      const dy = e.changedTouches[0].clientY - this.touchStartY
      if (Math.abs(dx) < 40 || Math.abs(dx) < Math.abs(dy)) return
      if (dx > 0 && this.activeCityIndex > -1) {
        // 右滑 → 上一个城市
        this.slideDirection = 'right'
        this.switchCity(this.activeCityIndex - 1)
      } else if (dx < 0 && this.activeCityIndex < this.savedCities.length - 1) {
        // 左滑 → 下一个城市
        this.slideDirection = 'left'
        this.switchCity(this.activeCityIndex + 1)
      }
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
        this.forecastDays = this._processForecastDays(cached.raw)
        this._apiCityName = cached.cityName || ''
        this._ipCityName = cached.ipCity || ''
        this.loading = false
        if (this.activeCityIndex === -1 && cached.cityName) {
          this._autoLocationName = cached.cityName
          this._saveLastAutoCity(cached.cityName)
        }
        return
      }
      this.loadWeather()
    },
    async loadWeather(forceRefresh) {
      if (!forceRefresh) {
        const cached = this._getCache()
        if (cached) {
          this.forecastDays = this._processForecastDays(cached.raw)
          this._apiCityName = cached.cityName || ''
          this._ipCityName = cached.ipCity || ''
          this.loading = false
          if (this.activeCityIndex === -1 && cached.cityName) {
            this._autoLocationName = cached.cityName
            this._saveLastAutoCity(cached.cityName)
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

        // 始终记录天气API返回的市级名称和IP定位原始名（用于拼接完整地址）
        this._apiCityName = data.city || ''
        this._ipCityName = data.ipCity || ''
        if (data.city && this.activeCityIndex === -1) {
          this._autoLocationName = data.city
          // 持久化最后定位城市，防止后续数据丢失时显示"当前位置"
          this._saveLastAutoCity(data.city)
        }

        const forecastArr = data.forecast || []
        this._setCache(forecastArr, data.city, data.ipCity)
        this.forecastDays = this._processForecastDays(forecastArr)
      } catch (e) {
        console.error('天气加载失败:', e)
        this.error = '天气加载失败，请检查网络连接'
      } finally {
        this.loading = false
      }
    },
    _processForecastDays(rawForecast) {
      const arr = rawForecast || []
      const isMetro = this.themeStore.themeMode !== 'liquidGlass'
      const mapIcon = (desc) => getWeatherIcon(desc, isMetro)
      const labels = ['今天', '明天', '后天']
      const result = []
      for (let i = 0; i < Math.min(arr.length, 4); i++) {
        const d = arr[i]
        let dateStr = ''
        if (d.date) { const p = d.date.split('-'); if (p.length === 3) dateStr = `${parseInt(p[1])}/${parseInt(p[2])}` }
        const dayD = d.dayDesc || ''; const nightD = d.nightDesc || ''
        const desc = (nightD && nightD !== dayD) ? dayD + '转' + nightD : dayD
        result.push({
          label: i < 3 ? labels[i] : '大后天',
          dateStr,
          week: d.week || '',
          icon: mapIcon(dayD),
          dayTemp: d.dayTemp ?? '--',
          nightTemp: d.nightTemp ?? '--',
          desc,
          dayDesc: dayD,
          nightDesc: nightD,
          dayWind: d.dayWind || '--',
          nightWind: d.nightWind || '--',
          dayPower: d.dayPower || '--',
          nightPower: d.nightPower || '--'
        })
      }
      return result
    }
  }
}
</script>

<style scoped>
/* ============================================
   天气页面 - 移动优先响应式设计
   断点: ≥480px 大屏手机 | ≥768px 平板 | ≥1024px 桌面
   ============================================ */

/* ──────── 基础 ──────── */
.weather-page {
  max-width: 100%;
  margin: 0 auto;
  padding: 8px 12px 80px;  /* 底部留出足够空间避免被底部导航遮挡 */
  color: var(--text-primary);
  position: relative;
}

/* ── 加载/错误状态 ── */
.weather-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 260px;
  gap: 14px;
  color: var(--text-muted);
  font-size: 13px;
}
.loading-spinner {
  width: 32px; height: 32px;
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
  min-height: 260px;
  gap: 14px;
  color: var(--text-muted);
  text-align: center;
  padding: 0 16px;
}
.weather-error svg { opacity: 0.5; }
.retry-btn {
  padding: 10px 24px;
  border: 1px solid var(--theme-primary);
  background: transparent;
  color: var(--theme-primary);
  font-size: 14px;
  cursor: pointer;
  transition: background 0.15s;
  border-radius: 0;
  min-height: 40px;  /* 移动端友好的触控区域 */
}
.retry-btn:hover { background: var(--theme-primary-glass); }
.retry-btn:active { transform: scale(0.96); }

/* ── 顶部：城市名 + 操作按钮 ── */
.weather-header { margin-bottom: 10px; }
.header-city-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.city-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 0.5px;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.header-actions { display: flex; gap: 6px; flex-shrink: 0; }

/* 操作按钮（Metro 默认） */
.action-btn {
  width: 38px; height: 38px;
  border-radius: 0;
  border: 1px solid var(--border-light);
  background: var(--bg-card);
  color: var(--text-secondary);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: background 0.15s, border-color 0.15s, color 0.15s, box-shadow 0.15s;
  -webkit-tap-highlight-color: transparent;
}
.action-btn:hover {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12);
}
.action-btn:active { transform: scale(0.93); }
.action-btn-fav svg {
  color: #f0a500;
  fill: #f0a500;
}
.action-btn-fav:hover svg {
  color: #fff;
  fill: #fff;
}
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


/* 城市切换标签（箭头滚动） */
.city-tabs-wrapper {
  display: flex;
  align-items: center;
  margin-top: 10px;
  position: relative;
}
.city-tabs-scroll {
  flex: 1;
  min-width: 0;
  overflow-x: auto;
  scrollbar-width: none;
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;
}
.city-tabs-scroll::-webkit-scrollbar { display: none; }

.tab-arrow {
  flex-shrink: 0;
  width: 28px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--border-light);
  background: var(--bg-card);
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: 0;
  transition: background 0.15s, border-color 0.15s, color 0.15s;
  -webkit-tap-highlight-color: transparent;
  z-index: 1;
}
.tab-arrow-left { margin-right: 4px; }
.tab-arrow-right { margin-left: 4px; }
.tab-arrow:hover {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}
.tab-arrow:active { transform: scale(0.93); }
.is-dark .tab-arrow {
  background: var(--bg-card);
  border-color: var(--border-color);
  color: var(--text-muted);
}
.is-dark .tab-arrow:hover {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}

/* 液态-箭头 */
.tab-arrow.lg-arrow {
  border-radius: 50%;
  background: rgba(255,255,255,0.55);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug：blur 采样下方玻璃卡片会导致横向光效遮挡和矩形模糊块 */
  border: 1px solid rgba(255,255,255,0.45);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.7),
    inset 0 -1px 0 rgba(0,0,0,0.03),
    0 2px 12px rgba(0,0,0,0.05);
}
.tab-arrow.lg-arrow:hover {
  background: rgba(255,255,255,0.55);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    0 4px 20px var(--theme-primary-glow);
}
.is-dark .tab-arrow.lg-arrow {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.03),
    inset 0 -1px 0 rgba(0,0,0,0.3),
    0 2px 12px rgba(0,0,0,0.25);
  color: #999;
}
.is-dark .tab-arrow.lg-arrow:hover {
  background: rgba(255,255,255,0.12);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}
.city-tabs {
  display: flex;
  gap: 6px;
  padding-bottom: 4px;
}
.city-tab {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 7px 14px;
  border: 1px solid var(--border-light);
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.15s, border-color 0.15s, color 0.15s;
  border-radius: 0;
  flex-shrink: 0;
  min-height: 34px;
  -webkit-tap-highlight-color: transparent;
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

/* ── 手机端：城市圆点指示器 ── */
.city-dots {
  display: none;
  justify-content: center;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  -webkit-tap-highlight-color: transparent;
  user-select: none;
  z-index: 50;
}
.city-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--border-color);
  cursor: pointer;
  transition: background 0.2s, transform 0.2s, width 0.2s;
  flex-shrink: 0;
}
.city-dot.active {
  background: var(--theme-primary);
  width: 20px;
  border-radius: 4px;
}
.city-dot:active { transform: scale(1.3); }
.is-dark .city-dot {
  background: rgba(255,255,255,0.2);
}
.is-dark .city-dot.active {
  background: var(--theme-primary);
}

/* ── 液态玻璃：浮动底部胶囊 ── */
.city-dots-floating {
  position: fixed;
  bottom: 76px;
  left: 50%;
  transform: translateX(-50%);
  height: 40px;
  padding: 0 22px;
  gap: 10px;
  border-radius: 100px;
  background: rgba(255,255,255,0.55);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
  border: 1px solid rgba(255,255,255,0.45);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.7),
    0 4px 24px rgba(0,0,0,0.08);
  animation: dot-capsule-in 0.35s cubic-bezier(0.2, 0.9, 0.3, 1);
}
@keyframes dot-capsule-in {
  from { opacity: 0; transform: translateX(-50%) translateY(12px); }
  to   { opacity: 1; transform: translateX(-50%) translateY(0); }
}
.city-dots-floating .city-dot {
  width: 8px;
  height: 8px;
  background: rgba(0,0,0,0.2);
}
.city-dots-floating .city-dot.active {
  background: rgba(0,0,0,0.7);
  width: 8px;
  border-radius: 50%;
}
.is-dark .city-dots-floating {
  background: rgba(28,28,32,0.75);
  border-color: rgba(255,255,255,0.1);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 4px 24px rgba(0,0,0,0.4);
}
.is-dark .city-dots-floating .city-dot {
  background: rgba(255,255,255,0.25);
}
.is-dark .city-dots-floating .city-dot.active {
  background: #fff;
}

/* 响应式：桌面显示标签行 / 手机显示圆点 */
.desktop-only { display: flex; }
.mobile-only { display: none; }
@media (max-width: 767px) {
  .desktop-only { display: none !important; }
  .mobile-only { display: flex !important; }
}

/* ── 添加按钮（header-actions 中，与其他操作按钮一致的实线边框） ── */

/* ============================================
   英雄区（今日天气）
   移动端：紧凑垂直布局
   ============================================ */
.hero-section {
  position: relative;
  text-align: center;
  padding: 24px 16px 20px;
  margin-bottom: 14px;
  background: linear-gradient(135deg, var(--theme-primary) 0%, color-mix(in srgb, var(--theme-primary) 60%, #000) 100%);
  color: #fff;
  overflow: hidden;
  border-radius: 0;
}
.hero-ring {
  position: absolute;
  border-radius: 50%;
  border: 2px solid rgba(255,255,255,0.12);
  pointer-events: none;
}
.hero-ring-1 {
  width: 180px; height: 180px;
  top: -60px; right: -40px;
}
.hero-ring-2 {
  width: 120px; height: 120px;
  bottom: -40px; left: -30px;
  border-color: rgba(255,255,255,0.08);
}
.hero-main { position: relative; z-index: 1; }
.hero-icon {
  font-size: 56px;
  line-height: 1;
  margin-bottom: 6px;
  filter: drop-shadow(0 2px 8px rgba(0,0,0,0.15));
  display: flex;
  align-items: center;
  justify-content: center;
}
.hero-temp-row {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 6px;
  margin-bottom: 4px;
}
.hero-temp {
  font-size: 48px;
  font-weight: 200;
  line-height: 1;
  letter-spacing: -1px;
}
.hero-temp-divider {
  font-size: 22px;
  font-weight: 300;
  opacity: 0.6;
}
.hero-temp-low {
  font-size: 26px;
  font-weight: 300;
  opacity: 0.75;
}
.hero-desc {
  font-size: 15px;
  font-weight: 500;
  opacity: 0.9;
  letter-spacing: 0.5px;
}
.hero-date {
  font-size: 12px;
  opacity: 0.7;
  margin-top: 3px;
}

/* ============================================
   详细信息网格 — 移动端 2 列
   ============================================ */
.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 18px;
}
.detail-item {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 14px 8px;
  text-align: center;
  transition: background 0.3s, border-color 0.3s;
  border-radius: 0;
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
   预报卡片区 — 移动端 2 列
   ============================================ */
.forecast-section { margin-top: 4px; }
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 10px;
  padding-left: 2px;
}
.forecast-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}
.forecast-card {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 12px 8px;
  text-align: center;
  transition: background 0.3s, border-color 0.3s, transform 0.15s;
  border-radius: 0;
  -webkit-tap-highlight-color: transparent;
}
.forecast-card:active { transform: scale(0.97); }
.fc-day {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 2px;
}
.fc-date {
  font-size: 10px;
  color: var(--text-muted);
  margin-bottom: 6px;
}
.fc-icon {
  font-size: 32px;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
}
.is-dark .fc-icon { color: inherit; }
.fc-temps {
  display: flex;
  justify-content: center;
  gap: 5px;
  margin-bottom: 3px;
}
.fc-high {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}
.fc-low {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-muted);
}
.fc-desc {
  font-size: 11px;
  color: var(--text-secondary);
  margin-bottom: 5px;
  line-height: 1.3;
  min-height: 28px;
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
   手机模式：单卡片四行预报（<768px）
   ============================================ */
@media (max-width: 767px) {
  .forecast-list {
    display: flex;
    flex-direction: column;
    gap: 0;
    background: var(--bg-card);
    border: 1px solid var(--border-light);
    border-radius: 0;
    overflow: hidden;
  }
  .forecast-card {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 10px;
    border: none;
    border-bottom: 1px solid var(--border-light);
    border-radius: 0;
    text-align: left;
    background: transparent;
    position: relative;
  }
  .forecast-card:last-child { border-bottom: none; }
  .forecast-card:active { transform: none; }
  .fc-icon { font-size: 28px; margin-bottom: 0; flex-shrink: 0; width: 36px; text-align: center; order: 3; position: absolute; left: 50%; transform: translateX(-50%); z-index: 1; }
  .fc-day { font-size: 13px; margin-bottom: 0; order: 1; min-width: 48px; }
  .fc-date { font-size: 10px; margin-bottom: 0; order: 2; }
  .fc-date .fc-week { display: none; }
  .fc-desc { margin-bottom: 0; min-height: auto; font-size: 12px; font-weight: 500; flex-shrink: 0; max-width: 72px; text-align: left; order: 3; color: var(--text-primary); }
  .fc-temps { margin-bottom: 0; flex-shrink: 0; order: 5; display: flex; gap: 3px; margin-left: auto; min-width: 54px; justify-content: flex-end; }
  .fc-temps .fc-high { order: 2; }
  .fc-temps .fc-low { order: 1; }
  .fc-wind { flex-shrink: 0; font-size: 10px; order: 6; min-width: 52px; text-align: right; }

  /* 液态玻璃：去除外层包裹卡片，改为独立卡片样式 */
  .forecast-list.lg-forecast {
    background: transparent;
    border: none;
    box-shadow: none;
    border-radius: 0;
    gap: 8px;
  }
  .forecast-card.lg-glass {
    border-radius: 28px;
    background: rgba(255,255,255,0.45);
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
  /* 液态玻璃：末张卡片底部边框保留
     （lg-glass 会覆盖掉 forecast-card:last-child 的 border-bottom:none） */
}

/* ============================================
   城市管理面板 — 居中弹窗（对齐 Home.vue）
   ============================================ */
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
.city-picker-search.metro-search {
  position: relative;
  display: flex;
  align-items: center;
}
.city-picker-search .search-icon {
  position: absolute;
  left: 10px;
  width: 16px; height: 16px;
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
.city-picker-search .search-clear:hover { color: #555; }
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
.city-picker-info { flex: 1; min-width: 0; }
.city-picker-name { font-size: 14px; font-weight: 500; }
.city-picker-district { font-size: 12px; margin-top: 1px; }
.city-picker-check { font-weight: 700; font-size: 16px; flex-shrink: 0; }
.city-picker-empty {
  text-align: center;
  padding: 30px 0;
  font-size: 13px;
}
.city-picker-item.saved-item { justify-content: space-between; }
.city-picker-item.saved-item.active { background: var(--theme-primary-glass); }
.city-remove-btn {
  background: none; border: none; color: var(--text-muted); cursor: pointer;
  padding: 8px; display: flex; align-items: center; border-radius: 50%;
  transition: color 0.15s, background 0.15s;
  min-width: 36px; min-height: 36px; justify-content: center;
  -webkit-tap-highlight-color: transparent;
}
.city-remove-btn:hover { color: #ea4335; background: rgba(234,67,53,0.08); }
.city-picker-check.saved { font-size: 12px; font-weight: 600; color: var(--theme-primary); }

/* ============================================
   液态玻璃 主题覆盖（移动端）
   ============================================ */
.is-liquid .action-btn {
  width: 40px; height: 40px;
  border-radius: 50%;
  background: rgba(255,255,255,0.55);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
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
.is-liquid .action-btn:active { transform: scale(0.93); }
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
}

/* 液态-英雄区 */
.hero-section.lg-hero {
  border-radius: 28px;
  background: rgba(255,255,255,0.45);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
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
.hero-section.lg-hero .hero-ring { display: none; }

/* 液态-详情卡片 */
.detail-item.lg-glass {
  border-radius: 28px;
  background: rgba(255,255,255,0.55);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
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

/* 液态-预报卡片 */
.forecast-card.lg-glass {
  border-radius: 28px;
  background: rgba(255,255,255,0.45);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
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
/* 液态-城市管理面板 */
.city-picker-card.lg-glass {
  border-radius: 28px;
  background: rgba(255,255,255,0.82);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
  border: 1px solid rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    0 8px 40px rgba(0,0,0,0.1);
}
.is-dark .city-picker-card.lg-glass {
  background: rgba(28,28,32,0.82);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 8px 40px rgba(0,0,0,0.5);
}

/* 液态-城市标签 */
.city-tab.lg-tab {
  border-radius: 28px;
  background: rgba(255,255,255,0.4);
  /* ⚠️ 严禁添加 backdrop-filter！Chrome 合成器 bug */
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
   ≥480px 大屏手机 / 小 tablet
   ============================================ */
@media (min-width: 480px) {
  .weather-page { padding: 8px 16px 24px; }

  .city-name { font-size: 20px; }
  .action-btn { width: 42px; height: 42px; }
  .is-liquid .action-btn { width: 44px; height: 44px; }
  .city-tab { font-size: 13px; padding: 7px 16px; }
  .tab-arrow { width: 32px; height: 34px; }

  .hero-section { padding: 28px 20px 24px; border-radius: 0; }
  .hero-icon { font-size: 64px; }
  .hero-temp { font-size: 56px; }
  .hero-temp-low { font-size: 28px; }
  .hero-ring-1 { width: 220px; height: 220px; top: -70px; right: -50px; }
  .hero-ring-2 { width: 150px; height: 150px; bottom: -50px; left: -35px; }

  .detail-grid { gap: 10px; }
  .forecast-list { gap: 10px; }
  .fc-icon { font-size: 36px; }

  .city-picker-card {
    width: 420px;
  }
  .city-picker-card.lg-glass { border-radius: 28px; }
}

/* ============================================
   ≥768px 平板横屏 — 充分利用空间
   ============================================ */
@media (min-width: 768px) {
  .weather-page {
    max-width: 100%;
    padding: 14px 28px 32px;
  }

  .weather-loading, .weather-error { min-height: 320px; }
  .loading-spinner { width: 36px; height: 36px; }

  .city-name { font-size: 22px; letter-spacing: 1px; }
  .city-tab { font-size: 13px; padding: 8px 18px; min-height: 36px; }
  .tab-arrow { width: 34px; height: 36px; }

  .hero-section { padding: 36px 28px 30px; border-radius: 0; }
  .hero-icon { font-size: 72px; margin-bottom: 8px; }
  .hero-temp { font-size: 64px; letter-spacing: -2px; }
  .hero-temp-divider { font-size: 28px; }
  .hero-temp-low { font-size: 32px; }
  .hero-desc { font-size: 16px; letter-spacing: 1px; }
  .hero-date { font-size: 13px; }
  .hero-ring-1 { width: 260px; height: 260px; top: -80px; right: -60px; }
  .hero-ring-2 { width: 180px; height: 180px; bottom: -60px; left: -40px; }
  .hero-section.lg-hero { border-radius: 28px; }

  /* 平板及以上：4列详情网格 */
  .detail-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;
    margin-bottom: 24px;
  }
  .detail-item { padding: 18px 12px; border-radius: 0; }
  .detail-item.lg-glass { border-radius: 28px; }

  /* 平板及以上：4列预报 */
  .forecast-list {
    grid-template-columns: repeat(4, 1fr);
    gap: 12px;
  }
  .forecast-card { padding: 18px 12px; border-radius: 0; }
  .forecast-card:hover { transform: translateY(-2px); }
  .forecast-card.lg-glass { border-radius: 28px; }
  .fc-date { font-size: 12px; }
  .fc-icon { font-size: 38px; }
  .fc-high { font-size: 18px; }
  .fc-desc { font-size: 12px; min-height: 30px; }
  .fc-wind { font-size: 12px; }
  .section-title { font-size: 15px; margin-bottom: 12px; }

  /* 平板及以上：弹窗（基础样式已居中，这里仅微调） */
  .city-picker-card { width: 420px; }
  .city-picker-search { margin: 12px 16px; }
}

/* ============================================
   ≥1024px 桌面大屏 — 完全展开
   ============================================ */
@media (min-width: 1024px) {
  .weather-page {
    max-width: 100%;
    padding: 18px 36px 40px;
  }

  .city-name { font-size: 26px; }
  .tab-arrow { width: 38px; height: 38px; }

  .hero-section { padding: 44px 32px 36px; border-radius: 0; }
  .hero-icon { font-size: 84px; }
  .hero-temp { font-size: 76px; letter-spacing: -2px; }
  .hero-temp-low { font-size: 36px; }
  .hero-desc { font-size: 18px; letter-spacing: 1px; }
  .hero-date { font-size: 14px; }
  .hero-ring-1 { width: 320px; height: 320px; top: -90px; right: -70px; }
  .hero-ring-2 { width: 220px; height: 220px; bottom: -60px; left: -40px; }

  .detail-grid { gap: 16px; margin-bottom: 28px; }
  .detail-item { padding: 20px 14px; border-radius: 0; }
  .detail-label { font-size: 12px; }
  .detail-value { font-size: 15px; }

  .forecast-list { gap: 16px; }
  .forecast-card { padding: 20px 14px; border-radius: 0; }
  .fc-date { font-size: 12px; }
  .fc-icon { font-size: 44px; }
  .fc-high { font-size: 20px; }
  .fc-low { font-size: 15px; }
  .fc-desc { font-size: 13px; min-height: 34px; }
  .fc-wind { font-size: 12px; }
  .section-title { font-size: 16px; margin-bottom: 14px; }

  .city-picker-card { width: 460px; }
}

/* ============================================
   ≥1400px 超宽屏 — 两栏布局
   左侧：英雄区 + 详情，右侧：预报
   ============================================ */
@media (min-width: 1400px) {
  .weather-page {
    max-width: 100%;
    padding: 18px 48px 40px;
    display: grid;
    grid-template-columns: 1fr 1fr;
    grid-template-rows: auto 1fr;
    gap: 0 28px;
    align-items: start;
  }

  /* 顶部：跨两列 */
  .weather-header {
    grid-column: 1 / -1;
    margin-bottom: 14px;
  }

  /* 动画容器：跨两列，内部用 Grid 分左右栏（保留自身盒子以支持 Transition 动画） */
  .weather-content-pane {
    grid-column: 1 / -1;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 0 28px;
    align-items: start;
  }

  /* 英雄区：左列 */
  .hero-section {
    grid-column: 1;
    margin-bottom: 15px;
    padding: 28px 36px 20px;
  }
  .hero-icon { font-size: 92px; }
  .hero-temp { font-size: 82px; }
  .hero-temp-low { font-size: 38px; }
  .hero-desc { font-size: 19px; }
  .hero-ring-1 { width: 360px; height: 360px; top: -100px; right: -80px; }
  .hero-ring-2 { width: 250px; height: 250px; bottom: -70px; left: -50px; }

  /* 详情网格：左列（英雄区下方） */
  .detail-grid {
    grid-column: 1;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    margin-bottom: 0;
  }
  .detail-item { padding: 18px 14px; }
  .detail-value { font-size: 14px; }

  /* 预报区：右列，跨英雄区和详情的高度 */
  .forecast-section {
    grid-column: 2;
    grid-row: 1 / 3;
    align-self: stretch;
  }
  .forecast-list {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  .forecast-card {
    display: grid;
    grid-template-columns: 60px 1fr auto auto;
    align-items: center;
    gap: 12px;
    padding: 16px 18px;
    text-align: left;
  }
  .fc-day { font-size: 14px; margin-bottom: 0; }
  .fc-date { font-size: 12px; margin-bottom: 0; }
  .fc-date .fc-week { display: inline; }
  .fc-icon { font-size: 32px; margin-bottom: 0; }
  .fc-temps { display: flex; gap: 6px; margin-bottom: 0; }
  .fc-desc { font-size: 12px; min-height: auto; margin-bottom: 0; }
  .fc-wind { font-size: 12px; }
  .section-title { font-size: 16px; margin-bottom: 14px; }

  /* 液态玻璃：右列预报卡片保持玻璃样式 */
  .forecast-card.lg-glass {
    border-radius: 28px;
    padding: 16px 18px;
  }

  .city-picker-card { width: 500px; }
}

/* ============================================
   液态玻璃模糊等级 — 高档
   显式深色模式适配，使用深色玻璃基调（rgba(28,28,32)）
   配合 subtle 高光质感，与页面指示器风格一致
   ============================================ */
/* ── 高档 · 深色（最高玻璃质感）── */
.lg-blur-high .is-dark.is-liquid .action-btn,
.lg-blur-high .is-dark .tab-arrow.lg-arrow {
  background: rgba(28,28,32,0.72);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.05),
    inset 0 -1px 0 rgba(0,0,0,0.35),
    0 2px 16px rgba(0,0,0,0.30);
}
.lg-blur-high .is-dark .hero-section.lg-hero {
  background: rgba(28,28,32,0.62);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 8px 32px rgba(0,0,0,0.35);
}
.lg-blur-high .is-dark .detail-item.lg-glass {
  background: rgba(28,28,32,0.60);
  border-color: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 2px 12px rgba(0,0,0,0.28);
}
.lg-blur-high .is-dark .forecast-card.lg-glass {
  background: rgba(28,28,32,0.55);
  border-color: rgba(255,255,255,0.07);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.03),
    0 2px 10px rgba(0,0,0,0.25);
}
.lg-blur-high .is-dark .city-picker-card.lg-glass {
  background: rgba(28,28,32,0.92);
  border-color: rgba(255,255,255,0.10);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    0 8px 40px rgba(0,0,0,0.55);
}
.lg-blur-high .is-dark .city-tab.lg-tab {
  background: rgba(28,28,32,0.55);
  border-color: rgba(255,255,255,0.08);
}

/* ============================================
   液态玻璃模糊等级 — 中档
   通过提高背景透明度模拟模糊效果（已禁用 backdrop-filter）
   ============================================ */
/* 操作按钮 — 稍高透明度 */
.lg-blur-medium .is-liquid .action-btn,
.lg-blur-medium .tab-arrow.lg-arrow {
  background: rgba(255,255,255,0.65);
}
/* 英雄区 */
.lg-blur-medium .hero-section.lg-hero {
  background: rgba(255,255,255,0.55);
}
/* 详情卡片 */
.lg-blur-medium .detail-item.lg-glass {
  background: rgba(255,255,255,0.65);
}
/* 预报卡片 */
.lg-blur-medium .forecast-card.lg-glass {
  background: rgba(255,255,255,0.55);
}
/* 城市管理面板 */
.lg-blur-medium .city-picker-card.lg-glass {
  background: rgba(255,255,255,0.88);
}
/* 城市标签 */
.lg-blur-medium .city-tab.lg-tab {
  background: rgba(255,255,255,0.5);
}

/* ============================================
   液态玻璃模糊等级 — 低档
   进一步降低背景透明度，仅保留极简效果
   ============================================ */
/* 操作按钮 */
.lg-blur-low .is-liquid .action-btn,
.lg-blur-low .tab-arrow.lg-arrow {
  background: rgba(255,255,255,0.35);
}
/* 英雄区 */
.lg-blur-low .hero-section.lg-hero {
  background: rgba(255,255,255,0.25);
}
/* 详情卡片 */
.lg-blur-low .detail-item.lg-glass {
  background: rgba(255,255,255,0.35);
}
/* 预报卡片 */
.lg-blur-low .forecast-card.lg-glass {
  background: rgba(255,255,255,0.28);
}
/* 城市管理面板 */
.lg-blur-low .city-picker-card.lg-glass {
  background: rgba(255,255,255,0.62);
}
/* 城市标签 */
.lg-blur-low .city-tab.lg-tab {
  background: rgba(255,255,255,0.2);
}

/* ============================================
   液态玻璃模糊等级 — 深色模式适配
   中低档画质在深色模式下必须使用暗色基调的背景，
   否则 rgba(255,255,255,...) 的白色半透明会在暗底上
   形成白色遮罩（泛白）。
   ============================================ */

/* ── 中档 · 深色（参考页面指示器的深色玻璃质感）── */
.lg-blur-medium .is-dark.is-liquid .action-btn,
.lg-blur-medium .is-dark .tab-arrow.lg-arrow {
  background: rgba(28,28,32,0.55);
}
.lg-blur-medium .is-dark .hero-section.lg-hero {
  background: rgba(28,28,32,0.50);
}
.lg-blur-medium .is-dark .detail-item.lg-glass {
  background: rgba(28,28,32,0.50);
}
.lg-blur-medium .is-dark .forecast-card.lg-glass {
  background: rgba(28,28,32,0.45);
}
.lg-blur-medium .is-dark .city-picker-card.lg-glass {
  background: rgba(28,28,32,0.88);
}
.lg-blur-medium .is-dark .city-tab.lg-tab {
  background: rgba(28,28,32,0.45);
}

/* ── 低档 · 深色（较轻的深色玻璃质感）── */
.lg-blur-low .is-dark.is-liquid .action-btn,
.lg-blur-low .is-dark .tab-arrow.lg-arrow {
  background: rgba(28,28,32,0.38);
}
.lg-blur-low .is-dark .hero-section.lg-hero {
  background: rgba(28,28,32,0.32);
}
.lg-blur-low .is-dark .detail-item.lg-glass {
  background: rgba(28,28,32,0.32);
}
.lg-blur-low .is-dark .forecast-card.lg-glass {
  background: rgba(28,28,32,0.30);
}
.lg-blur-low .is-dark .city-picker-card.lg-glass {
  background: rgba(28,28,32,0.68);
}
.lg-blur-low .is-dark .city-tab.lg-tab {
  background: rgba(28,28,32,0.28);
}

/* ============================================
   深色模式：改善灰色文字可读性
   --text-muted (#6e6e6e) 在暗色背景上太暗
   ============================================ */
.is-dark {
  /* 详情卡片标签 */
  .detail-label { color: #aaa; }
  /* 预报日期 & 低温 & 风力 */
  .fc-date { color: #999; }
  .fc-low { color: #999; }
  .fc-wind { color: #999; }
  /* 预报描述 & 分区标题 */
  .fc-desc { color: #ccc; }
  .section-title { color: #ccc; }
  /* 城市管理弹窗次级文字 */
  .city-picker-district { color: #999; }
  .city-picker-empty { color: #999; }
  /* 城市标签非活跃状态 */
  .city-tab:not(.active):not(:hover) { color: #999; }
  .tab-arrow { color: #999; }
  /* 城市管理弹窗关闭按钮 */
  .city-picker-close { color: #999; }
  .city-picker-close:hover { color: #e0e0e0; }
}

.is-dark.is-liquid {
  /* 液态玻璃模式下二级文字也提亮 */
  .detail-label { color: #bbb; }
  .fc-date { color: #aaa; }
  .fc-low { color: #aaa; }
  .fc-wind { color: #aaa; }
}

/* ════════════════════════════════════════════
   iOS 风格城市切换动画
   原理：mode="out-in" 确保旧内容先滑出再滑入新内容，
   通过高速过渡 + 缓存预加载实现无缝翻页感
   ════════════════════════════════════════════ */

.weather-content-pane {
  will-change: transform, opacity;
}

/* ── 向左滑动（切换到下一个城市） ── */
.weather-slide-left-enter-active {
  transition: all 0.25s cubic-bezier(0.2, 0.9, 0.3, 1);
}
.weather-slide-left-leave-active {
  transition: all 0.22s cubic-bezier(0.4, 0, 0.6, 1);
}
.weather-slide-left-enter-from {
  opacity: 0;
  transform: translateX(30px);
}
.weather-slide-left-leave-to {
  opacity: 0;
  transform: translateX(-24px);
}

/* ── 向右滑动（切换到上一个城市） ── */
.weather-slide-right-enter-active {
  transition: all 0.25s cubic-bezier(0.2, 0.9, 0.3, 1);
}
.weather-slide-right-leave-active {
  transition: all 0.22s cubic-bezier(0.4, 0, 0.6, 1);
}
.weather-slide-right-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}
.weather-slide-right-leave-to {
  opacity: 0;
  transform: translateX(24px);
}

/* ── 移动端：手指跟手感的缓动 ── */
@media (max-width: 767px) {
  .weather-slide-left-enter-active,
  .weather-slide-right-enter-active {
    transition: all 0.28s cubic-bezier(0.2, 0.9, 0.3, 1);
  }
  .weather-slide-left-leave-active,
  .weather-slide-right-leave-active {
    transition: all 0.2s cubic-bezier(0.4, 0, 1, 1);
  }
  .weather-slide-left-enter-from {
    transform: translateX(36px);
  }
  .weather-slide-left-leave-to {
    transform: translateX(-30px);
  }
  .weather-slide-right-enter-from {
    transform: translateX(-36px);
  }
  .weather-slide-right-leave-to {
    transform: translateX(30px);
  }
}

/* ── 桌面端：iOS 风格精准翻页 ── */
@media (min-width: 768px) {
  .weather-slide-left-enter-active,
  .weather-slide-right-enter-active {
    transition: all 0.28s cubic-bezier(0.2, 0.9, 0.3, 1);
  }
  .weather-slide-left-leave-active,
  .weather-slide-right-leave-active {
    transition: all 0.22s cubic-bezier(0.4, 0, 0.6, 1);
  }
  .weather-slide-left-enter-from {
    transform: translateX(32px);
  }
  .weather-slide-left-leave-to {
    transform: translateX(-28px);
  }
  .weather-slide-right-enter-from {
    transform: translateX(-32px);
  }
  .weather-slide-right-leave-to {
    transform: translateX(28px);
  }
}
</style>
