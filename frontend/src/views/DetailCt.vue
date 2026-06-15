<template>
  <div class="page-container" style="max-width:600px;">
      <h2 class="page-title"><span v-html="$icons.detail" style="vertical-align:middle;margin-right:6px;"></span>联系人详情</h2>

      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
      <div v-if="successMsg" class="alert alert-success">{{ successMsg }}</div>

      <div class="card" v-if="contact">
        <!-- 头像 -->
        <div class="upload-area" style="margin-bottom:20px;">
          <img
            :src="avatarPreview || getAvatarUrl(contact.ctId)" @error="e => e.target.src = defaultAvatar"
            class="avatar"
            alt="头像"
            @click="$refs.fileInput.click()"
          />
          <span style="font-size:12px;color:#999;">点击更换头像</span>
          <button v-if="picName" class="btn btn-outline btn-sm" style="margin-top:6px;" @click="resetContactAvatar"><span v-html="$icons.refresh"></span> 重置</button>
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display:none;"
            @change="handleFileChange"
          />
        </div>

        <div class="form-group">
          <label class="form-label">联系人ID</label>
          <input class="form-input" :value="contact.ctId" disabled style="background:#eee;" />
        </div>

        <div class="form-group">
          <label class="form-label">姓名 *</label>
          <input v-model="form.ctName" class="form-input" maxlength="10" />
        </div>

        <div class="form-group">
          <label class="form-label">性别 *</label>
          <select v-model="form.ctMf" class="form-select">
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </div>

        <div class="form-group">
          <label class="form-label">电话 *</label>
          <div style="display:flex;gap:6px;align-items:center;">
            <input v-model="form.ctPhone" class="form-input" maxlength="11" style="flex:1;" />
            <a :href="'tel:' + form.ctPhone" class="btn btn-sm btn-outline" style="white-space:nowrap;" title="拨号"><span v-html="$icons.phone"></span></a>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">邮箱</label>
          <div style="display:flex;gap:6px;align-items:center;">
            <input v-model="form.ctEm" class="form-input" maxlength="20" style="flex:1;" />
            <a :href="'mailto:' + form.ctEm" class="btn btn-sm btn-outline" style="white-space:nowrap;" title="发邮件"><span v-html="$icons.mail"></span></a>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">QQ</label>
          <input v-model="form.ctQq" class="form-input" maxlength="11" />
        </div>

        <div class="form-group">
          <label class="form-label">微信</label>
          <input v-model="form.ctWx" class="form-input" maxlength="11" />
        </div>

        <div class="form-group">
          <label class="form-label">邮编</label>
          <input v-model="form.ctYb" class="form-input" maxlength="6" />
        </div>

        <div class="form-group">
          <label class="form-label">出生日期</label>
          <input v-model="form.ctBirth" class="form-input" maxlength="10" />
        </div>

        <div class="form-group">
          <label class="form-label">地址</label>
          <textarea v-model="form.ctAd" class="form-textarea" maxlength="100"></textarea>
        </div>

        <div class="btn-group" style="margin-top:20px;">
          <button class="btn btn-primary" @click="handleUpdate" :disabled="loading">
            {{ loading ? '更新中...' : '' }}<span v-html="$icons.save"></span> {{ loading ? '更新中...' : '更新' }}
          </button>
          <button class="btn btn-warning" @click="goMatter"><span v-html="$icons.list"></span> 事项</button>
          <button class="btn btn-secondary" @click="goBack"><span v-html="$icons.back"></span> 返回</button>
        </div>
      </div>

      <div v-else class="card" style="text-align:center;padding:40px;color:#999;">
        加载中...
      </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'DetailCt',
  data() {
    return {
      userId: '',
      ctId: '',
      ctDelete: 0,
      contact: null,
      picName: '',
      form: {
        ctName: '',
        ctMf: '',
        ctPhone: '',
        ctEm: '',
        ctQq: '',
        ctWx: '',
        ctYb: '',
        ctBirth: '',
        ctAd: ''
      },
      avatarFile: null,
      avatarPreview: '',
      errorMsg: '',
      successMsg: '',
      loading: false
    }
  },
  created() {
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    this.ctId = this.$route.query.ctId
    // 根据来源决定ctDelete：从黑名单进入时ctDelete=1，否则为0
    this.ctDelete = parseInt(this.$route.query.ctDelete || '0')
    if (!this.ctId) {
      this.$router.push('/ContactList')
      return
    }
    this.loadDetail()
  },
  methods: {
    getAvatarUrl(ctId) {
      if (this.picName) {
        return `/uploads/${this.picName}`
      }
      return this.defaultAvatar || ''
    },
    /** 加载联系人详情及头像信息 */
    async loadDetail() {
      try {
        const res = await api.getContactDetail(this.ctId, this.ctDelete)
        if (res.code === 200) {
          this.contact = res.data.contact
          this.picName = res.data.picName
          this.form = {
            ctName: this.contact.ctName || '',
            ctMf: this.contact.ctMf || '',
            ctPhone: this.contact.ctPhone || '',
            ctEm: this.contact.ctEm || '',
            ctQq: this.contact.ctQq || '',
            ctWx: this.contact.ctWx || '',
            ctYb: this.contact.ctYb || '',
            ctBirth: this.contact.ctBirth || '',
            ctAd: this.contact.ctAd || ''
          }
        } else {
          this.errorMsg = res.message || '加载详情失败'
        }
      } catch (e) {
        this.errorMsg = '加载详情失败'
      }
    },
    handleFileChange(e) {
      const file = e.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) {
        alert('请选择图片文件')
        return
      }
      if (file.size > 5 * 1024 * 1024) {
        alert('图片大小不能超过5MB')
        return
      }
      this.avatarFile = file
      const reader = new FileReader()
      reader.onload = (event) => {
        this.avatarPreview = event.target.result
      }
      reader.readAsDataURL(file)
    },
    validate() {
      if (!this.form.ctName.trim()) {
        this.errorMsg = '联系人姓名不能为空'
        return false
      }
      if (!this.form.ctPhone.trim()) {
        this.errorMsg = '电话号码不能为空'
        return false
      }
      if (!/^\d{11}$/.test(this.form.ctPhone.trim())) {
        this.errorMsg = '电话号码必须为11位数字'
        return false
      }
      if (this.form.ctYb.trim() && !/^\d{6}$/.test(this.form.ctYb.trim())) {
        this.errorMsg = '邮编必须为6位数字'
        return false
      }
      if (this.form.ctEm.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.form.ctEm.trim())) {
        this.errorMsg = '邮箱格式不正确'
        return false
      }
      return true
    },
    async handleUpdate() {
      this.errorMsg = ''
      this.successMsg = ''

      if (!this.validate()) return

      this.loading = true
      try {
        const res = await api.updateContact({
          ctId: this.ctId,
          ctName: this.form.ctName.trim(),
          ctMf: this.form.ctMf,
          ctPhone: this.form.ctPhone.trim(),
          ctEm: this.form.ctEm.trim(),
          ctQq: this.form.ctQq.trim(),
          ctWx: this.form.ctWx.trim(),
          ctYb: this.form.ctYb.trim(),
          ctBirth: this.form.ctBirth.trim(),
          ctAd: this.form.ctAd.trim()
        })
        if (res.code === 200) {
          // 如果有上传头像，则上传
          if (this.avatarFile) {
            try {
              await api.uploadContactPic(this.avatarFile, this.ctId)
            } catch (e) {
              console.error('头像上传失败:', e)
            }
          }
          this.successMsg = '更新成功！'
          setTimeout(() => this.loadDetail(), 500)
        } else {
          this.errorMsg = res.message || '更新失败'
        }
      } catch (e) {
        this.errorMsg = '更新请求失败'
      } finally {
        this.loading = false
      }
    },
    /** 重置联系人头像为默认图标 */
    async resetContactAvatar() {
      if (!confirm('确定重置为默认头像吗？')) return
      try {
        const res = await api.resetContactAvatar(this.ctId)
        if (res.code === 200) {
          this.picName = ''
          this.avatarPreview = ''
          alert('头像已重置')
        } else {
          alert(res.message || '重置失败')
        }
      } catch (e) { alert('重置失败') }
    },
    goMatter() {
      this.$router.push({ path: '/Matter', query: { ctId: this.ctId } })
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>
