import request from './request'

export function getVideos(params) {
  return request({
    url: '/videos',
    method: 'get',
    params
  })
}

export function getVideoCategories() {
  return request({
    url: '/videos/categories',
    method: 'get'
  })
}

export function getRecommendedVideos() {
  return request({
    url: '/videos/recommended',
    method: 'get'
  })
}

export function getVideoById(id) {
  return request({
    url: `/videos/${id}`,
    method: 'get'
  })
}
