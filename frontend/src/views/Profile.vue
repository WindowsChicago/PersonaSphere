<template>
  <div class="page-container uwp-profile">
      <div class="uwp-columns">
        <!-- 左栏：头像 + 基本信息 + 修改密码 + 注销 -->
        <div class="uwp-left">
          <div class="card" style="text-align:center;">
            <div class="upload-area">
              <img :src="avatarPreview || avatarUrl" class="avatar" alt="头像" @click="$refs.fileInput.click()" @error="e => e.target.src = defaultAvatar" />
              <input ref="fileInput" type="file" accept="image/*" style="display:none;" @change="handleAvatarChange" />
              <div class="btn-group" style="margin-top:8px;justify-content:center;">
                <button v-if="avatarFile" class="btn btn-primary btn-sm" @click="saveAvatar" :disabled="savingAvatar">{{ savingAvatar ? '...' : '' }}<span v-html="$icons.save"></span> 保存</button>
                <button v-if="userPic" class="btn btn-outline btn-sm" @click="resetAvatar" :disabled="resetting"><span v-html="$icons.refresh"></span> 重置</button>
              </div>
            </div>
          </div>
          <div class="card">
            <h3 style="margin-bottom:10px;font-size:15px;font-weight:500;">基本信息</h3>
            <div class="form-group" style="margin-bottom:0;"><label class="form-label">用户ID</label><input class="form-input" :value="userId" disabled /></div>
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
                  :style="{ background: c.value, border: themeStore.accentColor === c.value ? '2px solid #fff' : '2px solid transparent', outline: themeStore.accentColor === c.value ? '2px solid '+c.value : 'none' }"
                  :title="c.name"
                  style="width:28px;height:28px;cursor:pointer;outline-offset:1px;"
                ></button>
                <input type="color" :value="themeStore.accentColor" @input="setAccentColor($event.target.value)"
                  style="width:28px;height:28px;border:none;cursor:pointer;padding:0;background:none;" title="自定义颜色" />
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
              <label class="form-label">玻璃模糊等级</label>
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
                <div v-if="themeStore.wallpaper" style="position:relative;margin-bottom:8px;border-radius:12px;overflow:hidden;">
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
              <div v-else style="position:relative;margin-bottom:8px;border-radius:12px;overflow:hidden;">
                <img :src="currentDefaultWallpaper" style="width:100%;height:80px;object-fit:cover;display:block;" alt="默认壁纸预览" />
                <span style="position:absolute;bottom:4px;left:8px;background:rgba(0,0,0,0.55);color:#fff;font-size:11px;padding:2px 8px;border-radius:10px;">跟随主题自动切换</span>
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
            <div class="btn-group">
              <button class="btn btn-primary btn-sm" @click="handleExport"><span v-html="$icons.download"></span> 导出备份</button>
              <button class="btn btn-outline btn-sm" @click="$refs.importFile.click()"><span v-html="$icons.upload"></span> 从备份恢复</button>
              <button class="btn btn-success btn-sm" @click="handleExportVcf" :disabled="exportingVcf"><span v-html="$icons.download"></span> {{ exportingVcf ? '导出中...' : '导出通讯录(.vcf)' }}</button>
              <button class="btn btn-outline btn-sm" @click="$refs.importVcfFile.click()" :disabled="importingVcf"><span v-html="$icons.upload"></span> {{ importingVcf ? '导入中...' : '导入通讯录(.vcf)' }}</button>
              <input ref="importFile" type="file" accept=".json" style="display:none;" @change="handleImport" />
              <input ref="importVcfFile" type="file" accept=".vcf" style="display:none;" @change="handleImportVcf" />
            </div>
          </div>
        </div>
      </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { theme, PRESET_COLORS, resetTheme as resetThemeAction, setAccentColor as setColor, getEffectiveWallpaper } from '../store/theme'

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
      exportingVcf: false,
      importingVcf: false,
      wallpaperUploading: false,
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
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) { this.$router.push('/Login'); return }
    this.userPic = sessionStorage.getItem('userPic') || ''
    this.avatarUrl = this.userPic ? `/uploads/${this.userPic}` : (this.defaultAvatar || '')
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
    /** 导出联系人数据为 JSON 备份 */
    async handleExport() {
      try {
        const res = await api.getContactList(this.userId, 1, 9999, 0)
        if (res.code === 200) {
          const contacts = res.data.list || []
          const backup = {
            version: '1.0',
            exportedAt: new Date().toISOString(),
            userId: this.userId,
            contacts: contacts
          }
          const blob = new Blob([JSON.stringify(backup, null, 2)], { type: 'application/json' })
          const url = URL.createObjectURL(blob)
          const a = document.createElement('a')
          a.href = url
          a.download = `contacts_backup_${this.userId}.json`
          a.click()
          URL.revokeObjectURL(url)
          toast.success('备份导出成功')
        }
      } catch (e) {
        toast.error('导出失败')
      }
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
