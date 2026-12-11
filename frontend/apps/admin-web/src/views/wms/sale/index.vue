<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:sale:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:sale:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.orderNo" placeholder="销售单号" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.customerName" placeholder="客户名称" clearable style="width: 150px;"></el-input>
					<el-date-picker v-model="search.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 240px;"></el-date-picker>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="销售单号" prop="orderNo" width="150"></el-table-column>
				<el-table-column label="客户名称" prop="customerName" min-width="150"></el-table-column>
				<el-table-column label="客户电话" prop="customerPhone" width="120"></el-table-column>
				<el-table-column label="仓库名称" prop="warehouseName" width="120"></el-table-column>
				<el-table-column label="销售日期" prop="orderDate" width="120"></el-table-column>
				<el-table-column label="总金额" prop="totalAmount" width="120">
					<template #default="scope">
						<span>¥{{ scope.row.totalAmount || 0 }}</span>
					</template>
				</el-table-column>
				<el-table-column label="优惠金额" prop="discountAmount" width="100">
					<template #default="scope">
						<span>¥{{ scope.row.discountAmount || 0 }}</span>
					</template>
				</el-table-column>
				<el-table-column label="已收款" prop="paidAmount" width="100">
					<template #default="scope">
						<span>¥{{ scope.row.paidAmount || 0 }}</span>
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="warning">待审核</el-tag>
						<el-tag v-else-if="scope.row.status === 1" type="success">已审核</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="primary">已出库</el-tag>
						<el-tag v-else-if="scope.row.status === 3" type="danger">已取消</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button type="primary" size="small" link @click="view(scope.row)">查看</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'wms:sale:approve'" @click="approve(scope.row)" v-if="scope.row.status === 0">审核</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:sale:ship'" @click="ship(scope.row)" v-if="scope.row.status === 1">出库</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:sale:approve'" @click="cancel(scope.row)" v-if="scope.row.status !== 3">取消</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:sale:delete'" @click="del(scope.row)">删除</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>

	<el-dialog v-model="dialog.view" title="销售单详情" width="900px" destroy-on-close>
		<el-descriptions :column="2" border v-if="detailData.id">
			<el-descriptions-item label="销售单号">{{ detailData.orderNo }}</el-descriptions-item>
			<el-descriptions-item label="状态">
				<el-tag v-if="detailData.status === 0" type="warning">待审核</el-tag>
				<el-tag v-else-if="detailData.status === 1" type="success">已审核</el-tag>
				<el-tag v-else-if="detailData.status === 2" type="primary">已出库</el-tag>
				<el-tag v-else-if="detailData.status === 3" type="danger">已取消</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="客户名称">{{ detailData.customerName }}</el-descriptions-item>
			<el-descriptions-item label="客户电话">{{ detailData.customerPhone }}</el-descriptions-item>
			<el-descriptions-item label="客户地址" :span="2">{{ detailData.customerAddress }}</el-descriptions-item>
			<el-descriptions-item label="仓库名称">{{ detailData.warehouseName }}</el-descriptions-item>
			<el-descriptions-item label="销售日期">{{ detailData.orderDate }}</el-descriptions-item>
			<el-descriptions-item label="总金额">¥{{ detailData.totalAmount || 0 }}</el-descriptions-item>
			<el-descriptions-item label="优惠金额">¥{{ detailData.discountAmount || 0 }}</el-descriptions-item>
			<el-descriptions-item label="已收款">¥{{ detailData.paidAmount || 0 }}</el-descriptions-item>
			<el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
		</el-descriptions>
		<el-divider>销售明细</el-divider>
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
	</el-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'wms_sale_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false,
				view: false
			},
			apiObj: this.$API.wms.sale.page,
			selection: [],
			search: {
				orderNo: null,
				customerName: null,
				dateRange: null
			},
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
		view(row){
			this.detailData = row
			this.dialog.view = true
			this.loadDetail(row.id)
		},
		async loadDetail(id){
			const res = await this.$API.wms.sale.detail.get(id)
			this.detailItems = res.data.items || []
		},
		async del(row){
			await this.$API.wms.sale.delete.post(row.id);
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.sale.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async approve(row){
			await this.$confirm('确定审核该销售单吗？', '提示', { type: 'warning' })
			await this.$API.wms.sale.approve.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("审核成功")
		},
		async ship(row){
			await this.$confirm('确定出库该销售单吗？', '提示', { type: 'warning' })
			await this.$API.wms.sale.ship.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("出库成功")
		},
		async cancel(row){
			await this.$confirm('确定取消该销售单吗？', '提示', { type: 'warning' })
			await this.$API.wms.sale.cancel.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("取消成功")
		},
		selectionChange(selection){
			this.selection = selection;
		},
		upsearch(){
			const searchData = { ...this.search }
			if (searchData.dateRange && searchData.dateRange.length === 2) {
				searchData.startDate = searchData.dateRange[0]
				searchData.endDate = searchData.dateRange[1]
			}
			delete searchData.dateRange
			this.$refs.table.upData(searchData)
		},
		handleSuccess(){
			this.$refs.table.refresh()
		}
	}
}
</script>
