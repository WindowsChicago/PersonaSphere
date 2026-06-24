<template>
  <div class="page-container uwp-profile">
      <div class="uwp-columns">
        <!-- 左栏：头像 + 基本信息 + 修改密码 + 注销 -->
        <div class="uwp-left">
          <div class="card profile-header-card">
            <div class="profile-header">
              <div class="profile-avatar-col">
                <div class="profile-avatar-wrap" @click="$refs.fileInput.click()">
                  <img :src="avatarPreview || avatarUrl" class="avatar profile-avatar-img" alt="头像" @error="e => e.target.src = defaultAvatar" />
                  <div class="avatar-overlay">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke-linecap="round"/><line x1="19" y1="2" x2="19" y2="8"/><line x1="16" y1="5" x2="22" y2="5"/></svg>
                  </div>
                </div>
                <input ref="fileInput" type="file" accept="image/*" style="display:none;" @change="handleAvatarChange" />
                <div class="profile-avatar-actions">
                  <button v-if="avatarFile" class="btn btn-primary btn-sm" @click="saveAvatar" :disabled="savingAvatar">{{ savingAvatar ? '...' : '保存' }}</button>
                  <button v-if="!avatarFile && !avatarPreview" class="btn btn-outline btn-sm" @click="$refs.fileInput.click()">更换</button>
                  <button v-if="userPic" class="btn btn-outline btn-sm" @click="resetAvatar" :disabled="resetting">重置</button>
                </div>
              </div>
              <div class="profile-divider"></div>
              <div class="profile-info-col">
                <h3 class="profile-info-title">
                  {{ userId }}
                  <span class="profile-info-badge">已登录</span>
                </h3>

              </div>
            </div>
          </div>
          <div class="card">
            <h3 style="margin-bottom:12px;font-size:15px;font-weight:500;"><span v-html="$icons.lock" style="vertical-align:middle;margin-right:4px;"></span>修改密码</h3>
            <div class="form-group"><label class="form-label">旧密码</label><input v-model="oldPassword" class="form-input" type="password" placeholder="请输入旧密码" maxlength="20" /></div>
            <div class="grid-2" style="gap:10px;">
              <div class="form-group"><label class="form-label">新密码</label><input v-model="newPassword" class="form-input" type="password" placeholder="新密码" maxlength="20" /></div>
              <div class="form-group"><label class="form-label">确认密码</label><input v-model="confirmPassword" class="form-input" type="password" placeholder="确认新密码" maxlength="20" /></div>
            </div>
            <button class="btn btn-primary" @click="handleChangePassword" :disabled="changingPwd"><span v-html="$icons.lock"></span> {{ changingPwd ? '修改中...' : '修改密码' }}</button>
          </div>
          <div class="card">
            <h3 style="margin-bottom:10px;font-size:15px;font-weight:500;color:#ea4335;"><span v-html="$icons.alert" style="vertical-align:middle;margin-right:4px;"></span>注销账户</h3>
            <p style="font-size:12px;color:#999;margin-bottom:8px;">注销后永久删除所有数据，不可恢复。</p>
            <div class="form-group"><input v-model="deletePwd" class="form-input" type="password" placeholder="输入密码确认" maxlength="20" /></div>
            <button class="btn btn-danger btn-sm" @click="handleDeleteAccount" :disabled="deleting"><span v-html="$icons.trash"></span> {{ deleting ? '注销中...' : '永久注销' }}</button>
          </div>
        </div>

        <!-- 右栏：主题设置 + 数据备份 -->
        <div class="uwp-right">
          <div class="card">
            <h3 style="margin-bottom:12px;font-size:15px;font-weight:500;"><span v-html="$icons.settings" style="vertical-align:middle;margin-right:4px;"></span>主题设置</h3>

            <!-- 主题风格切换：Metro / 液态玻璃 -->
            <div style="margin-bottom:14px;">
              <label class="form-label">主题风格</label>
              <div style="display:flex;gap:8px;">
                <button
                  class="btn btn-sm"
                  :class="themeStore.themeMode === 'metro' ? 'btn-primary' : 'btn-secondary'"
                  @click="themeStore.themeMode = 'metro'"
                  style="flex:1;"
                >Metro 扁平</button>
                <button
                  class="btn btn-sm"
                  :class="themeStore.themeMode === 'liquidGlass' ? 'btn-primary' : 'btn-secondary'"
                  @click="themeStore.themeMode = 'liquidGlass'"
                  style="flex:1;"
                >液态玻璃</button>
              </div>
            </div>

            <!-- 配色模式 -->
            <div style="margin-bottom:10px;">
              <label class="form-label">配色模式</label>
              <div style="display:flex;gap:8px;">
                <label style="display:flex;align-items:center;gap:4px;cursor:pointer;font-size:13px;">
                  <input type="radio" value="colorful" :checked="themeStore.colorMode === 'colorful'" @change="themeStore.colorMode = 'colorful'" />
                  多彩
                </label>
                <label style="display:flex;align-items:center;gap:4px;cursor:pointer;font-size:13px;">
                  <input type="radio" value="custom" :checked="themeStore.colorMode === 'custom'" @change="themeStore.colorMode = 'custom'" />
                  自定义
                </label>
              </div>
            </div>

            <!-- 主题色 -->
            <div style="margin-bottom:14px;">
              <label class="form-label">主题色</label>
              <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:6px;">
                <button v-for="c in presetColors" :key="c.value"
                  @click="setAccentColor(c.value)"
                  :style="{ background: c.value, border: themeStore.accentColor === c.value ? '2px solid #fff' : '2px solid transparent', outline: themeStore.accentColor === c.value ? '2px solid '+c.value : 'none', width: '28px', height: '28px', cursor: 'pointer', outlineOffset: '1px', borderRadius: colorBtnRadius }"
                  :title="c.name"
                ></button>
                <input type="color" :value="themeStore.accentColor" @input="setAccentColor($event.target.value)"
                  :style="{ width: '28px', height: '28px', border: 'none', cursor: 'pointer', padding: '0', background: 'none', borderRadius: colorBtnRadius }" title="自定义颜色" />
              </div>
            </div>

            <!-- 模糊 -->
            <div style="margin-bottom:14px;">
              <label class="form-label">{{ themeStore.themeMode === 'liquidGlass' ? '玻璃' : '亚克力' }}模糊：{{ themeStore.acrylicBlur }}px</label>
              <input type="range" :value="themeStore.acrylicBlur" @input="themeStore.acrylicBlur = +$event.target.value"
                min="0" max="50" step="2" style="width:100%;" />
            </div>

            <!-- 透明度 -->
            <div style="margin-bottom:14px;">
              <label class="form-label">{{ themeStore.themeMode === 'liquidGlass' ? '玻璃' : '亚克力' }}透明度：{{ Math.round(themeStore.acrylicOpacity * 100) }}%</label>
              <input type="range" :value="themeStore.acrylicOpacity" @input="themeStore.acrylicOpacity = +$event.target.value"
                min="0.2" max="0.95" step="0.05" style="width:100%;" />
            </div>

            <!-- 液态玻璃模糊等级 -->
            <div v-if="themeStore.themeMode === 'liquidGlass'" style="margin-bottom:14px;">
              <label class="form-label">玻璃特效等级</label>
              <div style="display:flex;gap:6px;flex-wrap:wrap;">
                <button
                  v-for="opt in blurLevelOptions"
                  :key="opt.value"
                  class="btn btn-sm"
                  :class="themeStore.liquidGlassBlurLevel === opt.value ? 'btn-primary' : 'btn-secondary'"
                  @click="themeStore.liquidGlassBlurLevel = opt.value"
                  :title="opt.desc"
                >{{ opt.label }}</button>
              </div>
              <div style="font-size:11px;color:var(--text-muted);margin-top:4px;">
                {{ currentBlurLevelDesc }}
              </div>
            </div>

            <!-- 全局壁纸 -->
            <div style="margin-bottom:14px;">
              <label class="form-label">全局壁纸</label>
              <!-- 壁纸模式切换 -->
              <div style="display:flex;gap:8px;margin-bottom:8px;">
                <button
                  class="btn btn-sm"
                  :class="themeStore.wallpaperMode === 'default' ? 'btn-primary' : 'btn-secondary'"
                  @click="setWallpaperMode('default')"
                  style="flex:1;"
                >默认壁纸</button>
                <button
                  class="btn btn-sm"
                  :class="themeStore.wallpaperMode === 'custom' ? 'btn-primary' : 'btn-secondary'"
                  @click="setWallpaperMode('custom')"
                  style="flex:1;"
                >自定义壁纸</button>
              </div>
              <!-- 自定义壁纸模式下显示上传/预览 -->
              <template v-if="themeStore.wallpaperMode === 'custom'">
                <div v-if="themeStore.wallpaper" :style="{ position: 'relative', marginBottom: '8px', borderRadius: wallpaperRadius, overflow: 'hidden' }">
                  <img :src="themeStore.wallpaper" style="width:100%;height:80px;object-fit:cover;display:block;" alt="壁纸预览" />
                  <button @click="removeWallpaper" style="position:absolute;top:4px;right:4px;background:rgba(0,0,0,0.5);color:#fff;border:none;border-radius:50%;width:24px;height:24px;cursor:pointer;font-size:14px;line-height:1;">✕</button>
                </div>
                <div style="display:flex;gap:8px;">
                  <button class="btn btn-accent btn-sm" @click="$refs.wallpaperInput.click()">
                    <span v-html="$icons.upload" style="vertical-align:middle;margin-right:4px;"></span>{{ themeStore.wallpaper ? '更换壁纸' : '选择壁纸' }}
                  </button>
                  <button v-if="themeStore.wallpaper" class="btn btn-secondary btn-sm" @click="removeWallpaper">清除壁纸</button>
                  <input ref="wallpaperInput" type="file" accept="image/*" style="display:none;" @change="handleWallpaperUpload" />
                </div>
              </template>
              <!-- 默认壁纸模式下显示当前默认壁纸预览 -->
              <div v-else :style="{ position: 'relative', marginBottom: '8px', borderRadius: wallpaperRadius, overflow: 'hidden' }">
                <img :src="currentDefaultWallpaper" style="width:100%;height:80px;object-fit:cover;display:block;" alt="默认壁纸预览" />
                <span :style="{ position: 'absolute', bottom: '4px', left: '8px', background: 'rgba(0,0,0,0.55)', color: '#fff', fontSize: '11px', padding: '2px 8px', borderRadius: wallpaperLabelRadius }">跟随主题自动切换</span>
              </div>
            </div>

            <!-- 深色模式 -->
            <div style="margin-bottom:14px;">
              <label class="toggle-switch-label" @click="toggleDarkModeDirect">
                <span class="toggle-text">深色模式</span>
                <span
                  :class="['toggle-track', themeStore.themeMode === 'metro' ? 'toggle-metro' : 'toggle-ios', { active: themeStore.darkMode }]"
                  role="switch" :aria-checked="themeStore.darkMode"
                >
                  <span class="toggle-thumb"></span>
                </span>
              </label>
            </div>

            <!-- 自动深色模式 -->
            <div style="margin-bottom:14px;">
              <label class="toggle-switch-label" @click="toggleAutoDarkModeDirect">
                <span class="toggle-text">自动切换深色模式</span>
                <span
                  :class="['toggle-track', themeStore.themeMode === 'metro' ? 'toggle-metro' : 'toggle-ios', { active: themeStore.darkModeAuto }]"
                  role="switch" :aria-checked="themeStore.darkModeAuto"
                >
                  <span class="toggle-thumb"></span>
                </span>
              </label>
              <div v-if="themeStore.darkModeAuto" style="display:flex;gap:8px;align-items:center;">
                <input type="time" :value="themeStore.darkModeStart" @change="themeStore.darkModeStart = $event.target.value"
                  class="form-input" style="flex:1;padding:6px 10px;font-size:13px;" />
                <span style="font-size:13px;color:var(--text-muted);">至</span>
                <input type="time" :value="themeStore.darkModeEnd" @change="themeStore.darkModeEnd = $event.target.value"
                  class="form-input" style="flex:1;padding:6px 10px;font-size:13px;" />
              </div>
            </div>

            <button class="btn btn-secondary btn-sm" @click="resetTheme">恢复默认主题</button>
          </div>
          <div class="card">
            <h3 style="margin-bottom:12px;font-size:15px;font-weight:500;">数据备份与恢复</h3>

            <!-- 统一 JSON 备份 -->
            <div class="backup-section">
              <div class="backup-type-row">
                <label class="form-label backup-type-label">
                  <span v-html="$icons.download" style="vertical-align:middle;margin-right:4px;"></span>备份类型
                </label>
                <div class="backup-select-wrap">
                  <select v-model="backupType" class="form-input backup-type-select" :class="{ 'select-hide-text': isSmallScreen }">
                    <option v-for="opt in backupTypeOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
                  </select>
                  <span v-if="isSmallScreen" class="backup-select-display">{{ selectedBackupLabel }}</span>
                </div>
              </div>
              <div class="btn-group-grid">
                <button class="btn btn-primary btn-sm" @click="handleExportBackup" :disabled="exporting">
                  <span v-html="$icons.download"></span> {{ exporting ? '导出中...' : '导出备份' }}
                </button>
                <button class="btn btn-outline btn-sm" @click="$refs.backupRestoreInput.click()" :disabled="restoring">
                  <span v-html="$icons.upload"></span> {{ restoring ? '还原中...' : '从备份还原' }}
                </button>
                <input ref="backupRestoreInput" type="file" accept=".json" style="display:none;" @change="handleRestoreBackup" />
              </div>
            </div>

            <!-- 分隔线 -->
            <div class="backup-divider"></div>

            <!-- VCF 通讯录 -->
            <div class="backup-section">
              <label class="form-label">
                <span v-html="$icons.sms" style="vertical-align:middle;margin-right:4px;"></span>
                手机通讯录 (VCF)
                <span class="backup-desc">标准 .vcf 格式</span>
              </label>
              <div class="btn-group-grid">
                <button class="btn btn-primary btn-sm" @click="handleExportVcf" :disabled="exportingVcf">
                  <span v-html="$icons.download"></span> {{ exportingVcf ? '导出中...' : '导出 VCF' }}
                </button>
                <button class="btn btn-outline btn-sm" @click="$refs.importVcfFile.click()" :disabled="importingVcf">
                  <span v-html="$icons.upload"></span> {{ importingVcf ? '导入中...' : '导入 VCF' }}
                </button>
                <input ref="importVcfFile" type="file" accept=".vcf" style="display:none;" @change="handleImportVcf" />
              </div>
            </div>
          </div>
        </div>
      </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { theme, PRESET_COLORS, resetTheme as resetThemeAction, setAccentColor as setColor, getEffectiveWallpaper, clearUserTheme, getWeatherSettings, loadUserSettings } from '../store/theme'

