<template>
  <Teleport to="body">
    <Transition name="confirm-overlay">
      <div
        v-if="dialog.show"
        class="confirm-overlay"
        :class="[themeMode, isDark ? 'dark-mode' : '', isMobile ? 'mobile' : '']"
        @click.self="handleCancel"
      >
        <Transition name="confirm-dialog" appear>
          <div
            v-if="dialog.show"
            ref="dialogCard"
            class="confirm-dialog-card"
            :class="[themeMode, 'type-' + (dialog.type || 'info')]"
            role="dialog"
            aria-modal="true"
            :aria-labelledby="'confirm-title-' + dialog.id"
          >
            <!-- 图标区 -->
            <div class="confirm-icon-wrap">
              <div class="confirm-icon">
                <!-- 危险 / ! 图标 — 粗体叹号，半透明底色圆 -->
                <svg v-if="dialog.type === 'danger'" class="confirm-svg" viewBox="0 0 24 24" fill="none">
                  <circle cx="12" cy="12" r="10.5" fill="currentColor" fill-opacity=".1"/>
                  <circle cx="12" cy="12" r="9.5" stroke="currentColor" stroke-width="1.4"/>
                  <path d="M12 6v7" stroke="currentColor" stroke-width="2.8" stroke-linecap="round"/>
                  <circle cx="12" cy="16.5" r="1.2" fill="currentColor"/>
                </svg>
                <!-- 警告 / 叹号图标 — 粗体叹号，半透明底色圆 -->
                <svg v-else-if="dialog.type === 'warning'" class="confirm-svg" viewBox="0 0 24 24" fill="none">
                  <circle cx="12" cy="12" r="10.5" fill="currentColor" fill-opacity=".1"/>
                  <circle cx="12" cy="12" r="9.5" stroke="currentColor" stroke-width="1.4"/>
                  <path d="M12 6v7" stroke="currentColor" stroke-width="2.8" stroke-linecap="round"/>
                  <circle cx="12" cy="16.5" r="1.2" fill="currentColor"/>
                </svg>
                <!-- 信息 / i 图标 — 粗体 i，半透明底色圆 -->
                <svg v-else class="confirm-svg" viewBox="0 0 24 24" fill="none">
                  <circle cx="12" cy="12" r="10.5" fill="currentColor" fill-opacity=".1"/>
                  <circle cx="12" cy="12" r="9.5" stroke="currentColor" stroke-width="1.4"/>
                  <circle cx="12" cy="7.2" r="1.2" fill="currentColor"/>
                  <path d="M12 10.5v7" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"/>
                </svg>
              </div>
            </div>

            <!-- 标题 -->
            <h3 v-if="dialog.title" :id="'confirm-title-' + dialog.id" class="confirm-title">
              {{ dialog.title }}
            </h3>

            <!-- 消息内容 -->
            <p class="confirm-message">{{ dialog.message }}</p>

            <!-- 按钮区 -->
            <div class="confirm-actions">
              <button
                class="confirm-btn confirm-btn-cancel"
                :class="{ 'btn-refocus': focusBtn === 'cancel' }"
                @click="handleCancel"
                ref="cancelBtn"
              >{{ dialog.cancelText || '取消' }}</button>
              <button
                class="confirm-btn confirm-btn-ok"
                :class="['btn-type-' + (dialog.type || 'info'), { 'btn-refocus': focusBtn === 'ok' }]"
                @click="handleOk"
                ref="okBtn"
              >{{ dialog.confirmText || '确定' }}</button>
            </div>
          </div>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>

<script>
import { confirm, dialogStateRef } from '../utils/confirm'
import { theme } from '../store/theme'

