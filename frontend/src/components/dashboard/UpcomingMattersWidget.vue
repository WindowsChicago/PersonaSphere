<template>
  <div class="upcoming-widget" ref="widgetRef">
    <div class="section-title">
      <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>近期事项</span>
      <button class="btn btn-sm btn-outline" @click.stop="openFolder">查看全部</button>
    </div>
    <div v-if="matters.length === 0" class="empty-hint">暂无待办事项~</div>
    <div v-else class="upcoming-list" :class="{ 'upcoming-list-grid': widthLevel === 'long' && !isMobile }">
      <div
        v-for="m in visibleMatters"
        :key="m.matterId"
        class="upcoming-item"
        :class="{ urgent: isUrgent(m.matterTime), tomorrow: m._days === 1, 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
        @click="goToContact(m.ctId)"
      >
        <div class="upcoming-dot" :class="{ urgent: isUrgent(m.matterTime), tomorrow: m._days === 1 }"></div>
        <div class="upcoming-info">
          <div class="upcoming-text">{{ m.matter }}</div>
          <div class="upcoming-meta">
            <span class="upcoming-time">{{ formatTime(m.matterTime) }}</span>
            <span v-if="m.ctName" class="upcoming-ct">· {{ m.ctName }}</span>
          </div>
        </div>
        <span class="upcoming-days-badge" :class="{ urgent: m._days === 0, tomorrow: m._days === 1 }">{{ m._days === 0 ? '今天' : (m._days === 1 ? '明天' : m._days + '天后') }}</span>
      </div>
    </div>

    <!-- 悬浮覆盖层（二级菜单） -->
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
              <span class="folder-title">近期事项</span>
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
            <div class="folder-list">
              <div
                v-for="m in folderMatters"
                :key="m.matterId"
                class="folder-matter-item"
                :class="{ urgent: isUrgent(m.matterTime), tomorrow: m._days === 1 }"
                @click="goToDetail(m)"
              >
                <div class="upcoming-dot" :class="{ urgent: isUrgent(m.matterTime), tomorrow: m._days === 1 }" style="margin-top:6px;"></div>
                <div class="upcoming-info">
                  <div class="upcoming-text">{{ m.matter }}</div>
                  <div class="upcoming-meta">
                    <span class="upcoming-time">{{ formatTime(m.matterTime) }}</span>
                    <span v-if="m.ctName" class="upcoming-ct">· {{ m.ctName }}</span>
                  </div>
                </div>
                <span class="upcoming-days-badge" :class="{ urgent: m._days === 0, tomorrow: m._days === 1 }">{{ m._days === 0 ? '今天' : (m._days === 1 ? '明天' : m._days + '天后') }}</span>
              </div>
            </div>
            <div class="folder-footer">
              <button class="btn btn-primary folder-footer-btn" @click="goToList">进入事项列表</button>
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
  name: 'UpcomingMattersWidget',
  props: {
    settings: { type: Object, default: () => ({ maxDays: 30 }) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    return {
      themeStore: theme,
      userId: '',
      matters: [],
      availableHeight: 0,
      titleHeight: 0,
      resizeObserver: null,
      folderOpen: false,
      folderOriginStyle: {}
    }
  },
  computed: {
    maxDays() { return this.settings?.maxDays || 30 },
    filteredAll() {
      return this.matters.filter(m => m._days <= this.maxDays)
    },
    maxVisibleCount() {
      if (this.availableHeight <= 0 || this.titleHeight <= 0) return this.filteredAll.length
      const isGrid = this.widthLevel === 'long' && !this.isMobile
      const itemHeight = isGrid ? 44 : 48
      const gap = isGrid ? 4 : 6
      const cols = isGrid ? 2 : 1
      const availableForItems = this.availableHeight - this.titleHeight - 20
      if (availableForItems <= 0) return 1
      const maxRows = Math.max(1, Math.floor((availableForItems + gap) / (itemHeight + gap)))
      return Math.max(1, Math.min(maxRows * cols, this.filteredAll.length))
    },
    visibleMatters() {
      return this.filteredAll.slice(0, this.maxVisibleCount)
    },
    folderMatters() {
      return this.filteredAll
    },
    hiddenCount() {
      return Math.max(0, this.filteredAll.length - this.visibleMatters.length)
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    this.loadMatters()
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
    goToContact(ctId) {
      if (ctId) this.$router.push({ path: '/DetailCt', query: { ctId } })
    },
    goToDetail(m) {
      this.closeFolder()
      this.goToContact(m.ctId)
    },
    goToList() {
      this.closeFolder()
      this.$router.push('/Matter')
    },
    isUrgent(timeStr) {
      if (!timeStr) return false
      const target = new Date(timeStr.replace(' ', 'T'))
      const diff = target - new Date()
      return diff > 0 && diff < 24 * 60 * 60 * 1000
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      const parts = timeStr.split(' ')
      if (parts.length === 2) {
        const dateParts = parts[0].split('-')
        const timePart = parts[1].substring(0, 5)
        if (dateParts.length === 3) return `${parseInt(dateParts[1])}/${parseInt(dateParts[2])} ${timePart}`
      }
      return timeStr
    },
    calcDays(timeStr) {
      if (!timeStr) return 99
      const diff = new Date(timeStr.replace(' ', 'T')) - new Date()
      return Math.max(0, Math.ceil(diff / (1000 * 60 * 60 * 24)))
    },
    async loadMatters() {
      try {
        const res = await api.getUpcomingMatters(this.userId)
        if (res.code === 200) {
          this.matters = (res.data || []).map(m => ({ ...m, _days: this.calcDays(m.matterTime) }))
          return
        }
      } catch(e) { /* ignore */ }
      try {
        const res = await api.getMattersByUser(this.userId, 0)
        if (res.code === 200) {
          const list = (res.data || []).sort((a, b) => (a.matterTime || '').localeCompare(b.matterTime || ''))
          this.matters = list.map(m => ({ ...m, _days: this.calcDays(m.matterTime) }))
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
.upcoming-widget {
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
.upcoming-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.upcoming-list.upcoming-list-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px 10px;
}
.upcoming-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 8px 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.upcoming-item:hover { background: var(--bg-card-alt); }
.upcoming-item.urgent { background: #fff8e1; }
.upcoming-item.urgent:hover { background: #ffecb3; }
.upcoming-item.tomorrow { background: #e3f2fd; }
.upcoming-item.tomorrow:hover { background: #bbdefb; }
.upcoming-dot {
  width: 8px; height: 8px; border-radius: 50%;
  background: #1a73e8; margin-top: 6px; flex-shrink: 0;
}
.upcoming-dot.urgent { background: #fbbc04; animation: pulse-dot 1.5s ease-in-out infinite; }
.upcoming-dot.tomorrow { background: #4285f4; }
.dark-mode .upcoming-dot.tomorrow { background: #669df6; }
@keyframes pulse-dot {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}
.upcoming-info { flex: 1; min-width: 0; }
.upcoming-text {
  font-size: 14px; color: var(--text-primary); line-height: 1.4;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.upcoming-meta { font-size: 12px; color: var(--text-muted); margin-top: 3px; }
.upcoming-time { color: #1a73e8; }
.upcoming-days-badge {
  font-size: 11px; font-weight: 600; padding: 2px 8px;
  background: var(--bg-card); color: var(--text-secondary);
  flex-shrink: 0; align-self: center;
}
.upcoming-days-badge.urgent { background: #ff9800; color: #fff; }
.upcoming-days-badge.tomorrow { background: #4285f4; color: #fff; }
.dark-mode .upcoming-days-badge.urgent { background: #e68900; }
.dark-mode .upcoming-days-badge.tomorrow { background: #5b9cf5; }
.lg-rounded.upcoming-item { border-radius: 28px; }

/* 文件夹覆盖层 */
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
  min-width: 320px; max-width: 500px; width: 90vw;
  animation: folder-in 0.3s cubic-bezier(0.16,1,0.3,1);
  max-height: 80vh; display: flex; flex-direction: column;
}
.folder-card.lg-glass-folder {
  position: relative;
  background: rgba(255,255,255,calc(0.58 * var(--glass-opacity-scale)));
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  border-radius: 28px !important;
  border: 1px solid transparent !important;
  background-clip: padding-box;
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
  margin-bottom: 14px; padding-bottom: 12px;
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
.folder-list { flex: 1; overflow-y: auto; display: flex; flex-direction: column; gap: 4px; }
.folder-matter-item {
  display: flex; align-items: flex-start; gap: 10px; padding: 8px 10px;
  cursor: pointer; border-radius: 12px; transition: background 0.15s;
}
.folder-matter-item:hover { background: var(--bg-card-alt); }
.folder-matter-item.urgent { background: #fff8e1; border-radius: 12px; }
.folder-matter-item.tomorrow { background: #e3f2fd; border-radius: 12px; }
.folder-footer {
  padding-top: 12px; margin-top: 8px;
  flex-shrink: 0;
}
.folder-footer-btn { width: 100%; }
@keyframes folder-in {
  from { opacity: 0; transform: scale(0.92) translateY(12px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
@media (max-width: 768px) {
  .upcoming-item { padding: 6px 8px; }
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
.theme-metro .folder-matter-item {
  border-radius: 0 !important;
}
.theme-metro .folder-matter-item:hover {
  border-left: 3px solid var(--theme-primary);
  padding-left: 7px;
  background: var(--bg-card-alt);
}

/* 深色模式 + 液态玻璃（非 scoped） */
.dark-mode .upcoming-item.urgent { background: rgba(255,152,0,0.12); }
.dark-mode .upcoming-item.urgent:hover { background: rgba(255,152,0,0.2); }
.dark-mode .upcoming-item.tomorrow { background: rgba(66,133,244,0.1); }
.dark-mode .upcoming-item.tomorrow:hover { background: rgba(66,133,244,0.18); }
.theme-liquid-glass .upcoming-days-badge { border-radius: 100px; }

/* 液态玻璃主题：文件夹按钮 */
.theme-liquid-glass .folder-footer-btn {
  border-radius: 100px !important;
}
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