export default {
  name: 'Profile',
  data() {
    return {
      userId: '',
      userPic: '',
      avatarUrl: '',
      avatarFile: null,
      avatarPreview: '',
      savingAvatar: false,
      resetting: false,
      oldPassword: '',
      newPassword: '',
      confirmPassword: '',
      changingPwd: false,
      deletePwd: '',
      deleting: false,
      errorMsg: '',
      successMsg: '',
      themeStore: theme,
      presetColors: PRESET_COLORS,
      backupType: 'global',       // 'global' | 'contacts' | 'settings'
      exporting: false,
      restoring: false,
      exportingVcf: false,
      importingVcf: false,
      wallpaperUploading: false,
      isSmallScreen: window.innerWidth <= 480,
      blurLevelOptions: [
        { value: 'auto', label: '自动', desc: '根据屏幕大小自动选择模糊等级' },
        { value: 'high', label: '高', desc: '强模糊 (卡片 blur 44px)，磨砂质感最佳' },
        { value: 'medium', label: '中', desc: '中等模糊 (卡片 blur 14px)，平衡质感与性能' },
        { value: 'low', label: '低', desc: '轻度模糊 (卡片 blur 6px)，侧重性能' }
      ]
    }
  },
  computed: {
    currentDefaultWallpaper() {
      return getEffectiveWallpaper()
    },
    currentBlurLevelDesc() {
      const opt = this.blurLevelOptions.find(o => o.value === this.themeStore.liquidGlassBlurLevel)
      return opt ? opt.desc : ''
    },
    wallpaperRadius() {
      return this.themeStore.themeMode === 'liquidGlass' ? '12px' : '0px'
    },
    wallpaperLabelRadius() {
      return this.themeStore.themeMode === 'liquidGlass' ? '10px' : '0px'
    },
    colorBtnRadius() {
      return this.themeStore.themeMode === 'liquidGlass' ? '50%' : '0px'
    },
    backupTypeOptions() {
      if (this.isSmallScreen) {
        return [
          { value: 'global', label: '全局备份' },
          { value: 'contacts', label: '联系人数据' },
          { value: 'settings', label: '个性设置' }
        ]
      }
      return [
        { value: 'global', label: '全局备份 — 联系人 + 事项 + 设置 + 头像/壁纸' },
        { value: 'contacts', label: '联系人数据 — 联系人 + 黑名单 + 事项提醒' },
        { value: 'settings', label: '个性设置 — 主题偏好、天气城市' }
      ]
    },
    selectedBackupLabel() {
      const map = {
        global: '全局备份 — 联系人 + 事项 + 设置 + 头像/壁纸',
        contacts: '联系人数据 — 联系人 + 黑名单 + 事项提醒',
        settings: '个性设置 — 主题偏好、天气城市'
      }
      return map[this.backupType] || ''
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) { this.$router.push('/Login'); return }
    this.userPic = sessionStorage.getItem('userPic') || ''
    this.avatarUrl = this.userPic ? `/uploads/${this.userPic}` : (this.defaultAvatar || '')
  },
  mounted() {
    this._onResize = () => { this.isSmallScreen = window.innerWidth <= 480 }
    window.addEventListener('resize', this._onResize)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this._onResize)
  },
  methods: {
    handleAvatarChange(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) { toast.error('请选择图片文件'); return }
      if (file.size > 5 * 1024 * 1024) { toast.error('图片不能超过5MB'); return }
      this.avatarFile = file
      const reader = new FileReader()
      reader.onload = (ev) => { this.avatarPreview = ev.target.result }
      reader.readAsDataURL(file)
    },
    async saveAvatar() {
      if (!this.avatarFile) return
      this.savingAvatar = true
      try {
        const res = await api.uploadUserPic(this.avatarFile, this.userId)
        const data = res.data || res
        if (data.code === 200) {
          this.userPic = data.data.picName
          this.avatarUrl = `/uploads/${this.userPic}`
          this.avatarPreview = ''
          this.avatarFile = null
          sessionStorage.setItem('userPic', this.userPic)
          toast.success('头像已更新')
          setTimeout(() => location.reload(), 800)
        } else {
          toast.error(data.message || '保存失败')
        }
      } catch (e) {
        toast.error('头像保存失败')
      } finally {
        this.savingAvatar = false
      }
    },
    async resetAvatar() {
      if (!confirm('确定重置为默认头像吗？')) return
      this.resetting = true
      try {
        const res = await api.resetUserAvatar(this.userId)
        if (res.code === 200) {
          this.userPic = ''
          this.avatarUrl = ''
          this.avatarFile = null
          this.avatarPreview = ''
          sessionStorage.removeItem('userPic')
          toast.success('头像已重置')
          setTimeout(() => location.reload(), 800)
        } else {
          toast.error(res.message || '重置失败')
        }
      } catch (e) {
        toast.error('重置失败')
      } finally { this.resetting = false }
    },
    async handleDeleteAccount() {
      if (!this.deletePwd) { toast.error('请输入密码'); return }
      if (!confirm('注销后所有数据将永久删除，不可恢复！确定继续吗？')) return
      if (!confirm('最后一次确认：真的要注销账户吗？')) return
      this.deleting = true
      try {
        const res = await api.deleteAccount(this.userId, this.deletePwd)
        if (res.code === 200) {
          toast.info('账户已注销')
          clearUserTheme()
          sessionStorage.clear()
          this.$router.push('/Register')
        } else {
          toast.error(res.message || '注销失败')
        }
      } catch (e) { toast.error('请求失败') }
      finally { this.deleting = false }
    },
    async handleChangePassword() {
      if (!this.oldPassword) { toast.error('请输入旧密码'); return }
      if (!this.newPassword) { toast.error('请输入新密码'); return }
      if (this.newPassword.length > 20) { toast.error('密码不能超过20位'); return }
      if (this.newPassword !== this.confirmPassword) { toast.error('两次密码不一致'); return }

      this.changingPwd = true
      try {
        const res = await api.changePassword(this.userId, this.oldPassword, this.newPassword)
        if (res.code === 200) {
          toast.success('密码修改成功')
          this.oldPassword = ''; this.newPassword = ''; this.confirmPassword = ''
        } else {
          toast.error(res.message || '修改失败')
        }
      } catch (e) {
        toast.error('请求失败')
      } finally {
        this.changingPwd = false
      }
    },
    // ========== 主题方法 ==========
    setAccentColor(color) {
      setColor(color)
    },
    toggleDarkModeDirect() {
      theme.darkMode = !theme.darkMode
    },
    toggleAutoDarkModeDirect() {
      theme.darkModeAuto = !theme.darkModeAuto
    },
    resetTheme() {
      resetThemeAction()
      toast.success('主题已恢复默认')
    },
    // ========== 全局壁纸 ==========
    setWallpaperMode(mode) {
      theme.wallpaperMode = mode
    },
    async handleWallpaperUpload(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) { toast.error('请选择图片文件'); return }
      if (file.size > 10 * 1024 * 1024) { toast.error('壁纸不能超过10MB'); return }
      this.wallpaperUploading = true
      try {
        const res = await api.uploadWallpaper(file, this.userId)
        const data = res.data || res
        if (data.code === 200) {
          theme.wallpaper = data.data.url
          theme.wallpaperMode = 'custom'
          toast.success('壁纸已应用')
        } else {
          toast.error(data.message || '上传失败')
        }
      } catch (e) {
        toast.error('壁纸上传统失败')
      } finally {
        this.wallpaperUploading = false
        e.target.value = ''
      }
    },
    async removeWallpaper() {
      try {
        await api.deleteWallpaper(this.userId)
      } catch (e) {
        // 即使后端删除失败也清除本地
      }
      theme.wallpaper = ''
      theme.wallpaperMode = 'default'
      toast.success('已恢复默认壁纸')
    },
    // ========== 数据备份与导出 ==========

    /** 下载 JSON 文件 */
    _downloadJson(data, filename) {
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = filename
      a.click()
      URL.revokeObjectURL(url)
    },

    /** 生成日期文件名前缀 */
    _dateFileName(prefix) {
      const d = new Date()
      const pad = n => String(n).padStart(2, '0')
      const ts = `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}_${pad(d.getHours())}${pad(d.getMinutes())}${pad(d.getSeconds())}`
      return `${prefix}_${ts}.json`
    },

    /** 刷新头像（还原后调用，加时间戳防缓存） */
    async _refreshAvatar() {
      try {
        const res = await api.getUserInfo(this.userId)
        if (res.code === 200 && res.data) {
          const pic = res.data.userPic || ''
          this.userPic = pic
          this.avatarUrl = pic ? `/uploads/${pic}?t=${Date.now()}` : ''
          this.avatarPreview = ''
          this.avatarFile = null
          sessionStorage.setItem('userPic', pic)
        }
      } catch (e) {
        console.warn('刷新头像失败:', e)
      }
    },

    /** 读取并解析 JSON 文件 */
    async _readJsonFile(file) {
      const text = await file.text()
      return JSON.parse(text)
    },

    // ─── 统一 JSON 备份入口 ───
    async handleExportBackup() {
      const handlers = {
        global: 'handleExportGlobal',
        contacts: 'handleExportContacts',
        settings: 'handleExportSettings'
      }
      await this[handlers[this.backupType]]()
    },
    async handleRestoreBackup(e) {
      const handlers = {
        global: 'handleRestoreGlobal',
        contacts: 'handleRestoreContacts',
        settings: 'handleRestoreSettings'
      }
      await this[handlers[this.backupType]](e)
    },

    // ─── 1. 全局备份 ───
    async handleExportGlobal() {
      this.exporting = true
      try {
        const res = await api.exportGlobalBackup(this.userId)
        if (res.code !== 200) { toast.error(res.message || '导出失败'); return }
        const backup = res.data
        this._downloadJson(backup, this._dateFileName('backup_global'))
        const c = backup.contacts?.length || 0
        const m = backup.matters?.length || 0
        toast.success(`全局备份导出成功（${c}个联系人，${m}个事项）`)
      } catch (e) {
        console.error('全局备份导出失败:', e)
        toast.error('导出失败')
      } finally { this.exporting = false }
    },

    async handleRestoreGlobal(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.name.toLowerCase().endsWith('.json')) {
        toast.error('请选择 .json 格式的备份文件')
        e.target.value = ''; return
      }
      let backup
      try { backup = await this._readJsonFile(file) }
      catch (err) { toast.error('文件解析失败'); e.target.value = ''; return }

      if (backup.type !== 'global') {
        toast.error('请选择"全局备份"类型的备份文件')
        e.target.value = ''; return
      }

      const c = backup.contacts?.length || 0
      const m = backup.matters?.length || 0
      const hasSettings = !!backup.settings
      let msg = `确定从全局备份还原吗？\n\n⚠ 将清空当前所有数据后导入：\n`
      msg += `• ${c} 个联系人（含黑名单）\n`
      msg += `• ${m} 个事项\n`
      if (hasSettings) msg += '• 个性设置\n'
      msg += '\n此操作不可撤销！'

      if (!confirm(msg)) { e.target.value = ''; return }

      this.restoring = true
      try {
        const res = await api.restoreGlobalBackup(this.userId, backup)
        if (res.code === 200) {
          const d = res.data
          let resultMsg = `还原完成！联系人 ${d.contactsImported} 条`
          if (d.contactsFailed > 0) resultMsg += `（${d.contactsFailed} 条失败）`
          resultMsg += `，事项 ${d.mattersImported} 条`
          if (d.mattersFailed > 0) resultMsg += `（${d.mattersFailed} 条失败）`
          if (d.settingsRestored) resultMsg += '，设置'
          if (d.avatarRestored) resultMsg += '，头像'
          if (d.wallpaperRestored) resultMsg += '，壁纸'
          if (d.settingsRestored || d.avatarRestored || d.wallpaperRestored) resultMsg += ' 已还原'
          toast.success(resultMsg)
          if (hasSettings) {
            await loadUserSettings(this.userId)
          }
          // 刷新头像（后端已更新文件，前端需重新拉取）
          if (d.avatarRestored) {
            await this._refreshAvatar()
          }
          // 还原成功，自动刷新页面使所有组件重新初始化
          setTimeout(() => location.reload(), 1000)
        } else {
          toast.error(res.message || '还原失败')
        }
      } catch (err) {
        console.error('全局备份还原失败:', err)
        toast.error('还原失败')
      } finally { this.restoring = false; e.target.value = '' }
    },

    // ─── 2. 个性设置备份 ───
    async handleExportSettings() {
      this.exporting = true
      try {
        const res = await api.exportSettingsBackup(this.userId)
        if (res.code !== 200) { toast.error(res.message || '导出失败'); return }
        this._downloadJson(res.data, this._dateFileName('backup_settings'))
        toast.success('个性设置备份导出成功')
      } catch (e) {
        console.error('个性设置导出失败:', e)
        toast.error('导出失败')
      } finally { this.exporting = false }
    },

    async handleRestoreSettings(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.name.toLowerCase().endsWith('.json')) {
        toast.error('请选择 .json 格式的备份文件')
        e.target.value = ''; return
      }
      let backup
      try { backup = await this._readJsonFile(file) }
      catch (err) { toast.error('文件解析失败'); e.target.value = ''; return }

      if (backup.type !== 'settings' && backup.type !== 'global') {
        toast.error('请选择"个性设置"或"全局备份"类型的备份文件')
        e.target.value = ''; return
      }

      if (!confirm('确定用备份中的个性设置覆盖当前设置吗？')) {
        e.target.value = ''; return
      }

      this.restoring = true
      try {
        const res = await api.restoreSettingsBackup(this.userId, backup)
        if (res.code === 200) {
          toast.success('个性设置已还原')
          await loadUserSettings(this.userId)
          setTimeout(() => location.reload(), 800)
        } else {
          toast.error(res.message || '还原失败')
        }
      } catch (err) {
        console.error('个性设置还原失败:', err)
        toast.error('还原失败')
      } finally { this.restoring = false; e.target.value = '' }
    },

    // ─── 3. 联系人数据备份 ───
    async handleExportContacts() {
      this.exporting = true
      try {
        const res = await api.exportContactsBackup(this.userId)
        if (res.code !== 200) { toast.error(res.message || '导出失败'); return }
        const backup = res.data
        this._downloadJson(backup, this._dateFileName('backup_contacts'))
        const c = backup.contacts?.length || 0
        const m = backup.matters?.length || 0
        toast.success(`联系人数据备份导出成功（${c}个联系人，${m}个事项）`)
      } catch (e) {
        console.error('联系人数据导出失败:', e)
        toast.error('导出失败')
      } finally { this.exporting = false }
    },

    async handleRestoreContacts(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.name.toLowerCase().endsWith('.json')) {
        toast.error('请选择 .json 格式的备份文件')
        e.target.value = ''; return
      }
      let backup
      try { backup = await this._readJsonFile(file) }
      catch (err) { toast.error('文件解析失败'); e.target.value = ''; return }

      if (backup.type !== 'contacts') {
        toast.error('请选择"联系人数据"类型的备份文件')
        e.target.value = ''; return
      }

      const c = backup.contacts?.length || 0
      const m = backup.matters?.length || 0
      let msg = `确定从联系人数据备份还原吗？\n\n⚠ 将清空当前联系人及事项后导入：\n`
      msg += `• ${c} 个联系人（含黑名单）\n`
      msg += `• ${m} 个事项\n`
      msg += '\n个性设置不会被修改。此操作不可撤销！'

      if (!confirm(msg)) { e.target.value = ''; return }

      this.restoring = true
      try {
        const res = await api.restoreContactsBackup(this.userId, backup)
        if (res.code === 200) {
          const d = res.data
          let resultMsg = `还原完成！联系人 ${d.contactsImported} 条`
          if (d.contactsFailed > 0) resultMsg += `（${d.contactsFailed} 条失败）`
          resultMsg += `，事项 ${d.mattersImported} 条`
          if (d.mattersFailed > 0) resultMsg += `（${d.mattersFailed} 条失败）`
          toast.success(resultMsg)
          setTimeout(() => location.reload(), 1000)
        } else {
          toast.error(res.message || '还原失败')
        }
      } catch (err) {
        console.error('联系人数据还原失败:', err)
        toast.error('还原失败')
      } finally { this.restoring = false; e.target.value = '' }
    },

    /** 导出通讯录为手机标准 VCF 格式 */
    async handleExportVcf() {
      this.exportingVcf = true
      try {
        const response = await api.exportVcf(this.userId)
        const blob = response.data
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `contacts_${this.userId}.vcf`
        a.click()
        URL.revokeObjectURL(url)
        toast.success('VCF通讯录导出成功，可导入手机通讯录')
      } catch (e) {
        console.error('VCF导出失败:', e)
        toast.error('VCF导出失败')
      } finally {
        this.exportingVcf = false
      }
    },
    /** 从 VCF 文件批量导入联系人 */
    async handleImportVcf(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.name.toLowerCase().endsWith('.vcf')) {
        toast.error('请选择 .vcf 格式的文件')
        return
      }
      if (!confirm(`确定从 "${file.name}" 导入联系人吗？\n\n导入将跳过缺少姓名或电话的条目。`)) {
        // 重置 input 以允许重复选同一文件
        e.target.value = ''
        return
      }

      this.importingVcf = true
      try {
        const res = await api.importVcf(this.userId, file)
        if (res.code === 200) {
          const d = res.data
          let msg = `导入完成！共解析 ${d.total} 条，成功导入 ${d.success} 条`
          if (d.skip > 0) msg += `，跳过 ${d.skip} 条`
          toast.success(msg)
          if (d.errors && d.errors.length > 0) {
            console.warn('VCF导入跳过条目:', d.errors)
          }
        } else {
          toast.error(res.message || '导入失败')
        }
      } catch (e) {
        console.error('VCF导入失败:', e)
        toast.error('导入请求失败，请检查文件格式')
      } finally {
        this.importingVcf = false
        e.target.value = ''
      }
    }
  }
}
</script>

