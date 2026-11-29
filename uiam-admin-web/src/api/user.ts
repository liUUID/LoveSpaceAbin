import request from '@/utils/request'

export interface LoginForm {
  username: string
  password: string
}

export interface UserInfo {
  userId: number
  username: string
  nickname: string
  avatar: string
  permissions: string[]
  roles: string[]
}

export interface LoginResponse {
  userId: number
  username: string
  nickname: string
  token: string
}

export interface Response<T = any> {
  code: number
  msg: string
  data: T
}

export interface PageResponse<T = any> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export function login(data: LoginForm) {
  return request.post<any, Response<LoginResponse>>('/auth/login', data)
}

export function getUserInfo() {
  return request.get<any, Response<UserInfo>>('/auth/info')
}

export function logout() {
  return request.post<any, Response>('/auth/logout')
}

export function getUserPage(params: any) {
  return request.get<any, Response<PageResponse>>('/system/user/page', { params })
}

export function getUser(id: number) {
  return request.get<any, Response>(`/system/user/${id}`)
}

export function addUser(data: any) {
  return request.post<any, Response>('/system/user', data)
}

export function updateUser(id: number, data: any) {
  return request.put<any, Response>(`/system/user/${id}`, data)
}

export function deleteUser(id: number) {
  return request.delete<any, Response>(`/system/user/${id}`)
}

export function resetPassword(id: number, password: string) {
  return request.put<any, Response>(`/system/user/${id}/reset-password`, null, {
    params: { password }
  })
}

export function getUserRoles(userId: number) {
  return request.get<any, Response<number[]>>(`/system/user-role/list/${userId}`)
}

export function assignRoles(userId: number, roleIds: number[]) {
  return request.put<any, Response>(`/system/user-role/${userId}`, { roleIds })
}

export function getRolePage(params: any) {
  return request.get<any, Response<PageResponse>>('/system/role/page', { params })
}

export function getRoleList() {
  return request.get<any, Response<any[]>>('/system/role/list')
}

export function getRole(id: number) {
  return request.get<any, Response>(`/system/role/${id}`)
}

export function addRole(data: any) {
  return request.post<any, Response>('/system/role', data)
}

export function updateRole(id: number, data: any) {
  return request.put<any, Response>(`/system/role/${id}`, data)
}

export function deleteRole(id: number) {
  return request.delete<any, Response>(`/system/role/${id}`)
}

export function getPermissionPage(params: any) {
  return request.get<any, Response<PageResponse>>('/system/permission/page', { params })
}

export function getPermissionTree() {
  return request.get<any, Response<any[]>>('/system/permission/tree')
}

export function getPermissionList() {
  return request.get<any, Response<any[]>>('/system/permission/list')
}

// 首页统计
export function getStatistics() {
  return request.get<any, Response<{
    userCount: number
    roleCount: number
    permissionCount: number
    onlineCount: number
  }>>('/system/statistics')
}

// 在线用户列表
export function getOnlineUsers() {
  return request.get<any, Response<any[]>>('/system/online/list')
}

// 强制下线
export function kickOnlineUser(userId: number) {
  return request.delete<any, Response>(`/system/online/${userId}`)
}

export function getPermission(id: number) {
  return request.get<any, Response>(`/system/permission/${id}`)
}

export function addPermission(data: any) {
  return request.post<any, Response>('/system/permission', data)
}

export function updatePermission(id: number, data: any) {
  return request.put<any, Response>(`/system/permission/${id}`, data)
}

export function deletePermission(id: number) {
  return request.delete<any, Response>(`/system/permission/${id}`)
}

export function getRolePermissions(roleId: number) {
  return request.get<any, Response<number[]>>(`/system/role-permission/list/${roleId}`)
}

export function assignPermissions(roleId: number, permissionIds: number[]) {
  return request.put<any, Response>(`/system/role-permission/${roleId}`, { permissionIds })
}
