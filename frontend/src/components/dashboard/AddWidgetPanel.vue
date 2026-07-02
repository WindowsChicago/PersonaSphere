<template>
  <Teleport to="body">
    <!-- 半透明背景遮罩 -->
    <div class="awp-overlay" :class="{ 'awp-overlay-visible': visible, 'awp-overlay-desktop': isDesktop }" @click.self="onClose"></div>

    <!-- ======== 手机端：底部弹出面板 ======== -->
    <div v-if="!isDesktop" class="awp-panel awp-panel-mobile" :class="{ 'awp-panel-visible': visible, 'lg-glass': themeStore.themeMode === 'liquidGlass' }">
      <!-- 拖动指示条（iOS 风格） -->
      <div class="awp-handle-bar"></div>

      <!-- 标题栏 -->
      <div class="awp-header">
        <span class="awp-title">添加桌面小组件</span>
        <button class="awp-close-btn" @click="onClose">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
        </button>
      </div>

      <!-- 搜索框 -->
      <div class="awp-lg-search-area">
        <div class="awp-search-wrap">
          <svg class="awp-search-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <input v-model="searchQuery" class="awp-search-input" type="text" placeholder="搜索小组件..." @focus="searchFocused = true" @blur="onSearchBlur" />
          <button v-if="searchQuery" class="awp-search-clear" @click="searchQuery = ''">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor"><circle cx="12" cy="12" r="10"/></svg>
          </button>
        </div>
        <button class="awp-lg-search-cancel" :class="{ visible: searchFocused }" @click="clearSearch" tabindex="-1"><span>✕</span></button>
      </div>

      <!-- 列表 -->
      <div class="awp-list awp-list-mobile">
        <div v-for="(w, idx) in filteredWidgets" :key="w.id" class="awp-item awp-item-mobile" :style="{ '--i': idx, '--accent': getWidgetAccent(w.type) }" @click="addWidget(w)">
          <div class="awp-item-icon-wrap" :style="{ background: getWidgetAccent(w.type) + '18', color: getWidgetAccent(w.type) }">
            <div class="awp-item-icon" v-html="getWidgetIcon(w.type)"></div>
          </div>
          <div class="awp-item-info">
            <div class="awp-item-name">{{ w.title || getWidgetTitle(w.type) }}</div>
            <div class="awp-item-desc">{{ getWidgetDesc(w.type) }}</div>
          </div>
          <div class="awp-item-add-circle" :style="{ background: getWidgetAccent(w.type) }">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.5" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
          </div>
        </div>
        <div v-if="filteredWidgets.length === 0" class="awp-empty">{{ searchQuery ? '没有匹配的小组件' : '所有小组件已在桌面上' }}</div>
      </div>
    </div>

    <!-- ======== 桌面端：居中弹窗 + 卡片网格 ======== -->
    <div v-else class="awp-panel awp-panel-desktop" :class="{ 'awp-panel-visible': visible, 'lg-glass': themeStore.themeMode === 'liquidGlass' }">
      <!-- 标题栏 -->
      <div class="awp-header awp-header-desktop">
        <div class="awp-title-row">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/></svg>
          <span class="awp-title">添加小组件</span>
        </div>
        <button class="awp-close-btn-desktop" @click="onClose" title="关闭">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
        </button>
      </div>

      <!-- 搜索框 -->
      <div class="awp-lg-search-area-desktop">
        <div class="awp-search-wrap-desktop">
          <svg class="awp-search-icon-desktop" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <input v-model="searchQuery" class="awp-search-input-desktop" type="text" placeholder="搜索小组件..." @focus="searchFocused = true" @blur="onSearchBlur" />
          <button v-if="searchQuery" class="awp-search-clear-desktop" @click="searchQuery = ''">✕</button>
        </div>
        <button class="awp-lg-search-cancel-desktop" :class="{ visible: searchFocused }" @click="clearSearch" tabindex="-1"><span>✕</span></button>
      </div>

      <!-- 卡片网格 -->
      <div class="awp-grid">
        <div v-for="(w, idx) in filteredWidgets" :key="w.id" class="awp-card" :style="{ '--i': idx, '--accent': getWidgetAccent(w.type) }" @click="addWidget(w)">
          <div class="awp-card-icon" :style="{ background: getWidgetAccent(w.type) + '14', color: getWidgetAccent(w.type) }" v-html="getWidgetIcon(w.type)"></div>
          <div class="awp-card-name">{{ w.title || getWidgetTitle(w.type) }}</div>
          <div class="awp-card-desc">{{ getWidgetDesc(w.type) }}</div>
          <div class="awp-card-add" :style="{ background: getWidgetAccent(w.type) }">添加</div>
        </div>
        <div v-if="filteredWidgets.length === 0" class="awp-empty-desktop">
          <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="var(--text-muted)" stroke-width="1.2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <span>{{ searchQuery ? '没有匹配的小组件' : '所有小组件已在桌面上' }}</span>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script>
