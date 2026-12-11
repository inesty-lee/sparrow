import request from '@/utils/request'

export function getStockList(params) {
  return request({
    url: '/mobile/wms/stock/list',
    method: 'get',
    params
  })
}

export function getStockDetail(id) {
  return request({
    url: `/mobile/wms/stock/${id}`,
    method: 'get'
  })
}

export function getStockRecords(params) {
  return request({
    url: '/mobile/wms/stock/record',
    method: 'get',
    params
  })
}
