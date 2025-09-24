// src/api/request.js
import axios from 'axios'

// 1. 创建 axios 实例
const request = axios.create({
    baseURL: '/api',    // 与 Vite proxy 对应
    timeout: 5000,      // 5 秒超时
})

// 2. 请求拦截器：每次请求前自动注入 Authorization 头
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => Promise.reject(error)
)

// 3. 响应拦截器：可以统一处理返回的错误或数据格式
request.interceptors.response.use(
    response => {
        // 如果后端统一用 { code, msg, data }，也可以在这里做一次剥壳：
        // return response.data
        return response
    },
    error => {
        if (error.response){
            if (error.response.status === 401) {
                // Token expired or unauthorized
                localStorage.removeItem('token')  // Clear the token
                // Optionally redirect to login page
              }
              const errorMsg = error.response?.data?.msg || '请求失败'
            console.error(errorMsg)
            
        }
        // 例如统一提示错误信息
        return Promise.reject(error)
    }
)

export default request