import { theme } from '../../store/theme'
import { getInvisibleWidgets, addWidget as addW } from '../../store/widgets'

export default {
  name: 'AddWidgetPanel',
  emits: ['close', 'added'],
  data() {
    return {
      themeStore: theme,
      visible: false,
      searchQuery: '',
      searchFocused: false,
      searchTimer: null
    }
  },
  computed: {
    isDesktop() {
      return !this.themeStore.isMobile
    },
    availableWidgets() {
      return getInvisibleWidgets(this.themeStore.isMobile)
    },
    filteredWidgets() {
      if (!this.searchQuery.trim()) return this.availableWidgets
      const q = this.searchQuery.trim().toLowerCase()
      return this.availableWidgets.filter(w => {
        const title = (w.title || this.getWidgetTitle(w.type)).toLowerCase()
        const desc = this.getWidgetDesc(w.type).toLowerCase()
        return title.includes(q) || desc.includes(q)
      })
    }
  },
  mounted() {
    requestAnimationFrame(() => { this.visible = true })
  },
  methods: {
    onClose() {
      this.visible = false
      setTimeout(() => this.$emit('close'), 250)
    },
    clearSearch() {
      this.searchQuery = ''
      this.searchFocused = false
      // blur the active input if any
      document.activeElement?.blur()
    },
    onSearchBlur() {
      // 延迟失焦，让取消按钮的点击事件有时间触发
      setTimeout(() => {
        this.searchFocused = false
      }, 200)
    },
    getWidgetTitle(type) {
      const map = { weather: '天气', stats: '统计面板', quickActions: '快捷操作', recentContacts: '最近联系人', upcomingMatters: '近期事项', birthdays: '近期生日', groupOverview: '分组概览', calendarMini: '日历预览' }
      return map[type] || type
    },
    getWidgetDesc(type) {
      const map = { weather: '查看天气预报', stats: '统计数据概览', quickActions: '快速导航操作', recentContacts: '最近访问的联系人', upcomingMatters: '待办事项提醒', birthdays: '联系人生日提醒', groupOverview: '按分组查看联系人', calendarMini: '月历视图预览事项' }
      return map[type] || ''
    },
    getWidgetAccent(type) {
      const map = {
        weather: '#f59e0b',
        stats: '#3b82f6',
        quickActions: '#8b5cf6',
        recentContacts: '#10b981',
        upcomingMatters: '#ef4444',
        birthdays: '#ec4899',
        groupOverview: '#06b6d4',
        calendarMini: '#f97316'
      }
      return map[type] || '#6366f1'
    },
    getWidgetIcon(type) {
      const icons = {
        weather: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>',
        stats: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>',
        quickActions: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>',
        recentContacts: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>',
        upcomingMatters: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>',
        birthdays: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>',
        groupOverview: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>',
        calendarMini: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>',
      }
      return icons[type] || icons.stats
    },
    addWidget(w) {
      addW(w.type)
      this.$emit('added', w.type)
      this.onClose()
    }
  }
}
</script>

<!-- ==================== 样式：手机端（默认） ==================== -->
<style scoped>
/* ── 遮罩层 ── */
.awp-overlay {
  position: fixed;
  inset: 0;
  z-index: 999;
  background: rgba(0, 0, 0, 0.35);
  -webkit-backdrop-filter: blur(4px);
  backdrop-filter: blur(4px);
  opacity: 0;
  transition: opacity 0.3s cubic-bezier(0.22, 1, 0.36, 1);
  will-change: opacity;
}
.awp-overlay-visible { opacity: 1; }

/* ── 底部面板 ── */
.awp-panel-mobile {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  max-height: 82vh;
  background: var(--bg-card);
  border-radius: 24px 24px 0 0;
  padding: 0 0 env(safe-area-inset-bottom, 16px);
  transform: translateY(100%);
  transition: transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
  will-change: transform;
  box-shadow: 0 -4px 30px rgba(0, 0, 0, 0.12);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.awp-panel-visible { transform: translateY(0); }
.awp-panel-mobile.lg-glass {
  background: rgba(255, 255, 255, 0.78);
  backdrop-filter: blur(calc(36px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(36px * var(--glass-blur-scale))) saturate(200%);
  border: none;
  box-shadow: 0 -4px 40px rgba(0, 0, 0, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

/* ── 拖动指示条 ── */
.awp-handle-bar {
  width: 36px; height: 5px;
  border-radius: 3px;
  background: var(--text-muted);
  opacity: 0.3;
  margin: 8px auto 0;
  flex-shrink: 0;
}

/* ── 标题栏 ── */
.awp-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px 8px;
  flex-shrink: 0;
}
.awp-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}
.awp-close-btn {
  width: 32px; height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card-alt);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}
.awp-close-btn:hover {
  background: var(--theme-primary-glass);
  color: var(--theme-primary);
}

/* ── 搜索框 ── */
.awp-search-wrap {
  position: relative;
  margin: 8px 20px 12px;
  flex-shrink: 0;
}
.awp-search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  pointer-events: none;
}
.awp-search-input {
  width: 100%;
  height: 38px;
  padding: 0 34px 0 36px;
  border: none;
  border-radius: 10px;
  background: var(--bg-card-alt);
  font-size: 14px;
  color: var(--text-primary);
  outline: none;
  transition: background 0.2s ease, box-shadow 0.2s ease;
}
.awp-search-input::placeholder { color: var(--text-muted); }
.awp-search-input:focus {
  background: var(--bg-card);
  box-shadow: 0 0 0 2px var(--theme-primary);
}
.awp-search-clear {
  position: absolute;
  right: 6px; top: 50%;
  transform: translateY(-50%);
  width: 22px; height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  padding: 0;
  opacity: 0.6;
  transition: opacity 0.15s;
}
.awp-search-clear:hover { opacity: 1; }