<style scoped>
/* ── 合并后的头像+基本信息卡片 ── */
.profile-header-card {
  padding: 0 !important;
  overflow: hidden;
}
.profile-header {
  display: flex;
  align-items: center;
  gap: 28px;
  padding: 28px 32px;
}
.profile-avatar-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}
.profile-avatar-wrap {
  position: relative;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
  line-height: 0;
  box-shadow: 0 4px 16px rgba(0,0,0,0.10);
}
.profile-avatar-img {
  width: 96px;
  height: 96px;
  object-fit: cover;
  display: block;
  transition: filter 0.2s;
}
.avatar-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s;
  border-radius: 50%;
}
.profile-avatar-wrap:hover .avatar-overlay {
  opacity: 1;
}
.profile-avatar-wrap:hover .profile-avatar-img {
  filter: brightness(0.8);
}
.profile-avatar-actions {
  display: flex;
  gap: 6px;
}
.profile-divider {
  width: 1px;
  height: 80px;
  background: var(--border-light);
  flex-shrink: 0;
}
.profile-info-col {
  flex: 1;
  min-width: 0;
}
.profile-info-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 0;
}
.profile-info-badge {
  font-size: 11px;
  font-weight: 500;
  color: #16a34a;
  background: rgba(22,163,74,0.12);
  padding: 2px 10px;
  border-radius: 10px;
}



