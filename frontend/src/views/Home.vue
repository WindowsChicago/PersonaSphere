<template>
  <div class="dashboard-container" ref="containerRef" v-longpress.prevent="onContainerLongPress">



    <!-- 小组件网格 -->
    <div class="widget-grid" ref="gridRef">
      <template v-for="(row, rowIdx) in widgetRows" :key="rowIdx">
        <div
          class="widget-row"
          :style="getRowStyle(rowIdx)"
          :data-row-index="rowIdx"
        >
          <WidgetWrapper
            v-for="w in row"
            :key="w.id"
            :widget="w"
            :isMobile="isMobile"
            @open-settings="openSettings"
            @remove="onWidgetRemove"
            @row-height-changed="(h) => onRowHeightChanged(rowIdx, h)"
            @drag-start="onWidgetDragStart"
            @drag-end="onWidgetDragEnd"
            @widget-swap="onWidgetSwap"
            @widget-move-to-row="onWidgetMoveToRow"
            @longpress="onWidgetLongPress"
          >
            <WeatherWidget
              v-if="w.type === 'weather'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
              @open-city-picker="onOpenCityPicker"
            />
            <StatsWidget
              v-else-if="w.type === 'stats'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
            <QuickActionsWidget
              v-else-if="w.type === 'quickActions'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
            <RecentContactsWidget
              v-else-if="w.type === 'recentContacts'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
            <UpcomingMattersWidget
              v-else-if="w.type === 'upcomingMatters'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
            <BirthdayWidget
              v-else-if="w.type === 'birthdays'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
            <GroupOverviewWidget
              v-else-if="w.type === 'groupOverview'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
            <CalendarMiniWidget
              v-else-if="w.type === 'calendarMini'"
              :settings="w.settings"
              :width-level="(isMobile ? w.mobile?.widthLevel : w.desktop?.widthLevel) || 'short'"
              :is-mobile="isMobile"
            />
          </WidgetWrapper>
        </div>
      </template>
    </div>

    <!-- 空状态：所有小组件已被删除时显示 -->
    <div v-if="widgetRows.length === 0" class="dashboard-empty">
      <div class="dashboard-empty-icon">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/>
          <rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>
        </svg>
      </div>
      <div class="dashboard-empty-title">桌面暂无小组件</div>
      <div class="dashboard-empty-desc">点击下方按钮添加小组件，长按桌面也可进入编辑模式</div>
      <button class="dashboard-empty-btn" @click="enterEditAndAdd">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
        <span>添加小组件</span>
      </button>
    </div>

    <!-- 添加小组件面板（Teleported Bottom Sheet） -->
    <AddWidgetPanel v-if="homeState.showAddPanel && homeState.editMode" @close="homeState.showAddPanel = false" @added="onWidgetAdded" />

    <!-- 设置弹窗 -->
    <SettingsDialog
      v-if="homeState.activeSettingsId"
      :widget-id="homeState.activeSettingsId"
      :origin-x="settingsOriginX"
      :origin-y="settingsOriginY"
      @close="homeState.activeSettingsId = null"
      @saved="onSettingsSaved"
    />

    <!-- 城市选择弹窗 -->
    <Transition name="modal-scale">
      <div v-if="showCityPicker && !_closingCityPicker" class="modal-overlay" :class="{ 'modal-mobile-top': isMobile }" @click.self="_closeCityPicker()">
        <div class="city-picker-card" :class="{ 'lg-glass': themeStore.themeMode === 'liquidGlass' }">
          <div class="city-picker-header">
            <span>管理城市</span>
            <button class="city-picker-close" @click="_closeCityPicker()">✕</button>
          </div>
          <div class="metro-search city-picker-search">
          <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <input
            ref="citySearchInput"
            v-model="citySearchKeyword"
            class="form-input metro-search-input"
            placeholder="搜索城市..."
            @input="onCitySearchInput"
            @focus="onCitySearchFocus"
            autofocus
          />
          <button v-if="citySearchKeyword" class="search-clear" @click="citySearchKeyword='';citySearchResults=[]">✕</button>
        </div>
        <div class="city-picker-list">
          <div v-if="!citySearchKeyword" class="city-picker-item auto-locate" :class="{ active: _weatherActiveIndex === -1 }" @click="selectAutoLocation">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/></svg>
            <div class="city-picker-info"><div class="city-picker-name">自动定位</div><div class="city-picker-district">根据IP自动获取当前位置</div></div>
            <span v-if="_weatherActiveIndex === -1" class="city-picker-check">✓</span>
          </div>
          <template v-if="!citySearchKeyword">
            <div v-for="(city, idx) in _weatherSavedCities" :key="city.adcode" class="city-picker-item saved-item" :class="{ active: _weatherActiveIndex === idx }" @click="switchToCity(idx)">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
              <div class="city-picker-info"><div class="city-picker-name">{{ city.name }}</div></div>
              <button class="city-remove-btn" @click.stop="removeWeatherCity(idx)" title="移除"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg></button>
            </div>
          </template>
          <div v-for="item in citySearchResults" :key="item.adcode" class="city-picker-item" @click="addWeatherCity(item)">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            <div class="city-picker-info"><div class="city-picker-name">{{ item.name }}</div><div class="city-picker-district">{{ item.district || '' }}</div></div>
            <span v-if="isCityInList(item.adcode)" class="city-picker-check saved">已添加</span>
          </div>
          <div v-if="citySearchKeyword && citySearchResults.length === 0 && !citySearchLoading" class="city-picker-empty">未找到匹配的城市</div>
        </div>
      </div>
    </div>
  </Transition>
  </div>
