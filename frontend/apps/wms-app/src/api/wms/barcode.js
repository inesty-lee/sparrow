import request from '@/utils/request'

export function scanBarcode(barcode) {
  return request({
    url: `/mobile/wms/barcode/scan`,
    method: 'get',
    params: { barcode }
  })
}

export function generateBarcode(productId, barcodeType) {
  return request({
    url: '/wms/barcode/generate',
    method: 'post',
    params: { productId, barcodeType }
  })
}
