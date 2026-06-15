<template>
  <div class="page-container" style="max-width:500px;">
      <h2 class="page-title"><span v-html="$icons.add" style="vertical-align:middle;margin-right:6px;"></span>添加事项</h2>

      <div v-if="errorMsg" class="alert alert-error">{{ errorMsg }}</div>
      <div v-if="successMsg" class="alert alert-success">{{ successMsg }}</div>

      <div class="card">
        <div class="form-group">
          <label class="form-label">选择联系人 *</label>
          <select v-model="selectedCtId" class="form-select">
            <option value="">请选择联系人</option>
            <option v-for="ct in contactList" :key="ct.ctId" :value="ct.ctId">
              {{ ct.ctName }} ({{ ct.ctPhone }})
            </option>
          </select>
        </div>

        <div class="form-group">
          <label class="form-label">事项日期 *</label>
          <input v-model="matterDate" class="form-input" type="date" />
        </div>

        <div class="form-group">
          <label class="form-label">事项时间 *</label>
          <input v-model="matterTime" class="form-input" type="time" />
        </div>

        <div class="form-group">
          <label class="form-label">事项内容 *</label>
          <textarea
            v-model="matterContent"
            class="form-textarea"
            placeholder="请输入事项内容"
            maxlength="100"
          ></textarea>
        </div>

        <div class="btn-group" style="margin-top:20px;">
          <button class="btn btn-primary" @click="handleAdd" :disabled="loading">
            {{ loading ? '添加中...' : '' }}<span v-html="$icons.save"></span> {{ loading ? '添加中...' : '添加' }}
          </button>
          <button class="btn btn-secondary" @click="$router.push('/Matter')"><span v-html="$icons.back"></span> 返回</button>
        </div>
      </div>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'AddMatter',
  data() {
    return {
      userId: '',
      contactList: [],
      selectedCtId: '',
      matterDate: '',
      matterTime: '10:00',
      matterContent: '',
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
    this.loadContacts()
    // 设置默认日期为今天
    const today = new Date()
    this.matterDate = today.toISOString().split('T')[0]
  },
  methods: {
    async loadContacts() {
      try {
        const res = await api.getContactList(this.userId, 1, 100, 0)
        if (res.code === 200) {
          this.contactList = res.data.list || []
        }
      } catch (e) {
        console.error('加载联系人失败:', e)
      }
    },
    validate() {
      if (!this.selectedCtId) {
        this.errorMsg = '请选择联系人'
        return false
      }
      if (!this.matterDate) {
        this.errorMsg = '请选择事项日期'
        return false
      }
      if (!this.matterTime) {
        this.errorMsg = '请选择事项时间'
        return false
      }
      if (!this.matterContent.trim()) {
        this.errorMsg = '事项内容不能为空'
        return false
      }
      if (this.matterContent.trim().length > 100) {
        this.errorMsg = '事项内容不能超过100字'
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
        const fullTime = this.matterDate + ' ' + this.matterTime + ':00'
        const res = await api.addMatter(this.selectedCtId, fullTime, this.matterContent.trim())
        if (res.code === 200) {
          this.successMsg = '添加事项成功！'
          setTimeout(() => {
            this.$router.push('/Matter')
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
