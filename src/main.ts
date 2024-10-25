import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'

// 添加全局样式
//test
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



createApp(App).use(router).mount('#app')
