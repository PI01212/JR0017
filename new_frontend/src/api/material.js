import request from '@/utils/request'

export function createMaterial(data) {
  return request({
    url: '/material/create',
    method: 'post',
    data
  })
}

export function updateMaterial(data) {
  return request({
    url: '/material/update',
    method: 'put',
    data
  })
}

export function deleteMaterial(id) {
  return request({
    url: `/material/delete/${id}`,
    method: 'delete'
  })
}

export function getMaterialById(id) {
  return request({
    url: `/material/${id}`,
    method: 'get'
  })
}

export function listMaterials(params) {
  return request({
    url: '/material/list',
    method: 'get',
    params
  })
}

export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/common/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
