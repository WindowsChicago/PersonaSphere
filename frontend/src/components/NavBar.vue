<template>
  <nav class="nav-bar">
    <div class="nav-brand">📇 联系人管理系统</div>
    <button class="nav-toggle" @click="menuOpen = !menuOpen">
      {{ menuOpen ? '✕' : '☰' }}
    </button>
    <div class="nav-links" :class="{ open: menuOpen }">
      <router-link to="/ContactList" :class="{ active: $route.path === '/ContactList' }" @click="menuOpen = false">联系人列表</router-link>
      <router-link to="/BlackCtList" :class="{ active: $route.path === '/BlackCtList' }" @click="menuOpen = false">黑名单</router-link>
      <button @click="handleLogout">退出登录</button>
    </div>
    <div class="nav-user">👤 {{ userId }}</div>
  </nav>
</template>

<script>
export default {
  name: 'NavBar',
  data() {
    return {
      userId: '',
      menuOpen: false
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId') || ''
  },
  methods: {
    handleLogout() {
      sessionStorage.clear()
      this.$router.push('/Login')
    }
  }
}
</script>