export default {
  name: 'ConfirmDialog',
  data() {
    return {
      dialogState: dialogStateRef,
      theme,
      focusBtn: 'ok'
    }
  },
  computed: {
    dialog() {
      return this.dialogState
    },
    themeMode() {
      return this.theme.themeMode === 'liquidGlass' ? 'liquidGlass' : 'metro'
    },
    isDark() {
      return this.theme.darkMode
    },
    isMobile() {
      return this.theme.isMobile
    }
  },
  watch: {
    'dialog.show'(val) {
      if (val) {
        this.focusBtn = 'ok'
        this.$nextTick(() => {
          this.focusActiveBtn()
        })
      }
    }
  },
  mounted() {
    // 键盘导航
    document.addEventListener('keydown', this.onKeyDown)
  },
  beforeUnmount() {
    document.removeEventListener('keydown', this.onKeyDown)
  },
  methods: {
    onKeyDown(e) {
      if (!this.dialog.show) return
      if (e.key === 'Escape') {
        e.preventDefault()
        this.handleCancel()
      } else if (e.key === 'Enter') {
        e.preventDefault()
        if (this.focusBtn === 'ok') {
          this.handleOk()
        } else {
          this.handleCancel()
        }
      } else if (e.key === 'ArrowLeft' || e.key === 'ArrowRight') {
        e.preventDefault()
        this.focusBtn = this.focusBtn === 'ok' ? 'cancel' : 'ok'
        this.focusActiveBtn()
      } else if (e.key === 'Tab') {
        e.preventDefault()
        this.focusBtn = this.focusBtn === 'ok' ? 'cancel' : 'ok'
        this.focusActiveBtn()
      }
    },
    focusActiveBtn() {
      const btn = this.focusBtn === 'ok' ? this.$refs.okBtn : this.$refs.cancelBtn
      if (btn) btn.focus()
    },
    handleOk() {
      confirm.resolve(true)
    },
    handleCancel() {
      confirm.resolve(false)
    }
  }
}
</script>

<style scoped>
/* ═══════════════════════════════════════════════
   通用基础样式
   ═══════════════════════════════════════════════ */
.confirm-overlay {
  position: fixed;
  inset: 0;
  z-index: 10000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.confirm-dialog-card {
  position: relative;
  width: 360px;
  max-width: 92vw;
  padding: 28px 24px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  overflow: hidden;
}

/* ── 图标 ── */
.confirm-icon-wrap {
  margin-bottom: 6px;
}
.confirm-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}
.confirm-svg {
  width: 100%;
  height: 100%;
  display: block;
}
/* 液态玻璃：圆形玻璃底色 */
.liquidGlass .confirm-icon {
  border-radius: 50%;
  background: rgba(128, 128, 128, 0.08);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}
.confirm-dialog-card.liquidGlass.type-danger .confirm-icon {
  background: rgba(234, 67, 53, 0.12);
}
.confirm-dialog-card.liquidGlass.type-warning .confirm-icon {
  background: rgba(249, 171, 0, 0.12);
}

/* ── 图标前景色 ── */
/* info：使用主题色 */
.confirm-svg {
  color: var(--theme-primary);
}
/* danger：红色 */
.type-danger .confirm-svg {
  color: #ea4335;
}
/* warning：琥珀色 */
.type-warning .confirm-svg {
  color: #f9ab00;
}

/* ── 标题 ── */
.confirm-title {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  text-align: center;
  color: var(--text-primary);
  line-height: 1.3;
}

/* ── 消息 ── */
.confirm-message {
  margin: 0;
  font-size: 14px;
  line-height: 1.5;
  text-align: center;
  color: var(--text-secondary);
  white-space: pre-line;
}

/* ── 按钮区 ── */
.confirm-actions {
  display: flex;
  gap: 10px;
  width: 100%;
  margin-top: 8px;
}

.confirm-btn {
  flex: 1;
  padding: 11px 0;
  border: none;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  outline: none;
  position: relative;
}

.confirm-btn:focus-visible {
  outline: 2px solid var(--theme-primary);
  outline-offset: 2px;
}

/* ═══════════════════════════════════════════════
   Metro 主题 — Windows 8/10 扁平直角设计
   ═══════════════════════════════════════════════ */
.confirm-overlay.metro {
  background: rgba(0, 0, 0, 0.45);
}

.confirm-overlay.metro.dark-mode {
  background: rgba(0, 0, 0, 0.7);
}

.confirm-dialog-card.metro {
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: 0;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.2);
}

/* Metro 标题栏装饰线 */
.confirm-dialog-card.metro::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--theme-primary);
}

/* Metro 按钮：实色风格 */
.confirm-btn-cancel {
  background: var(--bg-card-alt);
  color: var(--text-primary);
  border: 1px solid var(--border-light);
  border-radius: 0;
}
.confirm-btn-cancel:hover {
  background: var(--border-light);
}
.confirm-btn-cancel:active {
  transform: scale(0.97);
}

