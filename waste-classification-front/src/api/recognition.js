import request from '@/utils/request'

/**
 * 上传垃圾图片
 */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/recognition/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 获取识别记录列表
 */
export function getRecognitionRecords(params) {
  return request({
    url: '/recognition/records',
    method: 'get',
    params
  })
}

/**
 * 删除识别记录
 */
export function deleteRecord(id) {
  return request({
    url: `/recognition/record/${id}`,
    method: 'delete'
  })
}

/**
 * 获取用户识别统计
 */
export function getRecognitionStats() {
  return request({
    url: '/recognition/stats',
    method: 'get'
  })
}
