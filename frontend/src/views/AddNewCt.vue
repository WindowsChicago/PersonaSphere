<template>
  <div class="page-container">
    <div class="card uwp-add-card">
      <!-- 头像（桌面纵向，手机横向：头像左 + 按钮右） -->
      <div class="uwp-add-avatar">
        <div class="avatar-left">
          <img :src="avatarPreview || contactDefaultAvatar" @error="e => e.target.src = contactDefaultAvatar" class="avatar" alt="头像" @click="$refs.fileInput.click()" />
          <span class="avatar-hint-text" style="font-size:12px;color:#999;margin-top:4px;">点击头像上传</span>
        </div>
        <div class="avatar-right">
          <input ref="fileInput" type="file" accept="image/*" style="display:none;" @change="handleFileChange" />
          <button v-if="avatarPreview" class="btn btn-outline btn-sm" @click="resetAvatar"><span v-html="$icons.refresh"></span> <span class="btn-text">重置</span></button>
          <!-- 收藏按钮 -->
          <button
            class="btn btn-sm btn-fav"
            :class="{ 'is-fav': form.ctFavorite === 1 }"
            :title="form.ctFavorite === 1 ? '取消收藏' : '设为收藏'"
            @click="form.ctFavorite = form.ctFavorite === 1 ? 0 : 1"
          >
            <span v-html="form.ctFavorite === 1 ? $icons.starFilled : $icons.star"></span>
            <span class="btn-text">{{ form.ctFavorite === 1 ? '收藏' : '收藏' }}</span>
          </button>
        </div>
      </div>

      <!-- 表单（桌面双列，手机单列） -->
      <div class="uwp-add-form">
        <div class="grid-2">
          <div class="form-row-2">
            <div class="form-group"><label class="form-label">姓名 *</label><input v-model="form.ctName" class="form-input" placeholder="姓名" maxlength="10" /></div>
            <div class="form-group"><label class="form-label">性别 *</label><select v-model="form.ctMf" class="form-select"><option value="">请选择</option><option value="男">男</option><option value="女">女</option></select></div>
          </div>
          <div class="form-group"><label class="form-label">电话 *</label><input v-model="form.ctPhone" class="form-input" placeholder="11位手机号" maxlength="11" /></div>
          <div class="form-group"><label class="form-label">邮箱</label><input v-model="form.ctEm" class="form-input" placeholder="邮箱地址" maxlength="20" /></div>
          <div class="form-group"><label class="form-label">QQ</label><input v-model="form.ctQq" class="form-input" placeholder="QQ号" maxlength="11" /></div>
          <div class="form-group"><label class="form-label">微信</label><input v-model="form.ctWx" class="form-input" placeholder="微信号" maxlength="11" /></div>
          <div class="form-group"><label class="form-label">邮编</label><input v-model="form.ctYb" class="form-input" placeholder="6位邮编" maxlength="6" type="text" /></div>
          <div class="form-group"><label class="form-label">出生日期</label><input v-model="form.ctBirth" class="form-input" type="date" /></div>
        </div>
        <div class="form-group"><label class="form-label">地址</label><textarea v-model="form.ctAd" class="form-textarea" placeholder="请输入地址" maxlength="100"></textarea></div>
        <div class="btn-group-grid" style="margin-top:8px;">
          <button class="btn btn-primary" @click="handleAdd" :disabled="loading">{{ loading ? '添加中...' : '' }}<span v-html="$icons.save"></span> {{ loading ? '添加中...' : '添加' }}</button>
          <button class="btn btn-secondary" @click="$router.push('/ContactList')"><span v-html="$icons.back"></span> 返回</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'

export default {
  name: 'AddNewCt',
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
        ctAd: '',
        ctFavorite: 0
      },
      avatarFile: null,
      avatarPreview: '',
      loading: false
    }
  },
  computed: {
    contactDefaultAvatar() {
      const name = this.form.ctName.trim()
      if (name) {
        return this.$contactAvatar(name)
      }
      // 无姓名时：显示 "+" 占位符
      return "data:image/svg+xml," + encodeURIComponent(
        `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
          <rect width="100" height="100" rx="50" fill="#e2e8f0"/>
          <text x="50" y="58" font-size="36" font-family="Segoe UI, PingFang SC, Microsoft YaHei, sans-serif" font-weight="300" fill="#94a3b8" text-anchor="middle">+</text>
        </svg>`
      )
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
        toast.error('请选择图片文件')
        return
      }
      if (file.size > 5 * 1024 * 1024) {
        toast.error('图片大小不能超过5MB')
        return
      }
      this.avatarFile = file
      const reader = new FileReader()
      reader.onload = (event) => {
        this.avatarPreview = event.target.result
      }
      reader.readAsDataURL(file)
    },
    resetAvatar() {
      this.avatarFile = null
      this.avatarPreview = ''
      // 清空 file input，允许再次选择同一文件
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = ''
      }
    },
    validate() {
      if (!this.form.ctName.trim()) {
        toast.error('联系人姓名不能为空')
        return false
      }
      if (!this.form.ctMf) {
        toast.error('请选择性别')
        return false
      }
      if (!this.form.ctPhone.trim()) {
        toast.error('电话号码不能为空')
        return false
      }
      if (!/^\d{11}$/.test(this.form.ctPhone.trim())) {
        toast.error('电话号码必须为11位数字')
        return false
      }
      if (this.form.ctYb.trim() && !/^\d{6}$/.test(this.form.ctYb.trim())) {
        toast.error('邮编必须为6位数字')
        return false
      }
      if (this.form.ctEm.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.form.ctEm.trim())) {
        toast.error('邮箱格式不正确')
        return false
      }
      return true
    },
    async handleAdd() {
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
          ctAd: this.form.ctAd.trim(),
          ctFavorite: this.form.ctFavorite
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
          toast.success('添加联系人成功！')
          setTimeout(() => {
            this.$router.push('/ContactList')
          }, 1000)
        } else {
          toast.error(res.message || '添加失败')
        }
      } catch (e) {
        toast.error('添加请求失败，请检查服务器连接')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
