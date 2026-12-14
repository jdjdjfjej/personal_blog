import request from '@/utils/request'

/**
 * 获取分类列表（基础信息）
 */
export function getCategoryList() {
  return request({
    url: '/categories/list',
    method: 'get'
  })
}

/**
 * 获取分类列表（包含文章数量）
 */
export function getCategoryListWithCount() {
  return request({
    url: '/categories/list-with-count',
    method: 'get'
  })
}

/**
 * 获取所有分类及其已审核文章列表
 */
export function getCategoriesWithArticles() {
  return request({
    url: '/categories/list-with-articles',
    method: 'get'
  })
}

/**
 * 获取指定分类下的已审核文章列表
 */
export function getArticlesByCategoryId(categoryId) {
  return request({
    url: `/categories/${categoryId}/articles`,
    method: 'get'
  })
}

/**
 * 获取分类详情
 */
export function getCategoryDetail(id) {
  return request({
    url: `/categories/${id}`,
    method: 'get'
  })
}

/**
 * 创建分类
 */
export function createCategory(data) {
  return request({
    url: '/categories/create',
    method: 'post',
    data
  })
}

/**
 * 更新分类
 */
export function updateCategory(data) {
  return request({
    url: '/categories/update',
    method: 'put',
    data
  })
}

/**
 * 删除分类
 */
export function deleteCategory(id) {
  return request({
    url: `/categories/delete/${id}`,
    method: 'delete'
  })
}
