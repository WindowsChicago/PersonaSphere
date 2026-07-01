<template>
  <div class="stats-widget" ref="widgetRef">
    <div class="section-title">
      <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><path d="M18 20V10"/><path d="M12 20V4"/><path d="M6 20v-6"/></svg>统计面板</span>
      <button class="btn btn-sm btn-outline" @click.stop="openFolder">全部</button>
    </div>
    <div v-if="allStats.length === 0" class="empty-hint">暂无数据~</div>
    <div v-else class="stats-grid" :style="gridStyle">
      <div
        v-for="s in visibleStats"
        :key="s.key"
        class="stat-item"
        :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
        @click="navigateStat(s.key)"
        title="点击查看详情"
      >
        <div class="stat-icon" :class="['stat-' + s.key, { 'lg-rounded': themeStore.themeMode === 'liquidGlass' }]" :style="{ background: s.color }">
          <svg v-if="s.key==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
          <svg v-else-if="s.key==='favorites'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
          <svg v-else-if="s.key==='pending'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
          <svg v-else-if="s.key==='today'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
          <svg v-else-if="s.key==='completed'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
          <svg v-else-if="s.key==='blocked'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <!-- 悬浮覆盖层（二级菜单） -->
    <Teleport to="body">
      <Transition name="folder-expand">
        <div v-if="folderOpen" class="folder-overlay" @click.self="closeFolder">
          <div
            class="folder-card"
            :class="{ 'lg-glass-folder': themeStore.themeMode === 'liquidGlass' }"
            ref="folderCardRef"
            @click.stop
          >
            <div class="folder-header">
              <span class="folder-title">统计面板</span>
              <div class="folder-header-actions">
                <button class="folder-settings-btn" @click="goToSettings" title="组件设置">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/>
                  </svg>
                </button>
                <button class="folder-close-btn" @click="closeFolder" title="关闭">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
                  </svg>
                </button>
              </div>
            </div>
            <div class="folder-stats-grid" :style="{ gridTemplateColumns: `repeat(${folderCols}, 1fr)` }">
              <div
                v-for="s in allStats"
                :key="s.key"
                class="stat-item folder-stat-item"
                :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
                @click="navigateStat(s.key)"
              >
                <div class="stat-icon" :class="['stat-' + s.key, { 'lg-rounded': themeStore.themeMode === 'liquidGlass' }]" :style="{ background: s.color }">
                  <svg v-if="s.key==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
                  <svg v-else-if="s.key==='favorites'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
                  <svg v-else-if="s.key==='pending'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
                  <svg v-else-if="s.key==='today'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                  <svg v-else-if="s.key==='completed'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                  <svg v-else-if="s.key==='blocked'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ s.value }}</div>
                  <div class="stat-label">{{ s.label }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script>
import api from '../../api'
import { theme } from '../../store/theme'

export default {
  name: 'StatsWidget',
  props: {
    settings: { type: Object, default: () => ({ visibleCapsules: [], capsuleOrder: [] }) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    return {
      themeStore: theme,
      userId: '',
      statsCards: [],
      availableHeight: 0,
      titleHeight: 0,
      resizeObserver: null,
      folderOpen: false
    }
  },
  computed: {
    visibleCapsules() {
      const order = this.settings?.capsuleOrder || []
      const visible = this.settings?.visibleCapsules || []
      if (order.length > 0) {
        return order.filter(k => visible.includes(k))
      }
      return visible.length > 0 ? visible : this.allStats.map(s => s.key)
    },
    allStats() {
      const order = this.visibleCapsules
      const cardMap = {}
      this.statsCards.forEach(s => { cardMap[s.key] = s })
      return order.map(k => cardMap[k]).filter(Boolean)
    },
    columnsPerRow() {
      if (this.isMobile) return 2
      const map = { short: 2, medium: 3, long: 6 }
      return map[this.widthLevel] || 2
    },
    folderCols() {
      if (this.isMobile) return 2
      const n = this.allStats.length
      if (n <= 4) return 2
      if (n <= 6) return 3
      return 4
    },
    gridStyle() {
      return {
        gridTemplateColumns: `repeat(${this.columnsPerRow}, 1fr)`
      }
    },
    maxVisibleCount() {
      if (this.availableHeight <= 0 || this.titleHeight <= 0) return this.columnsPerRow
      const btnHeight = 42
      const gap = 10
      const availableForItems = this.availableHeight - this.titleHeight - 6
      if (availableForItems <= 0) return this.columnsPerRow
      const rows = Math.max(1, Math.floor((availableForItems + gap) / (btnHeight + gap)))
      return Math.max(this.columnsPerRow, rows * this.columnsPerRow)
    },
    visibleStats() {
      return this.allStats.slice(0, this.maxVisibleCount)
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    this.loadStats()
  },
  mounted() {
    this.$nextTick(() => {
      this.measureSizes()
      this.setupResizeObserver()
    })
    document.addEventListener('keydown', this.onKeyDown)
  },
  beforeUnmount() {
    if (this.resizeObserver) {
      this.resizeObserver.disconnect()
      this.resizeObserver = null
    }
    document.removeEventListener('keydown', this.onKeyDown)
    document.removeEventListener('click', this.onDocumentClick)
  },
  methods: {
    navigateStat(key) {
      const map = { contacts: '/ContactList', favorites: '/ContactList', pending: '/Matter', today: '/Matter', completed: '/Matter', blocked: '/BlackCtList' }
      const path = map[key]
      if (path) this.$router.push(path)
    },
    async loadStats() {
      try {
        const res = await api.getStats(this.userId)
        if (res.code === 200) {
          const d = res.data
          this.statsCards = [
            { key: 'contacts',  label: '联系人',   value: d.activeContacts || 0,    color: '#e3f2fd' },
            { key: 'favorites', label: '收藏',     value: d.favoriteContacts || 0,  color: '#fff8e1' },
            { key: 'pending',   label: '待办事项', value: d.pendingMatters || 0,    color: '#fff3e0' },
            { key: 'today',     label: '今日事项', value: d.todayMatters || 0,      color: '#fce4ec' },
            { key: 'completed', label: '已完成',   value: d.completedMatters || 0,  color: '#e8f5e9' },
            { key: 'blocked',   label: '黑名单',   value: d.blockedContacts || 0,   color: '#f3e5f5' }
          ]
        }
      } catch(e) { /* ignore */ }
    },
    measureSizes() {
      const widget = this.$refs.widgetRef
      if (!widget) return
      const titleEl = widget.querySelector('.section-title')
      if (titleEl) {
        this.titleHeight = titleEl.getBoundingClientRect().height + 14
      }
      this.availableHeight = widget.getBoundingClientRect().height
    },
    setupResizeObserver() {
      const widget = this.$refs.widgetRef
      if (!widget) return
      this.resizeObserver = new ResizeObserver(entries => {
        for (const entry of entries) {
          this.availableHeight = entry.contentRect.height
          const titleEl = widget.querySelector('.section-title')
          if (titleEl) {
            this.titleHeight = titleEl.getBoundingClientRect().height + 14
          }
        }
      })
      this.resizeObserver.observe(widget)
    },
    openFolder() {
      this.folderOpen = true
      document.addEventListener('click', this.onDocumentClick)
    },
    closeFolder() {
      this.folderOpen = false
      document.removeEventListener('click', this.onDocumentClick)
    },
    onDocumentClick(e) {
      if (!this.folderOpen) return
      const el = this.$refs.folderCardRef
      if (el && !el.contains(e.target)) {
        this.closeFolder()
      }
    },
    onKeyDown(e) {
      if (e.key === 'Escape' && this.folderOpen) {
        this.closeFolder()
      }
    },
    goToSettings() {
      this.closeFolder()
      let parent = this.$parent
      while (parent) {
        if (typeof parent.openSettings === 'function') {
          parent.openSettings()
          return
        }
        parent = parent.$parent
      }
    }
  }
}
</script>

<style scoped>
.stats-widget {
  height: 100%;
  display: flex;
  flex-direction: column;
  cursor: default;
  position: relative;
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
}
.empty-hint {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
  padding: 20px 0;
}
.stats-grid {
  display: grid;
  gap: 10px;
}
.stat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: var(--bg-card-alt);
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.3s;
}
.stat-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.stat-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #1565c0;
  border-radius: 0;
}
.stat-icon.stat-contacts  { color: #1565c0; }
.stat-icon.stat-favorites { color: #f9a825; }
.stat-icon.stat-pending   { color: #e65100; }
.stat-icon.stat-today     { color: #c62828; }
.stat-icon.stat-completed { color: #2e7d32; }
.stat-icon.stat-blocked   { color: #7b1fa2; }
.stat-info { min-width: 0; }
.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #1a73e8;
  line-height: 1.2;
}
.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
  white-space: nowrap;
}

/* 液态玻璃圆角 */
.lg-rounded.stat-item {
  border-radius: 20px;
}
.lg-rounded.stat-icon {
  border-radius: 14px;
  background: rgba(255,255,255,0.38) !important;
  border: 1px solid rgba(255,255,255,0.5);
  background-clip: padding-box;
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), inset 0 -1px 0 rgba(0,0,0,0.03), 0 2px 10px rgba(0,0,0,0.06);
  transition: all 0.3s cubic-bezier(0.22, 0.61, 0.36, 1);
}

/* 文件夹覆盖层 */
.folder-overlay {
  position: fixed; inset: 0; z-index: 10000;
  display: flex; align-items: center; justify-content: center;
  background: rgba(0,0,0,0.35); backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}
.folder-card {
  background: var(--bg-card,#fff); border-radius: 20px; padding: 24px;
  min-width: 320px; max-width: 500px; width: 90vw;
  box-shadow: 0 20px 60px rgba(0,0,0,0.25), 0 0 0 1px rgba(255,255,255,0.06) inset;
  animation: folder-in 0.3s cubic-bezier(0.16,1,0.3,1);
  max-height: 80vh; display: flex; flex-direction: column;
}
.folder-card.lg-glass-folder {
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(32px); -webkit-backdrop-filter: blur(32px);
  border: 1px solid rgba(255,255,255,0.25);
}
.folder-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 14px; padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color,rgba(0,0,0,0.08));
  flex-shrink: 0;
}
.folder-title {
  font-size: 17px; font-weight: 700; color: var(--text-primary,#1a1a2e);
}
.folder-header-actions { display: flex; align-items: center; gap: 4px; }
.folder-close-btn, .folder-settings-btn {
  background: none; border: none; color: var(--text-muted,#999);
  cursor: pointer; padding: 6px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  transition: background 0.2s, color 0.2s;
}
.folder-close-btn:hover { background: rgba(0,0,0,0.06); color: var(--text-primary); }
.folder-settings-btn:hover { background: rgba(0,0,0,0.06); color: var(--theme-primary,#1a73e8); }
.folder-stats-grid {
  display: grid;
  gap: 8px;
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;
}
.folder-stat-item {
  border-radius: 12px;
}
.folder-stat-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
@keyframes folder-in {
  from { opacity: 0; transform: scale(0.92) translateY(12px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
@media (max-width: 768px) {
  .stats-grid { gap: 8px; }
  .stat-item { padding: 8px 10px; }
  .stat-icon { width: 36px; height: 36px; }
  .stat-value { font-size: 20px; }
}
</style>

<style>
/* ── Metro 主题：文件夹卡片 ── */
.theme-metro .folder-card {
  border-radius: 0 !important;
  border: 2px solid var(--theme-primary) !important;
  box-shadow: none !important;
  background: var(--bg-card,#fff) !important;
}
.theme-metro .folder-card.lg-glass-folder {
  background: var(--bg-card,#fff) !important;
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
}
.theme-metro .folder-close-btn,
.theme-metro .folder-settings-btn {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
  background: transparent !important;
}
.theme-metro .folder-close-btn:hover,
.theme-metro .folder-settings-btn:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
  border-color: var(--theme-primary) !important;
}
.theme-metro .folder-header {
  border-bottom-color: var(--theme-primary) !important;
}
.theme-metro .folder-footer-btn {
  border-radius: 0 !important;
}
.theme-metro .folder-stat-item {
  border-radius: 0 !important;
}
.theme-metro .folder-stat-item:hover {
  border-left: 3px solid var(--theme-primary);
  padding-left: 11px;
}

/* 液态玻璃统计图标 — 深色模式（非 scoped） */
.theme-liquid-glass.dark-mode .lg-rounded.stat-icon {
  background: rgba(255,255,255,0.08) !important;
  border-color: rgba(255,255,255,0.1);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.05), inset 0 -1px 0 rgba(0,0,0,0.35), 0 2px 10px rgba(0,0,0,0.25);
}

/* 液态玻璃主题：文件夹按钮 */
.theme-liquid-glass .folder-close-btn,
.theme-liquid-glass .folder-settings-btn {
  background: rgba(255,255,255,0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: var(--text-secondary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.6), 0 2px 8px rgba(0,0,0,0.05);
}
.theme-liquid-glass .folder-close-btn:hover {
  background: rgba(255,255,255,0.5);
  color: var(--text-primary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), 0 4px 16px rgba(0,0,0,0.08);
}
.theme-liquid-glass .folder-settings-btn:hover {
  background: var(--theme-primary-glass);
  color: var(--theme-primary);
}
.theme-liquid-glass.dark-mode .folder-close-btn,
.theme-liquid-glass.dark-mode .folder-settings-btn {
  background: rgba(255,255,255,0.06);
  color: var(--text-secondary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 2px 8px rgba(0,0,0,0.3);
}
.theme-liquid-glass.dark-mode .folder-close-btn:hover {
  background: rgba(255,255,255,0.1);
  color: var(--text-primary);
}
.theme-liquid-glass.dark-mode .folder-settings-btn:hover {
  background: rgba(255,255,255,0.1);
  color: var(--theme-primary);
}
</style>
