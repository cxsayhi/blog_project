// 测试JWT解析功能的示例代码
import { parseJWT, getUserRole, getUserId, getUsername } from './jwt.js'

// 创建一个测试JWT令牌（仅用于测试，实际使用中令牌来自后端）
// 这是一个示例JWT，包含role=1的普通用户信息
const testTokenUser = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJ0ZXN0dXNlciIsImVtYWlsIjoidGVzdEBleGFtcGxlLmNvbSIsInJvbGUiOjEsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDg2NDAwfQ.example'

// 这是一个示例JWT，包含role=2的管理员信息
const testTokenAdmin = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6MiwidXNlcm5hbWUiOiJhZG1pbiIsImVtYWlsIjoiYWRtaW5AZXhhbXBsZS5jb20iLCJyb2xlIjoyLCJpYXQiOjE3MDAwMDAwMDAsImV4cCI6MTcwMDA4NjQwMH0.example'

// 测试函数
export const testJWTParsing = () => {
  console.log('=== JWT解析测试 ===')
  
  // 测试普通用户令牌
  console.log('测试普通用户令牌:')
  const userPayload = parseJWT(testTokenUser)
  console.log('解析结果:', userPayload)
  console.log('用户角色:', getUserRole(testTokenUser))
  console.log('用户ID:', getUserId(testTokenUser))
  console.log('用户名:', getUsername(testTokenUser))
  
  console.log('\n测试管理员令牌:')
  const adminPayload = parseJWT(testTokenAdmin)
  console.log('解析结果:', adminPayload)
  console.log('用户角色:', getUserRole(testTokenAdmin))
  console.log('用户ID:', getUserId(testTokenAdmin))
  console.log('用户名:', getUsername(testTokenAdmin))
  
  console.log('\n=== 测试完成 ===')
}

// 在浏览器控制台中可以调用这个函数进行测试
// 使用方法：
// import { testJWTParsing } from './utils/test-jwt.js'
// testJWTParsing()
