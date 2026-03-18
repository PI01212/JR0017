import request from '@/utils/request'

export function createNotice(data) {
  return request({
    url: '/notice/create',
    method: 'post',
    data
  })
}

export function updateNotice(data) {
  return request({
    url: '/notice/update',
    method: 'put',
    data
  })
}

export function deleteNotice(id) {
  return request({
    url: `/notice/delete/${id}`,
    method: 'delete'
  })
}

export function getNoticeById(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}

export function listNotices(params) {
  return request({
    url: '/notice/list',
    method: 'get',
    params
  })
}

export function listNoticesPost(dto) {
  return request({
    url: '/notice/list',
    method: 'post',
    data: dto
  })
}
