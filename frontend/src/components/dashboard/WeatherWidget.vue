<template>
  <div class="weather-card" :class="['weather-density-' + densityLevel, { 'weather-lg-rounded': themeStore.themeMode === 'liquidGlass' }]" @click.stop="onClick" @touchstart="onTouchStart" @touchmove="onTouchMove" @touchend="onTouchEnd">
    <div v-if="weatherLoading" style="font-size:13px;opacity:0.8;flex:1;text-align:center;display:flex;align-items:center;justify-content:center;">获取天气中...</div>
    <div v-else-if="weatherError" style="font-size:13px;opacity:0.8;flex:1;text-align:center;display:flex;align-items:center;justify-content:center;">{{ weatherError }}</div>
    <template v-else>
      <div class="weather-body">
        <button v-if="weatherCityCount > 0" class="weather-arrow-btn weather-arrow-left" @click.stop="prevCity" title="上一个城市">
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"/></svg>
        </button>
        <div class="weather-content">
          <div class="weather-header">
            <div class="weather-city">{{ weatherCityName || '当前位置' }}</div>
            <div class="weather-actions">
              <button @click.stop="refreshWeather" :disabled="weatherLoading" v-html="$icons.refresh" class="weather-action-btn" title="刷新天气"></button>
              <button @click.stop="openCityPicker" class="weather-action-btn" title="更换城市">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              </button>
            </div>
          </div>
          <div class="weather-days" :class="'weather-days-' + actualForecastDays">
            <div v-for="(day, idx) in weatherDays.slice(0, actualForecastDays)" :key="idx" class="weather-day">
              <div class="weather-day-name">{{ day.dayName }}</div>
              <div class="weather-day-date">{{ day.dateText }}</div>
              <div class="weather-icon" v-html="day.icon"></div>
              <div class="weather-temp">{{ day.temp }}</div>
              <div style="font-size:10px;opacity:0.8;">{{ day.desc }}</div>
            </div>
          </div>
        </div>
        <button v-if="weatherCityCount > 0" class="weather-arrow-btn weather-arrow-right" @click.stop="nextCity" title="下一个城市">
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"/></svg>
        </button>
      </div>
    </template>
  </div>
</template>

<script>
import api from '../../api'
import { theme, getWeatherSettings, saveWeatherSettings } from '../../store/theme'
import { getWeatherIcon } from '../../utils/weatherIcons'

