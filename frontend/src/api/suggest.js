import request from './request'

export const getSuggestion = async () => {
    const res = await request.get('/api/suggest')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取提示词失败，请重试'))
    }
    return data
}