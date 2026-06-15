<template>
  <div>
    <NavBar />
    <div class="page-container" style="max-width:500px;">
      <h2 class="page-title">👤 账户设置</h2>

      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
      <div v-if="successMsg" class="alert alert-success">{{ successMsg }}</div>

      <!-- 头像 -->
      <div class="card" style="text-align:center;">
        <div class="upload-area" style="margin-bottom:8px;">
          <img :src="avatarPreview || avatarUrl" class="avatar" alt="头像" @click="$refs.fileInput.click()" @error="e => e.target.src = defaultAvatar" />
          <input ref="fileInput" type="file" accept="image/*" style="display:none;" @change="handleAvatarChange" />
          <div class="btn-group" style="margin-top:8px;">
            <button v-if="avatarFile" class="btn btn-primary btn-sm" @click="saveAvatar" :disabled="savingAvatar">
              {{ savingAvatar ? '保存中...' : '💾 保存' }}
            </button>
            <button v-if="userPic" class="btn btn-outline btn-sm" @click="resetAvatar" :disabled="resetting">
              {{ resetting ? '...' : '🔄 重置' }}
            </button>
          </div>
        </div>
      </div>

      <!-- 基本信息 -->
      <div class="card">
        <h3 style="margin-bottom:16px;font-size:16px;">基本信息</h3>
        <div class="form-group">
          <label class="form-label">用户ID</label>
          <input class="form-input" :value="userId" disabled style="background:#eee;" />
        </div>
      </div>

      <!-- 注销账户 -->
      <div class="card">
        <h3 style="margin-bottom:16px;font-size:16px;color:#ea4335;">⚠️ 注销账户</h3>
        <p style="font-size:13px;color:#999;margin-bottom:12px;">注销后将永久删除账户及所有联系人、事项数据，不可恢复。</p>
        <div class="form-group">
          <label class="form-label">输入密码确认</label>
          <input v-model="deletePwd" class="form-input" type="password" placeholder="请输入当前密码" maxlength="20" />
        </div>
        <button class="btn btn-danger" @click="handleDeleteAccount" :disabled="deleting">
          {{ deleting ? '注销中...' : '🗑️ 永久注销账户' }}
        </button>
      </div>

      <!-- 修改密码 -->
      <div class="card">
        <h3 style="margin-bottom:16px;font-size:16px;">🔒 修改密码</h3>
        <div class="form-group">
          <label class="form-label">旧密码</label>
          <input v-model="oldPassword" class="form-input" type="password" placeholder="请输入旧密码" maxlength="20" />
        </div>
        <div class="form-group">
          <label class="form-label">新密码</label>
          <input v-model="newPassword" class="form-input" type="password" placeholder="请输入新密码" maxlength="20" />
        </div>
        <div class="form-group">
          <label class="form-label">确认新密码</label>
          <input v-model="confirmPassword" class="form-input" type="password" placeholder="请再次输入新密码" maxlength="20" />
        </div>
        <button class="btn btn-primary" @click="handleChangePassword" :disabled="changingPwd">
          {{ changingPwd ? '修改中...' : '🔒 修改密码' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import NavBar from '../components/NavBar.vue'

export default {
  name: 'Profile',
  components: { NavBar },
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
