# @sparrow/wms-shared

WMS 业务域共享常量与纯函数，不依赖 Vue / uni-app，可被管理端、H5、小程序、App 同时使用。

## 内容

- `WMS_API` / `MOBILE_WMS_API`：接口路径
- `formatQty`：数量格式化
- `calcStockDiff`：盘点差异
- `isLowStock`：安全库存判断
- `normalizeBarcode`：扫码结果归一化

## 使用

```js
import { formatQty, calcStockDiff, isLowStock } from '@sparrow/wms-shared'

const diff = calcStockDiff(row.systemQty, row.actualQty)
const low = isLowStock(row.stock, row.minStock)
```
