<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:purchase:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:purchase:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.orderNo" placeholder="采购单号" clearable style="width: 150px;"></el-input>
					<sc-select
						v-model="search.supplierId"
						:apiObj="$API.wms.supplier.list"
						placeholder="供应商"
						clearable
						style="width: 180px;"
					/>
					<el-date-picker
						v-model="dateRange"
						type="daterange"
						range-separator="至"
						start-placeholder="开始日期"
						end-placeholder="结束日期"
						value-format="YYYY-MM-DD"
						clearable
						style="width: 240px;"
						@change="handleDateChange"
					/>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="采购单号" prop="orderNo" width="150"></el-table-column>
				<el-table-column label="供应商名称" prop="supplierName" width="150"></el-table-column>
				<el-table-column label="仓库名称" prop="warehouseName" width="120"></el-table-column>
				<el-table-column label="采购日期" prop="orderDate" width="120"></el-table-column>
				<el-table-column label="总金额" prop="totalAmount" width="120">
					<template #default="scope">
						<span>¥{{ scope.row.totalAmount }}</span>
					</template>
				</el-table-column>
				<el-table-column label="优惠金额" prop="discountAmount" width="100">
					<template #default="scope">
						<span>¥{{ scope.row.discountAmount }}</span>
					</template>
				</el-table-column>
				<el-table-column label="已付款" prop="paidAmount" width="100">
					<template #default="scope">
						<span>¥{{ scope.row.paidAmount }}</span>
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="info">待审核</el-tag>
						<el-tag v-else-if="scope.row.status === 1" type="warning">已审核</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="success">已入库</el-tag>
						<el-tag v-else-if="scope.row.status === 3" type="danger">已取消</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button v-auth="'wms:purchase:edit'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button type="primary" size="small" link @click="viewDetail(scope.row)">查看</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'wms:purchase:approve'" @click="approve(scope.row)" v-if="scope.row.status === 0">审核</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:purchase:receive'" @click="receive(scope.row)" v-if="scope.row.status === 1">入库</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:purchase:approve'" @click="cancel(scope.row)" v-if="scope.row.status !== 3">取消</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>

	<el-dialog v-model="dialog.detail" title="采购单详情" width="900px" destroy-on-close>
		<el-descriptions v-if="detailData.id" :column="2" border>
			<el-descriptions-item label="采购单号">{{ detailData.orderNo }}</el-descriptions-item>
			<el-descriptions-item label="供应商名称">{{ detailData.supplierName }}</el-descriptions-item>
			<el-descriptions-item label="仓库名称">{{ detailData.warehouseName }}</el-descriptions-item>
			<el-descriptions-item label="采购日期">{{ detailData.orderDate }}</el-descriptions-item>
			<el-descriptions-item label="总金额">¥{{ detailData.totalAmount }}</el-descriptions-item>
			<el-descriptions-item label="优惠金额">¥{{ detailData.discountAmount }}</el-descriptions-item>
			<el-descriptions-item label="已付款">¥{{ detailData.paidAmount }}</el-descriptions-item>
			<el-descriptions-item label="状态">
				<el-tag v-if="detailData.status === 0" type="info">待审核</el-tag>
				<el-tag v-else-if="detailData.status === 1" type="warning">已审核</el-tag>
				<el-tag v-else-if="detailData.status === 2" type="success">已入库</el-tag>
				<el-tag v-else-if="detailData.status === 3" type="danger">已取消</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
			<el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
		</el-descriptions>
		<div v-if="detailData.id" style="margin-top: 20px;">
			<h4>采购明细</h4>
			<el-table :data="detailItems" border size="small">
				<el-table-column prop="productName" label="商品名称" min-width="150"></el-table-column>
				<el-table-column prop="unit" label="单位" width="80"></el-table-column>
				<el-table-column prop="warehouseName" label="仓库" width="120"></el-table-column>
				<el-table-column prop="quantity" label="数量" width="80"></el-table-column>
				<el-table-column prop="price" label="单价" width="100">
					<template #default="scope">
						<span>¥{{ scope.row.price }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="subtotal" label="小计" width="100">
					<template #default="scope">
						<span>¥{{ scope.row.subtotal }}</span>
					</template>
				</el-table-column>
			</el-table>
		</div>
	</el-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'wms_purchase_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false,
				detail: false
			},
			apiObj: this.$API.wms.purchase.page,
			selection: [],
			search: {
				orderNo: null,
				supplierId: null,
				orderDateStart: null,
				orderDateEnd: null
			},
			dateRange: null,
			detailData: {},
			detailItems: []
		}
	},
	methods: {
		add(){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		edit(row){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row.id)
			})
		},
		async viewDetail(row){
			this.detailData = row
			this.dialog.detail = true
			this.loadDetailItems(row.id)
		},
		async loadDetailItems(id){
			const res = await this.$API.wms.purchase.detail.get(id)
			this.detailData = res.data
			this.detailItems = res.data.items || []
		},
		async del(row){
			await this.$API.wms.purchase.delete.post(row.id);
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.purchase.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async approve(row){
			await this.$confirm('确定审核该采购单吗？', '提示', { type: 'warning' })
			await this.$API.wms.purchase.approve.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("审核成功")
		},
		async receive(row){
			await this.$confirm('确定入库该采购单吗？', '提示', { type: 'warning' })
			await this.$API.wms.purchase.receive.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("入库成功")
		},
		async cancel(row){
			await this.$confirm('确定取消该采购单吗？', '提示', { type: 'warning' })
			await this.$API.wms.purchase.cancel.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("取消成功")
		},
		handleDateChange(val){
			if (val) {
				this.search.orderDateStart = val[0]
				this.search.orderDateEnd = val[1]
			} else {
				this.search.orderDateStart = null
				this.search.orderDateEnd = null
			}
		},
		selectionChange(selection){
			this.selection = selection;
		},
		upsearch(){
			this.$refs.table.upData(this.search)
		},
		handleSuccess(){
			this.$refs.table.refresh()
		}
	}
}
</script>

<style scoped>
</style>
