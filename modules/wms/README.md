# WMS 仓储管理系统模块

## 📦 模块概述

WMS（Warehouse Management System）仓储管理系统模块，提供完整的仓库管理解决方案，包括库存管理、采购管理、销售管理、盘点管理、调拨管理等核心功能。

## ✨ 功能列表

### 1. 基础数据管理
- ✅ **仓库管理** - 多仓库支持，仓库信息维护
- ✅ **产品管理** - 产品信息、规格、价格管理
- ✅ **分类管理** - 产品分类，支持多级分类
- ✅ **单位管理** - 计量单位管理
- ✅ **供应商管理** - 供应商档案管理
- ✅ **客户管理** - 客户档案、信用管理

### 2. 库存管理
- ✅ **库存查询** - 实时库存查询，多维度筛选
- ✅ **库存预警** - 自动库存预警，定时检查
- ✅ **库存盘点** - 盘点单管理，差异处理
- ✅ **库存调拨** - 仓库间调拨，审批流程
- ✅ **库存流水** - 库存变动记录

### 3. 采购管理
- ✅ **采购单管理** - 采购单创建、审批、入库
- ✅ **采购明细** - 采购明细管理
- ✅ **采购入库** - 采购入库操作

### 4. 销售管理
- ✅ **销售单管理** - 销售单创建、审批、出库
- ✅ **销售明细** - 销售明细管理
- ✅ **销售出库** - 销售出库操作

### 5. 其他出入库
- ✅ **其他入库** - 生产入库、退货入库、调拨入库
- ✅ **其他出库** - 生产领料、报废出库、调拨出库

### 6. 高级功能
- ✅ **库位管理** - 库位定义、库位推荐
- ✅ **批次管理** - 批次追溯、效期管理
- ✅ **条码管理** - 条码生成、条码扫描

### 7. 移动端支持
- ✅ **库存查询** - 移动端库存查询
- ✅ **条码扫描** - 移动端条码扫描
- ✅ **快速盘点** - 移动端盘点操作
- ✅ **入库操作** - 移动端入库
- ✅ **出库操作** - 移动端出库

## 🚀 快速开始

### 1. 数据库初始化

无需手工执行 SQL。启动后端时 Flyway 会自动执行 `web/src/main/resources/db/migration/V1__init.sql`，
完成包括 WMS 在内的全部表结构与种子数据初始化。

### 2. 启动后端服务

```bash
cd d:\project\sparrow
mvn clean install
cd web
mvn spring-boot:run
```

### 3. 启动前端服务

#### 管理后台
```bash
cd frontend/apps/admin-web
npm install
npm run serve
```

#### 移动端
```bash
cd frontend/apps/wms-app
npm install
npm run dev:h5        # H5版本
npm run dev:mp-weixin # 微信小程序版本
```

### 4. 访问系统

- 管理后台：http://localhost:3000
- 移动端：http://localhost:8080
- API文档：http://localhost:8080/doc.html

## 📊 数据库表结构

### 核心表

| 表名 | 说明 |
|------|------|
| wms_warehouse | 仓库表 |
| wms_product | 产品表 |
| wms_category | 产品分类表 |
| wms_unit | 计量单位表 |
| wms_supplier | 供应商表 |
| wms_customer | 客户表 |
| wms_stock | 库存表 |
| wms_stock_record | 库存流水表 |
| wms_stock_alert | 库存预警表 |
| wms_stock_check | 库存盘点主表 |
| wms_stock_check_detail | 库存盘点明细表 |
| wms_stock_transfer | 库存调拨主表 |
| wms_stock_transfer_detail | 库存调拨明细表 |
| wms_purchase | 采购单主表 |
| wms_purchase_detail | 采购单明细表 |
| wms_sale | 销售单主表 |
| wms_sale_detail | 销售单明细表 |
| wms_location | 库位表 |
| wms_batch | 批次表 |
| wms_barcode | 条码表 |
| wms_other_inbound | 其他入库主表 |
| wms_other_inbound_detail | 其他入库明细表 |
| wms_other_outbound | 其他出库主表 |
| wms_other_outbound_detail | 其他出库明细表 |

## 🔌 API接口

### 库存管理
- `GET /wms/stock/page` - 分页查询库存
- `GET /wms/stock/list` - 列表查询库存
- `GET /wms/stock/{id}` - 查询库存详情
- `GET /wms/stock/record` - 查询库存流水
- `POST /wms/stock/adjust` - 库存调整

### 库存预警
- `GET /wms/alert/page` - 分页查询预警
- `GET /wms/alert/unhandle` - 获取未处理预警
- `POST /wms/alert/handle/{id}` - 处理预警
- `POST /wms/alert/check` - 手动检查库存预警

### 库存盘点
- `GET /wms/check/page` - 分页查询盘点单
- `POST /wms/check` - 创建盘点单
- `POST /wms/check/approve/{id}` - 审核盘点单
- `POST /wms/check/complete/{id}` - 完成盘点

