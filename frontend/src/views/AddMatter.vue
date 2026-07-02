<template>
  <div class="page-container add-matter-page">
    <div class="card add-matter-card" :class="{ 'dropdown-open': showDropdown }">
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
      <div class="add-matter-row">
        <div class="form-group add-matter-date">
          <label class="form-label">事项日期 *</label>
          <input v-model="matterDate" class="form-input" type="date" />
        </div>
        <div class="form-group add-matter-time">
          <label class="form-label">事项时间 *</label>
          <input v-model="matterTime" class="form-input" type="time" />
        </div>
      </div>

      <!-- 事项内容 -->
      <div class="form-group">
        <label class="form-label">事项内容 *</label>
        <textarea
          v-model="matterContent"
          class="form-textarea add-matter-textarea"
          placeholder="请输入事项内容，最多100字"
          maxlength="100"
        ></textarea>
        <span class="char-count">{{ matterContent.length }}/100</span>
      </div>

      <!-- 重复规则 -->
      <div class="form-group">
        <label class="form-label">重复规则</label>
        <div class="repeat-row">
          <select v-model="repeatType" class="form-select repeat-select" @change="onRepeatTypeChange">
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
      <div class="add-matter-actions">
        <button class="btn btn-primary" @click="handleAdd" :disabled="loading">
          <span v-html="$icons.save"></span> {{ loading ? '添加中...' : '添加事项' }}
        </button>
        <button class="btn btn-secondary" @click="$router.push('/Matter')">
          <span v-html="$icons.back"></span> 返回
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../api'
import { toast } from '../utils/toast'
import { registerSaveShortcut, unregisterSaveShortcut } from '../composables/useKeyboardShortcuts'
import { detailFormState, resetDetailFormState } from '../store/detailForm'
import { confirm } from '../utils/confirm'

export default {
  name: 'AddMatter',
  data() {
    return {
      userId: '',
      allContacts: [],
      filteredContacts: [],
      selectedCt: null,
      searchKeyword: '',
      showDropdown: false,
      searchLoading: false,
      searchTimer: null,
      matterDate: '',
      matterTime: '10:00',
      matterContent: '',
      repeatType: 'none',
      repeatEnd: '',
      loading: false
    }
  },
  async created() {
    resetDetailFormState()
    detailFormState.saveHandler = () => this.handleAdd()
    this.userId = sessionStorage.getItem('userId')
    if (!this.userId) {
      this.$router.push('/Login')
      return
    }
    await this.loadContacts()
    // 如果从某个联系人的事项页跳转过来，自动预选该联系人
    const ctIdFromQuery = this.$route.query.ctId
    if (ctIdFromQuery) {
      const ct = this.allContacts.find(c => String(c.ctId) === String(ctIdFromQuery))
      if (ct) {
        this.selectContact(ct)
      }
    }
    // 如果从日历点击跳转过来，预填日期
    const dateFromQuery = this.$route.query.date
    if (dateFromQuery) {
      this.matterDate = dateFromQuery
    } else {
      const today = new Date()
      this.matterDate = today.toISOString().split('T')[0]
    }
    // 记录初始快照
    this.$nextTick(() => {
      this._initialSnapshot = { ...this._formBundle }
      detailFormState.isDirty = false
    })
  },
  methods: {
    async loadContacts() {
      try {
        const res = await api.getContactList(this.userId, 1, 100, 0)
        if (res.code === 200) {
          this.allContacts = res.data.list || []
          this.filteredContacts = [...this.allContacts]
        }
      } catch (e) {
        console.error('加载联系人失败:', e)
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
    onRepeatTypeChange() {
      // 切换重复类型时不清空已有截止日期，让用户自行决定
    },
    async handleAdd() {
      if (!this.validate()) return
      this.loading = true
      try {
        const fullTime = this.matterDate + ' ' + this.matterTime + ':00'
        const repeatType = this.repeatType === 'none' ? '' : this.repeatType
        const res = await api.addMatter(this.selectedCt.ctId, fullTime, this.matterContent.trim(), repeatType, this.repeatEnd || '')
        if (res.code === 200) {
          toast.success('添加事项成功！')
          detailFormState.isDirty = false
          setTimeout(() => {
            this.$router.push('/Matter')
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
  },
  mounted() {
    registerSaveShortcut(this.handleAdd)
  },
  beforeDestroy() {
    unregisterSaveShortcut(this.handleAdd)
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
        if (!this._initialSnapshot) return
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
.add-matter-page {
  max-width: 680px;
  margin: 0 auto;
}

/* ===== 卡片微调 ===== */
.add-matter-card {
  position: relative;
}

/* ===== 修复液态玻璃卡片 overflow:hidden 裁剪下拉 ===== */
.card.dropdown-open {
  overflow: visible !important;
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
  min-height: 48px; /* 移动端友好触摸目标 */
}

.search-dropdown-item:last-child {
  border-bottom: none;
}

.search-dropdown-item:hover {
  background: var(--bg-card-alt);
}

.item-name {
  font-weight: 500;
  color: var(--text-primary);
  font-size: 14px;
}

.item-phone {
  font-size: 13px;
  color: var(--text-secondary);
}

.search-dropdown.empty {
  padding: 16px;
  text-align: center;
  color: var(--text-secondary);
  font-size: 13px;
}

/* ===== 已选中联系人（布局由 scoped 控制，配色由 global.css 按主题分发）===== */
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

/* ===== 日期 + 时间双列（桌面）===== */
.add-matter-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* ===== 文本域 + 字数统计 ===== */
.add-matter-textarea {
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
.add-matter-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  flex-wrap: wrap;
}

.add-matter-actions .btn {
  flex: 1;
  min-width: 140px;
  justify-content: center;
}

/* ===== 移动端适配 ===== */
@media (max-width: 768px) {
  .add-matter-page {
    max-width: 100%;
    padding: 12px;
  }

  /* 日期时间手机端堆叠 */
  .add-matter-row {
    grid-template-columns: 1fr;
    gap: 0;
  }

  /* 按钮全宽 */
  .add-matter-actions {
    flex-direction: column;
    gap: 10px;
    margin-top: 20px;
  }

  .add-matter-actions .btn {
    width: 100%;
    min-height: 48px;
    font-size: 15px;
  }

  /* 搜索结果全宽+更大触摸目标 */
  .search-dropdown {
    max-height: 240px;
    border-radius: 0 0 12px 12px;
  }

  .search-dropdown-item {
    padding: 14px 16px;
    min-height: 50px;
  }

  .selected-contact {
    padding: 14px 18px;
  }

  .btn-clear {
    width: 36px;
    height: 36px;
  }
}

/* ===== 超小屏 (<480px) ===== */
@media (max-width: 480px) {
  .add-matter-page {
    padding: 8px;
  }

  .add-matter-actions .btn {
    min-height: 44px;
    font-size: 14px;
  }

  .add-matter-textarea {
    min-height: 80px;
  }

  .repeat-row {
    flex-wrap: wrap;
  }

  .repeat-end-input {
    flex: 1;
    min-width: 140px;
  }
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
</style>
