import request from '@/utils/request'

/**
 * 获取文章评论列表
 */
export function getCommentList(articleId) {
  return request({
    url: `/comment/article/${articleId}`,
    method: 'get'
  })
}

/**
 * 发表评论
 */
export function createComment(data) {
  return request({
    url: '/comment/create',
    method: 'post',
    data
  })
}

/**
 * 删除评论
 */
export function deleteComment(id) {
  return request({
    url: `/comment/${id}`,
    method: 'delete'
  })
}