export default {
  name: 'WeatherWidget',
  props: {
    settings: { type: Object, default: () => ({}) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  emits: ['open-city-picker'],
  data() {
    return {
      themeStore: theme,
      weatherCityName: '',
      weatherAdcode: '',
      weatherDays: [],
      weatherLoading: true,
      weatherError: '',
      weatherActiveIndex: -1,
      weatherSavedCities: [],
      weatherAutoName: '',
      _lastAutoCityName: (() => { try { return localStorage.getItem('weather_last_auto_city') || '' } catch(e) { return '' } })(),
      touchStartX: 0,
      touchStartY: 0,
      _weatherVersionSeen: 0
    }
  },
  computed: {
    weatherCityCount() {
      return this.weatherSavedCities.length
    },
    actualForecastDays() {
      // short→2天，medium/threeQuarter/long→4天
      if (this.widthLevel === 'long') return 4
      if (this.widthLevel === 'threeQuarter') return 4
      if (this.widthLevel === 'medium') return 4
      return 2
    },
    densityLevel() {
      if (this.widthLevel === 'long') return 'spacious'
      if (this.widthLevel === 'threeQuarter') return 'spacious'
      if (this.widthLevel === 'medium') return 'spacious'
      return 'compact'
    }
  },
  created() {
    this._weatherVersionSeen = theme._weatherVersion
    this.initWeather()
  },
  watch: {
    'themeStore.themeMode'() {
      const cached = this._getWeatherCache()
      if (cached && cached.raw) {
        this.weatherDays = this._processCardDays(cached.raw)
      }
    },
    'themeStore._weatherVersion'(newVer) {
      if (newVer <= this._weatherVersionSeen) return
      this._weatherVersionSeen = newVer
      this._loadSharedCities()
      this.loadWeather()
    }
  },
  methods: {
    initWeather() {
      this._loadSharedCities()
      this.loadWeather()
    },
    _loadSharedCities() {
      const ws = getWeatherSettings()
      this.weatherSavedCities = ws.savedCities || []
      this.weatherActiveIndex = ws.activeCityIndex != null ? ws.activeCityIndex : -1
      this._syncCurrentCity()
    },
    _syncCurrentCity() {
      if (this.weatherActiveIndex >= 0 && this.weatherActiveIndex < this.weatherSavedCities.length) {
        const city = this.weatherSavedCities[this.weatherActiveIndex]
        this.weatherCityName = city.name
        this.weatherAdcode = city.adcode
      } else {
        this.weatherAdcode = ''
        this.weatherCityName = this.weatherAutoName || this.weatherCityName || this._lastAutoCityName
        this.weatherActiveIndex = -1
      }
    },
    prevCity() {
      if (this.weatherSavedCities.length === 0) return
      if (this.weatherActiveIndex <= -1) {
        this.weatherActiveIndex = this.weatherSavedCities.length - 1
      } else {
        this.weatherActiveIndex--
      }
      this._applyCityChange()
    },
    nextCity() {
      if (this.weatherSavedCities.length === 0) return
      if (this.weatherActiveIndex >= this.weatherSavedCities.length - 1) {
        this.weatherActiveIndex = -1
      } else {
        this.weatherActiveIndex++
      }
      this._applyCityChange()
    },
    _applyCityChange() {
      saveWeatherSettings(this.weatherSavedCities, this.weatherActiveIndex)
      this._syncCurrentCity()
      this.loadWeather()
    },
    onClick() {
      // 在非编辑模式下点击跳转天气页
      this.$router?.push('/Weather')
    },
    onTouchStart(e) {
      this.touchStartX = e.changedTouches[0].clientX
      this.touchStartY = e.changedTouches[0].clientY
    },
    onTouchMove() {
      // 空实现：移动时不做任何操作
    },
    onTouchEnd(e) {
      if (this.weatherSavedCities.length === 0) return
      const dx = e.changedTouches[0].clientX - this.touchStartX
      const dy = e.changedTouches[0].clientY - this.touchStartY
      if (Math.abs(dx) < 40 || Math.abs(dx) < Math.abs(dy)) return
      if (dx > 0) { this.prevCity() } else { this.nextCity() }
    },
    openCityPicker() {
      this.$emit('open-city-picker')
    },
    async refreshWeather() {
      const savedIndex = this.weatherActiveIndex
      this._loadSharedCities()
      this.weatherActiveIndex = savedIndex
      try { localStorage.removeItem('weatherCache_' + (this.weatherAdcode || '__auto__')) } catch(e) {}
      await this.loadWeather(true)
    },
    _getWeatherCache() {
      try {
        const key = 'weatherCache_' + (this.weatherAdcode || '__auto__')
        const raw = localStorage.getItem(key)
        if (!raw) return null
        const data = JSON.parse(raw)
        if (Date.now() - data.time > 60 * 60 * 1000) return null
        return data
      } catch(e) { return null }
    },
    _setWeatherCache(raw, cityName, ipCity) {
      try {
        const key = 'weatherCache_' + (this.weatherAdcode || '__auto__')
        localStorage.setItem(key, JSON.stringify({ raw, time: Date.now(), cityName: cityName || this.weatherCityName, ipCity: ipCity || '' }))
      } catch(e) {}
    },
    _processCardDays(raw) {
      const arr = raw || []
      const labels = ['今天','明天','后天','大后天']
      const isMetro = this.themeStore.themeMode !== 'liquidGlass'
      return arr.slice(0, 4).map((d, i) => {
        let dateStr = ''
        if (d.date) { const p = d.date.split('-'); if (p.length === 3) dateStr = `${parseInt(p[1])}/${parseInt(p[2])}` }
        const desc = (d.nightDesc && d.nightDesc !== d.dayDesc) ? d.dayDesc + '转' + d.nightDesc : d.dayDesc
        return {
          dayName: labels[i],
          dateText: dateStr,
          icon: getWeatherIcon(d.dayDesc, isMetro),
          temp: `${d.dayTemp ?? 0}°/${d.nightTemp ?? 0}°`,
          desc
        }
      })
    },
    async loadWeather(forceRefresh) {
      if (!forceRefresh) {
        const cached = this._getWeatherCache()
        if (cached) {
          this.weatherDays = this._processCardDays(cached.raw)
          if (!this.weatherAdcode) {
            this.weatherCityName = cached.ipCity || cached.cityName || this.weatherCityName
            if (this.weatherCityName) {
              this._lastAutoCityName = this.weatherCityName
              try { localStorage.setItem('weather_last_auto_city', this.weatherCityName) } catch(e) {}
            }
          } else { this.weatherCityName = cached.cityName || this.weatherCityName }
          this.weatherLoading = false
          return
        }
      }
      this.weatherLoading = true
      this.weatherError = ''
      try {
        const res = await api.getWeather(this.weatherAdcode || undefined)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.error) { this.weatherError = data.error; return }
        if (!this.weatherAdcode) {
          this.weatherAutoName = data.ipCity || data.city || ''
          this.weatherCityName = data.ipCity || data.city || ''
          if (this.weatherCityName) {
            this._lastAutoCityName = this.weatherCityName
            try { localStorage.setItem('weather_last_auto_city', this.weatherCityName) } catch(e) {}
          }
        }
        const forecast = data.forecast || []
        this._setWeatherCache(forecast, data.city, data.ipCity)
        this.weatherDays = this._processCardDays(forecast)
      } catch(e) {
        this.weatherError = '天气加载失败'
      } finally {
        this.weatherLoading = false
      }
    }
  }
}
</script>

<style scoped>
.weather-card {
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, var(--theme-primary) 0%, color-mix(in srgb, var(--theme-primary) 70%, #000) 100%);
  color: #fff;
  padding: 14px 16px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  min-height: 100%;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
  /* 独立 GPU 合成层，避免与父级 backdrop-filter 交互 */
  transform: translateZ(0);
  will-change: transform;
}
.weather-card.weather-lg-rounded {
  border-radius: 28px;
}
.weather-card:hover {
  transform: translateY(-2px) translateZ(0);
  box-shadow: 0 4px 16px rgba(0,0,0,0.18);
}
.weather-body {
  display: flex;
  align-items: center;
  gap: 2px;
  flex: 1;
}
.weather-content {
  flex: 1;
  min-width: 0;
}
.weather-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.weather-city {
  font-size: 13px;
  font-weight: 600;
  opacity: 0.95;
}
.weather-actions {
  display: flex;
  gap: 2px;
}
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
.weather-action-btn:hover { opacity: 1; }
.weather-action-btn:active { opacity: 0.5; }
.weather-action-btn:disabled { opacity: 0.35; cursor: not-allowed; }
.weather-days {
  display: flex;
  gap: 4px;
  flex: 1;
}
.weather-days-3 .weather-day {
  flex: 1;
}
.weather-days-4 .weather-day {
  flex: 1;
}
.weather-days-2 .weather-day {
  flex: 1;
}
.weather-day {
  text-align: center;
  padding: 4px 4px;
}
.weather-day-name {
  font-size: 13px;
  font-weight: 500;
  line-height: 1.3;
}
.weather-day-date {
  font-size: 11px;
  opacity: 0.85;
  line-height: 1.3;
  min-height: 1.3em;
}
/* ── 中等宽度：加大字号和间距 ── */
.weather-density-normal .weather-day {
  padding: 4px 8px;
}
.weather-density-normal .weather-icon {
  font-size: 28px;
  margin: 6px 0;
}
.weather-density-normal .weather-temp {
  font-size: 17px;
}
.weather-density-normal .weather-city {
  font-size: 14px;
}
/* ── 宽屏模式：充分利用横向空间 ── */
.weather-density-spacious {
  padding: 16px 20px;
}
.weather-density-spacious .weather-day {
  padding: 6px 10px;
}
.weather-density-spacious .weather-icon {
  font-size: 28px;
  margin: 6px 0;
}
.weather-density-spacious .weather-temp {
  font-size: 17px;
}
.weather-density-spacious .weather-city {
  font-size: 14px;
}
.weather-density-spacious .weather-header {
  margin-bottom: 10px;
}
.weather-density-spacious .weather-days {
  gap: 6px;
}
.weather-density-spacious .weather-day-name {
  font-size: 13px !important;
}
.weather-density-spacious .weather-day-date {
  font-size: 11px !important;
}
.weather-density-spacious .weather-day > div:last-child {
  font-size: 11px !important;
}
.weather-icon {
  font-size: 24px;
  margin: 4px 0;
  line-height: 1;
}
.weather-temp {
  font-size: 15px;
  font-weight: 600;
}
.weather-arrow-btn {
  flex-shrink: 0;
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
.weather-arrow-btn:hover {
  background: rgba(255,255,255,0.25);
  border-color: rgba(255,255,255,0.5);
  color: #fff;
}
.weather-arrow-btn:active {
  transform: scale(0.88);
  background: rgba(255,255,255,0.35);
}

/* ── 手机半长档（short = 1列）：极紧凑模式 ── */
@media (max-width: 768px) {
  .weather-density-compact {
    padding: 10px 10px;
  }
  .weather-density-compact .weather-arrow-btn {
    width: 18px;
    height: 18px;
    border: none;
    background: none;
  }
  .weather-density-compact .weather-arrow-btn svg {
    width: 10px;
    height: 10px;
  }
  .weather-density-compact .weather-header {
    margin-bottom: 4px;
  }
  .weather-density-compact .weather-city {
    font-size: 12px;
  }
  .weather-density-compact .weather-actions {
    gap: 0;
  }
  .weather-density-compact .weather-action-btn {
    padding: 1px 3px;
  }
  .weather-density-compact .weather-action-btn svg {
    width: 12px;
    height: 12px;
  }
  .weather-density-compact .weather-days {
    gap: 2px;
  }
  .weather-density-compact .weather-day {
    padding: 2px 2px;
  }
  .weather-density-compact .weather-icon {
    font-size: 20px;
    margin: 2px 0;
  }
  .weather-density-compact .weather-temp {
    font-size: 12px;
  }
  .weather-density-compact .weather-day-name {
    font-size: 11px !important;
  }
  .weather-density-compact .weather-day-date {
    font-size: 9px !important;
  }
  .weather-density-compact .weather-day > div:last-child {
    font-size: 9px !important;
  }
}

@media (max-width: 480px) {
  .weather-card {
    padding: 10px 12px;
  }
  .weather-day-name {
    font-size: 11px !important;
  }
  .weather-day-date {
    font-size: 10px !important;
  }
  .weather-icon {
    font-size: 22px !important;
  }
  .weather-temp {
    font-size: 11px !important;
  }
  /* 480px 以下同样覆盖半长档 */
  .weather-density-compact {
    padding: 8px 8px;
  }
  .weather-density-compact .weather-arrow-btn {
    width: 16px;
    height: 16px;
  }
  .weather-density-compact .weather-arrow-btn svg {
    width: 9px;
    height: 9px;
  }
  .weather-density-compact .weather-icon {
    font-size: 18px !important;
  }
  .weather-density-compact .weather-temp {
    font-size: 11px !important;
  }
}
</style>
