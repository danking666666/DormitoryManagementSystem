// 拦截 ResizeObserver 循环警告，不影响其他错误
const _ResizeObserver = window.ResizeObserver;
window.ResizeObserver = class ResizeObserver extends _ResizeObserver {
  constructor(callback) {
    // 包装回调，捕获特定错误
    super((entries, observer) => {
      try {
        callback(entries, observer);
      } catch (err) {
        // 只过滤目标警告，放行其他真实错误
        if (err.message !== 'ResizeObserver loop completed with undelivered notifications.') {
          throw err;
        }
      }
    });
  }
};

import {createApp} from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import './assets/css/global.css'
// element-plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ELIcons from '@element-plus/icons-vue'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const app = createApp(App)
    .use(ElementPlus, {
        locale: zhCn
    })
for (let iconName in ELIcons) {
    app.component(iconName, ELIcons[iconName])
}
app.use(router)
app.use(store)
app.mount('#app')

