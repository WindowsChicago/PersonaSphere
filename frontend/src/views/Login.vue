<template>
  <div class="login-root">
  <!-- Metro 主题登录页 -->
  <div v-if="!isLiquidGlass" class="metro-login" :class="{ 'login-success': loginSuccess, 'nav-out': navigatingOut }">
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
        <!-- Metro 风格用户头像 — 取代软件 Logo -->
        <div class="metro-icon" :class="{ 'metro-avatar-loaded': avatarLoaded, 'metro-avatar-checking': checkingAvatar }">
          <!-- 加载中 -->
          <svg v-if="checkingAvatar" class="metro-avatar-spinner" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2.5" opacity="0.2"/>
            <path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
          </svg>
          <!-- 用户头像 -->
          <img v-else-if="avatarLoaded && avatarUrl" :src="avatarUrl" class="metro-avatar-img" alt="用户头像" @error="onAvatarError" />
          <!-- 默认 Logo（未检测到用户时显示） -->
          <svg v-else class="metro-default-logo" viewBox="0 0 96 96" fill="none">
            <circle cx="48" cy="30" r="16" stroke="currentColor" stroke-width="2.5"/>
            <path d="M20 80c0-16 12.5-28 28-28s28 12 28 28" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
          </svg>
        </div>
        <h1 class="metro-title">
          <template v-if="avatarLoaded">{{ avatarUser }}</template>
          <template v-else>联系人<br/>管理系统</template>
        </h1>
        <p class="metro-subtitle" v-if="avatarLoaded">欢迎回来</p>
        <p class="metro-subtitle" v-else>Contact Management System</p>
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
              @input="onUserIdInput"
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

  <!-- 液态玻璃主题登录页 - macOS 风格 -->
  <div v-else class="lg-login" :class="{ 'login-success': loginSuccess, 'nav-out': navigatingOut }">
    <!-- 登录成功全屏遮罩 -->
    <transition name="lg-success-overlay">
      <div v-if="loginSuccess" class="lg-success-overlay">
        <div class="lg-success-box">
          <svg class="lg-success-check" viewBox="0 0 72 72" fill="none">
            <circle cx="36" cy="36" r="34" stroke="#fff" stroke-width="2.5" stroke-dasharray="220" stroke-dashoffset="0" class="check-circle"/>
            <path d="M20 38l10 10 22-22" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" stroke-dasharray="56" stroke-dashoffset="0" class="check-path"/>
          </svg>
          <p class="lg-success-text">登录成功</p>
          <p class="lg-success-welcome">欢迎回来</p>
        </div>
      </div>
    </transition>

    <!-- 装饰性玻璃浮动元素 -->
    <div class="lg-decoration">
      <div class="lg-blob lg-blob-1"></div>
      <div class="lg-blob lg-blob-2"></div>
      <div class="lg-blob lg-blob-3"></div>
      <div class="lg-blob lg-blob-4"></div>
    </div>

    <div class="lg-login-bg">
      <div class="lg-login-card">
        <!-- 软件名称标题 -->
        <div class="lg-app-title">
          <h1 class="lg-app-name">联系人管理系统</h1>
          <p class="lg-app-sub">Contact Management System</p>
        </div>

        <!-- macOS 风格用户头像区域 -->
        <div class="lg-avatar-section">
          <div class="lg-avatar-ring" :class="{ 'lg-avatar-active': avatarLoaded, 'lg-avatar-checking': checkingAvatar }">
            <!-- 加载中动画 -->
            <svg v-if="checkingAvatar" class="lg-avatar-spinner-svg" viewBox="0 0 24 24" fill="none">
              <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2.5" opacity="0.2"/>
              <path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
            </svg>
            <!-- 用户头像 -->
            <img v-else-if="avatarLoaded && avatarUrl" :src="avatarUrl" class="lg-avatar-img" alt="用户头像" @error="onAvatarError" />
            <!-- 默认占位图标 -->
            <svg v-else class="lg-avatar-placeholder" viewBox="0 0 28 28" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round">
              <circle cx="14" cy="9" r="5"/>
              <path d="M4 24c0-6.5 4.5-10 10-10s10 3.5 10 10"/>
            </svg>
          </div>
          <!-- 用户名 / 提示文字 -->
          <p v-if="avatarLoaded" class="lg-avatar-name">{{ avatarUser }}</p>
          <p v-else class="lg-avatar-hint">输入用户名以登录</p>
        </div>

        <!-- 错误提示 -->
        <div v-if="errorMsg" class="lg-error">{{ errorMsg }}</div>

        <!-- 用户ID -->
        <div class="lg-field">
          <label class="lg-label">用户ID</label>
          <div class="lg-input-wrap">
            <svg class="lg-input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
            <input v-model="userId" class="lg-input" type="text" placeholder="请输入用户ID" maxlength="10" @input="onUserIdInput" @keyup.enter="handleLogin" />
          </div>
        </div>

        <!-- 密码 -->
        <div class="lg-field">
          <label class="lg-label">密码</label>
          <div class="lg-input-wrap">
            <svg class="lg-input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
            <input v-model="password" class="lg-input" :type="showPassword ? 'text' : 'password'" placeholder="请输入密码" maxlength="20" @keyup.enter="handleLogin" />
            <span class="lg-eye" @click="showPassword = !showPassword" :title="showPassword ? '隐藏密码' : '显示密码'">
              <svg v-if="!showPassword" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
              <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
            </span>
          </div>
        </div>

        <!-- 记住登录 -->
        <div class="lg-remember">
          <label class="lg-checkbox">
            <input type="checkbox" v-model="rememberMe" />
            <span class="lg-checkmark"></span>
            记住登录
          </label>
        </div>

        <!-- 登录按钮 -->
        <button class="lg-btn" @click="handleLogin" :disabled="loading">
          <span v-if="!loading">登 录</span>
          <span v-else class="lg-btn-loading">
            <svg class="lg-spinner" viewBox="0 0 24 24" fill="none"><circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" opacity="0.25"/><path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
            登录中...
          </span>
        </button>

        <!-- 注册链接 -->
        <p class="lg-register">
          <a href="javascript:;" @click.prevent="goRegister">没有账号？立即注册 →</a>
        </p>
      </div>
    </div>
  </div>
  </div>