/* ── 列表 ── */
.awp-list-mobile {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding: 4px 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

/* ── 列表项（手机端）─ */
.awp-item-mobile {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 10px 12px;
  cursor: pointer;
  border-radius: 14px;
  transition: background 0.15s ease, transform 0.1s ease;
  opacity: 0;
  transform: translateY(12px) scale(0.97);
  animation: awp-item-in 0.35s cubic-bezier(0.22, 1, 0.36, 1) calc(var(--i) * 0.05s + 0.15s) forwards;
}
.awp-item-mobile:hover { background: var(--bg-card-alt); }
.awp-item-mobile:active {
  transform: scale(0.97) !important;
  background: var(--bg-card-alt);
}
@keyframes awp-item-in {
  to { opacity: 1; transform: translateY(0) scale(1); }
}

.awp-item-icon-wrap {
  width: 44px; height: 44px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform 0.2s ease;
}
.awp-item-mobile:hover .awp-item-icon-wrap { transform: scale(1.08); }
.awp-item-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 22px; height: 22px;
}
.awp-item-info { flex: 1; min-width: 0; }
.awp-item-name {
  font-size: 15px;
  font-weight: 590;
  color: var(--text-primary);
  letter-spacing: -0.2px;
}
.awp-item-desc {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}
.awp-item-add-circle {
  width: 30px; height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  cursor: pointer;
  flex-shrink: 0;
  transition: transform 0.15s ease, box-shadow 0.15s ease;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.awp-item-mobile:hover .awp-item-add-circle {
  transform: scale(1.12);
  box-shadow: 0 4px 14px rgba(0,0,0,0.15);
}
.awp-item-mobile:active .awp-item-add-circle { transform: scale(0.92); }

/* ── 空状态（手机）─ */
.awp-empty {
  text-align: center;
  padding: 48px 0;
  color: var(--text-muted);
  font-size: 14px;
  opacity: 0;
  animation: awp-item-in 0.35s ease 0.3s forwards;
}
</style>

<!-- ==================== 样式：桌面端 ==================== -->
<style scoped>
/* ── 桌面遮罩 ── */
.awp-overlay-desktop {
  background: rgba(0, 0, 0, 0.4);
  -webkit-backdrop-filter: blur(6px);
  backdrop-filter: blur(6px);
}

/* ── 居中弹窗 ── */
.awp-panel-desktop {
  position: fixed;
  left: 50%;
  top: 50%;
  z-index: 1000;
  width: 560px;
  max-width: calc(100vw - 48px);
  max-height: 640px;
  background: var(--bg-card);
  border-radius: 20px;
  padding: 0;
  transform: translate(-50%, -50%) scale(0.92);
  opacity: 0;
  transition: transform 0.35s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.3s ease, box-shadow 0.3s ease;
  will-change: transform, opacity;
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--border-light);
}
.awp-panel-desktop.awp-panel-visible {
  transform: translate(-50%, -50%) scale(1);
  opacity: 1;
}
.awp-panel-desktop.lg-glass {
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(calc(40px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(40px * var(--glass-blur-scale))) saturate(200%);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.1), inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

/* ── 标题栏（桌面）─ */
.awp-header-desktop {
  padding: 20px 24px 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.awp-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  color: var(--text-primary);
}
.awp-title-row svg { flex-shrink: 0; }
.awp-title {
  font-size: 18px;
  font-weight: 650;
  letter-spacing: -0.3px;
}
.awp-close-btn-desktop {
  width: 34px; height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid var(--border-light);
  border-radius: 50%;
  cursor: pointer;
  color: var(--text-muted);
  transition: all 0.2s ease;
}
.awp-close-btn-desktop:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
}

