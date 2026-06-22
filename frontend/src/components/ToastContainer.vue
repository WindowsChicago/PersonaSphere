<template>
  <Teleport to="body">
    <div
      class="toast-container"
      :class="[
        themeStore.themeMode === 'liquidGlass' ? 'toast-glass' : 'toast-metro',
        themeStore.darkMode ? 'toast-dark' : 'toast-light'
      ]"
      aria-live="polite"
    >
      <TransitionGroup name="toast">
        <div
          v-for="t in toast.list"
          :key="t.id"
          class="toast-item"
          :class="'toast-' + t.type"
          @click="toast.dismiss(t.id)"
        >
          <span class="toast-icon">
            <svg v-if="t.type === 'success'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
            <svg v-else-if="t.type === 'error'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
            <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><line x1="12" y1="6" x2="12" y2="13"/><circle cx="12" cy="17" r="0.5" fill="currentColor"/></svg>
          </span>
          <span class="toast-msg">{{ t.message }}</span>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<script>
import { toast } from '../utils/toast'
import { theme } from '../store/theme'
export default {
  name: 'ToastContainer',
  data() {
    return { toast, themeStore: theme }
  }
}
</script>

<style scoped>
.toast-container {
  position: fixed;
  top: 16px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 9999;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  pointer-events: none;
  width: auto;
  max-width: calc(100vw - 32px);
}

.toast-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  font-size: 14px;
  font-weight: 500;
  pointer-events: auto;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.22, 0.61, 0.36, 1);
  user-select: none;
}

/* ============================================
   Metro 扁平风格
   ============================================ */
.toast-metro .toast-item {
  border: none;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12);
}

.toast-metro.toast-light .toast-success {
  background: #34a853;
  color: #fff;
}
.toast-metro.toast-light .toast-error {
  background: #ea4335;
  color: #fff;
}
.toast-metro.toast-light .toast-info {
  background: #1a73e8;
  color: #fff;
}

.toast-metro.toast-dark .toast-success {
  background: #1e8e3e;
  color: #e8e8e8;
}
.toast-metro.toast-dark .toast-error {
  background: #c5221f;
  color: #e8e8e8;
}
.toast-metro.toast-dark .toast-info {
  background: #1557b0;
  color: #e8e8e8;
}

/* ============================================
   液态玻璃风格
   ============================================ */
.toast-glass .toast-item {
  border-radius: 100px;
  border: 1px solid rgba(255,255,255,0.2);
  backdrop-filter: blur(calc(20px * var(--glass-blur-scale))) saturate(180%);
  -webkit-backdrop-filter: blur(calc(20px * var(--glass-blur-scale))) saturate(180%);
  box-shadow: 0 4px 24px rgba(0,0,0,0.15);
}

.toast-glass .toast-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 28px rgba(0,0,0,0.2);
}

.toast-glass.toast-light .toast-success {
  background: rgba(52,168,83,0.92);
  color: #fff;
}
.toast-glass.toast-light .toast-error {
  background: rgba(234,67,53,0.92);
  color: #fff;
}
.toast-glass.toast-light .toast-info {
  background: rgba(26,115,232,0.92);
  color: #fff;
}

.toast-glass.toast-dark .toast-success {
  background: rgba(30,142,62,0.88);
  color: #e8e8e8;
  border-color: rgba(255,255,255,0.08);
  box-shadow: 0 4px 24px rgba(0,0,0,0.35);
}
.toast-glass.toast-dark .toast-error {
  background: rgba(197,34,31,0.88);
  color: #e8e8e8;
  border-color: rgba(255,255,255,0.08);
  box-shadow: 0 4px 24px rgba(0,0,0,0.35);
}
.toast-glass.toast-dark .toast-info {
  background: rgba(21,87,176,0.88);
  color: #e8e8e8;
  border-color: rgba(255,255,255,0.08);
  box-shadow: 0 4px 24px rgba(0,0,0,0.35);
}

.toast-icon {
  flex-shrink: 0;
  display: flex;
  align-items: center;
}

.toast-msg {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 320px;
}

/* 过渡动画 */
.toast-enter-active {
  transition: all 0.35s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.toast-leave-active {
  transition: all 0.25s cubic-bezier(0.55, 0.06, 0.68, 0.19);
}
.toast-enter-from {
  opacity: 0;
  transform: translateY(-20px) scale(0.9);
}
.toast-leave-to {
  opacity: 0;
  transform: translateY(-12px) scale(0.95);
}
</style>
