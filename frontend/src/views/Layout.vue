<template>
  <div class="metro-layout" :class="{ 'is-mobile': isMobile }">
    <!-- 侧边栏 -->
    <transition name="sidebar-backdrop">
      <div v-if="isMobile && sidebarVisible" class="sidebar-backdrop" @click="closeSidebar"></div>
    </transition>
    <aside class="metro-sidebar" :class="sidebarClasses">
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
          @click="handleNavClick(item.path)">
          <span class="nav-icon">
            <svg v-if="item.icon==='home'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
            <svg v-else-if="item.icon==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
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

    </aside>

    <!-- 主区域 -->
    <div class="metro-main">
      <header class="metro-header">
        <div class="header-left">
          <button v-if="!isHomePage" class="hamburger-btn" @click="goBack" title="返回开始屏幕">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="19" y1="12" x2="5" y2="12"/>
              <polyline points="12 19 5 12 12 5"/>
            </svg>
          </button>
          <button class="hamburger-btn" @click="toggleSidebar" title="菜单">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
              <line x1="3" y1="5" x2="17" y2="5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              <line x1="3" y1="10" x2="17" y2="10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              <line x1="3" y1="15" x2="17" y2="15" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
          </button>
          <h1 class="header-title">{{ currentTitle }}</h1>
        </div>
        <div class="header-right">
          <div class="header-user-menu">
            <div class="header-user-info" @click="toggleUserMenu">
              <img :src="userAvatar" class="avatar avatar-sm" alt="头像" @error="e => e.target.src = defaultAvatar" />
              <span class="header-user-name">{{ userId }}</span>
              <svg class="menu-arrow" :class="{ open: showUserMenu }" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
            </div>
            <transition name="menu-drop">
              <div v-if="showUserMenu" class="user-dropdown" @click.stop>
                <div class="dropdown-item" @click="triggerAvatarUpload">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
                  <span>修改头像</span>
                </div>
                <div class="dropdown-item" @click="goToProfile">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/></svg>
                  <span>账户设置</span>
                </div>
                <div class="dropdown-divider"></div>
                <div class="dropdown-item logout-item" @click="handleLogout">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
                  <span>退出登录</span>
                </div>
              </div>
            </transition>
          </div>
          <input ref="userFileInput" type="file" accept="image/*" style="display:none;" @change="handleUserPicUpload" />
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
      showUserMenu: false,
      isMobile: false,
      sidebarVisible: false,
      menuItems: [
        { path: '/Home', title: '开始', icon: 'home' },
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
    isHomePage() {
      return this.$route.path === '/Home'
    },
    sidebarClasses() {
      if (this.isMobile) {
        return { open: this.sidebarVisible }
      }
      return { collapsed: this.isCollapse }
    },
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
    checkScreenSize() {
      this.isMobile = window.innerWidth < 768
      if (!this.isMobile) {
        this.sidebarVisible = false
      }
    },
    toggleSidebar() {
      if (this.isMobile) {
        this.sidebarVisible = !this.sidebarVisible
      } else {
        this.isCollapse = !this.isCollapse
      }
    },
    closeSidebar() {
      this.sidebarVisible = false
    },
    goBack() {
      this.$router.push('/Home')
    },
    handleNavClick(path) {
      if (this.isMobile) {
        this.sidebarVisible = false
      }
      if (path === '/Home' && this.isActive('/Home')) {
        this.$router.go(0)
      }
      if (path === '/ContactList' && this.isActive('/ContactList')) {
        this.refreshContactList()
      }
    },
    toggleUserMenu() {
      this.showUserMenu = !this.showUserMenu
    },
    triggerAvatarUpload() {
      this.showUserMenu = false
      this.$nextTick(() => { this.$refs.userFileInput.click() })
    },
    goToProfile() {
      this.showUserMenu = false
      if (this.$route.path !== '/Profile') {
        this.$router.push('/Profile')
      }
    },
    onDocumentClick(e) {
      const menu = this.$el.querySelector('.header-user-menu')
      if (menu && !menu.contains(e.target)) {
        this.showUserMenu = false
      }
    },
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
  },
  mounted() {
    document.addEventListener('click', this.onDocumentClick)
    this.checkScreenSize()
    window.addEventListener('resize', this.checkScreenSize)
  },
  beforeDestroy() {
    document.removeEventListener('click', this.onDocumentClick)
    window.removeEventListener('resize', this.checkScreenSize)
  }
}
</script>

<style scoped>
.metro-layout { display: flex; height: 100vh; overflow: hidden; }

/* 侧边栏 —— UWP Acrylic 亚克力透明 */
.metro-sidebar {
  width: 220px;
  background: var(--sidebar-bg-solid);
  background: rgba(18, 18, 18, var(--sidebar-opacity));
  backdrop-filter: blur(var(--sidebar-blur)) saturate(140%);
  -webkit-backdrop-filter: blur(var(--sidebar-blur)) saturate(140%);
  color: var(--sidebar-text);
  display: flex; flex-direction: column;
  transition: width 0.2s cubic-bezier(0.4,0,0.2,1);
  flex-shrink: 0;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
  position: relative;
}
/* 自定义亚克力背景图（桌面端） */
.metro-sidebar::before {
  content: '';
  position: absolute; inset: 0;
  background-image: var(--sidebar-bg-image);
  background-size: cover;
  background-position: center;
  opacity: 0.15;
  pointer-events: none;
  z-index: 0;
}
.metro-sidebar > * { position: relative; z-index: 1; }
.metro-sidebar.collapsed { width: 60px; }

