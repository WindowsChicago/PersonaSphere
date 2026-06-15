<template>
  <div>
    <NavBar />
    <div class="page-container">
      <h2 class="page-title">🚫 黑名单列表</h2>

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
        </div>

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
                  黑名单为空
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
                    <button class="btn btn-success btn-sm" @click="restoreContact(ct.ctId)">🔄 还原</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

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
  name: 'BlackCtList',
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
      sortAsc: true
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
    this.loadBlackList()
  },
  methods: {
    getAvatarUrl(ct) {
      if (ct.picName) {
        return `/uploads/${ct.picName}`
      }
      return this.defaultAvatar || ''
    },
    async loadBlackList() {
      try {
        let res
        if (this.isSearching && this.searchKeyword.trim()) {
          res = await api.searchContact(this.userId, this.searchKeyword.trim(), this.currentPage, this.pageSize, 1)
        } else {
          res = await api.getContactList(this.userId, this.currentPage, this.pageSize, 1)
        }
        if (res.code === 200) {
          this.contactList = res.data.list || []
          this.totalPage = res.data.totalPage || 0
        }
      } catch (e) {
        console.error('加载黑名单失败:', e)
      }
    },
    handleSearch() {
      this.currentPage = 1
      this.isSearching = !!this.searchKeyword.trim()
      this.loadBlackList()
    },
    handleReset() {
      this.searchKeyword = ''
      this.genderFilter = ''
      this.isSearching = false
      this.sortField = 'ctId'
      this.sortAsc = true
      this.currentPage = 1
      this.loadBlackList()
    },
    toggleSort() {
      this.sortAsc = !this.sortAsc
      if (this.sortAsc) {
        this.sortField = 'ctId'
      }
    },
    changePage(page) {
      if (page < 1 || page > this.totalPage) return
      this.currentPage = page
      this.loadBlackList()
    },
    viewDetail(ctId) {
      this.$router.push({ path: '/DetailCt', query: { ctId, ctDelete: 1 } })
    },
    async restoreContact(ctId) {
      if (!confirm('确定要还原此联系人吗？')) return
      try {
        const res = await api.restoreContact(ctId)
        if (res.code === 200) {
          alert('已还原联系人')
          this.loadBlackList()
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
