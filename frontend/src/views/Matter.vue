<template>
  <div class="page-container">
      <div class="card">
        <!-- 桌面端操作栏 -->
        <div v-if="!isMobile" class="search-bar">
          <div class="lg-search-area">
            <div class="metro-search search-row-main">
              <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
              <input
                ref="searchInput"
                v-model="searchKeyword"
                class="form-input metro-search-input"
                :placeholder="searchPlaceholder"
                data-full-placeholder="搜索事项..."
                @input="filterMatters"
                @focus="onSearchFocus"
                @blur="onSearchBlur"
              />
              <button v-if="searchKeyword" class="search-clear" @click="searchKeyword=''">✕</button>
            </div>
            <button class="lg-search-cancel" :class="{ visible: searchFocused }" @click="clearSearch" tabindex="-1"><span>✕</span></button>
          </div>
          <div class="search-controls-row">
            <select v-model="statusFilter" class="form-select" @change="loadMatters">
              <option :value="0">待完成</option>
              <option :value="1">已取消</option>
              <option :value="2">已完成</option>
              <option :value="-1">全部状态</option>
            </select>
            <select v-model="repeatFilter" class="form-select" @change="loadMatters">
              <option value="">全部重复</option>
              <option value="none">不重复</option>
              <option value="daily">每天</option>
              <option value="weekly">每周</option>
              <option value="monthly">每月</option>
              <option value="yearly">每年</option>
            </select>
            <button class="btn btn-sm btn-primary" @click="goTimeline" title="时间线视图">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2v20M2 12h20M4 4l16 16M20 4l-16 16"/></svg>
              <span class="btn-text">时间线</span>
            </button>
            <button class="btn btn-sm btn-accent" @click="$router.push('/Calendar')" title="日历视图">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
              <span class="btn-text">日历</span>
            </button>
            <button class="btn btn-success btn-sm" @click="goAddMatter"><span v-html="$icons.add"></span> 添加</button>
          </div>
        </div>

        <!-- 手机端：搜索栏 + 三个特型按钮第一行，筛选/排序第二行（类黑名单/联系人风格） -->
        <div v-if="isMobile" class="mobile-toolbar">
          <div class="mobile-search-row">
            <div class="lg-search-area">
              <div class="metro-search">
                <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                <input
                  ref="searchInput"
                  v-model="searchKeyword"
                  class="form-input metro-search-input"
                  :placeholder="searchPlaceholder"
                  data-full-placeholder="搜索事项..."
                  @input="filterMatters"
                  @focus="onSearchFocus"
                  @blur="onSearchBlur"
                />
                <button v-if="searchKeyword" class="search-clear" @click="searchKeyword=''">✕</button>
              </div>
              <button class="lg-search-cancel" :class="{ visible: searchFocused }" @click="clearSearch" tabindex="-1"><span>✕</span></button>
            </div>
            <button class="btn btn-primary btn-sm mobile-top-btn" @click="goTimeline" title="时间线视图">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2v20M2 12h20M4 4l16 16M20 4l-16 16"/></svg>
            </button>
            <button class="btn btn-accent btn-sm mobile-top-btn" @click="$router.push('/Calendar')" title="日历视图">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </button>
            <button class="btn btn-success btn-sm mobile-top-btn" @click="goAddMatter" title="添加事项"><span v-html="$icons.add"></span></button>
          </div>
          <div class="mobile-filter-row">
            <select v-model="statusFilter" class="form-select mobile-filter-item" @change="loadMatters">
              <option :value="0">待完成</option>
              <option :value="1">已取消</option>
              <option :value="2">已完成</option>
              <option :value="-1">全部状态</option>
            </select>
            <select v-model="repeatFilter" class="form-select mobile-filter-item" @change="loadMatters">
              <option value="">全部重复</option>
              <option value="none">不重复</option>
              <option value="daily">每天</option>
              <option value="weekly">每周</option>
              <option value="monthly">每月</option>
              <option value="yearly">每年</option>
            </select>
            <select v-model="sortKey" class="form-select mobile-filter-item" @change="sortAsc=true">
              <option value="matterTime">按时间</option>
              <option value="ctName">按联系人</option>
              <option value="matter">按内容</option>
              <option value="matterDelete">按状态</option>
            </select>
            <button class="btn btn-sm btn-secondary mobile-filter-item" @click="sortAsc=!sortAsc">{{ sortAsc ? '↑ 升序' : '↓ 降序' }}</button>
          </div>
        </div>

        <!-- 桌面端/手机端统一使用 Layout.vue 的浮动多选栏 -->

        <!-- 桌面端：表格视图（列表模式） -->
        <div v-if="!isMobile" class="table-container">
          <table :class="{ 'multi-select-active': multiSelectMode }">
            <thead>
              <tr>
                <th class="col-checkbox"><input type="checkbox" @change="toggleSelectAll" :checked="allSelected" /></th>
                <th class="sortable col-contact" @click="setSortKey('ctName')">
                  联系人<span class="sort-arrow">{{ sortArrow('ctName') }}</span>
                </th>
                <th class="sortable col-time" @click="setSortKey('matterTime')">
                  事项时间<span class="sort-arrow">{{ sortArrow('matterTime') }}</span>
                </th>
                <th class="sortable col-content" @click="setSortKey('matter')">
                  事项内容<span class="sort-arrow">{{ sortArrow('matter') }}</span>
                </th>
                <th class="col-repeat">重复</th>
                <th class="sortable col-status" @click="setSortKey('matterDelete')">
                  状态<span class="sort-arrow">{{ sortArrow('matterDelete') }}</span>
                </th>
                <th class="col-actions">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="filteredList.length === 0">
                <td colspan="7" class="table-empty">暂无事项数据</td>
              </tr>
              <tr v-for="item in pagedList" :key="item.matterId" class="clickable-row"
                @click="onRowClick(item.matterId)"
                @mousedown="startLongPress(item.matterId)"
                @mouseup="cancelLongPress"
                @mouseleave="cancelLongPress"
                @touchstart="startLongPress(item.matterId)"
                @touchend="cancelLongPress"
                @touchmove="cancelLongPress">
                <td class="col-checkbox" @click.stop><input type="checkbox" :checked="selectedIds.has(item.matterId)" @change="toggleSelect(item.matterId)" /></td>
                <td class="col-contact">
                  <span class="contact-name-cell">{{ item.ctName }}</span>
                </td>
                <td class="col-time">
                  <span class="time-cell">{{ formatTime(item.matterTime) }}</span>
                </td>
                <td class="col-content">
                  <span class="content-cell" :title="item.matter">{{ item.matter }}</span>
                </td>
                <td class="col-repeat">
                  <span v-if="item.repeatType && item.repeatType !== 'none' && item.repeatType !== 'null'" class="repeat-badge-sm">{{ repeatLabel(item.repeatType) }}</span>
                  <span v-else class="cell-empty">-</span>
                </td>
                <td class="col-status">
                  <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                  <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                  <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
                </td>
                <td class="col-actions" @click.stop>
                  <div class="table-actions">
                    <button class="btn btn-primary btn-sm table-btn" @click="viewDetail(item.matterId)">
                      <span v-html="$icons.detail"></span><span class="btn-text">详情</span>
                    </button>
                    <template v-if="item.matterDelete === 0">
                      <button class="btn btn-success btn-sm table-btn" @click="completeMatter(item.matterId)">
                        <span v-html="$icons.complete"></span><span class="btn-text">完成</span>
                      </button>
                      <button class="btn btn-danger btn-sm table-btn" @click="cancelMatter(item.matterId)">
                        <span v-html="$icons.cancel"></span><span class="btn-text">取消</span>
                      </button>
                    </template>
                    <button v-if="item.matterDelete !== 0" class="btn btn-danger btn-sm table-btn" @click="hardDeleteMatter(item.matterId)">
                      <span v-html="$icons.trash"></span><span class="btn-text">删除</span>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 手机端：卡片列表视图（列表模式） -->
        <div v-if="isMobile" class="mobile-card-list">
          <div v-if="pagedList.length === 0" class="mobile-empty">暂无事项数据</div>
          <div
            v-for="item in pagedList"
            :key="item.matterId"
            class="mobile-matter-card"
            :class="{ selected: selectedIds.has(item.matterId), pending: item.matterDelete === 0, done: item.matterDelete === 2, cancelled: item.matterDelete === 1 }"
            @click="onRowClick(item.matterId)"
            @mousedown="startLongPress(item.matterId)"
            @mouseup="cancelLongPress"
            @mouseleave="cancelLongPress"
            @touchstart.passive="startLongPress(item.matterId)"
            @touchend="cancelLongPress"
            @touchmove="cancelLongPress"
          >
            <div class="mm-content" @click.stop="multiSelectMode ? toggleSelect(item.matterId) : viewDetail(item.matterId)">
              <div class="mm-header">
                <span class="mm-contact">{{ item.ctName }}</span>
                <span class="mm-time">{{ formatTime(item.matterTime) }}</span>
              </div>
              <div class="mm-body">
                <span class="mm-text">{{ item.matter }}</span>
                <span v-if="item.repeatType && item.repeatType !== 'none' && item.repeatType !== 'null'" class="repeat-badge">{{ repeatLabel(item.repeatType) }}</span>
                <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
              </div>
            </div>
            <div class="mc-actions" @click.stop="multiSelectMode && isMobile ? toggleSelect(item.matterId) : undefined">
              <button
                v-if="item.matterDelete === 0"
                class="mc-btn mc-btn-complete"
                @click.stop="multiSelectMode && isMobile ? toggleSelect(item.matterId) : completeMatter(item.matterId)"
                title="完成"
              ><span v-html="$icons.complete"></span></button>
              <button
                v-if="item.matterDelete === 0"
                class="mc-btn mc-btn-cancel"
                @click.stop="multiSelectMode && isMobile ? toggleSelect(item.matterId) : cancelMatter(item.matterId)"
                title="取消"
              ><span v-html="$icons.cancel"></span></button>
              <button
                v-if="item.matterDelete !== 0"
                class="mc-btn mc-btn-delete"
                @click.stop="multiSelectMode && isMobile ? toggleSelect(item.matterId) : hardDeleteMatter(item.matterId)"
                title="删除"
              ><span v-html="$icons.trash"></span></button>
            </div>
          </div>
        </div>
        <!-- 分页 -->
        <div class="pagination" v-if="pagedList.length > 0">
          <span class="pagination-info">共 {{ totalCount }} 条</span>
          <div class="pagination-controls">
            <select v-if="!searchKeyword.trim()" v-model="pageSize" class="pagination-select" @change="onPageSizeChange">
              <option :value="10">10条/页</option>
              <option :value="20">20条/页</option>
              <option :value="50">50条/页</option>
              <option :value="-1">全部</option>
            </select>
            <template v-if="!searchKeyword.trim() && pageSize !== -1">
              <button :disabled="currentPage <= 1" @click="changePage(currentPage - 1)">上一页</button>
              <button
                v-for="p in pageNumbers"
                :key="p"
                :class="{ active: p === currentPage }"
                @click="changePage(p)"
              >{{ p }}</button>
              <button :disabled="currentPage >= totalPage" @click="changePage(currentPage + 1)">下一页</button>
              <span class="page-info">{{ currentPage }} / {{ totalPage }} 页</span>
            </template>
          </div>
        </div>
      </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { confirm } from '../utils/confirm'
