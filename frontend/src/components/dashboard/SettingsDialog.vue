<template>
  <Teleport to="body">
    <Transition name="settings-dock" appear>
      <div v-if="!closing" class="settings-overlay" @click.self="handleClose" ref="overlayRef">
        <div
          class="settings-dialog"
          :class="{ 'lg-glass-folder': themeStore.themeMode === 'liquidGlass' }"
          :style="dialogStyle"
          ref="dialogRef"
        >
          <div class="settings-dialog-header">
            <span class="settings-dialog-title">{{ widgetTitle }}设置</span>
            <button class="settings-dialog-close" @click="handleClose" title="关闭">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
            </button>
          </div>
          <div class="settings-dialog-body">
            <component
              :is="settingsComponent"
              :settings="widgetSettings"
              @save="onSave"
            />
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script>
import { theme } from '../../store/theme'
import { getWidget, updateWidgetSettings } from '../../store/widgets'
import StatsSettings from './settings/StatsSettings.vue'
import QuickActionsSettings from './settings/QuickActionsSettings.vue'
import RecentContactsSettings from './settings/RecentContactsSettings.vue'
import UpcomingMattersSettings from './settings/UpcomingMattersSettings.vue'
import BirthdaySettings from './settings/BirthdaySettings.vue'
import GroupOverviewSettings from './settings/GroupOverviewSettings.vue'
import CalendarMiniSettings from './settings/CalendarMiniSettings.vue'

const COMPONENT_MAP = {
  stats: StatsSettings,
  quickActions: QuickActionsSettings,
  recentContacts: RecentContactsSettings,
  upcomingMatters: UpcomingMattersSettings,
  birthdays: BirthdaySettings,
  groupOverview: GroupOverviewSettings,
  calendarMini: CalendarMiniSettings
}

export default {
  name: 'SettingsDialog',
  props: {
    widgetId: { type: String, required: true },
    originX: { type: Number, default: 50 },
    originY: { type: Number, default: 50 }
  },
  emits: ['close', 'saved'],
  data() {
    return {
      themeStore: theme,
      closing: false,
      originStyle: {}
    }
  },
  computed: {
    widget() {
      return getWidget(this.widgetId)
    },
    widgetTitle() {
      return this.widget?.title || ''
    },
    widgetSettings() {
      return this.widget?.settings || {}
    },
    settingsComponent() {
      return COMPONENT_MAP[this.widget?.type] || null
    },
    dialogStyle() {
      return this.originStyle
    }
  },
  mounted() {
    this._captureOrigin(this.originX, this.originY)
  },
  methods: {
    _captureOrigin(cx, cy) {
      this.$nextTick(() => {
        requestAnimationFrame(() => {
          const el = this.$refs.dialogRef
          if (!el) return
          const rect = el.getBoundingClientRect()
          const ox = ((cx - rect.left) / rect.width * 100).toFixed(2)
          const oy = ((cy - rect.top) / rect.height * 100).toFixed(2)
          this.originStyle = {
            '--lg-origin-x': ox + '%',
            '--lg-origin-y': oy + '%'
          }
        })
      })
    },
    handleClose() {
      this.closing = true
      setTimeout(() => {
        this.$emit('close')
      }, 250)
    },
    onSave(newSettings) {
      updateWidgetSettings(this.widgetId, newSettings)
      this.$emit('saved', this.widgetId)
      this.handleClose()
    }
  }
}
</script>

<style scoped>
.settings-overlay {
  position: fixed;
  inset: 0;
  z-index: 300;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.35);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}