/* ── 搜索框（桌面）─ */
.awp-search-wrap-desktop {
  position: relative;
  margin: 4px 24px 12px;
  flex-shrink: 0;
}
.awp-search-icon-desktop {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  pointer-events: none;
}
.awp-search-input-desktop {
  width: 100%;
  height: 40px;
  padding: 0 36px 0 38px;
  border: 1px solid var(--border-light);
  border-radius: 10px;
  background: var(--bg-card-alt);
  font-size: 14px;
  color: var(--text-primary);
  outline: none;
  transition: all 0.2s ease;
}
.awp-search-input-desktop::placeholder { color: var(--text-muted); }
.awp-search-input-desktop:focus {
  border-color: var(--theme-primary);
  background: var(--bg-card);
  box-shadow: 0 0 0 3px var(--theme-primary-glass);
}
.awp-search-clear-desktop {
  position: absolute;
  right: 8px; top: 50%;
  transform: translateY(-50%);
  width: 24px; height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 50%;
  background: var(--text-muted);
  color: var(--bg-card);
  font-size: 11px;
  cursor: pointer;
  padding: 0;
  transition: background 0.15s;
}
.awp-search-clear-desktop:hover { background: var(--text-secondary); }

/* ── 卡片网格 ── */
.awp-grid {
  flex: 1;
  overflow-y: auto;
  padding: 4px 24px 20px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  align-content: start;
}

/* ── 卡片（桌面端小组件项）─ */
.awp-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 20px 16px 16px;
  cursor: pointer;
  border-radius: 16px;
  border: 1px solid var(--border-light);
  background: var(--bg-card);
  transition: all 0.25s cubic-bezier(0.22, 1, 0.36, 1);
  opacity: 0;
  transform: translateY(16px);
  animation: awp-card-in 0.4s cubic-bezier(0.22, 1, 0.36, 1) calc(var(--i) * 0.06s + 0.1s) forwards;
  text-align: center;
}
.awp-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.08);
  border-color: var(--theme-primary-glass-heavy);
}
.awp-card:active {
  transform: scale(0.97) !important;
}
@keyframes awp-card-in {
  to { opacity: 1; transform: translateY(0); }
}

.awp-card-icon {
  width: 52px; height: 52px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.awp-card:hover .awp-card-icon {
  transform: scale(1.12);
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
}

.awp-card-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-top: 4px;
}
.awp-card-desc {
  font-size: 12px;
  color: var(--text-muted);
  line-height: 1.35;
}

.awp-card-add {
  margin-top: 8px;
  padding: 6px 20px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  letter-spacing: 0.3px;
}
.awp-card:hover .awp-card-add {
  transform: scale(1.05);
  box-shadow: 0 4px 14px rgba(0,0,0,0.12);
}
.awp-card:active .awp-card-add {
  transform: scale(0.95);
}

/* ── 空状态（桌面）─ */
.awp-empty-desktop {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 60px 0;
  color: var(--text-muted);
  font-size: 14px;
  opacity: 0;
  animation: awp-card-in 0.35s ease 0.2s forwards;
}
</style>

<!-- ============================================================
  全局样式（深色模式 + 液态玻璃搜索栏 + Metro 主题适配）
  ============================================================ -->
<style>
/* ── 深色模式 ── */
.dark-mode .awp-panel-mobile.lg-glass {
  background: rgba(28, 28, 32, 0.82);
  box-shadow: 0 -4px 40px rgba(0, 0, 0, 0.3), inset 0 1px 0 rgba(255, 255, 255, 0.05);
}
.dark-mode .awp-panel-desktop {
  border-color: rgba(255, 255, 255, 0.08);
}
.dark-mode .awp-panel-desktop.lg-glass {
  background: rgba(28, 28, 32, 0.78);
  border-color: rgba(255, 255, 255, 0.06);
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.35);
}
.dark-mode .awp-overlay {
  background: rgba(0, 0, 0, 0.55);
}
.dark-mode .awp-overlay-desktop {
  background: rgba(0, 0, 0, 0.6);
}

/* ═══════════════════════════════════════════
   液态玻璃 — 搜索栏（与联系人列表一致）
   胶囊造型 + 渐变边框 + 镜面高光 + 取消按钮动画
   ═══════════════════════════════════════════ */

/* ── 搜索栏容器（胶囊 + 取消按钮）─ */
.theme-liquid-glass .awp-lg-search-area {
  display: flex;
  align-items: center;
  margin: 8px 20px 14px;
  gap: 0;
}
.theme-liquid-glass .awp-lg-search-area:has(.awp-lg-search-cancel.visible) {
  gap: 10px;
}
.theme-liquid-glass .awp-lg-search-area-desktop {
  display: flex;
  align-items: center;
  margin: 4px 24px 14px;
  gap: 0;
}
.theme-liquid-glass .awp-lg-search-area-desktop:has(.awp-lg-search-cancel-desktop.visible) {
  gap: 10px;
}

/* 取消按钮可见时隐藏胶囊内清除按钮 */
.theme-liquid-glass .awp-lg-search-area:has(.awp-lg-search-cancel.visible) .awp-search-clear,
.theme-liquid-glass .awp-lg-search-area-desktop:has(.awp-lg-search-cancel-desktop.visible) .awp-search-clear-desktop {
  display: none !important;
}

