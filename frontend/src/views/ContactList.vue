<template>
  <div>
    <NavBar />
    <div class="page-container">
      <!-- 天气信息 -->
      <div class="weather-card">
        <span style="font-size:18px;">🌤️</span>
        <div v-for="(day, idx) in weatherDays" :key="idx" class="weather-day">
          <div style="font-size:13px;">{{ day.label }}</div>
          <div class="weather-icon">{{ day.icon }}</div>
          <div class="weather-temp">{{ day.temp }}</div>
        </div>
        <span style="margin-left:auto;font-size:12px;opacity:0.8;">近三天天气</span>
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
                  <img class="avatar avatar-sm" :src="getAvatarUrl(ct.ctId)" alt="头像" />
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
      weatherDays: []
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
    this.loadWeather()
    this.loadContacts()
  },
  methods: {
    getAvatarUrl(ctId) {
      return `/uploads/ct_${ctId}_default.png`
    },
    loadWeather() {
      // 模拟天气数据（实际可接入天气API）
      const today = new Date()
      const icons = ['☀️', '⛅', '🌧️', '🌤️', '⛅']
      const temps = ['28°/22°', '26°/20°', '24°/18°', '30°/24°', '27°/21°']
      this.weatherDays = []
      for (let i = 0; i < 3; i++) {
        const d = new Date(today)
        d.setDate(d.getDate() + i)
        const labels = ['今天', '明天', '后天']
        this.weatherDays.push({
          label: labels[i],
          icon: icons[i % icons.length],
          temp: temps[i % temps.length]
        })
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
