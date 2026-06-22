<template>
  <div class="metro-layout" :class="{ 'is-mobile': isMobile, 'has-bottom-bar': showBottomBar, 'is-liquid-glass': isLiquidGlass }" :style="layoutBgStyle">
    <aside v-show="!showBottomBar" class="metro-sidebar" :class="sidebarClasses">
      <div v-if="showSidebarLogo" class="metro-logo">
        <svg class="logo-icon" viewBox="0 0 32 32" fill="none" width="28" height="28">
          <circle cx="16" cy="10" r="6" stroke="currentColor" stroke-width="1.5"/>
          <path d="M6 28c0-5.5 4.5-10 10-10s10 4.5 10 10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
        </svg>
        <span v-show="showLogoText" class="logo-text">联系人管理</span>
      </div>

      <!-- 液态玻璃：分组导航 -->
      <nav v-if="isLiquidGlass" class="metro-nav">
        <div v-for="group in sidebarGroups" :key="group.label" class="sidebar-group">
          <div v-show="showLogoText" class="sidebar-group-label">{{ group.label }}</div>
          <router-link v-for="item in group.items" :key="item.path" :to="item.path"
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
              <svg v-else-if="item.icon==='weather'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>
            </span>
            <span v-show="showLogoText" class="nav-label">{{ item.title }}</span>
          </router-link>
        </div>
      </nav>
      <!-- Metro：平铺导航 -->
      <nav v-else class="metro-nav">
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
              <svg v-else-if="item.icon==='weather'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>
          </span>
          <span v-show="showLogoText" class="nav-label">{{ item.title }}</span>
          <span v-if="isActive(item.path)" class="nav-indicator"></span>
        </router-link>
      </nav>

    </aside>

    <!-- 主区域 -->
    <div class="metro-main">
      <header class="metro-header">
        <div class="header-left">
          <button v-if="!isHomePage && isLiquidGlass" class="hamburger-btn back-btn" @click="goBack" title="返回">
            <svg class="back-arrow" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <polyline points="16 20 8 12 16 4"/>
            </svg>
          </button>
          <button v-else-if="!isHomePage" class="hamburger-btn" @click="goBack" title="返回">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <line x1="19" y1="12" x2="5" y2="12"/>
              <polyline points="12 19 5 12 12 5"/>
            </svg>
          </button>
          <button v-if="!showBottomBar" class="hamburger-btn" @click="toggleSidebar" :title="isCollapse ? '展开侧边栏' : '折叠侧边栏'">
            <!-- macOS 26 sidebar.left 图标 (液态玻璃) -->
            <svg v-if="isLiquidGlass" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="3" width="18" height="18" rx="3"/>
              <line x1="10" y1="3" x2="10" y2="21"/>
              <line x1="4" y1="9" x2="9" y2="9"/>
              <line x1="4" y1="15" x2="9" y2="15"/>
            </svg>
            <!-- Metro 汉堡菜单 -->
            <svg v-else width="20" height="20" viewBox="0 0 20 20" fill="none">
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
          <transition
            :name="isLiquidGlass ? 'lg-page' : 'metro-slide'"
            mode="out-in"
          >
            <component :is="Component" :key="$route.fullPath" />
          </transition>
        </router-view>
      </main>

      <!-- 液态玻璃手机模式底部导航栏 -->
      <nav v-if="showBottomBar" class="bottom-tab-bar">
        <router-link
          v-for="item in bottomTabItems"
          :key="item.path"
          :to="item.path"
          class="bottom-tab-item"
          :class="{ active: isActive(item.path) }"
          @click="handleNavClick(item.path)"
        >
          <span class="bottom-tab-icon" v-html="item.iconSvg"></span>
          <span class="bottom-tab-label">{{ item.label }}</span>
        </router-link>
      </nav>
    </div>
    <ToastContainer />
  </div>
</template>

<script>
import api from '../api'
import { theme, getEffectiveWallpaper } from '../store/theme'
import { toast } from '../utils/toast'
import ToastContainer from '../components/ToastContainer.vue'

