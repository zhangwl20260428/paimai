import request from '@/utils/request'

export function getItemList(params) {
  return request({
    url: '/item/list',
    method: 'get',
    params
  })
}

export function getItemById(id) {
  return request({
    url: `/item/${id}`,
    method: 'get'
  })
}

export function getItemImages(id) {
  return request({
    url: `/item/${id}/images`,
    method: 'get'
  })
}

export function addItem(data) {
  return request({
    url: '/item/add',
    method: 'post',
    data
  })
}

export function updateItem(data) {
  return request({
    url: '/item/update',
    method: 'post',
    data
  })
}

export function updateStatus(data) {
  return request({
    url: '/item/updateStatus',
    method: 'post',
    data
  })
}

export function startAuction(id) {
  return request({
    url: `/item/startAuction/${id}`,
    method: 'post'
  })
}

export function endAuction(id) {
  return request({
    url: `/item/endAuction/${id}`,
    method: 'post'
  })
}

export function deleteItem(id) {
  return request({
    url: `/item/${id}`,
    method: 'delete'
  })
}