.confirm-btn-ok {
  border-radius: 0;
  color: #fff;
}
.btn-type-info {
  background: var(--theme-primary);
}
.btn-type-info:hover {
  background: var(--theme-primary-hover);
}
.btn-type-danger {
  background: #ea4335;
}
.btn-type-danger:hover {
  background: #c5221f;
}
.btn-type-warning {
  background: #f9ab00;
  color: #1a1a1a;
}
.btn-type-warning:hover {
  background: #e8a000;
}

/* Metro 深色模式 */
.dark-mode .confirm-dialog-card.metro {
  background: #2d2d2d;
  border-color: #3a3a3a;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.5);
}
.dark-mode .confirm-btn-cancel {
  background: #333;
  border-color: #3a3a3a;
  color: #ccc;
}
.dark-mode .confirm-btn-cancel:hover {
  background: #3a3a3a;
}
.dark-mode .btn-type-warning {
  color: #1a1a1a;
}
.dark-mode .btn-type-warning:hover {
  background: rgba(249,171,0,0.12);
  border-color: rgba(249,171,0,0.3);
}
.dark-mode .btn-type-info:hover {
  border-color: #3a3a3a;
}

/* ═══════════════════════════════════════════════
   Metro 动画 — Win8/10 风格
   快速缩放 + 轻微位移，简洁利落
   ═══════════════════════════════════════════════ */
.metro .confirm-overlay-enter-active {
  transition: opacity 0.2s ease;
}
.metro .confirm-overlay-leave-active {
  transition: opacity 0.18s ease;
}
.metro .confirm-overlay-enter-from,
.metro .confirm-overlay-leave-to {
  opacity: 0;
}

.metro .confirm-dialog-enter-active {
  transition: all 0.25s cubic-bezier(0.2, 0.9, 0.3, 1);
}
.metro .confirm-dialog-leave-active {
  transition: all 0.15s cubic-bezier(0.4, 0, 0.6, 1);
}
.metro .confirm-dialog-enter-from {
  opacity: 0;
  transform: scale(0.92) translateY(8px);
}
.metro .confirm-dialog-leave-to {
  opacity: 0;
  transform: scale(0.96) translateY(-4px);
}

/* ═══════════════════════════════════════════════
   液态玻璃主题 — iOS 26 风格（仿底部栏玻璃效果）
   ═══════════════════════════════════════════════ */
.confirm-overlay.liquidGlass {
  background: rgba(0, 0, 0, 0.28);
}

.confirm-overlay.liquidGlass.dark-mode {
  background: rgba(0, 0, 0, 0.52);
}