export default {
  name: 'LayoutView',
  components: { ToastContainer },
  data() {
    return {
      userId: '',
      userPic: '',
      isCollapse: false,
      showUserMenu: false,
      isMobile: false,
      sidebarVisible: false,
      lastClickX: 0,
      lastClickY: 0,
      themeStore: theme,
      menuItems: [
        { path: '/Home', title: '开始', icon: 'home' },
        { path: '/Weather', title: '天气', icon: 'weather' },
        { path: '/ContactList', title: '联系人列表', icon: 'contacts' },
        { path: '/AddNewCt', title: '添加联系人', icon: 'add' },
        { path: '/BlackCtList', title: '黑名单', icon: 'block' },
        { path: '/Matter', title: '事项提醒', icon: 'bell' },
        { path: '/AddMatter', title: '添加事项', icon: 'edit' },
        { path: '/Profile', title: '账户设置', icon: 'settings' }
      ],
      sidebarGroups: [
        {
          label: '常用',
          items: [
            { path: '/Home', title: '开始', icon: 'home' },
            { path: '/ContactList', title: '联系人列表', icon: 'contacts' },
            { path: '/AddNewCt', title: '添加联系人', icon: 'add' }
          ]
        },
        {
          label: '天气',
          items: [
            { path: '/Weather', title: '天气', icon: 'weather' }
          ]
        },
        {
          label: '管理',
          items: [
            { path: '/BlackCtList', title: '黑名单', icon: 'block' }
          ]
        },
        {
          label: '事项',
          items: [
            { path: '/Matter', title: '事项提醒', icon: 'bell' },
            { path: '/AddMatter', title: '添加事项', icon: 'edit' }
          ]
        },
        {
          label: '账户',
          items: [
            { path: '/Profile', title: '账户设置', icon: 'settings' }
          ]
        }
      ],
      bottomTabItems: [
        { path: '/Home', label: '首页', iconSvg: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>' },
        { path: '/ContactList', label: '联系人', iconSvg: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>' },
        { path: '/BlackCtList', label: '黑名单', iconSvg: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1" stroke-linecap="round"/></svg>' },
        { path: '/Matter', label: '事项', iconSvg: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>' },
        { path: '/Profile', label: '我的', iconSvg: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/></svg>' }
      ]
    }
  },
  computed: {
    isHomePage() {
      return this.$route.path === '/Home'
    },
    isLiquidGlass() {
      return this.themeStore.themeMode === 'liquidGlass'
    },
    showLogoText() {
      if (this.isMobile) return this.sidebarVisible
      return !this.isCollapse
    },
    showBottomBar() {
      return this.isMobile && this.isLiquidGlass
    },
    showSidebarLogo() {
      // 液态玻璃桌面模式下隐藏 Logo（图标 + "联系人管理"文字）
      return !(this.isLiquidGlass && !this.isMobile)
    },
    sidebarClasses() {
      if (this.isMobile) {
        return { open: this.sidebarVisible }
      }
      return { collapsed: this.isCollapse }
    },
    flatMenuItems() {
      return this.sidebarGroups.flatMap(g => g.items)
    },
    currentTitle() {
      const item = this.flatMenuItems.find(m => m.path === this.$route.path)
      if (item) return item.title
      // 不在侧边栏中的页面标题映射（如详情页）
      const pageTitles = {
        '/DetailCt': '联系人详情',
        '/DetailMatter': '事项详情',
        '/Weather': '天气'
      }
      return pageTitles[this.$route.path] || ''
    },
    userAvatar() {
      if (this.userPic) return `/uploads/${this.userPic}`
      return this.defaultAvatar || ''
    },
    layoutBgStyle() {
      // Metro 桌面端：壁纸铺在侧边栏背后，作为 backdrop-filter 采样源
      const effWallpaper = getEffectiveWallpaper()
      if (this.isLiquidGlass) return {}
      return {
        backgroundImage: `url(${effWallpaper})`,
        backgroundSize: 'cover',
        backgroundPosition: 'center',
        backgroundAttachment: 'fixed'
      }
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
      // 同步到全局主题，触发壁纸/模糊等级自动切换
      theme.isMobile = this.isMobile
      theme.isUltraSmall = window.innerWidth <= 480
      if (this.isMobile) {
        this.isCollapse = false
      }
    },
    toggleSidebar() {
      if (this.isMobile) {
        this.sidebarVisible = !this.sidebarVisible
      } else {
        this.isCollapse = !this.isCollapse
      }
    },
    goBack() {
      this.$router.back()
    },
    handleNavClick(path) {
      if (this.isMobile) {
        this.sidebarVisible = false
      }
      if (path === '/Home' && this.isActive('/Home')) {
        this.$router.go(0)
        return
      }
      if (path === '/ContactList' && this.isActive('/ContactList')) {
        this.refreshContactList()
      }
    },
    onGlobalMouseDown(e) {
      this.lastClickX = e.clientX
      this.lastClickY = e.clientY
    },
    applyOriginFromLastClick() {
      const content = this.$el && this.$el.querySelector('.metro-content')
      if (!content) return
      const cr = content.getBoundingClientRect()
      if (cr.width === 0 || cr.height === 0) return
      const ox = (this.lastClickX - cr.left) / cr.width * 100
      const oy = (this.lastClickY - cr.top) / cr.height * 100
      content.style.setProperty('--lg-origin-x', ox + '%')
      content.style.setProperty('--lg-origin-y', oy + '%')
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
      if (!file.type.startsWith('image/')) { toast.error('请选择图片文件'); return }
      if (file.size > 5 * 1024 * 1024) { toast.error('图片不能超过5MB'); return }
      try {
        const res = await api.uploadUserPic(file, this.userId)
        const data = res.data || res
        if (data.code === 200) {
          this.userPic = data.data.picName
          sessionStorage.setItem('userPic', data.data.picName)
        }
      } catch (e) { toast.error('上传失败') }
    }
  },
  watch: {
    '$route'(to, from) {
      if (this.isLiquidGlass && from) {
        this.$nextTick(() => this.applyOriginFromLastClick())
      }
    }
  },
  mounted() {
    document.addEventListener('click', this.onDocumentClick)
    document.addEventListener('mousedown', this.onGlobalMouseDown)
    this.checkScreenSize()
    window.addEventListener('resize', this.checkScreenSize)
  },
  beforeDestroy() {
    document.removeEventListener('click', this.onDocumentClick)
    document.removeEventListener('mousedown', this.onGlobalMouseDown)
    window.removeEventListener('resize', this.checkScreenSize)
  }
}
</script>

<style scoped>
.metro-layout { display: flex; height: 100vh; height: 100dvh; overflow: hidden; }

/* 侧边栏 —— UWP Acrylic 亚克力透明（Win10 1903+ 浅色/深色自适应） */
.metro-sidebar {
  width: 220px;
  background: var(--sidebar-bg-solid);
  background: rgba(var(--sidebar-acrylic-base), var(--sidebar-opacity));
  backdrop-filter: blur(var(--sidebar-blur)) saturate(140%);
  -webkit-backdrop-filter: blur(var(--sidebar-blur)) saturate(140%);
  color: var(--sidebar-text);
  display: flex; flex-direction: column;
  transition: width 0.2s cubic-bezier(0.4,0,0.2,1), background 0.3s, color 0.3s;
  flex-shrink: 0;
  border-right: 1px solid var(--sidebar-border);
  position: relative;
}
/* 自定义亚克力背景图（桌面端） */
.metro-sidebar::before {
  content: '';
  position: absolute; inset: 0;
  background-image: var(--sidebar-bg-image);
  background-size: cover;
  background-position: center;
  opacity: var(--sidebar-image-opacity);
  pointer-events: none;
  z-index: 0;
}
.metro-sidebar > * { position: relative; z-index: 1; }
.metro-sidebar.collapsed { width: 60px; }

/* 收窄模式（仅 Metro）：Logo 图标居中 */
.metro-layout:not(.is-liquid-glass) .metro-sidebar.collapsed .metro-logo {
  justify-content: center;
  padding-left: 0;
  padding-right: 0;
}

/* 收窄模式（仅 Metro）：导航项图标居中，去掉左右内边距 */
.metro-layout:not(.is-liquid-glass) .metro-sidebar.collapsed .metro-nav-item {
  justify-content: center;
  padding-left: 0;
  padding-right: 0;
}

/* 收窄模式（液态玻璃）：导航胶囊按钮居中，去掉左右内边距 */
.metro-layout.is-liquid-glass .metro-sidebar.collapsed .metro-nav-item {
  justify-content: center;
  padding-left: 0;
  padding-right: 0;
  margin-left: 8px;
  margin-right: 8px;
}

/* 液态玻璃：侧边栏改为圆角浮动卡片（移除默认右边框） */
.metro-layout.is-liquid-glass .metro-sidebar {
  border-right: none;
}

.metro-logo {
  display: flex; align-items: center; gap: 10px;
  padding: 20px 16px; border-bottom: 1px solid var(--sidebar-border);
}
.logo-icon { color: var(--sidebar-text); flex-shrink: 0; }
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
.metro-main { flex: 1; display: flex; flex-direction: column; overflow: hidden; background: var(--bg-main); transition: background 0.3s; position: relative; }

/* 顶栏 */
.metro-header {
  display: flex; align-items: center; justify-content: space-between;
  height: 52px; padding: 0 20px; background: var(--header-bg);
  border-bottom: 1px solid var(--border-color); flex-shrink: 0;
  transition: background 0.3s, border-color 0.3s;
  position: relative; z-index: 100;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.hamburger-btn {
  background: none; border: none; cursor: pointer;
  padding: 4px; color: var(--text-secondary); display: flex; align-items: center; justify-content: center;
}
.hamburger-btn:hover { color: #1a73e8; }
.back-arrow {
  font-size: 22px;
  font-weight: 600;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
.header-title { font-size: 18px; font-weight: 300; color: var(--text-primary); margin: 0; }
.header-right { display: flex; align-items: center; gap: 12px; position: relative; }

/* 用户菜单触发区 */
.header-user-menu { position: relative; }
.header-user-info {
  display: flex; align-items: center; gap: 8px;
  padding: 4px 10px; cursor: pointer; user-select: none;
  transition: background 0.15s;
}
.header-user-info:hover { background: var(--bg-card-alt); }
.menu-arrow {
  color: var(--text-muted); flex-shrink: 0; transition: transform 0.2s;
}
.menu-arrow.open { transform: rotate(180deg); }
.header-user-name { font-size: 13px; color: var(--text-secondary); }

/* 下拉菜单（浅色/深色自适应） */
.user-dropdown {
  position: absolute; top: calc(100% + 4px); right: 0;
  min-width: 170px; background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 4px 0;
  box-shadow: 0 6px 20px rgba(0,0,0,0.12);
  z-index: 1000;
  transition: background 0.3s, border-color 0.3s;
}
.dropdown-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 18px; font-size: 14px; color: var(--text-primary);
  cursor: pointer; transition: background 0.1s; white-space: nowrap;
}
.dropdown-item:hover { background: var(--bg-card-alt); }
.dropdown-item svg { flex-shrink: 0; color: var(--text-secondary); }
.dropdown-divider { height: 1px; background: var(--border-light); margin: 4px 0; }
.logout-item { color: #e74c3c; }
.logout-item:hover { background: rgba(231, 76, 60, 0.08); }
.logout-item svg { color: #e74c3c; }

/* 深色模式下拉阴影增强 */
:global(.dark-mode) .user-dropdown {
  box-shadow: 0 6px 24px rgba(0,0,0,0.5);
}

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

/* ============================================
   液态玻璃页面动画 — macOS 26 Dock 风格
   前段加速展开，后段柔和归位
   ============================================ */

.lg-page-enter-active {
  animation: lg-dock-expand 0.4s cubic-bezier(0.32, 0.72, 0, 1) both;
  transform-origin: var(--lg-origin-x, 50%) var(--lg-origin-y, 50%);
}
.lg-page-leave-active {
  animation: lg-dock-shrink 0.22s cubic-bezier(0.55, 0.06, 0.68, 0.19) both;
  transform-origin: var(--lg-origin-x, 50%) var(--lg-origin-y, 50%);
}

/* ---- 展开：前半段冲到 90%，后半段柔和到位 ---- */
@keyframes lg-dock-expand {
  0% { opacity: 0; transform: scale(0.18); }
  45% { opacity: 0.85; transform: scale(0.92); }
  100% { opacity: 1; transform: scale(1); }
}

/* ---- 收起：缩回 Dock 按钮 ---- */
@keyframes lg-dock-shrink {
  0% { opacity: 1; transform: scale(1); }
  100% { opacity: 0; transform: scale(0.2); }
}

/* 移动端 —— UWP 覆盖模式 */
@media (max-width: 768px) {
  .lg-page-enter-active {
    animation-duration: 0.3s;
  }
  .lg-page-leave-active {
    animation-duration: 0.18s;
  }
  /* 侧边栏浮动覆盖（z-index 需高于 header 的 100） */
  .metro-sidebar {
    position: fixed; top: 0; left: 0; bottom: 0;
    z-index: 110;
    transform: translateX(-100%);
    transition: transform 0.25s cubic-bezier(0.4,0,0.2,1);
  }
  .metro-sidebar.open {
    transform: translateX(0);
    box-shadow: 4px 0 20px rgba(0,0,0,0.3);
  }

  .metro-header { padding: 0 12px; }

  /* 移动端内容区底部留白：防止浏览器底部工具栏遮挡内容 */
  .metro-content {
    padding-bottom: calc(env(safe-area-inset-bottom, 0px) + 5px);
  }
}

/* ============================================
   液态玻璃底部导航栏 — fixed 悬浮，彻底脱离布局流
   ============================================ */
.bottom-tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  padding: 0 24px;
  padding-bottom: calc(env(safe-area-inset-bottom, 0px) + 14px);
  height: auto;
  z-index: 100;
  background: none;
  border: none;
  pointer-events: none;
}
.bottom-tab-bar > * {
  pointer-events: auto;
}
.bottom-tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  flex: 0 1 auto;
  min-width: 56px;
  max-width: 78px;
  padding: 8px 4px 7px;
  text-decoration: none;
  color: #999;
  transition: all 0.35s cubic-bezier(0.22, 0.61, 0.36, 1);
  -webkit-tap-highlight-color: transparent;
  border-radius: 100px;
}
.bottom-tab-item.active {
  color: var(--theme-primary);
}
.bottom-tab-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 26px;
  height: 26px;
  transition: transform 0.35s ease;
}
.bottom-tab-item.active .bottom-tab-icon {
  transform: translateY(-2px);
}
.bottom-tab-label {
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.02em;
  white-space: nowrap;
  transition: opacity 0.3s ease;
}
/* 有底部栏时内容区底部留白（避免内容被按钮遮挡） */
.has-bottom-bar .metro-content {
  padding-bottom: calc(env(safe-area-inset-bottom, 0px) + 64px);
}

/* ============================================
   液态玻璃 macOS 26 覆盖样式（仅桌面端电脑模式生效）
   ============================================ */

/* Logo 顶部留白（macOS traffic-light 空间） */
.metro-layout.is-liquid-glass .metro-logo {
  padding: 30px 16px 14px;
}
.metro-layout.is-liquid-glass .logo-text {
  font-weight: 500; letter-spacing: 0.5px;
}

/* 导航间距 */
.metro-layout.is-liquid-glass .metro-nav {
  padding: 6px 0;
}

/* 分组标题 */
.metro-layout.is-liquid-glass .sidebar-group { margin-bottom: 2px; }
.metro-layout.is-liquid-glass .sidebar-group-label {
  padding: 8px 16px 3px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.4px;
  color: var(--sidebar-text-dim);
  opacity: 0.55;
  pointer-events: none;
  user-select: none;
}

/* 导航项 — 圆角胶囊 */
.metro-layout.is-liquid-glass .metro-nav-item {
  padding: 8px 12px; margin: 1px 8px;
  border-radius: 100px;
  transition: all 0.18s cubic-bezier(0.25,0.1,0.25,1);
}
.metro-layout.is-liquid-glass .metro-nav-item:hover {
  color: var(--sidebar-text);
  background: var(--sidebar-hover);
}
.metro-layout.is-liquid-glass .metro-nav-item.active {
  color: var(--sidebar-text);
  background: var(--sidebar-active);
  font-weight: 500;
}
.metro-layout.is-liquid-glass .metro-nav-item:active {
  transform: scale(0.98);
}

/*
 * ⚠️⚠️⚠️ 严禁在此处或下方添加 .metro-header 的 backdrop-filter ⚠️⚠️⚠️
 *
 * 根因：Chrome 桌面端合成器无法正确处理标题栏 blur 采样下方玻璃卡片。
 * 症状：标题栏出现横向光效遮挡、矩形模糊透明块。
 * 任何 blur 值（50px/24px/12px/10px）均会触发。
 * 多次在此处通过 .metro-layout.is-liquid-glass .metro-header
 * 注入 blur(10px) 导致问题复发。全局 CSS 已在
 * html.theme-liquid-glass .metro-header 处永久移除 backdrop-filter。
 *
 * 如需标题栏玻璃效果，只能通过 background 半透明度 + body 渐变背景实现。
 */
</style>
