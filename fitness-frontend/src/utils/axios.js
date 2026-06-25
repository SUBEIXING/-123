import axios from 'axios'

// 创建axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8082',
  timeout: 60000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    console.log('发送请求:', {
      url: config.url,
      method: config.method,
      params: config.params,
      data: config.data
    })
    // 从localStorage直接获取token
    const token = localStorage.getItem('token')
    if (token && token !== 'undefined' && token !== 'null') {
      // 设置Authorization请求头
      config.headers['Authorization'] = 'Bearer ' + token
      console.log('添加token:', token)
    }
    return config
  },
  error => {
    // 处理请求错误
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    console.log('收到响应:', {
      url: response.config.url,
      status: response.status,
      data: response.data
    })
    
    const res = response.data
    
    // 1. 先判断响应是否存在
    if (!res) {
      console.error('服务器响应为空')
      return Promise.reject(new Error('响应为空'))
    }
    
    // 2. 业务码判断（根据后端实际规范）
    // 后端使用Result类，成功时code=200
    // 如果响应数据是数组，直接返回（特殊情况，如营养计划列表）
    if (Array.isArray(res)) {
      return res
    }
    if (res.code !== 200) {
      console.error('业务错误:', res.message)
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    
    // 3. 正常返回完整响应数据
    return res
  },
  error => {
    // 处理响应错误
    console.error('响应错误:', error)
    console.error('错误详情:', {
      message: error.message,
      response: error.response,
      request: error.request,
      stack: error.stack
    })
    
    // 处理401未授权错误
    if (error.response && error.response.status === 401) {
      // 清除用户信息和token
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      // 跳转到登录页，使用Vue Router的push方法
      import('../router').then(routerModule => {
        routerModule.default.push('/login')
      })
    }
    
    return Promise.reject(error)
  }
)

// 封装GET请求
export const get = (url, params = {}) => {
  return service.get(url, { params })
}

// 封装POST请求
export const post = (url, data = {}, config = {}) => {
  return service.post(url, data, config)
}

// 封装PUT请求
export const put = (url, data = {}, config = {}) => {
  return service.put(url, data, config)
}

// 封装DELETE请求
export const del = (url, params = {}) => {
  return service.delete(url, { params })
}

export default service