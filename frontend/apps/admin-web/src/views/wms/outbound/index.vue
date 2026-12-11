<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:outbound:add'" type="primary" icon="el-icon-plus" @click="add">新增出库</el-button>
			</div>
			<div class="right-panel">
				<el-select v-model="searchWarehouseId" placeholder="仓库" clearable style="width: 150px;">
					<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
				<el-select v-model="searchType" placeholder="出库类型" clearable style="width: 120px;">
					<el-option label="销售出库" :value="1"></el-option>
					<el-option label="生产领料" :value="2"></el-option>
					<el-option label="报废出库" :value="3"></el-option>
					<el-option label="调拨出库" :value="4"></el-option>
					<el-option label="盘亏出库" :value="5"></el-option>
					<el-option label="赠送出库" :value="6"></el-option>
					<el-option label="其他出库" :value="7"></el-option>
				</el-select>
				<el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
					<el-option label="草稿" :value="0"></el-option>
					<el-option label="待审批" :value="1"></el-option>
					<el-option label="已出库" :value="2"></el-option>
				</el-select>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="出库单号" prop="orderNo" width="150"></el-table-column>
				<el-table-column label="仓库" prop="warehouseId" width="120">
					<template #default="scope">
						{{ getWarehouseName(scope.row.warehouseId) }}
					</template>
				</el-table-column>
				<el-table-column label="出库类型" prop="outboundType" width="100">
					<template #default="scope">
						{{ getOutboundTypeName(scope.row.outboundType) }}
					</template>
				</el-table-column>
				<el-table-column label="出库日期" prop="outboundDate" width="120"></el-table-column>
				<el-table-column label="总金额" prop="totalAmount" width="120"></el-table-column>
				<el-table-column label="状态" prop="status" width="100">
					<template #default="scope">
						<el-tag :type="getStatusType(scope.row.status)" size="small">
							{{ getStatusText(scope.row.status) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button type="primary" size="small" link @click="view(scope.row)">查看</el-button>
						<el-button v-auth="'wms:outbound:edit'" v-if="scope.row.status === 0" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:outbound:approve'" v-if="scope.row.status === 0" type="success" size="small" link @click="submitOrder(scope.row)">提交</el-button>
						<el-button v-auth="'wms:outbound:approve'" v-if="scope.row.status === 1" type="success" size="small" link @click="approve(scope.row)">审批</el-button>
						<el-button v-auth="'wms:outbound:delete'" v-if="scope.row.status === 0" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="仓库" prop="warehouseId">
						<el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%;" :disabled="isView" @change="onWarehouseChange">
							<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="出库类型" prop="outboundType">
						<el-select v-model="form.outboundType" placeholder="请选择类型" style="width: 100%;" :disabled="isView">
							<el-option label="销售出库" :value="1"></el-option>
							<el-option label="生产领料" :value="2"></el-option>
							<el-option label="报废出库" :value="3"></el-option>
							<el-option label="调拨出库" :value="4"></el-option>
							<el-option label="盘亏出库" :value="5"></el-option>
							<el-option label="赠送出库" :value="6"></el-option>
							<el-option label="其他出库" :value="7"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="出库日期" prop="outboundDate">
				<el-date-picker v-model="form.outboundDate" type="date" placeholder="选择日期" style="width: 100%;" :disabled="isView"></el-date-picker>
			</el-form-item>
			<el-form-item label="商品明细">
				<el-button v-if="!isView" type="primary" size="small" @click="openProductSelect" style="margin-bottom: 10px;">添加商品</el-button>
				<el-table :data="form.items" border size="small">
					<el-table-column label="商品名称" prop="productName" min-width="150"></el-table-column>
					<el-table-column label="商品编码" prop="productCode" width="100"></el-table-column>
					<el-table-column label="可用库存" width="90" align="right">
						<template #default="scope">
							<span :style="{ color: scope.row.availableQuantity > 0 ? '#67c23a' : '#f56c6c' }">
								{{ scope.row.availableQuantity || 0 }}
							</span>
						</template>
					</el-table-column>
					<el-table-column label="出库数量" width="130">
						<template #default="scope">
							<el-input-number v-if="!isView" v-model="scope.row.quantity" :min="1" :max="scope.row.availableQuantity" size="small" style="width: 100%;" @change="calcAmount(scope.row)"></el-input-number>
							<span v-else>{{ scope.row.quantity }}</span>
						</template>
					</el-table-column>
					<el-table-column label="单价" width="120">
						<template #default="scope">
							<el-input-number v-if="!isView" v-model="scope.row.price" :min="0" :precision="2" size="small" style="width: 100%;" @change="calcAmount(scope.row)"></el-input-number>
							<span v-else>{{ scope.row.price }}</span>
						</template>
					</el-table-column>
					<el-table-column label="金额" width="120">
						<template #default="scope">
							{{ scope.row.amount || 0 }}
						</template>
					</el-table-column>
					<el-table-column v-if="!isView" label="操作" width="80">
						<template #default="scope">
							<el-button type="danger" size="small" link @click="removeProduct(scope.$index)">删除</el-button>
						</template>
					</el-table-column>
				</el-table>
			</el-form-item>
			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" :disabled="isView"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialogVisible = false">取消</el-button>
			<el-button v-if="!isView" type="primary" @click="submit" :loading="isSaving">保存</el-button>
		</template>
	</el-dialog>

	<el-dialog v-model="productSelectVisible" title="选择商品" width="800px" destroy-on-close>
		<div style="margin-bottom: 15px;">
			<el-input v-model="productSearch" placeholder="搜索商品名称/编码" clearable style="width: 200px;" @keyup.enter="loadStockProducts"></el-input>
			<el-button type="primary" icon="el-icon-search" @click="loadStockProducts" style="margin-left: 10px;">搜索</el-button>
		</div>
		<el-table ref="productTable" :data="stockProductList" border size="small" max-height="400" @selection-change="productSelectionChange">
			<el-table-column type="selection" width="50" :selectable="canSelectProduct"></el-table-column>
			<el-table-column prop="productName" label="商品名称" min-width="150"></el-table-column>
			<el-table-column prop="productCode" label="商品编码" width="100"></el-table-column>
			<el-table-column prop="spec" label="规格" width="80"></el-table-column>
			<el-table-column prop="unitName" label="单位" width="60"></el-table-column>
			<el-table-column prop="availableQuantity" label="可用库存" width="90" align="right">
				<template #default="scope">
					<span :style="{ color: scope.row.availableQuantity > 0 ? '#67c23a' : '#f56c6c' }">
						{{ scope.row.availableQuantity || 0 }}
					</span>
				</template>
			</el-table-column>
		</el-table>
		<template #footer>
			<el-button @click="productSelectVisible = false">取 消</el-button>
			<el-button type="primary" @click="confirmProductSelect">确 定</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'wms_outbound_index',
	data() {
		return {
			apiObj: this.$API.wms.outbound.page,
			dialogVisible: false,
			dialogTitle: '新增出库单',
			isSaving: false,
			isView: false,
			searchWarehouseId: null,
			searchType: null,
			searchStatus: null,
			warehouseList: [],
			productList: [],
			productSelectVisible: false,
			productSearch: '',
			stockProductList: [],
			productSelection: [],
			form: {
				id: null,
				warehouseId: null,
				outboundType: 7,
				outboundDate: new Date(),
				remark: '',
				items: []
			},
			rules: {
				warehouseId: [{required: true, message: '请选择仓库', trigger: 'change'}],
				outboundType: [{required: true, message: '请选择出库类型', trigger: 'change'}],
				outboundDate: [{required: true, message: '请选择出库日期', trigger: 'change'}]
			}
		}
	},
	mounted() {
		this.loadWarehouseList()
		this.loadProductList()
	},
	methods: {
		async loadWarehouseList() {
			const res = await this.$API.wms.warehouse.list.get()
			this.warehouseList = res.data || []
		},
		async loadProductList() {
			const res = await this.$API.wms.product.list.get()
			this.productList = res.data || []
		},
		getWarehouseName(warehouseId) {
			const warehouse = this.warehouseList.find(w => w.id === warehouseId)
			return warehouse ? warehouse.name : warehouseId
		},
		getProductName(productId) {
			const product = this.productList.find(p => p.id === productId)
			return product ? product.name : productId
		},
		getOutboundTypeName(type) {
			const types = {
				1: '销售出库', 
				2: '生产领料', 
				3: '报废出库', 
				4: '调拨出库', 
				5: '盘亏出库', 
				6: '赠送出库', 
				7: '其他出库'
			}
			return types[type] || '未知'
		},
		getStatusType(status) {
			const types = {0: 'info', 1: 'warning', 2: 'success', 3: 'danger'}
			return types[status] || 'info'
		},
		getStatusText(status) {
			const texts = {0: '草稿', 1: '待审批', 2: '已出库', 3: '已取消'}
			return texts[status] || '未知'
		},
		search(){
			this.$refs.table.reload({
				warehouseId: this.searchWarehouseId,
				outboundType: this.searchType,
				status: this.searchStatus
			})
		},
		add(){
			this.form = {
				id: null,
				warehouseId: null,
				outboundType: 7,
				outboundDate: new Date(),
				remark: '',
				items: []
			}
			this.isView = false
			this.dialogTitle = '新增出库单'
			this.dialogVisible = true
		},
		edit(row){
			this.loadDetail(row.id, false)
		},
		view(row){
			this.loadDetail(row.id, true)
		},
		async loadDetail(id, isView) {
			const res = await this.$API.wms.outbound.detail.get(id)
			const data = res.data || {}
			this.form = {
				id: data.id,
				warehouseId: data.warehouseId,
				outboundType: data.outboundType,
				outboundDate: data.outboundDate,
				remark: data.remark || '',
				items: []
			}
			if (data.details && data.details.length > 0) {
				for (const d of data.details) {
					this.form.items.push({
						productId: d.productId,
						productName: d.productName || this.getProductName(d.productId),
						productCode: d.productCode || '',
						quantity: d.quantity,
						price: d.price,
						amount: d.amount,
						availableQuantity: d.availableQuantity || 0
					})
				}
			}
			this.isView = isView
			this.dialogTitle = isView ? '查看出库单' : '编辑出库单'
			this.dialogVisible = true
		},
		onWarehouseChange() {
			this.form.items = []
			this.stockProductList = []
		},
		openProductSelect() {
			if (!this.form.warehouseId) {
				this.$message.warning('请先选择仓库')
				return
			}
			this.productSearch = ''
			this.loadStockProducts()
			this.productSelectVisible = true
		},
		async loadStockProducts() {
			const res = await this.$API.wms.stock.list.get({
				warehouseId: this.form.warehouseId,
				keyword: this.productSearch || null
			})
			this.stockProductList = res.data || []
		},
		canSelectProduct(row) {
			return row.availableQuantity > 0
		},
		productSelectionChange(selection) {
			this.productSelection = selection
		},
		confirmProductSelect() {
			for (const stock of this.productSelection) {
				const exists = this.form.items.some(item => item.productId === stock.productId)
				if (!exists) {
					this.form.items.push({
						productId: stock.productId,
						productName: stock.productName,
						productCode: stock.productCode,
						quantity: 1,
						price: stock.costPrice || 0,
						amount: stock.costPrice || 0,
						availableQuantity: stock.availableQuantity
					})
				}
			}
			this.productSelectVisible = false
		},
		removeProduct(index) {
			this.form.items.splice(index, 1)
		},
		calcAmount(row) {
			row.amount = (row.quantity || 0) * (row.price || 0)
		},
		async submitOrder(row) {
			await this.$confirm('确定提交该出库单吗？', '提示', { type: 'warning' })
			await this.$API.wms.outbound.submit.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("提交成功")
		},
		async approve(row) {
			await this.$confirm('确定审批通过该出库单吗？审批后将减少库存。', '提示', { type: 'warning' })
			await this.$API.wms.outbound.approve.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("审批成功")
		},
		async del(row) {
			await this.$confirm(`确定删除出库单"${row.orderNo}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.outbound.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		formatDate(date) {
			if (!date) return null
			const d = new Date(date)
			const year = d.getFullYear()
			const month = String(d.getMonth() + 1).padStart(2, '0')
			const day = String(d.getDate()).padStart(2, '0')
			return `${year}-${month}-${day}`
		},
		submit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					if (this.form.items.length === 0) {
						this.$message.warning("请添加商品明细")
						return
					}
					for (const item of this.form.items) {
						if (item.quantity > item.availableQuantity) {
							this.$message.warning(`商品"${item.productName}"出库数量不能超过可用库存`)
							return
						}
					}
					this.isSaving = true
					try {
						const submitData = {
							...this.form,
							outboundDate: this.formatDate(this.form.outboundDate),
							items: this.form.items.map(item => ({
								productId: item.productId,
								quantity: item.quantity,
								price: item.price,
								amount: item.amount
							}))
						}
						if (this.form.id) {
							await this.$API.wms.outbound.update.post(submitData)
						} else {
							await this.$API.wms.outbound.save.post(submitData)
						}
						this.dialogVisible = false
						this.$refs.table.refresh()
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败")
					} finally {
						this.isSaving = false
					}
				}
			})
		},
		selectionChange(selection) {
			this.selection = selection
		}
	}
}
</script>
