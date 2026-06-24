<template>
  <div class="page-container">
      <div class="card">
        <!-- 操作栏 -->
        <div class="search-bar">
          <div class="metro-search">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              ref="searchInput"
              v-model="searchKeyword"
              class="form-input metro-search-input"
              :placeholder="searchPlaceholder"
              data-full-placeholder="搜索事项..."
              @input="filterMatters"
            />
            <button v-if="searchKeyword" class="search-clear" @click="searchKeyword=''">✕</button>
          </div>
          <select v-model="statusFilter" class="form-select" @change="loadMatters">
            <option :value="0">待完成</option>
            <option :value="1">已取消</option>
            <option :value="2">已完成</option>
            <option :value="-1">全部</option>
          </select>
          <button class="btn btn-success btn-sm" @click="goAddMatter"><span v-html="$icons.add"></span> 添加</button>
        </div>

        <Transition name="batch-slide">
          <div v-if="selectedCount > 0" class="batch-bar">
            <span>已选 <b>{{ selectedCount }}</b> 个</span>
            <button v-if="hasSelectedPending" class="btn btn-success btn-sm" @click="batchComplete"><span v-html="$icons.complete"></span> 批量完成</button>
            <button v-if="hasSelectedPending" class="btn btn-warning btn-sm" @click="batchCancel"><span v-html="$icons.cancel"></span> 批量取消</button>
            <button v-if="hasSelectedDone" class="btn btn-danger btn-sm" @click="batchHardDelete"><span v-html="$icons.trash"></span> 批量删除</button>
            <button class="btn btn-secondary btn-sm" @click="selectedIds.clear();selectedIds=new Set()">取消选择</button>
          </div>
        </Transition>

        <!-- 事项表格 -->
        <div class="table-container">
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
              <tr v-for="item in filteredList" :key="item.matterId" class="clickable-row"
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
                <td>{{ item.matter }}</td>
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
      </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'

export default {
  name: 'Matter',
  data() {
    return {
      userId: '',
      ctId: '',
      matterList: [],
      searchKeyword: '',
      searchPlaceholder: '搜索事项...',
      statusFilter: 0,
      sortKey: 'matterTime',
      sortAsc: true,
      selectedIds: new Set(),
      isMobile: window.innerWidth < 768,
      multiSelectMode: false
    }
  },
  computed: {
    allSelected() {
      return this.filteredList.length > 0 && this.filteredList.every(m => this.selectedIds.has(m.matterId))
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
    /**
     * 加载事项列表，支持按状态筛选（-1=全部状态）
     * 全部状态时分三次请求合并结果
     */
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
    formatTime(timeStr) {
      if (!timeStr) return ''
      // "2024-01-15 10:30:00" → "2024-01-15 10:30"
      return timeStr.length >= 16 ? timeStr.substring(0, 16) : timeStr
    },
    async cancelMatter(matterId) {
      if (!confirm('确定要取消此事项吗？')) return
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
    },
    toggleSelectAll(e) {
      if (e.target.checked) this.filteredList.forEach(m => this.selectedIds.add(m.matterId))
      else this.selectedIds.clear()
      this.selectedIds = new Set(this.selectedIds)
    },
    /** 批量完成：仅对待完成事项生效，自动过滤已取消/已完成 */
    async batchComplete() {
      const ids = [...this.selectedIds].filter(id => {
        const m = this.matterList.find(x => x.matterId === id)
        return m && m.matterDelete === 0
      })
      if (ids.length === 0) { toast.info('选中的事项中没有待完成的'); return }
      if (!confirm(`确定批量完成 ${ids.length} 个事项吗？`)) return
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
      if (!confirm(`确定批量取消 ${ids.length} 个事项吗？`)) return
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
      if (!confirm(`永久删除 ${ids.length} 个事项？不可恢复！`)) return
      try {
        const res = await api.batchHardDeleteMatter(ids)
        if (res.code === 200) { toast.success(res.message); this.selectedIds.clear(); this.loadMatters() }
        else toast.error(res.message || '操作失败')
      } catch (e) { toast.error('操作失败') }
    },
    async hardDeleteMatter(matterId) {
      if (!confirm('永久删除后不可恢复，确定吗？')) return
      try {
        const res = await api.hardDeleteMatter(matterId)
        if (res.code === 200) { toast.success('已永久删除'); this.loadMatters() }
        else toast.error(res.message || '失败')
      } catch (e) { toast.error('操作失败') }
    },
    async completeMatter(matterId) {
      if (!confirm('确定要将此事项标记为已完成吗？')) return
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
      if (this.isMobile && this.multiSelectMode) {
        this.toggleSelect(id)
      } else {
        this.viewDetail(id)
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

/* 手机模式搜索栏单行布局 */
@media (max-width: 768px) {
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
  .table-btn {
    width: 28px;
    height: 28px;
    min-height: 28px;
  }
}
</style>