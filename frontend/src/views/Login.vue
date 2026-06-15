<template>
  <div class="metro-login" :class="{ 'login-success': loginSuccess, 'nav-out': navigatingOut }">
    <!-- 登录成功全屏遮罩 -->
    <transition name="success-overlay">
      <div v-if="loginSuccess" class="success-overlay">
        <div class="success-box">
          <svg class="success-check" viewBox="0 0 72 72" fill="none">
            <circle cx="36" cy="36" r="34" stroke="#fff" stroke-width="2.5" stroke-dasharray="220" stroke-dashoffset="0" class="check-circle"/>
            <path d="M20 38l10 10 22-22" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" stroke-dasharray="56" stroke-dashoffset="0" class="check-path"/>
          </svg>
          <p class="success-text">登录成功</p>
          <p class="success-welcome">欢迎回来</p>
        </div>
      </div>
    </transition>
    <!-- 左侧品牌面板 -->
    <div class="metro-left">
      <div class="metro-left-content">
        <div class="metro-icon">
          <svg viewBox="0 0 96 96" fill="none">
            <circle cx="48" cy="30" r="16" stroke="currentColor" stroke-width="2.5"/>
            <path d="M20 80c0-16 12.5-28 28-28s28 12 28 28" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
            <circle cx="38" cy="26" r="3" fill="currentColor" opacity="0.6"/>
            <circle cx="58" cy="26" r="3" fill="currentColor" opacity="0.6"/>
            <circle cx="72" cy="22" r="6" stroke="currentColor" stroke-width="1.5" opacity="0.5"/>
          </svg>
        </div>
        <h1 class="metro-title">联系人<br/>管理系统</h1>
        <p class="metro-subtitle">Contact Management System</p>
      </div>
      <!-- 装饰动画圆点 -->
      <div class="metro-float-dots">
        <span v-for="i in 8" :key="i" class="float-dot" :style="{ left: (10 + (i-1)*11)% + '%', animationDelay: (i*0.4) + 's', animationDuration: (3 + i*0.5) + 's' }"></span>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="metro-right">
      <div class="metro-form-wrapper">
        <h2 class="metro-form-title">登 录</h2>
        <p class="metro-form-desc">请输入您的用户ID和密码</p>

        <div v-if="errorMsg" class="metro-error">{{ errorMsg }}</div>

        <div class="metro-input-group">
          <label class="metro-label">用户ID</label>
          <div class="metro-input-box">
            <svg class="metro-input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
            <input
              v-model="userId"
              class="metro-field"
              type="text"
              placeholder="请输入用户ID"
              maxlength="10"
              @keyup.enter="handleLogin"
            />
          </div>
        </div>

        <div class="metro-input-group">
          <label class="metro-label">密码</label>
          <div class="metro-input-box">
            <svg class="metro-input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
            <input
              v-model="password"
              class="metro-field"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              maxlength="20"
              @keyup.enter="handleLogin"
            />
            <span class="metro-eye" @click="showPassword = !showPassword" :title="showPassword ? '隐藏密码' : '显示密码'">
              <svg v-if="!showPassword" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
              <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
            </span>
          </div>
        </div>

        <div class="metro-remember">
          <label class="metro-checkbox">
            <input type="checkbox" v-model="rememberMe" />
            <span class="checkmark"></span>
            记住登录
          </label>
        </div>

        <button class="metro-btn" @click="handleLogin" :disabled="loading">
          <span v-if="!loading">登 录</span>
          <span v-else class="btn-loading">
            <svg class="spinner" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" opacity="0.25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
            登录中...
          </span>
        </button>

        <p class="metro-register">
          <a href="javascript:;" @click.prevent="goRegister" class="metro-register-link">没有账号？立即注册 →</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Login',
  data() {
    return {
      userId: '',
      password: '',
      showPassword: false,
      rememberMe: false,
      errorMsg: '',
      loading: false,
      loginSuccess: false,
      navigatingOut: false
    }
  },
  created() {
    // 读取记住的登录信息
    const savedId = localStorage.getItem('rememberedUserId')
    const savedPwd = localStorage.getItem('rememberedPassword')
    if (savedId) {
      this.userId = savedId
      this.password = savedPwd || ''
      this.rememberMe = true
    }
  },
  methods: {
    async handleLogin() {
      this.errorMsg = ''

      // 本地校验
      if (!this.userId.trim()) {
        this.errorMsg = '用户ID不能为空'
        return
      }
      if (!this.password.trim()) {
        this.errorMsg = '密码不能为空'
        return
      }
      if (this.userId.trim().length > 10) {
        this.errorMsg = '用户ID长度不能超过10位'
        return
      }

      this.loading = true
      try {
        const res = await api.login(this.userId.trim(), this.password.trim())
        if (res.code === 200) {
          // 保存用户信息到sessionStorage
          sessionStorage.setItem('userId', res.data.userId)
          sessionStorage.setItem('userPic', res.data.userPic || 'default.png')
          // 记住登录
          if (this.rememberMe) {
            localStorage.setItem('rememberedUserId', this.userId.trim())
            localStorage.setItem('rememberedPassword', this.password)
          } else {
            localStorage.removeItem('rememberedUserId')
            localStorage.removeItem('rememberedPassword')
          }
          // 播放登录成功动画，然后跳转
          this.loading = false
          this.loginSuccess = true
          setTimeout(() => {
            this.$router.push('/ContactList')
          }, 1100)
        } else {
          this.errorMsg = res.message || '登录失败'
        }
      } catch (e) {
        this.errorMsg = '登录请求失败，请检查服务器连接'
      } finally {
        this.loading = false
      }
    },
    goRegister() {
      this.navigatingOut = true
      setTimeout(() => {
        this.$router.push('/Register')
      }, 400)
    }
  }
}
</script>