/* ── 取消按钮（与搜索栏同款玻璃质感）─ */
.theme-liquid-glass .awp-lg-search-cancel,
.theme-liquid-glass .awp-lg-search-cancel-desktop {
  width: 0;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  line-height: 1;
  opacity: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: #333;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  transition:
    width 0.35s cubic-bezier(0.22, 0.61, 0.36, 1),
    opacity 0.25s ease 0.05s,
    background 0.25s ease,
    color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s cubic-bezier(0.22, 0.61, 0.36, 1);
  position: relative;
}
/* 渐变边框 */
.theme-liquid-glass .awp-lg-search-cancel::before,
.theme-liquid-glass .awp-lg-search-cancel-desktop::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 50%;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(255, 255, 255, 0.4) 20%,
    rgba(255, 255, 255, 0.06) 50%,
    rgba(0, 0, 0, 0.06) 75%,
    rgba(0, 0, 0, 0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
/* 顶部镜面高光 */
.theme-liquid-glass .awp-lg-search-cancel::after,
.theme-liquid-glass .awp-lg-search-cancel-desktop::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 7px;
  right: 7px;
  height: 9px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.55) 0%,
    rgba(255, 255, 255, 0.15) 35%,
    transparent 60%);
  pointer-events: none;
  z-index: 2;
}
.theme-liquid-glass .awp-lg-search-cancel > *,
.theme-liquid-glass .awp-lg-search-cancel-desktop > * {
  position: relative;
  z-index: 3;
  font-size: 20px;
}
.theme-liquid-glass .awp-lg-search-cancel.visible,
.theme-liquid-glass .awp-lg-search-cancel-desktop.visible {
  width: 44px;
  opacity: 1;
}
.theme-liquid-glass .awp-lg-search-cancel:hover,
.theme-liquid-glass .awp-lg-search-cancel-desktop:hover {
  background: rgba(255, 255, 255, 0.5);
  color: #333;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
  transform: scale(1.08);
}
.theme-liquid-glass .awp-lg-search-cancel:active,
.theme-liquid-glass .awp-lg-search-cancel-desktop:active {
  transform: scale(0.92);
}

/* ── 深色模式取消按钮 ── */
.theme-liquid-glass.dark-mode .awp-lg-search-cancel,
.theme-liquid-glass.dark-mode .awp-lg-search-cancel-desktop {
  background: rgba(255, 255, 255, 0.06);
  color: #ddd;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.05),
    inset 0 -1px 0 rgba(0, 0, 0, 0.4),
    0 2px 8px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .awp-lg-search-cancel::before,
.theme-liquid-glass.dark-mode .awp-lg-search-cancel-desktop::before {
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.04) 20%,
    rgba(255, 255, 255, 0.005) 50%,
    rgba(0, 0, 0, 0.25) 75%,
    rgba(0, 0, 0, 0.5) 100%);
}
.theme-liquid-glass.dark-mode .awp-lg-search-cancel::after,
.theme-liquid-glass.dark-mode .awp-lg-search-cancel-desktop::after {
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.06) 0%,
    transparent 55%);
}
.theme-liquid-glass.dark-mode .awp-lg-search-cancel:hover,
.theme-liquid-glass.dark-mode .awp-lg-search-cancel-desktop:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #ddd;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    inset 0 -1px 0 rgba(0, 0, 0, 0.5),
    0 4px 16px rgba(0, 0, 0, 0.4);
}

/* ── 输入框内清除按钮 ✕ ── */
.theme-liquid-glass .awp-search-clear-desktop {
  font-size: 13px !important;
  color: #333 !important;
}
.theme-liquid-glass.dark-mode .awp-search-clear-desktop {
  color: #ddd !important;
}

