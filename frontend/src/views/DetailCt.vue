<template>
  <div class="page-container">
    <div v-if="contact" class="card uwp-add-card">
      <!-- 头像区域（桌面纵向，手机横向：头像左 + 按钮右） -->
      <div class="uwp-add-avatar">
        <div class="avatar-left">
          <img
            :src="avatarPreview || getAvatarUrl(contact.ctId)"
            @error="e => e.target.src = $contactAvatar(contact?.ctName || '?')"
            class="avatar img-save-allowed"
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
              <input v-model="form.ctName" class="form-input" maxlength="10" @input="onNameOrPhoneInput" />
            </div>
            <div class="form-group">
              <label class="form-label">性别 *</label>
              <select v-model="form.ctMf" class="form-select">
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </div>
          </div>
          <div class="form-group phone-field-wrapper">
            <label class="form-label">电话 *</label>
            <div style="display:flex;gap:6px;align-items:center;">
              <input v-model="form.ctPhone" class="form-input" maxlength="11" style="flex:1;" @input="onNameOrPhoneInput" />
              <a :href="'tel:' + form.ctPhone" class="btn btn-sm btn-outline icon-only-btn" title="拨号"><span v-html="$icons.phone"></span></a>
              <a :href="'sms:' + form.ctPhone" class="btn btn-sm btn-outline icon-only-btn" title="发短信"><span v-html="$icons.sms"></span></a>
            </div>
            <!-- 非入侵式浮窗提示 -->
            <div v-if="duplicateInfo" class="duplicate-float-tip">
              <svg class="dup-alert-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <circle cx="12" cy="12" r="10"/>
                <line x1="12" y1="8" x2="12" y2="13"/>
                <circle cx="12" cy="16.5" r="1.2" fill="currentColor" stroke="none"/>
              </svg>
              <span>已存在同名同电话联系人：</span>
              <span class="dup-match" v-for="(d, i) in duplicateInfo" :key="i">
                {{ d.ctName }}（{{ d.ctPhone }}）{{ i < duplicateInfo.length - 1 ? '、' : '' }}
              </span>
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
          <div class="form-row-2">
            <div class="form-group">
              <label class="form-label">邮编</label>
              <input v-model="form.ctYb" class="form-input" maxlength="6" />
            </div>
            <div class="form-group">
              <label class="form-label">出生日期</label>
              <input v-model="form.ctBirth" class="form-input" type="date" />
            </div>
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">地址</label>
          <textarea v-model="form.ctAd" class="form-textarea" maxlength="100"></textarea>
        </div>
        <!-- 分组编辑区域 -->
        <div class="form-group group-section">
          <label class="form-label">所属分组</label>
          <div class="group-tags-container">
            <template v-if="contactGroups.length > 0">
              <span v-for="g in contactGroups" :key="g.groupId" class="group-tag" :style="{ backgroundColor: g.groupColor || '#0078D4' }">
                {{ g.groupName }}
                <button class="group-tag-remove" @click="removeGroup(g.groupId)" title="移出此分组">&times;</button>
              </span>
            </template>
            <span v-else class="group-empty-hint">尚未加入任何分组</span>
          </div>
          <div class="group-add-row">
            <select v-model="selectedGroupId" class="form-select group-add-select">
              <option value="">选择分组</option>
              <option v-for="g in availableGroups" :key="g.groupId" :value="g.groupId">{{ g.groupName }}</option>
            </select>
            <button class="btn btn-sm btn-primary" @click="addGroupToContact" :disabled="!selectedGroupId">
              <span v-html="$icons.add"></span> 加入
            </button>
            <button class="btn btn-sm btn-outline" @click="showGroupManager = !showGroupManager">
              <span v-html="$icons.settings"></span> {{ showGroupManager ? '收起' : '管理' }}
            </button>
          </div>
          <Transition name="group-manager-slide">
            <div v-if="showGroupManager" class="group-manager">
              <div class="group-manager-header">
                <span>分组管理</span>
                <span class="group-manager-count">{{ allUserGroups.length }} 个分组</span>
              </div>
              <div class="group-manager-list">
                <div v-if="allUserGroups.length === 0" class="group-manager-empty">暂无分组，请在下方新建</div>
                <div class="group-manager-item" v-for="g in allUserGroups" :key="g.groupId">
                  <div class="group-item-color">
                    <input v-model="g.groupColor" type="color" />
                  </div>
                  <input v-model="g.groupName" class="form-input group-item-name" maxlength="10" placeholder="分组名称" />
                  <span class="group-item-count">{{ g.contactCount ?? 0 }} 人</span>
                  <button class="btn btn-sm btn-primary group-item-save" @click="saveGroup(g)" :disabled="!g.groupName.trim()">保存</button>
                  <button class="btn btn-sm btn-danger group-item-del" @click="deleteGroup(g.groupId)">删除</button>
                </div>
              </div>
              <div class="group-manager-divider"></div>
              <div class="group-manager-new">
                <div class="group-item-color">
                  <input v-model="newGroupColor" type="color" />
                </div>
                <input v-model="newGroupName" class="form-input group-item-name" maxlength="10" placeholder="输入新分组名称" @keyup.enter="createGroup" />
                <button class="btn btn-sm btn-success group-item-create" @click="createGroup" :disabled="!newGroupName.trim()">创建分组</button>
              </div>
            </div>
          </Transition>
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
import { confirm } from '../utils/confirm'
import { registerSaveShortcut, unregisterSaveShortcut } from '../composables/useKeyboardShortcuts'
import { detailFormState, resetDetailFormState } from '../store/detailForm'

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
      loading: false,
      // 分组相关
      contactGroups: [],
      allUserGroups: [],
      selectedGroupId: '',
      showGroupManager: false,
      newGroupName: '',
      newGroupColor: '#0078D4',
      // 去重检测
      duplicateTimer: null,
      duplicateInfo: null,
      duplicateChecking: false
    }
  },
  computed: {
    /** 可选分组 = 所有用户分组 - 联系人已有分组 */
    availableGroups() {
      if (!this.allUserGroups || !this.contactGroups) return []
      const existingIds = new Set(this.contactGroups.map(g => g.groupId))
      return this.allUserGroups.filter(g => !existingIds.has(g.groupId))
    }
  },
  created() {
    resetDetailFormState()
    detailFormState.saveHandler = () => this.handleUpdate()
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
    // 记录最近访问时间到后端（首页最近联系人功能）
    if (this.ctDelete === 0) {
      api.recordContactAccess(this.ctId).catch(() => {})
    }
    this.loadDetail()
  },
  methods: {
    _checkGroupsChanged() {
      if (!this._initialContactGroups) return false
      const current = this.contactGroups.map(g => g.groupId)
      if (current.length !== this._initialContactGroups.length) return true
      return current.some((id, i) => id !== this._initialContactGroups[i])
    },
    getAvatarUrl(ctId) {
      if (this.picName) {
        return `/uploads/${this.picName}`
      }
      return this.$contactAvatar(this.contact?.ctName || '?')
    },
    /** 加载联系人详情及头像、分组信息 */
    async loadDetail() {
      try {
        const res = await api.getContactDetail(this.ctId, this.ctDelete)
        if (res.code === 200) {
          this.contact = res.data.contact
          this.picName = res.data.picName
          this.contactGroups = res.data.contact.groups || []
          this._initialFormSnapshot = null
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
          // 记录初始快照，用于脏检测
          this._initialFormSnapshot = { ...this.form }
          this._initialContactGroups = this.contactGroups.map(g => g.groupId)
          detailFormState.isDirty = false
        } else {
          toast.error(res.message || '加载详情失败')
        }
        // 加载用户所有分组
        await this.loadAllGroups()
      } catch (e) {
        toast.error('加载详情失败')
      }
    },
    /** 加载用户的所有分组 */
    async loadAllGroups() {
      try {
        const res = await api.getUserGroups(this.userId)
        if (res.code === 200) {
          this.allUserGroups = (res.data || []).map(g => ({
            ...g,
            groupName: g.groupName || '',
            groupColor: g.groupColor || '#0078D4'
          }))
        }
      } catch (e) { console.error('加载分组失败', e) }
    },
    /** 添加分组到联系人 */
    async addGroupToContact() {
      if (!this.selectedGroupId) return
      const newGroupIds = [...this.contactGroups.map(g => g.groupId), this.selectedGroupId]
      try {
        const res = await api.setContactGroups(this.ctId, newGroupIds)
        if (res.code === 200) {
          const added = this.allUserGroups.find(g => g.groupId === this.selectedGroupId)
          if (added) this.contactGroups.push({ ...added })
          this.selectedGroupId = ''
        } else {
          toast.error(res.message || '添加分组失败')
        }
      } catch (e) { toast.error('添加分组失败') }
    },
    /** 从联系人移除分组 */
    async removeGroup(groupId) {
      const newGroupIds = this.contactGroups.filter(g => g.groupId !== groupId).map(g => g.groupId)
      try {
        const res = await api.setContactGroups(this.ctId, newGroupIds)
        if (res.code === 200) {
          this.contactGroups = this.contactGroups.filter(g => g.groupId !== groupId)
        } else {
          toast.error(res.message || '移除分组失败')
        }
      } catch (e) { toast.error('移除分组失败') }
    },
    /** 创建新分组 */
    async createGroup() {
      const name = this.newGroupName.trim()
      if (!name) return
      try {
        const res = await api.addGroup(this.userId, name, this.newGroupColor)
        if (res.code === 200) {
          toast.success('分组创建成功')
          this.newGroupName = ''
          this.newGroupColor = '#0078D4'
          await this.loadAllGroups()
        } else {
          toast.error(res.message || '创建分组失败')
        }
      } catch (e) { toast.error('创建分组失败') }
    },
    /** 保存分组更新 */
    async saveGroup(g) {
      try {
        const res = await api.updateGroup(g.groupId, g.groupName, g.groupColor)
        if (res.code === 200) {
          toast.success('分组已更新')
          // 同步更新 contactGroups 中的相同分组
          const idx = this.contactGroups.findIndex(cg => cg.groupId === g.groupId)
          if (idx >= 0) {
            this.contactGroups[idx].groupName = g.groupName
            this.contactGroups[idx].groupColor = g.groupColor
          }
        } else {
          toast.error(res.message || '更新失败')
        }
      } catch (e) { toast.error('更新失败') }
    },
    /** 删除分组 */
    async deleteGroup(groupId) {
      if (!await confirm.show({ message: '确定删除该分组吗？分组下的联系人不会被删除。', type: 'warning' })) return
      try {
        const res = await api.deleteGroup(groupId)
        if (res.code === 200) {
          toast.success('分组已删除')
          this.contactGroups = this.contactGroups.filter(g => g.groupId !== groupId)
          await this.loadAllGroups()
        } else {
          toast.error(res.message || '删除失败')
        }
      } catch (e) { toast.error('删除失败') }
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
      this.avatarPreview = ''
      const reader = new FileReader()
      reader.onload = (event) => {
        this.avatarPreview = event.target.result
      }
      reader.readAsDataURL(file)
      detailFormState.isDirty = true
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
    /** 姓名/电话输入时触发去重检测（防抖） */
    onNameOrPhoneInput() {
      if (this.duplicateTimer) clearTimeout(this.duplicateTimer)
      this.duplicateTimer = setTimeout(() => {
        this.checkDuplicate()
      }, 400)
    },
    /** 调用后端检测姓名和电话都重复的联系人 */
    async checkDuplicate() {
      const ctName = this.form.ctName.trim()
      const ctPhone = this.form.ctPhone.trim()
      if (!ctName || !ctPhone) {
        this.duplicateInfo = null
        return
      }
      this.duplicateChecking = true
      try {
        const res = await api.checkDuplicateContact(this.userId, ctName, ctPhone, this.ctId)
        if (res.code === 200 && Array.isArray(res.data)) {
          const dups = res.data.filter(d => d.ctName === ctName && d.ctPhone === ctPhone)
          this.duplicateInfo = dups.length > 0 ? dups : null
        } else {
          this.duplicateInfo = null
        }
      } catch (e) {
        console.error('去重检测失败:', e)
        this.duplicateInfo = null
      } finally {
        this.duplicateChecking = false
      }
    },
    async handleUpdate() {
      if (!this.validate()) return

      // 检测到重复时弹窗确认
      if (this.duplicateInfo && this.duplicateInfo.length > 0) {
        const names = this.duplicateInfo.map(d => d.ctName + '(' + d.ctPhone + ')').join('、')
        if (!await confirm.show(`已存在同名同电话的联系人：${names}\n\n确定要继续更新吗？`)) {
          return
        }
      }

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
          detailFormState.isDirty = false
          this._initialFormSnapshot = { ...this.form }
          this._initialContactGroups = this.contactGroups.map(g => g.groupId)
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
      if (!await confirm.show('确定重置为默认头像吗？')) return
      try {
        const res = await api.resetContactAvatar(this.ctId)
        if (res.code === 200) {
          this.picName = ''
          this.avatarPreview = ''
          this.avatarFile = null
          // 清空 file input，允许再次选择同一文件
          if (this.$refs.fileInput) {
            this.$refs.fileInput.value = ''
          }
          toast.success('头像已重置')
          // 重新评估脏状态（头像已重置到服务器，若仅头像变更过则表单恢复干净）
          this._recheckDirty()
        } else {
          toast.error(res.message || '重置失败')
        }
      } catch (e) { toast.error('重置失败') }
    },
    /** 重新检查表单脏状态（不含头像） */
    _recheckDirty() {
      if (!this._initialFormSnapshot || !this.contact) return
      const formChanged = Object.keys(this.form).some(k => this.form[k] !== this._initialFormSnapshot[k])
      const groupsChanged = this._checkGroupsChanged()
      detailFormState.isDirty = formChanged || groupsChanged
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
  },
  mounted() {
    registerSaveShortcut(this.handleUpdate)
  },
  beforeDestroy() {
    unregisterSaveShortcut(this.handleUpdate)
    resetDetailFormState()
  },
  beforeRouteLeave(to, from, next) {
    if (detailFormState.isDirty) {
      confirm.show({
        message: '您有未保存的修改，确定要放弃吗？',
        type: 'warning',
        confirmText: '放弃修改',
        cancelText: '继续编辑'
      }).then(ok => {
        if (ok) {
          detailFormState.isDirty = false
          next()
        } else {
          next(false)
        }
      })
    } else {
      next()
    }
  },
  watch: {
    form: {
      handler() {
        if (!this._initialFormSnapshot || !this.contact) return
        const formChanged = Object.keys(this.form).some(k => this.form[k] !== this._initialFormSnapshot[k])
        const groupsChanged = this._checkGroupsChanged()
        detailFormState.isDirty = formChanged || groupsChanged
      },
      deep: true
    },
    contactGroups: {
      handler() {
        if (!this._initialFormSnapshot || !this.contact) return
        const formChanged = Object.keys(this.form).some(k => this.form[k] !== this._initialFormSnapshot[k])
        const groupsChanged = this._checkGroupsChanged()
        detailFormState.isDirty = formChanged || groupsChanged
      },
      deep: true
    }
  }
}
</script>

<style scoped>
/* ===== 去重检测浮动提示 — 主题自适应 ===== */
.phone-field-wrapper {
  position: relative;
}
.duplicate-float-tip {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  padding: 8px 12px;
  background: var(--bg-card);
  border: 1px solid rgba(234, 67, 53, 0.35);
  border-radius: 0;
  box-shadow: 0 6px 20px rgba(0,0,0,0.12);
  font-size: 12px;
  color: #ea4335;
  line-height: 1.4;
}
.dup-alert-icon {
  flex-shrink: 0;
  color: #ea4335;
}
.dup-match {
  font-weight: 500;
}

/* ── 液态玻璃 ── */
:global(.theme-liquid-glass) .duplicate-float-tip {
  background: rgba(255,255,255,0.75);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 20px;
  border-color: rgba(234, 67, 53, 0.25);
  box-shadow:
    0 8px 32px rgba(0,0,0,0.10),
    0 2px 8px rgba(0,0,0,0.04),
    inset 0 1px 0 rgba(255,255,255,0.7);
}
:global(.theme-liquid-glass.dark-mode) .duplicate-float-tip {
  background: rgba(36,36,42,0.9);
  box-shadow:
    0 8px 32px rgba(0,0,0,0.45),
    0 2px 8px rgba(0,0,0,0.2),
    inset 0 1px 0 rgba(255,255,255,0.05);
  border-color: rgba(234, 67, 53, 0.3);
}

/* ── 手机模式直接使用超小屏紧凑排列 ── */
@media (max-width: 767px) {
  .card { padding: 10px 12px; margin-bottom: 8px; }
  .form-group { margin-bottom: 8px; }
  .form-label { font-size: 12px; margin-bottom: 3px; }
  .form-input, .form-select, .form-textarea { padding: 8px 10px; font-size: 13px; }
  .btn { padding: 8px 14px; font-size: 13px; }
  .btn-sm { padding: 4px 10px; font-size: 11px; min-height: 28px; }
  .grid-2 { grid-template-columns: 1fr; gap: 8px; }
  .form-row-2 { display: flex; gap: 8px; }
  .form-row-2 > .form-group { flex: 1; }
  .avatar-hint-text { display: none; }
  .uwp-add-card { gap: 8px; }
  .uwp-add-avatar { gap: 8px; margin-bottom: 8px; }
  .uwp-add-avatar .avatar { width: 60px; height: 60px; }
  /* 电话/短信/邮箱图标按钮与输入框等高 */
  .icon-only-btn {
    width: 36px;
    height: 36px;
    padding: 0;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }
}
</style>
