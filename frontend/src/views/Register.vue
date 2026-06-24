<template>
  <div class="page-container" style="display:flex;align-items:center;justify-content:center;min-height:100vh;">
    <div class="card" style="width:400px;max-width:90vw;">
      <div style="text-align:center;margin-bottom:28px;">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="var(--theme-primary)" stroke-width="1" style="margin-bottom:8px;"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/><line x1="18" y1="2" x2="18" y2="8"/><line x1="15" y1="5" x2="21" y2="5"/></svg>
        <h2 style="color:var(--theme-primary);">注册新用户</h2>
      </div>

      <div class="form-group">
        <label class="form-label">用户ID（最长10位）</label>
        <input v-model="userId" class="form-input" type="text" placeholder="请输入用户ID" maxlength="10" />
      </div>

      <div class="form-group">
        <label class="form-label">密码（最长20位）</label>
        <input v-model="password" class="form-input" type="password" placeholder="请输入密码" maxlength="20" />
      </div>

      <div class="form-group">
        <label class="form-label">确认密码</label>
        <input v-model="confirmPassword" class="form-input" type="password" placeholder="请再次输入密码" maxlength="20" />
      </div>

      <button class="btn btn-primary btn-block" @click="handleRegister" :disabled="loading">
        {{ loading ? '注册中...' : '注 册' }}
      </button>

      <p style="text-align:center;margin-top:16px;">
        <router-link to="/Login" style="color:var(--theme-primary);font-size:13px;">已有账号？去登录</router-link>
      </p>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'

export default {
  name: 'Register',
  data() {
    return {
      userId: '',
      password: '',
      confirmPassword: '',
      loading: false
    }
  },
  methods: {
    async handleRegister() {
      if (!this.userId.trim()) { toast.error('用户ID不能为空'); return }
      if (this.userId.trim().length > 10) { toast.error('用户ID不能超过10位'); return }
      if (!this.password) { toast.error('密码不能为空'); return }
      if (this.password.length > 20) { toast.error('密码不能超过20位'); return }
      if (this.password !== this.confirmPassword) { toast.error('两次密码不一致'); return }

      this.loading = true
      try {
        const res = await api.register(this.userId.trim(), this.password)
        if (res.code === 200) {
          toast.success('注册成功！即将跳转登录...')
          setTimeout(() => this.$router.push('/Login'), 1500)
        } else {
          toast.error(res.message || '注册失败')
        }
      } catch (e) {
        toast.error('注册请求失败')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