.settings-dialog {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 18px 20px;
  min-width: 320px;
  max-width: 500px;
  width: 88vw;
  max-height: 80vh;
  overflow-y: auto;
  transform-origin: var(--lg-origin-x, 50%) var(--lg-origin-y, 50%);
}
.settings-dialog.lg-glass-folder {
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
.settings-dialog.lg-glass-folder > * {
  position: relative;
  z-index: 2;
}
.settings-dialog.lg-glass-folder::before {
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
.settings-dialog.lg-glass-folder::after {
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
.dark-mode .settings-dialog.lg-glass-folder {
  position: relative;
  background: rgba(24,24,28,calc(0.55 * var(--glass-opacity-scale))) !important;
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale)));
  border-radius: 28px !important;
  border: 1px solid transparent !important;
  background-clip: padding-box;
  overflow: visible;
  box-shadow:
    0 8px 48px rgba(0,0,0,0.4),
    0 2px 8px rgba(0,0,0,0.25),
    inset 0 1px 0 rgba(255,255,255,0.06),
    inset 1px 0 0 rgba(255,255,255,0.02),
    inset 0 -1px 0 rgba(0,0,0,0.35),
    inset -1px 0 0 rgba(0,0,0,0.25);
  transform: translateZ(0);
  will-change: transform;
}
.dark-mode .settings-dialog.lg-glass-folder::before {
  background: linear-gradient(140deg,
    rgba(255,255,255,0.1) 0%,
    rgba(255,255,255,0.04) 20%,
    rgba(255,255,255,0.01) 45%,
    rgba(0,0,0,0.3) 70%,
    rgba(0,0,0,0.5) 100%);
}
.dark-mode .settings-dialog.lg-glass-folder::after {
  background: radial-gradient(ellipse at center,
    rgba(255,255,255,0.05) 0%,
    rgba(255,255,255,0.015) 35%,
    transparent 65%);
}
.settings-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding-bottom: 12px;
}
.settings-dialog-title {
  font-size: 17px;
  font-weight: 700;
  color: var(--text-primary, #1a1a2e);
}
.settings-dialog-close {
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
.settings-dialog-close:hover {
  background: rgba(0,0,0,0.06);
  color: var(--text-primary);
}
.settings-dialog-body {
  min-height: 60px;
  position: relative;
  z-index: 2;
}
</style>

<!-- 液态玻璃 + Metro 关闭按钮统一覆盖 -->
<style>
/* ── 液态玻璃：关闭按钮与二级界面同款 ── */
.theme-liquid-glass .settings-dialog-close {
  background: none;
  border: none;
  color: var(--text-muted, #999);
  cursor: pointer;
  padding: 6px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s, color 0.2s, transform 0.25s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.theme-liquid-glass .settings-dialog-close:hover {
  background: rgba(0,0,0,0.06);
  color: var(--text-primary);
  transform: scale(1.08);
}
.theme-liquid-glass .settings-dialog-close:active {
  transform: scale(0.92);
}

/* ── Metro：扁平直角 ── */
.theme-metro .settings-dialog-close {
  border-radius: 0 !important;
  border: 1px solid var(--theme-primary) !important;
  color: var(--theme-primary) !important;
  background: transparent !important;
  box-shadow: none !important;
}
.theme-metro .settings-dialog-close::before,
.theme-metro .settings-dialog-close::after {
  display: none !important;
}
.theme-metro .settings-dialog-close:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
  transform: none !important;
}

/* ============================================
   设置弹窗展开动画 — 从点击位置 Dock 展开
   ============================================ */
.settings-dock-enter-active {
  animation: overlay-fade-in 0.25s ease-out;
}
.settings-dock-leave-active {
  animation: overlay-fade-in 0.2s ease-in reverse;
}
.settings-dock-enter-active .settings-dialog {
  animation: lg-dock-expand 0.4s cubic-bezier(0.32, 0.72, 0, 1) both;
}
.settings-dock-leave-active .settings-dialog {
  animation: lg-dock-shrink 0.22s cubic-bezier(0.55, 0.06, 0.68, 0.19) both;
}

/* ── Metro 主题：无缩放，纯淡入 + 微上移 ── */
.theme-metro .settings-dock-enter-active .settings-dialog {
  animation: metro-rise-in 0.25s cubic-bezier(0.4, 0, 0.2, 1) both;
}
.theme-metro .settings-dock-leave-active .settings-dialog {
  animation: metro-rise-out 0.15s cubic-bezier(0.4, 0, 0.2, 1) both;
}

@keyframes overlay-fade-in {
  from { opacity: 0; }
  to { opacity: 1; }
}

/* ── Metro：设置对话框 ── */
.theme-metro .settings-dialog {
  border: 2px solid var(--theme-primary);
  border-radius: 0 !important;
}
.theme-metro .settings-overlay {
  background: rgba(0,0,0,0.5);
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
}
.theme-metro.dark-mode .settings-dialog {
  border-color: var(--theme-primary);
}
.theme-metro .settings-dialog-header {
  padding-bottom: 10px;
}
.theme-metro .settings-dialog-body .btn {
  border-radius: 0;
}

/* ── 暗色模式下常规背景 ── */
.dark-mode .settings-dialog {
  background: var(--bg-card, #1e1e2e) !important;
  border-color: var(--border-light) !important;
}

/* ── 手机模式适配 ── */
@media (max-width: 768px) {
  .settings-dialog {
    min-width: 240px;
    max-width: 380px;
    width: 94vw;
    padding: 14px 16px;
  }
  .settings-dialog.lg-glass-folder {
    border-radius: 16px !important;
  }
  .settings-dialog.lg-glass-folder::before {
    border-radius: 16px;
  }
}
</style>
