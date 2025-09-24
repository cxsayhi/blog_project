import request from './request'
/**
 * 关注
 * @param {*} userId 
 * @returns 
 */
export const follow = async (userId) => {
    const res = await request.post(`/follower/follow?userId=${encodeURIComponent(userId)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '关注失败，请重试'))
    }
    return data
}
/**
 * 取关
 * @param {*} userId 
 * @returns 
 */
export const unfollow = async (userId) => {
    const res = await request.post(`/follower/unfollow?userId=${encodeURIComponent(userId)}`)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '取消关注失败，请重试'))
    }
    return data
}
/**
 * 显示关注者
 * @returns 
 */
export const showFollower = async () => {
    const res = await request.get('follower/showFollower')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '显示粉丝失败，请重试'))
    }
    return data
}
/**
 * 显示我关注的人
 * @returns 
 */
export const showFollowing = async () => {
    const res = await request.get('follower/showFollowing')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '显示关注者失败，请重试'))
    }
    return data
}
/**
 * 切换是否关注
 * @param {*} blogId 
 * @returns 
 */
export const toggleFollow = async (userId) => {
  const res = await request.post(`/follower/toggleFollow?userId=${encodeURIComponent(userId)}`)
  const { code, data, msg } = res.data
  if (code !== 10000) {  // 10000 is the success code
    // If the code is not success, reject the promise and show the message
    return Promise.reject(new Error(msg || '关注失败，请重试'))
  }
  return data
}

export const checkFollowStatus = async (userId) => {
  const res = await request.get(`/follower/checkFollowStatus?userId=${encodeURIComponent(userId)}`)
  const { code, data, msg } = res.data
  if (code !== 10000) {  // 10000 is the success code
    // If the code is not success, reject the promise and show the message
    return Promise.reject(new Error(msg || '关注失败，请重试'))
  }
  return data
}