/* ── 胶囊本体（无 margin，由外层容器控制）─ */
.theme-liquid-glass .awp-search-wrap {
  position: relative;
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;
  margin: 0;
  border-radius: 100px;
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  transition:
    box-shadow 0.4s cubic-bezier(0.22, 0.61, 0.36, 1),
    background 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
}
/* 渐变边框 */
.theme-liquid-glass .awp-search-wrap::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 100px;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(255, 255, 255, 0.4) 20%,
    rgba(255, 255, 255, 0.06) 50%,
    rgba(0, 0, 0, 0.06) 75%,
    rgba(0, 0, 0, 0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
/* 顶部镜面高光 */
.theme-liquid-glass .awp-search-wrap::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 12px;
  right: 12px;
  height: 9px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.55) 0%,
    rgba(255, 255, 255, 0.15) 35%,
    transparent 60%);
  pointer-events: none;
  z-index: 3;
}
/* 聚焦状态 */
.theme-liquid-glass .awp-search-wrap:focus-within {
  background: rgba(255, 255, 255, 0.5);
  box-shadow:
    inset 0 0 0 3px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
}
.theme-liquid-glass .awp-search-wrap:focus-within::before {
  background: linear-gradient(140deg,
    var(--theme-primary-light) 0%,
    rgba(255, 255, 255, 0.5) 25%,
    rgba(255, 255, 255, 0.06) 55%,
    rgba(0, 0, 0, 0.08) 75%,
    rgba(0, 0, 0, 0.2) 100%);
}
/* 搜索图标 */
.theme-liquid-glass .awp-search-icon {
  left: 14px;
  width: 18px;
  height: 18px;
  color: #aaa;
  transition: color 0.3s ease;
  z-index: 2;
}
.theme-liquid-glass .awp-search-wrap:focus-within .awp-search-icon {
  color: var(--theme-primary);
}
/* 输入框 — 透明融入胶囊 */
.theme-liquid-glass .awp-search-input {
  height: 42px;
  line-height: 42px;
  padding-left: 42px !important;
  padding-right: 40px !important;
  background: transparent !important;
  border: none !important;
  border-radius: 100px !important;
  box-shadow: none !important;
  font-size: 15px;
  color: var(--text-primary);
  flex: 1;
  min-width: 0;
  position: relative;
  z-index: 2;
}
.theme-liquid-glass .awp-search-input::placeholder {
  color: #aaa;
  opacity: 1;
}
/* 清除按钮 — 玻璃圆 */
.theme-liquid-glass .awp-search-clear {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 1px solid rgba(0, 0, 0, 0.06);
  background: rgba(255, 255, 255, 0.5);
  color: #888;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  line-height: 1;
  z-index: 2;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: background 0.25s ease, color 0.25s ease, transform 0.25s ease;
  position: absolute;
  right: 6px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  opacity: 0.6;
}
.theme-liquid-glass .awp-search-clear svg { display: none; }
.theme-liquid-glass .awp-search-clear::after {
  content: '✕';
  font-size: 13px;
  line-height: 1;
}
.theme-liquid-glass .awp-search-clear:hover {
  background: rgba(255, 255, 255, 0.8);
  color: #333;
  transform: translateY(-50%) scale(1.08);
  opacity: 1;
}

/* ── 桌面端搜索栏（同款胶囊）─ */
.theme-liquid-glass .awp-search-wrap-desktop {
  position: relative;
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;
  margin: 0;
  border-radius: 100px;
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  transition:
    box-shadow 0.4s cubic-bezier(0.22, 0.61, 0.36, 1),
    background 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.theme-liquid-glass .awp-search-wrap-desktop::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 100px;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(255, 255, 255, 0.4) 20%,
    rgba(255, 255, 255, 0.06) 50%,
    rgba(0, 0, 0, 0.06) 75%,
    rgba(0, 0, 0, 0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
.theme-liquid-glass .awp-search-wrap-desktop::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 12px;
  right: 12px;
  height: 9px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.55) 0%,
    rgba(255, 255, 255, 0.15) 35%,
    transparent 60%);
  pointer-events: none;
  z-index: 3;
}
.theme-liquid-glass .awp-search-wrap-desktop:focus-within {
  background: rgba(255, 255, 255, 0.5);
  box-shadow:
    inset 0 0 0 3px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
}
.theme-liquid-glass .awp-search-wrap-desktop:focus-within::before {
  background: linear-gradient(140deg,
    var(--theme-primary-light) 0%,
    rgba(255, 255, 255, 0.5) 25%,
    rgba(255, 255, 255, 0.06) 55%,
    rgba(0, 0, 0, 0.08) 75%,
    rgba(0, 0, 0, 0.2) 100%);
}
.theme-liquid-glass .awp-search-icon-desktop {
  left: 14px;
  width: 18px;
  height: 18px;
  color: #aaa;
  transition: color 0.3s ease;
  z-index: 2;
}
.theme-liquid-glass .awp-search-wrap-desktop:focus-within .awp-search-icon-desktop {
  color: var(--theme-primary);
}
.theme-liquid-glass .awp-search-input-desktop {
  height: 42px;
  line-height: 42px;
  padding-left: 42px !important;
  padding-right: 40px !important;
  background: transparent !important;
  border: none !important;
  border-radius: 100px !important;
  box-shadow: none !important;
  font-size: 15px;
  color: var(--text-primary);
  flex: 1;
  min-width: 0;
  position: relative;
  z-index: 2;
}
.theme-liquid-glass .awp-search-input-desktop::placeholder {
  color: #aaa;
  opacity: 1;
}
.theme-liquid-glass .awp-search-clear-desktop {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 1px solid rgba(0, 0, 0, 0.06);
  background: rgba(255, 255, 255, 0.5);
  color: #888;
  font-size: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  line-height: 1;
  z-index: 2;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: background 0.25s ease, color 0.25s ease, transform 0.25s ease;
  position: absolute;
  right: 6px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
}
.theme-liquid-glass .awp-search-clear-desktop:hover {
  background: rgba(255, 255, 255, 0.8);
  color: #333;
  transform: translateY(-50%) scale(1.08);
}

