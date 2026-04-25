import request from './request'

export function addBodyRecord(data) {
  return request({
    url: '/body-records',
    method: 'post',
    data
  })
}

export function getBodyRecords(params) {
  return request({
    url: '/body-records',
    method: 'get',
    params
  })
}

export function getRecentBodyRecords(days) {
  return request({
    url: '/body-records/recent',
    method: 'get',
    params: { days }
  })
}

export function getLatestBodyRecord() {
  return request({
    url: '/body-records/latest',
    method: 'get'
  })
}

export function addWorkoutRecord(data) {
  return request({
    url: '/workout-records',
    method: 'post',
    data
  })
}

export function getWorkoutRecords(params) {
  return request({
    url: '/workout-records',
    method: 'get',
    params
  })
}

export function getRecentWorkoutRecords(days) {
  return request({
    url: '/workout-records/recent',
    method: 'get',
    params: { days }
  })
}

export function updateWorkoutRecord(id, data) {
  return request({
    url: `/workout-records/${id}`,
    method: 'put',
    data
  })
}

export function deleteWorkoutRecord(id) {
  return request({
    url: `/workout-records/${id}`,
    method: 'delete'
  })
}

export function addDietRecord(data) {
  return request({
    url: '/diet-records',
    method: 'post',
    data
  })
}

export function getDietRecords(params) {
  return request({
    url: '/diet-records',
    method: 'get',
    params
  })
}

export function getRecentDietRecords(days) {
  return request({
    url: '/diet-records/recent',
    method: 'get',
    params: { days }
  })
}

export function updateDietRecord(id, data) {
  return request({
    url: `/diet-records/${id}`,
    method: 'put',
    data
  })
}

export function deleteDietRecord(id) {
  return request({
    url: `/diet-records/${id}`,
    method: 'delete'
  })
}
