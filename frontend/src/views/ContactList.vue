<template>
  <div>
    <NavBar />
    <div class="page-container">
      <!-- 天气信息 -->
      <div class="weather-card">
        <div v-if="weatherLoading" style="font-size:13px;opacity:0.8;width:100%;text-align:center;">⏳ 获取天气中...</div>
        <div v-else-if="weatherError" style="font-size:13px;opacity:0.8;width:100%;text-align:center;">{{ weatherError }}</div>
        <template v-else>
          <div style="font-size:13px;font-weight:600;opacity:0.9;width:100%;text-align:center;margin-bottom:6px;">📍 {{ weatherCityName || '当前位置' }}</div>
          <div v-for="(day, idx) in weatherDays" :key="idx" class="weather-day">
            <div style="font-size:13px;">{{ day.label }}</div>
            <div class="weather-icon">{{ day.icon }}</div>
            <div class="weather-temp">{{ day.temp }}</div>
            <div style="font-size:10px;opacity:0.8;">{{ day.desc }}</div>
          </div>
        </template>
      </div>

      <!-- 操作栏 -->
      <div class="card">
        <div class="search-bar">
          <input
            v-model="searchKeyword"
            class="form-input"
            placeholder="搜索姓名或电话..."
            @keyup.enter="handleSearch"
          />
          <select v-model="genderFilter" class="form-select" @change="handleSearch">
            <option value="">全部性别</option>
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
          <button class="btn btn-primary btn-sm" @click="toggleSort">🔄 排序</button>
          <button class="btn btn-primary btn-sm" @click="handleSearch">🔍 搜索</button>
          <button class="btn btn-secondary btn-sm" @click="handleReset">🔄 重置</button>
          <div style="flex:1;"></div>
          <button class="btn btn-success btn-sm" @click="$router.push('/AddNewCt')">➕ 添加联系人</button>
          <button class="btn btn-warning btn-sm" @click="$router.push('/Matter')">📋 事项提醒</button>
        </div>

        <!-- 联系人表格 -->
        <div class="table-container">
          <table>
            <thead>
              <tr>
                <th>头像</th>
                <th>姓名</th>
                <th>性别</th>
                <th>电话</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="contactList.length === 0">
                <td colspan="5" style="text-align:center;padding:40px;color:#999;">
                  暂无联系人数据
                </td>
              </tr>
              <tr v-for="ct in filteredList" :key="ct.ctId">
                <td>
                  <img class="avatar avatar-sm" :src="getAvatarUrl(ct)" alt="头像" @error="e => e.target.src = defaultAvatar" />
                </td>
                <td>{{ ct.ctName }}</td>
                <td>
                  <span :class="ct.ctMf === '男' ? 'badge badge-male' : 'badge badge-female'">
                    {{ ct.ctMf }}
                  </span>
                </td>
                <td>{{ ct.ctPhone }}</td>
                <td>
                  <div class="btn-group">
                    <button class="btn btn-primary btn-sm" @click="viewDetail(ct.ctId)">📄 详情</button>
                    <button class="btn btn-warning btn-sm" @click="goMatter(ct.ctId)">📋 事项</button>
                    <button class="btn btn-danger btn-sm" @click="blockContact(ct.ctId)">🚫 屏蔽</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页 -->
        <div class="pagination" v-if="totalPage > 1">
          <button :disabled="currentPage <= 1" @click="changePage(currentPage - 1)">上一页</button>
          <button
            v-for="p in pageNumbers"
            :key="p"
            :class="{ active: p === currentPage }"
            @click="changePage(p)"
          >{{ p }}</button>
          <button :disabled="currentPage >= totalPage" @click="changePage(currentPage + 1)">下一页</button>
          <span class="page-info">{{ currentPage }} / {{ totalPage }} 页</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import NavBar from '../components/NavBar.vue'

