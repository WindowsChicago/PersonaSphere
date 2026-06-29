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
</style>
