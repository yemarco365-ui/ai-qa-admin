import request from '@/utils/request'

// 搜索系统文件
export function searchSystemFiles(query) {
  return request({
    url: '/system/files/search',
    method: 'get',
    params: query
  })
}

// 获取系统文件列表
export function listSystemFiles(query) {
  return request({
    url: '/system/files/list',
    method: 'get',
    params: query
  })
}

// 获取系统文件详情
export function getSystemFile(fileId) {
  return request({
    url: '/system/files/' + fileId,
    method: 'get'
  })
}

// 获取系统文件统计信息
export function getSystemFilesStats() {
  return request({
    url: '/system/files/stats',
    method: 'get'
  })
}

// 扫描系统目录
export function scanSystemDirectory(path) {
  return request({
    url: '/system/files/scan',
    method: 'post',
    data: { path }
  })
}

// 获取文件内容预览
export function getFileContentPreview(filePath) {
  return request({
    url: '/system/files/content',
    method: 'get',
    params: { filePath }
  })
}

// 获取文件元数据
export function getFileMetadata(filePath) {
  return request({
    url: '/system/files/metadata',
    method: 'get',
    params: { filePath }
  })
}
