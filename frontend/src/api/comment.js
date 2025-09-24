import request from './request'
/*
 id         bigint auto_increment
        primary key,
    blog_id    bigint                   not null,
    user_id    bigint                   not null,
    content    text                     not null,
    checked    int      default 0       null,
    created_at datetime default (now()) not null
*/
/**
 * 发表评论
 * @param {*} blogId 
 * @param {*} content 
 * @returns 
 */
export const createComment = async (blogId, content) => {
    const body = { blogId, content }
    const res = await request.post('/comment/createComment', body)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '创建评论失败，请重试'))
    }
    return data
}
/**
 * 显示评论
 * @param {*} blogId 
 * @returns 
 */
export const listComment = async (blogId) => {
    const res = await request.get('/comment/listComment', {
        params: {blogId}
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取评论失败，请重试'))
    }
    return data
}
/**
 * 删除评论
 * @param {*} commentId 
 * @returns 
 */
export const deleteComment = async (commentId) => {
    const res = await request.delete('/comment/deleteComment', {
        params: { commentId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除评论失败，请重试'))
    }
    return data
}
/**
 * 展示没有查看的评论
 * @returns 
 */
export const listUncheckedComment = async () => {
    const res = await request.get('/listUncheckedComment' )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取未审核评论失败，请重试'))
    }
    return data
}
/**
 * 查看评论
 * @param {*} id 
 * @returns 
 */
export const readComment = async (id) => {
    const res = await request.put(`/comment/readComment?id=${encodeURIComponent(id)}` )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '阅读评论失败，请重试'))
    }
    return data
}
