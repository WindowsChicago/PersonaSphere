<template>
  <div id="app">
    <router-view v-slot="{ Component, route }">
      <transition :name="route.meta.transition || 'route-fade'" mode="out-in">
        <component :is="Component" :key="route.matched[0]?.path || route.path" />
      </transition>
    </router-view>
    <ToastContainer />
    <ConfirmDialog />
  </div>
</template>

<script>
import ToastContainer from './components/ToastContainer.vue'
import ConfirmDialog from './components/ConfirmDialog.vue'

export default {
  name: 'App',
  components: { ToastContainer, ConfirmDialog },
  mounted() {
    // 全局阻止 Android 长按图片弹出"保存图片"上下文菜单
    // （iOS 由 CSS -webkit-touch-callout 控制）
    this._imgCtxHandler = (e) => {
      if (e.target.tagName === 'IMG' && !e.target.classList.contains('img-save-allowed')) {
        e.preventDefault()
      }
    }
    document.addEventListener('contextmenu', this._imgCtxHandler)
  },
  beforeUnmount() {
    document.removeEventListener('contextmenu', this._imgCtxHandler)
  }
}
</script>

<style>
#app {
  min-height: 100vh;
  background: var(--bg-main, #f0f2f5);
}

/* ============================================
   全局路由过渡动画
   ============================================ */

/* 默认：淡入淡出 + 微位移 */
.route-fade-enter-active,
.route-fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.route-fade-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.route-fade-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}

/* 登录 ↔ 注册：水平滑动（方向相反） */
.route-slide-enter-active,
.route-slide-leave-active {
  transition: opacity 0.35s ease, transform 0.35s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.route-slide-enter-from {
  opacity: 0;
  transform: translateX(60px);
}

.route-slide-leave-to {
  opacity: 0;
  transform: translateX(-60px);
}

/* ============================================
   液态玻璃 Dock 缩放动画关键帧（全局共享）
   首页小组件触发二级界面时使用
   ============================================ */

@keyframes lg-dock-expand {
  0% { opacity: 0; transform: scale(0.18); }
  45% { opacity: 0.85; transform: scale(0.92); }
  100% { opacity: 1; transform: scale(1); }
}

@keyframes lg-dock-shrink {
  0% { opacity: 1; transform: scale(1); }
  100% { opacity: 0; transform: scale(0.2); }
}

/* ============================================
   液态玻璃主题：小组件文件夹覆盖层 Dock 缩放动画
   覆盖层背景保持淡入/淡出，卡片使用 Dock 缩放
   ============================================ */

.theme-liquid-glass .folder-expand-enter-active {
  animation: overlay-fade-in 0.25s ease-out;
}
.theme-liquid-glass .folder-expand-leave-active {
  animation: overlay-fade-in 0.22s ease-in reverse;
}
/* 直接作用于卡片本身而非通过 enter-active，避免与组件内 scoped CSS 加载顺序冲突导致闪烁 */
.theme-liquid-glass .folder-card {
  animation: lg-dock-expand 0.4s cubic-bezier(0.32, 0.72, 0, 1) both !important;
  transform-origin: var(--folder-origin-x, 50%) var(--folder-origin-y, 50%) !important;
}
.theme-liquid-glass .folder-expand-leave-active .folder-card {
  animation: lg-dock-shrink 0.22s cubic-bezier(0.55, 0.06, 0.68, 0.19) both !important;
  transform-origin: var(--folder-origin-x, 50%) var(--folder-origin-y, 50%) !important;
}

/* ============================================
   Metro 主题：小组件文件夹覆盖层简洁动画
   无缩放，纯淡入 + 微上移
   ============================================ */
.theme-metro .folder-expand-enter-active {
  animation: overlay-fade-in 0.2s ease-out;
}
.theme-metro .folder-expand-leave-active {
  animation: overlay-fade-in 0.15s ease-in reverse;
}
.theme-metro .folder-card {
  animation: metro-rise-in 0.25s cubic-bezier(0.4, 0, 0.2, 1) both !important;
}
.theme-metro .folder-expand-leave-active .folder-card {
  animation: metro-rise-out 0.15s cubic-bezier(0.4, 0, 0.2, 1) both !important;
}

@keyframes metro-rise-in {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes metro-rise-out {
  from { opacity: 1; transform: translateY(0); }
  to { opacity: 0; transform: translateY(5px); }
}

@keyframes overlay-fade-in {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>
