import request from '@/utils/request'

export function getH5UserList(params) {
  return request({
    url: '/h5user/list',
    method: 'get',
    params
  })
}

export function getH5UserById(id) {
  return request({
    url: `/h5user/${id}`,
    method: 'get'
  })
}

export function updateStatus(data) {
  return request({
    url: '/h5user/updateStatus',
    method: 'post',
    data
  })
}
