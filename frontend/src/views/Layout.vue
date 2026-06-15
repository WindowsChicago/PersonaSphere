<template>
  <div class="metro-layout">
    <!-- 侧边栏 -->
    <aside class="metro-sidebar" :class="{ collapsed: isCollapse }">
      <div class="metro-logo">
        <svg class="logo-icon" viewBox="0 0 32 32" fill="none" width="28" height="28">
          <circle cx="16" cy="10" r="6" stroke="currentColor" stroke-width="1.5"/>
          <path d="M6 28c0-5.5 4.5-10 10-10s10 4.5 10 10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
        </svg>
        <span v-show="!isCollapse" class="logo-text">联系人管理</span>
      </div>

      <nav class="metro-nav">
        <router-link v-for="item in menuItems" :key="item.path" :to="item.path"
          class="metro-nav-item" :class="{ active: isActive(item.path) }" :title="item.title"
          @click="item.path === '/ContactList' && isActive('/ContactList') ? refreshContactList() : null">
          <span class="nav-icon">
            <svg v-if="item.icon==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='add'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/><line x1="19" y1="2" x2="19" y2="8" /><line x1="16" y1="5" x2="22" y2="5" /></svg>
            <svg v-else-if="item.icon==='block'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
            <svg v-else-if="item.icon==='bell'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>
            <svg v-else-if="item.icon==='edit'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            <svg v-else-if="item.icon==='settings'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 01-2.83 2.83l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09a1.65 1.65 0 00-1.08-1.51 1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09a1.65 1.65 0 001.51-1.08 1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 012.83-2.83l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001.08 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1.08z"/></svg>
          </span>
          <span v-show="!isCollapse" class="nav-label">{{ item.title }}</span>
          <span v-if="isActive(item.path)" class="nav-indicator"></span>
        </router-link>
      </nav>

      <div class="metro-sidebar-footer" v-show="!isCollapse">
        <div class="sidebar-user">
          <img :src="userAvatar" class="avatar avatar-sm" style="border-color:#444;cursor:pointer;" alt="头像"
            @error="e => e.target.src = defaultAvatar" @click="$refs.userFileInput.click()" />
          <span class="sidebar-user-name">{{ userId }}</span>
          <input ref="userFileInput" type="file" accept="image/*" style="display:none;" @change="handleUserPicUpload" />
        </div>
      </div>
    </aside>

    <!-- 主区域 -->
    <div class="metro-main">
      <header class="metro-header">
        <div class="header-left">
          <button class="hamburger-btn" @click="isCollapse = !isCollapse">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
              <line x1="3" y1="5" x2="17" y2="5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              <line x1="3" y1="10" x2="17" y2="10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              <line x1="3" y1="15" x2="17" y2="15" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
          <h1 class="header-title">{{ currentTitle }}</h1>
        </div>
        <div class="header-right">
          <span class="header-user">{{ userId }}</span>
          <button class="logout-btn" @click="handleLogout"><span v-html="$icons.logout" style="vertical-align:middle;margin-right:4px;"></span>退出</button>
        </div>
      </header>
      <main class="metro-content">
        <router-view v-slot="{ Component }">
          <transition name="metro-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'LayoutView',
  data() {
    return {
      userId: '',
      userPic: '',
      isCollapse: false,
      menuItems: [
        { path: '/ContactList', title: '联系人列表', icon: 'contacts' },
        { path: '/AddNewCt', title: '添加联系人', icon: 'add' },
        { path: '/BlackCtList', title: '黑名单', icon: 'block' },
        { path: '/Matter', title: '事项提醒', icon: 'bell' },
        { path: '/AddMatter', title: '添加事项', icon: 'edit' },
        { path: '/Profile', title: '账户设置', icon: 'settings' }
      ]
    }
  },
  computed: {
    currentTitle() {
      const item = this.menuItems.find(m => m.path === this.$route.path)
      return item ? item.title : ''
    },
    userAvatar() {
      if (this.userPic) return `/uploads/${this.userPic}`
      return this.defaultAvatar || ''
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId') || ''
    this.userPic = sessionStorage.getItem('userPic') || ''
    if (!this.userId) this.$router.push('/Login')
  },
  methods: {
    isActive(path) { return this.$route.path === path },
    handleLogout() {
      sessionStorage.clear()
      this.$router.push('/Login')
    },
    refreshContactList() {
      // 点击当前联系人列表时刷新
      if (this.$route.path === '/ContactList') {
        this.$router.replace({ path: '/ContactList', query: { _t: Date.now() } })
      }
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
        }
      } catch (e) { alert('上传失败') }
    }
  }
}
</script>

