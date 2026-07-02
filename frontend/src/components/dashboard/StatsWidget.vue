<template>
  <div class="stats-widget" ref="widgetRef" @click="onWidgetClick">
    <div class="section-title">
      <span>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:5px;">
          <path d="M18 20V10"/><path d="M12 20V4"/><path d="M6 20v-6"/>
        </svg>
        统计面板
      </span>
      <button class="btn btn-sm btn-outline" @click.stop="openFolder">更多</button>
    </div>
    <div v-if="allStats.length === 0" class="empty-hint">暂无数据~</div>
    <div v-else class="stats-row" ref="gridRef" :style="gridStyle">
      <button
        v-for="s in visibleStats"
        :key="s.key"
        class="stat-capsule"
        :class="`capsule-${s.key}`"
        @click.stop="navigateStat(s.key)"
      >
        <span class="capsule-value">{{ s.value }}</span>
        <span class="capsule-label">{{ s.label }}</span>
      </button>
    </div>

    <!-- 二级界面：文件夹覆盖层 -->
    <Teleport to="body">
      <Transition name="folder-expand">
        <div v-if="folderOpen" class="folder-overlay" @click.self="closeFolder">
          <div
            class="folder-card"
            :class="{ 'lg-glass-folder': themeStore.themeMode === 'liquidGlass' }"
            :style="folderOriginStyle"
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
                <button class="folder-close-btn" @click="closeFolder">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
                  </svg>
                </button>
              </div>
            </div>
            <div class="folder-grid" :style="{ gridTemplateColumns: `repeat(${folderColumns}, 1fr)` }">
              <button
                v-for="s in allStats"
                :key="s.key"
                class="stat-capsule folder-capsule"
                :class="`capsule-${s.key}`"
                @click="navigateStat(s.key)"
              >
                <span class="capsule-icon">
                  <svg v-if="s.key==='contacts'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
                  <svg v-else-if="s.key==='favorites'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
                  <svg v-else-if="s.key==='pending'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>
                  <svg v-else-if="s.key==='today'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                  <svg v-else-if="s.key==='completed'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>
                  <svg v-else-if="s.key==='blocked'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
                </span>
                <span class="capsule-value">{{ s.value }}</span>
                <span class="capsule-label">{{ s.label }}</span>
              </button>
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
      folderOpen: false,
      folderOriginStyle: {}
    }
  },
  computed: {
    visibleCapsules() {
      const order = this.settings?.capsuleOrder || []
      const visible = this.settings?.visibleCapsules || []
      if (order.length > 0) return order.filter(k => visible.includes(k))
      return visible.length > 0 ? visible : this.allStatsKeys
    },
    allStatsKeys() {
      return ['contacts', 'favorites', 'pending', 'today', 'completed', 'blocked']
    },
    allStats() {
      const order = this.visibleCapsules
      const map = {}
      this.statsCards.forEach(s => { map[s.key] = s })
      return order.map(k => map[k]).filter(Boolean)
    },
    columnsPerRow() {
      if (this.isMobile) {
        // 手机：半档1列，全档3列
        return this.widthLevel === 'short' ? 1 : 3
      }
      // 桌面：短档2列，中档3列，长档8列
      const map = { short: 2, medium: 3, long: 8 }
      return map[this.widthLevel] || 2
    },
    folderColumns() {
      if (this.isMobile) return 2
      const n = this.allStats.length
      if (n <= 4) return 2
      if (n <= 6) return 3
      return 4
    },
    gridStyle() {
      return { gridTemplateColumns: `repeat(${this.columnsPerRow}, 1fr)` }
    },
    maxVisibleCount() {
      if (this.availableHeight <= 0 || this.titleHeight <= 0) return this.allStats.length
      const btnHeight = 80
      const gap = 8
      const availableForBtns = this.availableHeight - this.titleHeight
      if (availableForBtns <= 0) return this.columnsPerRow
      const rows = Math.floor((availableForBtns + gap) / (btnHeight + gap))
      return Math.max(this.columnsPerRow, rows * this.columnsPerRow)
    },
    visibleStats() {
      return this.allStats.slice(0, this.maxVisibleCount)
    },
    hiddenCount() {
      return this.allStats.length - this.visibleStats.length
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
      this.closeFolder()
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
            { key: 'contacts',  label: '联系人',   value: d.activeContacts || 0 },
            { key: 'favorites', label: '收藏',     value: d.favoriteContacts || 0 },
            { key: 'pending',   label: '待办事项', value: d.pendingMatters || 0 },
            { key: 'today',     label: '今日事项', value: d.todayMatters || 0 },
            { key: 'completed', label: '已完成',   value: d.completedMatters || 0 },
            { key: 'blocked',   label: '黑名单',   value: d.blockedContacts || 0 }
          ]
        }
      } catch(e) { /* ignore */ }
    },
    measureSizes() {
      const widget = this.$refs.widgetRef
      const grid = this.$refs.gridRef
      if (!widget || !grid) return
      const titleEl = widget.querySelector('.section-title')
      if (titleEl) {
        this.titleHeight = titleEl.getBoundingClientRect().height + 10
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
            this.titleHeight = titleEl.getBoundingClientRect().height + 10
          }
        }
      })
      this.resizeObserver.observe(widget)
    },
    onWidgetClick(e) {
      if (this.hiddenCount > 0 && !this.folderOpen) {
        e.stopPropagation()
        this.openFolder(e)
      }
    },
    openFolder(e) {
      // 重置旧的 origin 样式，防止上一次打开的值污染本次动画起始点
      this.folderOriginStyle = {}
      this.folderOpen = true
      // 使用小组件卡片的中心作为缩放动画起始点，而非按钮点击位置
      const widgetEl = this.$refs.widgetRef
      if (widgetEl) {
        const rect = widgetEl.getBoundingClientRect()
        this._captureOrigin(rect.left + rect.width / 2, rect.top + rect.height / 2)
      }
      document.addEventListener('click', this.onDocumentClick)
    },
    _captureOrigin(cx, cy) {
      // 使用 requestAnimationFrame 替代 $nextTick，确保在浏览器绘制前设置 transform-origin
      this.$nextTick(() => {
        requestAnimationFrame(() => {
          const card = this.$refs.folderCardRef
          if (!card) return
          const rect = card.getBoundingClientRect()
          const ox = ((cx - rect.left) / rect.width * 100).toFixed(2)
          const oy = ((cy - rect.top) / rect.height * 100).toFixed(2)
          this.folderOriginStyle = {
            '--folder-origin-x': ox + '%',
            '--folder-origin-y': oy + '%'
          }
        })
      })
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
    },
    onKeyDown(e) {
      if (e.key === 'Escape' && this.folderOpen) {
        this.closeFolder()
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
  padding: 14px 0;
}
.stats-row {
  display: grid;
  gap: 8px;
}

/* ── 统计胶囊（通知中心卡片风格）── */
.stat-capsule {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  width: 100%;
  padding: 18px 8px 14px;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  font-family: inherit;
  background: var(--bg-card-alt, rgba(0,0,0,0.02));
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  min-height: 68px;
  box-sizing: border-box;
  position: relative;
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}
/* 顶部彩色边条 */
.stat-capsule::before {
  content: '';
  position: absolute;
  top: 0;
  left: 20%;
  right: 20%;
  height: 3px;
  border-radius: 0 0 3px 3px;
  pointer-events: none;
}
.capsule-contacts::before   { background: #1a73e8; }
.capsule-favorites::before  { background: #f9a825; }
.capsule-pending::before    { background: #e65100; }
.capsule-today::before      { background: #c62828; }
.capsule-completed::before  { background: #2e7d32; }
.capsule-blocked::before    { background: #7b1fa2; }

.stat-capsule:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.1);
}
.stat-capsule:active {
  transform: translateY(0) scale(0.97);
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
}

.capsule-contacts .capsule-value   { color: #1a73e8; }
.capsule-favorites .capsule-value  { color: #f9a825; }
.capsule-pending .capsule-value    { color: #e65100; }
.capsule-today .capsule-value      { color: #c62828; }
.capsule-completed .capsule-value  { color: #2e7d32; }
.capsule-blocked .capsule-value    { color: #7b1fa2; }

.capsule-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: -0.5px;
  font-variant-numeric: tabular-nums;
  font-feature-settings: "tnum" 1;
  transition: color 0.2s;
}
.capsule-label {
  font-size: 12px;
  font-weight: 400;
  color: var(--text-secondary);
  line-height: 1.3;
  white-space: nowrap;
  margin-top: 2px;
}

/* ── 文件夹覆盖层（同快捷操作）── */
.folder-overlay {
  position: fixed; inset: 0; z-index: 10000;
  display: flex; align-items: center; justify-content: center;
  background: rgba(0,0,0,0.35); backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}
.folder-card {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 16px 20px;
  min-width: 280px; max-width: 460px; width: 90vw;
  animation: folder-in 0.3s cubic-bezier(0.16,1,0.3,1);
  max-height: 80vh; overflow-y: auto;
}
.folder-card.lg-glass-folder {
  position: relative;
  background: rgba(255,255,255,calc(0.58 * var(--glass-opacity-scale)));
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  border-radius: 28px !important;
  border: 1px solid transparent !important;
  background-clip: padding-box;
  overflow: visible;
  box-shadow:
    0 8px 56px rgba(0,0,0,0.06),
    0 2px 8px rgba(0,0,0,0.03),
    inset 0 1px 0 rgba(255,255,255,0.95),
    inset 1px 0 0 rgba(255,255,255,0.45),
    inset 0 -1px 0 rgba(0,0,0,0.03),
    inset -1px 0 0 rgba(0,0,0,0.015);
  transition: transform 0.5s cubic-bezier(0.22, 0.61, 0.36, 1),
              box-shadow 0.5s cubic-bezier(0.22, 0.61, 0.36, 1);
  transform: translateZ(0);
  will-change: transform;
}
.folder-card.lg-glass-folder > * {
  position: relative;
  z-index: 2;
}
.folder-card.lg-glass-folder::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 28px;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255,255,255,0.75) 0%,
    rgba(255,255,255,0.35) 20%,
    rgba(255,255,255,0.06) 45%,
    rgba(0,0,0,0.04) 70%,
    rgba(0,0,0,0.1) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
.folder-card.lg-glass-folder::after {
  content: '';
  position: absolute;
  top: -25%;
  left: 8%;
  width: 50%;
  height: 80%;
  background: radial-gradient(ellipse at center,
    rgba(255,255,255,0.3) 0%,
    rgba(255,255,255,0.08) 35%,
    transparent 65%);
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
  transform: rotate(-6deg);
}
.folder-header {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 18px; padding-bottom: 12px;
}
.folder-title {
  font-size: 17px; font-weight: 700; color: var(--text-primary,#1a1a2e);
}
.folder-header-actions { display: flex; align-items: center; gap: 4px; }
.folder-settings-btn, .folder-close-btn {
  background: none; border: none; color: var(--text-muted,#999);
  cursor: pointer; padding: 6px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  transition: background 0.2s, color 0.2s;
}
.folder-settings-btn:hover { background: rgba(0,0,0,0.06); color: var(--theme-primary,#1a73e8); }
.folder-close-btn:hover { background: rgba(0,0,0,0.06); color: var(--text-primary); }
.folder-grid {
  display: grid;
  gap: 10px;
}
.folder-capsule {
  flex-direction: row;
  padding: 12px 16px;
  font-size: 13px;
  border-radius: 14px;
  gap: 10px;
  min-height: 48px;
  background: var(--bg-card-alt, rgba(0,0,0,0.02));
  box-shadow: 0 1px 3px rgba(0,0,0,0.06);
  border: none;
}
.folder-capsule::before {
  display: none;
}
.folder-capsule:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.1);
}
.folder-capsule:active {
  transform: scale(0.97);
}
.folder-capsule .capsule-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  flex-shrink: 0;
  opacity: 0.7;
}
.folder-capsule .capsule-icon svg {
  display: block;
  width: 18px;
  height: 18px;
}
.folder-capsule .capsule-value {
  font-size: 20px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  font-feature-settings: "tnum" 1;
}
.folder-capsule .capsule-label {
  font-size: 12px;
  font-weight: 400;
  color: var(--text-secondary);
}

@keyframes folder-in {
  from { opacity: 0; transform: scale(0.92) translateY(12px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}

@media (max-width: 768px) {
  .stats-row { gap: 6px; }
  .stat-capsule { padding: 14px 6px 10px; gap: 2px; min-height: 56px; border-radius: 12px; }
  .stat-capsule::before { left: 30%; right: 30%; height: 2px; }
  .capsule-value { font-size: 22px; }
  .capsule-label { font-size: 11px; }
}
</style>

<style>
/* ── Metro 主题（Win8 磁贴风格）── */
.theme-metro .stat-capsule {
  border-radius: 0 !important;
  box-shadow: none !important;
  border: none !important;
  position: relative;
  overflow: hidden;
}
.theme-metro .stat-capsule::before {
  display: none !important;
}
.theme-metro .stat-capsule::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  pointer-events: none;
}
.theme-metro .capsule-contacts {
  background: #1a73e8 !important;
}
.theme-metro .capsule-contacts::after {
  background: #0d47a1 !important;
}
.theme-metro .capsule-favorites {
  background: #f9a825 !important;
}
.theme-metro .capsule-favorites::after {
  background: #f57f17 !important;
}
.theme-metro .capsule-pending {
  background: #e65100 !important;
}
.theme-metro .capsule-pending::after {
  background: #bf360c !important;
}
.theme-metro .capsule-today {
  background: #c62828 !important;
}
.theme-metro .capsule-today::after {
  background: #b71c1c !important;
}
.theme-metro .capsule-completed {
  background: #2e7d32 !important;
}
.theme-metro .capsule-completed::after {
  background: #1b5e20 !important;
}
.theme-metro .capsule-blocked {
  background: #7b1fa2 !important;
}
.theme-metro .capsule-blocked::after {
  background: #4a148c !important;
}
/* Metro 下白色文字覆盖 */
.theme-metro .capsule-value {
  color: #fff !important;
  font-weight: 600;
  position: relative;
  z-index: 1;
}
.theme-metro .capsule-label {
  color: rgba(255,255,255,0.75) !important;
  font-weight: 500;
  position: relative;
  z-index: 1;
}
.theme-metro .stat-capsule:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 4px 16px rgba(0,0,0,0.25) !important;
}
.theme-metro .stat-capsule:active {
  transform: scale(0.95);
}

/* 自定义配色模式：所有统计胶囊统一主题色 */
.theme-metro.color-mode-custom .capsule-contacts,
.theme-metro.color-mode-custom .capsule-favorites,
.theme-metro.color-mode-custom .capsule-pending,
.theme-metro.color-mode-custom .capsule-today,
.theme-metro.color-mode-custom .capsule-completed,
.theme-metro.color-mode-custom .capsule-blocked {
  background: var(--theme-primary) !important;
}
.theme-metro.color-mode-custom .capsule-contacts::after,
.theme-metro.color-mode-custom .capsule-favorites::after,
.theme-metro.color-mode-custom .capsule-pending::after,
.theme-metro.color-mode-custom .capsule-today::after,
.theme-metro.color-mode-custom .capsule-completed::after,
.theme-metro.color-mode-custom .capsule-blocked::after {
  background: var(--theme-primary-hover) !important;
}

/* Metro 文件夹覆盖层 */
.theme-metro .folder-card {
  border-radius: 0 !important;
  border: 2px solid var(--theme-primary) !important;
}
.theme-metro .folder-capsule {
  border-radius: 0 !important;
}
.theme-metro .folder-close-btn,
.theme-metro .folder-settings-btn {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
}
.theme-metro .folder-close-btn:hover,
.theme-metro .folder-settings-btn:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
}
.theme-metro .folder-header {
  border-bottom-color: var(--theme-primary) !important;
}
/* 自定义配色浅色模式：统计数字和图标显示白色 */
.theme-metro.color-mode-custom:not(.dark-mode) .capsule-value,
.theme-metro.color-mode-custom:not(.dark-mode) .capsule-icon {
  color: #fff !important;
}

/* ── 液态玻璃主题 ── */
.theme-liquid-glass .stat-capsule {
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(24px) saturate(160%);
  -webkit-backdrop-filter: blur(24px) saturate(160%);
  border: 1px solid rgba(255,255,255,0.35);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.6), 0 4px 16px rgba(0,0,0,0.05);
}
.theme-liquid-glass .stat-capsule:hover {
  background: rgba(255,255,255,0.65);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.7), 0 8px 28px rgba(0,0,0,0.08);
}
.theme-liquid-glass .stat-capsule::before {
  left: 25%;
  right: 25%;
  height: 2px;
  border-radius: 0;
}

.theme-liquid-glass.dark-mode .stat-capsule {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 4px 16px rgba(0,0,0,0.2);
}
.theme-liquid-glass.dark-mode .stat-capsule:hover {
  background: rgba(255,255,255,0.1);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.06), 0 8px 28px rgba(0,0,0,0.3);
}
.theme-liquid-glass.dark-mode .capsule-label {
  color: var(--text-muted);
}

.theme-liquid-glass.dark-mode .folder-close-btn,
.theme-liquid-glass.dark-mode .folder-settings-btn {
  background: rgba(255,255,255,0.06);
  color: var(--text-secondary);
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
