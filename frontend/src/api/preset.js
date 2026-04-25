import request from './request'

export function getWorkoutPresets(category) {
  return request({
    url: '/presets/workout',
    method: 'get',
    params: { category }
  })
}

export function getWorkoutCategories() {
  return request({
    url: '/presets/workout/categories',
    method: 'get'
  })
}

export function getDietPresets(category, mealType) {
  return request({
    url: '/presets/diet',
    method: 'get',
    params: { category, mealType }
  })
}

export function getDietCategories() {
  return request({
    url: '/presets/diet/categories',
    method: 'get'
  })
}