import { hapticLongPress, hapticClear } from '../utils/haptic'
import { setMultiSelectBar, hideMultiSelectBar } from '../store/multiSelect'

export default {
  name: 'Matter',
  data() {
    return {
      userId: '',
      ctId: '',
      matterList: [],
      searchKeyword: '',
      searchFocused: false,
      searchPlaceholder: '搜索事项内容、联系人、时间...',
      /** 搜索框占位提示实时切换 */
      searchPlaceholderFull: '搜索事项内容、联系人、时间...',
      searchTimer: null,
      searchResults: [],
      statusFilter: 0,
      repeatFilter: '',
      currentPage: 1,
      pageSize: 10,
      totalPage: 0,
      totalCount: 0,
      sortKey: 'matterTime',
      sortAsc: true,
      selectedIds: new Set(),
      isMobile: window.innerWidth < 768,
      multiSelectMode: false
    }
  },
  computed: {
    allSelected() {
      const visibleList = this.pagedList
      return visibleList.length > 0 && visibleList.every(m => this.selectedIds.has(m.matterId))
    },
    selectedCount() { return this.selectedIds.size },
    hasSelectedPending() {
      return [...this.selectedIds].some(id => {
        const m = this.matterList.find(x => x.matterId === id)
        return m && m.matterDelete === 0
      })
    },
    hasSelectedDone() {
      return [...this.selectedIds].some(id => {
        const m = this.matterList.find(x => x.matterId === id)
        return m && m.matterDelete !== 0
      })
    },
    filteredList() {
      let list
      if (this.searchKeyword.trim()) {
        list = [...(this.searchResults || [])]
      } else {
        list = [...this.matterList]
      }
      // 按重复类型筛选
      if (this.repeatFilter !== '') {
        if (this.repeatFilter === 'none') {
          list = list.filter(item => !item.repeatType || item.repeatType === 'none' || item.repeatType === 'null')
        } else {
          list = list.filter(item => item.repeatType === this.repeatFilter)
        }
      }
      // 排序
      list.sort((a, b) => {
        let cmp = 0
        const key = this.sortKey
        if (key === 'matterId') {
          cmp = a.matterId - b.matterId
        } else if (key === 'matterDelete') {
          cmp = a.matterDelete - b.matterDelete
        } else {
          const va = (a[key] || '').toString()
          const vb = (b[key] || '').toString()
          cmp = va.localeCompare(vb)
        }
        return this.sortAsc ? cmp : -cmp
      })
      return list
    },
    /** 分页后的列表 */
    pagedList() {
      const list = this.filteredList
      this.totalCount = list.length
      if (this.pageSize === -1) {
        this.totalPage = 1
        return list
      }
      this.totalPage = Math.ceil(list.length / this.pageSize) || 1
      const start = (this.currentPage - 1) * this.pageSize
      return list.slice(start, start + this.pageSize)
    },
    pageNumbers() {
      if (this.pageSize === -1) return []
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
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    if (this.isMobile) this.pageSize = -1
    this.ctId = this.$route.query.ctId || ''
    this.loadMatters()
    window.addEventListener('resize', this.handleResize)
  },
  mounted() {
    this.$nextTick(() => this.updateSearchPlaceholder())
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this._onPopState) {
      window.removeEventListener('popstate', this._onPopState)
    }
    hideMultiSelectBar()
  },
  methods: {
    /**
     * 加载事项列表，支持按状态筛选（-1=全部状态）
     * 全部状态时分三次请求合并结果
     */
    async loadMatters() {
      this.searchKeyword = ''
      this.searchResults = []
      this.currentPage = 1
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

    onSearchFocus() {
      this.searchFocused = true
    },
    onSearchBlur() {
      setTimeout(() => { this.searchFocused = false }, 200)
    },
    clearSearch() {
      this.searchKeyword = ''
      this.searchResults = []
      this.currentPage = 1
      this.searchFocused = false
    },
    filterMatters() {
      const kw = this.searchKeyword.trim()
      if (!kw) {
        this.searchResults = []
        this.currentPage = 1
        return
      }
      this.currentPage = 1
      clearTimeout(this.searchTimer)
      this.searchTimer = setTimeout(async () => {
        try {
          const res = await api.searchMatters(this.userId, kw)
          const data = res.data || res
          this.searchResults = Array.isArray(data) ? data : []
        } catch (e) {
          this.searchResults = []
        }
      }, 250)
    },
    setSortKey(key) {
      if (this.sortKey === key) {
        this.sortAsc = !this.sortAsc
      } else {
        this.sortKey = key
        this.sortAsc = true
      }
    },
    sortArrow(key) {
      if (this.sortKey !== key) return ''
      return this.sortAsc ? ' ▲' : ' ▼'
    },
    changePage(page) {
      if (page < 1 || page > this.totalPage) return
      this.currentPage = page
    },
    onPageSizeChange() {
      this.currentPage = 1
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      // "2024-01-15 10:30:00" → "2024-01-15 10:30"
      return timeStr.length >= 16 ? timeStr.substring(0, 16) : timeStr
    },
    async cancelMatter(matterId) {
      if (!await confirm.show({ message: '确定要取消此事项吗？', type: 'warning' })) return
      try {
        const res = await api.cancelMatter(matterId)
        if (res.code === 200) {
          toast.success('事项已取消')
          this.loadMatters()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
    },
    /** 切换单个事项选中状态 */
    toggleSelect(id) {
      if (this.selectedIds.has(id)) this.selectedIds.delete(id)
      else this.selectedIds.add(id)
      this.selectedIds = new Set(this.selectedIds)
      // 桌面端：选中时自动进入多选模式
      if (!this.isMobile && this.selectedIds.size > 0 && !this.multiSelectMode) {
        this.multiSelectMode = true
      }
    },
    toggleSelectAll(e) {
      const target = this.pagedList
      if (e.target.checked) target.forEach(m => this.selectedIds.add(m.matterId))
      else this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
      // 桌面端：全选时自动进入多选模式
      if (!this.isMobile && this.selectedIds.size > 0 && !this.multiSelectMode) {
        this.multiSelectMode = true
      }
    },
    /** 批量完成：仅对待完成事项生效，自动过滤已取消/已完成 */
    async batchComplete() {
      const ids = [...this.selectedIds].filter(id => {
        const m = this.matterList.find(x => x.matterId === id)
        return m && m.matterDelete === 0
      })
      if (ids.length === 0) { toast.info('选中的事项中没有待完成的'); return }
      if (!await confirm.show(`确定批量完成 ${ids.length} 个事项吗？`)) return
      try {
        const res = await api.batchCompleteMatter(ids)
        if (res.code === 200) { toast.success(res.message); this.selectedIds.clear(); this.loadMatters() }
        else toast.error(res.message || '操作失败')
      } catch (e) { toast.error('操作失败') }
    },
    /** 批量取消：仅对待完成事项生效 */
    async batchCancel() {
      const ids = [...this.selectedIds].filter(id => {
        const m = this.matterList.find(x => x.matterId === id)
        return m && m.matterDelete === 0
      })
      if (ids.length === 0) { toast.info('选中的事项中没有待完成的'); return }
      if (!await confirm.show({ message: `确定批量取消 ${ids.length} 个事项吗？`, type: 'warning' })) return
      try {
        const res = await api.batchCancelMatter(ids)
        if (res.code === 200) { toast.success(res.message); this.selectedIds.clear(); this.loadMatters() }
        else toast.error(res.message || '操作失败')
      } catch (e) { toast.error('操作失败') }
    },
    /** 批量永久删除：仅对已取消/已完成事项生效 */
    async batchHardDelete() {
      const ids = [...this.selectedIds].filter(id => {
        const m = this.matterList.find(x => x.matterId === id)
        return m && m.matterDelete !== 0
      })
      if (ids.length === 0) { toast.info('选中的事项中没有已取消或已完成的'); return }
      if (!await confirm.show({ message: `永久删除 ${ids.length} 个事项？不可恢复！`, type: 'danger' })) return
      try {
        const res = await api.batchHardDeleteMatter(ids)
        if (res.code === 200) { toast.success(res.message); this.selectedIds.clear(); this.loadMatters() }
        else toast.error(res.message || '操作失败')
      } catch (e) { toast.error('操作失败') }
    },
    async hardDeleteMatter(matterId) {
      if (!await confirm.show({ message: '永久删除后不可恢复，确定吗？', type: 'danger' })) return
      try {
        const res = await api.hardDeleteMatter(matterId)
        if (res.code === 200) { toast.success('已永久删除'); this.loadMatters() }
        else toast.error(res.message || '失败')
      } catch (e) { toast.error('操作失败') }
    },
    async completeMatter(matterId) {
      if (!await confirm.show('确定要将此事项标记为已完成吗？')) return
      try {
        const res = await api.completeMatter(matterId)
        if (res.code === 200) {
          toast.success('事项已完成')
          this.loadMatters()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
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
    onRowClick(id) {
      if (this.multiSelectMode) {
        this.toggleSelect(id)
      } else {
        this.viewDetail(id)
      }
    },
    startLongPress(id) {
      this._lpTimer = setTimeout(() => {
        this.multiSelectMode = true
        this.toggleSelect(id)
        // 触觉反馈：长按进入多选模式
        hapticLongPress()
        this._fromPopState = false
        history.pushState({ multiSelect: true }, '')
        this._onPopState = () => {
          this._fromPopState = true
          this.exitMultiSelect()
        }
        window.addEventListener('popstate', this._onPopState)
      }, 300)
    },
    cancelLongPress() {
      clearTimeout(this._lpTimer)
    },
    repeatLabel(type) {
      const map = { daily: '每天', weekly: '每周', monthly: '每月', yearly: '每年' }
      return map[type] || type
    },
    goTimeline() {
      const query = {}
      if (this.ctId) query.ctId = this.ctId
      this.$router.push({ path: '/MatterTimeline', query })
    },
    goAddMatter() {
      const query = {}
      if (this.ctId) query.ctId = this.ctId
      this.$router.push({ path: '/AddMatter', query })
    },
    viewDetail(matterId) {
      this.$router.push({ path: '/DetailMatter', query: { matterId } })
    },
    exitMultiSelect() {
      this.multiSelectMode = false
      this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
      hideMultiSelectBar()
      hapticClear()
      if (this._onPopState) {
        window.removeEventListener('popstate', this._onPopState)
        this._onPopState = null
        if (!this._fromPopState) {
          history.back()
        }
      }
    },
    syncMultiSelectBar() {
      if (this.multiSelectMode && this.selectedCount > 0) {
        setMultiSelectBar({
          visible: true,
          selectedCount: this.selectedCount,
          allSelected: this.allSelected,
          onToggleAll: () => { this.toggleSelectAll({ target: { checked: !this.allSelected } }) },
          onExit: () => this.exitMultiSelect(),
          actions: [
            { label: '批量完成', icon: this.$icons.complete, variant: 'btn-success', handler: () => this.batchComplete(), condition: this.hasSelectedPending },
            { label: '批量取消', icon: this.$icons.cancel, variant: 'btn-warning', handler: () => this.batchCancel(), condition: this.hasSelectedPending },
            { label: '批量删除', icon: this.$icons.trash, variant: 'btn-danger', handler: () => this.batchHardDelete(), condition: this.hasSelectedDone },
            { label: '取消选择', icon: this.$icons.deselect, variant: 'btn-secondary', handler: () => this.exitMultiSelect(), desktopOnly: true }
          ]
        })
      } else {
        hideMultiSelectBar()
      }
    }
  },
  watch: {
    selectedCount(val) {
      if (this.multiSelectMode && val === 0) {
        this.exitMultiSelect()
      } else {
        this.syncMultiSelectBar()
      }
    },
    multiSelectMode() {
      this.syncMultiSelectBar()
    }
  }
}
</script>

<style scoped>
/* 液态玻璃：搜索栏未触发时消除间隙，触发后增加与取消按钮的间距 */
.theme-liquid-glass .lg-search-area {
  gap: 0;
}
.theme-liquid-glass .lg-search-area:has(.lg-search-cancel.visible) {
  gap: 10px;
}

/* 功能行：筛选 + 操作按钮 */
.search-controls-row {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-shrink: 0;
}

/* 搜索框撑满容器（参考 ContactList） */
.search-bar .form-input {
  flex: 1;
  min-width: 0;
  width: auto;
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 13px;
  height: 34px;
  box-sizing: border-box;
}

/* --- 手机模式：默认隐藏多选列，长按后显示 --- */
@media (max-width: 767px) {
  .col-checkbox { display: none; }
  .multi-select-active .col-checkbox { display: table-cell; }
}

/* --- 多选列紧凑间距 --- */
th.col-checkbox,
td.col-checkbox {
  width: 38px;
  min-width: 38px;
  padding: 0 6px;
  text-align: center;
}
td.col-checkbox input[type="checkbox"],
th.col-checkbox input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: var(--theme-primary, #1a73e8);
}

/* --- 桌面端表格列宽与布局优化 --- */
@media (min-width: 768px) {
  .col-contact { width: 11%; }
  .col-time { width: 13%; }
  .col-content { width: 34%; }
  .col-repeat { width: 7%; }
  .col-status { width: 8%; }
  .col-actions { width: 23%; min-width: 195px; }

  .table-container table th,
  .table-container table td {
    padding: 10px 12px;
    font-size: 13.5px;
  }

  .table-empty {
    text-align: center;
    padding: 48px 16px !important;
    color: #999;
    font-size: 14px;
  }

  /* 联系人名称 */
  .contact-name-cell {
    font-weight: 500;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    display: block;
  }

  /* 时间列 */
  .time-cell {
    font-size: 12.5px;
    color: var(--text-secondary, #666);
    white-space: nowrap;
    font-variant-numeric: tabular-nums;
  }

  /* 事项内容列 */
  .content-cell {
    display: block;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    max-width: 100%;
    line-height: 1.4;
  }

  /* 重复标签小号版 */
  .repeat-badge-sm {
    display: inline-block;
    font-size: 11.5px;
    padding: 3px 7px;
    border-radius: 0;
    background: var(--theme-primary, #1a73e8);
    color: #fff;
    white-space: nowrap;
    font-weight: 500;
  }

  /* 空值占位 */
  .cell-empty {
    color: #ccc;
    font-size: 12.5px;
  }

  /* 操作按钮区 */
  .table-actions {
    display: flex;
    gap: 4px;
    align-items: center;
    flex-wrap: nowrap;
  }
  .table-btn {
    font-size: 12.5px;
    padding: 5px 10px;
    gap: 3px;
    white-space: nowrap;
    height: 34px;
  }
  .table-btn .btn-text {
    font-size: 12.5px;
  }

  /* 排序箭头 */
  .sort-arrow {
    font-size: 10px;
    margin-left: 2px;
    color: var(--theme-primary, #1a73e8);
  }
}

/* 可排序表头 */
.sortable {
  cursor: pointer;
  user-select: none;
  transition: color 0.15s;
}
.sortable:hover {
  color: var(--theme-primary);
}
.sort-arrow {
  font-size: 11px;
  opacity: 0.7;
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

/* ============================================
   手机端：两行工具栏
   第一行：搜索栏 + 三个特型按钮（时间线/日历/添加）
   第二行：状态 / 排序 / 升序（均匀分布，类黑名单风格）
   ============================================ */
.mobile-toolbar {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 10px;
}

/* 第一行：搜索 + 三个特型按钮 */
.mobile-search-row {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 第一行辅助按钮（时间线、日历、添加，仅图标）*/
.mobile-top-btn {
  flex-shrink: 0;
  height: 38px;
  min-width: 40px;
  padding: 0 10px;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
}
.mobile-top-btn:deep(svg) {
  width: 18px !important;
  height: 18px !important;
  display: block;
}

/* 搜索框高度 */
.mobile-toolbar .metro-search-input {
  height: 38px !important;
  padding-top: 5px !important;
  padding-bottom: 5px !important;
  font-size: 13px !important;
  line-height: normal !important;
}

/* 液态玻璃：消除默认 gap，触发后增加间距 */
.mobile-toolbar .lg-search-area {
  gap: 0;
}
.mobile-toolbar .lg-search-area:has(.lg-search-cancel.visible) {
  gap: 10px;
}
.mobile-toolbar .lg-search-cancel {
  height: 38px !important;
}

/* 第二行：控件均匀分布（3 项） */
.mobile-filter-row {
  display: flex;
  gap: 4px;
}

.mobile-filter-item {
  flex: 1;
  min-width: 0;
  height: 38px;
  font-size: 12px;
  padding-top: 5px;
  padding-bottom: 5px;
  box-sizing: border-box;
  text-align: center;
  text-align-last: center;
  white-space: nowrap;
}

/* 按钮缩小内边距以适应更多项 */
.mobile-filter-item.btn {
  padding-left: 4px;
  padding-right: 4px;
  gap: 2px;
}
.mobile-filter-item.btn span {
  font-size: 12px;
}

/* 搜索栏：输入框、下拉、按钮统一高度 */
.search-bar .form-input,
.search-bar .form-select,
.search-bar .btn-sm {
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 13px;
  height: 34px;
  box-sizing: border-box;
}

/* ===== 可点击行 ===== */
.clickable-row {
  cursor: pointer;
}

/* ===== 表格操作按钮 ===== */
.table-actions {
  display: flex;
  gap: 4px;
  align-items: center;
  flex-wrap: nowrap;
}

.table-btn {
  gap: 3px;
  height: 34px;
}

.table-btn .btn-text {
  font-size: 12px;
}

/* ============================================
   手机端：事项卡片列表视图（仿原生待办 App）
   ============================================ */

.mobile-card-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.mobile-empty {
  text-align: center;
  padding: 48px 16px;
  color: #999;
  font-size: 14px;
}

/* 事项卡片 */
.mobile-matter-card {
  display: flex;
  align-items: stretch;
  gap: 10px;
  padding: 12px 10px;
  min-height: 64px;
  cursor: pointer;
  user-select: none;
  -webkit-user-select: none;
  border-radius: 8px;
  transition: background 0.12s ease;
  background: var(--bg-card);
  border: 1px solid transparent;
  border-left: 3px solid transparent;
}
.mobile-matter-card:active {
  background: var(--bg-card-alt);
}
.mobile-matter-card.selected {
  background: rgba(26,115,232,0.06);
  border-color: var(--theme-primary, #1a73e8);
}
/* 状态左边框色 */
.mobile-matter-card.pending { border-left-color: #e65100; }
.mobile-matter-card.done { border-left-color: #2e7d32; }
.mobile-matter-card.cancelled { border-left-color: #c62828; }

.mc-check {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  width: 24px;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.15s ease;
}
.mc-check input[type="checkbox"] {
  width: 20px;
  height: 20px;
  accent-color: var(--theme-primary, #1a73e8);
  cursor: pointer;
}
.multi-select-active .mc-check {
  opacity: 1;
  pointer-events: auto;
}

/* 事项内容区 */
.mm-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
  justify-content: center;
}
.mm-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.mm-contact {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.mm-time {
  font-size: 12px;
  color: var(--text-muted, #999);
  white-space: nowrap;
  flex-shrink: 0;
}
.mm-body {
  display: flex;
  align-items: center;
  gap: 8px;
}
.mm-text {
  font-size: 13px;
  color: var(--text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
  min-width: 0;
}
.mm-body .badge {
  flex-shrink: 0;
}

/* 按钮颜色由全局 CSS 按主题统一管理 */

/* ── Metro 主题：直角卡片 + 黑/白边线区分每行 ── */
.theme-metro .mobile-matter-card {
  border-radius: 0;
  border-top-color: rgba(0,0,0,0.18);
  border-right-color: rgba(0,0,0,0.18);
  border-bottom-color: rgba(0,0,0,0.18);
}
.theme-metro.dark-mode .mobile-matter-card {
  border-top-color: rgba(255,255,255,0.2);
  border-right-color: rgba(255,255,255,0.2);
  border-bottom-color: rgba(255,255,255,0.2);
}
.theme-metro .mobile-matter-card.selected {
  border-radius: 0;
  border-top-color: var(--theme-primary, #1a73e8);
  border-right-color: var(--theme-primary, #1a73e8);
  border-bottom-color: var(--theme-primary, #1a73e8);
}

/* 液态玻璃：大圆角胶囊卡片，与标题栏/底部栏风格一致 */
.theme-liquid-glass .mobile-matter-card {
  background: transparent;
  border: 1px solid rgba(0,0,0,0.16);
  border-left: 3px solid transparent;
  border-radius: 999px;
  margin-bottom: 4px;
  position: relative;
  isolation: isolate;
}
.theme-liquid-glass .mobile-matter-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: var(--theme-primary-glass);
  opacity: 0;
  transition: opacity 0.15s ease;
  pointer-events: none;
  z-index: 0;
}
.theme-liquid-glass .mobile-matter-card.selected::after {
  opacity: 1;
}
.theme-liquid-glass .mobile-matter-card.selected {
  border-color: var(--theme-primary);
}
.theme-liquid-glass .mobile-matter-card.pending { border-left-color: #e65100; }
.theme-liquid-glass .mobile-matter-card.done { border-left-color: #2e7d32; }
.theme-liquid-glass .mobile-matter-card.cancelled { border-left-color: #c62828; }
.theme-liquid-glass .mobile-matter-card > * {
  position: relative;
  z-index: 1;
}
/* 大圆角胶囊下内容靠左，往里收一些 */
.theme-liquid-glass .mm-content {
  padding-left: 10px;
}
.theme-liquid-glass.dark-mode .mobile-matter-card {
  background: transparent;
  /* ⚠️ 只覆盖上/右/下边框，保留左边框（状态色）不被覆盖 */
  border-top-color: rgba(255,255,255,0.2);
  border-right-color: rgba(255,255,255,0.2);
  border-bottom-color: rgba(255,255,255,0.2);
}
.theme-liquid-glass.dark-mode .mobile-matter-card::after {
  background: rgba(255,255,255,0.08);
}
.theme-liquid-glass.dark-mode .mobile-matter-card.selected {
  border-color: var(--theme-primary);
}

/* ── 液态玻璃按钮样式已由全局 CSS 统一管理 ── */

/* ── 主容器卡片：仅减负阴影和动画，玻璃效果沿用全局设定 ── */
.theme-liquid-glass .card {
  box-shadow: var(--container-shadow);
  transition: none;
}

/* ── 手机端排序栏 ── */
.mobile-sort-bar {
  display: flex;
  gap: 6px;
  align-items: center;
  margin-bottom: 8px;
}
.mobile-sort-bar .form-select {
  flex: 1;
  min-width: 0;
  height: 32px;
  font-size: 12px;
  padding: 3px 6px;
}
.mobile-sort-bar .btn-sm {
  flex-shrink: 0;
  white-space: nowrap;
  min-height: 32px;
  padding: 4px 10px;
  font-size: 12px;
}

/* ============================================
   响应式
   ============================================ */

/* 手机模式搜索栏和操作 */
@media (max-width: 768px) {
  .table-container { display: none; }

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

  /* 搜索栏按钮隐藏文字，仅显示图标 */
  .search-bar .btn-text { display: none; }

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

  .table-actions {
    gap: 1px;
  }
}

/* 超小屏：更紧凑 */
@media (max-width: 480px) {
  .mobile-matter-card {
    padding: 10px 8px;
    gap: 8px;
    min-height: 58px;
  }
  .mm-contact {
    font-size: 14px;
  }
  .mm-time {
    font-size: 11px;
  }
  .mm-text {
    font-size: 12px;
  }
  /* 触控按钮尺寸由全局 CSS 统一管理（44×44px） */
}

/* ===== 事项内容单元格 ===== */
.matter-text-cell {
  display: inline;
}

/* ===== 重复标记（适配 Metro / Liquid Glass + 深浅色） ===== */
.repeat-badge {
  display: inline-block;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 0;
  background: var(--theme-primary);
  color: #fff;
  margin-left: 6px;
  vertical-align: middle;
  line-height: 1.5;
  white-space: nowrap;
  font-weight: 500;
  box-shadow: 0 0 8px var(--theme-primary-glow);
}

/* 液态玻璃 — 半透明毛玻璃重复标签（圆角） */
:root.theme-liquid-glass .repeat-badge,
:root.theme-liquid-glass .repeat-badge-sm {
  border-radius: 12px;
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  color: var(--text-primary);
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
:root.theme-liquid-glass.dark-mode .repeat-badge,
:root.theme-liquid-glass.dark-mode .repeat-badge-sm {
  background: rgba(255,255,255,0.12);
  color: #fff;
  box-shadow: 0 2px 12px rgba(0,0,0,0.3);
}

/* 重复展开图标 */
.recurring-icon {
  display: inline-block;
  font-size: 12px;
  margin-left: 4px;
  color: var(--theme-primary);
  opacity: 0.8;
  vertical-align: middle;
  transition: transform 0.3s ease, opacity 0.2s;
}
.recurring-icon:hover {
  transform: rotate(180deg);
  opacity: 1;
}

.mm-body .repeat-badge {
  margin-left: 0;
  margin-right: 6px;
}
</style>