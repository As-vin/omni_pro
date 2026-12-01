// 全局方法-获取token
export const checkAuth = () => {
  const token = localStorage.getItem('token')
  return !!token
}
// 全局方法-获取用户信息
export const getUserInfo = () => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
}
// 全局方法-清除token及用户信息
export const clearAuth = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}