<style scoped>
.metro-layout { display: flex; height: 100vh; overflow: hidden; }

/* 侧边栏 */
.metro-sidebar {
  width: 220px; background: #1a1a1a; color: #fff;
  display: flex; flex-direction: column;
  transition: width 0.2s cubic-bezier(0.4,0,0.2,1);
  flex-shrink: 0;
}
.metro-sidebar.collapsed { width: 60px; }

.metro-logo {
  display: flex; align-items: center; gap: 10px;
  padding: 20px 16px; border-bottom: 1px solid #2a2a2a;
}
.logo-icon { color: #1a73e8; flex-shrink: 0; }
.logo-text { font-size: 16px; font-weight: 300; white-space: nowrap; letter-spacing: 1px; }

/* 导航 */
.metro-nav { flex: 1; padding: 8px 0; overflow-y: auto; }
.metro-nav-item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px; color: #aaa; text-decoration: none;
  position: relative; transition: all 0.15s; font-size: 14px;
}
.metro-nav-item:hover { color: #fff; background: rgba(255,255,255,0.05); }
.metro-nav-item.active { color: #fff; background: rgba(26,115,232,0.2); }
.nav-icon { flex-shrink: 0; width: 20px; height: 20px; display: flex; align-items: center; justify-content: center; }
.nav-label { white-space: nowrap; }
.nav-indicator {
  position: absolute; left: 0; top: 8px; bottom: 8px;
  width: 3px; background: #1a73e8;
}

/* 侧边栏底部用户 */
.metro-sidebar-footer { padding: 12px 16px; border-top: 1px solid #2a2a2a; }
.sidebar-user { display: flex; align-items: center; gap: 8px; }
.sidebar-user-name { font-size: 13px; color: #ccc; }

/* 主区域 */
.metro-main { flex: 1; display: flex; flex-direction: column; overflow: hidden; background: #f0f2f5; }

/* 顶栏 */
.metro-header {
  display: flex; align-items: center; justify-content: space-between;
  height: 52px; padding: 0 20px; background: #fff;
  border-bottom: 1px solid #e8e8e8; flex-shrink: 0;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.hamburger-btn {
  background: none; border: none; cursor: pointer;
  padding: 4px; color: #666; display: flex; align-items: center;
}
.hamburger-btn:hover { color: #1a73e8; }
.header-title { font-size: 18px; font-weight: 300; color: #1a1a1a; margin: 0; }
.header-right { display: flex; align-items: center; gap: 12px; }
.header-user { font-size: 13px; color: #666; }
.logout-btn {
  background: none; border: 1px solid #d0d0d0;
  padding: 4px 14px; font-size: 13px; cursor: pointer; color: #666;
}
.logout-btn:hover { border-color: #e74c3c; color: #e74c3c; }

/* 内容区 */
.metro-content { flex: 1; overflow-y: auto; }

/* 过渡动画 */
.metro-slide-enter-active, .metro-slide-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}
.metro-slide-enter-from { opacity: 0; transform: translateX(12px); }
.metro-slide-leave-to { opacity: 0; transform: translateX(-12px); }

/* 移动端 */
@media (max-width: 768px) {
  .metro-sidebar { width: 60px; }
  .metro-sidebar .logo-text,
  .metro-sidebar .nav-label,
  .metro-sidebar-footer { display: none; }
  .metro-header { padding: 0 12px; }
}
</style>
