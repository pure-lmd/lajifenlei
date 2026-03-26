import request from '@/utils/request'

/**
 * 获取商品列表（用户端）
 */
export function getProducts(params) {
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
    url: `/mall/products/${id}`,
    method: 'get'
  })
}

/**
 * 兑换商品
 */
export function exchangeProduct(productId) {
  return request({
    url: '/mall/exchange',
    method: 'post',
    data: { productId }
  })
}

/**
 * 获取我的订单
 */
export function getMyOrders() {
  return request({
    url: '/mall/orders',
    method: 'get'
  })
}

// ==================== 管理员接口 ====================

/**
 * 获取所有商品（管理员）
 */
export function getAllProducts() {
  return request({
    url: '/mall/admin/products',
    method: 'get'
  })
}

/**
 * 新增/编辑商品
 */
export function saveProduct(data) {
  return request({
    url: '/mall/admin/product',
    method: 'post',
    data
  })
}

/**
 * 删除商品
 */
export function deleteProduct(id) {
  return request({
    url: `/mall/admin/product/${id}`,
    method: 'delete'
  })
}

/**
 * 更新商品状态（上架/下架）
 */
export function updateProductStatus(id, enabled) {
  return request({
    url: '/mall/admin/product/status',
    method: 'put',
    data: { id, enabled }
  })
}

/**
 * 审核订单
 */
export function auditOrder(orderId, approved, remark) {
  return request({
    url: '/mall/orders/audit',
    method: 'post',
    data: { orderId, approved, remark }
  })
}

/**
 * 发放订单
 */
export function deliverOrder(orderId) {
  return request({
    url: '/mall/orders/deliver',
    method: 'post',
    data: { orderId }
  })
}

/**
 * 上传图片
 */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/mall/admin/upload/image',
    method: 'post',
    data: formData
  })
}
