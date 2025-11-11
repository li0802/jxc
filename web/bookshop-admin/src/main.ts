import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from 'pinia'
import createPersistedState from 'pinia-plugin-persistedstate'
import router from './router'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { perm } from './directives/perm'
import 'element-plus/dist/index.css'
import './styles/index.css'

const pinia = createPinia()
pinia.use(createPersistedState)

const app = createApp(App)
  .use(pinia)
  .use(router)
  .use(ElementPlus, { locale: zhCn })

app.directive('perm', perm)
app.mount('#app')
