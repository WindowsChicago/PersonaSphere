import axios from 'axios'

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 响应拦截器
apiClient.interceptors.response.use(
  response => response.data,
  error => {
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
  getContactList(userId, page = 1, pageSize = 10, ctDelete = 0, groupId = '') {
    const params = { userId, page, pageSize, ctDelete }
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
    // 直接使用 axios 以触发浏览器文件下载
    return axios.get('/api/contact/exportVcf', {
      params: { userId },
      responseType: 'blob'
    })
  },

  // 从 VCF 文件批量导入联系人
  importVcf(userId, file) {
    const formData = new FormData()
    formData.append('userId', userId)
    formData.append('file', file)
    return apiClient.post('/contact/importVcf', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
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

  // 文件上传
  uploadContactPic(file, ctId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('ctId', ctId)
    return axios.post('/api/file/uploadContactPic', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  uploadUserPic(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return axios.post('/api/file/uploadUserPic', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 全局壁纸
  uploadWallpaper(file, userId) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', userId)
    return axios.post('/api/file/uploadWallpaper', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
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
}
