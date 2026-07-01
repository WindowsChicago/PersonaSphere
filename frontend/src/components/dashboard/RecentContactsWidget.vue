<template>
  <div class="recent-widget" ref="widgetRef">
    <div class="section-title">
      <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>最近联系人</span>
      <button class="btn btn-sm btn-outline" @click.stop="openFolder">查看全部</button>
    </div>
    <div v-if="contacts.length === 0" class="empty-hint">暂无联系人，快去添加吧~</div>
    <div v-else class="recent-list" :class="{ 'recent-list-grid': widthLevel === 'long' && !isMobile }" ref="listRef">
      <div
        v-for="ct in visibleContacts"
        :key="ct.ctId"
        class="recent-item"
        :class="{
          'lg-rounded': themeStore.themeMode === 'liquidGlass',
          'recent-item-grid': widthLevel === 'long' && !isMobile
        }"
        @click="$router.push({ path: '/DetailCt', query: { ctId: ct.ctId } })"
      >
        <img :src="getAvatar(ct)" class="avatar avatar-sm" alt="" @error="e => e.target.src = $contactAvatar(ct.ctName)" />
        <div class="recent-info">
          <div class="recent-name">{{ ct.ctName }}</div>
          <div class="recent-phone">{{ ct.ctPhone }}</div>
        </div>
        <svg v-if="ct.ctFavorite === 1" width="16" height="16" viewBox="0 0 24 24" fill="#fbbc04" stroke="#fbbc04" stroke-width="1.5" style="flex-shrink:0;"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
      </div>
    </div>

    <!-- 手机桌面文件夹样式的悬浮覆盖层 -->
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
              <span class="folder-title">最近联系人</span>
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
                v-for="ct in folderContacts"
                :key="ct.ctId"
                class="folder-item"
                :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass' }"
                @click="goToDetail(ct)"
              >
                <img :src="getAvatar(ct)" class="avatar avatar-sm folder-item-avatar" alt="" @error="e => e.target.src = $contactAvatar(ct.ctName)" />
                <div class="folder-item-info">
                  <div class="folder-item-name">{{ ct.ctName }}</div>
                  <div class="folder-item-phone">{{ ct.ctPhone || '无电话' }}</div>
                </div>
                <svg v-if="ct.ctFavorite === 1" width="16" height="16" viewBox="0 0 24 24" fill="#fbbc04" stroke="#fbbc04" stroke-width="1.5" style="flex-shrink:0;"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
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
  name: 'RecentContactsWidget',
  props: {
    settings: { type: Object, default: () => ({ maxRows: 4 }) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    return {
      themeStore: theme,
      userId: '',
      contacts: [],
      availableHeight: 0,
      titleHeight: 0,
      resizeObserver: null,
      folderOpen: false
    }
  },
  computed: {
    /** 二级菜单最多显示条数（由设置面板控制） */
    maxInFolder() {
      return this.settings?.maxRows || 10
    },
    /** 卡片可见条数：受容器高度、实际数据和二级菜单限制三者的最小值约束 */
    maxVisibleCount() {
      if (this.availableHeight <= 0 || this.titleHeight <= 0) return 1
      const isGrid = this.widthLevel === 'long' && !this.isMobile
      const itemHeight = isGrid ? 44 : 48
      const gap = isGrid ? 4 : 6
      const cols = isGrid ? 2 : 1
      const availableForItems = this.availableHeight - this.titleHeight - 20
      if (availableForItems <= 0) return 1
      const maxRows = Math.max(1, Math.floor((availableForItems + gap) / (itemHeight + gap)))
      return Math.max(1, Math.min(maxRows * cols, this.maxInFolder, this.contacts.length))
    },
    visibleContacts() {
      return this.contacts.slice(0, this.maxVisibleCount)
    },
    /** 二级菜单显示的条数（受 maxInFolder 限制） */
    folderContacts() {
      return this.contacts.slice(0, this.maxInFolder)
    },
    /** 二级菜单比卡片多出的条数 */
    hiddenCount() {
      return Math.max(0, this.folderContacts.length - this.visibleContacts.length)
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    this.loadContacts()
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
    getAvatar(ct) {
      if (ct.picName) return '/uploads/' + ct.picName
      return this.$contactAvatar(ct.ctName)
    },
    async loadContacts() {
      try {
        const res = await api.getRecentContacts(this.userId, 50)
        if (res.code === 200) {
          this.contacts = res.data || []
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
      // 调用父级 WidgetWrapper 的 openSettings 方法
      let parent = this.$parent
      while (parent) {
        if (typeof parent.openSettings === 'function') {
          parent.openSettings()
          return
        }
        parent = parent.$parent
      }
    },
    goToDetail(ct) {
      this.closeFolder()
      this.$router.push({ path: '/DetailCt', query: { ctId: ct.ctId } })
    },
    goToList() {
      this.closeFolder()
      this.$router.push('/ContactList')
    }
  }
}
</script>

<style scoped>
.recent-widget {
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
.recent-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
/* 桌面长档：两列网格 */
.recent-list.recent-list-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px 10px;
}
.recent-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.recent-item:hover {
  background: var(--bg-card-alt);
}
/* 桌面长档网格项：稍紧凑 */
.recent-item-grid {
  padding: 6px 8px;
}
.recent-item-grid .recent-name {
  font-size: 13px;
}
.recent-item-grid .recent-phone {
  font-size: 11px;
}
.recent-info {
  flex: 1;
  min-width: 0;
}
.recent-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}
.recent-phone {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}
.lg-rounded.recent-item {
  border-radius: 20px;
}
.rc-overflow-hint {
  font-size: 12px;
  color: var(--text-muted);
  text-align: center;
  margin-top: 6px;
  flex-shrink: 0;
  cursor: pointer;
  transition: color 0.2s;
}
.rc-overflow-hint:hover {
  color: var(--accent-color);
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
.folder-item-avatar {
  flex-shrink: 0;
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
.folder-item-phone {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}
.folder-footer {
  flex-shrink: 0;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color, rgba(0,0,0,0.08));
}
.folder-footer-btn {
  width: 100%;
  padding: 12px;
  font-size: 14px;
  border-radius: 12px;
}

/* ========== 文件夹展开动画 ========== */
.folder-expand-enter-active {
  animation: overlay-fade-in 0.25s ease-out;
}
.folder-expand-leave-active {
  animation: overlay-fade-in 0.2s ease-in reverse;
}
@keyframes overlay-fade-in {
  from { opacity: 0; }
  to { opacity: 1; }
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

@media (max-width: 768px) {
  .folder-card {
    padding: 18px;
    min-width: 280px;
    max-width: 420px;
    border-radius: 16px;
  }
  .folder-item {
    padding: 8px 10px;
  }
}
</style>

<!-- 非 scoped 样式：匹配祖先主题 class -->
<style>
.dark-mode .folder-card {
  background: var(--bg-card, #1e1e2e) !important;
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.5),
    0 0 0 1px rgba(255, 255, 255, 0.04) inset !important;
}
.dark-mode .folder-card.lg-glass-folder {
  background: rgba(30, 30, 46, 0.72) !important;
  backdrop-filter: blur(32px);
  -webkit-backdrop-filter: blur(32px);
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
}
.dark-mode .folder-title {
  color: var(--text-primary, #e4e4e7) !important;
}
.dark-mode .folder-header {
  border-bottom-color: rgba(255, 255, 255, 0.08) !important;
}
.dark-mode .folder-close-btn:hover {
  background: rgba(255, 255, 255, 0.1) !important;
}
.dark-mode .folder-footer {
  border-top-color: rgba(255, 255, 255, 0.08) !important;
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
  border-left: 3px solid var(--theme-primary);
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

.theme-liquid-glass .folder-card.lg-glass-folder {
  background: rgba(255, 255, 255, 0.55) !important;
  backdrop-filter: blur(32px);
  -webkit-backdrop-filter: blur(32px);
  border: 1px solid rgba(255, 255, 255, 0.25) !important;
}
.dark-mode.theme-liquid-glass .folder-card.lg-glass-folder {
  background: rgba(30, 30, 46, 0.72) !important;
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
}
</style>
