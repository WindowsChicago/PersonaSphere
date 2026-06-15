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

      <!-- 操作栏 -->
      <div class="card">
        <div class="search-bar">
          <!-- 第1行：搜索框 + 搜索/重置按钮 -->
          <div class="search-row">
            <input
              v-model="searchKeyword"
              class="form-input search-input"
              placeholder="搜索姓名或电话..."
              @keyup.enter="handleSearch"
            />
            <button class="btn btn-primary btn-sm" @click="handleSearch"><span v-html="$icons.search"></span> 搜索</button>
            <button class="btn btn-secondary btn-sm" @click="handleReset"><span v-html="$icons.refresh"></span> 重置</button>
          </div>
          <!-- 第2行：性别筛选 + 排序 + 添加/事项按钮 -->
          <div class="action-row">
            <select v-model="genderFilter" class="form-select action-select" @change="handleSearch">
              <option value="">全部性别</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
            <div class="action-spacer"></div>
            <button class="btn btn-success btn-sm" @click="$router.push('/AddNewCt')"><span v-html="$icons.add"></span> 添加</button>
            <button class="btn btn-warning btn-sm" @click="$router.push('/Matter')"><span v-html="$icons.list"></span> 事项</button>
          </div>
        </div>

        <!-- 批量操作栏 -->
        <div v-if="selectedCount > 0" style="background:#e8f0fe;padding:8px 12px;margin-bottom:12px;display:flex;align-items:center;gap:10px;font-size:13px;">
          <span>已选 <b>{{ selectedCount }}</b> 个</span>
          <button class="btn btn-danger btn-sm" @click="batchBlock"><span v-html="$icons.block"></span> 批量屏蔽</button>
          <button class="btn btn-secondary btn-sm" @click="selectedIds.clear();selectedIds=new Set()">取消选择</button>
        </div>

        <!-- 联系人表格 -->
        <div class="table-container">
          <table>
            <thead>
              <tr>
                <th><input type="checkbox" @change="toggleSelectAll" :checked="allSelected" /></th>
                <th>头像</th>
                <th class="sortable" @click="sortBy('ctName')">姓名<span class="sort-arrow">{{ sortIndicator('ctName') }}</span></th>
                <th class="sortable" @click="sortBy('ctMf')">性别<span class="sort-arrow">{{ sortIndicator('ctMf') }}</span></th>
                <th class="sortable" @click="sortBy('ctPhone')">电话<span class="sort-arrow">{{ sortIndicator('ctPhone') }}</span></th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="contactList.length === 0">
                <td colspan="6" style="text-align:center;padding:40px;color:#999;">
                  暂无联系人数据
                </td>
              </tr>
              <tr v-for="ct in filteredList" :key="ct.ctId">
                <td><input type="checkbox" :checked="selectedIds.has(ct.ctId)" @change="toggleSelect(ct.ctId)" /></td>
                <td>
                  <img class="avatar avatar-sm" :src="getAvatarUrl(ct)" alt="头像" @error="e => e.target.src = defaultAvatar" />
                </td>
                <td>{{ ct.ctName }}</td>
                <td>
                  <span :class="ct.ctMf === '男' ? 'badge badge-male' : 'badge badge-female'">
                    {{ ct.ctMf }}
                  </span>
                </td>
                <td><a :href="'tel:' + ct.ctPhone" style="color:#1a73e8;text-decoration:none;">{{ ct.ctPhone }}</a></td>
                <td>
                  <div class="table-actions">
                    <button class="btn-icon-only" :class="{ 'fav-active': ct.ctFavorite }" :style="{ color: ct.ctFavorite ? '#fbbc04' : '#aaa' }" @click="toggleFavorite(ct)" :title="ct.ctFavorite ? '取消收藏' : '收藏'"><span v-html="ct.ctFavorite ? $icons.starFilled : $icons.star"></span></button>
                    <button class="btn btn-primary btn-sm table-btn" @click="viewDetail(ct.ctId)"><span v-html="$icons.detail"></span><span class="btn-text">详情</span></button>
                    <button class="btn btn-warning btn-sm table-btn" @click="goMatter(ct.ctId)"><span v-html="$icons.list"></span><span class="btn-text">事项</span></button>
                    <button class="btn btn-danger btn-sm table-btn" @click="blockContact(ct.ctId)"><span v-html="$icons.block"></span><span class="btn-text">屏蔽</span></button>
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
</template>

<script>
import api from '../api'

