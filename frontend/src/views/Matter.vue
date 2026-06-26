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

        <!-- 手机端排序栏 -->
        <div v-if="isMobile" class="mobile-sort-bar">
          <select v-model="sortKey" class="form-select" @change="sortAsc=true">
            <option value="matterTime">按时间</option>
            <option value="ctName">按联系人</option>
            <option value="matter">按内容</option>
            <option value="matterDelete">按状态</option>
          </select>
          <button class="btn btn-sm btn-secondary" @click="sortAsc=!sortAsc">{{ sortAsc ? '↑ 升序' : '↓ 降序' }}</button>
        </div>

        <!-- 桌面端批量操作栏 -->
        <Transition name="batch-slide">
          <div v-if="!isMobile && selectedCount > 0" class="batch-bar">
            <span>已选 <b>{{ selectedCount }}</b> 个</span>
            <button v-if="hasSelectedPending" class="btn btn-success btn-sm" @click="batchComplete"><span v-html="$icons.complete"></span> 批量完成</button>
            <button v-if="hasSelectedPending" class="btn btn-warning btn-sm" @click="batchCancel"><span v-html="$icons.cancel"></span> 批量取消</button>
            <button v-if="hasSelectedDone" class="btn btn-danger btn-sm" @click="batchHardDelete"><span v-html="$icons.trash"></span> 批量删除</button>
            <button class="btn btn-secondary btn-sm" @click="selectedIds.clear();selectedIds=new Set()"><span v-html="$icons.deselect"></span> 取消选择</button>
          </div>
        </Transition>

        <!-- 桌面端：表格视图 -->
        <div v-if="!isMobile" class="table-container">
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

        <!-- 手机端：卡片列表视图 -->
        <div v-if="isMobile" class="mobile-card-list">
          <div v-if="filteredList.length === 0" class="mobile-empty">暂无事项数据</div>
          <div
            v-for="item in filteredList"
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
                <span v-if="item.matterDelete === 0" class="badge badge-pending">待完成</span>
                <span v-else-if="item.matterDelete === 1" class="badge badge-cancelled">已取消</span>
                <span v-else-if="item.matterDelete === 2" class="badge badge-done">已完成</span>
              </div>
            </div>
            <div class="mc-actions" @click.stop>
              <button
                v-if="item.matterDelete === 0"
                class="mc-btn mc-btn-complete"
                @click="completeMatter(item.matterId)"
                title="完成"
              ><span v-html="$icons.complete"></span></button>
              <button
                v-if="item.matterDelete === 0"
                class="mc-btn mc-btn-cancel"
                @click="cancelMatter(item.matterId)"
                title="取消"
              ><span v-html="$icons.cancel"></span></button>
              <button
                v-if="item.matterDelete !== 0"
                class="mc-btn mc-btn-delete"
                @click="hardDeleteMatter(item.matterId)"
                title="删除"
              ><span v-html="$icons.trash"></span></button>
            </div>
          </div>
        </div>
      </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { setMultiSelectBar, hideMultiSelectBar } from '../store/multiSelect'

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
    hideMultiSelectBar()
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
      }, 300)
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
      hideMultiSelectBar()
      if (this._onPopState) {
        window.removeEventListener('popstate', this._onPopState)
        this._onPopState = null
        if (!this._fromPopState) {
          history.back()
        }
      }
    },
    syncMultiSelectBar() {
      if (!this.isMobile) { hideMultiSelectBar(); return }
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
            { label: '批量删除', icon: this.$icons.trash, variant: 'btn-danger', handler: () => this.batchHardDelete(), condition: this.hasSelectedDone }
          ]
        })
      } else {
        hideMultiSelectBar()
      }
    }
  },
  watch: {
    selectedCount(val) {
      if (this.isMobile && this.multiSelectMode && val === 0) {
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
  border: 1px solid rgba(255,255,255,0.18);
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
  border-top-color: rgba(255,255,255,0.06);
  border-right-color: rgba(255,255,255,0.06);
  border-bottom-color: rgba(255,255,255,0.06);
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


</style>