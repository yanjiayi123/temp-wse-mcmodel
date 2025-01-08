import { createApp } from 'vue'
import { createPinia } from 'pinia'
import './style.css'
import App from './App.vue'
import router from './router'

// 在开发环境下引入 mock
// if (import.meta.env.DEV) {
//   await import('./mock');
//   console.log('Mock system initialized');
// }

// 添加全局样式
const style = document.createElement('style')
style.textContent = `
  body, html {
    margin: 0;
    padding: 0;
    min-height: 100vh;
    width: 100%;
  }
  #app {
    min-height: 100vh;
    width: 100%;
  }
  * {
    box-sizing: border-box;
  }
`
document.head.appendChild(style)

createApp(App).use(router).use(createPinia()).mount('#app')