.confirm-dialog-card.liquidGlass {
  position: relative;
  background: rgba(255,255,255,calc(0.35 * var(--glass-opacity-scale)));
  backdrop-filter: blur(calc(24px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(24px * var(--glass-blur-scale))) saturate(200%);
  border-radius: 28px;
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    0 6px 28px rgba(0,0,0,0.07),
    0 2px 6px rgba(0,0,0,0.035),
    inset 0 1px 0 rgba(255,255,255,0.75),
    inset 0 -1px 0 rgba(0,0,0,0.02);
  transform: translateZ(0);
}

/* 渐变边框（左上亮 → 右下暗）— 与底部栏一致 */
.confirm-dialog-card.liquidGlass::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  padding: 1px;
  background: linear-gradient(
    150deg,
    rgba(255,255,255,0.85) 0%,
    rgba(255,255,255,0.4) 25%,
    rgba(255,255,255,0.06) 50%,
    rgba(0,0,0,0.05) 75%,
    rgba(0,0,0,0.12) 100%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}

/* 顶部镜面反射高光 — 与底部栏一致 */
.confirm-dialog-card.liquidGlass::after {
  content: '';
  position: absolute;
  top: 3px;
  left: 24px;
  right: 24px;
  height: 11px;
  border-radius: 50%;
  background: radial-gradient(
    ellipse at 50% 0%,
    rgba(255,255,255,0.45) 0%,
    rgba(255,255,255,0.1) 40%,
    transparent 65%
  );
  pointer-events: none;
  z-index: 2;
}

/* 确保内容在伪元素之上 */
.confirm-dialog-card.liquidGlass .confirm-icon-wrap,
.confirm-dialog-card.liquidGlass .confirm-title,
.confirm-dialog-card.liquidGlass .confirm-message,
.confirm-dialog-card.liquidGlass .confirm-actions {
  position: relative;
  z-index: 3;
}

/* 液态玻璃描述文字：加粗 + 底部栏配色 */
.confirm-dialog-card.liquidGlass .confirm-message {
  color: #000;
  font-weight: 500;
}
.dark-mode .confirm-dialog-card.liquidGlass .confirm-message {
  color: #f0f0f0;
}

/* 液态玻璃按钮 — 胶囊形，统一底色 */
.liquidGlass .confirm-btn-cancel,
.liquidGlass .confirm-btn-ok {
  background: rgba(128, 128, 128, 0.20);
  border-radius: 100px;
}
.liquidGlass .confirm-btn-cancel {
  color: var(--text-secondary);
  border: 1px solid rgba(128, 128, 128, 0.1);
}
.liquidGlass .confirm-btn-cancel:hover {
  background: rgba(128, 128, 128, 0.14);
}
.liquidGlass .confirm-btn-cancel:active {
  transform: scale(0.96);
}

.liquidGlass .confirm-btn-ok {
  font-weight: 600;
  border: 1px solid transparent;
}
.liquidGlass .confirm-btn-ok:hover {
  background: rgba(128, 128, 128, 0.14);
}
.liquidGlass .confirm-btn-ok:active {
  transform: scale(0.96);
}

.liquidGlass .btn-type-info {
  color: var(--theme-primary);
}
.liquidGlass .btn-type-info:hover {
  border-color: rgba(128, 128, 128, 0.15);
}
.liquidGlass .btn-type-danger {
  color: #ea4335;
}
.liquidGlass .btn-type-danger:hover {
  background: rgba(234, 67, 53, 0.12);
  border-color: rgba(234, 67, 53, 0.2);
}
.liquidGlass .btn-type-warning {
  color: #e8a000;
}
.liquidGlass .btn-type-warning:hover {
  background: rgba(249, 171, 0, 0.12);
  border-color: rgba(249, 171, 0, 0.2);
}

/* 液态玻璃深色模式 */
.dark-mode .confirm-dialog-card.liquidGlass {
  background: rgba(24,24,28,calc(0.55 * var(--glass-opacity-scale)));
  box-shadow:
    0 4px 20px rgba(0,0,0,0.2),
    0 1px 3px rgba(0,0,0,0.1),
    inset 0 1px 0 rgba(255,255,255,0.03),
    inset 0 -1px 0 rgba(0,0,0,0.2);
}

.dark-mode .confirm-dialog-card.liquidGlass::before {
  background: linear-gradient(
    150deg,
    rgba(255,255,255,0.08) 0%,
    rgba(255,255,255,0.03) 25%,
    rgba(255,255,255,0.005) 50%,
    rgba(0,0,0,0.15) 75%,
    rgba(0,0,0,0.35) 100%
  );
}

.dark-mode .confirm-dialog-card.liquidGlass::after {
  background: radial-gradient(
    ellipse at 50% 0%,
    rgba(255,255,255,0.04) 0%,
    transparent 65%
  );
}

.dark-mode .liquidGlass .confirm-btn-cancel,
.dark-mode .liquidGlass .confirm-btn-ok {
  background: rgba(255, 255, 255, 0.06);
}
.dark-mode .liquidGlass .confirm-btn-cancel {
  border-color: rgba(255, 255, 255, 0.08);
  color: #888;
}
.dark-mode .liquidGlass .confirm-btn-cancel:hover {
  background: rgba(255, 255, 255, 0.1);
}
.dark-mode .liquidGlass .confirm-btn-ok:hover {
  background: rgba(255, 255, 255, 0.1);
}
.dark-mode .liquidGlass .btn-type-danger:hover {
  background: rgba(234, 67, 53, 0.15);
  border-color: rgba(234, 67, 53, 0.25);
}
.dark-mode .liquidGlass .btn-type-warning:hover {
  background: rgba(249, 171, 0, 0.15);
  border-color: rgba(249, 171, 0, 0.25);
}

.dark-mode .liquidGlass .confirm-icon {
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(4px);
}

/* ═══════════════════════════════════════════════
   液态玻璃动画 — iOS 26 风格
   弹性回弹 + 流畅缩放 (Spring 动画)
   ═══════════════════════════════════════════════ */
.liquidGlass .confirm-overlay-enter-active {
  transition: opacity 0.3s ease-out;
}
.liquidGlass .confirm-overlay-leave-active {
  transition: opacity 0.25s ease-in;
}
.liquidGlass .confirm-overlay-enter-from,
.liquidGlass .confirm-overlay-leave-to {
  opacity: 0;
}

.liquidGlass .confirm-dialog-enter-active {
  transition: all 0.45s cubic-bezier(0.22, 0.98, 0.36, 1);
}
.liquidGlass .confirm-dialog-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.8, 1);
}
.liquidGlass .confirm-dialog-enter-from {
  opacity: 0;
  transform: scale(0.8) translateY(30px);
}
.liquidGlass .confirm-dialog-leave-to {
  opacity: 0;
  transform: scale(0.9) translateY(-15px);
}

