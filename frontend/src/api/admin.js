import request from './request'

export const adminDeleteBlog = async (blogId) => {
    const res = await request.delete('/blog/admin/deleteBlog', {
        params: { blogId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除博客失败，请重试'))
    }
    return data
}

export const adminDeleteComment = async (commentId) => {
    const res = await request.delete('/comment/admin/deleteComment', {
        params: { commentId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除评论失败，请重试'))
    }
    return data
}

export const adminDeleteReply = async (replyId) => {
    const res = await request.delete('/reply/admin/deleteReply', {
        params: { replyId }
    })  
    const { code, data, msg } = res.data    
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除回复失败，请重试'))
    }
    return data
}

export const adminRegister = async (username, email, password, rePassword) => {
    const payload = { username, email, password, rePassword }
    const res = await request.post('/user/admin/register', payload)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
        return Promise.reject(new Error(msg || '注册失败，请重试'))
    }
    return data
}

/**
 * 获取所有博客（分页）
 * @param {number} page 页码，从0开始
 * @param {number} size 每页数量
 * @returns {Promise<{content: Array, totalElements: number, totalPages: number, size: number, number: number}>}
 */
export const getAllBlogsPaginated = async (page = 0, size = 10) => {
    const res = await request.get('/blog/getAllBlogsPaginated', {
        params: { page, size }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
        return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }
    return data
}