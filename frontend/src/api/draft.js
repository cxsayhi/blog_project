
import request from './request'

export const saveDraft = async (draft) => {
    const res = await request.post('/draft/saveDraft', draft)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '保存草稿失败，请重试'))
    }
    return data
}

export const checkDraft = async (draftId) => {
    const res = await request.get('/draft/checkDraft', {
        params: { draftId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取草稿失败，请重试'))
    }
    return data
}

/**
 *
 * @param userId
 * @returns {Promise<axios.AxiosResponse<any>>}
 */
export const findDraftByUser = async (userId) => {
    const res = await request.get('/draft/findDraftByUser', {
        params: { userId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取草稿列表失败，请重试'))
    }
    return data 
}

/**
 * 删除博客
 * @param {} id 
 * @returns 
 */
export const deleteDraft = async (draftId) => {
    const res = await request.delete('/draft/deleteDraft', {
        params: { draftId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除草稿失败，请重试'))
    }
    return data
}