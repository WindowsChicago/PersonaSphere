import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import metroIcons from './utils/metroIcons'
import { initTheme } from './store/theme'
import './assets/global.css'

const app = createApp(App)
app.use(router)

// 初始化主题系统
initTheme()

// 全局 Metro 图标
app.config.globalProperties.$icons = metroIcons

// 全局默认头像
app.config.globalProperties.defaultAvatar =
  "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect width='100' height='100' rx='50' fill='%23e2e8f0'/%3E%3Ccircle cx='50' cy='38' r='24' fill='%2394a3b8'/%3E%3Cellipse cx='50' cy='88' rx='34' ry='20' fill='%2394a3b8'/%3E%3C/svg%3E"

app.mount('#app')