/* 移动端：头像和信息垂直堆叠 */
@media (max-width: 480px) {
  .profile-header {
    flex-direction: column-reverse;
    text-align: center;
    gap: 12px;
    padding: 16px;
  }
  .profile-info-col {
    width: 100%;
  }
  .profile-divider { display: none; }
  .profile-info-title {
    justify-content: center;
    text-align: center;
  }
}

/* ============================================
   数据备份区域 — 双向主题 + 双向布局适配
   ============================================ */

/* --- 通用布局 --- */
.backup-section {
  margin-bottom: 16px;
}
.backup-type-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}
.backup-type-label {
  margin-bottom: 0 !important;
  white-space: nowrap;
  flex-shrink: 0;
}
.backup-select-wrap {
  position: relative;
  flex: 1 1 auto;
  min-width: 0;
}
.backup-type-select {
  width: 100%;
}
/* 手机模式：隐藏原生 select 文字，由 overlay 显示完整文本 */
.backup-type-select.select-hide-text {
  color: transparent;
}
/* overlay 覆盖层：pointer-events: none 让点击穿透到原生 select */
.backup-select-display {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  padding: 0 14px;
  pointer-events: none;
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.backup-desc {
  font-weight: 400;
  font-size: 11px;
  color: var(--text-muted);
  margin-left: 4px;
}
.backup-divider {
  border-top: 1px solid var(--border-light);
  margin: 16px 0;
}

/* --- Metro 主题：select 保持原生扁平 --- */
.theme-metro .backup-type-select {
  border-radius: 0;
}

/* --- 液态玻璃主题：select 继承卡片内玻璃质感 --- */
.theme-liquid-glass .backup-type-select {
  border-radius: 15px;
}
.theme-liquid-glass .backup-divider {
  border-top-color: rgba(128, 128, 128, 0.15);
}
.theme-liquid-glass.dark-mode .backup-divider {
  border-top-color: rgba(255, 255, 255, 0.08);
}

/* --- 移动端（≤480px）：label 与 select 上下堆叠 --- */
@media (max-width: 480px) {
  .backup-section {
    margin-bottom: 12px;
  }
  .backup-type-row {
    flex-direction: column;
    align-items: stretch;
    gap: 4px;
    margin-bottom: 10px;
  }
  .backup-type-label {
    white-space: normal;
  }
  .backup-select-display {
    font-size: 13px;
    padding: 0 10px;
  }
  .backup-divider {
    margin: 12px 0;
  }
}
</style>
