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
          <router-link v-for="item in group.items" :key="item.path || item.title" :to="item.action ? '' : (item.path || '')"
            class="metro-nav-item" :class="{ active: isActive(item.path) }" :title="item.title"
            @click="handleNavClick(item)">
            <span class="nav-icon">
              <svg v-if="item.icon==='home'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
              <svg v-else-if="item.icon==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
              <svg v-else-if="item.icon==='add'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/><line x1="19" y1="2" x2="19" y2="8" /><line x1="16" y1="5" x2="22" y2="5" /></svg>
              <svg v-else-if="item.icon==='block'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
              <svg v-else-if="item.icon==='bell'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>
              <svg v-else-if="item.icon==='list'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="9" y1="9" x2="15" y2="9"/><line x1="9" y1="13" x2="15" y2="13"/><line x1="9" y1="17" x2="13" y2="17"/></svg>
              <svg v-else-if="item.icon==='add-doc'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="12" y1="8" x2="12" y2="16"/><line x1="8" y1="12" x2="16" y2="12"/></svg>
              <svg v-else-if="item.icon==='settings'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 01-2.83 2.83l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09a1.65 1.65 0 00-1.08-1.51 1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09a1.65 1.65 0 001.51-1.08 1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 012.83-2.83l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001.08 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1.08z"/></svg>
              <svg v-else-if="item.icon==='weather'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>
              <svg v-else-if="item.icon==='search'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="8.5"/><line x1="21" y1="21" x2="18" y2="18" stroke-linecap="round"/></svg>
              <svg v-else-if="item.icon==='calendar'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
            </span>
            <span v-show="showLogoText" class="nav-label">{{ item.title }}</span>
          </router-link>
        </div>
      </nav>
      <!-- Metro：平铺导航 -->
      <nav v-else class="metro-nav">
        <router-link v-for="item in menuItems" :key="item.path || item.title" :to="item.action ? '' : (item.path || '')"
          class="metro-nav-item" :class="{ active: isActive(item.path) }" :title="item.title"
          @click="handleNavClick(item)">
          <span class="nav-icon">
            <svg v-if="item.icon==='home'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
            <svg v-else-if="item.icon==='contacts'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='add'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/><line x1="19" y1="2" x2="19" y2="8" /><line x1="16" y1="5" x2="22" y2="5" /></svg>
            <svg v-else-if="item.icon==='block'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>
            <svg v-else-if="item.icon==='bell'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M18 8a6 6 0 00-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 01-3.4 0"/></svg>
            <svg v-else-if="item.icon==='list'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="9" y1="9" x2="15" y2="9"/><line x1="9" y1="13" x2="15" y2="13"/><line x1="9" y1="17" x2="13" y2="17"/></svg>
            <svg v-else-if="item.icon==='add-doc'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2"/><line x1="12" y1="8" x2="12" y2="16"/><line x1="8" y1="12" x2="16" y2="12"/></svg>
            <svg v-else-if="item.icon==='settings'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 01-2.83 2.83l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09a1.65 1.65 0 00-1.08-1.51 1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09a1.65 1.65 0 001.51-1.08 1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 012.83-2.83l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001.08 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1.08z"/></svg>
            <svg v-else-if="item.icon==='weather'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>
            <svg v-else-if="item.icon==='search'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="8.5"/><line x1="21" y1="21" x2="18" y2="18" stroke-linecap="round"/></svg>
            <svg v-else-if="item.icon==='calendar'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
          </span>
          <span v-show="showLogoText" class="nav-label">{{ item.title }}</span>
          <span v-if="isActive(item.path)" class="nav-indicator"></span>
        </router-link>
      </nav>

    </aside>

    <!-- 主区域 -->
    <div class="metro-main">
      <header class="metro-header">
        <!-- 标题栏与编辑栏交换动画容器 -->
        <Transition name="header-content" mode="out-in">
          <!-- 正常标题栏 -->
          <div v-if="!(isHomePage && homeEditState.editMode)" key="normal" class="header-inner">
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
                <svg v-if="isLiquidGlass" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
                  <rect x="3" y="3" width="18" height="18" rx="3"/>
                  <line x1="10" y1="3" x2="10" y2="21"/>
                  <line x1="4" y1="9" x2="9" y2="9"/>
                  <line x1="4" y1="15" x2="9" y2="15"/>
                </svg>
                <svg v-else width="20" height="20" viewBox="0 0 20 20" fill="none">
                  <line x1="3" y1="5" x2="17" y2="5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                  <line x1="3" y1="10" x2="17" y2="10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                  <line x1="3" y1="15" x2="17" y2="15" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                </svg>
              </button>
              <h1 class="header-title" v-longpress="onTitleLongPress">{{ currentTitle }}</h1>
            </div>
            <div class="header-right">
              <Transition name="right-bar" mode="out-in">
                <!-- 手机模式 + 详情/添加页 + 表单已修改 → 显示圆形保存按钮 -->
                <div v-if="isMobile && (isDetailCtPage || isAddNewCtPage || isDetailMatterPage || isAddMatterPage) && detailFormBar.isDirty" key="save" class="right-bar-save">
                  <button class="hamburger-btn" @click="detailFormBar.saveHandler && detailFormBar.saveHandler()" title="更新">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="20 6 9 17 4 12"/>
                    </svg>
                  </button>
                </div>
                <!-- 正常模式 → 显示所有工具栏按钮 -->
                <div v-else key="normal" class="right-bar-normal">
                  <!-- ① Spotlight 搜索 -->
                  <button class="header-tool-btn" @click="openSpotlight" title="搜索 (Ctrl+K)">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                  </button>
                  <!-- ② 天气小标签 -->
                  <button class="header-tool-btn weather-tool" @click="$router.push('/Weather')" title="查看天气">
                    <span v-if="weatherLoading" class="weather-dot"></span>
                    <template v-else><span class="wt-icon" v-html="weatherIcon"></span><span class="wt-temp">{{ weatherTemp }}</span></template>
                  </button>
                  <!-- ③ 暗色模式开关 -->
                  <button class="header-tool-btn dark-toggle-btn" @click="toggleDarkMode" :title="isDark ? '切换亮色模式' : '切换暗色模式'">
                    <svg v-if="isDark" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/></svg>
                    <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
                  </button>
                  <!-- ④ 通知铃铛 -->
                  <button class="header-tool-btn notif-bell" :class="{ 'has-badge': upcomingCount > 0 }" @click="$router.push('/NotificationCenter')" title="通知中心">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>
                    <span v-if="upcomingCount > 0" class="notif-count">{{ upcomingCount > 99 ? '99+' : upcomingCount }}</span>
                  </button>
                  <!-- 用户菜单 -->
                  <div class="header-user-menu" ref="userMenuRef">
                    <div class="header-user-info" @click="toggleUserMenu">
                      <img :src="userAvatar" class="avatar avatar-sm" alt="头像" @error="e => e.target.src = defaultAvatar" />
                      <span class="header-user-name">{{ userId }}</span>
                      <svg class="menu-arrow" :class="{ open: showUserMenu }" width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="6 9 12 15 18 9"/></svg>
                    </div>
                  </div>
                  <Teleport to="body">
                    <transition name="menu-drop">
                      <div v-if="showUserMenu" class="user-dropdown" @click.stop :style="dropdownPosition">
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
                  </Teleport>
                  <input ref="userFileInput" type="file" accept="image/*" style="display:none;" @change="handleUserPicUpload" />
                </div>
              </Transition>
            </div>
          </div>
          <!-- 编辑模式工具栏（替换标题栏） -->
          <div v-else key="edit" class="header-inner header-edit-bar">
            <div class="heb-left">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
              <span v-if="!isMobile">编辑模式</span>
            </div>
            <div class="heb-actions">
              <button class="btn btn-sm heb-btn" @click="homeEditState.showAddPanel = !homeEditState.showAddPanel">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                <span>添加</span>
              </button>
              <button class="btn btn-sm heb-btn heb-reset" @click="resetCurrentModeLayout">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="1 4 1 10 7 10"/><path d="M3.51 15a9 9 0 1 0 2.13-9.36L1 10"/></svg>
                <span>恢复默认</span>
              </button>
              <button class="btn btn-sm heb-btn heb-done" @click="homeEditState.editMode = false; homeEditState.showAddPanel = false; homeEditState.activeSettingsId = null">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="20 6 9 17 4 12"/></svg>
                <span>完成</span>
              </button>
            </div>
          </div>
        </Transition>
      </header>

      <!-- 手机端浮动多选操作栏（从大标题栏下方弹出，悬浮覆盖） -->
      <Transition name="batch-slide">
        <div v-if="multiSelectBar.visible" class="layout-batch-float">
          <div class="lbf-left">
            <input
              type="checkbox"
              :checked="multiSelectBar.allSelected"
              @change="multiSelectBar.onToggleAll && multiSelectBar.onToggleAll()"
            />
            <span class="lbf-count">已选 <b>{{ multiSelectBar.selectedCount }}</b></span>
          </div>
          <div class="lbf-actions">
            <template v-for="(action, idx) in multiSelectBar.actions" :key="idx">
              <button
                v-if="action.condition !== false"
                :class="['btn', 'btn-sm', action.variant || 'btn-secondary', { 'action-desktop-only': action.desktopOnly }]"
                @click="action.handler"
              ><span v-if="action.icon" v-html="action.icon"></span> {{ action.label }}</button>
            </template>
            <button class="btn btn-secondary btn-sm lbf-close" @click="multiSelectBar.onExit && multiSelectBar.onExit()">✕</button>
          </div>
        </div>
      </Transition>

      <main class="metro-content">
        <router-view v-slot="{ Component }">
          <transition
            :name="transitionName"
            :mode="transitionMode"
          >
            <component :is="Component" :key="$route.fullPath" />
          </transition>
        </router-view>
      </main>

      <!-- 液态玻璃手机模式底部导航栏 -->
      <nav v-if="showBottomBar" class="bottom-tab-bar" ref="tabBarRef"
        :class="{ 'is-dragging': isDragging }"
        @touchstart="onBarTouchStart"
        @touchmove.prevent="onBarTouchMove"
        @touchend="onBarTouchEnd"
      >
        <span
          class="tab-capsule"
          :class="{ 'capsule-pop': capsulePop || isDragging }"
          :style="{ left: capsuleLeft + 'px' }"
        ></span>
        <router-link
          v-for="(item, idx) in bottomTabItems"
          :key="item.path"
          :to="item.path"
          class="bottom-tab-item"
          :class="{ active: isActive(item.path), 'drag-hover': dragIdx === idx }"
          @click="handleNavClick(item)"
          ref="tabItems"
        >
          <span class="bottom-tab-icon" v-html="item.iconSvg"></span>
          <span class="bottom-tab-label">{{ item.label }}</span>
        </router-link>
      </nav>
    </div>
    <ToastContainer />
    <SpotlightSearch :visible="spotlightVisible" :userId="userId" @close="spotlightVisible = false" ref="spotlightRef" />
  </div>
