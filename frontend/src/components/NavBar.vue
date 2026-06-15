<template>
  <nav class="nav-bar">
    <div class="nav-brand">📇 联系人管理系统</div>
    <button class="nav-toggle" @click="menuOpen = !menuOpen">
      {{ menuOpen ? '✕' : '☰' }}
    </button>
    <div class="nav-links" :class="{ open: menuOpen }">
      <router-link to="/ContactList" :class="{ active: $route.path === '/ContactList' }" @click="menuOpen = false">联系人列表</router-link>
      <router-link to="/BlackCtList" :class="{ active: $route.path === '/BlackCtList' }" @click="menuOpen = false">黑名单</router-link>
      <router-link to="/Profile" :class="{ active: $route.path === '/Profile' }" @click="menuOpen = false">👤 账户</router-link>
      <button @click="handleLogout">退出登录</button>
    </div>
    <div class="nav-user" style="cursor:pointer;" @click="$refs.userFileInput.click()">
      <img :src="userAvatar" class="avatar avatar-sm" style="vertical-align:middle;margin-right:4px;" alt="头像" @error="e => e.target.src = defaultAvatar" />
      {{ userId }}
      <input ref="userFileInput" type="file" accept="image/*" style="display:none;" @change="handleUserPicUpload" />
    </div>
  </nav>
</template>

<script>
import api from '../api'
export default {
  name: 'NavBar',
  data() {
    return {
      userId: '',
      userPic: '',
      menuOpen: false
    }
  },
  computed: {
    userAvatar() {
      if (this.userPic) return `/uploads/${this.userPic}`
      return this.defaultAvatar || ''
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId') || ''
    this.userPic = sessionStorage.getItem('userPic') || ''
  },
  methods: {
    handleLogout() {
      sessionStorage.clear()
      this.$router.push('/Login')
    },
    async handleUserPicUpload(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) { alert('请选择图片文件'); return }
      if (file.size > 5 * 1024 * 1024) { alert('图片不能超过5MB'); return }
      try {
        const res = await api.uploadUserPic(file, this.userId)
        const data = res.data || res
        if (data.code === 200) {
          this.userPic = data.data.picName
          sessionStorage.setItem('userPic', data.data.picName)
        } else {
          alert(data.message || '上传失败')
        }
      } catch (e) {
        alert('上传失败')
      }
    }
  }
}
</script>
