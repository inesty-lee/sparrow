/** 数量格式化：去掉无意义的小数位 */
export function formatQty(value, digits = 2) {
  const num = Number(value)
  if (Number.isNaN(num)) return '-'
  return num.toFixed(digits).replace(/\.?0+$/, '')
}

/** 盘点差异 = 实盘 - 账面 */
export function calcStockDiff(systemQty, actualQty) {
  const system = Number(systemQty) || 0
  const actual = Number(actualQty) || 0
  return Number((actual - system).toFixed(4))
}

/** 是否低于安全库存 */
export function isLowStock(stock, minStock) {
  const current = Number(stock) || 0
  const min = Number(minStock) || 0
  return min > 0 && current <= min
}

/** 条码扫描结果归一化：兼容不同扫码端返回 */
export function normalizeBarcode(result) {
  if (!result) return ''
  if (typeof result === 'string') return result.trim()
  return String(result.code || result.result || result.barcode || '').trim()
}
