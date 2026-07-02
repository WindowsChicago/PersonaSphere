<template>
  <div class="page-container detail-matter-page">
    <div v-if="matter" class="card detail-matter-card" :class="{ 'dropdown-open': showDropdown }">
      <!-- 事项ID 信息栏 -->
      <div class="matter-id-bar">
        <span class="badge" style="font-size:11px;opacity:0.7;">{{ matter.matterId }}</span>
        <span v-if="matter.matterDelete === 0" class="badge badge-pending">待完成</span>
        <span v-else-if="matter.matterDelete === 1" class="badge badge-cancelled">已取消</span>
        <span v-else-if="matter.matterDelete === 2" class="badge badge-done">已完成</span>
      </div>

      <!-- 选择联系人 -->
      <div class="form-group search-group">
        <label class="form-label">选择联系人 *</label>
        <!-- 已选中 -->
        <div v-if="selectedCt" class="selected-contact">
          <div class="selected-info">
            <span class="selected-name">{{ selectedCt.ctName }}</span>
            <span class="selected-phone">{{ selectedCt.ctPhone }}</span>
          </div>
          <button class="btn-clear" @click="clearSelection" title="清除选择">&times;</button>
        </div>
        <!-- 搜索 -->
        <div v-else class="search-contact-wrapper">
          <div class="search-input-wrap">
            <svg class="search-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input
              v-model="searchKeyword"
              class="form-input search-input"
              type="text"
              placeholder="输入姓名或电话搜索联系人..."
              @input="onSearchInput"
              @focus="onSearchFocus"
              @blur="onSearchBlur"
            />
          </div>
          <!-- 下拉结果 -->
          <ul v-if="showDropdown && filteredContacts.length > 0" class="search-dropdown">
            <li
              v-for="ct in filteredContacts"
              :key="ct.ctId"
              class="search-dropdown-item"
              @mousedown.prevent="selectContact(ct)"
            >
              <span class="item-name">{{ ct.ctName }}</span>
              <span class="item-phone">{{ ct.ctPhone }}</span>
            </li>
          </ul>
          <div v-else-if="showDropdown && searchKeyword && !searchLoading" class="search-dropdown empty">
            <span>未找到匹配的联系人</span>
          </div>
          <div v-else-if="showDropdown && searchLoading" class="search-dropdown empty">
            <span>搜索中...</span>
          </div>
        </div>
      </div>

      <!-- 日期 + 时间（桌面双列，手机单列） -->
      <div class="detail-matter-row">
        <div class="form-group detail-matter-date">
          <label class="form-label">事项日期 *</label>
          <input v-model="matterDate" class="form-input" type="date" />
        </div>
        <div class="form-group detail-matter-time">
          <label class="form-label">事项时间 *</label>
          <input v-model="matterTime" class="form-input" type="time" />
        </div>
      </div>

      <!-- 事项内容 -->
      <div class="form-group">
        <label class="form-label">事项内容 *</label>
        <textarea
          v-model="matterContent"
          class="form-textarea detail-matter-textarea"
          placeholder="请输入事项内容，最多100字"
          maxlength="100"
        ></textarea>
        <span class="char-count">{{ matterContent.length }}/100</span>
      </div>

      <!-- 重复规则 -->
      <div class="form-group">
        <label class="form-label">重复规则</label>
        <div class="repeat-row">
          <select v-model="repeatType" class="form-select repeat-select">
            <option value="none">不重复</option>
            <option value="daily">每天</option>
            <option value="weekly">每周</option>
            <option value="monthly">每月</option>
            <option value="yearly">每年</option>
          </select>
          <template v-if="repeatType !== 'none'">
            <span class="repeat-sep">至</span>
            <input v-model="repeatEnd" class="form-input repeat-end-input" type="date" :min="matterDate" />
          </template>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="detail-matter-actions">
        <button class="btn btn-primary" @click="handleUpdate" :disabled="loading">
          <span v-html="$icons.save"></span> {{ loading ? '更新' : '更新' }}
        </button>
        <button
          v-if="matter.matterDelete === 0"
          class="btn btn-success"
          @click="completeMatter"
          :disabled="loading"
        >
          <span v-html="$icons.complete"></span> 完成
        </button>
        <button
          v-if="matter.matterDelete === 0"
          class="btn btn-danger"
          @click="cancelMatter"
          :disabled="loading"
        >
          <span v-html="$icons.cancel"></span> 取消
        </button>
        <button class="btn btn-secondary" @click="goBack">
          <span v-html="$icons.back"></span> 返回
        </button>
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
  name: 'DetailMatter',
  data() {
    return {
      userId: '',
      matterId: '',
      matter: null,
      allContacts: [],
      filteredContacts: [],
      selectedCt: null,
      searchKeyword: '',
      showDropdown: false,
      searchLoading: false,
      searchTimer: null,
      matterDate: '',
      matterTime: '',
      matterContent: '',
      repeatType: 'none',
      repeatEnd: '',
      loading: false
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
    this.matterId = this.$route.query.matterId
    if (!this.matterId) {
      this.$router.push('/Matter')
      return
    }
    // 事项详情和联系人列表同时发出，不阻塞渲染
    this.loadDetail()
    this.loadContacts()
  },
  methods: {
    async loadContacts() {
      try {
        const res = await api.getContactList(this.userId, 1, 100, 0)
        if (res.code === 200) {
          this.allContacts = res.data.list || []
          this.filteredContacts = [...this.allContacts]
          // 用完整联系人数据更新选中项
          if (this.matter) {
            const ct = this.allContacts.find(c => String(c.ctId) === String(this.matter.ctId))
            if (ct) this.selectedCt = ct
          }
        }
      } catch (e) {
        console.error('加载联系人失败:', e)
      }
    },
    async loadDetail() {
      try {
        const res = await api.getMatterDetail(this.matterId)
        if (res.code === 200) {
          this.matter = res.data
          // 解析时间
          const timeStr = this.matter.matterTime || ''
          if (timeStr.length >= 16) {
            this.matterDate = timeStr.substring(0, 10)
            this.matterTime = timeStr.substring(11, 16)
          }
          this.matterContent = this.matter.matter || ''
          // 重复规则
          if (this.matter.repeatType && this.matter.repeatType !== 'none' && this.matter.repeatType !== 'null') {
            this.repeatType = this.matter.repeatType
            this.repeatEnd = this.matter.repeatEnd || ''
          } else {
            this.repeatType = 'none'
            this.repeatEnd = ''
          }
          // 用事项自带数据立即显示联系人（无需等列表接口）
          if (this.matter.ctId && this.matter.ctName) {
            this.selectedCt = { ctId: this.matter.ctId, ctName: this.matter.ctName, ctPhone: '' }
          }
          // 记录初始快照
          this.$nextTick(() => {
            this._initialSnapshot = { ...this._formBundle }
            detailFormState.isDirty = false
          })
        } else {
          toast.error(res.message || '加载事项详情失败')
          this.$router.push('/Matter')
        }
      } catch (e) {
        toast.error('加载事项详情失败')
        this.$router.push('/Matter')
      }
    },
    onSearchInput() {
      if (this.searchTimer) clearTimeout(this.searchTimer)
      this.searchTimer = setTimeout(() => {
        this.doFilter()
      }, 300)
    },
    doFilter() {
      const keyword = this.searchKeyword.trim().toLowerCase()
      if (!keyword) {
        this.filteredContacts = [...this.allContacts]
      } else {
        this.filteredContacts = this.allContacts.filter(
          ct => ct.ctName.toLowerCase().includes(keyword) ||
                ct.ctPhone.toLowerCase().includes(keyword)
        )
      }
    },
    onSearchFocus() {
      this.showDropdown = true
      if (this.filteredContacts.length === 0 && this.allContacts.length > 0) {
        this.filteredContacts = [...this.allContacts]
      }
    },
    onSearchBlur() {
      setTimeout(() => {
        this.showDropdown = false
      }, 150)
    },
    selectContact(ct) {
      this.selectedCt = ct
      this.searchKeyword = ''
      this.showDropdown = false
      this.filteredContacts = [...this.allContacts]
    },
    clearSelection() {
      this.selectedCt = null
      this.searchKeyword = ''
      this.filteredContacts = [...this.allContacts]
    },
    validate() {
      if (!this.selectedCt) {
        toast.error('请选择联系人')
        return false
      }
      if (!this.matterDate) {
        toast.error('请选择事项日期')
        return false
      }
      if (!this.matterTime) {
        toast.error('请选择事项时间')
        return false
      }
      if (!this.matterContent.trim()) {
        toast.error('事项内容不能为空')
        return false
      }
      if (this.matterContent.trim().length > 100) {
        toast.error('事项内容不能超过100字')
        return false
      }
      return true
    },
    async handleUpdate() {
      if (!this.validate()) return
      this.loading = true
      try {
        const fullTime = this.matterDate + ' ' + this.matterTime + ':00'
        const repeatType = this.repeatType === 'none' ? '' : this.repeatType
        const res = await api.updateMatter(
          this.matterId,
          this.selectedCt.ctId,
          fullTime,
          this.matterContent.trim(),
          repeatType,
          this.repeatEnd || ''
        )
        if (res.code === 200) {
          toast.success('更新事项成功！')
          detailFormState.isDirty = false
          this._initialSnapshot = { ...this._formBundle }
          setTimeout(() => {
            this.loadDetail()
          }, 500)
        } else {
          toast.error(res.message || '更新失败')
        }
      } catch (e) {
        toast.error('更新请求失败，请检查服务器连接')
      } finally {
        this.loading = false
      }
    },
    async completeMatter() {
      if (!await confirm.show('确定要将此事项标记为已完成吗？')) return
      try {
        const res = await api.completeMatter(this.matterId)
        if (res.code === 200) {
          toast.success('事项已完成')
          this.loadDetail()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
    },
    async cancelMatter() {
      if (!await confirm.show({ message: '确定要取消此事项吗？', type: 'warning' })) return
      try {
        const res = await api.cancelMatter(this.matterId)
        if (res.code === 200) {
          toast.success('事项已取消')
          this.loadDetail()
        } else {
          toast.error(res.message || '操作失败')
        }
      } catch (e) {
        toast.error('操作失败')
      }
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
  computed: {
    _formBundle() {
      return {
        ctId: this.selectedCt?.ctId || null,
        date: this.matterDate,
        time: this.matterTime,
        content: this.matterContent,
        repeatType: this.repeatType,
        repeatEnd: this.repeatEnd
      }
    }
  },
  watch: {
    _formBundle: {
      handler() {
        if (!this._initialSnapshot || !this.matter) return
        const changed = Object.keys(this._formBundle).some(k => this._formBundle[k] !== this._initialSnapshot[k])
        detailFormState.isDirty = changed
      },
      deep: true
    }
  }
}
</script>

<style scoped>
/* ===== 页面容器：桌面居中限宽，手机全宽 ===== */
.detail-matter-page {
  max-width: 680px;
  margin: 0 auto;
}

/* ===== 卡片微调 ===== */
.detail-matter-card {
  position: relative;
}

/* ===== 修复液态玻璃卡片 overflow:hidden 裁剪下拉 ===== */
.card.dropdown-open {
  overflow: visible !important;
}

/* ===== 事项ID信息栏 ===== */
.matter-id-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-light);
}

/* ===== 搜索组 ===== */
.search-group {
  position: relative;
  z-index: 5 !important;
}

.search-contact-wrapper {
  position: relative;
}

/* 搜索输入框 + 图标 */
.search-input-wrap {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  pointer-events: none;
  z-index: 1;
}

.search-input {
  padding-left: 42px !important;
}

/* 已选中的联系人（布局由 scoped 控制，配色由 global.css 按主题分发） */
.selected-contact {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 17px;
  min-height: 48px;
  position: relative;
}

.selected-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
}

.selected-name {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 15px;
}

.selected-phone {
  font-size: 13px;
  color: var(--text-secondary);
}

.btn-clear {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  font-size: 18px;
  cursor: pointer;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
  line-height: 1;
}

.btn-clear:hover {
  color: #ea4335;
}

/* ===== 下拉搜索结果 ===== */
.search-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  max-height: 220px;
  overflow-y: auto;
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-top: none;
  z-index: 60;
  list-style: none;
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
  border-radius: 0 0 14px 14px;
}