export default {
  name: 'ContactList',
  data() {
    return {
      userId: '',
      contactList: [],
      currentPage: 1,
      pageSize: 6, // 每页显示条数，与后端 page.size 配置保持一致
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
      weatherError: '',
      statsCards: [],
      selectedIds: new Set()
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
    allSelected() {
      return this.filteredList.length > 0 && this.filteredList.every(ct => this.selectedIds.has(ct.ctId))
    },
    selectedCount() {
      return this.selectedIds.size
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
    this.checkMatterReminders()
    this.loadStats()
  },
  methods: {
    /** 检查即将到期事项并发送浏览器通知 */
    /** 加载统计面板数据：联系人数、收藏数、待办数等 */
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
    async checkMatterReminders() {
      if (!('Notification' in window)) return
      if (Notification.permission === 'denied') return
      try {
        const res = await api.getUpcomingMatters(this.userId)
        if (res.code !== 200 || !res.data || res.data.length === 0) return
        // 只提醒1小时内到期的
        const urgent = res.data.filter(m => {
          const t = new Date(m.matterTime).getTime()
          const now = Date.now()
          return t > now && t - now < 3600000
        })
        if (urgent.length === 0) return
        // 请求通知权限
        if (Notification.permission !== 'granted') {
          const p = await Notification.requestPermission()
          if (p !== 'granted') return
        }
        const first = urgent[0]
        new Notification('事项提醒', {
          body: `${first.ctName}: ${first.matter}`,
          icon: '/favicon.ico',
          tag: 'matter-reminder'
        })
      } catch (e) { /* ignore */ }
    },
    /**
     * 初始化天气：优先使用缓存位置，否则GPS定位 → IP定位兜底
     * 定位完成后逆地理编码获取地名，再加载天气数据
     */
    async initWeather() {
      // 先尝试从 localStorage 读取缓存的定位（跨会话保留）
      const cachedLat = localStorage.getItem('weatherLat')
      if (cachedLat) {
        this.weatherLat = parseFloat(cachedLat)
        this.weatherLon = parseFloat(localStorage.getItem('weatherLon'))
        this.weatherCityName = localStorage.getItem('weatherCityName') || ''
        this.loadWeather()
        return
      }
      // 方式1：浏览器GPS高精度定位
      try {
        const pos = await this.getBrowserLocation()
        if (pos) {
          this.weatherLat = pos.lat
          this.weatherLon = pos.lon
          localStorage.setItem('weatherLat', pos.lat)
          localStorage.setItem('weatherLon', pos.lon)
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
          localStorage.setItem('weatherLat', geo.latitude)
          localStorage.setItem('weatherLon', geo.longitude)
        }
      } catch (e) {
        console.log('IP定位失败，使用默认位置')
      }
      await this.fetchLocationName()
      this.loadWeather()
    },
    /**
     * 浏览器原生GPS定位，精度最高（需用户授权）
     * @returns {Promise<{lat: number, lon: number}>}
     */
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
    /**
     * 调用 Nominatim API 根据经纬度反查实际地名
     * 结果缓存到 localStorage，跨会话保留
     */
    async fetchLocationName() {
      try {
        const res = await api.getLocationName(this.weatherLat, this.weatherLon)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        if (data.name) {
          this.weatherCityName = data.name
          localStorage.setItem('weatherCityName', data.name)
        }
      } catch (e) {
        console.log('获取地名失败')
      }
    },
    /** 手动刷新：清除缓存重新定位 */
    async refreshWeather() {
      localStorage.removeItem('weatherLat')
      localStorage.removeItem('weatherLon')
      localStorage.removeItem('weatherCityName')
      this.weatherCityName = ''
      await this.initWeather()
    },
    getAvatarUrl(ct) {
      if (ct.picName) {
        return `/uploads/${ct.picName}`
      }
      return this.defaultAvatar || ''
    },
    /**
     * 请求 wttr.in API 获取3天天气预报
     * 解析天气图标、中文描述、组合天气（如晴转多云）
     */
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
    sortBy(field) {
      if (this.sortField === field) {
        this.sortAsc = !this.sortAsc
      } else {
        this.sortField = field
        this.sortAsc = true
      }
    },
    sortIndicator(field) {
      if (this.sortField !== field) return ''
      return this.sortAsc ? '▲' : '▼'
    },
    changePage(page) {
      if (page < 1 || page > this.totalPage) return
      this.currentPage = page
      this.loadContacts()
    },
    /** 切换收藏状态，即时更新UI和后端 */
    async toggleFavorite(ct) {
      const action = ct.ctFavorite ? '0' : '1'
      try {
        const res = await api.toggleFavorite(ct.ctId, action)
        if (res.code === 200) {
          ct.ctFavorite = ct.ctFavorite ? 0 : 1
        }
      } catch (e) { console.error('收藏操作失败') }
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
    },
    /** 切换单个联系人选中状态（批量操作） */
    toggleSelect(ctId) {
      if (this.selectedIds.has(ctId)) this.selectedIds.delete(ctId)
      else this.selectedIds.add(ctId)
      this.selectedIds = new Set(this.selectedIds) // 触发响应式
    },
    toggleSelectAll(e) {
      if (e.target.checked) {
        this.filteredList.forEach(ct => this.selectedIds.add(ct.ctId))
      } else {
        this.selectedIds.clear()
      }
      this.selectedIds = new Set(this.selectedIds)
    },
    async batchBlock() {
      if (this.selectedIds.size === 0) return
      if (!confirm(`确定批量屏蔽 ${this.selectedIds.size} 个联系人吗？`)) return
      try {
        const res = await api.batchBlock([...this.selectedIds])
        if (res.code === 200) {
          alert(res.message)
          this.selectedIds.clear()
          this.loadContacts()
        } else { alert(res.message || '操作失败') }
      } catch (e) { alert('操作失败') }
    }
  }
}
</script>

<style scoped>
/* ============================================
   联系人列表 — 手机竖屏优化
   ============================================ */

/* --- 仪表盘行：桌面端天气与统计并排 --- */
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

/* --- 搜索栏双行布局（桌面端单行，移动端堆叠） --- */
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-row {
  display: flex;
  gap: 8px;
  align-items: center;
  flex: 1;
  min-width: 0;
}

.search-row .search-input {
  flex: 1;
  min-width: 0;
}

/* 统一搜索栏控件高度（与 btn-sm 32px 对齐） */
.search-row .form-input,
.action-row .form-select {
  padding-top: 6px;
  padding-bottom: 6px;
  font-size: 13px;
}

.action-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

.action-row .action-select {
  width: 110px;
  flex-shrink: 0;
}

.action-spacer {
  flex: 1;
}

/* 表格标题排序 */
.sortable {
  cursor: pointer;
  user-select: none;
  transition: color 0.12s;
}
.sortable:hover {
  color: #1a73e8;
}
.sort-arrow {
  font-size: 10px;
  margin-left: 3px;
  color: #1a73e8;
}

/* --- 表格操作按钮 --- */
.table-actions {
  display: flex;
  gap: 4px;
  align-items: center;
  flex-wrap: nowrap;
}

/* 收藏星标：始终纯图标 */
.btn-icon-only {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  cursor: pointer;
  border-radius: 0;
  transition: background 0.15s ease, color 0.15s ease;
  color: #aaa;
  flex-shrink: 0;
}

.btn-icon-only:hover {
  background: #f0f0f0;
}

.btn-icon-only.fav-active {
  color: #fbbc04;
}

/* 操作按钮：桌面端继承全局 btn 样式（蓝/黄/红），手机端变为纯图标 */
.table-btn {
  gap: 3px;
}

.table-btn .btn-text {
  font-size: 12px;
}

/* ============================================
   响应式
   ============================================ */

/* 手机竖屏：搜索栏改为双行堆叠 */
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

  .search-bar {
    flex-direction: column;
    gap: 8px;
    align-items: stretch;
  }

  .search-row,
  .action-row {
    flex-wrap: nowrap;
    width: 100%;
  }

  .search-row .search-input {
    width: auto;
    flex: 1;
    min-width: 0;
  }

  .action-row .action-select {
    width: 100px;
  }

  .btn-icon-only {
    width: 30px;
    height: 30px;
  }

  /* 手机端：操作按钮隐藏文字，变为纯图标 */
  .table-btn {
    width: 30px;
    height: 30px;
    min-height: 30px;
    padding: 0;
    justify-content: center;
    color: #666;
    background: transparent;
  }

  .table-btn .btn-text {
    display: none;
  }

  .table-actions {
    gap: 1px;
  }
}

/* 超小屏：更紧凑 */
@media (max-width: 480px) {
  .search-row {
    gap: 6px;
  }

  .action-row {
    gap: 6px;
  }

  .action-row .action-select {
    width: 88px;
  }

  .btn-icon-only {
    width: 28px;
    height: 28px;
  }

  .table-btn {
    width: 28px;
    height: 28px;
    min-height: 28px;
  }

  .search-row .btn-sm,
  .action-row .btn-sm {
    padding: 4px 10px;
    font-size: 11px;
    min-height: 28px;
    white-space: nowrap;
  }
}
</style>
