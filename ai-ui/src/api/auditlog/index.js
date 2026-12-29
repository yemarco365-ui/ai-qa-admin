import request from '@/utils/request'

// 查询审计日志列表（走独立模块 ai-auditlog）
export function list(query) {
  return request({
    url: '/auditlog/list',
    method: 'get',
    params: query
  })
}

// 导出审计日志
export function exportExcel(query) {
  return request({
    url: '/auditlog/export',
    method: 'post',
    params: query
  })
}

// 删除审计日志
export function deleteAuditLog(operId) {
  return request({
    url: `/auditlog/${operId}`,
    method: 'delete'
  })
}

// 修改审计日志
export function updateAuditLog(data) {
  return request({
    url: '/auditlog',
    method: 'put',
    data: data
  })
}


