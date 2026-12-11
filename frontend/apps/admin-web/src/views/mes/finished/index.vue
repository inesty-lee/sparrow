<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'mes:finished:save'" type="primary" icon="el-icon-plus" @click="add">新增入库</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.recordNo" placeholder="入库记录号" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.workOrderNo" placeholder="工单号" clearable style="width: 150px;"></el-input>
					<sc-select
						v-model="search.productId"
						:apiObj="$API.wms.product.list"
						placeholder="成品"
						clearable
						style="width: 180px;"
						:props="{ value: 'id', label: 'productName' }"
					/>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 100px;">
						<el-option label="待确认" :value="1"></el-option>
						<el-option label="已确认" :value="2"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<el-row :gutter="15" style="margin-bottom: 15px;">
				<el-col :span="6">
					<el-card shadow="never" class="stat-card">
						<div class="stat-value">{{ statistics.totalCount || 0 }}</div>
						<div class="stat-label">入库记录总数</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="never" class="stat-card">
						<div class="stat-value">{{ statistics.pendingCount || 0 }}</div>
						<div class="stat-label">待确认</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="never" class="stat-card">
						<div class="stat-value">{{ statistics.confirmedCount || 0 }}</div>
						<div class="stat-label">已确认</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="never" class="stat-card">
						<div class="stat-value">{{ statistics.totalQuantity || 0 }}</div>
						<div class="stat-label">入库总量</div>
					</el-card>
				</el-col>
			</el-row>
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="入库记录号" prop="recordNo" width="150"></el-table-column>
				<el-table-column label="工单号" prop="workOrderNo" width="150"></el-table-column>
				<el-table-column label="成品名称" prop="productName" min-width="150"></el-table-column>
				<el-table-column label="规格" prop="productSpec" width="120"></el-table-column>
				<el-table-column label="单位" prop="unit" width="60"></el-table-column>
				<el-table-column label="仓库名称" prop="warehouseName" width="120"></el-table-column>
				<el-table-column label="入库数量" prop="quantity" width="100"></el-table-column>
				<el-table-column label="合格数量" prop="qualifiedQuantity" width="100"></el-table-column>
				<el-table-column label="不合格数量" prop="rejectQuantity" width="100"></el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 1" type="warning">待确认</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="success">已确认</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作人" prop="handlerName" width="100"></el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button type="primary" size="small" link @click="viewDetail(scope.row)">详情</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'mes:finished:save'" @click="confirm(scope.row)" v-if="scope.row.status === 1">确认入库</el-dropdown-item>
									<el-dropdown-item v-auth="'mes:finished:delete'" @click="del(scope.row)" v-if="scope.row.status === 1">删除</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>

	<el-dialog v-model="dialog.detail" title="入库详情" width="800px" destroy-on-close>
		<el-descriptions v-if="detailData.id" :column="2" border>
			<el-descriptions-item label="入库记录号">{{ detailData.recordNo }}</el-descriptions-item>
			<el-descriptions-item label="工单号">{{ detailData.workOrderNo }}</el-descriptions-item>
			<el-descriptions-item label="成品名称">{{ detailData.productName }}</el-descriptions-item>
			<el-descriptions-item label="规格">{{ detailData.productSpec || '-' }}</el-descriptions-item>
			<el-descriptions-item label="单位">{{ detailData.unit }}</el-descriptions-item>
			<el-descriptions-item label="仓库名称">{{ detailData.warehouseName }}</el-descriptions-item>
			<el-descriptions-item label="入库数量">{{ detailData.quantity }}</el-descriptions-item>
			<el-descriptions-item label="合格数量">{{ detailData.qualifiedQuantity }}</el-descriptions-item>
			<el-descriptions-item label="不合格数量">{{ detailData.rejectQuantity }}</el-descriptions-item>
			<el-descriptions-item label="状态">
				<el-tag v-if="detailData.status === 1" type="warning">待确认</el-tag>
				<el-tag v-else-if="detailData.status === 2" type="success">已确认</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="操作人">{{ detailData.handlerName || '-' }}</el-descriptions-item>
			<el-descriptions-item label="创建时间">{{ detailData.createTime }}</el-descriptions-item>
			<el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
		</el-descriptions>
	</el-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'mes_finished_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false,
				detail: false
			},
			apiObj: this.$API.mes.finished.page,
			selection: [],
			search: {
				recordNo: null,
				workOrderNo: null,
				productId: null,
				status: null
			},
			detailData: {},
			statistics: {
				totalCount: 0,
				pendingCount: 0,
				confirmedCount: 0,
				totalQuantity: 0
			}
		}
	},
	mounted() {
		this.loadStatistics()
	},
	methods: {
		add(){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		async viewDetail(row){
			const res = await this.$API.mes.finished.detail.get(row.id)
			this.detailData = res.data || row
			this.dialog.detail = true
		},
		async del(row){
			await this.$confirm('确定删除该入库记录吗？', '提示', { type: 'warning' })
			await this.$API.mes.finished.delete.post(row.id)
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("删除成功")
		},
		async confirm(row){
			await this.$confirm('确定确认该入库记录吗？', '提示', { type: 'warning' })
			await this.$API.mes.finished.confirm.post(row.id)
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("确认成功")
		},
		async loadStatistics(){
			try {
				const res = await this.$API.mes.finished.statistics.get()
				this.statistics = res.data || {}
			} catch (e) {
				console.error('加载统计失败', e)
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
			this.loadStatistics()
		}
	}
}
</script>

<style scoped>
.stat-card {
	text-align: center;
}
.stat-value {
	font-size: 28px;
	font-weight: bold;
	color: #409eff;
	margin-bottom: 5px;
}
.stat-label {
	font-size: 14px;
	color: #909399;
}
</style>
