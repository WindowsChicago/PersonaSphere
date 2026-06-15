<template>
  <div class="page-container uwp-profile">
      <h2 class="page-title"><span v-html="$icons.detail" style="vertical-align:middle;margin-right:6px;"></span>账户设置</h2>
      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
      <div v-if="successMsg" class="alert alert-success">{{ successMsg }}</div>

      <div class="uwp-columns">
        <!-- 左栏：头像 + 基本信息 + 注销 -->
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
            <div class="form-group" style="margin-bottom:0;"><label class="form-label">用户ID</label><input class="form-input" :value="userId" disabled style="background:#eee;" /></div>
          </div>
          <div class="card">
            <h3 style="margin-bottom:10px;font-size:15px;font-weight:500;color:#ea4335;"><span v-html="$icons.alert" style="vertical-align:middle;margin-right:4px;"></span>注销账户</h3>
            <p style="font-size:12px;color:#999;margin-bottom:8px;">注销后永久删除所有数据，不可恢复。</p>
            <div class="form-group"><input v-model="deletePwd" class="form-input" type="password" placeholder="输入密码确认" maxlength="20" /></div>
            <button class="btn btn-danger btn-sm" @click="handleDeleteAccount" :disabled="deleting"><span v-html="$icons.trash"></span> {{ deleting ? '注销中...' : '永久注销' }}</button>
          </div>
        </div>

        <!-- 右栏：修改密码 + 数据备份 -->
        <div class="uwp-right">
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
            <h3 style="margin-bottom:12px;font-size:15px;font-weight:500;">数据备份与恢复</h3>
            <div class="btn-group">
              <button class="btn btn-primary btn-sm" @click="handleExport"><span v-html="$icons.download"></span> 导出备份</button>
              <button class="btn btn-outline btn-sm" @click="$refs.importFile.click()"><span v-html="$icons.upload"></span> 从备份恢复</button>
              <input ref="importFile" type="file" accept=".json" style="display:none;" @change="handleImport" />
            </div>
            <p v-if="backupMsg" :class="backupOk ? 'alert alert-success' : 'alert alert-error'" style="margin-top:10px;margin-bottom:0;padding:8px 12px;font-size:12px;">{{ backupMsg }}</p>
          </div>
        </div>
      </div>
  </div>
</template>

<script>
import api from '../api'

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
      successMsg: ''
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
      if (!file.type.startsWith('image/')) { alert('请选择图片文件'); return }
      if (file.size > 5 * 1024 * 1024) { alert('图片不能超过5MB'); return }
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
          this.successMsg = '头像已更新'
          setTimeout(() => { this.successMsg = '' }, 2000)
        } else {
          this.errorMsg = data.message || '保存失败'
        }
      } catch (e) {
        this.errorMsg = '头像保存失败'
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
          this.successMsg = '头像已重置'
        } else {
          this.errorMsg = res.message || '重置失败'
        }
      } catch (e) {
        this.errorMsg = '重置失败'
      } finally { this.resetting = false }
    },
    async handleDeleteAccount() {
      if (!this.deletePwd) { this.errorMsg = '请输入密码'; return }
      if (!confirm('注销后所有数据将永久删除，不可恢复！确定继续吗？')) return
      if (!confirm('最后一次确认：真的要注销账户吗？')) return
      this.deleting = true
      try {
        const res = await api.deleteAccount(this.userId, this.deletePwd)
        if (res.code === 200) {
          alert('账户已注销')
          sessionStorage.clear()
          this.$router.push('/Register')
        } else {
          this.errorMsg = res.message || '注销失败'
        }
      } catch (e) { this.errorMsg = '请求失败' }
      finally { this.deleting = false }
    },
    async handleChangePassword() {
      this.errorMsg = ''
      this.successMsg = ''
      if (!this.oldPassword) { this.errorMsg = '请输入旧密码'; return }
      if (!this.newPassword) { this.errorMsg = '请输入新密码'; return }
      if (this.newPassword.length > 20) { this.errorMsg = '密码不能超过20位'; return }
      if (this.newPassword !== this.confirmPassword) { this.errorMsg = '两次密码不一致'; return }

      this.changingPwd = true
      try {
        const res = await api.changePassword(this.userId, this.oldPassword, this.newPassword)
        if (res.code === 200) {
          this.successMsg = '密码修改成功'
          this.oldPassword = ''; this.newPassword = ''; this.confirmPassword = ''
        } else {
          this.errorMsg = res.message || '修改失败'
        }
      } catch (e) {
        this.errorMsg = '请求失败'
      } finally {
        this.changingPwd = false
      }
    }
  }
}
</script>
