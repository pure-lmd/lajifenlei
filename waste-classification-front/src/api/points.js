import request from '@/utils/request'

/**
 * 每日打卡
 */
export function dailyCheckIn() {
  return request({
    url: '/points/checkin',
    method: 'post'
  })
}

/**
 * 获取答题题目
 */
export function getQuizQuestions(params) {
  return request({
    url: '/points/quiz',
    method: 'get',
    params
  })
}

/**
 * 提交答题答案
 */
export function submitQuiz(data) {
  return request({
    url: '/points/quiz/submit',
    method: 'post',
    data
  })
}

/**
 * 获取积分余额
 */
export function getPointsBalance() {
  return request({
    url: '/points/balance',
    method: 'get'
  })
}

/**
 * 获取积分明细
 */
export function getPointsRecords(params) {
  return request({
    url: '/points/records',
    method: 'get',
    params
  })
}

/**
 * 获取积分商品列表
 */
export function getPointsProducts(params) {
  return request({
    url: '/mall/products',
    method: 'get',
    params
  })
}

/**
 * 获取商品详情
 */
export function getProductDetail(id) {
  return request({
    url: `/mall/product/${id}`,
    method: 'get'
  })
}

/**
 * 兑换商品
 */
export function exchangeProduct(data) {
  return request({
    url: '/mall/exchange',
    method: 'post',
    data
  })
}

/**
 * 获取我的订单列表
 */
export function getMyOrders(params) {
  return request({
    url: '/mall/orders',
    method: 'get',
    params
  })
}

/**
 * 取消订单
 */
export function cancelOrder(id) {
  return request({
    url: `/mall/order/${id}/cancel`,
    method: 'post'
  })
}

/**
 * 获取用户积分统计（连续打卡天数等）
 */
export function getPointsStats() {
  return request({
    url: '/points/stats',
    method: 'get'
  })
}
