<template>
  <div class="page-container">
      <div class="card">
        <!-- 桌面端搜索栏 -->
        <div v-if="!isMobile" class="search-bar">
          <div class="lg-search-area">
            <div class="metro-search">
              <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
              <input
                ref="searchInput"
                v-model="searchKeyword"
                class="form-input metro-search-input"
                :placeholder="searchPlaceholder"
                data-full-placeholder="搜索姓名、电话、邮箱、地址..."
                @input="onSearchInput"
                @focus="onSearchFocus"
                @blur="onSearchBlur"
              />
              <button v-if="searchKeyword" class="search-clear" @click="clearSearch">✕</button>
            </div>
            <button class="lg-search-cancel" :class="{ visible: searchFocused }" @click="clearSearch" tabindex="-1"><span>✕</span></button>
          </div>
          <select v-model="genderFilter" class="form-select" @change="onSearchInput">
            <option value="">全部性别</option>
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </div>

        <!-- 手机端：搜索栏单独一行 + 筛选/排序按钮均匀分布第二行 -->
        <div v-if="isMobile" class="mobile-toolbar">
          <div class="lg-search-area mobile-search-row">
            <div class="metro-search">
              <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
              <input
                ref="searchInput"
                v-model="searchKeyword"
                class="form-input metro-search-input"
                :placeholder="searchPlaceholder"
                data-full-placeholder="搜索姓名、电话、邮箱、地址..."
                @input="onSearchInput"
                @focus="onSearchFocus"
                @blur="onSearchBlur"
              />
              <button v-if="searchKeyword" class="search-clear" @click="clearSearch">✕</button>
            </div>
            <button class="lg-search-cancel" :class="{ visible: searchFocused }" @click="clearSearch" tabindex="-1"><span>✕</span></button>
          </div>
          <div class="mobile-filter-row">
            <select v-model="genderFilter" class="form-select mobile-filter-item" @change="onSearchInput">
              <option value="">全部性别</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
            <select class="form-select mobile-filter-item" :value="sortField" @change="sortBy($event.target.value)">
              <option value="ctName">按姓名</option>
              <option value="ctPhone">按电话</option>
              <option value="ctMf">按性别</option>
            </select>
            <button class="btn btn-sm btn-secondary mobile-filter-item" @click="sortBy(sortField)">{{ sortAsc ? '↑ 升序' : '↓ 降序' }}</button>
          </div>
        </div>

        <!-- 桌面端/手机端统一使用 Layout.vue 的浮动多选栏 -->

        <!-- 桌面端：表格视图 -->
        <div v-if="!isMobile" class="table-container">
          <table :class="{ 'multi-select-active': multiSelectMode }">
            <thead>
              <tr>
                <th class="col-checkbox"><input type="checkbox" @change="toggleSelectAll" :checked="allSelected" /></th>
                <th class="sortable col-name" @click="sortBy('ctName')">姓名<span class="sort-arrow">{{ sortIndicator('ctName') }}</span></th>
                <th class="sortable col-gender" @click="sortBy('ctMf')">性别<span class="sort-arrow">{{ sortIndicator('ctMf') }}</span></th>
                <th class="sortable col-phone" @click="sortBy('ctPhone')">电话<span class="sort-arrow">{{ sortIndicator('ctPhone') }}</span></th>
                <th class="sortable col-email" @click="sortBy('ctEm')">邮箱<span class="sort-arrow">{{ sortIndicator('ctEm') }}</span></th>
                <th class="col-actions">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="contactList.length === 0">
                <td colspan="6" class="table-empty">黑名单为空</td>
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
                <td class="col-name">
                  <div class="name-cell">
                    <img class="avatar avatar-xs" :src="getAvatarUrl(ct)" alt="" @error="e => e.target.src = $contactAvatar(ct.ctName)" />
                    <span class="name-text">{{ ct.ctName }}</span>
                  </div>
                </td>
                <td class="col-gender">
                  <span :class="ct.ctMf === '男' ? 'badge badge-male' : 'badge badge-female'">{{ ct.ctMf }}</span>
                </td>
                <td class="col-phone">
                  <span class="contact-phone-link">{{ ct.ctPhone }}</span>
                </td>
                <td class="col-email">
                  <span v-if="ct.ctEm" class="contact-phone-link" :title="ct.ctEm">{{ ct.ctEm }}</span>
                  <span v-else class="cell-text cell-empty">-</span>
                </td>
                <td class="col-actions" @click.stop>
                  <div class="table-actions">
                    <button class="btn btn-primary btn-sm table-btn" @click="viewDetail(ct.ctId)"><span v-html="$icons.detail"></span><span class="btn-text">详情</span></button>
                    <button class="btn btn-success btn-sm table-btn" @click="restoreContact(ct.ctId)"><span v-html="$icons.restore"></span><span class="btn-text">还原</span></button>
                    <button class="btn btn-danger btn-sm table-btn" @click="hardDelete(ct.ctId)"><span v-html="$icons.trash"></span><span class="btn-text">删除</span></button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 手机端：卡片列表视图 -->
        <div v-if="isMobile" class="mobile-card-list">
          <div v-if="contactList.length === 0" class="mobile-empty">黑名单为空</div>
          <div
            v-for="ct in filteredList"
            :key="ct.ctId"
            class="mobile-contact-card"
            :class="{ selected: selectedIds.has(ct.ctId) }"
            @click="onRowClick(ct.ctId)"
            @mousedown="startLongPress(ct.ctId)"
            @mouseup="cancelLongPress"
            @mouseleave="cancelLongPress"
            @touchstart.passive="startLongPress(ct.ctId)"
            @touchend="cancelLongPress"
            @touchmove="cancelLongPress"
          >
            <div class="mc-avatar" @click.stop="multiSelectMode ? toggleSelect(ct.ctId) : viewDetail(ct.ctId)">
              <img class="avatar avatar-sm" :src="getAvatarUrl(ct)" alt="头像" @error="e => e.target.src = $contactAvatar(ct.ctName)" />
            </div>
            <div class="mc-info" @click.stop="multiSelectMode ? toggleSelect(ct.ctId) : viewDetail(ct.ctId)">
              <div class="mc-name-row">
                <span class="mc-name">{{ ct.ctName }}</span>
                <span :class="ct.ctMf === '男' ? 'badge badge-male' : 'badge badge-female'">{{ ct.ctMf }}</span>
              </div>
              <span class="mc-phone">{{ ct.ctPhone }}</span>
            </div>
            <div class="mc-actions" @click.stop="multiSelectMode && isMobile ? toggleSelect(ct.ctId) : undefined">
              <button class="mc-btn mc-btn-restore" @click.stop="multiSelectMode && isMobile ? toggleSelect(ct.ctId) : restoreContact(ct.ctId)" title="还原">
                <span v-html="$icons.restore"></span>
              </button>
              <button class="mc-btn mc-btn-delete" @click.stop="multiSelectMode && isMobile ? toggleSelect(ct.ctId) : hardDelete(ct.ctId)" title="删除">
                <span v-html="$icons.trash"></span>
              </button>
            </div>
          </div>
        </div>

        <div class="pagination" v-if="displayTotalCount > 0">
          <span class="pagination-info">共 {{ displayTotalCount }} 条</span>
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
  name: 'BlackCtList',
  data() {
    return {
      userId: '',
      contactList: [],
      currentPage: 1,
      pageSize: 10,
      totalPage: 0,
      totalCount: 0,
      searchKeyword: '',
      searchFocused: false,
      searchPlaceholder: '搜索姓名、电话、邮箱、地址...',
      genderFilter: '',
      sortField: 'ctName',
      sortAsc: true,
      selectedIds: new Set(),
      searchTimer: null,
      /** 跨页搜索：后端API返回的结果 */
      searchContactList: [],
      searchTotalCount: 0,
      searchTotalPage: 0,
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
    selectedCount() { return this.selectedIds.size },
    /** 搜索模式取搜索总数，普通模式取分页总数 */
    displayTotalCount() {
      return this.searchKeyword.trim() ? this.searchTotalCount : this.totalCount
    },
    filteredList() {
      // 搜索模式：使用后端 API 返回的全局搜索结果（已跨分页）
      if (this.searchKeyword.trim()) {
        let list = [...this.searchContactList]
        if (this.genderFilter) {
          list = list.filter(ct => ct.ctMf === this.genderFilter)
        }
        list.sort((a, b) => {
          let valA = (a[this.sortField] || '').toString()
          let valB = (b[this.sortField] || '').toString()
          const cmp = valA.localeCompare(valB, 'zh-CN')
          return this.sortAsc ? cmp : -cmp
        })
        return list
      }
      // 普通模式：服务端已按sortField排序返回，仅做性别过滤
      let list = [...this.contactList]
      if (this.genderFilter) {
        list = list.filter(ct => ct.ctMf === this.genderFilter)
      }
      return list
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    if (this.isMobile) this.pageSize = -1
    this.loadBlackList()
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
    getAvatarUrl(ct) {
      if (ct.picName) {
        return `/uploads/${ct.picName}`
      }
      return this.$contactAvatar(ct.ctName)
    },
    async loadBlackList() {
      try {
        const res = await api.getContactList(this.userId, this.currentPage, this.pageSize, 1, '', this.sortField, this.sortAsc ? 'ASC' : 'DESC')
        if (res.code === 200) {
          this.contactList = res.data.list || []
          this.totalPage = res.data.totalPage || 0
          this.totalCount = res.data.totalCount || 0
        }
      } catch (e) {
        console.error('加载黑名单失败:', e)
      }
    },
    onSearchFocus() {
      this.searchFocused = true
    },
    onSearchBlur() {
      setTimeout(() => { this.searchFocused = false }, 200)
    },
    onSearchInput() {
      if (this.searchTimer) clearTimeout(this.searchTimer)
      const kw = this.searchKeyword.trim()
      if (!kw) {
        // 清空搜索 → 恢复普通分页
        this.searchContactList = []
        this.searchTotalCount = 0
        this.searchTotalPage = 0
        this.currentPage = 1
        this.loadBlackList()
        return
      }
      this.searchTimer = setTimeout(() => this.doSearch(), 300)
    },
    /** 调用后端 API 跨页搜索黑名单联系人 */
    async doSearch() {
      const kw = this.searchKeyword.trim()
      if (!kw) return
      try {
        const res = await api.searchContact(this.userId, kw, 1, 9999, 1)
        if (res.code === 200) {
          this.searchContactList = res.data.list || []
          this.searchTotalCount = res.data.totalCount || 0
          this.searchTotalPage = res.data.totalPage || 0
          this.currentPage = 1
        }
      } catch (e) {
        console.error('搜索黑名单失败:', e)
        this.searchContactList = []
      }
    },
    sortBy(field) {
      if (this.sortField === field) {
        this.sortAsc = !this.sortAsc
      } else {
        this.sortField = field
        this.sortAsc = true
      }
      if (!this.searchKeyword.trim()) {
        this.currentPage = 1
        this.loadBlackList()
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
    onPageSizeChange() {
      this.currentPage = 1
      this.loadBlackList()
    },
    viewDetail(ctId) {
      this.$router.push({ path: '/DetailCt', query: { ctId, ctDelete: 1 } })
    },
    async restoreContact(ctId) {
      if (!await confirm.show('确定要还原此联系人吗？')) return
      try {
        const res = await api.restoreContact(ctId)
        if (res.code === 200) {
          toast.success('已还原联系人')
          this.refreshAfterMutation()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
    },
    toggleSelect(ctId) {
      if (this.selectedIds.has(ctId)) this.selectedIds.delete(ctId)
      else this.selectedIds.add(ctId)
      this.selectedIds = new Set(this.selectedIds)
      // 桌面端：选中时自动进入多选模式
      if (!this.isMobile && this.selectedIds.size > 0 && !this.multiSelectMode) {
        this.multiSelectMode = true
      }
    },
    toggleSelectAll(e) {
      if (e.target.checked) this.filteredList.forEach(ct => this.selectedIds.add(ct.ctId))
      else this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
      if (!this.isMobile && this.selectedIds.size > 0 && !this.multiSelectMode) {
        this.multiSelectMode = true
      }
    },
    async hardDelete(ctId) {
      if (!await confirm.show({ message: '永久删除后不可恢复，确定吗？', type: 'danger' })) return
      if (!await confirm.show({ message: '再次确认：此操作不可撤销！', type: 'danger' })) return
      try {
        const res = await api.hardDeleteContact(ctId)
        if (res.code === 200) {
          toast.success('已永久删除')
        } else {
          toast.error(res.message || '失败')
        }
        this.refreshAfterMutation()
      } catch (e) { toast.error('操作失败') }
    },
    async batchHardDelete() {
      if (this.selectedIds.size === 0) return
      if (!await confirm.show({ message: `永久删除 ${this.selectedIds.size} 个联系人？此操作不可恢复！`, type: 'danger' })) return
      if (!await confirm.show({ message: '再次确认：批量永久删除不可撤销！', type: 'danger' })) return
      try {
        const res = await api.batchHardDelete([...this.selectedIds])
        if (res.code === 200) {
          toast.success(res.message)
          this.selectedIds.clear()
          this.refreshAfterMutation()
        } else { toast.error(res.message || '操作失败') }
      } catch (e) { toast.error('操作失败') }
    },
    async batchRestore() {
      if (this.selectedIds.size === 0) return
      if (!await confirm.show(`确定批量还原 ${this.selectedIds.size} 个联系人吗？`)) return
      try {
        const res = await api.batchRestore([...this.selectedIds])
        if (res.code === 200) {
          toast.success(res.message)
          this.selectedIds.clear()
          this.refreshAfterMutation()
        } else { toast.error(res.message || '操作失败') }
      } catch (e) { toast.error('操作失败') }
    },
    /** 数据变更后刷新列表（搜索模式重新搜索，否则重新加载分页） */
    refreshAfterMutation() {
      if (this.searchKeyword.trim()) {
        this.doSearch()
      } else {
        this.loadBlackList()
      }
    },
    /** 清除搜索关键词，恢复普通分页 */
    clearSearch() {
      this.searchKeyword = ''
      this.genderFilter = ''
      this.searchContactList = []
      this.searchTotalCount = 0
      this.searchTotalPage = 0
      this.currentPage = 1
      this.searchFocused = false
      this.loadBlackList()
    },
    // ========== 多选模式 ==========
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
      if (this.multiSelectMode) {
        this.toggleSelect(ctId)
      } else {
        this.viewDetail(ctId)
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
            { label: '批量还原', icon: this.$icons.restore, variant: 'btn-success', handler: () => this.batchRestore() },
            { label: '批量删除', icon: this.$icons.trash, variant: 'btn-danger', handler: () => this.batchHardDelete() },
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
/* --- 电话链接：与姓名字体一致，悬浮才显示链接色 --- */
.contact-phone-link {
  color: inherit;
  text-decoration: none;
}
.contact-phone-link:hover {
  color: var(--theme-primary, #1a73e8);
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
  .col-name { width: 15%; }
  .col-gender { width: 6%; }
  .col-phone { width: 14%; }
  .col-email { width: 28%; }
  .col-actions { width: 28%; min-width: 210px; }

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

  /* 姓名列：头像+姓名合并 */
  .name-cell {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
  }
  .avatar-xs {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    object-fit: cover;
    flex-shrink: 0;
  }
  .name-text {
    font-weight: 500;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    min-width: 0;
  }

  /* 邮箱列沿用电话列样式：继承颜色，悬浮仅变色无下划线 */
  .col-email .contact-phone-link {
    font-size: 12.5px;
    display: block;
  }

  /* 通用文本 */
  .cell-text {
    font-size: 12px;
    color: var(--text-secondary, #666);
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    display: block;
    max-width: 100%;
  }
  .cell-empty {
    color: #ccc;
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
    min-height: 32px;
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

/* 搜索栏单行布局 */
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
  width: auto;
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 13px;
  height: 34px;
  box-sizing: border-box;
}

.search-bar .form-select {
  flex-shrink: 0;
  width: auto;
  padding-top: 5px;
  padding-bottom: 5px;
  font-size: 13px;
  height: 34px;
  box-sizing: border-box;
}

/* ============================================
   手机端：卡片列表视图（仿原生通讯录 App）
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

.mobile-contact-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 10px;
  min-height: 60px;
  cursor: pointer;
  user-select: none;
  -webkit-user-select: none;
  border-radius: 8px;
  transition: background 0.12s ease;
  background: var(--bg-card);
  border: 1px solid transparent;
}
.mobile-contact-card:active {
  background: var(--bg-card-alt);
}
.mobile-contact-card.selected {
  background: rgba(234,67,53,0.06);
  border-color: #ea4335;
}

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

.mc-avatar {
  flex-shrink: 0;
  display: flex;
  align-items: center;
}
.mc-avatar .avatar-sm {
  width: 44px;
  height: 44px;
  border-radius: 50%;
}

.mc-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.mc-name-row {
  display: flex;
  align-items: center;
  gap: 6px;
}
.mc-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.mc-phone {
  font-size: 13px;
  color: var(--text-secondary);
  text-decoration: none;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.mc-phone[href] {
  color: var(--theme-primary, #1a73e8);
}

/* 按钮颜色由全局 CSS 按主题统一管理 */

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

/* ── Metro 主题：直角卡片 + 黑/白边线区分每行 ── */
.theme-metro .mobile-contact-card {
  border-radius: 0;
  border-color: rgba(0,0,0,0.18);
}
.theme-metro.dark-mode .mobile-contact-card {
  border-color: rgba(255,255,255,0.2);
}
.theme-metro .mobile-contact-card.selected {
  border-radius: 0;
  border-color: #ea4335;
}

/* 液态玻璃：大圆角胶囊卡片，与标题栏/底部栏风格一致 */
.theme-liquid-glass .mobile-contact-card {
  background: transparent;
  border: 1px solid rgba(0,0,0,0.16);
  border-radius: 999px;
  margin-bottom: 4px;
  position: relative;
  isolation: isolate;
}
.theme-liquid-glass .mobile-contact-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: rgba(234,67,53,0.08);
  opacity: 0;
  transition: opacity 0.15s ease;
  pointer-events: none;
  z-index: 0;
}
.theme-liquid-glass .mobile-contact-card.selected::after {
  opacity: 1;
}
.theme-liquid-glass .mobile-contact-card.selected {
  border-color: #ea4335;
}
.theme-liquid-glass .mobile-contact-card > * {
  position: relative;
  z-index: 1;
}
.theme-liquid-glass.dark-mode .mobile-contact-card {
  background: transparent;
  border-color: rgba(255,255,255,0.2);
}
.theme-liquid-glass.dark-mode .mobile-contact-card::after {
  background: rgba(234,67,53,0.12);
}
.theme-liquid-glass.dark-mode .mobile-contact-card.selected {
  border-color: #ea4335;
}

/* ── 液态玻璃按钮样式已由全局 CSS 统一管理 ── */

/* ── 主容器卡片：仅减负阴影和动画，玻璃效果沿用全局设定 ── */
.theme-liquid-glass .card {
  box-shadow: var(--container-shadow);
  transition: none;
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
  color: var(--text-muted);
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
  border: 1px solid var(--border-light);
  font-size: 12px;
  color: var(--text-primary);
  background: var(--input-bg);
  outline: none;
  cursor: pointer;
  font-family: inherit;
}

.pagination-select:focus {
  border-color: var(--theme-primary);
}

@media (max-width: 768px) {
  .table-container { display: none; }

  /* 手机端：隐藏详情按钮（整行可点击跳转） */
  .btn-detail {
    display: none !important;
  }

  .search-bar {
    flex-direction: row !important;
    flex-wrap: nowrap;
    gap: 4px;
  }
  .search-bar .form-select {
    padding: 3px 4px;
    font-size: 12px;
  }

  /* 手机端：分页简化 */
  .pagination {
    flex-direction: column;
    gap: 6px;
  }
  .pagination-controls {
    justify-content: center;
    gap: 4px;
  }
}

/* 超小屏 */
@media (max-width: 480px) {
  .mobile-contact-card {
    padding: 8px 8px;
    gap: 8px;
    min-height: 54px;
  }
  .mc-avatar .avatar-sm {
    width: 40px;
    height: 40px;
  }
  .mc-name {
    font-size: 14px;
  }
  .mc-phone {
    font-size: 12px;
  }
  /* 触控按钮尺寸由全局 CSS 统一管理（44×44px） */
}

/* ============================================
   手机端：两行工具栏
   第一行：搜索栏（全宽）
   第二行：性别 / 排序 / 升序按钮（均匀分布）
   ============================================ */
.mobile-toolbar {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 10px;
}

/* 两行左右对齐：统一直通全宽 */
.mobile-search-row,
.mobile-filter-row {
  width: 100%;
}

/* 消除液态玻璃 lg-search-area 的默认 gap，未触发时搜索框与筛选行对齐 */
.mobile-search-row {
  gap: 0 !important;
}

/* 取消按钮滑出时增加间距，避免挤在一起 */
.mobile-search-row:has(.lg-search-cancel.visible) {
  gap: 10px !important;
}

/* 取消按钮高度与搜索栏一致 */
.mobile-toolbar .lg-search-cancel {
  height: 38px !important;
}

/* 第一行搜索框 */
.mobile-toolbar .metro-search-input {
  height: 38px !important;
  padding-top: 5px !important;
  padding-bottom: 5px !important;
  font-size: 13px !important;
  line-height: normal !important;
}

/* 第二行：三个控件均匀分布 */
.mobile-filter-row {
  display: flex;
  gap: 8px;
}

.mobile-filter-item {
  flex: 1;
  min-width: 0;
  height: 38px;
  font-size: 13px;
  padding-top: 5px;
  padding-bottom: 5px;
  box-sizing: border-box;
  text-align: center;
  text-align-last: center;
  white-space: nowrap;
}

/* 按钮文字不省略 */
.mobile-filter-item.btn {
  padding-left: 6px;
  padding-right: 6px;
}

</style>
