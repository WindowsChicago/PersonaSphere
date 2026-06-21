<template>
  <div class="page-container">
    <div v-if="contact" class="card uwp-add-card">
      <!-- 头像区域（桌面纵向，手机横向：头像左 + 按钮右） -->
      <div class="uwp-add-avatar">
        <div class="avatar-left">
          <img
            :src="avatarPreview || getAvatarUrl(contact.ctId)"
            @error="e => e.target.src = $contactAvatar(contact?.ctName || '?')"
            class="avatar"
            alt="头像"
            @click="$refs.fileInput.click()"
          />
          <span class="avatar-hint-text" style="font-size:12px;color:var(--text-muted);margin-top:4px;">点击更换头像</span>
        </div>
        <div class="avatar-right">
          <button v-if="picName" class="btn btn-outline btn-sm" @click="resetContactAvatar"><span v-html="$icons.refresh"></span> <span class="btn-text">重置</span></button>
          <input ref="fileInput" type="file" accept="image/*" style="display:none;" @change="handleFileChange" />
          <!-- 收藏按钮（仅点击更新后才生效） -->
          <button
            class="btn btn-sm btn-fav"
            :class="{ 'is-fav': form.ctFavorite === 1 }"
            :title="form.ctFavorite === 1 ? '取消收藏（需点更新）' : '设为收藏（需点更新）'"
            @click="form.ctFavorite = form.ctFavorite === 1 ? 0 : 1"
          >
            <span v-html="form.ctFavorite === 1 ? $icons.starFilled : $icons.star"></span>
            <span class="btn-text">{{ form.ctFavorite === 1 ? '收藏' : '收藏' }}</span>
          </button>
        </div>
        <div class="avatar-bottom">
          <span class="badge" style="font-size:11px;opacity:0.7;">{{ contact.ctId }}</span>
        </div>
      </div>

      <!-- 表单区域（桌面双列，手机单列） -->
      <div class="uwp-add-form">
        <div class="grid-2">
          <div class="form-row-2">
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
          </div>
          <div class="form-group">
            <label class="form-label">电话 *</label>
            <div style="display:flex;gap:6px;align-items:center;">
              <input v-model="form.ctPhone" class="form-input" maxlength="11" style="flex:1;" />
              <a :href="'tel:' + form.ctPhone" class="btn btn-sm btn-outline icon-only-btn" title="拨号"><span v-html="$icons.phone"></span></a>
              <a :href="'sms:' + form.ctPhone" class="btn btn-sm btn-outline icon-only-btn" title="发短信"><span v-html="$icons.sms"></span></a>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">邮箱</label>
            <div style="display:flex;gap:6px;align-items:center;">
              <input v-model="form.ctEm" class="form-input" maxlength="20" style="flex:1;" />
              <a :href="'mailto:' + form.ctEm" class="btn btn-sm btn-outline icon-only-btn" title="发邮件"><span v-html="$icons.mail"></span></a>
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
            <input v-model="form.ctBirth" class="form-input" type="date" />
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">地址</label>
          <textarea v-model="form.ctAd" class="form-textarea" maxlength="100"></textarea>
        </div>
        <div class="btn-group-grid" style="margin-top:8px;">
          <button class="btn btn-primary" @click="handleUpdate" :disabled="loading">
            <span v-html="$icons.save"></span> {{ loading ? '更新' : '更新' }}
          </button>
          <button class="btn btn-warning" @click="goMatter"><span v-html="$icons.list"></span> 相关事项</button>
          <button class="btn btn-success" @click="goAddMatter"><span v-html="$icons.add"></span> 添加事项</button>
          <button class="btn btn-secondary" @click="goBack"><span v-html="$icons.back"></span> 返回</button>
        </div>
      </div>
    </div>

    <div v-else class="card" style="text-align:center;padding:40px;color:var(--text-muted);">
      加载中...
    </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'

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
        ctAd: '',
        ctFavorite: 0
      },
      avatarFile: null,
      avatarPreview: '',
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
      return this.$contactAvatar(this.contact?.ctName || '?')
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
            ctAd: this.contact.ctAd || '',
            ctFavorite: this.contact.ctFavorite != null ? this.contact.ctFavorite : 0
          }
        } else {
          toast.error(res.message || '加载详情失败')
        }
      } catch (e) {
        toast.error('加载详情失败')
      }
    },
    handleFileChange(e) {
      const file = e.target.files[0]
      if (!file) return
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
    validate() {
      if (!this.form.ctName.trim()) {
        toast.error('联系人姓名不能为空')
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
    async handleUpdate() {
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
          ctAd: this.form.ctAd.trim(),
          ctFavorite: this.form.ctFavorite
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
          toast.success('更新成功！')
          setTimeout(() => this.loadDetail(), 500)
        } else {
          toast.error(res.message || '更新失败')
        }
      } catch (e) {
        toast.error('更新请求失败')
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
          toast.success('头像已重置')
        } else {
          toast.error(res.message || '重置失败')
        }
      } catch (e) { toast.error('重置失败') }
    },
    goMatter() {
      this.$router.push({ path: '/Matter', query: { ctId: this.ctId } })
    },
    goAddMatter() {
      this.$router.push({ path: '/AddMatter', query: { ctId: this.ctId } })
    },
    goBack() {
      this.$router.back()
    }
  }
}
</script>
