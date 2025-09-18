import { createApp } from 'vue'

const app = createApp({})

// 挂载到Thymeleaf模板中的元素
const mountEl = document.getElementById('app') || document.createElement('div')
app.mount(mountEl)

// 开发模式下自动追加到body
if (import.meta.env.DEV && !document.getElementById('app')) {
  document.body.appendChild(mountEl)
}
