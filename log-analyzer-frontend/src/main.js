import { createApp } from 'vue'
import App from './App.vue'
import axios from 'axios'

const app = createApp(App)

// Configure axios
app.config.globalProperties.$axios = axios.create({
    baseURL: process.env.NODE_ENV === 'production'
        ? 'http://your-production-url/api'
        : '/api',
    withCredentials: true
})

app.mount('#app')