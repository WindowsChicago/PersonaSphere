<template>
  <div class="page-container">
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
          <button class="btn btn-primary btn-sm" @click="handleSearch"><span v-html="$icons.search"></span> 搜索</button>
          <button class="btn btn-secondary btn-sm" @click="handleReset"><span v-html="$icons.refresh"></span> 重置</button>
        </div>

        <div v-if="selectedCount > 0" style="background:#e8f0fe;padding:8px 12px;margin-bottom:12px;display:flex;align-items:center;gap:10px;font-size:13px;">
          <span>已选 <b>{{ selectedCount }}</b> 个</span>
          <button class="btn btn-success btn-sm" @click="batchRestore"><span v-html="$icons.restore"></span> 批量还原</button>
          <button class="btn btn-danger btn-sm" @click="batchHardDelete"><span v-html="$icons.trash"></span> 批量删除</button>
          <button class="btn btn-secondary btn-sm" @click="selectedIds.clear();selectedIds=new Set()">取消选择</button>
        </div>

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
                  黑名单为空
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
                  <div class="btn-group">
                    <button class="btn btn-primary btn-sm" @click="viewDetail(ct.ctId)"><span v-html="$icons.detail"></span> 详情</button>
                    <button class="btn btn-success btn-sm" @click="restoreContact(ct.ctId)"><span v-html="$icons.restore"></span> 还原</button>
                    <button class="btn btn-danger btn-sm" @click="hardDelete(ct.ctId)"><span v-html="$icons.trash"></span> 删除</button>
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
</template>

<script>
import api from '../api'

export default {
  name: 'BlackCtList',
  data() {
    return {
      userId: '',
      contactList: [],
      currentPage: 1,
      pageSize: 6, // 每页显示条数
      totalPage: 0,
      searchKeyword: '',
      genderFilter: '',
      isSearching: false,
      sortField: 'ctId',
      sortAsc: true,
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
    selectedCount() { return this.selectedIds.size },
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
    },
    toggleSelect(ctId) {
      if (this.selectedIds.has(ctId)) this.selectedIds.delete(ctId)
      else this.selectedIds.add(ctId)
      this.selectedIds = new Set(this.selectedIds)
    },
    toggleSelectAll(e) {
      if (e.target.checked) this.filteredList.forEach(ct => this.selectedIds.add(ct.ctId))
      else this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
    },
    async hardDelete(ctId) {
      if (!confirm('永久删除后不可恢复，确定吗？')) return
      if (!confirm('再次确认：此操作不可撤销！')) return
      try {
        const res = await api.hardDeleteContact(ctId)
        alert(res.code === 200 ? '已永久删除' : (res.message || '失败'))
        this.loadBlackList()
      } catch (e) { alert('操作失败') }
    },
    async batchHardDelete() {
      if (this.selectedIds.size === 0) return
      if (!confirm(`永久删除 ${this.selectedIds.size} 个联系人？此操作不可恢复！`)) return
      if (!confirm('再次确认：批量永久删除不可撤销！')) return
      try {
        const res = await api.batchHardDelete([...this.selectedIds])
        if (res.code === 200) {
          alert(res.message)
          this.selectedIds.clear()
          this.loadBlackList()
        } else { alert(res.message || '操作失败') }
      } catch (e) { alert('操作失败') }
    },
    async batchRestore() {
      if (this.selectedIds.size === 0) return
      if (!confirm(`确定批量还原 ${this.selectedIds.size} 个联系人吗？`)) return
      try {
        const res = await api.batchRestore([...this.selectedIds])
        if (res.code === 200) {
          alert(res.message)
          this.selectedIds.clear()
          this.loadBlackList()
        } else { alert(res.message || '操作失败') }
      } catch (e) { alert('操作失败') }
    }
  }
}
</script>

<style scoped>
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
</style>