/* ═══════════════════════════════════════════════
   手机模式适配
   ═══════════════════════════════════════════════ */
@media (max-width: 768px) {
  .confirm-dialog-card {
    width: 340px;
    max-width: 88vw;
    padding: 24px 20px 18px;
    gap: 10px;
  }

  .confirm-icon-wrap {
    margin-bottom: 2px;
  }
  .confirm-icon {
    width: 42px;
    height: 42px;
  }

  .confirm-title {
    font-size: 16px;
  }

  .confirm-message {
    font-size: 13px;
  }

  .confirm-actions {
    gap: 8px;
    margin-top: 6px;
  }

  .confirm-btn {
    padding: 10px 0;
    font-size: 14px;
  }

  /* 移动端按钮触摸缩放 */
  .confirm-btn:active {
    transform: scale(0.94) !important;
  }
}

/* 超小屏 (≤480px) */
@media (max-width: 480px) {
  .confirm-overlay {
    padding: 16px;
  }

  .confirm-dialog-card {
    width: 100%;
    max-width: 100%;
    padding: 22px 18px 16px;
    gap: 8px;
  }

  .confirm-icon-wrap {
    margin-bottom: 0;
  }
  .confirm-icon {
    width: 38px;
    height: 38px;
  }

  .confirm-title {
    font-size: 15px;
  }

  .confirm-message {
    font-size: 13px;
  }

  .confirm-btn {
    padding: 10px 0;
    font-size: 14px;
  }

  /* 超小屏液态玻璃圆角稍减 */
  .liquidGlass .confirm-dialog-card {
    border-radius: 22px;
  }
}

/* ── 手机模式降低液态玻璃强度 ── */
.mobile.liquidGlass .confirm-dialog-card {
  width: 400px;
  max-width: 80vw;
  background: rgba(255,255,255,calc(0.28 * var(--glass-opacity-scale)));
  backdrop-filter: blur(16px) saturate(160%);
  -webkit-backdrop-filter: blur(16px) saturate(160%);
}
.mobile.liquidGlass .confirm-dialog-card::after {
  opacity: 0.4;
}
.dark-mode.mobile.liquidGlass .confirm-dialog-card {
  background: rgba(24,24,28,calc(0.48 * var(--glass-opacity-scale)));
}

/* 手机液态玻璃：按钮减短 */
.mobile.liquidGlass .confirm-btn {
  padding: 8px 0;
  font-size: 14px;
}

/* ── 手机液态玻璃：隐藏图标 ── */
.mobile.liquidGlass .confirm-icon-wrap {
  display: none;
}

/* ── 手机液态玻璃：描述文字与底部栏一致 ── */
.mobile.liquidGlass .confirm-message {
  font-size: 17px;
  line-height: 1.6;
}

/* ═══════════════════════════════════════════════
   无障碍：减少动画偏好
   ═══════════════════════════════════════════════ */
@media (prefers-reduced-motion: reduce) {
  .confirm-overlay-enter-active,
  .confirm-overlay-leave-active,
  .confirm-dialog-enter-active,
  .confirm-dialog-leave-active {
    transition: none !important;
  }
}
</style>
