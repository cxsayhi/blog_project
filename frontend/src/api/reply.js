import request from './request'
/*
id           bigint auto_increment
        primary key,
    comment_id   bigint                   not null,
    from_user_id bigint                   not null,
    to_user_id   bigint                   not null,
    content      text                     not null,
    checked      int                      null,
    created_at   datetime default (now()) not null,
    constraint reply_comment_id_fk
        foreign key (comment_id) references comment (id)
*/
/**
 * 发布回复
 * @param {*} commentId 
 * @param {*} touserId 
 * @param {*} content 
 * @returns 
 */
export const createReply = async (commentId, toUserId, content) => {
    const reply = {
        commentId: commentId,
        toUserId: toUserId,
        content: content
    }
    const res = await request.post('/reply/createReply', reply)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '创建回复失败，请重试'))
    }
    return data
}
/**
 * 删除回复
 * @param {*} id 
 * @returns 
 */
export const deleteReply = async ( id ) => {
    const res = await request.delete('/reply/deleteReply', {
        params: { id }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除回复失败，请重试'))
    }
    return data
}
/**
 * 列出未查看的回复
 * @returns 
 */
export const findUncheckedReply = async () =>{
    const res = await request.get('/reply/findUncheckedReply')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取未查看回复失败，请重试'))
    }
    return data
}
/**
 * 阅读回复
 * @param {*} id 
 * @returns 
 */
export const readReply = async (id) => {
    const res = await request.put( `/reply/readReply?id=${encodeURIComponent(id)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '阅读回复失败，请重试'))
    }
    return data
}
/**
 * 列出某个评论的回复
 * @param {*} commentId 
 * @returns 
 */
export const listReply = async (commentId) => {
    const res = await request.get('/reply/listReply', {
        params: { commentId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取回复失败，请重试'))
    }
    return data
}