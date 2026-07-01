<template>
  <div class="birthday-widget" ref="widgetRef">
    <div class="section-title">
      <span><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>近期生日</span>
      <button class="btn btn-sm btn-outline" @click.stop="openFolder">查看全部</button>
    </div>
    <div v-if="birthdays.length === 0" class="empty-hint">暂无近期生日~</div>
    <div v-else class="birthday-list" :class="{ 'birthday-list-grid': widthLevel === 'long' && !isMobile }">
      <div
        v-for="b in visibleBirthdays"
        :key="b.ctId"
        class="birthday-item"
        :class="{ 'lg-rounded': themeStore.themeMode === 'liquidGlass', 'today-birthday': b._days === 0, 'tomorrow-birthday': b._days === 1 }"
        @click="$router.push({ path: '/DetailCt', query: { ctId: b.ctId } })"
      >
        <img :src="getAvatar(b)" class="avatar avatar-sm" alt="" @error="e => e.target.src = $contactAvatar(b.ctName)" />
        <div class="birthday-info">
          <div class="birthday-name">
            {{ b.ctName }}
            <svg v-if="b.ctFavorite === 1" width="14" height="14" viewBox="0 0 24 24" fill="#fbbc04" stroke="#fbbc04" stroke-width="1.5" style="vertical-align:middle;margin-left:2px;"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>
          </div>
          <div class="birthday-date">{{ formatBirth(b.ctBirth) }}</div>
        </div>
        <span class="birthday-badge" :class="{ today: b._days === 0, tomorrow: b._days === 1 }">{{ b._days === 0 ? '今天' : (b._days === 1 ? '明天' : b._days + '天后') }}</span>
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
              <span class="folder-title">近期生日</span>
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
                v-for="b in folderBirthdays"
                :key="b.ctId"
                class="folder-birthday-item"
                :class="{ 'today-birthday': b._days === 0, 'tomorrow-birthday': b._days === 1 }"
                @click="goToDetail(b)"
              >
                <img :src="getAvatar(b)" class="avatar avatar-sm" alt="" @error="e => e.target.src = $contactAvatar(b.ctName)" />
                <div class="folder-birthday-info">
                  <div class="folder-birthday-name">{{ b.ctName }}</div>
                  <div class="folder-birthday-date">{{ formatBirth(b.ctBirth) }}</div>
                </div>
                <span class="birthday-badge" :class="{ today: b._days === 0, tomorrow: b._days === 1 }">{{ b._days === 0 ? '今天' : (b._days === 1 ? '明天' : b._days + '天后') }}</span>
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
  name: 'BirthdayWidget',
  props: {
    settings: { type: Object, default: () => ({ maxRows: 10, maxDays: 30 }) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    return {
      themeStore: theme,
      userId: '',
      birthdays: [],
      availableHeight: 0,
      titleHeight: 0,
      resizeObserver: null,
      folderOpen: false
    }
  },
  computed: {
    maxRows() { return this.settings?.maxRows || 10 },
    maxDays() { return this.settings?.maxDays || 30 },
    filteredAll() {
      return this.birthdays.filter(b => b._days <= this.maxDays)
    },
    maxVisibleCount() {
      if (this.availableHeight <= 0 || this.titleHeight <= 0) return this.maxRows
      const isGrid = this.widthLevel === 'long' && !this.isMobile
      const itemHeight = isGrid ? 44 : 48
      const gap = isGrid ? 4 : 6
      const cols = isGrid ? 2 : 1
      const availableForItems = this.availableHeight - this.titleHeight - 20
      if (availableForItems <= 0) return 1
      const maxRows = Math.max(1, Math.floor((availableForItems + gap) / (itemHeight + gap)))
      return Math.max(1, Math.min(maxRows * cols, this.maxRows, this.filteredAll.length))
    },
    visibleBirthdays() {
      return this.filteredAll.slice(0, this.maxVisibleCount)
    },
    folderBirthdays() {
      return this.filteredAll.slice(0, this.maxRows)
    },
    hiddenCount() {
      return Math.max(0, this.folderBirthdays.length - this.visibleBirthdays.length)
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    this.loadBirthdays()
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
    formatBirth(dateStr) {
      if (!dateStr) return ''
      const p = dateStr.split('-')
      return p.length === 3 ? `${parseInt(p[1])}月${parseInt(p[2])}日` : dateStr
    },
    async loadBirthdays() {
      try {
        const res = await api.getUpcomingBirthdays(this.userId)
        if (res.code === 200) {
          this.birthdays = (res.data || []).map(b => ({ ...b, _days: parseInt(b.ctAd) || 0 }))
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
    },
    goToDetail(b) {
      this.closeFolder()
      this.$router.push({ path: '/DetailCt', query: { ctId: b.ctId } })
    }
  }
}
</script>

<style scoped>
.birthday-widget {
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
.birthday-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.birthday-list.birthday-list-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 4px 10px;
}
.birthday-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  cursor: pointer;
  transition: background 0.15s ease;
}
.birthday-item:hover { background: var(--bg-card-alt); }
.birthday-item.today-birthday { background: #fff8e1; }
.birthday-item.today-birthday:hover { background: #ffecb3; }
.birthday-item.tomorrow-birthday { background: #e3f2fd; }
.birthday-item.tomorrow-birthday:hover { background: #bbdefb; }
.birthday-info { flex: 1; min-width: 0; }
.birthday-name {
  font-size: 14px; font-weight: 500; color: var(--text-primary);
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.birthday-date { font-size: 12px; color: var(--text-muted); margin-top: 2px; }
.birthday-badge {
  font-size: 11px; font-weight: 600; padding: 2px 8px;
  background: var(--bg-card); color: var(--text-secondary);
  flex-shrink: 0; align-self: center;
}
.birthday-badge.today { background: #ff9800; color: #fff; }
.birthday-badge.tomorrow { background: #4285f4; color: #fff; }
.dark-mode .birthday-badge.today { background: #e68900; }
.dark-mode .birthday-badge.tomorrow { background: #5b9cf5; }
.lg-rounded.birthday-item { border-radius: 20px; }

/* 文件夹覆盖层（复用 RecentContactsWidget 的样式，只需差异化部分） */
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
.folder-list { flex: 1; overflow-y: auto; display: flex; flex-direction: column; gap: 4px; }
.folder-birthday-item {
  display: flex; align-items: center; gap: 12px; padding: 10px 12px;
  cursor: pointer; border-radius: 12px; transition: background 0.15s;
}
.folder-birthday-item:hover { background: var(--bg-card-alt); }
.folder-birthday-info { flex: 1; min-width: 0; }
.folder-birthday-name { font-size: 14px; font-weight: 500; color: var(--text-primary); }
.folder-birthday-date { font-size: 12px; color: var(--text-muted); margin-top: 2px; }
.folder-birthday-item.today-birthday {
  background: linear-gradient(135deg, #fff3e0, #ffe0b2);
  border: 1px solid #ff9800; border-radius: 12px;
}
.folder-birthday-item.tomorrow-birthday {
  background: linear-gradient(135deg, #e8f0fe, #d2e3fc);
  border: 1px solid #4285f4; border-radius: 12px;
}
@keyframes folder-in {
  from { opacity: 0; transform: scale(0.92) translateY(12px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}
</style>

<style>
/* 深色模式 + 液态玻璃（非 scoped） */
.dark-mode .birthday-item.today-birthday { background: rgba(255,152,0,0.12); }
.dark-mode .birthday-item.today-birthday:hover { background: rgba(255,152,0,0.2); }
.dark-mode .birthday-item.tomorrow-birthday { background: rgba(66,133,244,0.1); }
.dark-mode .birthday-item.tomorrow-birthday:hover { background: rgba(66,133,244,0.18); }
.theme-liquid-glass .birthday-badge { border-radius: 100px; }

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
.theme-metro .folder-birthday-item {
  border-radius: 0 !important;
}
.theme-metro .folder-birthday-item:hover {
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

/* ── 手机模式 ── */
@media (max-width: 768px) {
  .folder-card {
    padding: 18px;
    min-width: 280px;
    max-width: 420px;
    border-radius: 16px;
  }
  .folder-birthday-item {
    padding: 8px 10px;
  }
}
</style>
