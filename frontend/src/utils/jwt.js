import { jwtDecode } from 'jwt-decode'

/**
 * 解析JWT令牌
 * @param {string} token - JWT令牌
 * @returns {object|null} 解析后的payload，如果解析失败返回null
 */
export const parseJWT = (token) => {
  try {
    if (!token) {
      return null
    }
    
    // 移除Bearer前缀（如果存在）
    const cleanToken = token.replace(/^Bearer\s+/, '')
    
    // 解码JWT
    const decoded = jwtDecode(cleanToken)
    return decoded
  } catch (error) {
    console.error('JWT解析失败:', error)
    return null
  }
}

/**
 * 从JWT令牌中获取用户角色
 * @param {string} token - JWT令牌
 * @returns {number|null} 用户角色，1=普通用户，2=管理员，解析失败返回null
 */
export const getUserRole = (token) => {
  try {
    const payload = parseJWT(token)
    if (!payload) {
      console.log('getUserRole - payload为空')
      return null
    }

    console.log('getUserRole - JWT payload:', payload)

    // 根据JWT payload结构获取role字段
    // 可能的字段名：role, roles, userRole, user_role等
    const role = payload.role || payload.roles || payload.userRole || payload.user_role || null

    // 确保返回的是数字类型
    const numericRole = role ? parseInt(role, 10) : null
    console.log('getUserRole - 原始角色值:', role, '转换后:', numericRole)

    return numericRole
  } catch (error) {
    console.error('获取用户角色失败:', error)
    return null
  }
}

/**
 * 从JWT令牌中获取用户ID
 * @param {string} token - JWT令牌
 * @returns {number|string|null} 用户ID，解析失败返回null
 */
export const getUserId = (token) => {
  try {
    const payload = parseJWT(token)
    if (!payload) {
      return null
    }
    
    // 根据JWT payload结构获取用户ID字段
    // 可能的字段名：id, userId, user_id, sub等
    return payload.id || payload.userId || payload.user_id || payload.sub || null
  } catch (error) {
    console.error('获取用户ID失败:', error)
    return null
  }
}

/**
 * 从JWT令牌中获取用户名
 * @param {string} token - JWT令牌
 * @returns {string|null} 用户名，解析失败返回null
 */
export const getUsername = (token) => {
  try {
    const payload = parseJWT(token)
    if (!payload) {
      return null
    }
    
    // 根据JWT payload结构获取用户名字段
    return payload.username || payload.name || payload.user_name || null
  } catch (error) {
    console.error('获取用户名失败:', error)
    return null
  }
}

/**
 * 检查JWT令牌是否过期
 * @param {string} token - JWT令牌
 * @returns {boolean} true=已过期，false=未过期
 */
export const isTokenExpired = (token) => {
  try {
    const payload = parseJWT(token)
    if (!payload || !payload.exp) {
      return true
    }
    
    // exp字段是Unix时间戳（秒），需要转换为毫秒
    const expirationTime = payload.exp * 1000
    const currentTime = Date.now()
    
    return currentTime >= expirationTime
  } catch (error) {
    console.error('检查令牌过期状态失败:', error)
    return true
  }
}

/**
 * 从localStorage获取令牌并解析角色
 * @returns {number|null} 用户角色，1=普通用户，2=管理员
 */
export const getCurrentUserRole = () => {
  const token = localStorage.getItem('token')
  console.log('getCurrentUserRole - 令牌:', token ? '存在' : '不存在')
  const role = getUserRole(token)
  console.log('getCurrentUserRole - 解析的角色:', role)
  return role
}

/**
 * 根据用户角色获取默认路由路径
 * @param {number} role - 用户角色
 * @returns {string} 路由路径
 */
export const getDefaultRouteByRole = (role) => {
  switch (role) {
    case 1:
      return '/home'      // 普通用户跳转到首页
    case 2:
      return '/admin'     // 管理员跳转到管理员首页
    default:
      return '/home'      // 默认跳转到首页
  }
}