/* ── 液态玻璃深色搜索栏 ── */
.theme-liquid-glass.dark-mode .awp-search-wrap,
.theme-liquid-glass.dark-mode .awp-search-wrap-desktop {
  background: rgba(255, 255, 255, 0.06);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.05),
    inset 0 -1px 0 rgba(0, 0, 0, 0.4),
    0 2px 8px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .awp-search-wrap::before,
.theme-liquid-glass.dark-mode .awp-search-wrap-desktop::before {
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.04) 20%,
    rgba(255, 255, 255, 0.005) 50%,
    rgba(0, 0, 0, 0.25) 75%,
    rgba(0, 0, 0, 0.5) 100%);
}
.theme-liquid-glass.dark-mode .awp-search-wrap::after,
.theme-liquid-glass.dark-mode .awp-search-wrap-desktop::after {
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.06) 0%,
    transparent 55%);
}
.theme-liquid-glass.dark-mode .awp-search-wrap:focus-within,
.theme-liquid-glass.dark-mode .awp-search-wrap-desktop:focus-within {
  background: rgba(255, 255, 255, 0.1);
  box-shadow:
    inset 0 0 0 3px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    inset 0 -1px 0 rgba(0, 0, 0, 0.5),
    0 4px 16px rgba(0, 0, 0, 0.4);
}
.theme-liquid-glass.dark-mode .awp-search-input,
.theme-liquid-glass.dark-mode .awp-search-input-desktop {
  color: #fff;
}
.theme-liquid-glass.dark-mode .awp-search-input::placeholder,
.theme-liquid-glass.dark-mode .awp-search-input-desktop::placeholder {
  color: #777;
}
.theme-liquid-glass.dark-mode .awp-search-icon,
.theme-liquid-glass.dark-mode .awp-search-icon-desktop {
  color: #888;
}
.theme-liquid-glass.dark-mode .awp-search-wrap:focus-within .awp-search-icon,
.theme-liquid-glass.dark-mode .awp-search-wrap-desktop:focus-within .awp-search-icon-desktop {
  color: var(--theme-primary-light);
}
.theme-liquid-glass.dark-mode .awp-search-clear,
.theme-liquid-glass.dark-mode .awp-search-clear-desktop {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.06);
  color: #aaa;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .awp-search-clear:hover,
.theme-liquid-glass.dark-mode .awp-search-clear-desktop:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #eee;
}
.dark-mode .awp-overlay-desktop {
  background: rgba(0, 0, 0, 0.6);
}
.dark-mode .awp-card {
  border-color: rgba(255, 255, 255, 0.06);
  background: rgba(255, 255, 255, 0.04);
}
.dark-mode .awp-card:hover {
  border-color: var(--theme-primary-glass);
  background: rgba(255, 255, 255, 0.06);
}

/* ═══════════════════════════════════════════
   液态玻璃 — 关闭按钮（与搜索胶囊同款）
   ═══════════════════════════════════════════ */
.theme-liquid-glass .awp-close-btn,
.theme-liquid-glass .awp-close-btn-desktop {
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: #888;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  position: relative;
  transition:
    background 0.25s ease,
    color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.theme-liquid-glass .awp-close-btn::before,
.theme-liquid-glass .awp-close-btn-desktop::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 50%;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(255, 255, 255, 0.4) 20%,
    rgba(255, 255, 255, 0.06) 50%,
    rgba(0, 0, 0, 0.06) 75%,
    rgba(0, 0, 0, 0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
.theme-liquid-glass .awp-close-btn::after,
.theme-liquid-glass .awp-close-btn-desktop::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 7px;
  right: 7px;
  height: 8px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.55) 0%,
    rgba(255, 255, 255, 0.15) 35%,
    transparent 60%);
  pointer-events: none;
  z-index: 2;
}
.theme-liquid-glass .awp-close-btn svg,
.theme-liquid-glass .awp-close-btn-desktop svg {
  position: relative;
  z-index: 3;
}
.theme-liquid-glass .awp-close-btn:hover,
.theme-liquid-glass .awp-close-btn-desktop:hover {
  background: rgba(255, 255, 255, 0.5);
  color: var(--theme-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
  transform: scale(1.08);
}
.theme-liquid-glass .awp-close-btn:active,
.theme-liquid-glass .awp-close-btn-desktop:active {
  transform: scale(0.92);
}
/* 液态玻璃深色 */
.theme-liquid-glass.dark-mode .awp-close-btn,
.theme-liquid-glass.dark-mode .awp-close-btn-desktop {
  background: rgba(255, 255, 255, 0.06);
  color: #aaa;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.05),
    inset 0 -1px 0 rgba(0, 0, 0, 0.4),
    0 2px 8px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .awp-close-btn::before,
.theme-liquid-glass.dark-mode .awp-close-btn-desktop::before {
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.04) 20%,
    rgba(255, 255, 255, 0.005) 50%,
    rgba(0, 0, 0, 0.25) 75%,
    rgba(0, 0, 0, 0.5) 100%);
}
.theme-liquid-glass.dark-mode .awp-close-btn::after,
.theme-liquid-glass.dark-mode .awp-close-btn-desktop::after {
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.06) 0%,
    transparent 55%);
}
.theme-liquid-glass.dark-mode .awp-close-btn:hover,
.theme-liquid-glass.dark-mode .awp-close-btn-desktop:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #eee;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    inset 0 -1px 0 rgba(0, 0, 0, 0.5),
    0 4px 16px rgba(0, 0, 0, 0.4);
}

