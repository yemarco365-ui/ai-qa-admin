import request from '@/utils/request'

// 查询知识库文件列表
export function listFiles(query) {
  return request({
    url: '/knowledge/files/list',
    method: 'get',
    params: query
  })
}

// 查询知识库文件详细
export function getFiles(id) {
  return request({
    url: '/knowledge/files/' + id,
    method: 'get'
  })
}

// 新增知识库文件
export function addFiles(data) {
  return request({
    url: '/knowledge/files',
    method: 'post',
    data: data
  })
}

// 修改知识库文件
export function updateFiles(data) {
  return request({
    url: '/knowledge/files',
    method: 'put',
    data: data
  })
}

// 删除知识库文件
export function delFiles(id) {
  return request({
    url: '/knowledge/files/' + id,
    method: 'delete'
  })
}

// 上传文件
export function uploadFile(data) {
  return request({
    url: '/knowledge/files/upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传文件到腾讯云
export function uploadFileToCos(data) {
  return request({
    url: '/knowledge/files/upload/cos',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 搜索文件
export function searchFiles(query) {
  return request({
    url: '/knowledge/files/search',
    method: 'get',
    params: query
  })
}

// 获取文件统计信息
export function getFilesStats() {
  return request({
    url: '/knowledge/files/stats',
    method: 'get'
  })
}

export function getFilesDailyStats() {
  return request({
    url: '/knowledge/files/dailyStats',
    method: 'get'
  })
}