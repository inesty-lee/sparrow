<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:check:add'" type="primary" icon="el-icon-plus" @click="add">新增盘点</el-button>
			</div>
			<div class="right-panel">
				<el-input v-model="searchNo" placeholder="盘点单号" clearable style="width: 150px;"></el-input>
				<el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
					<el-option label="进行中" :value="0"></el-option>
					<el-option label="已完成" :value="1"></el-option>
				</el-select>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="盘点单号" prop="checkNo" width="150"></el-table-column>
				<el-table-column label="盘点仓库" prop="warehouseId" width="120">
					<template #default="scope">
						{{ getWarehouseName(scope.row.warehouseId) }}
					</template>
				</el-table-column>
				<el-table-column label="盘点日期" prop="checkDate" width="120"></el-table-column>
				<el-table-column label="状态" prop="status" width="100">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'warning'" size="small">
							{{ scope.row.status === 1 ? '已完成' : '进行中' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button type="primary" size="small" link @click="view(scope.row)">查看</el-button>
						<el-button v-auth="'wms:check:add'" v-if="scope.row.status === 0" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:check:complete'" v-if="scope.row.status === 0" type="success" size="small" link @click="complete(scope.row)">完成盘点</el-button>
						<el-button v-auth="'wms:check:delete'" v-if="scope.row.status === 0" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="盘点仓库" prop="warehouseId">
						<el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%;" :disabled="isView">
							<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="盘点日期" prop="checkDate">
						<el-date-picker v-model="form.checkDate" type="date" placeholder="选择日期" style="width: 100%;" :disabled="isView"></el-date-picker>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="商品明细">
				<el-button v-if="!isView" type="primary" size="small" @click="addProduct" style="margin-bottom: 10px;">添加商品</el-button>
				<el-table :data="form.items" border size="small">
					<el-table-column label="商品" min-width="200">
						<template #default="scope">
							<el-select v-if="!isView" v-model="scope.row.productId" placeholder="选择商品" style="width: 100%;">
								<el-option v-for="item in productList" :key="item.id" :label="item.name" :value="item.id"></el-option>
							</el-select>
							<span v-else>{{ getProductName(scope.row.productId) }}</span>
						</template>
					</el-table-column>
					<el-table-column label="系统库存" width="100">
						<template #default="scope">
							{{ scope.row.systemQuantity || 0 }}
						</template>
					</el-table-column>
					<el-table-column label="实际库存" width="120">
						<template #default="scope">
							<el-input-number v-if="!isView" v-model="scope.row.actualQuantity" :min="0" size="small" style="width: 100%;"></el-input-number>
							<span v-else>{{ scope.row.actualQuantity }}</span>
						</template>
					</el-table-column>
					<el-table-column label="差异" width="100">
						<template #default="scope">
							{{ (scope.row.actualQuantity || 0) - (scope.row.systemQuantity || 0) }}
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
</template>

<script>
export default {
	name: 'wms_check_index',
	data() {
		return {
			apiObj: this.$API.wms.check.page,
			dialogVisible: false,
			dialogTitle: '新增盘点单',
			isSaving: false,
			isView: false,
			searchNo: '',
			searchStatus: null,
			warehouseList: [],
			productList: [],
			form: {
				id: null,
				warehouseId: null,
				checkDate: new Date(),
				remark: '',
				items: []
			},
			rules: {
				warehouseId: [{required: true, message: '请选择仓库', trigger: 'change'}],
				checkDate: [{required: true, message: '请选择盘点日期', trigger: 'change'}]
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
		search(){
			this.$refs.table.reload({
				checkNo: this.searchNo,
				status: this.searchStatus
			})
		},
		add(){
			this.form = {
				id: null,
				warehouseId: null,
				checkDate: new Date(),
				remark: '',
				items: []
			}
			this.isView = false
			this.dialogTitle = '新增盘点单'
			this.dialogVisible = true
		},
		edit(row){
			this.loadDetail(row.id, false)
		},
		view(row){
			this.loadDetail(row.id, true)
		},
		async loadDetail(id, isView) {
			const res = await this.$API.wms.check.detail.get(id)
			this.form = {
				id: res.data.id,
				warehouseId: res.data.warehouseId,
				checkDate: res.data.checkDate,
				remark: res.data.remark,
				items: res.data.details || []
			}
			this.isView = isView
			this.dialogTitle = isView ? '查看盘点单' : '编辑盘点单'
			this.dialogVisible = true
		},
		addProduct() {
			this.form.items.push({
				productId: null,
				systemQuantity: 0,
				actualQuantity: 0
			})
		},
		removeProduct(index) {
			this.form.items.splice(index, 1)
		},
		async complete(row) {
			await this.$confirm('确定完成盘点吗？完成后将自动调整库存。', '提示', { type: 'warning' })
			await this.$API.wms.check.complete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("盘点完成")
		},
		async del(row) {
			await this.$confirm(`确定删除盘点单"${row.checkNo}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.check.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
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
						await this.$API.wms.check.save.post(this.form)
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
