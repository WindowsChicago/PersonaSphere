<template>
  <Teleport to="body">
    <div class="settings-overlay" @click.self="$emit('close')">
      <div class="settings-dialog" :class="{ 'lg-glass': themeStore.themeMode === 'liquidGlass' }">
        <div class="settings-dialog-header">
          <span>{{ widgetTitle }}设置</span>
          <button class="close-btn" @click="$emit('close')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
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
    widgetId: { type: String, required: true }
  },
  emits: ['close', 'saved'],
  data() {
    return {
      themeStore: theme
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
    }
  },
  methods: {
    onSave(newSettings) {
      updateWidgetSettings(this.widgetId, newSettings)
      this.$emit('saved', this.widgetId)
      this.$emit('close')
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
}
.settings-dialog {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 18px 20px;
  width: 400px;
  max-width: 88vw;
  max-height: 80vh;
  overflow-y: auto;
  border-radius: var(--dialog-radius, 0);
}
.settings-dialog.lg-glass {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(calc(30px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(30px * var(--glass-blur-scale))) saturate(200%);
  border: 1px solid rgba(255,255,255,0.5);
  border-radius: 24px;
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.8), 0 8px 40px rgba(0,0,0,0.1);
}
.dark-mode .settings-dialog.lg-glass {
  background: rgba(28,28,32,0.88);
  border-color: rgba(255,255,255,0.08);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 8px 40px rgba(0,0,0,0.5);
}
.settings-dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}
.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card-alt);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  color: var(--text-secondary);
  padding: 0;
  line-height: 1;
  transition: all 0.2s ease;
  flex-shrink: 0;
}
.close-btn:hover {
  background: var(--theme-primary-glass);
  color: var(--theme-primary);
}
.close-btn svg {
  width: 16px;
  height: 16px;
  display: block;
}
.settings-dialog-body {
  min-height: 60px;
}
</style>

<!-- 液态玻璃 + Metro 关闭按钮统一覆盖 -->
<style>
/* ── 液态玻璃：关闭按钮与搜索胶囊同款玻璃质感 ── */
.theme-liquid-glass .close-btn {
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: #888;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  color: var(--text-secondary);
  position: relative;
  transition:
    background 0.25s ease,
    color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s cubic-bezier(0.22, 0.61, 0.36, 1);
}
/* 渐变边框 */
.theme-liquid-glass .close-btn::before {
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
.theme-liquid-glass .close-btn::after {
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
.theme-liquid-glass .close-btn svg {
  position: relative;
  z-index: 3;
}
.theme-liquid-glass .close-btn:hover {
  background: rgba(255, 255, 255, 0.5);
  color: var(--text-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
  transform: scale(1.08);
}
.theme-liquid-glass .close-btn:active {
  transform: scale(0.92);
}

/* ── 液态玻璃深色 ── */
.theme-liquid-glass.dark-mode .close-btn {
  background: rgba(255, 255, 255, 0.06);
  color: var(--text-secondary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.05),
    inset 0 -1px 0 rgba(0, 0, 0, 0.4),
    0 2px 8px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .close-btn::before {
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.04) 20%,
    rgba(255, 255, 255, 0.005) 50%,
    rgba(0, 0, 0, 0.25) 75%,
    rgba(0, 0, 0, 0.5) 100%);
}
.theme-liquid-glass.dark-mode .close-btn::after {
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.06) 0%,
    transparent 55%);
}
.theme-liquid-glass.dark-mode .close-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: var(--text-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    inset 0 -1px 0 rgba(0, 0, 0, 0.5),
    0 4px 16px rgba(0, 0, 0, 0.4);
}

/* ── Metro：扁平直角 ── */
.theme-metro .close-btn {
  border-radius: 0 !important;
  border: 1px solid var(--theme-primary) !important;
  color: var(--theme-primary) !important;
  background: transparent !important;
  box-shadow: none !important;
}
.theme-metro .close-btn::before,
.theme-metro .close-btn::after {
  display: none !important;
}
.theme-metro .close-btn:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
  transform: none !important;
}

/* ── Metro：设置对话框 ── */
.theme-metro .settings-dialog {
  --dialog-radius: 0;
  border: 2px solid var(--theme-primary);
}
.theme-metro .settings-overlay {
  background: rgba(0,0,0,0.5);
}
.theme-metro.dark-mode .settings-dialog {
  border-color: var(--theme-primary);
}
.theme-metro .settings-dialog-header {
  border-bottom: 2px solid var(--theme-primary);
  padding-bottom: 10px;
}
.theme-metro .settings-dialog-body .btn {
  border-radius: 0;
}

/* ── 液态玻璃：设置对话框（非玻璃模式的基本圆角） ── */
.theme-liquid-glass .settings-dialog:not(.lg-glass) {
  --dialog-radius: 20px;
  border: 1px solid var(--border-light);
}
.theme-liquid-glass.dark-mode .settings-dialog:not(.lg-glass) {
  border-color: rgba(255,255,255,0.08);
}

/* ── 手机模式适配 ── */
@media (max-width: 768px) {
  .settings-dialog {
    max-width: 94vw;
    padding: 14px 16px;
  }
}
</style>
