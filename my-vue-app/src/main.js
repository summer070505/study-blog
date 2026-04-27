import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import 'element-plus/dist/index.css'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/es/locale/lang/zh-cn'  // 引入中文语言包

const app = createApp(App)
app.use(ElementPlus, { locale: zhCn })
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(ElementPlus)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 注意：路由守卫已经统一在 router/index.js 中管理，这里不再重复添加
// 如果此处存在 beforeEach，请务必删除或注释掉

app.mount('#app')