<style scoped>
/* ============================================
   Metro 分屏登录页 — 动画与 UI
   ============================================ */

/* --- 容器 --- */
.metro-login {
  display: flex;
  height: 100vh;
  background: #f0f2f5;
  overflow: hidden;
}

/* --- 左侧品牌面板 --- */
.metro-left {
  width: 40%;
  background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
  overflow: hidden;
  animation: slideInLeft 0.8s cubic-bezier(0.22, 0.61, 0.36, 1);
}

.metro-left-content {
  text-align: center;
  z-index: 2;
  animation: fadeInUp 1s 0.2s both;
}

.metro-icon {
  width: 110px;
  height: 110px;
  margin: 0 auto 24px;
  color: rgba(255, 255, 255, 0.9);
  animation: iconPulse 3s ease-in-out infinite;
}

.metro-icon svg {
  width: 100%;
  height: 100%;
}

.metro-title {
  font-size: 36px;
  font-weight: 300;
  line-height: 1.3;
  margin: 0;
  letter-spacing: 2px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.metro-subtitle {
  font-size: 14px;
  opacity: 0.7;
  margin-top: 14px;
  letter-spacing: 1px;
  font-weight: 300;
}

/* 浮动装饰圆点 */
.metro-float-dots {
  position: absolute;
  bottom: 40px;
  left: 0;
  width: 100%;
  height: 60px;
  z-index: 1;
}

.float-dot {
  position: absolute;
  bottom: 0;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.35);
  animation: dotFloat linear infinite;
}

/* --- 右侧表单面板 --- */
.metro-right {
  width: 60%;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: fadeIn 0.6s 0.3s both;
}

.metro-form-wrapper {
  width: 400px;
  max-width: 88vw;
  animation: formSlideUp 0.7s 0.4s cubic-bezier(0.22, 0.61, 0.36, 1) both;
}

.metro-form-title {
  font-size: 28px;
  font-weight: 300;
  color: #1a1a1a;
  margin: 0 0 8px;
  letter-spacing: 2px;
}

.metro-form-desc {
  font-size: 14px;
  color: #888;
  margin: 0 0 28px;
}

/* --- 错误提示 --- */
.metro-error {
  background: #fff0f0;
  border: 1px solid #ffccc7;
  color: #cf1322;
  padding: 10px 14px;
  margin-bottom: 18px;
  font-size: 13px;
  border-radius: 4px;
  animation: shake 0.5s ease;
}

/* --- 输入组 --- */
.metro-input-group {
  margin-bottom: 20px;
}

.metro-label {
  display: block;
  font-size: 13px;
  color: #555;
  margin-bottom: 6px;
  font-weight: 500;
}

.metro-input-box {
  position: relative;
  display: flex;
  align-items: center;
  background: #fff;
  border: 1px solid #d0d0d0;
  transition: border-color 0.25s ease, box-shadow 0.25s ease;
}

.metro-input-box:focus-within {
  border-color: #1a73e8;
  box-shadow: 0 0 0 3px rgba(26, 115, 232, 0.1);
}

.metro-input-icon {
  width: 18px;
  height: 18px;
  margin-left: 12px;
  color: #999;
  flex-shrink: 0;
  transition: color 0.25s ease;
}

.metro-input-box:focus-within .metro-input-icon {
  color: #1a73e8;
}

.metro-field {
  flex: 1;
  border: none;
  outline: none;
  padding: 12px 12px 12px 10px;
  font-size: 15px;
  color: #333;
  background: transparent;
  font-family: inherit;
  min-width: 0;
}

.metro-field::placeholder {
  color: #bbb;
}