### 库存调拨
- `GET /wms/transfer/page` - 分页查询调拨单
- `POST /wms/transfer` - 创建调拨单
- `POST /wms/transfer/approve/{id}` - 审核调拨单
- `POST /wms/transfer/complete/{id}` - 完成调拨

### 条码管理
- `GET /wms/barcode/list` - 查询条码列表
- `GET /wms/barcode/scan/{barcode}` - 扫描条码
- `POST /wms/barcode/generate` - 生成条码

### 移动端API
- `GET /mobile/wms/stock/list` - 移动端库存查询
- `GET /mobile/wms/barcode/scan` - 移动端条码扫描
- `POST /mobile/wms/check/quick` - 移动端快速盘点

## 📱 移动端功能

### 页面列表
- `/pages/wms/index` - WMS首页
- `/pages/wms/stock/list` - 库存查询
- `/pages/wms/stock/detail` - 库存详情
- `/pages/wms/barcode/scan` - 条码扫描
- `/pages/wms/inbound/index` - 入库管理
- `/pages/wms/outbound/index` - 出库管理
- `/pages/wms/check/index` - 库存盘点
- `/pages/wms/alert/list` - 库存预警

### 条码扫描
移动端支持两种扫描方式：
1. **摄像头扫描** - 使用手机摄像头扫描条码
2. **手动输入** - 手动输入条码编号

## 🔧 配置说明

### 库存预警配置
在 `application.yml` 中配置预警检查时间：

```yaml
wms:
  alert:
    cron: "0 0 */1 * * ?"  # 每小时检查一次
    enabled: true           # 启用库存预警
```

### 条码类型支持
系统支持以下条码类型：
- Code128
- Code39
- QR Code
- EAN13

## 📝 使用示例

### 1. 创建采购单

```java
// 1. 创建采购单DTO
WmsPurchaseSaveDTO dto = new WmsPurchaseSaveDTO();
dto.setSupplierId(1L);
dto.setWarehouseId(1L);
dto.setOrderDate(LocalDate.now());

// 2. 添加采购明细
List<WmsPurchaseItemDTO> items = new ArrayList<>();
WmsPurchaseItemDTO item = new WmsPurchaseItemDTO();
item.setProductId(1L);
item.setQuantity(new BigDecimal("10"));
item.setPrice(new BigDecimal("100"));
items.add(item);
dto.setItems(items);

// 3. 保存采购单
purchaseService.save(dto);
```

### 2. 库存盘点

```java
// 1. 创建盘点单
WmsStockCheckSaveDTO dto = new WmsStockCheckSaveDTO();
dto.setWarehouseId(1L);
dto.setCheckDate(LocalDate.now());

// 2. 添加盘点明细
List<WmsStockCheckItemDTO> items = new ArrayList<>();
WmsStockCheckItemDTO item = new WmsStockCheckItemDTO();
item.setProductId(1L);
item.setSystemQuantity(new BigDecimal("100"));
item.setActualQuantity(new BigDecimal("98"));
items.add(item);
dto.setItems(items);

// 3. 保存并审核
checkService.save(dto);
checkService.approve(dto.getId());
checkService.complete(dto.getId()); // 完成后会自动调整库存
```

### 3. 条码扫描（移动端）

```javascript
// 扫描条码
uni.scanCode({
  success: async (res) => {
    const result = await scanBarcode(res.result)
    console.log('产品信息：', result.data)
  }
})
```

## 🔐 权限控制

WMS模块使用Sa-Token进行权限控制，需要在菜单管理中配置相应权限：

- `wms:stock:view` - 库存查看权限
- `wms:stock:edit` - 库存编辑权限
- `wms:purchase:view` - 采购查看权限
- `wms:purchase:edit` - 采购编辑权限
- `wms:sale:view` - 销售查看权限
- `wms:sale:edit` - 销售编辑权限

## 📈 扩展开发

### 添加新的入库类型

1. 在 `wms_other_inbound` 表中添加新的入库类型
2. 在 `WmsOtherInbound` 实体中添加类型常量
3. 在 Service 中实现相应的业务逻辑

### 自定义库存预警规则

1. 实现 `StockAlertRule` 接口
2. 在 `WmsStockAlertServiceImpl` 中注册规则
3. 配置预警检查定时任务

## 🐛 常见问题

### Q: 库存预警不生效？
A: 检查以下几点：
1. 产品是否设置了最小/最大库存
2. 定时任务是否启用
3. 查看日志是否有异常

### Q: 条码扫描失败？
A: 确认：
1. 条码是否存在于系统中
2. 条码状态是否为启用
3. 产品是否关联正确

### Q: 盘点后库存没有调整？
A: 检查：
1. 盘点单是否已完成
2. 是否有差异数据
3. 查看库存流水记录

## 📚 相关文档

- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [MyBatis-Flex 官方文档](https://mybatis-flex.com)
- [uni-app 官方文档](https://uniapp.dcloud.io)
- [Element Plus 官方文档](https://element-plus.org)

## 📄 License

[MIT License](LICENSE)
