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
        const weatherIcons = {
          'Sunny': '☀️', 'Clear': '☀️', 'Partly cloudy': '⛅', 'Cloudy': '☁️',
          'Overcast': '☁️', 'Mist': '🌫️', 'Fog': '🌫️',
          'Light rain': '🌧️', 'Moderate rain': '🌧️', 'Heavy rain': '🌧️',
          'Light snow': '🌨️', 'Moderate snow': '🌨️', 'Thunder': '⛈️'
        }
        const weatherChinese = {
          'Sunny': '晴', 'Clear': '晴', 'Partly cloudy': '多云', 'Cloudy': '阴',
          'Overcast': '阴', 'Mist': '雾', 'Fog': '雾',
          'Light rain': '小雨', 'Moderate rain': '中雨', 'Heavy rain': '大雨',
          'Light snow': '小雪', 'Moderate snow': '中雪', 'Thunder': '雷暴'
        }
        const labels = ['今天', '明天', '后天']
        for (let i = 0; i < Math.min(weatherArr.length, 3); i++) {
          const day = weatherArr[i]
          const desc = day.hourly && day.hourly[4] ? (day.hourly[4].weatherDesc[0]?.value || '') : ''
          let dateStr = ''
          if (day.date) {
            const parts = day.date.split('-')
            if (parts.length === 3) dateStr = `${parseInt(parts[1])}/${parseInt(parts[2])}`
          }
          const matched = Object.keys(weatherChinese).filter(k => desc.includes(k))
          let chineseDesc = ''
          if (matched.length >= 2) {
            chineseDesc = weatherChinese[matched[0]] + '转' + weatherChinese[matched[matched.length - 1]]
          } else if (matched.length === 1) {
            chineseDesc = weatherChinese[matched[0]]
          }
          const iconKey = matched.length > 0 ? matched[0] : ''
          this.weatherDays.push({
            label: dateStr ? `${labels[i]} ${dateStr}` : labels[i],
            icon: iconKey ? weatherIcons[iconKey] : '🌤️',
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
