<template>
  <div class="group-widget" ref="widgetRef">
    <div class="section-title">
      <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>分组概览</span>
      <button class="btn btn-sm btn-outline" @click.stop="openFolder">查看全部</button>
    </div>
    <div v-if="groups.length === 0" class="empty-hint">暂无分组，去联系人设置吧~</div>
    <div v-else class="group-list">
      <div
        v-for="g in visibleGroups"
        :key="g.groupId"
        class="group-item"
        :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
        :style="{ '--group-color': g.groupColor || '#0078D4' }"
        @click="goToGroup(g)"
      >
        <div class="group-item-bar"></div>
        <div class="group-item-info">
          <span class="group-item-name">{{ g.groupName }}</span>
          <span class="group-item-count">{{ g.contactCount || 0 }} 人</span>
        </div>
      </div>
    </div>

    <!-- 悬浮覆盖层 -->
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
              <span class="folder-title">联系人分组</span>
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
                v-for="g in folderGroups"
                :key="g.groupId"
                class="folder-item"
                :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
                :style="{ '--group-color': g.groupColor || '#0078D4' }"
                @click="goToGroup(g)"
              >
                <div class="group-item-bar"></div>
                <div class="folder-item-info">
                  <span class="folder-item-name">{{ g.groupName }}</span>
                  <span class="folder-item-count">{{ g.contactCount || 0 }} 人</span>
                </div>
              </div>
            </div>
            <div class="folder-footer">
              <button class="btn btn-primary folder-footer-btn" @click="goToList">进入联系人列表</button>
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
  name: 'GroupOverviewWidget',
  props: {
    settings: { type: Object, default: () => ({ maxItems: 4 }) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    return {
      themeStore: theme,
      userId: '',
      groups: [],
      availableHeight: 0,
      titleHeight: 0,
      resizeObserver: null,
      folderOpen: false
    }
  },
  computed: {
    maxInFolder() {
      return this.settings?.maxItems || 20
    },
    maxVisibleCount() {
      if (this.availableHeight <= 0 || this.titleHeight <= 0) return 1
      const itemHeight = 40
      const gap = 6
      const availableForItems = this.availableHeight - this.titleHeight - 20
      if (availableForItems <= 0) return 1
      const maxRows = Math.max(1, Math.floor((availableForItems + gap) / (itemHeight + gap)))
      return Math.max(1, Math.min(maxRows, this.maxInFolder, this.groups.length))
    },
    visibleGroups() {
      return this.groups.slice(0, this.maxVisibleCount)
    },
    folderGroups() {
      return this.groups.slice(0, this.maxInFolder)
    },
    hiddenCount() {
      return Math.max(0, this.folderGroups.length - this.visibleGroups.length)
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    this.loadGroups()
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
    async loadGroups() {
      try {
        const res = await api.getUserGroups(this.userId)
        if (res?.data && Array.isArray(res.data)) {
          this.groups = res.data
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
      if (e.key === 'Escape' && this.folderOpen) this.closeFolder()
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
    goToGroup(g) {
      this.closeFolder()
      this.$router.push({ path: '/ContactList', query: { groupId: g.groupId } })
    },
    goToList() {
      this.closeFolder()
      this.$router.push('/ContactList')
    }
  }
}
</script>

<style scoped>
.group-widget {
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
.group-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.group-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.group-item:hover {
  background: var(--bg-card-alt);
}
.group-item-bar {
  width: 5px;
  height: 24px;
  flex-shrink: 0;
  border-radius: 3px;
  background: var(--group-color, #0078D4);
}
.group-item-info {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-width: 0;
  gap: 8px;
}
.group-item-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.group-item-count {
  font-size: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
}
.lg-rounded.group-item {
  border-radius: 20px;
}

/* ========== 文件夹覆盖层 ========== */
.folder-overlay {
  position: fixed;
  inset: 0;
  z-index: 10000;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}
.folder-card {
  background: var(--bg-card, #fff);
  border-radius: 20px;
  padding: 24px;
  min-width: 320px;
  max-width: 500px;
  width: 90vw;
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.06) inset;
  animation: folder-in 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}
.folder-card.lg-glass-folder {
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(32px);
  -webkit-backdrop-filter: blur(32px);
  border: 1px solid rgba(255, 255, 255, 0.25);
}
.folder-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color, rgba(0,0,0,0.08));
  flex-shrink: 0;
}
.folder-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--text-primary, #1a1a2e);
}
.folder-header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}
.folder-close-btn {
  background: none;
  border: none;
  color: var(--text-muted, #999);
  cursor: pointer;
  padding: 6px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s, color 0.2s;
}
.folder-close-btn:hover {
  background: rgba(0,0,0,0.06);
  color: var(--text-primary);
}
.folder-settings-btn {
  background: none;
  border: none;
  color: var(--text-muted, #999);
  cursor: pointer;
  padding: 6px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s, color 0.2s;
}
.folder-settings-btn:hover {
  background: rgba(0,0,0,0.06);
  color: var(--theme-primary, #1a73e8);
}
.folder-list {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding-right: 4px;
}
.folder-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  cursor: pointer;
  border-radius: 12px;
  transition: background 0.15s ease;
}
.folder-item:hover {
  background: var(--bg-card-alt);
}
.folder-item-info {
  flex: 1;
  min-width: 0;
}
.folder-item-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}
.folder-item-count {
  font-size: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
}
.folder-footer {
  flex-shrink: 0;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color, rgba(0,0,0,0.08));
}
.folder-footer-btn {
  width: 100%;
}
@keyframes folder-in {
  from {
    opacity: 0;
    transform: scale(0.85) translateY(10px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
</style>

<style>
.dark-mode .group-item {
  background: transparent;
}
.dark-mode .group-item:hover {
  background: rgba(255,255,255,0.05);
}

/* ── Metro 主题：文件夹 ── */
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
.theme-metro .folder-item {
  border-radius: 0 !important;
}
.theme-metro .folder-item:hover {
  border-left: 3px solid var(--group-color, var(--theme-primary));
  padding-left: 9px;
  background: var(--bg-card-alt);
}

/* ── 液态玻璃主题：文件夹按钮 ── */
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
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 2px 8px rgba(0,0,0,0.3);
}
.theme-liquid-glass.dark-mode .folder-close-btn:hover {
  background: rgba(255,255,255,0.1);
  color: #eee;
}
.theme-liquid-glass.dark-mode .folder-settings-btn:hover {
  background: rgba(255,255,255,0.1);
  color: var(--theme-primary);
}

/* ── 手机模式 ── */
@media (max-width: 768px) {
  .folder-card {
    border-radius: 16px;
    padding: 18px;
  }
}
</style>
