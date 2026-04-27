import axios from 'axios'

// 1. 创建 axios 实例
const request = axios.create({
    // 这里配置你的后端基础地址
    baseURL: 'http://localhost:8080/api/',
    timeout: 5000 // 超时时间
})

// 2. 请求拦截器（可选：可以在这里加 Token）
request.interceptors.request.use(config => {
    // 尝试从localStorage获取token
    const token = localStorage.getItem('token');
    if (token) {
        config.headers['Authorization'] = 'Bearer ' + token;
    }
    return config
}, error => {
    return Promise.reject(error)
});

// 3. 响应拦截器
request.interceptors.response.use(response => {
    // 后端返回的数据通常在 response.data 里
    return response.data
}, error => {
    return Promise.reject(error)
});

export default request