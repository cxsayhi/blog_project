import request from './request'
/**
 * 添加tag
 * @param {} name 
 * @returns 
 */
export const addTag = async (name) => {
    const res = await request.post(`/tag/add?name=${encodeURIComponent(name)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '添加标签失败，请重试'))
    }
    return data
}
/**
 * 展示所有tag
 * @returns 
 */
export const listTag = async () => {
    const res = await request.get('/tag/list')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取标签失败，请重试'))
    }
    return data
}

/**
 * 删除一批标签
 * @param {number[]} ids 要删除的标签 ID 列表
 */
export const deleteTags = async (ids) => {
    const res = await request.delete(
        '/blog/deleteTags',
        {
            data: ids
        }
    )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除标签失败，请重试'))
    }
    return data
}