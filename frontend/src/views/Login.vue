<template>
  <div class="page-container" style="display:flex;align-items:center;justify-content:center;min-height:100vh;">
    <div class="card" style="width:400px;max-width:90vw;">
      <div style="text-align:center;margin-bottom:28px;">
        <div style="font-size:48px;margin-bottom:8px;">📇</div>
        <h2 style="color:#1a73e8;">联系人管理系统</h2>
        <p style="color:#999;font-size:13px;">计算机专业实习项目</p>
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
        <input
          v-model="password"
          class="form-input"
          type="password"
          placeholder="请输入密码"
          maxlength="20"
          @keyup.enter="handleLogin"
        />
      </div>

      <button class="btn btn-primary btn-block" @click="handleLogin" :disabled="loading">
        {{ loading ? '登录中...' : '登 录' }}
      </button>

      <p style="text-align:center;margin-top:16px;color:#999;font-size:12px;">
        测试账号: admin / 123456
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
      errorMsg: '',
      loading: false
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