</template>

<script>
import api from '../api'
import { theme, getEffectiveWallpaper, clearUserTheme, loadUserSettings } from '../store/theme'
import { toast } from '../utils/toast'
import { confirm } from '../utils/confirm'
import ToastContainer from '../components/ToastContainer.vue'
import { getWeatherIcon } from '../utils/weatherIcons'
import { multiSelectState } from '../store/multiSelect'
import { detailFormState } from '../store/detailForm'
import { widgets as ws, resetLayoutForMode } from '../store/widgets'
import SpotlightSearch from '../components/SpotlightSearch.vue'
import { requestPermission, checkAndNotify, checkBirthdayNotify, cleanupNotifiedIds } from '../utils/notification'
import { hapticLight, hapticMedium, hapticClear } from '../utils/haptic'
import { setupKeyboardShortcuts } from '../composables/useKeyboardShortcuts'
import longpress from '../directives/longpress'

export default {
  directives: { longpress },
  name: 'LayoutView',
  components: { ToastContainer, SpotlightSearch },
  data() {
    return {
      userId: '',
      userPic: '',
      isCollapse: false,
      showUserMenu: false,
      dropdownPosition: {},
      isMobile: false,
      sidebarVisible: false,
      lastClickX: 0,
      lastClickY: 0,
      themeStore: theme,
      // Spotlight 高级搜索
      spotlightVisible: false,
      // 天气
      weatherIcon: '',
      weatherTemp: '',
      weatherLoading: false,
      // 通知轮询清理函数
      _pollCleanup: null,
      // 待办事项计数
      upcomingCount: 0,
      // 组件是否已销毁（防止定时器在销毁后继续执行）
      _isDestroyed: false,
      // 底部栏胶囊动画
      capsuleLeft: 0,
      capsulePop: false,
      isDragging: false,
      dragIdx: -1,
      dragStartX: 0,
      menuItems: [
        { path: '/Home', title: '开始', icon: 'home' },
        { path: '/Weather', title: '天气', icon: 'weather' },
        { path: '/ContactList', title: '联系人列表', icon: 'contacts' },
        { path: '/AddNewCt', title: '添加联系人', icon: 'add' },
        { path: '/BlackCtList', title: '黑名单', icon: 'block' },
        { path: '/Matter', title: '事项列表', icon: 'list' },
        { path: '/AddMatter', title: '添加事项', icon: 'add-doc' },
        { path: '/NotificationCenter', title: '通知中心', icon: 'bell' },
        { path: '/Profile', title: '账户设置', icon: 'settings' }
      ],
      sidebarGroups: [
        {
          label: '常用',
          items: [
            { path: '/Home', title: '开始', icon: 'home' },
            { path: '#spotlight', title: '搜索', icon: 'search', action: 'spotlight' },
            { path: '/Weather', title: '天气', icon: 'weather' }
          ]
        },
        {
          label: '联系人',
          items: [
            { path: '/ContactList', title: '联系人列表', icon: 'contacts' },
            { path: '/AddNewCt', title: '添加联系人', icon: 'add' },
            { path: '/BlackCtList', title: '黑名单', icon: 'block' }
          ]
        },
        {
          label: '事项',
          items: [
            { path: '/Matter', title: '事项列表', icon: 'list' },
            { path: '/AddMatter', title: '添加事项', icon: 'add-doc' },
            { path: '/Calendar', title: '日历视图', icon: 'calendar' }
          ]
        },
        {
          label: '其他',
          items: [
            { path: '/NotificationCenter', title: '通知中心', icon: 'bell' },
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
    isDetailCtPage() {
      return this.$route.path === '/DetailCt'
    },
    isAddNewCtPage() {
      return this.$route.path === '/AddNewCt'
    },
    isDetailMatterPage() {
      return this.$route.path === '/DetailMatter'
    },
    isAddMatterPage() {
      return this.$route.path === '/AddMatter'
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
    multiSelectBar() {
      return multiSelectState
    },
    homeEditState() {
      return ws
    },
    detailFormBar() {
      return detailFormState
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
        '/MatterTimeline': '事项时间线',
        '/Weather': '天气',
        '/NotificationCenter': '通知中心'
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
    },
    isDark() {
      return theme.darkMode
    },
    transitionName() {
      if (this.isMobile && this.$route.path === '/NotificationCenter') return 'notif-ios'
      return this.isLiquidGlass ? 'lg-page' : 'metro-slide'
    },
    transitionMode() {
      return 'out-in'
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId') || ''
    this.userPic = sessionStorage.getItem('userPic') || ''
    if (!this.userId) this.$router.push('/Login')
    // 页面刷新时重新从服务端拉取账户设置（保持多设备同步）
    if (this.userId) loadUserSettings(this.userId)
    this.fetchUpcoming()
    this.fetchWeather()
    // 启动事项提醒轮询（每60秒检查一次）
    this.startMatterPolling()
  },
  methods: {
    isActive(path) { return path ? this.$route.path === path : false },
    updateCapsule() {
      if (!this.showBottomBar) return
      this.$nextTick(() => {
        const bar = this.$refs.tabBarRef
        if (!bar) return
        const idx = this.bottomTabItems.findIndex(i => i.path === this.$route.path)
        if (idx === -1) return
        const items = bar.querySelectorAll('.bottom-tab-item')
        if (!items[idx]) return
        const barRect = bar.getBoundingClientRect()
        const itemRect = items[idx].getBoundingClientRect()
        this.capsuleLeft = itemRect.left - barRect.left + itemRect.width / 2 - 38
      })
    },
    animateCapsule() {
      this.capsulePop = true
      setTimeout(() => {
        this.updateCapsule()
        setTimeout(() => {
          this.capsulePop = false
        }, 350)
      }, 120)
    },
    // ===== 触摸拖拽胶囊 =====
    onBarTouchStart(e) {
      const t = e.touches[0]
      this.dragStartX = t.clientX
      this.dragIdx = -1
    },
    onBarTouchMove(e) {
      const t = e.touches[0]
      if (Math.abs(t.clientX - this.dragStartX) < 10) return
      if (!this.isDragging) {
        this.isDragging = true
        this.capsulePop = false
      }
      const bar = this.$refs.tabBarRef
      if (!bar) return
      const barRect = bar.getBoundingClientRect()
      this.capsuleLeft = t.clientX - barRect.left - 38
      this.dragIdx = this.getDragIndex(t.clientX, barRect)
    },
    onBarTouchEnd(e) {
      if (!this.isDragging) {
        this.dragIdx = -1
        return
      }
      this.isDragging = false
      // 阻止拖拽后的 click 事件，跳过 animateCapsule 避免折返
      this._dragJustEnded = true
      this._skipAnimate = true
      setTimeout(() => { this._dragJustEnded = false; this._skipAnimate = false }, 100)
      const bar = this.$refs.tabBarRef
      if (!bar) return
      if (this.dragIdx >= 0 && this.dragIdx < this.bottomTabItems.length) {
        const target = this.bottomTabItems[this.dragIdx]
        // 直接用拖拽目标按钮算位置，不等路由异步
        const bar2 = this.$refs.tabBarRef
        if (bar2) {
          const items = bar2.querySelectorAll('.bottom-tab-item')
          if (items[this.dragIdx]) {
            const barRect2 = bar2.getBoundingClientRect()
            const r = items[this.dragIdx].getBoundingClientRect()
            this.capsuleLeft = r.left - barRect2.left + r.width / 2 - 38
          }
        }
        this.$router.push(target.path)
      }
      this.dragIdx = -1
    },
    getDragIndex(clientX, barRect) {
      const items = this.$refs.tabBarRef.querySelectorAll('.bottom-tab-item')
      let best = 0, bestDist = Infinity
      for (let i = 0; i < items.length; i++) {
        const r = items[i].getBoundingClientRect()
        const cx = r.left + r.width / 2
        const dist = Math.abs(clientX - cx)
        if (dist < bestDist) { bestDist = dist; best = i }
      }
      return best
    },
    checkScreenSize() {
      this.isMobile = window.innerWidth < 768
      // 同步到全局主题，触发壁纸/模糊等级自动切换
      theme.isMobile = this.isMobile
      theme.isUltraSmall = window.innerWidth <= 480
      if (this.isMobile) {
        this.isCollapse = false
      }
      this.$nextTick(() => this.updateCapsule())
    },
    toggleSidebar() {
      if (this.isMobile) {
        this.sidebarVisible = !this.sidebarVisible
      } else {
        this.isCollapse = !this.isCollapse
      }
    },
    resetCurrentModeLayout() {
      confirm.show({
        message: '恢复默认布局将清除当前所有自定义排列，确定继续吗？',
        title: '恢复默认',
        type: 'warning'
      }).then(ok => {
        if (!ok) return
        resetLayoutForMode(this.isMobile)
        toast.success('布局已恢复默认')
      })
    },
    goBack(e) {
      // 移动端移除按钮焦点，避免 :focus-visible 轮廓残留
      if (e && e.currentTarget) {
        e.currentTarget.blur()
      }
      this.$router.back()
    },
    handleNavClick(item) {
      if (item.action === 'spotlight') { this.openSpotlight(); return }
      const path = typeof item === 'string' ? item : item.path
      if (this._dragJustEnded) return
      // 触觉反馈：底部标签切换
      if (this.isMobile && this.showBottomBar) hapticLight()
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
    onGlobalKeydown(e) {
      // Ctrl+K / Cmd+K 打开 Spotlight 搜索
      if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
        e.preventDefault()
        this.openSpotlight()
      }
      // Esc 关闭 Spotlight
      if (e.key === 'Escape' && this.spotlightVisible) {
        this.spotlightVisible = false
      }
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
      if (!this.showUserMenu) {
        // 先算位置再显示，避免菜单从 (0,0) 飞上来
        const menuEl = this.$refs?.userMenuRef
        if (menuEl) {
          const rect = menuEl.getBoundingClientRect()
          this.dropdownPosition = {
            position: 'fixed',
            top: (rect.bottom + 10) + 'px',
            right: (window.innerWidth - rect.right) + 'px',
            zIndex: 1001
          }
        }
        this.showUserMenu = true
      } else {
        this.showUserMenu = false
        this.dropdownPosition = {}
      }
    },
    triggerAvatarUpload() {
      this.showUserMenu = false
      this.dropdownPosition = {}
      this.$nextTick(() => { this.$refs.userFileInput.click() })
    },
    goToProfile() {
      this.showUserMenu = false
      this.dropdownPosition = {}
      if (this.$route.path !== '/Profile') {
        this.$router.push('/Profile')
      }
    },
    onDocumentClick(e) {
      const trigger = this.$refs?.userMenuRef
      const dropdown = document.querySelector('.user-dropdown')
      if (trigger && !trigger.contains(e.target) && dropdown && !dropdown.contains(e.target)) {
        this.showUserMenu = false
        this.dropdownPosition = {}
      }
    },
    // ====== 待办事项 ======
    async fetchUpcoming() {
      const currentUserId = sessionStorage.getItem('userId')
      if (!currentUserId || this._isDestroyed) return
      try {
        const res = await api.getUpcomingMatters(currentUserId)
        if (res.code === 200) {
          const matters = res.data || []
          this.upcomingCount = matters.length
          // 每次获取后检查是否需要发送通知
          checkAndNotify(matters, currentUserId)
        }
      } catch (e) { /* ignore */ }
    },
    /** 获取近期生日的联系人和通知 */
    async fetchBirthdays() {
      const currentUserId = sessionStorage.getItem('userId')
      if (!currentUserId || this._isDestroyed) return
      try {
        const res = await api.getUpcomingBirthdays(currentUserId)
        if (res.code === 200) {
          const birthdays = (res.data || []).map(b => ({
            ...b,
            _days: parseInt(b.ctAd) || 0
          }))
          checkBirthdayNotify(birthdays)
        }
      } catch (e) { /* ignore */ }
    },
    /** 启动定时轮询：先请求通知权限，然后每60秒检查一次 */
    startMatterPolling() {
      // 请求通知权限
      requestPermission()
      // 清理过期记录
      cleanupNotifiedIds()
      // 立即执行一次事项 + 生日检查
      this.fetchUpcoming()
      this.fetchBirthdays()
      // 每60秒轮询一次
      const timer = setInterval(() => {
        this.fetchUpcoming()
        this.fetchBirthdays()
      }, 60 * 1000)
      this._pollCleanup = () => {
        clearInterval(timer)
      }
    },

    // ====== 天气小标签 ======
    async fetchWeather() {
      const currentUserId = sessionStorage.getItem('userId')
      if (!currentUserId) return
      this.weatherLoading = true
      try {
        // 使用与 Home/Weather 页面相同的缓存键，避免重复API调用
        const cacheKey = 'weatherCache___auto__'
        const cached = this._getWeatherCache(cacheKey)
        if (cached) {
          this._applyWeatherData(cached.raw)
          return
        }
        const res = await api.getWeather()
        const data = res.data || res
        if (data.forecast && data.forecast.length > 0) {
          const forecastArr = data.forecast || []
          this._setWeatherCache(cacheKey, forecastArr)
          this._applyWeatherData(forecastArr)
        }
      } catch (e) { /* 静默失败 */ }
      finally { this.weatherLoading = false }
    },
    _getWeatherCache(key) {
      try {
        const raw = localStorage.getItem(key)
        if (!raw) return null
        const data = JSON.parse(raw)
        if (Date.now() - data.time > 60 * 60 * 1000) return null
        return data
      } catch (e) { return null }
    },
    _setWeatherCache(key, rawForecast) {
      try {
        localStorage.setItem(key, JSON.stringify({
          raw: rawForecast, time: Date.now()
        }))
      } catch (e) { /* ignore */ }
    },
    _applyWeatherData(forecastArr) {
      if (!forecastArr || forecastArr.length === 0) return
      const today = forecastArr[0]
      const desc = today.dayDesc || ''
      const isMetro = this.themeStore.themeMode !== 'liquidGlass'
      this.weatherIcon = getWeatherIcon(desc, isMetro)
      this.weatherTemp = (today.dayTemp || '--') + '°'
    },

    // ====== Spotlight 高级搜索 ======
    openSpotlight() {
      this.spotlightVisible = true
    },
    closeSpotlight() {
      this.spotlightVisible = false
    },

    // ====== 暗色模式 ======
    toggleDarkMode() {
      theme.darkMode = !theme.darkMode
    },

    onTitleLongPress() {
      if (this.isMobile) {
        this.$router.push('/NotificationCenter')
      }
    },
    handleLogout() {
      clearUserTheme()
      sessionStorage.clear()
      // 使用硬跳转，彻底销毁 JS 运行状态（包括所有残留的 setInterval 定时器）
      window.location.href = '/Login'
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
        if (res.code === 200) {
          this.userPic = res.data.picName
          sessionStorage.setItem('userPic', res.data.picName)
        }
      } catch (e) { toast.error('上传失败') }
    }
  },
  watch: {
    '$route'(to, from) {
      if (this.isLiquidGlass && from) {
        this.$nextTick(() => this.applyOriginFromLastClick())
      }
      if (this.showBottomBar && from && !this._skipAnimate) {
        this.animateCapsule()
      }
    },
    // 主题切换时重新处理标题栏天气图标（从缓存读取，无需网络请求）
    'themeStore.themeMode'() {
      const cached = this._getWeatherCache('weatherCache___auto__')
      if (cached && cached.raw) {
        this._applyWeatherData(cached.raw)
      }
    }
  },
  mounted() {
    document.addEventListener('click', this.onDocumentClick)
    document.addEventListener('mousedown', this.onGlobalMouseDown)
    document.addEventListener('keydown', this.onGlobalKeydown)
    this.checkScreenSize()
    window.addEventListener('resize', this.checkScreenSize)
    this.$nextTick(() => this.updateCapsule())

    // ── 初始化全局快捷键 ──
    this._shortcutsCleanup = setupKeyboardShortcuts({
      onNewContact: () => {
        if (this.userId) this.$router.push('/AddNewCt')
      },
      onSearchFocus: () => this.openSpotlight()
    })
  },
  beforeUnmount() {
    this._isDestroyed = true
    document.removeEventListener('click', this.onDocumentClick)
    document.removeEventListener('mousedown', this.onGlobalMouseDown)
    document.removeEventListener('keydown', this.onGlobalKeydown)
    window.removeEventListener('resize', this.checkScreenSize)
    // 停止事项提醒轮询
    if (this._pollCleanup) {
      this._pollCleanup()
      this._pollCleanup = null
    }
    // 清理全局快捷键
    if (this._shortcutsCleanup) {
      this._shortcutsCleanup()
    }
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
  border-radius: 6px;
  transition: color 0.15s ease, background 0.15s ease;
}
/* 仅在支持真正 hover 的设备（鼠标）上启用悬停效果，避免移动端触摸后粘滞 */
@media (hover: hover) {
  .hamburger-btn:hover { color: var(--theme-primary); background: var(--bg-card-alt); }
}
/* 移动端触摸反馈：按压时变色，松开后自动恢复 */
.hamburger-btn:active {
  color: var(--theme-primary);
  background: var(--bg-card-alt);
  transition: color 0.06s ease, background 0.06s ease;
}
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

/* ── 标题栏内部容器（正常内容 / 编辑栏共用） ── */
.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 100%;
}
/* 编辑模式工具栏（嵌入标题栏内，与标题栏同高同宽同圆角） */
.header-edit-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  height: 100%;
}
/* ── 标题栏内容交换动画 ── */
/* 旧内容向上收缩消失 → 新内容从顶部释放展开（全在 header 52px 框内完成） */
.header-content-enter-active,
.header-content-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  display: flex;
  align-items: center;
  padding: 0 20px;
  max-height: 52px;
  overflow: hidden;
}
.header-content-leave-to {
  max-height: 0;
  opacity: 0;
  padding-top: 0;
  padding-bottom: 0;
}
.header-content-enter-from {
  max-height: 0;
  opacity: 0;
  padding-top: 0;
  padding-bottom: 0;
}
.header-content-enter-to {
  max-height: 52px;
  opacity: 1;
}
/* 移动端标题栏内边距适配 */
@media (max-width: 767px) {
  .header-content-enter-active,
  .header-content-leave-active {
    padding: 0 12px;
  }
}

/* ── 标题栏右侧按钮交换动画（保存按钮 ↔ 正常工具栏） ── */
.right-bar-enter-active,
.right-bar-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}
.right-bar-enter-from {
  opacity: 0;
  transform: scale(0.85);
}
.right-bar-leave-to {
  opacity: 0;
  transform: scale(0.85);
}
.right-bar-normal,
.right-bar-save {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* ============================================
   手机端浮动多选操作栏 — 从大标题栏下方弹出
   ============================================ */
.layout-batch-float {
  display: none;
  z-index: 90;
}
@media (max-width: 767px) {
  .layout-batch-float {
    display: flex;
    align-items: center;
    justify-content: space-between;
    position: fixed;
    top: 52px;
    left: 0;
    right: 0;
    padding: 10px 16px;
    background: var(--bg-card);
    border-bottom: 1px solid var(--border-color);
    box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  }
}
/* 桌面端：浮动多选栏，脱离文档流，按钮左排列 */
@media (min-width: 768px) {
  .layout-batch-float {
    display: flex;
    align-items: center;
    position: absolute;
    top: 52px;
    left: 0;
    right: 0;
    z-index: 90;
    padding: 10px 16px;
    gap: 14px;
    flex-wrap: wrap;
    background: var(--bg-card);
    border-bottom: 1px solid var(--border-color);
    box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  }
  .layout-batch-float .lbf-left {
    flex-shrink: 0;
    min-width: 80px;
  }
}
.lbf-left {
  display: flex;
  align-items: center;
  gap: 10px;
}
.lbf-left input[type="checkbox"] {
  width: 20px;
  height: 20px;
  accent-color: var(--theme-primary, #1a73e8);
  cursor: pointer;
}
.lbf-count {
  font-size: 13px;
  color: var(--text-primary);
  white-space: nowrap;
}
.lbf-count b {
  font-weight: 600;
}
.lbf-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}
.lbf-close {
  min-width: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
/* 电脑模式隐藏 ✕，显示"取消选择"按钮；手机模式相反 */
@media (min-width: 768px) {
  .lbf-close { display: none; }
  .action-desktop-only { display: inline-flex; }
}
@media (max-width: 767px) {
  .action-desktop-only { display: none; }
}
/* 液态玻璃适配 - 桌面端 */
@media (min-width: 768px) {
  .theme-liquid-glass .layout-batch-float {
    top: 72px;
    left: 14px;
    right: 14px;
    border-radius: 999px;
    gap: 14px;
    flex-wrap: wrap;
    background: rgba(255,255,255,calc(0.35 * var(--glass-opacity-scale))) !important;
    backdrop-filter: blur(calc(24px * var(--glass-blur-scale))) saturate(200%);
    -webkit-backdrop-filter: blur(calc(24px * var(--glass-blur-scale))) saturate(200%);
    border: 1px solid transparent;
    background-clip: padding-box;
    box-shadow:
      0 6px 28px rgba(0,0,0,0.07),
      0 2px 6px rgba(0,0,0,0.035),
      inset 0 1px 0 rgba(255,255,255,0.75),
      inset 0 -1px 0 rgba(0,0,0,0.02);
    padding: 10px 16px;
    margin: 0;
    will-change: transform;
  }
  /* 渐变边框 */
  .theme-liquid-glass .layout-batch-float::before {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: inherit;
    padding: 1px;
    background: linear-gradient(
      150deg,
      rgba(255,255,255,0.85) 0%,
      rgba(255,255,255,0.4) 25%,
      rgba(255,255,255,0.06) 50%,
      rgba(0,0,0,0.05) 75%,
      rgba(0,0,0,0.12) 100%
    );
    -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    -webkit-mask-composite: xor;
    mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    mask-composite: exclude;
    pointer-events: none;
    z-index: 1;
  }
  /* 顶部镜面反射光 */
  .theme-liquid-glass .layout-batch-float::after {
    content: '';
    position: absolute;
    top: 3px;
    left: 16px;
    right: 16px;
    height: 11px;
    border-radius: 50%;
    background: radial-gradient(
      ellipse at 50% 0%,
      rgba(255,255,255,0.45) 0%,
      rgba(255,255,255,0.1) 40%,
      transparent 65%
    );
    pointer-events: none;
    z-index: 2;
  }
  /* 内容需要高于伪元素 */
  .theme-liquid-glass .layout-batch-float > * {
    position: relative;
    z-index: 3;
  }
  .theme-liquid-glass.dark-mode .layout-batch-float {
    background: rgba(24,24,28,0.55) !important;
    box-shadow:
      0 4px 20px rgba(0,0,0,0.2),
      0 1px 3px rgba(0,0,0,0.1),
      inset 0 1px 0 rgba(255,255,255,0.03),
      inset 0 -1px 0 rgba(0,0,0,0.2);
  }
  .theme-liquid-glass.dark-mode .layout-batch-float::before {
    background: linear-gradient(
      150deg,
      rgba(255,255,255,0.08) 0%,
      rgba(255,255,255,0.03) 25%,
      rgba(255,255,255,0.005) 50%,
      rgba(0,0,0,0.15) 75%,
      rgba(0,0,0,0.35) 100%
    );
  }
  .theme-liquid-glass.dark-mode .layout-batch-float::after {
    background: radial-gradient(
      ellipse at 50% 0%,
      rgba(255,255,255,0.04) 0%,
      transparent 65%
    );
  }
  /* 多选栏内的按钮风格 */
  .theme-liquid-glass .layout-batch-float .btn-sm {
    padding: 6px 14px;
    font-size: 12px;
    min-height: 32px;
  }
}

/* 液态玻璃适配（仅移动端） */
@media (max-width: 767px) {
  .theme-liquid-glass .layout-batch-float {
    top: 66px !important;
    left: 14px;
    right: 14px;
    border-radius: 999px;
    background: rgba(255,255,255,calc(0.35 * var(--glass-opacity-scale))) !important;
    backdrop-filter: blur(calc(24px * var(--glass-blur-scale))) saturate(200%);
    -webkit-backdrop-filter: blur(calc(24px * var(--glass-blur-scale))) saturate(200%);
    border: 1px solid transparent;
    background-clip: padding-box;
    box-shadow:
      0 6px 28px rgba(0,0,0,0.07),
      0 2px 6px rgba(0,0,0,0.035),
      inset 0 1px 0 rgba(255,255,255,0.75),
      inset 0 -1px 0 rgba(0,0,0,0.02);
    padding: 10px 16px;
    margin: 0 0 8px 0;
    will-change: transform;
  }
  /* 渐变边框 */
  .theme-liquid-glass .layout-batch-float::before {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: inherit;
    padding: 1px;
    background: linear-gradient(
      150deg,
      rgba(255,255,255,0.85) 0%,
      rgba(255,255,255,0.4) 25%,
      rgba(255,255,255,0.06) 50%,
      rgba(0,0,0,0.05) 75%,
      rgba(0,0,0,0.12) 100%
    );
    -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    -webkit-mask-composite: xor;
    mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    mask-composite: exclude;
    pointer-events: none;
    z-index: 1;
  }
  /* 顶部镜面反射光 */
  .theme-liquid-glass .layout-batch-float::after {
    content: '';
    position: absolute;
    top: 3px;
    left: 16px;
    right: 16px;
    height: 11px;
    border-radius: 50%;
    background: radial-gradient(
      ellipse at 50% 0%,
      rgba(255,255,255,0.45) 0%,
      rgba(255,255,255,0.1) 40%,
      transparent 65%
    );
    pointer-events: none;
    z-index: 2;
  }
  /* 内容需要高于伪元素 */
  .theme-liquid-glass .layout-batch-float > * {
    position: relative;
    z-index: 3;
  }
  .theme-liquid-glass.dark-mode .layout-batch-float {
    background: rgba(24,24,28,0.55) !important;
    box-shadow:
      0 4px 20px rgba(0,0,0,0.2),
      0 1px 3px rgba(0,0,0,0.1),
      inset 0 1px 0 rgba(255,255,255,0.03),
      inset 0 -1px 0 rgba(0,0,0,0.2);
  }
  .theme-liquid-glass.dark-mode .layout-batch-float::before {
    background: linear-gradient(
      150deg,
      rgba(255,255,255,0.08) 0%,
      rgba(255,255,255,0.03) 25%,
      rgba(255,255,255,0.005) 50%,
      rgba(0,0,0,0.15) 75%,
      rgba(0,0,0,0.35) 100%
    );
  }
  .theme-liquid-glass.dark-mode .layout-batch-float::after {
    background: radial-gradient(
      ellipse at 50% 0%,
      rgba(255,255,255,0.04) 0%,
      transparent 65%
    );
  }
  @media (max-width: 480px) {
    .theme-liquid-glass .layout-batch-float {
      top: 66px !important;
      left: 14px;
      right: 14px;
      border-radius: 999px;
    }
  }

  /* 多选栏内的按钮大小与 Metro 主题一致 */
  .theme-liquid-glass .layout-batch-float .btn-sm {
    padding: 6px 14px;
    font-size: 12px;
    min-height: 32px;
  }
  @media (max-width: 480px) {
    .theme-liquid-glass .layout-batch-float .btn-sm {
      padding: 4px 10px;
      font-size: 11px;
      min-height: 28px;
    }
  }
}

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

/* ─── 导航工具区 ─── */
.header-tool { position: relative; display: flex; align-items: center; }
.header-tool-btn {
  width: 34px; height: 34px;
  display: inline-flex; align-items: center; justify-content: center;
  border: none; background: transparent;
  color: var(--text-secondary);
  cursor: pointer; border-radius: 4px;
  transition: background 0.15s, color 0.15s;
  -webkit-tap-highlight-color: transparent;
  position: relative; flex-shrink: 0;
}
.header-tool-btn:hover {
  background: var(--bg-card-alt);
  color: var(--theme-primary);
}
.header-tool-btn:active { transform: scale(0.92); }

/* 天气标签 */
.weather-tool { width: auto; gap: 4px; padding: 0 12px; font-size: 14px; height: 34px; border-radius: 999px; }
.metro-layout:not(.is-liquid-glass) .weather-tool { border-radius: 4px; }
.wt-icon { font-size: 18px; line-height: 1; display: inline-flex; align-items: center; color: var(--text-secondary); }
:global(.dark-mode) .wt-icon { color: inherit; }
.wt-temp { font-size: 14px; font-weight: 600; color: var(--text-secondary); }
.weather-dot {
  display: inline-block; width: 14px; height: 14px;
  border: 2px solid var(--border-color);
  border-top-color: var(--theme-primary);
  border-radius: 50%;
  animation: wt-spin 0.7s linear infinite;
}
@keyframes wt-spin { to { transform: rotate(360deg); } }

/* 通知铃铛 */
.notif-bell { position: relative; }
.notif-count {
  position: absolute; top: 2px; right: 2px;
  min-width: 16px; height: 16px; padding: 0 4px;
  background: #ea4335; color: #fff;
  font-size: 10px; font-weight: 700; line-height: 16px;
  text-align: center; border-radius: 8px;
  pointer-events: none;
  box-shadow: 0 1px 4px rgba(234,67,53,0.4);
}
.notif-bell.has-badge { color: var(--theme-primary); }

/* 手机端：只留头像圆形，去除多余间距和效果 */
@media (max-width: 767px) {
  .header-user-name { display: none; }
  .menu-arrow { display: none; }
  .header-tool-btn { width: 36px; height: 36px; }
  .weather-tool { padding: 0 8px; height: 36px; }
  .header-user-info {
    padding: 0 !important;
    width: 36px; height: 36px;
    display: flex; align-items: center; justify-content: center;
    background: none !important;
    border-radius: 50%;
  }
  .header-user-info .avatar-sm {
    width: 32px; height: 32px;
  }
  .dark-toggle-btn,
  .notif-bell { display: none !important; }
}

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
.metro-content { flex: 1; overflow-y: auto; scrollbar-gutter: stable; }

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
   底部导航栏 — 胶囊条，尺寸与标题栏一致
   ============================================ */
.bottom-tab-bar {
  position: fixed;
  bottom: 10px;
  left: 14px;
  right: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 2px;
  height: 52px;
  padding: 0 6px;
  padding-bottom: calc(env(safe-area-inset-bottom, 0px) + 0px);
  z-index: 100;
  background: none;
  border: none;
  pointer-events: auto;
}
.bottom-tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  flex: 0 1 auto;
  padding: 6px 20px;
  text-decoration: none;
  color: #000;
  transition: all 0.35s cubic-bezier(0.22, 0.61, 0.36, 1);
  -webkit-tap-highlight-color: transparent;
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

/* 有底部栏时内容区底部留白（避免内容被胶囊条遮挡） */
.has-bottom-bar .metro-content {
  padding-bottom: calc(env(safe-area-inset-bottom, 0px) + 72px);
  padding-top: 61px;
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

/* ===== 首页编辑模式工具栏（嵌入标题栏内） ===== */
.heb-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}
.heb-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}
.heb-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: var(--bg-card-alt);
  border: 1px solid var(--border-light);
  color: var(--text-secondary);
  font-size: 13px;
  transition: all 0.2s;
}
.heb-btn:hover {
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  background: var(--theme-primary-glass);
}
.heb-btn.heb-done {
  background: var(--theme-primary);
  border-color: var(--theme-primary);
  color: #fff;
}
.heb-btn.heb-done:hover {
  background: var(--theme-primary-hover);
}
.heb-btn.heb-reset {
  color: var(--text-secondary);
}
.heb-btn.heb-reset:hover {
  border-color: var(--warning, #f59e0b);
  color: var(--warning, #f59e0b);
  background: rgba(245, 158, 11, 0.08);
}

/* ═══════════════════════════════════════════════
   Metro 主题 — 编辑模式工具栏
   直角、纯色填充、简洁排版
   ═══════════════════════════════════════════════ */
.theme-metro .heb-left {
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 1px;
  font-size: 13px;
}
.theme-metro .heb-left svg {
  display: none;
}
.theme-metro .heb-btn {
  border-radius: 0;
  background: rgba(0,0,0,0.04);
  border: none;
  font-weight: 500;
  padding: 6px 14px;
}
.theme-metro .heb-btn:hover {
  background: rgba(0,0,0,0.08);
  color: var(--text-primary);
}
.theme-metro .heb-btn.heb-done {
  background: var(--theme-primary);
  color: #fff;
  border: none;
}
.theme-metro .heb-btn.heb-done:hover {
  background: var(--theme-primary-hover);
}
.theme-metro .heb-btn.heb-reset {
  color: var(--text-secondary);
}
.theme-metro .heb-btn.heb-reset:hover {
  background: rgba(245, 158, 11, 0.12);
  color: var(--warning, #f59e0b);
}

/* Metro 主题 — 标题栏交换动画：直接滑入 */
.theme-metro .header-content-enter-active,
.theme-metro .header-content-leave-active {
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 52px;
  overflow: hidden;
}
.theme-metro .header-content-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}
.theme-metro .header-content-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
@media (max-width: 767px) {
  .theme-metro .header-content-enter-active,
  .theme-metro .header-content-leave-active {
    padding: 0 12px;
  }
}

/* ═══════════════════════════════════════════════
   iOS 通知中心 — 手机模式下从顶部滑入
   ═══════════════════════════════════════════════ */

/* ── 进入：从顶部滑下（弹簧曲线） ── */
.notif-ios-enter-active {
  animation: notif-ios-slide-down 0.5s cubic-bezier(0.32, 0.72, 0, 1) both;
  z-index: 200;
}
/* ── 离开：向上收回 ── */
.notif-ios-leave-active {
  animation: notif-ios-slide-up 0.28s cubic-bezier(0.55, 0.06, 0.68, 0.19) both;
  z-index: 200;
}

@keyframes notif-ios-slide-down {
  0% {
    transform: translateY(-100%);
    opacity: 0;
  }
  50% {
    opacity: 1;
  }
  100% {
    transform: translateY(0);
    opacity: 1;
  }
}

@keyframes notif-ios-slide-up {
  0% {
    transform: translateY(0);
    opacity: 1;
  }
  100% {
    transform: translateY(-100%);
    opacity: 0;
  }
}

/* 通知中心页面在 iOS 模式下自身样式叠加 */
.notif-ios-enter-active .page-container,
.notif-ios-enter-active .notif-summary-row {
  animation: notif-content-fade 0.4s ease 0.1s both;
}

@keyframes notif-content-fade {
  0% {
    opacity: 0;
    transform: translateY(10px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ── 手机模式通知中心遮罩背景 ── */
@media (max-width: 767px) {
  /* NotificationCenter 页面自身背景处理 */
  .notif-ios-enter-active .page-container {
    padding-top: 8px;
  }

  /* 通知铃铛在手机模式长按标题时可触发，但视觉上依然隐藏 */
  .is-mobile .notif-bell {
    display: none !important;
  }
}
</style>
