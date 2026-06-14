<template>
  <div>
    <NavBar />
    <div class="page-container">
      <h2 class="page-title">📋 联系人事项提醒</h2>

      <div class="card">
        <!-- 操作栏 -->
        <div class="search-bar">
          <input
            v-model="searchKeyword"
            class="form-input"
            placeholder="搜索事项内容..."
            @keyup.enter="filterMatters"
          />
          <select v-model="statusFilter" class="form-select" @change="loadMatters">
            <option :value="0">待完成</option>
            <option :value="1">已取消</option>
            <option :value="2">已完成</option>
            <option :value="-1">全部状态</option>
          </select>
          <button class="btn btn-primary btn-sm" @click="toggleSortOrder">
            🕐 {{ sortAsc ? '升序 ↑' : '降序 ↓' }}
          </button>
          <div style="flex:1;"></div>
          <button class="btn btn-success btn-sm" @click="$router.push('/AddMatter')">➕ 添加事项</button>
        </div>

        <!-- 事项表格 -->
        <div class="table-container">
          <table>
            <thead>
              <tr>
                <th>事项ID</th>
                <th>联系人</th>
                <th>事项时间</th>
                <th>事项内容</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="filteredList.length === 0">
                <td colspan="6" style="text-align:center;padding:40px;color:#999;">
                  暂无事项数据
                </td>
              </tr>
              <tr v-for="item in filteredList" :key="item.matterId">
                <td>{{ item.matterId }}</td>
                <td>{{ item.ctName }}</td>
                <td>{{ item.matterTime }}</td>
                <td>{{ item.matter }}</td>
                <td>
                  <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                  <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                  <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
                </td>
                <td>
                  <div class="btn-group">
                    <button
                      v-if="item.matterDelete === 0"
                      class="btn btn-success btn-sm"
                      @click="completeMatter(item.matterId)"
                    >✅ 完成</button>
                    <button
                      v-if="item.matterDelete === 0"
                      class="btn btn-danger btn-sm"
                      @click="cancelMatter(item.matterId)"
                    >❌ 取消</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import NavBar from '../components/NavBar.vue'

export default {
  name: 'Matter',
  components: { NavBar },
  data() {
    return {
      userId: '',
      ctId: '',
      matterList: [],
      searchKeyword: '',
      statusFilter: 0,
      sortAsc: true
    }
  },
  computed: {
    filteredList() {
      let list = [...this.matterList]
      // 搜索过滤
      if (this.searchKeyword.trim()) {
        const kw = this.searchKeyword.trim().toLowerCase()
        list = list.filter(item =>
          item.matter.toLowerCase().includes(kw) ||
          item.ctName.toLowerCase().includes(kw)
        )
      }
      // 排序
      list.sort((a, b) => {
        const cmp = a.matterTime.localeCompare(b.matterTime)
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
    this.ctId = this.$route.query.ctId || ''
    this.loadMatters()
  },
  methods: {
    async loadMatters() {
      try {
        let res
        if (this.statusFilter === -1) {
          // 加载全部状态，分三次请求
          this.matterList = []
          const statuses = [0, 1, 2]
          for (const s of statuses) {
            const r = this.ctId
              ? await api.getMattersByContact(this.ctId, s)
              : await api.getMattersByUser(this.userId, s)
            if (r.code === 200) {
              this.matterList.push(...(r.data || []))
            }
          }
        } else {
          res = this.ctId
            ? await api.getMattersByContact(this.ctId, this.statusFilter)
            : await api.getMattersByUser(this.userId, this.statusFilter)
          if (res.code === 200) {
            this.matterList = res.data || []
          }
        }
      } catch (e) {
        console.error('加载事项失败:', e)
      }
    },
    filterMatters() {
      // 搜索过滤在computed中处理
    },
    toggleSortOrder() {
      this.sortAsc = !this.sortAsc
    },
    async cancelMatter(matterId) {
      if (!confirm('确定要取消此事项吗？')) return
      try {
        const res = await api.cancelMatter(matterId)
        if (res.code === 200) {
          alert('事项已取消')
          this.loadMatters()
        } else {
          alert(res.message || '操作失败')
        }
      } catch (e) {
        alert('操作失败')
      }
    },
    async completeMatter(matterId) {
      if (!confirm('确定要将此事项标记为已完成吗？')) return
      try {
        const res = await api.completeMatter(matterId)
        if (res.code === 200) {
          alert('事项已完成')
          this.loadMatters()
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
