import axios from 'axios'
import router from '../router'

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// =============================================
// 请求拦截器 — 自动附加 JWT Token
// =============================================
apiClient.interceptors.request.use(
  config => {
    const token = sessionStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// =============================================
// 响应拦截器 — Token 过期/越权自动跳转登录页
// =============================================
apiClient.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response && (error.response.status === 401 || error.response.status === 403)) {
      // 已在登录/注册页时不重复跳转（防止旧页面遗留请求干扰导航）
      const currentPath = window.location.pathname
      if (currentPath === '/Login' || currentPath === '/Register') {
        return Promise.reject(error)
      }
      console.warn('认证失败，跳转至登录页, status:', error.response.status)
      // 清除本地认证信息
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('userId')
      sessionStorage.removeItem('userPic')
      // 硬跳转登录页（强制刷新页面，彻底销毁所有遗留的JS定时器和状态）
      window.location.href = '/Login'
    }
    console.error('API请求错误:', error)
    return Promise.reject(error)
  }
)

export default {
  // 用户相关
  login(userId, password) {
    return apiClient.post('/user/login', { userId, password })
  },

  register(userId, password) {
    return apiClient.post('/user/register', { userId, password })
  },

  getUserInfo(userId) {
    return apiClient.get('/user/info', { params: { userId } })
  },

  checkUserExists(userId) {
    return apiClient.get('/user/check', { params: { userId } })
  },

  changePassword(userId, oldPassword, newPassword) {
    return apiClient.put('/user/password', { userId, oldPassword, newPassword })
  },

  resetUserAvatar(userId) {
    return apiClient.delete('/user/avatar', { params: { userId } })
  },

  hardDeleteContact(ctId) {
    return apiClient.delete('/contact/permanent', { params: { ctId } })
  },

  hardDeleteMatter(matterId) {
    return apiClient.delete('/matter/permanent', { params: { matterId } })
  },

  batchCompleteMatter(ids) {
    return apiClient.put('/matter/batchComplete', { ids })
  },

  batchCancelMatter(ids) {
    return apiClient.put('/matter/batchCancel', { ids })
  },

  batchHardDeleteMatter(ids) {
    return apiClient.delete('/matter/batchPermanent', { data: { ids } })
  },

  deleteAccount(userId, password) {
    return apiClient.delete('/user/account', { params: { userId, password } })
  },

  // 用户个性化设置
  getUserSettings(userId) {
    return apiClient.get('/user/settings', { params: { userId } })
  },

  saveUserSettings(userId, settings) {
    return apiClient.put('/user/settings', { userId, settings })
  },

  toggleFavorite(ctId, action) {
    return apiClient.put('/contact/favorite', { ctId, action })
  },

  batchFavorite(ctIds, favorite) {
    return apiClient.put('/contact/batchFavorite', { ctIds, favorite })
  },

  resetContactAvatar(ctId) {
    return apiClient.delete('/contact/avatar', { params: { ctId } })
  },

  // 联系人相关
  getContactList(userId, page = 1, pageSize = 10, ctDelete = 0, groupId = '', sortField = 'ctName', sortAsc = 'ASC') {
    const params = { userId, page, pageSize, ctDelete, sortField, sortAsc }
    if (groupId) params.groupId = groupId
    return apiClient.get('/contact/list', { params })
  },

  searchContact(userId, keyword, page = 1, pageSize = 10, ctDelete = 0) {
    return apiClient.get('/contact/search', { params: { userId, keyword, page, pageSize, ctDelete } })
  },

  // 高级搜索：多条件组合查询（姓名+性别+分组+收藏+生日范围）
  advancedSearchContact(params) {
    return apiClient.post('/contact/advancedSearch', params)
  },

  getContactDetail(ctId, ctDelete = 0) {
    return apiClient.get('/contact/detail', { params: { ctId, ctDelete } })
  },

  checkDuplicateContact(userId, ctName, ctPhone, excludeCtId) {
    const params = { userId }
    if (ctName) params.ctName = ctName
    if (ctPhone) params.ctPhone = ctPhone
    if (excludeCtId) params.excludeCtId = excludeCtId
    return apiClient.get('/contact/checkDuplicate', { params })
  },

  addContact(contact) {
    return apiClient.post('/contact/add', contact)
  },

  updateContact(contact) {
    return apiClient.put('/contact/update', contact)
  },

  blockContact(ctId) {
    return apiClient.put('/contact/block', { ctId })
  },

  restoreContact(ctId) {
    return apiClient.put('/contact/restore', { ctId })
  },

  batchBlock(ctIds) {
    return apiClient.put('/contact/batchBlock', { ctIds })
  },

  batchRestore(ctIds) {
    return apiClient.put('/contact/batchRestore', { ctIds })
  },

  batchHardDelete(ctIds) {
    return apiClient.delete('/contact/batchPermanent', { data: { ctIds } })
  },

  getMaxContactId() {
    return apiClient.get('/contact/maxId')
  },

  // 导出完整联系人数据（含所有字段，用于 JSON 备份）
  exportFull(userId) {
    return apiClient.get('/contact/exportFull', { params: { userId } })
  },

  // 导出联系人为 VCF 文件
  exportVcf(userId) {
    const token = sessionStorage.getItem('token')
    return axios.get('/api/contact/exportVcf', {
      params: { userId },
      responseType: 'blob',
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    })
  },

  // 从 VCF 文件批量导入联系人
  importVcf(userId, file) {
    const formData = new FormData()
    formData.append('userId', userId)
    formData.append('file', file)
    return apiClient.post('/contact/importVcf', formData, {
      headers: { 'Content-Type': undefined }
    })
  },

  // 联系人分组相关
  getUserGroups(userId) {
    return apiClient.get('/group/list', { params: { userId } })
  },

  addGroup(userId, groupName, groupColor) {
    return apiClient.post('/group/add', { userId, groupName, groupColor })
  },

  updateGroup(groupId, groupName, groupColor) {
    return apiClient.put('/group/update', { groupId, groupName, groupColor })
  },

  deleteGroup(groupId) {
    return apiClient.delete('/group/delete', { params: { groupId } })
  },

  getContactGroups(ctId) {
    return apiClient.get('/group/contactGroups', { params: { ctId } })
  },

  setContactGroups(ctId, groupIds) {
    return apiClient.put('/group/setContactGroups', { ctId, groupIds })
  },

  // 事项相关
  getMattersByUser(userId, matterDelete = 0) {
    return apiClient.get('/matter/user', { params: { userId, matterDelete } })
  },

  getMattersByContact(ctId, matterDelete = 0) {
    return apiClient.get('/matter/contact', { params: { ctId, matterDelete } })
  },

  searchMatters(userId, keyword = '') {
    return apiClient.get('/matter/search', { params: { userId, keyword } })
  },

  getStats(userId) {
    return apiClient.get('/stats', { params: { userId } })
  },

  getUpcomingMatters(userId) {
    return apiClient.get('/matter/upcoming', { params: { userId } })
  },

  getUpcomingBirthdays(userId) {
    return apiClient.get('/contact/birthdays', { params: { userId } })
  },

  addMatter(ctId, matterTime, matter, repeatType, repeatEnd) {
    return apiClient.post('/matter/add', { ctId, matterTime, matter, repeatType, repeatEnd })
  },

  cancelMatter(matterId) {
    return apiClient.put('/matter/cancel', { matterId })
  },

  completeMatter(matterId) {
    return apiClient.put('/matter/complete', { matterId })
  },

  getMatterDetail(matterId) {
    return apiClient.get('/matter/detail', { params: { matterId } })
  },

  updateMatter(matterId, ctId, matterTime, matter, repeatType, repeatEnd) {
    return apiClient.put('/matter/update', { matterId, ctId, matterTime, matter, repeatType, repeatEnd })
  },

  // 日历视图
  getCalendarMatters(userId, year, month) {
    return apiClient.get('/matter/calendar', { params: { userId, year, month } })
  },

  // 拖拽更新时间
  updateMatterTime(matterId, matterTime) {
    return apiClient.put('/matter/updateTime', { matterId, matterTime })
  },

  // 天气相关（高德IP定位，无需传参）
  getWeather(city) {
    const params = {}
    if (city) params.city = city
    return apiClient.get('/weather/forecast', { params })
  },

  getLocationName() {
    return apiClient.get('/weather/location')
  },

  // 城市搜索
  searchCity(keywords) {
    return apiClient.get('/weather/searchCity', { params: { keywords } })
  },

  // 文件上传（使用 apiClient 自动携带 JWT Token）
  // 注意：清除 Content-Type 让 axios 自动设为 multipart/form-data（含 boundary）
  uploadContactPic(file, ctId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('ctId', ctId)
    return apiClient.post('/file/uploadContactPic', formData, {
      headers: { 'Content-Type': undefined }
    })
  },

  uploadUserPic(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return apiClient.post('/file/uploadUserPic', formData, {
      headers: { 'Content-Type': undefined }
    })
  },

  // 全局壁纸
  uploadWallpaper(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return apiClient.post('/file/uploadWallpaper', formData, {
      headers: { 'Content-Type': undefined }
    })
  },

  deleteWallpaper(userId) {
    return apiClient.delete('/file/wallpaper', { params: { userId } })
  },

  // ========== 备份还原 ==========
  // 全局备份（联系人+黑名单+事项+设置）
  exportGlobalBackup(userId) {
    return apiClient.get('/backup/global', { params: { userId } })
  },

  // 从全局备份还原
  restoreGlobalBackup(targetUserId, backupData) {
    return apiClient.post('/backup/global/restore', backupData, { params: { targetUserId } })
  },

  // 个性设置备份（仅主题+天气）
  exportSettingsBackup(userId) {
    return apiClient.get('/backup/settings', { params: { userId } })
  },

  // 还原个性设置
  restoreSettingsBackup(targetUserId, backupData) {
    return apiClient.post('/backup/settings/restore', backupData, { params: { targetUserId } })
  },

  // 联系人数据备份（联系人+黑名单+事项）
  exportContactsBackup(userId) {
    return apiClient.get('/backup/contacts', { params: { userId } })
  },

  // 还原联系人数据
  restoreContactsBackup(targetUserId, backupData) {
    return apiClient.post('/backup/contacts/restore', backupData, { params: { targetUserId } })
  },

  // ========== 最近联系人 ==========
  /** 记录联系人访问时间 */
  recordContactAccess(ctId) {
    return apiClient.put('/contact/access', { ctId })
  },

  /** 获取最近访问的联系人列表 */
  getRecentContacts(userId, limit = 10) {
    return apiClient.get('/contact/recent', { params: { userId, limit } })
  },
}
