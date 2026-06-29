<template>
  <nav class="nav-bar">
    <div class="nav-brand">📇 联系人管理系统</div>
    <button class="nav-toggle" @click="menuOpen = !menuOpen">
      {{ menuOpen ? '✕' : '☰' }}
    </button>
    <div class="nav-links" :class="{ open: menuOpen }">
      <router-link to="/ContactList" :class="{ active: $route.path === '/ContactList' }" @click="menuOpen = false">联系人列表</router-link>
      <router-link to="/BlackCtList" :class="{ active: $route.path === '/BlackCtList' }" @click="menuOpen = false">黑名单</router-link>
      <router-link to="/Matter" :class="{ active: $route.path === '/Matter' }" @click="menuOpen = false">
        事项
        <span v-if="upcomingCount > 0" style="background:#ea4335;color:#fff;padding:1px 6px;font-size:11px;margin-left:2px;">{{ upcomingCount }}</span>
      </router-link>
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
import { toast } from '../utils/toast'
export default {
  name: 'NavBar',
  data() {
    return {
      userId: '',
      userPic: '',
      menuOpen: false,
      upcomingCount: 0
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
    this.fetchUpcoming()
  },
  methods: {
    async fetchUpcoming() {
      const currentUserId = sessionStorage.getItem('userId')
      if (!currentUserId) return
      try {
        const res = await api.getUpcomingMatters(currentUserId)
        if (res.code === 200) {
          this.upcomingCount = (res.data || []).length
        }
      } catch (e) { /* ignore */ }
    },
    handleLogout() {
      sessionStorage.clear()
      window.location.href = '/Login'
    },
    async handleUserPicUpload(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) { toast.error('请选择图片文件'); return }
      if (file.size > 5 * 1024 * 1024) { toast.error('图片不能超过5MB'); return }
      try {
        const res = await api.uploadUserPic(file, this.userId)
        if (res.code === 200) {
          this.userPic = res.data.picName
          sessionStorage.setItem('userPic', res.data.picName)
        } else {
          toast.error(res.message || '上传失败')
        }
      } catch (e) {
        toast.error('上传失败')
      }
    }
  }
}
</script>
