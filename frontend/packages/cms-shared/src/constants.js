/** 与后端 ArticleStatusEnum 保持一致 */
export const ARTICLE_STATUS = {
  DRAFT: { value: 0, label: '草稿' },
  PUBLISHED: { value: 1, label: '已发布' },
  OFFLINE: { value: 2, label: '已下架' },
  PENDING_APPROVAL: { value: 3, label: '待审批' },
  APPROVAL_REJECTED: { value: 4, label: '审批拒绝' }
}

/** 与后端 CommentStatusEnum 保持一致 */
export const COMMENT_STATUS = {
  PENDING: { value: 0, label: '待审核' },
  APPROVED: { value: 1, label: '已通过' },
  REJECTED: { value: 2, label: '已拒绝' }
}

export const CMS_API = {
  articlePage: '/cms/article/page',
  articleDetail: '/cms/article/detail',
  categoryList: '/cms/category/list',
  tagList: '/cms/tag/list'
}