</template>

<script>
import api from '../api'
import { theme, getWeatherSettings, saveWeatherSettings } from '../store/theme'
import { widgets as ws, getWidget, getWidgetsByRow, getRowHeight, toggleEditMode, resetLayout as resetW, swapWidgets, insertWidgetAtRow, reflowRows, setRowHeight } from '../store/widgets'
import WidgetWrapper from '../components/dashboard/WidgetWrapper.vue'
import WeatherWidget from '../components/dashboard/WeatherWidget.vue'
import StatsWidget from '../components/dashboard/StatsWidget.vue'
import QuickActionsWidget from '../components/dashboard/QuickActionsWidget.vue'
import RecentContactsWidget from '../components/dashboard/RecentContactsWidget.vue'
import UpcomingMattersWidget from '../components/dashboard/UpcomingMattersWidget.vue'
import BirthdayWidget from '../components/dashboard/BirthdayWidget.vue'
import GroupOverviewWidget from '../components/dashboard/GroupOverviewWidget.vue'
import CalendarMiniWidget from '../components/dashboard/CalendarMiniWidget.vue'
import AddWidgetPanel from '../components/dashboard/AddWidgetPanel.vue'
import SettingsDialog from '../components/dashboard/SettingsDialog.vue'

export default {
  name: 'HomeView',
  components: {
    WidgetWrapper, WeatherWidget, StatsWidget,
    QuickActionsWidget, RecentContactsWidget,
    UpcomingMattersWidget, BirthdayWidget,
    GroupOverviewWidget, CalendarMiniWidget,
    AddWidgetPanel, SettingsDialog
  },
  data() {
    return {
      themeStore: theme,
      isMobile: false,
      // 拖拽状态
      dragWidgetId: null,

      showCityPicker: false,
      citySearchKeyword: '',
      citySearchResults: [],
      citySearchLoading: false,
      citySearchTimer: null,
      _weatherSavedCities: [],
      _weatherActiveIndex: -1,
      _weatherVersionSeen: 0,
      _closingCityPicker: false,
      settingsOriginX: 50,
      settingsOriginY: 50
    }
  },
  computed: {
    widgetRows() {
      return getWidgetsByRow(this.isMobile)
    },
    homeState() {
      return ws
    }
  },
  created() {
    const userId = sessionStorage.getItem('userId')
    if (!userId) { this.$router.push('/Login'); return }
    this.checkScreenSize()
    this._loadWeatherCities()
    this._weatherVersionSeen = theme._weatherVersion
  },
  mounted() {
    this._resizeHandler = () => this.checkScreenSize()
    window.addEventListener('resize', this._resizeHandler)
    // Fix 5: 移除非编辑模式下的自动重排（resize 时强行 resolveOverlaps
    // 会意外修改用户手动调整的 column 位置），改为仅当编辑模式退出时执行
  },
  beforeUnmount() {
    window.removeEventListener('resize', this._resizeHandler)
    this._detachKeyboardListener()
  },
  watch: {
    'themeStore._weatherVersion'(newVer) {
      if (newVer <= this._weatherVersionSeen) return
      this._weatherVersionSeen = newVer
      this._loadWeatherCities()
    },
    // Fix 1&2: 监听 editMode 被外部（Layout"完成"按钮）关闭时，
    // 执行组件内必要的清理和重排，避免 SettingsDialog 残留
    'homeState.editMode'(newVal, oldVal) {
      if (!newVal && oldVal) {
        this.$nextTick(() => reflowRows(this.isMobile))
      }
    }
  },
  methods: {
    checkScreenSize() {
      this.isMobile = window.innerWidth < 768
    },
    toggleEdit() {
      toggleEditMode()
      // 清理由 watcher 统一处理，避免重复
    },
    onContainerLongPress() {
      if (!ws.editMode) toggleEditMode()
    },
    onWidgetLongPress() {
      if (!ws.editMode) toggleEditMode()
    },
    resetLayout() {
      resetW()
    },
    // 空状态"添加小组件"按钮：进入编辑模式并打开添加面板
    enterEditAndAdd() {
      if (!ws.editMode) toggleEditMode()
      ws.showAddPanel = true
    },
    openSettings({ id, originX, originY }) {
      const widget = getWidget(id)
      if (widget && widget.type === 'weather') {
        this.onOpenCityPicker()
        return
      }
      ws.activeSettingsId = id
      this.settingsOriginX = originX
      this.settingsOriginY = originY
    },
    onSettingsSaved() {
      ws.activeSettingsId = null
    },
    onWidgetRemove() {
      // handled by store
    },
    onWidgetAdded(widgetType) {
      ws.showAddPanel = false
      // Fix 10: 添加后滚动到新 widget 所在位置
      this.$nextTick(() => {
        // 新增的 widget id 可能是 "type" 或 "type_timestamp"，用 type 查找
        const w = widgets.list.find(x => x.type === widgetType && x[model]?.visible)
        if (!w) return
        const model = this.isMobile ? 'mobile' : 'desktop'
        const rowIdx = w[model]?.row
        if (rowIdx == null) return
        const rows = this.$refs.gridRef?.querySelectorAll(':scope > .widget-row')
        if (!rows || !rows[rowIdx]) return
        rows[rowIdx].scrollIntoView({ block: 'center', behavior: 'smooth' })
      })
    },

    // === 拖拽排序 ===
    onWidgetDragStart(id) {
      this.dragWidgetId = id
    },
    onWidgetDragEnd() {
      this.dragWidgetId = null
    },

    onWidgetSwap(ev) {
      swapWidgets(ev.sourceId, ev.targetId, this.isMobile)
    },
    onWidgetMoveToRow(ev) {
      // Grid版：传入目标行和列，由 store 尝试放置（若列被占则自动找空闲位）
      insertWidgetAtRow(ev.sourceId, ev.rowIndex, ev.columnIndex ?? null, this.isMobile)
    },
    getRowStyle(rowIdx) {
      const row = this.widgetRows[rowIdx]
      if (!row) return {}
      const height = getRowHeight(row, this.isMobile)
      return { minHeight: height + 'px' }
    },
    onRowHeightChanged(rowIdx, height) {
      // Fix 10: 委托给 store 的统一行高设置函数，消除重复逻辑
      setRowHeight(rowIdx, height, this.isMobile, this.themeStore?.themeMode)
    },
    // 城市选择
    _loadWeatherCities() {
      const wss = getWeatherSettings()
      this._weatherSavedCities = wss.savedCities || []
      this._weatherActiveIndex = wss.activeCityIndex != null ? wss.activeCityIndex : -1
    },
    onCitySearchInput() {
      if (this.citySearchTimer) clearTimeout(this.citySearchTimer)
      const kw = this.citySearchKeyword.trim()
      if (!kw) { this.citySearchResults = []; return }
      this.citySearchTimer = setTimeout(() => this.doCitySearch(kw), 300)
    },
    async doCitySearch(kw) {
      this.citySearchLoading = true
      try {
        const res = await api.searchCity(kw)
        const data = typeof res === 'string' ? JSON.parse(res) : (res.data || res)
        this.citySearchResults = data.tips || []
      } catch(e) { this.citySearchResults = [] }
      finally { this.citySearchLoading = false }
    },
    onOpenCityPicker() {
      this.showCityPicker = true
      this.citySearchKeyword = ''
      this.citySearchResults = []
      this._loadWeatherCities()
      this._attachKeyboardListener()
    },
    _closeCityPicker() {
      this._closingCityPicker = true
      setTimeout(() => {
        this.showCityPicker = false
        this._closingCityPicker = false
        this._detachKeyboardListener()
      }, 250)
    },
    switchToCity(idx) {
      if (idx >= 0 && idx < this._weatherSavedCities.length) {
        this._weatherActiveIndex = idx
        saveWeatherSettings(this._weatherSavedCities, this._weatherActiveIndex)
      }
      this._closeCityPicker()
    },
    selectAutoLocation() {
      this._weatherActiveIndex = -1
      saveWeatherSettings(this._weatherSavedCities, -1)
      this._closeCityPicker()
    },
    onCitySearchFocus() {
      if (!this.isMobile) return
      this._scrollSearchIntoView()
    },
    _scrollSearchIntoView() {
      this.$nextTick(() => {
        setTimeout(() => {
          const el = this.$refs.citySearchInput
          if (el && this.showCityPicker) {
            el.scrollIntoView({ block: 'center', behavior: 'smooth' })
          }
        }, 350)
      })
    },
    _attachKeyboardListener() {
      if (!this.isMobile || !window.visualViewport) return
      this._onViewportResize = () => {
        if (this.showCityPicker) {
          this._scrollSearchIntoView()
        }
      }
      window.visualViewport.addEventListener('resize', this._onViewportResize)
    },
    _detachKeyboardListener() {
      if (this._onViewportResize && window.visualViewport) {
        window.visualViewport.removeEventListener('resize', this._onViewportResize)
        this._onViewportResize = null
      }
    },
    addWeatherCity(item) {
      if (this.isCityInList(item.adcode)) {
        const idx = this._weatherSavedCities.findIndex(c => c.adcode === item.adcode)
        this.switchToCity(idx)
        return
      }
      this._weatherSavedCities.push({ name: item.name, adcode: item.adcode })
      this._weatherActiveIndex = this._weatherSavedCities.length - 1
      saveWeatherSettings(this._weatherSavedCities, this._weatherActiveIndex)
      this._closeCityPicker()
      this.citySearchKeyword = ''
      this.citySearchResults = []
    },
    removeWeatherCity(idx) {
      this._weatherSavedCities.splice(idx, 1)
      if (this._weatherActiveIndex >= this._weatherSavedCities.length) {
        this._weatherActiveIndex = this._weatherSavedCities.length > 0 ? this._weatherSavedCities.length - 1 : -1
      }
      saveWeatherSettings(this._weatherSavedCities, this._weatherActiveIndex)
    },
    isCityInList(adcode) {
      return this._weatherSavedCities.some(c => c.adcode === adcode)
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 20px;
  position: relative;
}


.widget-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.widget-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  align-items: stretch;
  min-height: 80px;
  position: relative;
  transition: background 0.2s, border-color 0.2s;
}
.widget-row.drag-over {
  background: var(--theme-primary-glass);
  outline: 2px solid var(--theme-primary);
  outline-offset: -2px;
  border-radius: 0;
  min-height: 100px;
}

/* ── 空状态 ── */
.dashboard-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 64px 24px;
  text-align: center;
  min-height: 300px;
}
.dashboard-empty-icon {
  width: 72px;
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--bg-card-alt);
  color: var(--text-muted);
  margin-bottom: 20px;
}
.dashboard-empty-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}
.dashboard-empty-desc {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 28px;
  max-width: 280px;
  line-height: 1.5;
}
.dashboard-empty-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 24px;
  border: none;
  border-radius: 0;
  background: var(--theme-primary);
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.15s;
}
.dashboard-empty-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}
.dashboard-empty-btn:active {
  transform: scale(0.97);
}
/* 添加面板动画已移至 AddWidgetPanel.vue 自管理 */
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.35);
}
.modal-overlay.modal-mobile-top {
  align-items: flex-start;
  padding-top: 12vh;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}
