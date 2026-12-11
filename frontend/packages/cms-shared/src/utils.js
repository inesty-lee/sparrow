import { ARTICLE_STATUS, COMMENT_STATUS } from './constants.js'

export function articleStatusLabel(value) {
  const item = Object.values(ARTICLE_STATUS).find(status => status.value === Number(value))
  return item ? item.label : '-'
}

export function commentStatusLabel(value) {
  const item = Object.values(COMMENT_STATUS).find(status => status.value === Number(value))
  return item ? item.label : '-'
}

/** 列表摘要：去掉富文本标签并截断 */
export function plainSummary(html, maxLength = 54) {
  if (!html) return ''
  const text = String(html)
    .replace(/<[^>]+>/g, '')
    .replace(/&nbsp;/g, ' ')
    .trim()
  return text.length > maxLength ? `${text.slice(0, maxLength)}...` : text
}

/** 拼接阅读原文/详情地址 */
export function buildArticleUrl(baseUrl, articleId) {
  if (!baseUrl) return ''
  const trimmed = baseUrl.replace(/\/$/, '')
  return `${trimmed}/article/${articleId}`
}