/* 密码可见/隐藏按钮 */
.metro-eye {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  line-height: 1;
  opacity: 0.45;
  color: #666;
  transition: opacity 0.2s, color 0.2s;
  padding: 4px;
}

.metro-eye:hover {
  opacity: 0.8;
  color: #1a73e8;
}

/* --- 记住登录 --- */
.metro-remember {
  margin-bottom: 20px;
}

.metro-checkbox {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  user-select: none;
}

.metro-checkbox input {
  display: none;
}

.metro-checkbox .checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid #ccc;
  border-radius: 3px;
  position: relative;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.metro-checkbox input:checked + .checkmark {
  background: #1a73e8;
  border-color: #1a73e8;
}

.metro-checkbox input:checked + .checkmark::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 1px;
  width: 5px;
  height: 10px;
  border: solid #fff;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

/* --- 登录按钮 --- */
.metro-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 4px;
  border: none;
  background: #1a73e8;
  color: #fff;
  cursor: pointer;
  font-family: inherit;
  font-weight: 400;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.metro-btn:hover {
  background: #1557b0;
  box-shadow: 0 4px 16px rgba(26, 115, 232, 0.35);
  transform: translateY(-1px);
}

.metro-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(26, 115, 232, 0.25);
}

.metro-btn:disabled {
  background: #a3c5f0;
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

/* 按钮波纹 */
.metro-btn::after {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0);
  transition: background 0.3s;
}

.metro-btn:active::after {
  background: rgba(255, 255, 255, 0.15);
}

