<template>
  <div class="page-container">
      <!-- 操作栏 -->
      <div class="card">
        <div class="search-bar">
          <div class="metro-search">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              ref="searchInput"
              v-model="searchKeyword"
              class="form-input metro-search-input"
              :placeholder="searchPlaceholder"
              data-full-placeholder="搜索姓名或电话..."
              @input="onSearchInput"
            />
            <button v-if="searchKeyword" class="search-clear" @click="searchKeyword='';genderFilter='';currentPage=1">✕</button>
          </div>
          <select v-model="genderFilter" class="form-select" @change="onSearchInput">
            <option value="">全部</option>
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
          <button class="btn btn-success btn-sm" @click="$router.push('/AddNewCt')"><span v-html="$icons.add"></span> <span class="btn-text">添加</span></button>
          <button class="btn btn-warning btn-sm" @click="$router.push('/Matter')"><span v-html="$icons.list"></span> <span class="btn-text">事项</span></button>
          <button class="btn btn-danger btn-sm" @click="$router.push('/BlackCtList')"><span v-html="$icons.block"></span> <span class="btn-text">黑名单</span></button>
        </div>

        <!-- 批量操作栏 -->
        <Transition name="batch-slide">
          <div v-if="selectedCount > 0" class="batch-bar">
            <span>已选 <b>{{ selectedCount }}</b> 个</span>
            <button v-if="canBatchFavorite" class="btn btn-warning btn-sm" @click="batchFavorite(true)"><span v-html="$icons.starFilled"></span> 批量收藏</button>
            <button v-if="canBatchUnfavorite" class="btn btn-secondary btn-sm" @click="batchFavorite(false)"><span v-html="$icons.star"></span> 取消收藏</button>
            <button class="btn btn-danger btn-sm" @click="batchBlock"><span v-html="$icons.block"></span> 批量屏蔽</button>
            <button class="btn btn-secondary btn-sm" @click="selectedIds.clear();selectedIds=new Set()">取消选择</button>
          </div>
        </Transition>

        <!-- 联系人表格 -->
        <div class="table-container">
          <table :class="{ 'multi-select-active': multiSelectMode }">
            <thead>
              <tr>
                <th class="col-checkbox"><input type="checkbox" @change="toggleSelectAll" :checked="allSelected" /></th>
                <th style="text-align:center;">收藏</th>
                <th>头像</th>
                <th class="sortable" @click="sortBy('ctName')">姓名<span class="sort-arrow">{{ sortIndicator('ctName') }}</span></th>
                <th class="sortable" @click="sortBy('ctMf')">性别<span class="sort-arrow">{{ sortIndicator('ctMf') }}</span></th>
                <th class="sortable" @click="sortBy('ctPhone')">电话<span class="sort-arrow">{{ sortIndicator('ctPhone') }}</span></th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="contactList.length === 0">
                <td colspan="7" style="text-align:center;padding:40px;color:#999;">
                  暂无联系人数据
                </td>
              </tr>
              <tr v-for="ct in filteredList" :key="ct.ctId" class="clickable-row"
                @click="onRowClick(ct.ctId)"
                @mousedown="startLongPress(ct.ctId)"
                @mouseup="cancelLongPress"
                @mouseleave="cancelLongPress"
                @touchstart="startLongPress(ct.ctId)"
                @touchend="cancelLongPress"
                @touchmove="cancelLongPress">
                <td class="col-checkbox" @click.stop><input type="checkbox" :checked="selectedIds.has(ct.ctId)" @change="toggleSelect(ct.ctId)" /></td>
                <td @click.stop style="text-align:center;">
                  <button class="btn-icon-only" :class="{ 'fav-active': ct.ctFavorite }" :style="{ color: ct.ctFavorite ? '#fbbc04' : '#aaa' }" @click="toggleFavorite(ct)" :title="ct.ctFavorite ? '取消收藏' : '收藏'"><span v-html="ct.ctFavorite ? $icons.starFilled : $icons.star"></span></button>
                </td>
                <td>
                  <img class="avatar avatar-sm" :src="getAvatarUrl(ct)" alt="头像" @error="e => e.target.src = $contactAvatar(ct.ctName)" />
                </td>
                <td>{{ ct.ctName }}</td>
                <td>
                  <span :class="ct.ctMf === '男' ? 'badge badge-male' : 'badge badge-female'">
                    {{ ct.ctMf }}
                  </span>
                </td>
                <td @click.stop><a :href="'tel:' + ct.ctPhone" style="color:#1a73e8;text-decoration:none;">{{ ct.ctPhone }}</a></td>
                <td @click.stop>
                  <div class="table-actions">
                    <button class="btn btn-primary btn-sm table-btn btn-detail" @click="viewDetail(ct.ctId)"><span v-html="$icons.detail"></span><span class="btn-text">详情</span></button>
                    <button class="btn btn-warning btn-sm table-btn" @click="goMatter(ct.ctId)"><span v-html="$icons.list"></span><span class="btn-text">事项</span></button>
                    <button class="btn btn-danger btn-sm table-btn" @click="blockContact(ct.ctId)"><span v-html="$icons.block"></span><span class="btn-text">屏蔽</span></button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页 -->
        <div class="pagination" v-if="totalCount > 0">
          <span class="pagination-info">共 {{ totalCount }} 条</span>
          <div class="pagination-controls">
            <select v-model="pageSize" class="pagination-select" @change="onPageSizeChange">
              <option :value="10">10条/页</option>
              <option :value="20">20条/页</option>
              <option :value="50">50条/页</option>
            </select>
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
import { toast } from '../utils/toast'

