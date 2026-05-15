import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import router from './router'
import pinia from './store'

const app = createApp(App)

// 使用Element Plus
app.use(ElementPlus)

// 使用Vue Router
app.use(router)

// 使用Pinia
app.use(pinia)

// 引入路由守卫
import './router/permission'

app.mount('#app')