.search-dropdown-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.15s ease;
  border-bottom: 1px solid var(--border-light);
  min-height: 48px;
}

.search-dropdown-item:hover {
  background: var(--bg-hover);
}

.search-dropdown-item:last-child {
  border-bottom: none;
}

.item-name {
  font-weight: 500;
  color: var(--text-primary);
}

.item-phone {
  font-size: 13px;
  color: var(--text-muted);
}

.search-dropdown.empty {
  padding: 16px;
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
}

/* ===== 日期时间行 ===== */
.detail-matter-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

@media (max-width: 480px) {
  .detail-matter-row {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}

/* ===== 文本域 ===== */
.detail-matter-textarea {
  min-height: 100px;
  resize: vertical;
}

.char-count {
  display: block;
  text-align: right;
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
}

/* ===== 操作按钮 ===== */
.detail-matter-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  flex-wrap: wrap;
}

/* ===== 重复规则 ===== */
.repeat-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.repeat-select {
  flex: 0 0 auto;
  width: auto;
  min-width: 120px;
}

.repeat-sep {
  color: var(--text-muted);
  font-size: 13px;
  white-space: nowrap;
}

.repeat-end-input {
  flex: 1;
  min-width: 160px;
}

@media (max-width: 480px) {
  .repeat-row {
    flex-wrap: wrap;
  }
  .repeat-end-input {
    flex: 1;
    min-width: 140px;
  }
}
</style>