export default {
  name: 'ContactList',
  data() {
    return {
      userId: '',
      contactList: [],
      currentPage: 1,
      pageSize: 10, // 每页显示条数
      totalPage: 0,
      totalCount: 0,
      searchKeyword: '',
      searchPlaceholder: '搜索姓名或电话...',
      genderFilter: '',
      sortAsc: true,
      selectedIds: new Set(),
      searchTimer: null,
      isMobile: window.innerWidth < 768,
      multiSelectMode: false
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
    /** 选中项中是否有未收藏的（决定是否显示"批量收藏"按钮） */
    canBatchFavorite() {
      return [...this.selectedIds].some(id => {
        const ct = this.contactList.find(c => c.ctId === id)
        return ct && !ct.ctFavorite
      })
    },
    /** 选中项中是否有已收藏的（决定是否显示"取消收藏"按钮） */
    canBatchUnfavorite() {
      return [...this.selectedIds].some(id => {
        const ct = this.contactList.find(c => c.ctId === id)
        return ct && ct.ctFavorite
      })
    },
    filteredList() {
      let list = [...this.contactList]
      // 性别筛选
      if (this.genderFilter) {
        list = list.filter(ct => ct.ctMf === this.genderFilter)
      }
      // 关键词搜索（本地过滤）
      if (this.searchKeyword.trim()) {
        const kw = this.searchKeyword.trim().toLowerCase()
        list = list.filter(ct =>
          ct.ctName.toLowerCase().includes(kw) ||
          ct.ctPhone.toLowerCase().includes(kw)
        )
      }
      list.sort((a, b) => {
        // 先按收藏状态排序：收藏(1)在前，普通(0)在后
        const favA = a.ctFavorite || 0
        const favB = b.ctFavorite || 0
        if (favA !== favB) return favB - favA
        // 收藏状态相同时，按指定字段排序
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
    this.loadContacts()
    window.addEventListener('resize', this.handleResize)
  },
  mounted() {
    this.updateSearchPlaceholder()
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this._onPopState) {
      window.removeEventListener('popstate', this._onPopState)
    }
  },
  methods: {
    getAvatarUrl(ct) {
      if (ct.picName) {
        return `/uploads/${ct.picName}`
      }
      return this.$contactAvatar(ct.ctName)
    },
    async loadContacts() {
      try {
        const res = await api.getContactList(this.userId, this.currentPage, this.pageSize, 0)
        if (res.code === 200) {
          this.contactList = res.data.list || []
          this.totalPage = res.data.totalPage || 0
          this.totalCount = res.data.totalCount || 0
        }
      } catch (e) {
        console.error('加载联系人失败:', e)
      }
    },
    onSearchInput() {
      if (this.searchTimer) clearTimeout(this.searchTimer)
      this.searchTimer = setTimeout(() => {
        this.currentPage = 1
      }, 300)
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
    onPageSizeChange() {
      this.currentPage = 1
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
          toast.success('已加入黑名单')
          this.loadContacts()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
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
          toast.success(res.message)
          this.selectedIds.clear()
          this.loadContacts()
        } else { toast.error(res.message || '操作失败') }
      } catch (e) { toast.error('操作失败') }
    },
    async batchFavorite(favorite) {
      if (this.selectedIds.size === 0) return
      const action = favorite ? '收藏' : '取消收藏'
      if (!confirm(`确定批量${action} ${this.selectedIds.size} 个联系人吗？`)) return
      try {
        const res = await api.batchFavorite([...this.selectedIds], favorite)
        if (res.code === 200) {
          this.selectedIds.clear()
          this.loadContacts()
        } else { toast.error(res.message || '操作失败') }
      } catch (e) { toast.error('操作失败') }
    },
    // ========== 手机多选 ==========
    handleResize() {
      this.isMobile = window.innerWidth < 768
      this.updateSearchPlaceholder()
    },
    updateSearchPlaceholder() {
      const input = this.$refs?.searchInput
      if (!input) return
      const fullText = input.dataset.fullPlaceholder
      const style = getComputedStyle(input)
      const padding = parseFloat(style.paddingLeft) + parseFloat(style.paddingRight)
      const ctx = document.createElement('canvas').getContext('2d')
      ctx.font = `${style.fontSize} ${style.fontFamily}`
      this.searchPlaceholder = (input.offsetWidth - padding) * 0.7 < ctx.measureText(fullText).width ? '搜索' : fullText
    },
    onRowClick(ctId) {
      if (this.isMobile && this.multiSelectMode) {
        this.toggleSelect(ctId)
      } else {
        this.viewDetail(ctId)
      }
    },
    startLongPress(id) {
      this._lpTimer = setTimeout(() => {
        this.multiSelectMode = true
        this.toggleSelect(id)
        this._fromPopState = false
        history.pushState({ multiSelect: true }, '')
        this._onPopState = () => {
          this._fromPopState = true
          this.exitMultiSelect()
        }
        window.addEventListener('popstate', this._onPopState)
      }, 400)
    },
    cancelLongPress() {
      clearTimeout(this._lpTimer)
    },
    exitMultiSelect() {
      this.multiSelectMode = false
      this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
      if (this._onPopState) {
        window.removeEventListener('popstate', this._onPopState)
        this._onPopState = null
        if (!this._fromPopState) {
          history.back()
        }
      }
    }
  },
  watch: {
    selectedCount(val) {
      if (this.isMobile && this.multiSelectMode && val === 0) {
        this.exitMultiSelect()
      }
    }
  }
}
</script>

<style scoped>
/* ============================================
   联系人列表 — 手机竖屏优化
   ============================================ */

/* --- 手机模式：默认隐藏多选列，长按后显示 --- */
@media (max-width: 767px) {
  .col-checkbox { display: none; }
  .multi-select-active .col-checkbox { display: table-cell; }
}

/* --- 多选列 & 收藏列紧凑间距 --- */
th:first-child,
td:first-child {
  padding-right: 4px;
  width: 36px;
}
th:nth-child(2),
td:nth-child(2) {
  padding-left: 4px;
  padding-right: 8px;
  width: 48px;
}

/* --- 搜索栏单行布局 --- */
.search-bar {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* Metro 风格搜索框 */
.metro-search {
  position: relative;
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;
}

.search-icon {
  position: absolute;
  left: 10px;
  width: 16px;
  height: 16px;
  color: #aaa;
  pointer-events: none;
  z-index: 1;
}

.metro-search-input {
  padding-left: 32px !important;
  padding-right: 32px !important;
}

.search-clear {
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

.search-clear:hover {
  color: #555;
}

.search-bar .form-input {
  flex: 1;
  min-width: 0;
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 13px;
  height: 34px;
  box-sizing: border-box;
}

.search-bar .form-select {
  flex-shrink: 0;
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 13px;
  height: 34px;
  box-sizing: border-box;
}

.search-bar .btn-sm {
  flex-shrink: 0;
  white-space: nowrap;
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

/* 收藏：始终纯图标 */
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
   分页增强
   ============================================ */
.pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
}

.pagination-info {
  font-size: 13px;
  color: #888;
  flex-shrink: 0;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.pagination-select {
  height: 30px;
  padding: 0 6px;
  border: 1px solid #d0d0d0;
  font-size: 12px;
  color: #555;
  background: #fff;
  outline: none;
  cursor: pointer;
  font-family: inherit;
}

.pagination-select:focus {
  border-color: var(--theme-primary);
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
    flex-direction: row !important;
    flex-wrap: nowrap;
    gap: 6px;
  }

  .search-bar .form-input {
    width: auto;
    flex: 1;
    min-width: 0;
  }

  .search-bar .form-select {
    width: auto;
    flex-shrink: 0;
    padding: 3px 6px;
    font-size: 13px;
  }

  .search-bar .btn-sm {
    padding: 6px 12px;
    font-size: 12px;
    white-space: nowrap;
    flex-shrink: 0;
  }

  .btn-icon-only {
    width: 30px;
    height: 30px;
  }

  /* 手机端：隐藏详情按钮（整行可点击跳转） */
  .btn-detail {
    display: none !important;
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

  /* 手机端：搜索栏按钮隐藏文字，仅显示图标 */
  .search-bar .btn-text { display: none; }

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
