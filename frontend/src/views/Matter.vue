<template>
  <div class="page-container">
      <div class="card">
        <!-- 操作栏 -->
        <div class="search-bar">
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
          <!-- 视图切换 -->
          <div class="view-mode-toggle">
            <button class="btn btn-sm" :class="viewMode === 'list' ? 'btn-primary' : 'btn-outline'" @click="switchViewMode('list')" title="列表视图">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/></svg>
              <span class="btn-text">列表</span>
            </button>
            <button class="btn btn-sm" :class="viewMode === 'timeline' ? 'btn-primary' : 'btn-outline'" @click="switchViewMode('timeline')" title="时间线视图">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2v20M2 12h20M4 4l16 16M20 4l-16 16"/></svg>
              <span class="btn-text">时间线</span>
            </button>
          </div>
          <button class="btn btn-sm btn-outline" @click="$router.push('/Calendar')" title="日历视图">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            <span class="btn-text">日历</span>
          </button>
          <select v-if="viewMode === 'list'" v-model="statusFilter" class="form-select" @change="loadMatters">
            <option :value="0">待完成</option>
            <option :value="1">已取消</option>
            <option :value="2">已完成</option>
            <option :value="-1">全部</option>
          </select>
          <button class="btn btn-success btn-sm" @click="goAddMatter"><span v-html="$icons.add"></span> 添加</button>
        </div>

        <!-- 手机端排序栏（列表模式） -->
      <div v-if="isMobile && viewMode === 'list'" class="mobile-sort-bar">
          <select v-model="sortKey" class="form-select" @change="sortAsc=true">
            <option value="matterTime">按时间</option>
            <option value="ctName">按联系人</option>
            <option value="matter">按内容</option>
            <option value="matterDelete">按状态</option>
          </select>
          <button class="btn btn-sm btn-secondary" @click="sortAsc=!sortAsc">{{ sortAsc ? '↑ 升序' : '↓ 降序' }}</button>
        </div>

        <!-- 桌面端/手机端统一使用 Layout.vue 的浮动多选栏 -->

        <!-- 桌面端：表格视图（列表模式） -->
        <div v-if="!isMobile && viewMode === 'list'" class="table-container">
          <table :class="{ 'multi-select-active': multiSelectMode }">
            <thead>
              <tr>
                <th class="col-checkbox"><input type="checkbox" @change="toggleSelectAll" :checked="allSelected" /></th>
                <th class="sortable" @click="setSortKey('ctName')">
                  联系人<span class="sort-arrow">{{ sortArrow('ctName') }}</span>
                </th>
                <th class="sortable" @click="setSortKey('matterTime')">
                  事项时间<span class="sort-arrow">{{ sortArrow('matterTime') }}</span>
                </th>
                <th class="sortable" @click="setSortKey('matter')">
                  事项内容<span class="sort-arrow">{{ sortArrow('matter') }}</span>
                </th>
                <th class="sortable" @click="setSortKey('matterDelete')">
                  状态<span class="sort-arrow">{{ sortArrow('matterDelete') }}</span>
                </th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="filteredList.length === 0">
                <td colspan="6" style="text-align:center;padding:40px;color:#999;">
                  暂无事项数据
                </td>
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
                <td>{{ item.ctName }}</td>
                <td>{{ formatTime(item.matterTime) }}</td>
                <td>
                  <span class="matter-text-cell">{{ item.matter }}</span>
                  <span v-if="item.repeatType && item.repeatType !== 'none' && item.repeatType !== 'null'" class="repeat-badge">{{ repeatLabel(item.repeatType) }}</span>
                </td>
                <td>
                  <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                  <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                  <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
                </td>
                <td @click.stop>
                  <div class="table-actions">
                    <button
                      class="btn btn-primary btn-sm table-btn btn-detail"
                      @click="viewDetail(item.matterId)"
                    ><span v-html="$icons.detail"></span><span class="btn-text">详情</span></button>
                    <button
                      v-if="item.matterDelete === 0"
                      class="btn btn-success btn-sm table-btn"
                      @click="completeMatter(item.matterId)"
                    ><span v-html="$icons.complete"></span><span class="btn-text">完成</span></button>
                    <button
                      v-if="item.matterDelete === 0"
                      class="btn btn-danger btn-sm table-btn"
                      @click="cancelMatter(item.matterId)"
                    ><span v-html="$icons.cancel"></span><span class="btn-text">取消</span></button>
                    <button
                      v-if="item.matterDelete !== 0"
                      class="btn btn-danger btn-sm table-btn"
                      @click="hardDeleteMatter(item.matterId)"
                    ><span v-html="$icons.trash"></span><span class="btn-text">删除</span></button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 手机端：卡片列表视图（列表模式） -->
        <div v-if="isMobile && viewMode === 'list'" class="mobile-card-list">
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
        <!-- 分页（列表模式） -->
        <div class="pagination" v-if="viewMode === 'list' && pagedList.length > 0">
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

      <!-- ========== 时间线视图（桌面 + 手机共用） ========== -->
      <div v-if="viewMode === 'timeline'" class="timeline-container">
        <!-- 时间线统计 -->
        <div class="timeline-stats" v-if="timelineGroups.length > 0">
          共 <strong>{{ timelineTotal }}</strong> 条事项记录
        </div>

        <!-- 空状态 -->
        <div v-if="timelineGroups.length === 0" class="timeline-empty">
          <div class="empty-icon">
            <svg viewBox="0 0 24 24" width="64" height="64" fill="none" stroke="currentColor" stroke-width="1.5" opacity="0.3">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
          </div>
          <p>{{ ctId ? '该联系人暂无事项记录' : '暂无事项记录' }}</p>
        </div>

        <!-- 时间线主体 -->
        <div v-else class="timeline-body">
          <div v-for="(dayGroup, di) in timelineGroups" :key="di" class="timeline-day-group">
            <!-- 日期分隔标题 -->
            <div class="timeline-date-header">
              <span class="timeline-date-badge">{{ formatDateHeader(dayGroup.date) }}</span>
              <span class="timeline-date-count">{{ dayGroup.items.length }} 项</span>
            </div>

            <!-- 该日期下的时间线项 -->
            <div class="timeline-items">
              <div
                v-for="(item, ii) in dayGroup.items"
                :key="item.matterId"
                class="timeline-item"
                :class="{
                  'status-pending': item.matterDelete === 0,
                  'status-cancelled': item.matterDelete === 1,
                  'status-done': item.matterDelete === 2
                }"
              >
                <!-- 时间线连接线和节点 -->
                <div class="tl-line-col">
                  <div class="tl-dot" :class="{
                    'dot-pending': item.matterDelete === 0,
                    'dot-cancelled': item.matterDelete === 1,
                    'dot-done': item.matterDelete === 2
                  }"></div>
                  <div v-if="!(di === timelineGroups.length - 1 && ii === dayGroup.items.length - 1)" class="tl-line"></div>
                </div>

                <!-- 内容卡片 -->
                <div class="tl-card" @click="viewDetail(item.matterId)">
                  <div class="tl-card-header">
                    <span class="tl-time">{{ formatTimelineTime(item.matterTime) }}</span>
                    <span v-if="!ctId && item.ctName" class="tl-contact-name">{{ item.ctName }}</span>
                    <span v-if="item.repeatType && item.repeatType !== 'none' && item.repeatType !== 'null'" class="repeat-badge">{{ repeatLabel(item.repeatType) }}</span>
                    <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                    <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                    <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
                  </div>
                  <div class="tl-card-body">
                    <p class="tl-matter-text">{{ item.matter }}<span v-if="item.recurringInstance" class="recurring-icon" title="重复展开">↻</span></p>
                  </div>
                  <div class="tl-card-actions" @click.stop>
                    <button class="btn btn-sm btn-outline" @click="viewDetail(item.matterId)" title="查看详情">
                      <span v-html="$icons.detail"></span> 详情
                    </button>
                    <button
                      v-if="item.matterDelete === 0"
                      class="btn btn-sm btn-success"
                      @click="completeMatter(item.matterId)"
                      title="标记完成"
                    >
                      <span v-html="$icons.complete"></span> 完成
                    </button>
                    <button
                      v-if="item.matterDelete === 0"
                      class="btn btn-sm btn-warning"
                      @click="cancelMatter(item.matterId)"
                      title="取消事项"
                    >
                      <span v-html="$icons.cancel"></span> 取消
                    </button>
                    <button
                      v-if="item.matterDelete !== 0"
                      class="btn btn-sm btn-danger"
                      @click="hardDeleteMatter(item.matterId)"
                      title="删除"
                    >
                      <span v-html="$icons.trash"></span> 删除
                    </button>
                  </div>
                </div>
              </div>
            </div>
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
      currentPage: 1,
      pageSize: 10,
      totalPage: 0,
      totalCount: 0,
      sortKey: 'matterTime',
      sortAsc: true,
      selectedIds: new Set(),
      isMobile: window.innerWidth < 768,
      multiSelectMode: false,
      // 时间线模式
      viewMode: 'list'
    }
  },
  computed: {
    /** 时间线分组数据（按日期分组、时间倒序） */
    timelineGroups() {
      const grouped = {}
      let items = this.searchKeyword.trim()
        ? [...(this.searchResults || [])]
        : [...this.matterList]
      if (items.length === 0) return []
      items.sort((a, b) => {
        const ta = a.matterTime || ''
        const tb = b.matterTime || ''
        return tb.localeCompare(ta)
      })
      for (const item of items) {
        let dateKey = item.matterTime
        if (dateKey && dateKey.length >= 10) {
          dateKey = dateKey.substring(0, 10)
        } else {
          dateKey = '未知日期'
        }
        if (!grouped[dateKey]) grouped[dateKey] = []
        grouped[dateKey].push(item)
      }
      const sortedDates = Object.keys(grouped).sort((a, b) => {
        if (a === '未知日期') return 1
        if (b === '未知日期') return -1
        return b.localeCompare(a)
      })
      return sortedDates.map(date => ({ date, items: grouped[date] }))
    },
    timelineTotal() {
      return this.timelineGroups.reduce((sum, g) => sum + g.items.length, 0)
    },
    allSelected() {
      const visibleList = this.viewMode === 'timeline' ? this.filteredList : this.pagedList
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
    /** 分页后的列表（列表模式使用，时间线模式不分页） */
    pagedList() {
      if (this.viewMode === 'timeline') return this.filteredList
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
    this.viewMode = this.$route.query.viewMode === 'timeline' ? 'timeline' : 'list'
    this.loadMatters()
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
        // 时间线模式：始终加载全部状态
        const effectiveFilter = this.viewMode === 'timeline' ? -1 : this.statusFilter
        if (effectiveFilter === -1) {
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
            ? await api.getMattersByContact(this.ctId, effectiveFilter)
            : await api.getMattersByUser(this.userId, effectiveFilter)
          if (res.code === 200) {
            this.matterList = res.data || []
          }
        }
        // 时间线模式：展开重复事项
        if (this.viewMode === 'timeline') {
          this.matterList = this.expandRecurringMatters(this.matterList)
        }
      } catch (e) {
        console.error('加载事项失败:', e)
      }
    },

    /**
     * 展开重复事项，为待完成的重复事项生成虚拟实例
     * 展开范围：从原始日期到今日+30天，受 repeatEnd 限制
     */
    expandRecurringMatters(list) {
      const result = []
      const now = new Date()
      const maxEnd = new Date(now)
      maxEnd.setDate(maxEnd.getDate() + 30) // 最多展开到未来30天

      for (const m of list) {
        result.push(m) // 保留原始事项
        const repeatType = m.repeatType
        if (!repeatType || repeatType === 'none' || repeatType === 'null') continue
        // 仅展开待完成事项
        if (m.matterDelete !== 0) continue
        if (!m.matterTime || m.matterTime.length < 10) continue

        const startDate = new Date(m.matterTime.substring(0, 10))
        const repeatEnd = m.repeatEnd ? new Date(m.repeatEnd.substring(0, 10)) : null
        const effectiveEnd = repeatEnd && repeatEnd < maxEnd ? repeatEnd : maxEnd

        const timePart = m.matterTime.length >= 11 ? m.matterTime.substring(11) : '00:00:00'
        let cursor = new Date(startDate)
        let step = 0
        const maxSteps = 400

        while (step++ < maxSteps) {
          let next = null
          switch (repeatType) {
            case 'daily': next = new Date(cursor); next.setDate(next.getDate() + 1); break
            case 'weekly': next = new Date(cursor); next.setDate(next.getDate() + 7); break
            case 'monthly': next = new Date(cursor); next.setMonth(next.getMonth() + 1); break
            case 'yearly': next = new Date(cursor); next.setFullYear(next.getFullYear() + 1); break
            default: next = null
          }
          if (!next || next > effectiveEnd) break
          cursor = next
          const y = cursor.getFullYear()
          const mo = String(cursor.getMonth() + 1).padStart(2, '0')
          const d = String(cursor.getDate()).padStart(2, '0')
          result.push({
            ...m,
            matterTime: `${y}-${mo}-${d} ${timePart}`,
            recurringInstance: true
          })
        }
      }
      return result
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
      const target = this.viewMode === 'timeline' ? this.filteredList : this.pagedList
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
    /** 切换视图模式（列表 / 时间线） */
    switchViewMode(mode) {
      if (this.viewMode === mode) return
      this.viewMode = mode
      this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
      this.loadMatters()
    },
    /** 时间线：格式化日期头部（今天/昨天/N天前/完整日期） */
    formatDateHeader(dateStr) {
      if (!dateStr || dateStr === '未知日期') return '未知日期'
      const d = new Date(dateStr)
      const now = new Date()
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
      const target = new Date(d.getFullYear(), d.getMonth(), d.getDate())
      const diffDays = Math.floor((today - target) / (1000 * 60 * 60 * 24))

      if (diffDays === 0) return '今天'
      if (diffDays === 1) return '昨天'
      if (diffDays === -1) return '明天'
      if (diffDays > 0 && diffDays < 7) return `${diffDays}天前`

      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      const weekdays = ['日', '一', '二', '三', '四', '五', '六']
      const weekday = weekdays[d.getDay()]
      return `${year}年${month}月${day}日 周${weekday}`
    },
    /** 时间线：格式化时间（仅显示 HH:mm） */
    formatTimelineTime(timeStr) {
      if (!timeStr) return ''
      if (timeStr.length >= 16) return timeStr.substring(11, 16)
      return timeStr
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
/* --- 手机模式：默认隐藏多选列，长按后显示 --- */
@media (max-width: 767px) {
  .col-checkbox { display: none; }
  .multi-select-active .col-checkbox { display: table-cell; }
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

/* 搜索栏：输入框、下拉、按钮统一高度 */
.search-bar .form-input,
.search-bar .form-select {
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
:root.theme-liquid-glass .repeat-badge {
  border-radius: 12px;
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  color: var(--text-primary);
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
:root.theme-liquid-glass.dark-mode .repeat-badge {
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

/* ============================================
   时间线视图样式
   ============================================ */

/* 视图切换按钮组 */
.view-mode-toggle {
  display: flex;
  gap: 2px;
  flex-shrink: 0;
}
.view-mode-toggle .btn {
  gap: 4px;
  padding: 4px 10px;
  font-size: 12px;
}

/* 时间线容器 */
.timeline-container {
  margin-top: 12px;
}

/* 时间线统计 */
.timeline-stats {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-light);
}

/* 空状态 */
.timeline-empty {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted);
}
.timeline-empty p {
  margin: 16px 0;
  font-size: 15px;
}

/* 日期分组 */
.timeline-day-group {
  margin-bottom: 24px;
}
.timeline-date-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-light);
}
.timeline-date-badge {
  font-size: 15px;
  font-weight: 600;
  color: var(--theme-primary);
}
.timeline-date-count {
  font-size: 12px;
  color: var(--text-muted);
}

/* 时间线项目（垂直时间轴） */
.timeline-items {
  position: relative;
}
.timeline-item {
  display: flex;
  gap: 16px;
  margin-bottom: 4px;
}

/* 时间线列（竖线和圆点） */
.tl-line-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 24px;
  flex-shrink: 0;
  padding-top: 6px;
}
.tl-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2.5px solid;
  background: var(--bg-card);
  z-index: 1;
  flex-shrink: 0;
  transition: background 0.3s, border-color 0.3s;
}
.dot-pending { border-color: var(--theme-primary, #0078D4); }
.dot-cancelled { border-color: #f39c12; }
.dot-done { border-color: #27ae60; }
.tl-line {
  width: 2px;
  flex: 1;
  min-height: 20px;
  background: var(--border-light);
}

/* 内容卡片 */
.tl-card {
  flex: 1;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 12px 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: background 0.3s, border-color 0.3s, box-shadow 0.2s;
}
.tl-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.tl-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 6px;
}
.tl-time {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-muted);
  font-variant-numeric: tabular-nums;
}
.tl-contact-name {
  font-size: 12px;
  font-weight: 500;
  color: var(--theme-primary);
  padding: 0 6px;
  background: var(--bg-card-alt);
  line-height: 20px;
}
.tl-card-body {
  margin-bottom: 8px;
}
.tl-matter-text {
  font-size: 14px;
  line-height: 1.5;
  color: var(--text-primary);
  word-break: break-word;
  margin: 0;
}
.tl-card-actions {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

/* 状态样式 */
.status-cancelled .tl-card {
  opacity: 0.65;
}
.status-cancelled .tl-matter-text,
.status-done .tl-matter-text {
  text-decoration: line-through;
}

/* 徽章 */
.badge { font-size: 11px; padding: 0 8px; line-height: 20px; display: inline-block; }
.badge-pending { background: var(--theme-primary, #0078D4); color: #fff; }
.badge-cancelled { background: #f39c12; color: #fff; }
.badge-done { background: #27ae60; color: #fff; }

/* 移动端适配 */
@media (max-width: 768px) {
  .tl-card {
    padding: 10px 12px;
  }
  .tl-card-actions .btn .btn-text {
    display: none;
  }
  .view-mode-toggle .btn-text {
    display: none !important;
  }
}
</style>