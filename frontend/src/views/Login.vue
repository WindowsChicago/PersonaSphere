<template>
  <div class="page-container" style="display:flex;align-items:center;justify-content:center;min-height:100vh;">
    <div class="card" style="width:400px;max-width:90vw;">
      <div style="text-align:center;margin-bottom:28px;">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#1a73e8" stroke-width="1" style="margin-bottom:8px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
        <h2 style="color:#1a73e8;">联系人管理系统</h2>
      </div>

      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>

      <div class="form-group">
        <label class="form-label">用户ID</label>
        <input
          v-model="userId"
          class="form-input"
          type="text"
          placeholder="请输入用户ID"
          maxlength="10"
          @keyup.enter="handleLogin"
        />
      </div>

      <div class="form-group">
        <label class="form-label">密码</label>
        <div style="position:relative;">
          <input
            v-model="password"
            class="form-input"
            :type="showPassword ? 'text' : 'password'"
            placeholder="请输入密码"
            maxlength="20"
            @keyup.enter="handleLogin"
          />
          <span @click="showPassword = !showPassword" style="position:absolute;right:10px;top:50%;transform:translateY(-50%);cursor:pointer;line-height:1;opacity:0.5;" :title="showPassword ? '隐藏密码' : '显示密码'">
            <svg v-if="!showPassword" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
            <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>
          </span>
        </div>
      </div>

      <div style="display:flex;align-items:center;gap:6px;margin-bottom:16px;">
        <input type="checkbox" id="rememberMe" v-model="rememberMe" style="accent-color:#1a73e8;" />
        <label for="rememberMe" style="font-size:13px;color:#666;cursor:pointer;">记住登录</label>
      </div>

      <button class="btn btn-primary btn-block" @click="handleLogin" :disabled="loading">
        {{ loading ? '登录中...' : '登 录' }}
      </button>

      <p style="text-align:center;margin-top:16px;">
        <router-link to="/Register" style="color:#1a73e8;font-size:13px;">没有账号？立即注册</router-link>
      </p>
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
      loading: false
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
          this.$router.push('/ContactList')
        } else {
          this.errorMsg = res.message || '登录失败'
        }
      } catch (e) {
        this.errorMsg = '登录请求失败，请检查服务器连接'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
