// src/api/user.js
import request from './request'

/**
 * 注册
 * @param {string} username
 * @param {string} email
 * @param {string} password
 * @param {string} rePassword
 */
export const register = async (username, email, password, rePassword) => {
    const payload = { username, email, password, rePassword }
    const res = await request.post('/user/register', payload)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
        return Promise.reject(new Error(msg || '注册失败，请重试'))
    }
    return data
}

/**
 * 登录
 * @param {string} email
 * @param {string} password
 */
// src/api/user.js
export const login = async (email, password) => {
    const res = await request.post('/user/login', { email, password })
  
    // Check if the server response contains a non-success code
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '登录失败，请重试'))
    }
    localStorage.setItem('token', data)
    console.log(data)
    // If successful, return the token (data) to the caller
    return data
  }
  

/**
 * 登出
 */
export const logout = () => {
    localStorage.removeItem('token')  // Remove the token
    window.location.href = '/login'
    return request.post('/user/logout')
}

/**
 * 修改用户名（PUT + Query）
 * @param {string} username
 */
export const editUsername = async (username) => {
    // Query 参数会自动拼到 URL 后面
    const res = await request.put(`/user/editUsername?username=${encodeURIComponent(username)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '名称修改失败，请重试'))
    }
    return data
}

/**
 * 修改个人简介（示例：如果后端是 /user/editBio?bio=...）
 * @param {string} bio
 */
export const editBio = async (bio) => {
    const res = await request.put(`/user/editBio?bio=${encodeURIComponent(bio)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '简介修改失败，请重试'))
    }
    return data
}

/**
 * 上传头像
 * @param {File} file  用户在 <input type="file"> 中选择的文件对象
 */
export const editAvatar = async (file) => {
    // 1. 构造 FormData
    const formData = new FormData()
    formData.append('file', file)  // key 要和 @RequestParam("file") 一致

    // 2. 发送 PUT 请求
    const res = await request.put('/user/editAvatar', formData, {
        // axios 在发送 FormData 时会自动设置正确的 Content-Type（包含 boundary）
        // 这里只显式标注也可以：
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '头像修改失败，请重试'))
    }
    return data
}

/**
 *
 * @param blogId
 * @returns {Promise<axios.AxiosResponse<any>>}
 */
export const toggleLike = async (blogId) => {
    const res = await request.post(`/user/toggleLike?blogId=${encodeURIComponent(blogId)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '点赞失败，请重试'))
    }
    return data
}

export const getLike = async (blogId) => {
    const res = await request.get(`/user/getLike?blogId=${encodeURIComponent(blogId)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '点赞失败，请重试'))
    }
    return data
}
/**
 * 修改密码
 * @param {string} oldPwd   旧密码
 * @param {string} newPwd   新密码
 * @param {string} rePwd    确认新密码
 */
export const updatePwd = async (oldPwd, newPwd, rePwd) => {
    const payload = {
        old_pwd: oldPwd,
        new_pwd: newPwd,
        re_pwd: rePwd
    }
    // 如果后端是 @PutMapping
    const res = await request.post('/user/updatePwd', payload)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '密码修改失败，请重试'))
    }
    return data
}
/**
 * 获取个人信息
 * @returns 
 */
export const getSelf = async () => {
    const res = await request.get('/user/getSelf')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取个人信息失败，请重试'))
    }
    return data
}

export const searchUser = async (keyword) => {
  const res = await request.get('/user/searchUser', {
      params: { key: keyword }
  })
  const { code, data, msg } = res.data
  if (code !== 10000) {  // 10000 is the success code
    // If the code is not success, reject the promise and show the message
    return Promise.reject(new Error(msg || '搜索用户失败，请重试'))
  }
  return data
}

/**
 * 根据用户ID获取用户信息
 * @param {number} userId 用户ID
 * @returns
 */
export const getUserById = async (userId) => {
  const res = await request.get('/user/getUserById', {
    params: {
      id: userId
    }
  })
  const { code, data, msg } = res.data
  if (code !== 10000) {  // 10000 is the success code
    return Promise.reject(new Error(msg || '获取用户信息失败，请重试'))
  }
  return data
}