</template>

<script>
import api from '../api'
import { theme, loadUserSettings } from '../store/theme'

let avatarCheckTimer = null
const AVATAR_CHECK_DELAY = 500 // 输入停止 500ms 后检测用户头像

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
      navigatingOut: false,
      // 液态玻璃 macOS 风格：用户头像相关
      avatarLoaded: false,
      avatarUrl: '',
      avatarUser: '',
      checkingAvatar: false,
      lastCheckedUserId: ''
    }
  },
  computed: {
    isLiquidGlass() {
      return theme.themeMode === 'liquidGlass'
    }
  },
  created() {
    // 读取记住的登录信息，自动填充表单（仍需点击登录按钮）
    const savedId = localStorage.getItem('rememberedUserId')
    const savedPwd = localStorage.getItem('rememberedPassword')
    if (savedId) {
      this.userId = savedId
      this.password = savedPwd || ''
      this.rememberMe = true
      // 延迟检测已记住用户的头像
      this.$nextTick(() => {
        this.checkAvatar()
      })
    }
  },
  methods: {
    /** 用户ID输入事件 — 防抖检测头像 */
    onUserIdInput() {
      // 清除之前的错误提示（因为用户名变了）
      if (this.errorMsg) {
        this.errorMsg = ''
      }
      // 如果输入被清空，重置头像状态
      if (!this.userId.trim()) {
        this.resetAvatar()
        return
      }
      // 如果和上次检测的用户ID相同，跳过
      if (this.userId.trim() === this.lastCheckedUserId) {
        return
      }
      // 防抖检测
      clearTimeout(avatarCheckTimer)
      avatarCheckTimer = setTimeout(() => {
        this.checkAvatar()
      }, AVATAR_CHECK_DELAY)
    },

    /** 调用后端检查用户是否存在并加载头像 */
    async checkAvatar() {
      const uid = this.userId.trim()
      if (!uid || uid.length > 10) {
        this.resetAvatar()
        return
      }
      // 避免重复请求同一个 userId
      if (uid === this.lastCheckedUserId && this.avatarLoaded) {
        return
      }

      this.checkingAvatar = true
      try {
        const res = await api.checkUserExists(uid)
        if (res.code === 200 && res.data) {
          this.avatarLoaded = true
          this.avatarUser = res.data.userId || uid
          const pic = res.data.userPic
          if (pic) {
            this.avatarUrl = `/uploads/${pic}`
          } else {
            // 无自定义头像则使用默认占位图标
            this.avatarUrl = ''
          }
          this.lastCheckedUserId = uid
        } else {
          // 用户不存在
          this.resetAvatar()
          this.lastCheckedUserId = uid
        }
      } catch (e) {
        // 网络错误等，静默处理
        this.resetAvatar()
        this.lastCheckedUserId = uid
      } finally {
        this.checkingAvatar = false
      }
    },

    /** 头像加载失败 — 回退到占位图标 */
    onAvatarError() {
      this.avatarUrl = ''
    },

    /** 重置头像为默认状态 */
    resetAvatar() {
      this.avatarLoaded = false
      this.avatarUrl = ''
      this.avatarUser = ''
      this.checkingAvatar = false
      this.lastCheckedUserId = ''
    },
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
          // 保存 JWT Token 与用户信息到 sessionStorage
          sessionStorage.setItem('token', res.data.token)
          sessionStorage.setItem('userId', res.data.userId)
          sessionStorage.setItem('userPic', res.data.userPic || 'default.png')
          // 记住登录 — 自动填充表单，仍需点击登录按钮
          if (this.rememberMe) {
            localStorage.setItem('rememberedUserId', this.userId.trim())
            localStorage.setItem('rememberedPassword', this.password)
          } else {
            localStorage.removeItem('rememberedUserId')
            localStorage.removeItem('rememberedPassword')
          }
          // 记录当前主题快照，用于检测是否发生了主题切换
          const prevTheme = {
            accentColor: theme.accentColor,
            themeMode: theme.themeMode,
            darkMode: theme.darkMode
          }
          // 先加载账户设置，主题切换在遮罩之前完成
          await loadUserSettings(res.data.userId)
          // 检测主题是否变化（切换了不同设置的账户）
          const themeChanged =
            theme.accentColor !== prevTheme.accentColor ||
            theme.themeMode !== prevTheme.themeMode ||
            theme.darkMode !== prevTheme.darkMode
          // 若主题已变化，延长停留时间让用户感知不到切换过程
          const settleDelay = themeChanged ? 600 : 0
          await new Promise(r => setTimeout(r, settleDelay))
          // 显示全屏登录成功遮罩
          this.loading = false
          this.loginSuccess = true
          setTimeout(() => {
            this.$router.push('/Home')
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

/* --- 根容器（确保单一根元素以支持路由过渡动画） --- */
.login-root {
  min-height: 100vh;
}

/* --- 容器 --- */
.metro-login {
  display: flex;
  height: 100vh;
  background: var(--bg-main);
  overflow: hidden;
}

/* --- 左侧品牌面板 --- */
.metro-left {
  width: 40%;
  background: linear-gradient(135deg, var(--theme-primary) 0%, color-mix(in srgb, var(--theme-primary), #000 35%) 100%);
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

/* 头像 / Logo 容器 — 方形瓷砖，白色边框 */
.metro-icon {
  width: 96px;
  height: 96px;
  margin: 0 auto 24px;
  color: rgba(255, 255, 255, 0.9);
  border: 2px solid rgba(255, 255, 255, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
  position: relative;
}

/* 默认 Logo SVG */
.metro-icon .metro-default-logo {
  width: 100%;
  height: 100%;
  animation: iconPulse 3s ease-in-out infinite;
}

/* 头像已加载 — 放大瓷砖 + 实心白边框 */
.metro-icon.metro-avatar-loaded {
  width: 104px;
  height: 104px;
  border-color: rgba(255, 255, 255, 0.85);
  border-width: 3px;
  box-shadow: 6px 6px 0 0 rgba(0, 0, 0, 0.2);
  animation: metroTileReveal 0.5s cubic-bezier(0.22, 0.61, 0.36, 1);
}

/* 检测中 — 白色边框闪烁 */
.metro-icon.metro-avatar-checking {
  animation: metroTilePulseLight 1s ease-in-out infinite;
}

/* 头像图片 — 填满 */
.metro-icon .metro-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 加载旋转器 */
.metro-icon .metro-avatar-spinner {
  width: 32px;
  height: 32px;
  color: rgba(255, 255, 255, 0.8);
  animation: spin 0.8s linear infinite;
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
  color: var(--text-primary);
  margin: 0 0 8px;
  letter-spacing: 2px;
}

.metro-form-desc {
  font-size: 14px;
  color: var(--text-muted);
  margin: 0 0 28px;
}

/* ============================================
   Metro 头像动画关键帧
   ============================================ */

/* 头像瓷砖出现 */
@keyframes metroTileReveal {
  0% { transform: scale(0.7); opacity: 0; }
  55% { transform: scale(1.06); }
  100% { transform: scale(1); opacity: 1; }
}

/* 检测中白色边框闪烁 */
@keyframes metroTilePulseLight {
  0%, 100% { border-color: rgba(255, 255, 255, 0.35); box-shadow: none; }
  50% { border-color: rgba(255, 255, 255, 0.9); box-shadow: 6px 6px 0 0 rgba(255, 255, 255, 0.15); }
}

/* --- 错误提示 --- */
.metro-error {
  background: #fff0f0;
  border: 1px solid #ffccc7;
  color: #cf1322;
  padding: 10px 14px;
  margin-bottom: 18px;
  font-size: 13px;
  animation: shake 0.5s ease;
}

/* --- 输入组 --- */
.metro-input-group {
  margin-bottom: 20px;
}

.metro-label {
  display: block;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 6px;
  font-weight: 500;
}

.metro-input-box {
  position: relative;
  display: flex;
  align-items: center;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  transition: border-color 0.25s ease, box-shadow 0.25s ease;
}

.metro-input-box:focus-within {
  border-color: var(--theme-primary);
  box-shadow: 0 0 0 3px var(--theme-primary-glow);
}

.metro-input-icon {
  width: 18px;
  height: 18px;
  margin-left: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
  transition: color 0.25s ease;
}

.metro-input-box:focus-within .metro-input-icon {
  color: var(--theme-primary);
}

.metro-field {
  flex: 1;
  border: none;
  outline: none;
  padding: 12px 12px 12px 10px;
  font-size: 15px;
  color: var(--text-primary);
  background: transparent;
  font-family: inherit;
  min-width: 0;
}

.metro-field::placeholder {
  color: var(--text-muted);
  opacity: 0.55;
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
  color: var(--text-secondary);
  transition: opacity 0.2s, color 0.2s;
  padding: 4px;
}

.metro-eye:hover {
  opacity: 0.8;
  color: var(--theme-primary);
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
  color: var(--text-secondary);
  cursor: pointer;
  user-select: none;
}

.metro-checkbox input {
  display: none;
}

.metro-checkbox .checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid var(--border-light);
  position: relative;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.metro-checkbox input:checked + .checkmark {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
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
  background: var(--theme-primary);
  color: #fff;
  cursor: pointer;
  font-family: inherit;
  font-weight: 400;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.metro-btn:hover {
  background: var(--theme-primary-hover);
  box-shadow: 0 4px 16px var(--theme-primary-glow);
  transform: translateY(-1px);
}

.metro-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px var(--theme-primary-glow);
}

.metro-btn:disabled {
  background: var(--border-color);
  opacity: 0.5;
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
  color: var(--theme-primary);
  font-size: 13px;
  text-decoration: none;
  transition: color 0.2s, letter-spacing 0.3s;
  display: inline-block;
}

.metro-register-link:hover {
  color: var(--theme-primary-hover);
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
  background: color-mix(in srgb, var(--theme-primary) 95%, transparent);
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
    background: var(--bg-main);
  }

  /* --- 顶部品牌横幅 --- */
  .metro-left {
    width: 100%;
    height: auto;
    min-height: 28vh;
    flex: 0 0 auto;
    background: linear-gradient(160deg, var(--theme-primary) 0%, color-mix(in srgb, var(--theme-primary), #000 35%) 100%);
    position: relative;
    overflow: hidden;
    animation: bannerDropIn 0.7s 0.1s cubic-bezier(0.22, 0.61, 0.36, 1) both;
    padding: 24px 20px 32px;
    /* Metro 直角：底部硬切 + 色条收边 */
    border-bottom: 4px solid color-mix(in srgb, var(--theme-primary), #000 45%);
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
    width: 52px;
    height: 52px;
    margin: 0;
    flex-shrink: 0;
    border: 1.5px solid rgba(255, 255, 255, 0.3);
  }

  .metro-icon.metro-avatar-loaded {
    width: 56px;
    height: 56px;
    border-width: 2px;
    box-shadow: 4px 4px 0 0 rgba(0, 0, 0, 0.2);
  }

  .metro-icon .metro-default-logo {
    animation: iconPulse 3s ease-in-out infinite;
  }

  .metro-icon .metro-avatar-spinner {
    width: 24px;
    height: 24px;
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
    background: var(--bg-main);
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
    width: 40px;
    height: 40px;
    border-width: 1.5px;
  }

  .metro-icon.metro-avatar-loaded {
    width: 44px;
    height: 44px;
    border-width: 2px;
    box-shadow: 3px 3px 0 0 rgba(0, 0, 0, 0.2);
  }

  .metro-icon .metro-avatar-spinner {
    width: 20px;
    height: 20px;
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

/* ============================================
   液态玻璃登录页 — macOS 26 风格
   ============================================ */

/* --- 全屏容器：继承 body 的液态玻璃渐变背景 --- */
.lg-login {
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  overflow: hidden;
  position: relative;
}

/* --- 装饰性玻璃浮动元素 --- */
.lg-decoration {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  overflow: hidden;
}

.lg-blob {
  position: absolute;
  border-radius: 50%;
  opacity: 0.35;
  filter: blur(calc(40px * var(--glass-blur-scale)));
  will-change: transform;
}

.lg-blob-1 {
  width: 320px;
  height: 320px;
  background: radial-gradient(circle, var(--theme-primary) 0%, transparent 70%);
  top: -80px;
  left: -60px;
  animation: lgBlobFloat1 18s ease-in-out infinite;
  opacity: 0.25;
}

.lg-blob-2 {
  width: 260px;
  height: 260px;
  background: radial-gradient(circle, color-mix(in srgb, var(--theme-primary), #fff 30%) 0%, transparent 70%);
  bottom: -40px;
  right: -40px;
  animation: lgBlobFloat2 22s ease-in-out infinite;
  opacity: 0.2;
}

.lg-blob-3 {
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, var(--theme-primary) 0%, transparent 70%);
  top: 40%;
  left: -80px;
  animation: lgBlobFloat3 20s ease-in-out infinite;
  opacity: 0.15;
}

.lg-blob-4 {
  width: 180px;
  height: 180px;
  background: radial-gradient(circle, color-mix(in srgb, var(--theme-primary), #000 20%) 0%, transparent 70%);
  top: 10%;
  right: -50px;
  animation: lgBlobFloat4 25s ease-in-out infinite;
  opacity: 0.15;
}

.lg-login-bg {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  position: relative;
  z-index: 1;
}

/* --- 玻璃卡片 --- */
.lg-login-card {
  width: 100%;
  max-width: 360px;
  background: rgba(255,255,255,0.48);
  backdrop-filter: blur(calc(54px * var(--glass-blur-scale))) saturate(200%);
  -webkit-backdrop-filter: blur(calc(54px * var(--glass-blur-scale))) saturate(200%);
  border-radius: 28px;
  padding: 28px 28px 24px;
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    0 8px 64px rgba(0,0,0,0.07),
    0 2px 8px rgba(0,0,0,0.04),
    inset 0 1px 0 rgba(255,255,255,0.9),
    inset 0 -1px 0 rgba(0,0,0,0.03);
  position: relative;
  overflow: hidden;
  animation: lgCardIn 0.7s 0.15s cubic-bezier(0.22, 0.61, 0.36, 1) both;
}

/* 渐变边框（边缘高光） */
.lg-login-card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 28px;
  padding: 1px;
  background: linear-gradient(
    145deg,
    rgba(255,255,255,0.7) 0%,
    rgba(255,255,255,0.3) 25%,
    rgba(255,255,255,0.05) 50%,
    rgba(0,0,0,0.04) 75%,
    rgba(0,0,0,0.1) 100%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
}

/* ============================================
   软件名称标题 — 轻盈玻璃风格
   ============================================ */
.lg-app-title {
  text-align: center;
  margin-bottom: 14px;
}

.lg-app-name {
  font-size: 22px;
  font-weight: 300;
  color: var(--text-primary);
  margin: 0 0 3px;
  letter-spacing: 2.5px;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.5);
}

.lg-app-sub {
  font-size: 11px;
  font-weight: 400;
  color: var(--text-muted);
  margin: 0;
  letter-spacing: 1.2px;
  text-transform: uppercase;
  opacity: 0.6;
}

/* ============================================
   用户头像区域 — macOS 风格
   ============================================ */
.lg-avatar-section {
  text-align: center;
  margin-bottom: 6px;
}

/* 头像圆环容器 */
.lg-avatar-ring {
  width: 68px;
  height: 68px;
  margin: 0 auto 8px;
  border-radius: 50%;
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(calc(16px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(16px * var(--glass-blur-scale)));
  border: 2px solid rgba(0,0,0,0.06);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
  position: relative;
  box-shadow:
    0 4px 24px rgba(0,0,0,0.06),
    inset 0 1px 0 rgba(255,255,255,0.8);
}

/* 头像已加载状态 */
.lg-avatar-ring.lg-avatar-active {
  width: 72px;
  height: 72px;
  border-color: rgba(0,0,0,0.1);
  box-shadow:
    0 6px 24px rgba(0,0,0,0.1),
    0 0 0 3px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255,255,255,0.9);
  animation: lgAvatarReveal 0.5s cubic-bezier(0.22, 0.61, 0.36, 1);
}

/* 检测中状态：呼吸光晕 */
.lg-avatar-ring.lg-avatar-checking {
  animation: lgAvatarPulse 1.2s ease-in-out infinite;
}

/* 头像图片 */
.lg-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

/* 默认占位图标 */
.lg-avatar-placeholder {
  width: 32px;
  height: 32px;
  color: var(--text-muted);
  opacity: 0.5;
  transition: all 0.3s ease;
}

.lg-avatar-ring.lg-avatar-active .lg-avatar-placeholder {
  opacity: 0.7;
  color: var(--theme-primary);
}

/* 加载旋转动画 */
.lg-avatar-spinner-svg {
  width: 26px;
  height: 26px;
  color: var(--theme-primary);
  animation: spin 0.8s linear infinite;
}

/* 用户名文字 */
.lg-avatar-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: 0.3px;
  animation: lgFadeIn 0.3s ease;
}

/* 提示文字 */
.lg-avatar-hint {
  font-size: 12px;
  color: var(--text-muted);
  margin: 0;
  font-weight: 400;
  letter-spacing: 0.2px;
}

/* --- 错误提示（玻璃风格） --- */
.lg-error {
  background: rgba(234,67,53,0.1);
  border: 1px solid rgba(234,67,53,0.2);
  backdrop-filter: blur(calc(12px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(12px * var(--glass-blur-scale)));
  border-radius: 14px;
  color: #cf1322;
  padding: 8px 14px;
  margin-bottom: 12px;
  font-size: 12px;
  text-align: center;
  animation: shake 0.5s ease;
}

/* --- 输入字段 --- */
.lg-field {
  margin-bottom: 12px;
}

.lg-label {
  display: block;
  font-size: 11px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 4px;
  margin-left: 4px;
  letter-spacing: 0.2px;
}

.lg-input-wrap {
  position: relative;
  display: flex;
  align-items: center;
  background: rgba(255,255,255,0.5);
  backdrop-filter: blur(calc(10px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(10px * var(--glass-blur-scale)));
  border: 1px solid rgba(0,0,0,0.08);
  border-radius: 14px;
  transition: all 0.25s ease;
  overflow: hidden;
}

.lg-input-wrap:focus-within {
  background: rgba(255,255,255,0.7);
  border-color: var(--theme-primary);
  box-shadow:
    0 0 0 3px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255,255,255,0.8);
}

.lg-input-icon {
  width: 16px;
  height: 16px;
  margin-left: 12px;
  color: var(--text-muted);
  flex-shrink: 0;
  transition: color 0.25s;
}

.lg-input-wrap:focus-within .lg-input-icon {
  color: var(--theme-primary);
}

.lg-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  padding: 10px 12px 10px 8px;
  font-size: 14px;
  color: var(--text-primary);
  font-family: inherit;
  min-width: 0;
}

.lg-input::placeholder {
  color: var(--text-muted);
  opacity: 0.6;
}

/* 密码可见切换 */
.lg-eye {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  opacity: 0.4;
  color: var(--text-secondary);
  transition: opacity 0.2s, color 0.2s;
  padding: 4px;
  display: flex;
}

.lg-eye:hover {
  opacity: 0.75;
  color: var(--theme-primary);
}

/* --- 记住登录 --- */
.lg-remember {
  margin-bottom: 14px;
}

.lg-checkbox {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  user-select: none;
}

.lg-checkbox input {
  display: none;
}

.lg-checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(0,0,0,0.15);
  border-radius: 6px;
  position: relative;
  transition: all 0.2s ease;
  flex-shrink: 0;
  background: rgba(255,255,255,0.4);
}

.lg-checkbox input:checked + .lg-checkmark {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
}

.lg-checkbox input:checked + .lg-checkmark::after {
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

/* --- 登录按钮（玻璃胶囊） --- */
.lg-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 3px;
  border: none;
  border-radius: 21px;
  background: var(--theme-primary);
  color: #fff;
  cursor: pointer;
  font-family: inherit;
  transition: all 0.3s cubic-bezier(0.22, 0.61, 0.36, 1);
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 20px var(--theme-primary-glow);
}

.lg-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 28px var(--theme-primary-glow);
}

.lg-btn:active {
  transform: translateY(0) scale(0.98);
  box-shadow: 0 2px 12px var(--theme-primary-glow);
}

.lg-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.lg-btn::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 21px;
  background: linear-gradient(
    180deg,
    rgba(255,255,255,0.2) 0%,
    transparent 50%
  );
  pointer-events: none;
}

/* 按钮加载 */
.lg-btn-loading {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.lg-spinner {
  width: 18px;
  height: 18px;
  color: #fff;
  animation: spin 0.8s linear infinite;
}

/* --- 注册链接 --- */
.lg-register {
  text-align: center;
  margin-top: 14px;
}

.lg-register a {
  color: var(--theme-primary);
  font-size: 12px;
  text-decoration: none;
  transition: opacity 0.2s;
  font-weight: 500;
}

.lg-register a:hover {
  opacity: 0.75;
}

/* --- 成功遮罩 --- */
.lg-success-overlay {
  position: fixed;
  inset: 0;
  z-index: 999;
  background: rgba(0,0,0,0.5);
  backdrop-filter: blur(calc(30px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(30px * var(--glass-blur-scale)));
  display: flex;
  align-items: center;
  justify-content: center;
}

.lg-success-overlay-enter-active {
  transition: opacity 0.4s ease;
}

.lg-success-overlay-leave-active {
  transition: opacity 0.3s ease;
}

.lg-success-overlay-enter-from,
.lg-success-overlay-leave-to {
  opacity: 0;
}

.lg-success-box {
  text-align: center;
  color: #fff;
  animation: successPopIn 0.55s 0.15s cubic-bezier(0.22, 0.61, 0.36, 1) both;
}

.lg-success-check {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
}

.lg-success-check .check-circle {
  stroke-dasharray: 220;
  stroke-dashoffset: 220;
  animation: checkDraw 0.6s 0.35s ease forwards;
}

.lg-success-check .check-path {
  stroke-dasharray: 56;
  stroke-dashoffset: 56;
  animation: checkDraw 0.35s 0.65s ease forwards;
}

.lg-success-text {
  font-size: 24px;
  font-weight: 300;
  letter-spacing: 3px;
  margin: 0 0 6px;
}

.lg-success-welcome {
  font-size: 14px;
  opacity: 0.75;
  margin: 0;
  letter-spacing: 1px;
}

/* --- 卡片入场动画 --- */
@keyframes lgCardIn {
  from {
    opacity: 0;
    transform: translateY(30px) scale(0.96);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* --- 头像出现动画 --- */
@keyframes lgAvatarReveal {
  0% { transform: scale(0.8); opacity: 0; }
  60% { transform: scale(1.04); }
  100% { transform: scale(1); opacity: 1; }
}

/* --- 头像检测中呼吸动画 --- */
@keyframes lgAvatarPulse {
  0%, 100% { box-shadow: 0 4px 24px rgba(0,0,0,0.06), 0 0 0 0 var(--theme-primary-glow), inset 0 1px 0 rgba(255,255,255,0.8); }
  50% { box-shadow: 0 4px 24px rgba(0,0,0,0.06), 0 0 0 6px transparent, inset 0 1px 0 rgba(255,255,255,0.8); }
}

/* --- 文字淡入 --- */
@keyframes lgFadeIn {
  from { opacity: 0; transform: translateY(-4px); }
  to { opacity: 1; transform: translateY(0); }
}

/* --- 玻璃浮动元素动画 --- */
@keyframes lgBlobFloat1 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(60px, 40px) scale(1.1); }
  50% { transform: translate(30px, 80px) scale(0.95); }
  75% { transform: translate(80px, 20px) scale(1.05); }
}

@keyframes lgBlobFloat2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(-50px, -30px) scale(1.08); }
  50% { transform: translate(-80px, -60px) scale(0.92); }
  75% { transform: translate(-30px, -50px) scale(1.05); }
}

@keyframes lgBlobFloat3 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(40px, -30px) scale(1.12); }
  66% { transform: translate(-20px, 40px) scale(0.9); }
}

@keyframes lgBlobFloat4 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(-40px, 30px) scale(0.95); }
  66% { transform: translate(-60px, -20px) scale(1.1); }
}

/* --- 导航离开 --- */
.lg-login.nav-out .lg-login-card {
  animation: lgCardOut 0.35s cubic-bezier(0.55, 0, 1, 0.45) both;
}

@keyframes lgCardOut {
  to {
    opacity: 0;
    transform: translateY(20px) scale(0.94);
  }
}

/* --- 登录成功：卡片淡出 --- */
.lg-login.login-success .lg-login-card {
  animation: lgCardSuccess 0.5s 0.1s ease both;
}

@keyframes lgCardSuccess {
  to {
    opacity: 0;
    transform: scale(1.04);
  }
}

/* ============================================
   液态玻璃登录页 — 响应式
   ============================================ */
@media (max-width: 480px) {
  .lg-login-bg {
    padding: 16px;
    align-items: flex-start;
    padding-top: 50px;
  }

  .lg-login-card {
    padding: 28px 20px 24px;
    border-radius: 28px;
  }

  .lg-login-card::before {
    border-radius: 28px;
  }

  /* 手机端缩小装饰 blob */
  .lg-blob-1 {
    width: 200px;
    height: 200px;
    top: -40px;
    left: -40px;
  }

  .lg-blob-2 {
    width: 160px;
    height: 160px;
    bottom: -20px;
    right: -20px;
  }

  .lg-blob-3,
  .lg-blob-4 {
    display: none;
  }

  /* 头像区域微调 */
  .lg-avatar-ring {
    width: 64px;
    height: 64px;
  }

  .lg-avatar-ring.lg-avatar-active {
    width: 68px;
    height: 68px;
  }

  .lg-avatar-name {
    font-size: 14px;
  }

  .lg-avatar-hint {
    font-size: 11px;
  }

  .lg-input {
    font-size: 16px;
    padding: 10px 12px 10px 8px;
  }

  .lg-btn {
    height: 44px;
    font-size: 16px;
    border-radius: 22px;
  }

  .lg-input-wrap {
    border-radius: 14px;
  }
}
</style>

<!-- ============================================
  液态玻璃深色模式覆盖（非 scoped，确保可靠）
  ============================================ -->
<style>
.dark-mode .lg-login-card {
  background: rgba(30,30,35,0.55);
  box-shadow:
    0 8px 64px rgba(0,0,0,0.3),
    0 2px 8px rgba(0,0,0,0.15),
    inset 0 1px 0 rgba(255,255,255,0.04),
    inset 0 -1px 0 rgba(0,0,0,0.2);
}

.dark-mode .lg-app-name {
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.dark-mode .lg-login-card::before {
  background: linear-gradient(
    145deg,
    rgba(255,255,255,0.1) 0%,
    rgba(255,255,255,0.04) 25%,
    rgba(255,255,255,0.01) 50%,
    rgba(0,0,0,0.15) 75%,
    rgba(0,0,0,0.3) 100%
  );
}

.dark-mode .lg-input-wrap {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
}

.dark-mode .lg-avatar-ring {
  background: rgba(255,255,255,0.08);
  border-color: rgba(255,255,255,0.1);
  box-shadow:
    0 4px 24px rgba(0,0,0,0.3),
    inset 0 1px 0 rgba(255,255,255,0.06);
}

.dark-mode .lg-avatar-ring.lg-avatar-active {
  border-color: rgba(255,255,255,0.15);
  box-shadow:
    0 8px 32px rgba(0,0,0,0.35),
    0 0 0 4px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255,255,255,0.08);
}

/* 深色模式下的玻璃装饰 blob */
.dark-mode .lg-blob-1 {
  opacity: 0.3;
}

.dark-mode .lg-blob-2 {
  opacity: 0.25;
}

.dark-mode .lg-blob-3,
.dark-mode .lg-blob-4 {
  opacity: 0.2;
}

/* 深色模式品牌图标光晕 */
.dark-mode .lg-brand-icon::after {
  background: radial-gradient(circle, var(--theme-primary-glass-heavy) 0%, transparent 70%);
}



.dark-mode .lg-input-wrap:focus-within {
  background: rgba(255,255,255,0.1);
  border-color: var(--theme-primary);
  box-shadow:
    0 0 0 3px var(--theme-primary-glow),
    inset 0 1px 0 rgba(255,255,255,0.06);
}

.dark-mode .lg-error {
  background: rgba(234,67,53,0.15);
  border-color: rgba(234,67,53,0.25);
  color: #f28b82;
}

.dark-mode .lg-checkmark {
  border-color: rgba(255,255,255,0.12);
  background: rgba(255,255,255,0.04);
}

.dark-mode .lg-success-overlay {
  background: rgba(0,0,0,0.65);
}
</style>