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

      <!-- 统计面板 -->
      <div class="card stats-panel" style="display:flex;gap:12px;flex-wrap:wrap;padding:16px 20px;">
        <div v-for="s in statsCards" :key="s.label" style="flex:1;min-width:100px;text-align:center;padding:8px;background:#f8fafc;">
          <div style="font-size:24px;font-weight:700;color:#1a73e8;">{{ s.value }}</div>
          <div style="font-size:12px;color:#888;margin-top:2px;">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="card" style="padding:16px 20px;">
      <div style="font-size:14px;font-weight:500;color:#555;margin-bottom:12px;">快捷操作</div>
      <div style="display:flex;gap:12px;flex-wrap:wrap;">
        <button class="btn btn-primary" @click="$router.push('/ContactList')"><span v-html="$icons.contacts" style="vertical-align:middle;margin-right:4px;"></span>联系人列表</button>
        <button class="btn btn-success" @click="$router.push('/AddNewCt')"><span v-html="$icons.add" style="vertical-align:middle;margin-right:4px;"></span>添加联系人</button>
        <button class="btn btn-warning" @click="$router.push('/Matter')"><span v-html="$icons.list" style="vertical-align:middle;margin-right:4px;"></span>事项提醒</button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'HomeView',
  data() {
    return {
      userId: '',
      weatherLat: 39.9,
      weatherLon: 116.4,
      weatherCityName: '',
      weatherDays: [],
      weatherLoading: true,
      weatherError: '',
      statsCards: []
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    this.initWeather()
    this.loadStats()
  },
  methods: {
    async loadStats() {
      try {
        const res = await api.getStats(this.userId)
        if (res.code === 200) {
          const d = res.data
          this.statsCards = [
            { label: '联系人', value: d.activeContacts || 0 },
            { label: '收藏', value: d.favoriteContacts || 0 },
            { label: '待办事项', value: d.pendingMatters || 0 }
          ]
        }
      } catch (e) { /* ignore */ }
    },
    async initWeather() {
      const cachedLat = localStorage.getItem('weatherLat')
      if (cachedLat) {
        this.weatherLat = parseFloat(cachedLat)
        this.weatherLon = parseFloat(localStorage.getItem('weatherLon'))
        this.weatherCityName = localStorage.getItem('weatherCityName') || ''
        this.loadWeather()
        return
      }
      try {
        const pos = await this.getBrowserLocation()
        if (pos) {
          this.weatherLat = pos.lat
          this.weatherLon = pos.lon
          localStorage.setItem('weatherLat', pos.lat)
          localStorage.setItem('weatherLon', pos.lon)
          await this.fetchLocationName()
          this.loadWeather()
          return
        }
      } catch (e) { console.log('GPS定位失败，尝试IP定位') }
      try {
        const resp = await fetch('https://ipapi.co/json/')
        const geo = await resp.json()
        if (geo.latitude && geo.longitude) {
          this.weatherLat = geo.latitude
          this.weatherLon = geo.longitude
          localStorage.setItem('weatherLat', geo.latitude)
          localStorage.setItem('weatherLon', geo.longitude)
        }
      } catch (e) { console.log('IP定位失败，使用默认位置') }
      await this.fetchLocationName()
      this.loadWeather()
    },
    getBrowserLocation() {
      return new Promise((resolve, reject) => {
        if (!navigator.geolocation) { reject(new Error('浏览器不支持GPS')); return }
        navigator.geolocation.getCurrentPosition(
          (pos) => resolve({ lat: pos.coords.latitude, lon: pos.coords.longitude }),
          (err) => reject(err),
          { enableHighAccuracy: true, timeout: 8000, maximumAge: 300000 }
        )
      })
    },
    async fetchLocationName() {
      try {
        const res = await api.getLocationName(this.weatherLat, this.weatherLon)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.name) {
          this.weatherCityName = data.name
          localStorage.setItem('weatherCityName', data.name)
        }
      } catch (e) { console.log('获取地名失败') }
    },
    async refreshWeather() {
      localStorage.removeItem('weatherLat')
      localStorage.removeItem('weatherLon')
      localStorage.removeItem('weatherCityName')
      this.weatherCityName = ''
      await this.initWeather()
    },
    async loadWeather() {
      this.weatherLoading = true
      this.weatherError = ''
      this.weatherDays = []
      try {
        const res = await api.getWeather(this.weatherLat, this.weatherLon)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.error) { this.weatherError = data.error; return }
        const weatherArr = data.weather || []
        // ========== 天气翻译工具函数 ==========
        // 精确匹配字典（覆盖 wttr.in 已知的所有标准天气描述）
        const exactMap = {
          'sunny': '晴', 'clear': '晴', 'fair': '晴',
          'partly cloudy': '多云', 'cloudy': '阴', 'overcast': '阴',
          'mist': '雾', 'fog': '雾', 'freezing fog': '冻雾',
          'patchy light drizzle': '局部毛毛雨', 'light drizzle': '毛毛雨',
          'freezing drizzle': '冻毛毛雨', 'heavy freezing drizzle': '大冻毛毛雨',
          'patchy freezing drizzle possible': '可能有冻毛毛雨',
          'patchy light rain': '局部小雨', 'light rain': '小雨',
          'moderate rain at times': '偶有中雨', 'moderate rain': '中雨',
          'heavy rain at times': '偶有大雨', 'heavy rain': '大雨',
          'light freezing rain': '冻雨', 'moderate or heavy freezing rain': '大冻雨',
          'patchy rain possible': '可能有雨',
          'light rain shower': '小阵雨', 'moderate or heavy rain shower': '大阵雨',
          'torrential rain shower': '暴雨',
          'light sleet': '小雨夹雪', 'moderate or heavy sleet': '中到大雨夹雪',
          'light sleet showers': '阵雨夹雪', 'moderate or heavy sleet showers': '大阵雨夹雪',
          'patchy sleet possible': '可能有雨夹雪',
          'patchy light snow': '局部小雪', 'light snow': '小雪',
          'patchy moderate snow': '局部中雪', 'moderate snow': '中雪',
          'moderate snow at times': '偶有中雪',
          'patchy heavy snow': '局部大雪', 'heavy snow': '大雪',
          'heavy snow at times': '偶有大雪',
          'blowing snow': '吹雪', 'blizzard': '暴风雪',
          'patchy snow possible': '可能有雪',
          'ice pellets': '冰粒', 'light showers of ice pellets': '小阵冰粒',
          'moderate or heavy showers of ice pellets': '大阵冰粒',
          'light snow showers': '小阵雪', 'moderate or heavy snow showers': '大阵雪',
          'thundery outbreaks possible': '可能有雷暴',
          'patchy light rain with thunder': '雷阵雨',
          'moderate or heavy rain with thunder': '大雷雨',
          'patchy light snow with thunder': '雷阵雪',
          'moderate or heavy snow with thunder': '大雷雪',
          // 补充：烟/霾/尘/沙/风暴等
          'smoky haze': '烟霾', 'smoke haze': '烟霾', 'haze': '霾',
          'smoke': '烟', 'smoky': '烟',
          'dust storm': '沙尘暴', 'sand storm': '沙尘暴',
          'dust': '扬尘', 'sand': '扬沙',
          'tropical storm': '热带风暴', 'storm': '风暴',
          'tornado': '龙卷风', 'hurricane': '飓风', 'cyclone': '气旋',
          'hail': '冰雹',
          'windy': '大风', 'wind': '风', 'breeze': '微风', 'gale': '大风', 'squall': '狂风',
          'frost': '霜', 'dew': '露',
        }
        // 图标映射：根据中文反向查 emoji
        const iconByType = (zh) => {
          if (/雷/.test(zh)) return '⛈️'
          if (/雨|阵|毛毛|暴雨/.test(zh)) return '🌧️'
          if (/雪|冰|雹|吹|暴风/.test(zh)) return '🌨️'
          if (/雾|霾|烟|尘|沙/.test(zh)) return '🌫️'
          if (/多云/.test(zh)) return '⛅'
          if (/阴|云/.test(zh)) return '☁️'
          if (/晴/.test(zh)) return '☀️'
          if (/风/.test(zh)) return '💨'
          return '🌤️'
        }
        // 关键字拆解兜底：将任意英文天气描述翻译为中文
        const translateByKeywords = (desc) => {
          if (!desc) return ['', '']
          // 关键字列表：长的放前面，避免"dust storm"被"dust"和"storm"分别吃掉的短匹配问题
          const kw = [
            ['tropical storm', '热带风暴'], ['dust storm', '沙尘暴'], ['sand storm', '沙尘暴'],
            ['smoky haze', '烟霾'], ['smoke haze', '烟霾'],
            ['freezing drizzle', '冻毛毛雨'], ['freezing rain', '冻雨'], ['freezing fog', '冻雾'],
            ['ice pellets', '冰粒'],
            ['rain shower', '阵雨'], ['rain showers', '阵雨'],
            ['snow showers', '阵雪'], ['snow shower', '阵雪'],
            ['sleet showers', '阵雨夹雪'], ['sleet shower', '阵雨夹雪'],
            ['thundery outbreaks', '雷暴'],
            ['light drizzle', '毛毛雨'],
            ['light rain', '小雨'], ['moderate rain', '中雨'], ['heavy rain', '大雨'],
            ['light snow', '小雪'], ['moderate snow', '中雪'], ['heavy snow', '大雪'],
            ['light sleet', '小雨夹雪'], ['moderate sleet', '中雨夹雪'], ['heavy sleet', '大雨夹雪'],
            ['at times', '偶'],
            ['tornado', '龙卷风'], ['hurricane', '飓风'], ['cyclone', '气旋'],
            ['blizzard', '暴风雪'], ['hail', '冰雹'],
            ['thunder', '雷'], ['lightning', '闪电'], ['storm', '风暴'],
            ['drizzle', '毛毛雨'], ['showers', '阵'], ['shower', '阵'],
            ['rain', '雨'], ['snow', '雪'], ['sleet', '雨夹雪'],
            ['haze', '霾'], ['smoky', '烟'], ['smoke', '烟'],
            ['dust', '尘'], ['sand', '沙'],
            ['fog', '雾'], ['mist', '雾'],
            ['cloudy', '多云'], ['overcast', '阴'], ['sunny', '晴'], ['clear', '晴'], ['fair', '晴'],
            ['windy', '大风'], ['wind', '风'], ['breeze', '微风'], ['gale', '大风'], ['squall', '狂风'],
            ['frost', '霜'], ['dew', '露'], ['ice', '冰'],
            ['patchy', '局部'], ['light', '小'], ['moderate', '中'], ['heavy', '大'],
            ['torrential', '暴'], ['freezing', '冻'], ['blowing', '吹'], ['drifting', '吹'],
            ['possible', '可能'], ['outbreaks', '爆发'],
            ['with', '伴'], ['or', '或'], ['and', '和'],
          ]
          let result = desc
          for (const [en, zh] of kw) {
            const re = new RegExp(en.replace(/[-\/\\^$*+?.()|[\]{}]/g, '\\$&'), 'gi')
            result = result.replace(re, zh)
          }
          // 清理多余空格
          result = result.replace(/\s+/g, '').trim()
          return [result || desc, result]
        }
        // ========== 解析并展示天气 ==========
        const labels = ['今天', '明天', '后天']
        for (let i = 0; i < Math.min(weatherArr.length, 3); i++) {
          const day = weatherArr[i]
          const desc = (day.hourly && day.hourly[4] ? (day.hourly[4].weatherDesc[0]?.value || '') : '').toLowerCase().trim()
          let dateStr = ''
          if (day.date) {
            const parts = day.date.split('-')
            if (parts.length === 3) dateStr = `${parseInt(parts[1])}/${parseInt(parts[2])}`
          }
          let chineseDesc = ''
          let emoji = '🌤️'
          // 1) 精确匹配
          if (exactMap[desc]) {
            chineseDesc = exactMap[desc]
            emoji = iconByType(chineseDesc)
          } else {
            // 2) 子串匹配（按长度降序，去重）
            const matched = Object.keys(exactMap)
              .filter(k => desc.includes(k))
              .sort((a, b) => b.length - a.length)
            const filtered = []
            for (const k of matched) {
              if (!filtered.some(f => f.includes(k))) filtered.push(k)
            }
            if (filtered.length >= 2) {
              chineseDesc = exactMap[filtered[0]] + '转' + exactMap[filtered[filtered.length - 1]]
              emoji = iconByType(chineseDesc)
            } else if (filtered.length === 1) {
              chineseDesc = exactMap[filtered[0]]
              emoji = iconByType(chineseDesc)
            } else {
              // 3) 关键字拆解兜底
              chineseDesc = translateByKeywords(desc)[0]
              emoji = iconByType(chineseDesc)
            }
          }
          this.weatherDays.push({
            label: dateStr ? `${labels[i]} ${dateStr}` : labels[i],
            icon: emoji,
            temp: `${day.maxtempC}°/${day.mintempC}°`,
            desc: chineseDesc || desc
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
  margin-bottom: 12px;
}
.dashboard-row .weather-card {
  flex: 1;
  min-width: 0;
  margin-bottom: 0;
}
.dashboard-row .stats-panel {
  flex: 1;
  margin-bottom: 0;
}

@media (max-width: 768px) {
  .dashboard-row {
    flex-direction: column;
  }
  .dashboard-row .weather-card {
    min-width: 0;
    margin-bottom: 12px;
  }
  .dashboard-row .stats-panel {
    margin-bottom: 12px;
  }
}
</style>