/* ═══════════════════════════════════════════
   Metro 主题 — 扁平/直角/无玻璃效果
   ═══════════════════════════════════════════ */
.theme-metro .awp-panel-mobile {
  border-radius: 0 !important;
  box-shadow: none !important;
  border-top: 2px solid var(--theme-primary);
}
.theme-metro .awp-panel-desktop {
  border-radius: 0 !important;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12) !important;
  border: 2px solid var(--theme-primary);
}
.theme-metro .awp-handle-bar {
  display: none !important;
}
.theme-metro .awp-lg-search-cancel,
.theme-metro .awp-lg-search-cancel-desktop {
  display: none !important;
}
.theme-metro .awp-close-btn,
.theme-metro .awp-close-btn-desktop {
  border-radius: 0 !important;
  border: 1px solid var(--theme-primary) !important;
  color: var(--theme-primary) !important;
  background: transparent !important;
  box-shadow: none !important;
}
.theme-metro .awp-close-btn::before,
.theme-metro .awp-close-btn-desktop::before,
.theme-metro .awp-close-btn::after,
.theme-metro .awp-close-btn-desktop::after {
  display: none !important;
}
.theme-metro .awp-close-btn:hover,
.theme-metro .awp-close-btn-desktop:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
}
.theme-metro .awp-close-btn-desktop {
  width: 32px;
  height: 32px;
}
.theme-metro .awp-close-btn-desktop svg {
  width: 16px;
  height: 16px;
}
.theme-metro .awp-search-input,
.theme-metro .awp-search-input-desktop {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
  background: var(--bg-card) !important;
}
.theme-metro .awp-search-input:focus,
.theme-metro .awp-search-input-desktop:focus {
  border-color: var(--theme-primary) !important;
  box-shadow: none !important;
}
.theme-metro .awp-search-clear-desktop {
  border-radius: 0 !important;
  background: var(--theme-primary) !important;
  color: #fff !important;
}
.theme-metro .awp-item-icon-wrap {
  border-radius: 0 !important;
}
.theme-metro .awp-item-add-circle {
  border-radius: 0 !important;
  box-shadow: none !important;
  width: 28px;
  height: 28px;
}
.theme-metro .awp-item-mobile {
  border-radius: 0 !important;
}
.theme-metro .awp-item-mobile:hover {
  border-left: 3px solid var(--theme-primary);
  padding-left: 9px;
}
.theme-metro .awp-card {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
  box-shadow: none !important;
  background: var(--bg-card) !important;
}
.theme-metro .awp-card:hover {
  transform: none !important;
  border-color: var(--theme-primary) !important;
  box-shadow: none !important;
  background: var(--bg-card-alt) !important;
}
.theme-metro .awp-card:active {
  transform: scale(0.98) !important;
}
.theme-metro .awp-card-icon {
  border-radius: 0 !important;
}
.theme-metro .awp-card-add {
  border-radius: 0 !important;
  padding: 5px 18px !important;
}
.theme-metro .awp-card:hover .awp-card-add {
  transform: none !important;
  box-shadow: none !important;
}
.theme-metro .awp-header-desktop .awp-title-row svg {
  display: none !important;
}
.theme-metro .awp-header-desktop .awp-title {
  font-weight: 600;
  letter-spacing: 0.5px;
  text-transform: uppercase;
  font-size: 16px;
}
.theme-metro .awp-overlay-desktop {
  -webkit-backdrop-filter: none !important;
  backdrop-filter: none !important;
}
.theme-metro.dark-mode .awp-panel-mobile {
  border-top-color: var(--theme-primary) !important;
}
.theme-metro.dark-mode .awp-panel-desktop {
  border-color: var(--theme-primary) !important;
}
.theme-metro.dark-mode .awp-card:hover {
  background: rgba(255, 255, 255, 0.06) !important;
}

/* Metro 模式下深色覆盖 */
.theme-metro.dark-mode .awp-panel-mobile {
  background: #1b1b1b !important;
}
.theme-metro.dark-mode .awp-panel-desktop {
  background: #1b1b1b !important;
}
</style>