.city-picker-card {
  width: 380px;
  max-width: 90vw;
  max-height: 70vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
}
.city-picker-card.lg-glass {
  border-radius: 28px;
  background: rgba(255,255,255,0.72);
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale))) saturate(200%);
  border: 1px solid rgba(255,255,255,0.5);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), 0 8px 40px rgba(0,0,0,0.1);
}
.city-picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}
.city-picker-close {
  background: none;
  border: none;
  font-size: 18px;
  cursor: pointer;
  padding: 0 4px;
  line-height: 1;
  color: var(--text-muted);
}
.city-picker-search { margin: 12px 16px; flex-shrink: 0; }
.city-picker-search.metro-search {
  position: relative;
  display: flex;
  align-items: center;
}
.city-picker-search .search-icon {
  position: absolute;
  left: 10px;
  width: 16px;
  height: 16px;
  color: #aaa;
  pointer-events: none;
  z-index: 1;
}
.city-picker-search .metro-search-input { padding-left: 32px !important; padding-right: 32px !important; }
.city-picker-search .search-clear {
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
.city-picker-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px 8px;
}
.city-picker-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  cursor: pointer;
  transition: background 0.15s ease;
  color: var(--text-primary);
}
.city-picker-item:hover { background: var(--bg-card-alt); }
.city-picker-item.auto-locate { padding-bottom: 14px; }
.city-picker-item.active { background: var(--theme-primary-glass); }
.city-picker-info { flex: 1; min-width: 0; }
.city-picker-name { font-size: 14px; font-weight: 500; }
.city-picker-district { font-size: 12px; margin-top: 1px; color: var(--text-muted); }
.city-picker-check { font-weight: 700; font-size: 16px; flex-shrink: 0; color: var(--theme-primary); }
.city-picker-empty { text-align: center; padding: 30px 0; font-size: 13px; color: var(--text-muted); }
.city-picker-item.saved-item { justify-content: space-between; }
.city-remove-btn {
  background: none; border: none; color: var(--text-muted); cursor: pointer;
  padding: 8px; display: flex; align-items: center; border-radius: 50%;
  transition: color 0.15s, background 0.15s;
}
.city-remove-btn:hover { color: #ea4335; background: rgba(234,67,53,0.08); }
@media (max-width: 768px) {
  .dashboard-container { padding: 12px 12px 80px; }
  .dashboard-title { font-size: 18px; }
  .widget-grid { gap: 10px; }
  .widget-row {
    gap: 10px;
    grid-template-columns: repeat(2, 1fr);
  }
  .edit-toolbar { padding: 8px 10px; gap: 6px; }
  .edit-toolbar-btn { padding: 6px 10px; font-size: 11px; }
  .add-panel-container { right: 12px; bottom: 80px; }
}
@media (max-width: 480px) {
  .dashboard-container { padding: 10px 8px 70px; }
}
</style>

<style>
/* ── 深色模式（非 scoped）── */
.dark-mode .edit-entry-btn.lg-glass-btn {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  color: #ccc;
}
.dark-mode .edit-entry-btn.lg-glass-btn:hover {
  background: rgba(255,255,255,0.1);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}
.dark-mode .edit-toolbar.lg-glass {
  background: rgba(28,28,32,0.8);
  border-color: rgba(255,255,255,0.06);
}
.dark-mode .city-picker-card.lg-glass {
  background: rgba(28,28,32,0.82);
  border-color: rgba(255,255,255,0.08);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 8px 40px rgba(0,0,0,0.5);
}
.theme-liquid-glass .widget-row.drag-over {
  border-radius: 28px;
}
.theme-liquid-glass .dashboard-empty-icon {
  background: var(--card-bg);
  backdrop-filter: var(--card-backdrop);
  border: 1px solid var(--card-border);
}
.theme-liquid-glass .dashboard-empty-btn {
  border-radius: 24px;
  background: var(--theme-primary);
  box-shadow: 0 4px 16px var(--theme-primary-glow);
}

/* ============================================
   城市选择弹窗缩放动画
   ============================================ */
.modal-scale-enter-active {
  animation: overlay-fade-in 0.25s ease-out;
}
.modal-scale-leave-active {
  animation: overlay-fade-in 0.2s ease-in reverse;
}
.modal-scale-enter-active .city-picker-card {
  animation: lg-dock-expand 0.4s cubic-bezier(0.32, 0.72, 0, 1) both;
}
.modal-scale-leave-active .city-picker-card {
  animation: lg-dock-shrink 0.22s cubic-bezier(0.55, 0.06, 0.68, 0.19) both;
}
</style>
