import request from '@/utils/request'

/**
 * 获取知识内容列表（用户端）
 */
export function getKnowledgeContents(params) {
  return request({
    url: '/knowledge/contents',
    method: 'get',
    params
  })
}

/**
 * 获取知识内容详情
 */
export function getKnowledgeContent(id) {
  return request({
    url: `/knowledge/${id}`,
    method: 'get'
  })
}

/**
 * 搜索知识内容
 */
export function searchKnowledge(params) {
  return request({
    url: '/knowledge/search',
    method: 'get',
    params
  })
}

// ==================== 管理员接口 ====================

/**
 * 获取所有内容（管理员）
 */
export function getAllContents() {
  return request({
    url: '/knowledge/admin/contents',
    method: 'get'
  })
}

/**
 * 发布/编辑内容
 */
export function publishContent(data) {
  return request({
    url: '/knowledge/admin/content',
    method: 'post',
    data
  })
}

/**
 * 删除内容
 */
export function deleteContent(id) {
  return request({
    url: `/knowledge/admin/content/${id}`,
    method: 'delete'
  })
}

/**
 * 上传封面图片
 */
export function uploadCoverImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/knowledge/admin/upload/cover',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