.metro-logo {
  display: flex; align-items: center; gap: 10px;
  padding: 20px 16px; border-bottom: 1px solid rgba(255,255,255,0.08);
}
.logo-icon { color: var(--theme-primary); flex-shrink: 0; }
.logo-text { font-size: 16px; font-weight: 300; white-space: nowrap; letter-spacing: 1px; }

/* 导航 */
.metro-nav { flex: 1; padding: 8px 0; overflow-y: auto; }
.metro-nav-item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px; color: var(--sidebar-text-dim); text-decoration: none;
  position: relative; transition: all 0.15s; font-size: 14px;
}
.metro-nav-item:hover { color: var(--sidebar-text); background: var(--sidebar-hover); }
.metro-nav-item.active { color: var(--sidebar-text); background: var(--sidebar-active); }
.nav-icon { flex-shrink: 0; width: 20px; height: 20px; display: flex; align-items: center; justify-content: center; }
.nav-label { white-space: nowrap; }
.nav-indicator {
  position: absolute; left: 0; top: 8px; bottom: 8px;
  width: 3px; background: var(--theme-primary);
}



/* 主区域 */
.metro-main { flex: 1; display: flex; flex-direction: column; overflow: hidden; background: var(--bg-main); transition: background 0.3s; }

/* 顶栏 */
.metro-header {
  display: flex; align-items: center; justify-content: space-between;
  height: 52px; padding: 0 20px; background: var(--header-bg);
  border-bottom: 1px solid var(--border-color); flex-shrink: 0;
  transition: background 0.3s, border-color 0.3s;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.hamburger-btn {
  background: none; border: none; cursor: pointer;
  padding: 4px; color: #666; display: flex; align-items: center;
}
.hamburger-btn:hover { color: #1a73e8; }
.header-title { font-size: 18px; font-weight: 300; color: var(--text-primary); margin: 0; }
.header-right { display: flex; align-items: center; gap: 12px; position: relative; }

/* 用户菜单触发区 */
.header-user-menu { position: relative; }
.header-user-info {
  display: flex; align-items: center; gap: 8px;
  padding: 4px 10px; cursor: pointer; user-select: none;
  transition: background 0.15s;
}
.header-user-info:hover { background: rgba(0,0,0,0.04); }
.menu-arrow {
  color: #999; flex-shrink: 0; transition: transform 0.2s;
}
.menu-arrow.open { transform: rotate(180deg); }
.header-user-name { font-size: 13px; color: #666; }

/* 下拉菜单 */
.user-dropdown {
  position: absolute; top: calc(100% + 4px); right: 0;
  min-width: 170px; background: #fff;
  border: 1px solid #e0e0e0; padding: 4px 0;
  box-shadow: 0 6px 20px rgba(0,0,0,0.12);
  z-index: 1000;
}
.dropdown-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 18px; font-size: 14px; color: #333;
  cursor: pointer; transition: background 0.1s; white-space: nowrap;
}
.dropdown-item:hover { background: #f5f5f5; }
.dropdown-item svg { flex-shrink: 0; color: #888; }
.dropdown-divider { height: 1px; background: #eee; margin: 4px 0; }
.logout-item { color: #e74c3c; }
.logout-item:hover { background: #fef2f2; }
.logout-item svg { color: #e74c3c; }

/* 下拉动画 */
.menu-drop-enter-active { transition: all 0.18s ease-out; }
.menu-drop-leave-active { transition: all 0.12s ease-in; }
.menu-drop-enter-from,
.menu-drop-leave-to { opacity: 0; transform: translateY(-6px); }

/* 内容区 */
.metro-content { flex: 1; overflow-y: auto; }

/* 过渡动画 */
.metro-slide-enter-active, .metro-slide-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}
.metro-slide-enter-from { opacity: 0; transform: translateX(12px); }
.metro-slide-leave-to { opacity: 0; transform: translateX(-12px); }

/* 移动端 —— UWP 覆盖模式 */
@media (max-width: 768px) {
  /* 侧边栏浮动覆盖 */
  .metro-sidebar {
    position: fixed; top: 0; left: 0; bottom: 0;
    z-index: 100;
    transform: translateX(-100%);
    transition: transform 0.25s cubic-bezier(0.4,0,0.2,1);
  }
  .metro-sidebar.open {
    transform: translateX(0);
    box-shadow: 4px 0 20px rgba(0,0,0,0.3);
  }

  /* 遮罩 */
  .sidebar-backdrop {
    position: fixed; inset: 0;
    background: rgba(0,0,0,0.4);
    z-index: 99;
  }

  /* 遮罩过渡 */
  .sidebar-backdrop-enter-active,
  .sidebar-backdrop-leave-active {
    transition: opacity 0.25s;
  }
  .sidebar-backdrop-enter-from,
  .sidebar-backdrop-leave-to {
    opacity: 0;
  }

  .metro-header { padding: 0 12px; }
}
</style>
