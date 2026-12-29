import request from '@/utils/request'

// 查询对话历史列表
export function listChatHistory(query) {
  return request({
    url: '/chatHistory/list',
    method: 'get',
    params: query
  })
}

// 查询对话历史详细
export function getChatHistory(id) {
  return request({
    url: '/chatHistory/' + id,
    method: 'get'
  })
}

// 新增对话历史
export function addChatHistory(data) {
  return request({
    url: '/chatHistory',
    method: 'post',
    data: data
  })
}

// 修改对话历史
export function updateChatHistory(data) {
  return request({
    url: '/chatHistory',
    method: 'put',
    data: data
  })
}

// 删除对话历史
export function delChatHistory(id) {
  return request({
    url: '/chatHistory/' + id,
    method: 'delete'
  })
}

// 批量删除对话历史
export function batchDeleteChatHistory(ids) {
  return request({
    url: '/chatHistory/' + ids,
    method: 'delete'
  })
}

// 导出对话历史
export function exportChatHistory(query) {
  return request({
    url: '/chatHistory/export',
    method: 'post',
    data: query
  })
}

// 根据会话ID查询对话历史
export function getChatHistoryBySession(sessionId) {
  return request({
    url: '/chatHistory/session/' + sessionId,
    method: 'get'
  })
}

// 获取所有会话ID列表
export function getAllSessionIds() {
  return request({
    url: '/chatHistory/sessions',
    method: 'get'
  })
}

// 获取对话历史统计信息
export function getChatHistoryStats() {
  return request({
    url: '/chatHistory/stats',
    method: 'get'
  })
}
