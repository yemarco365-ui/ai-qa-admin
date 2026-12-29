import request from '@/utils/request'

// 查询人员管理列表
export function listUser(query) {
  return request({
    url: '/merchant/user/list',
    method: 'get',
    params: query
  })
}

// 查询人员管理详细
export function getUser(id) {
  return request({
    url: '/merchant/user/' + id,
    method: 'get'
  })
}

// 新增人员管理
export function addUser(data) {
  return request({
    url: '/merchant/user',
    method: 'post',
    data: data
  })
}

// 修改人员管理
export function updateUser(data) {
  return request({
    url: '/merchant/user',
    method: 'put',
    data: data
  })
}

// 删除人员管理
export function delUser(id) {
  return request({
    url: '/merchant/user/' + id,
    method: 'delete'
  })
}

export function getMerchantUserStats() {
  return request({
    url: '/merchant/user/stats',
    method: 'get'
  })
}

export function getMerchantUserDailyStats() {
  return request({
    url: '/merchant/user/dailyStats',
    method: 'get'
  })
}