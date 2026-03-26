import request from '@/utils/request'

/**
 * 获取活动列表
 */
export function getActivities(params) {
  return request({
    url: '/activity/list',
    method: 'get',
    params
  })
}

/**
 * 获取活动详情
 */
export function getActivityDetail(id) {
  return request({
    url: `/activity/${id}`,
    method: 'get'
  })
}

/**
 * 活动报名
 */
export function registerActivity(id) {
  return request({
    url: `/activity/register`,
    method: 'post',
    data: { activityId: id }
  })
}

/**
 * 取消报名
 */
export function cancelRegistration(id) {
  return request({
    url: `/activity/cancel`,
    method: 'post',
    data: { activityId: id }
  })
}

/**
 * 获取我的报名记录
 */
export function getMyRegistrations(params) {
  return request({
    url: '/activity/my-registrations',
    method: 'get',
    params
  })
}

/**
 * 发布活动（管理员）
 */
export function publishActivity(data) {
  return request({
    url: '/activity/admin/publish',
    method: 'post',
    data
  })
}

/**
 * 编辑活动（管理员）
 */
export function updateActivity(data) {
  return request({
    url: '/activity/admin/update',
    method: 'put',
    data
  })
}

/**
 * 删除活动（管理员）
 */
export function deleteActivity(id) {
  return request({
    url: `/activity/admin/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 更新活动状态（管理员）
 */
export function updateActivityStatus(id, status) {
  return request({
    url: '/activity/admin/status',
    method: 'put',
    data: { id, status }
  })
}

/**
 * 获取活动报名名单
 */
export function getActivityRegistrations(activityId) {
  return request({
    url: '/activity/registrations/list',
    method: 'get',
    params: { activityId }
  })
}

/**
 * 上传活动海报图片
 */
export function uploadActivityImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/activity/admin/upload/image',
    method: 'post',
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    data: formData
  })
}