/* 加载spinner */
.btn-loading {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.spinner {
  width: 18px;
  height: 18px;
  color: #fff;
  animation: spin 0.8s linear infinite;
}

/* --- 注册链接 --- */
.metro-register {
  text-align: center;
  margin-top: 20px;
}

.metro-register-link {
  color: #1a73e8;
  font-size: 13px;
  text-decoration: none;
  transition: color 0.2s, letter-spacing 0.3s;
  display: inline-block;
}

.metro-register-link:hover {
  color: #0d47a1;
  letter-spacing: 0.5px;
}

/* ============================================
   动画关键帧
   ============================================ */

@keyframes slideInLeft {
  from {
    transform: translateX(-100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes fadeInUp {
  from {
    transform: translateY(30px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to   { opacity: 1; }
}

@keyframes formSlideUp {
  from {
    transform: translateY(40px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes iconPulse {
  0%, 100% { transform: scale(1); }
  50%      { transform: scale(1.06); }
}

@keyframes dotFloat {
  0% {
    transform: translateY(0);
    opacity: 0.35;
  }
  50% {
    transform: translateY(-28px);
    opacity: 0.8;
  }
  100% {
    transform: translateY(0);
    opacity: 0.35;
  }
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  20%      { transform: translateX(-6px); }
  40%      { transform: translateX(6px); }
  60%      { transform: translateX(-4px); }
  80%      { transform: translateX(4px); }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@keyframes bannerDropIn {
  from {
    transform: translateY(-100%);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes successPopIn {
  0% {
    transform: scale(0.3);
    opacity: 0;
  }
  60% {
    transform: scale(1.08);
    opacity: 1;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes checkDraw {
  to {
    stroke-dashoffset: 0;
  }
}

/* ============================================
   登录成功 / 导航离开 动画
   ============================================ */

/* --- 登录成功：左右面板向外滑开 --- */
.metro-login.login-success .metro-left {
  animation: slideOutLeft 0.6s 0.15s cubic-bezier(0.55, 0, 1, 0.45) both;
}

.metro-login.login-success .metro-right {
  animation: slideOutRight 0.6s 0.15s cubic-bezier(0.55, 0, 1, 0.45) both;
}

@keyframes slideOutLeft {
  to {
    transform: translateX(-100%);
    opacity: 0;
  }
}

@keyframes slideOutRight {
  to {
    transform: translateX(100%);
    opacity: 0;
  }
}

/* --- 导航离开（去注册）：面板缩小淡出 --- */
.metro-login.nav-out .metro-left {
  animation: navShrinkLeft 0.4s cubic-bezier(0.55, 0, 1, 0.45) both;
}

.metro-login.nav-out .metro-right {
  animation: navShrinkRight 0.4s cubic-bezier(0.55, 0, 1, 0.45) both;
}

@keyframes navShrinkLeft {
  to {
    transform: translateX(-30%) scale(0.9);
    opacity: 0;
  }
}

@keyframes navShrinkRight {
  to {
    transform: translateX(30%) scale(0.9);
    opacity: 0;
  }
}

/* --- 成功遮罩层 --- */
.success-overlay {
  position: fixed;
  inset: 0;
  z-index: 999;
  background: rgba(26, 115, 232, 0.95);
  display: flex;
  align-items: center;
  justify-content: center;
}

.success-overlay-enter-active {
  transition: opacity 0.35s ease;
}

.success-overlay-leave-active {
  transition: opacity 0.25s ease;
}

.success-overlay-enter-from,
.success-overlay-leave-to {
  opacity: 0;
}

.success-box {
  text-align: center;
  color: #fff;
  animation: successPopIn 0.55s 0.15s cubic-bezier(0.22, 0.61, 0.36, 1) both;
}

.success-check {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
}

.success-check .check-circle {
  stroke-dasharray: 220;
  stroke-dashoffset: 220;
  animation: checkDraw 0.6s 0.35s ease forwards;
}

.success-check .check-path {
  stroke-dasharray: 56;
  stroke-dashoffset: 56;
  animation: checkDraw 0.35s 0.65s ease forwards;
}

.success-text {
  font-size: 24px;
  font-weight: 300;
  letter-spacing: 3px;
  margin: 0 0 6px;
}

.success-welcome {
  font-size: 14px;
  opacity: 0.75;
  margin: 0;
  letter-spacing: 1px;
}

/* ============================================
   响应式 — 手机竖屏模式
   ============================================ */
@media (max-width: 768px) {
  .metro-login {
    flex-direction: column;
    height: 100vh;
    background: #fff;
  }

  /* --- 顶部品牌横幅 --- */
  .metro-left {
    width: 100%;
    height: auto;
    min-height: 28vh;
    flex: 0 0 auto;
    background: linear-gradient(160deg, #1a73e8 0%, #0d47a1 100%);
    position: relative;
    overflow: hidden;
    animation: bannerDropIn 0.7s 0.1s cubic-bezier(0.22, 0.61, 0.36, 1) both;
    padding: 24px 20px 32px;
    /* Metro 直角：底部硬切 + 色条收边 */
    border-bottom: 4px solid #0b3d7d;
  }

  .metro-left::after {
    display: none;
  }

  .metro-left-content {
    display: flex;
    align-items: center;
    gap: 16px;
    text-align: left;
    animation: fadeInUp 0.8s 0.25s both;
  }

  .metro-icon {
    width: 56px;
    height: 56px;
    margin: 0;
    flex-shrink: 0;
    animation: iconPulse 3s ease-in-out infinite;
  }

  .metro-title {
    font-size: 22px;
    line-height: 1.3;
    letter-spacing: 1.5px;
  }

  .metro-title br {
    display: none; /* 手机端单行显示 */
  }

  .metro-subtitle {
    font-size: 12px;
    margin-top: 4px;
    opacity: 0.65;
  }

  /* 手机端装饰圆点重新分布 */
  .metro-float-dots {
    bottom: 44px;
    height: 40px;
  }

  .float-dot {
    width: 4px;
    height: 4px;
    background: rgba(255, 255, 255, 0.4);
  }

  /* --- 下方表单区 --- */
  .metro-right {
    width: 100%;
    flex: 1;
    display: flex;
    align-items: flex-start;
    justify-content: center;
    background: #fff;
    padding: 0 20px;
    animation: formSlideUp 0.7s 0.35s cubic-bezier(0.22, 0.61, 0.36, 1) both;
  }

  .metro-form-wrapper {
    width: 100%;
    max-width: 400px;
    margin-top: 24px;
  }

  .metro-form-title {
    font-size: 24px;
  }

  .metro-form-desc {
    margin-bottom: 22px;
  }

  /* --- 输入框：Metro 直角 --- */
  .metro-input-box {
    border-radius: 0;
  }

  .metro-input-icon {
    width: 16px;
    height: 16px;
  }

  .metro-field {
    padding: 13px 12px 13px 10px;
    font-size: 16px; /* 防止iOS缩放 */
  }

  .metro-label {
    font-size: 12px;
  }

  /* --- 按钮：Metro 直角 --- */
  .metro-btn {
    height: 48px;
    font-size: 17px;
    border-radius: 0;
    letter-spacing: 6px;
  }

  /* --- 记住登录：方角勾选框 --- */
  .metro-checkbox {
    font-size: 14px;
  }

  .metro-checkbox .checkmark {
    border-radius: 0;
  }

  .metro-register-link {
    font-size: 14px;
  }
}

/* 超小屏 (< 380px) */
@media (max-width: 380px) {
  .metro-left {
    min-height: 24vh;
    padding: 18px 16px 28px;
  }

  .metro-icon {
    width: 44px;
    height: 44px;
  }

  .metro-title {
    font-size: 19px;
  }

  .metro-form-wrapper {
    margin-top: 18px;
  }

  .metro-btn {
    height: 44px;
    font-size: 16px;
  }
}
</style>
