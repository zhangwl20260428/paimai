import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

export function getOrderById(id) {
  return request({
    url: `/order/${id}`,
    method: 'get'
  })
}

export function payOrder(id) {
  return request({
    url: `/order/pay/${id}`,
    method: 'post'
  })
}

export function deliverOrder(id, data) {
  return request({
    url: `/order/deliver/${id}`,
    method: 'post',
    data
  })
}

export function completeOrder(id) {
  return request({
    url: `/order/complete/${id}`,
    method: 'post'
  })
}

export function cancelOrder(id) {
  return request({
    url: `/order/cancel/${id}`,
    method: 'post'
  })
}
