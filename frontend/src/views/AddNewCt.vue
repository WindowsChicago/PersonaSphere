<template>
  <div>
    <NavBar />
    <div class="page-container" style="max-width:600px;">
      <h2 class="page-title">➕ 添加联系人</h2>

      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
      <div v-if="successMsg" class="alert alert-success">{{ successMsg }}</div>

      <div class="card">
        <!-- 头像上传 -->
        <div class="upload-area" style="margin-bottom:20px;">
          <img
            :src="avatarPreview || defaultAvatar" @error="e => e.target.src = defaultAvatar"
            class="avatar"
            alt="头像"
            @click="$refs.fileInput.click()"
          />
          <span style="font-size:12px;color:#999;">点击头像上传</span>
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display:none;"
            @change="handleFileChange"
          />
        </div>

        <div class="form-group">
          <label class="form-label">姓名 *</label>
          <input v-model="form.ctName" class="form-input" placeholder="请输入联系人姓名" maxlength="10" />
        </div>

        <div class="form-group">
          <label class="form-label">性别 *</label>
          <select v-model="form.ctMf" class="form-select">
            <option value="">请选择性别</option>
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </div>

        <div class="form-group">
          <label class="form-label">电话 *</label>
          <input v-model="form.ctPhone" class="form-input" placeholder="请输入11位手机号" maxlength="11" />
        </div>

        <div class="form-group">
          <label class="form-label">邮箱</label>
          <input v-model="form.ctEm" class="form-input" placeholder="请输入邮箱地址" maxlength="20" />
        </div>

        <div class="form-group">
          <label class="form-label">QQ</label>
          <input v-model="form.ctQq" class="form-input" placeholder="请输入QQ号码" maxlength="11" />
        </div>

        <div class="form-group">
          <label class="form-label">微信</label>
          <input v-model="form.ctWx" class="form-input" placeholder="请输入微信号" maxlength="11" />
        </div>

        <div class="form-group">
          <label class="form-label">邮编</label>
          <input v-model="form.ctYb" class="form-input" placeholder="请输入6位邮编" maxlength="6" type="text" />
        </div>

        <div class="form-group">
          <label class="form-label">出生日期</label>
          <input v-model="form.ctBirth" class="form-input" placeholder="如: 1990-01-15" maxlength="10" />
        </div>

        <div class="form-group">
          <label class="form-label">地址</label>
          <textarea v-model="form.ctAd" class="form-textarea" placeholder="请输入地址" maxlength="100"></textarea>
        </div>

        <div class="btn-group" style="margin-top:20px;">
          <button class="btn btn-primary" @click="handleAdd" :disabled="loading">
            {{ loading ? '添加中...' : '✅ 添加' }}
          </button>
          <button class="btn btn-secondary" @click="$router.push('/ContactList')">↩ 返回</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import NavBar from '../components/NavBar.vue'

export default {
  name: 'AddNewCt',
  components: { NavBar },
  data() {
    return {
      userId: '',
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
    }
  },
  methods: {
    handleFileChange(e) {
      const file = e.target.files[0]
      if (!file) return
      // 文件类型校验
      if (!file.type.startsWith('image/')) {
        alert('请选择图片文件')
        return
      }
      // 文件大小校验（最大5MB）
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
      if (!this.form.ctMf) {
        this.errorMsg = '请选择性别'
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
    async handleAdd() {
      this.errorMsg = ''
      this.successMsg = ''

      if (!this.validate()) return

      this.loading = true
      try {
        const res = await api.addContact({
          userId: this.userId,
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
          const newCtId = res.data.ctId
          // 如果有上传头像，则上传
          if (this.avatarFile && newCtId) {
            try {
              await api.uploadContactPic(this.avatarFile, newCtId)
            } catch (e) {
              console.error('头像上传失败:', e)
            }
          }
          this.successMsg = '添加联系人成功！'
          setTimeout(() => {
            this.$router.push('/ContactList')
          }, 1000)
        } else {
          this.errorMsg = res.message || '添加失败'
        }
      } catch (e) {
        this.errorMsg = '添加请求失败，请检查服务器连接'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
