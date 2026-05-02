import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/h5/login',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/h5/user/info',
    method: 'get'
  })
}

export function getAuctionList(params) {
  return request({
    url: '/h5/item/list',
    method: 'get',
    params
  })
}

export function getItemDetail(id) {
  return request({
    url: `/h5/item/${id}`,
    method: 'get'
  })
}

export function placeBid(id, data) {
  return request({
    url: `/h5/item/${id}/bid`,
    method: 'post',
    data
  })
}

export function buyNow(id) {
  return request({
    url: `/h5/item/${id}/buyNow`,
    method: 'post'
  })
}

export function getAuctionRecords(id) {
  return request({
    url: `/h5/item/${id}/records`,
    method: 'get'
  })
}

export function getOrderList(status) {
  return request({
    url: '/h5/order/list',
    method: 'get',
    params: { status }
  })
}

export function getOrderDetail(id) {
  return request({
    url: `/h5/order/${id}`,
    method: 'get'
  })
}

export function payOrder(id) {
  return request({
    url: `/h5/order/${id}/pay`,
    method: 'post'
  })
}

export function cancelOrder(id) {
  return request({
    url: `/h5/order/${id}/cancel`,
    method: 'post'
  })
}
