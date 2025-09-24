import request from './request'

/**
 *
 * @param title
 * @param content
 * @param tags
 * @returns {Promise<axios.AxiosResponse<any>>}
 */
export const publishBlog = async (blog) => {
    const res = await request.post('/blog/publishBlog', blog)
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '发布博客失败，请重试'))
    }
    return data
}

/**
 * 上传博客图片
 * @param {File} file     用户在 <input type="file"> 中选择的文件对象
 * @param {number} blogId 博客的 ID
 */
export const uploadImage = async (file, blogId) => {
    // 1. 构造 FormData，key 要和后端 @RequestParam("file") 一致
    const formData = new FormData()
    formData.append('file', file)

    // 2. 发送 POST 请求，formData 放在 body，blogId 放在 params（也会被拼到 ?blogId=1）
    const res = await request.post(
        '/blog/uploadImage',
        formData,
        {
            params: { blogId },
            // 可选：显式声明 multipart/form-data，axios 默认也会正确处理
            headers: { 'Content-Type': 'multipart/form-data' }
        }
    )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '上传图片失败，请重试'))
    }
    return data
}

/**
 *
 * @param userId
 * @returns {Promise<axios.AxiosResponse<any>>}
 */
export const findBlogByUser = async (userId) => {
    const res = await request.get('/blog/findBlogByUser', {
        params: { userId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取博客失败，请重试'))
    }
    return data 
}

/**
 * 编辑blog内容
 * @param {*} blogId 
 * @param {*} title 
 * @param {*} content 
 * @returns 
 */
export const editContent = async (blogId, title, content) => {
    const body = {title, content}
    const res = await request.put(
        '/blog/editContent',
        body,
        {
            params: { blogId }
        }
    )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '编辑博客失败，请重试'))
    }
    return data
}
/**
 * 删除博客
 * @param {} id 
 * @returns 
 */
export const deleteBlog = async (blogId) => {
    const res = await request.delete('/blog/deleteBlog', {
        params: { blogId }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '删除博客失败，请重试'))
    }
    return data
}
/**
 * 获取博客
 * @param {*} id 
 * @returns 
 */
export const checkBlog = async (id) => {
    const res = await request.get('/blog/checkBlog', {
        params: { id }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '检查博客失败，请重试'))
    }
    return data
}

/**
 * 给指定博客添加标签
 * @param {Array<{id:number,name:string}>} tags   Tag 对象列表
 * @param {number} id                              博客 ID
 */
export const addTag = async (tags, id) => {
    const res = await request.post(
        '/blog/addTag',  // 如果你的 controller 类上加了 @RequestMapping("/blog")
        tags,            // 直接当 JSON body 发过去，对应 @RequestBody List<Tag> tags
        {
            params: { id } // 会拼成 ?id=123，对应 @RequestParam Long id
        }
    )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '添加标签失败，请重试'))
    }
    return data
}

/**
 * 显示没有使用过的tag
 * @param {*} id 
 * @returns 
 */
export const showUnusedTag = async (id) => {
    const res = await request.get('/blog/showUnusedTag', {
        params: { id }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '显示标签失败，请重试'))
    }
    return data
}
/**
 * 显示使用过的tag
 * @param {*} id 
 * @returns 
 */
export const showUsedTag = async (id) => {
    const res = await request.get('/blog/showUsedTag', {
        params: { id }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '显示标签失败，请重试'))
    }
    return data
}

/**
 * 查找blog
 * @param {*} key 
 * @returns 
 */
export const searchBlog = async (keyword) => {
    const res = await request.get('/blog/searchBlog', {
        params: { key: keyword }
    })
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '搜索博客失败，请重试'))
    }
    return data
}
/**
 * 获取所有博客
 * @returns 
 */
export const listBlog = async () => {
    const res = await request.get('/blog/listBlog')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }  
    return data
}
/**
 * 按点赞排序
 * @returns 
 */
export const listBlogByPopularity = async () => {
    const res = await request.get('/blog/listBlogByPopularity')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }
    return data
}
/**
 * 查找最近发布的博客
 * @returns 
 */
export const findMyBlog = async () => {
    const res = await request.get('/blog/findMyBlog')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }
    return data
}
/**
 * 按时间升序排序
 * @returns 
 */
export const findMyBlogByTimeAsc = async () => {
    const res = await request.get('/blog/findMyBlogByTimeAsc')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }
    return data
}
  /**
 * 按时间降序排序
 * @returns 
 */
export const findMyBlogByTimeDesc = async () => {
    const res = await request.get('/blog/findMyBlogByTimeDesc')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }
    return data
}
/**
 * 查找点赞过的博客
 * @returns 
 */
export const findLikedBlog = async () => {
    const res = await request.get('/blog/findLikedBlog')
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      return Promise.reject(new Error(msg || '获取博客列表失败，请重试'))
    }
    return data
}

/**
 * 根据用户ID获取用户的博客列表（支持分页）
 * @param {number} userId 用户ID
 * @param {number} page 页码
 * @param {number} pageSize 每页数量
 * @returns
 */
export const getUserBlogs = async (userId, page = 1, pageSize = 10) => {
  const res = await request.get('/blog/getUserBlogs', {
    params: {
      id: userId,
      page: page,
      pageSize: pageSize
    }
  })

    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      return Promise.reject(new Error(msg || '获取用户博客失败，请重试'))
    }
    return data
}


export const addToBrowseHistory = async (blogId) => {
    const res = await request.post(
        '/blog/addToBrowseHistory',
        null,
        {
            params: { blogId }
        }
    )
    const { code, data, msg } = res.data
    if (code !== 10000) {  // 10000 is the success code
      // If the code is not success, reject the promise and show the message
      return Promise.reject(new Error(msg || '编辑博客失败，请重试'))
    }
    return data
}