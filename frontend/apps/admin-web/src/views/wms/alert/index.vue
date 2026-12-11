<template>
	<el-container>
		<el-header>
			<div class="right-panel">
				<el-select v-model="searchWarehouseId" placeholder="仓库" clearable style="width: 150px;">
					<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
				<el-select v-model="searchAlertType" placeholder="预警类型" clearable style="width: 120px;">
					<el-option label="库存不足" :value="1"></el-option>
					<el-option label="库存过剩" :value="2"></el-option>
				</el-select>
				<el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
					<el-option label="待处理" :value="0"></el-option>
					<el-option label="已处理" :value="1"></el-option>
				</el-select>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="商品" prop="productId" min-width="150">
					<template #default="scope">
						{{ getProductName(scope.row.productId) }}
					</template>
				</el-table-column>
				<el-table-column label="仓库" prop="warehouseId" width="120">
					<template #default="scope">
						{{ getWarehouseName(scope.row.warehouseId) }}
					</template>
				</el-table-column>
				<el-table-column label="当前库存" prop="currentStock" width="100"></el-table-column>
				<el-table-column label="最小库存" prop="minStock" width="100"></el-table-column>
				<el-table-column label="最大库存" prop="maxStock" width="100"></el-table-column>
				<el-table-column label="预警类型" prop="alertType" width="100">
					<template #default="scope">
						<el-tag :type="scope.row.alertType === 1 ? 'danger' : 'warning'" size="small">
							{{ scope.row.alertType === 1 ? '库存不足' : '库存过剩' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="预警级别" prop="alertLevel" width="100">
					<template #default="scope">
						<el-tag :type="getAlertLevelType(scope.row.alertLevel)" size="small">
							{{ getAlertLevelText(scope.row.alertLevel) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
							{{ scope.row.status === 1 ? '已处理' : '待处理' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="100">
					<template #default="scope">
						<el-button v-auth="'wms:alert:handle'" v-if="scope.row.status === 0" type="primary" size="small" link @click="handle(scope.row)">处理</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
</template>

<script>
export default {
	name: 'wms_alert_index',
	data() {
		return {
			apiObj: this.$API.wms.alert.page,
			searchWarehouseId: null,
			searchAlertType: null,
			searchStatus: null,
			warehouseList: [],
			productList: []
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
		getAlertLevelType(level) {
			const types = {1: 'danger', 2: 'warning', 3: 'info'}
			return types[level] || 'info'
		},
		getAlertLevelText(level) {
			const texts = {1: '紧急', 2: '警告', 3: '提示'}
			return texts[level] || '未知'
		},
		search(){
			this.$refs.table.reload({
				warehouseId: this.searchWarehouseId,
				alertType: this.searchAlertType,
				status: this.searchStatus
			})
		},
		async handle(row) {
			await this.$confirm('确定标记为已处理吗？', '提示', { type: 'warning' })
			await this.$API.wms.alert.handle.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("处理成功")
		},
		selectionChange(selection) {
			this.selection = selection
		}
	}
}
</script>