export default {
  name: 'ContactList',
  components: { NavBar },
  data() {
    return {
      userId: '',
      contactList: [],
      currentPage: 1,
      pageSize: 6,
      totalPage: 0,
      searchKeyword: '',
      genderFilter: '',
      isSearching: false,
      sortField: 'ctId',
      sortAsc: true,
      weatherCity: 'Beijing',
      weatherLat: 39.9,
      weatherLon: 116.4,
      weatherCityName: '',
      weatherDays: [],
      weatherLoading: true,
      weatherError: ''
    }
  },
  computed: {
    pageNumbers() {
      const pages = []
      const maxShow = 5
      let start = Math.max(1, this.currentPage - Math.floor(maxShow / 2))
      let end = Math.min(this.totalPage, start + maxShow - 1)
      if (end - start < maxShow - 1) {
        start = Math.max(1, end - maxShow + 1)
      }
      for (let i = start; i <= end; i++) {
        pages.push(i)
      }
      return pages
    },
    filteredList() {
      let list = this.genderFilter
        ? this.contactList.filter(ct => ct.ctMf === this.genderFilter)
        : [...this.contactList]
      // 排序
      list.sort((a, b) => {
        let valA = (a[this.sortField] || '').toString()
        let valB = (b[this.sortField] || '').toString()
        const cmp = valA.localeCompare(valB, 'zh-CN')
        return this.sortAsc ? cmp : -cmp
      })
      return list
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    this.initWeather()
    this.loadContacts()
  },
  methods: {
    /** 自动检测城市，然后加载天气 */
    async initWeather() {
      // 先尝试从 sessionStorage 读取缓存的定位
      const cachedLat = sessionStorage.getItem('weatherLat')
      if (cachedLat) {
        this.weatherLat = parseFloat(cachedLat)
        this.weatherLon = parseFloat(sessionStorage.getItem('weatherLon'))
        this.weatherCityName = sessionStorage.getItem('weatherCityName') || ''
        this.loadWeather()
        return
      }
      // 方式1：浏览器GPS高精度定位
      try {
        const pos = await this.getBrowserLocation()
        if (pos) {
          this.weatherLat = pos.lat
          this.weatherLon = pos.lon
          sessionStorage.setItem('weatherLat', pos.lat)
          sessionStorage.setItem('weatherLon', pos.lon)
          // 逆地理编码获取真实地址名
          await this.fetchLocationName()
          this.loadWeather()
          return
        }
      } catch (e) {
        console.log('GPS定位失败，尝试IP定位')
      }
      // 方式2：IP定位兜底
      try {
        const resp = await fetch('https://ipapi.co/json/')
        const geo = await resp.json()
        if (geo.latitude && geo.longitude) {
          this.weatherLat = geo.latitude
          this.weatherLon = geo.longitude
          sessionStorage.setItem('weatherLat', geo.latitude)
          sessionStorage.setItem('weatherLon', geo.longitude)
        }
      } catch (e) {
        console.log('IP定位失败，使用默认位置')
      }
      await this.fetchLocationName()
      this.loadWeather()
    },
    /** 浏览器 GPS 定位（精度最高） */
    getBrowserLocation() {
      return new Promise((resolve, reject) => {
        if (!navigator.geolocation) {
          reject(new Error('浏览器不支持GPS'))
          return
        }
        navigator.geolocation.getCurrentPosition(
          (pos) => resolve({ lat: pos.coords.latitude, lon: pos.coords.longitude }),
          (err) => reject(err),
          { enableHighAccuracy: true, timeout: 8000, maximumAge: 300000 }
        )
      })
    },
    /** 根据经纬度获取实际地名（逆地理编码） */
    async fetchLocationName() {
      try {
        const res = await api.getLocationName(this.weatherLat, this.weatherLon)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.name) {
          this.weatherCityName = data.name
          sessionStorage.setItem('weatherCityName', data.name)
        }
      } catch (e) {
        console.log('获取地名失败')
      }
    },
    getAvatarUrl(ct) {
      if (ct.picName) {
        return `/uploads/${ct.picName}`
      }
      return this.defaultAvatar || ''
    },
    async loadWeather() {
      this.weatherLoading = true
      this.weatherError = ''
      this.weatherDays = []
      try {
        const res = await api.getWeather(this.weatherLat, this.weatherLon)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)

        if (data.error) {
          this.weatherError = data.error
          return
        }

        const weatherArr = data.weather || []
        const weatherIcons = {
          'Sunny': '☀️', 'Clear': '☀️',
          'Partly cloudy': '⛅', 'Cloudy': '☁️',
          'Overcast': '☁️', 'Mist': '🌫️', 'Fog': '🌫️',
          'Light rain': '🌧️', 'Moderate rain': '🌧️', 'Heavy rain': '🌧️',
          'Light snow': '🌨️', 'Moderate snow': '🌨️',
          'Thunder': '⛈️'
        }
        const weatherChinese = {
          'Sunny': '晴', 'Clear': '晴',
          'Partly cloudy': '多云', 'Cloudy': '阴',
          'Overcast': '阴', 'Mist': '雾', 'Fog': '雾',
          'Light rain': '小雨', 'Moderate rain': '中雨', 'Heavy rain': '大雨',
          'Light snow': '小雪', 'Moderate snow': '中雪',
          'Thunder': '雷暴'
        }
        const labels = ['今天', '明天', '后天']

        for (let i = 0; i < Math.min(weatherArr.length, 3); i++) {
          const day = weatherArr[i]
          const desc = day.hourly && day.hourly[4]
            ? (day.hourly[4].weatherDesc[0]?.value || '')
            : ''
          // 格式化日期：2026-06-15 → 6月15日
          let dateStr = ''
          if (day.date) {
            const parts = day.date.split('-')
            if (parts.length === 3) {
              dateStr = `${parseInt(parts[1])}/${parseInt(parts[2])}`
            }
          }
          // 匹配天气描述（支持多云转晴等组合），转为中文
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
    },
    async loadContacts() {
      try {
        let res
        if (this.isSearching && this.searchKeyword.trim()) {
          res = await api.searchContact(this.userId, this.searchKeyword.trim(), this.currentPage, this.pageSize, 0)
        } else {
          res = await api.getContactList(this.userId, this.currentPage, this.pageSize, 0)
        }
        if (res.code === 200) {
          this.contactList = res.data.list || []
          this.totalPage = res.data.totalPage || 0
        }
      } catch (e) {
        console.error('加载联系人失败:', e)
      }
    },
    handleSearch() {
      this.currentPage = 1
      this.isSearching = !!this.searchKeyword.trim()
      this.loadContacts()
    },
    handleReset() {
      this.searchKeyword = ''
      this.genderFilter = ''
      this.isSearching = false
      this.sortField = 'ctId'
      this.sortAsc = true
      this.currentPage = 1
      this.loadContacts()
    },
    toggleSort() {
      this.sortAsc = !this.sortAsc
      if (this.sortAsc) {
        // 升序时按ID排
        this.sortField = 'ctId'
      }
    },
    changePage(page) {
      if (page < 1 || page > this.totalPage) return
      this.currentPage = page
      this.loadContacts()
    },
    viewDetail(ctId) {
      this.$router.push({ path: '/DetailCt', query: { ctId } })
    },
    goMatter(ctId) {
      this.$router.push({ path: '/Matter', query: { ctId } })
    },
    async blockContact(ctId) {
      if (!confirm('确定要将此联系人加入黑名单吗？')) return
      try {
        const res = await api.blockContact(ctId)
        if (res.code === 200) {
          alert('已加入黑名单')
          this.loadContacts()
        } else {
          alert(res.message || '操作失败')
        }
      } catch (e) {
        alert('操作失败')
      }
    }
  }
}
</script>
