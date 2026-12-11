<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:inbound:add'" type="primary" icon="el-icon-plus" @click="add">新增入库</el-button>
			</div>
			<div class="right-panel">
				<el-select v-model="searchWarehouseId" placeholder="仓库" clearable style="width: 150px;">
					<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
				<el-select v-model="searchType" placeholder="入库类型" clearable style="width: 120px;">
					<el-option label="采购入库" :value="1"></el-option>
					<el-option label="生产入库" :value="2"></el-option>
					<el-option label="退货入库" :value="3"></el-option>
					<el-option label="调拨入库" :value="4"></el-option>
					<el-option label="盘盈入库" :value="5"></el-option>
					<el-option label="赠品入库" :value="6"></el-option>
					<el-option label="其他入库" :value="7"></el-option>
				</el-select>
				<el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
					<el-option label="草稿" :value="0"></el-option>
					<el-option label="待审批" :value="1"></el-option>
					<el-option label="已入库" :value="2"></el-option>
				</el-select>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="入库单号" prop="orderNo" width="150"></el-table-column>
				<el-table-column label="仓库" prop="warehouseId" width="120">
					<template #default="scope">
						{{ getWarehouseName(scope.row.warehouseId) }}
					</template>
				</el-table-column>
				<el-table-column label="入库类型" prop="inboundType" width="100">
					<template #default="scope">
						{{ getInboundTypeName(scope.row.inboundType) }}
					</template>
				</el-table-column>
				<el-table-column label="入库日期" prop="inboundDate" width="120"></el-table-column>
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
						<el-button v-auth="'wms:inbound:edit'" v-if="scope.row.status === 0" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:inbound:approve'" v-if="scope.row.status === 0" type="success" size="small" link @click="submitOrder(scope.row)">提交</el-button>
						<el-button v-auth="'wms:inbound:approve'" v-if="scope.row.status === 1" type="success" size="small" link @click="approve(scope.row)">审批</el-button>
						<el-button v-auth="'wms:inbound:delete'" v-if="scope.row.status === 0" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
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
						<el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%;" :disabled="isView">
							<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="入库类型" prop="inboundType">
						<el-select v-model="form.inboundType" placeholder="请选择类型" style="width: 100%;" :disabled="isView">
							<el-option label="采购入库" :value="1"></el-option>
							<el-option label="生产入库" :value="2"></el-option>
							<el-option label="退货入库" :value="3"></el-option>
							<el-option label="调拨入库" :value="4"></el-option>
							<el-option label="盘盈入库" :value="5"></el-option>
							<el-option label="赠品入库" :value="6"></el-option>
							<el-option label="其他入库" :value="7"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="入库日期" prop="inboundDate">
				<el-date-picker v-model="form.inboundDate" type="date" placeholder="选择日期" style="width: 100%;" :disabled="isView"></el-date-picker>
			</el-form-item>
			<el-form-item label="商品明细">
				<el-button v-if="!isView" type="primary" size="small" @click="openProductSelect" style="margin-bottom: 10px;">添加商品</el-button>
				<el-table :data="form.items" border size="small">
					<el-table-column label="商品名称" prop="productName" min-width="150"></el-table-column>
					<el-table-column label="商品编码" prop="productCode" width="100"></el-table-column>
					<el-table-column label="数量" width="130">
						<template #default="scope">
							<el-input-number v-if="!isView" v-model="scope.row.quantity" :min="1" size="small" style="width: 100%;" @change="calcAmount(scope.row)"></el-input-number>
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
			<el-input v-model="productSearch" placeholder="搜索商品名称/编码" clearable style="width: 200px;" @keyup.enter="loadProducts"></el-input>
			<el-button type="primary" icon="el-icon-search" @click="loadProducts" style="margin-left: 10px;">搜索</el-button>
		</div>
		<el-table ref="productTable" :data="productList" border size="small" max-height="400" @selection-change="productSelectionChange">
			<el-table-column type="selection" width="50"></el-table-column>
			<el-table-column prop="name" label="商品名称" min-width="150"></el-table-column>
			<el-table-column prop="code" label="商品编码" width="100"></el-table-column>
			<el-table-column prop="spec" label="规格" width="80"></el-table-column>
			<el-table-column prop="unitName" label="单位" width="60"></el-table-column>
			<el-table-column prop="categoryName" label="分类" width="80"></el-table-column>
		</el-table>
		<template #footer>
			<el-button @click="productSelectVisible = false">取 消</el-button>
			<el-button type="primary" @click="confirmProductSelect">确 定</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'wms_inbound_index',
	data() {
		return {
			apiObj: this.$API.wms.inbound.page,
			dialogVisible: false,
			dialogTitle: '新增入库单',
			isSaving: false,
			isView: false,
			searchWarehouseId: null,
			searchType: null,
			searchStatus: null,
			warehouseList: [],
			productList: [],
			productSelectVisible: false,
			productSearch: '',
			productSelection: [],
			form: {
				id: null,
				warehouseId: null,
				inboundType: 7,
				inboundDate: new Date(),
				remark: '',
				items: []
			},
			rules: {
				warehouseId: [{required: true, message: '请选择仓库', trigger: 'change'}],
				inboundType: [{required: true, message: '请选择入库类型', trigger: 'change'}],
				inboundDate: [{required: true, message: '请选择入库日期', trigger: 'change'}]
			}
		}
	},
	mounted() {
		this.loadWarehouseList()
		this.loadProducts()
	},
	methods: {
		async loadWarehouseList() {
			const res = await this.$API.wms.warehouse.list.get()
			this.warehouseList = res.data || []
		},
		async loadProducts() {
			const res = await this.$API.wms.product.list.get({ keyword: this.productSearch || null })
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
		getInboundTypeName(type) {
			const types = {
				1: '采购入库', 
				2: '生产入库', 
				3: '退货入库', 
				4: '调拨入库', 
				5: '盘盈入库', 
				6: '赠品入库', 
				7: '其他入库'
			}
			return types[type] || '未知'
		},
		getStatusType(status) {
			const types = {0: 'info', 1: 'warning', 2: 'success', 3: 'danger'}
			return types[status] || 'info'
		},
		getStatusText(status) {
			const texts = {0: '草稿', 1: '待审批', 2: '已入库', 3: '已取消'}
			return texts[status] || '未知'
		},
		search(){
			this.$refs.table.reload({
				warehouseId: this.searchWarehouseId,
				inboundType: this.searchType,
				status: this.searchStatus
			})
		},
		add(){
			this.form = {
				id: null,
				warehouseId: null,
				inboundType: 7,
				inboundDate: new Date(),
				remark: '',
				items: []
			}
			this.isView = false
			this.dialogTitle = '新增入库单'
			this.dialogVisible = true
		},
		edit(row){
			this.loadDetail(row.id, false)
		},
		view(row){
			this.loadDetail(row.id, true)
		},
		async loadDetail(id, isView) {
			const res = await this.$API.wms.inbound.detail.get(id)
			const data = res.data || {}
			this.form = {
				id: data.id,
				warehouseId: data.warehouseId,
				inboundType: data.inboundType,
				inboundDate: data.inboundDate,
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
						amount: d.amount
					})
				}
			}
			this.isView = isView
			this.dialogTitle = isView ? '查看出库单' : '编辑入库单'
			this.dialogVisible = true
		},
		openProductSelect() {
			this.productSearch = ''
			this.loadProducts()
			this.productSelectVisible = true
		},
		productSelectionChange(selection) {
			this.productSelection = selection
		},
		confirmProductSelect() {
			for (const product of this.productSelection) {
				const exists = this.form.items.some(item => item.productId === product.id)
				if (!exists) {
					this.form.items.push({
						productId: product.id,
						productName: product.name,
						productCode: product.code,
						quantity: 1,
						price: product.costPrice || 0,
						amount: product.costPrice || 0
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
			await this.$confirm('确定提交该入库单吗？', '提示', { type: 'warning' })
			await this.$API.wms.inbound.submit.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("提交成功")
		},
		async approve(row) {
			await this.$confirm('确定审批通过该入库单吗？审批后将增加库存。', '提示', { type: 'warning' })
			await this.$API.wms.inbound.approve.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("审批成功")
		},
		async del(row) {
			await this.$confirm(`确定删除入库单"${row.orderNo}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.inbound.delete.post(row.id)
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
					this.isSaving = true
					try {
						const submitData = {
							...this.form,
							inboundDate: this.formatDate(this.form.inboundDate),
							items: this.form.items.map(item => ({
								productId: item.productId,
								quantity: item.quantity,
								price: item.price,
								amount: item.amount
							}))
						}
						if (this.form.id) {
							await this.$API.wms.inbound.update.post(submitData)
						} else {
							await this.$API.wms.inbound.save.post(submitData)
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
