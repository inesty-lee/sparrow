<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'mes:workorder:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'mes:workorder:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.orderNo" placeholder="工单号" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.orderName" placeholder="工单名称" clearable style="width: 150px;"></el-input>
					<sc-select
						v-model="search.productId"
						:apiObj="$API.wms.product.list"
						placeholder="成品"
						clearable
						style="width: 180px;"
						:props="{ label: 'productName', value: 'id' }"
					/>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 120px;">
						<el-option label="待生产" :value="1"></el-option>
						<el-option label="生产中" :value="2"></el-option>
						<el-option label="已暂停" :value="3"></el-option>
						<el-option label="已完成" :value="4"></el-option>
						<el-option label="已取消" :value="5"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<el-row :gutter="15" style="margin-bottom: 15px;">
				<el-col :span="6">
					<el-card shadow="hover" body-style="padding: 15px;">
						<div class="stat-item">
							<div class="stat-label">工单总数</div>
							<div class="stat-value">{{ statistics.total || 0 }}</div>
						</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="hover" body-style="padding: 15px;">
						<div class="stat-item">
							<div class="stat-label">生产中</div>
							<div class="stat-value" style="color: #409EFF;">{{ statistics.producing || 0 }}</div>
						</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="hover" body-style="padding: 15px;">
						<div class="stat-item">
							<div class="stat-label">已完成</div>
							<div class="stat-value" style="color: #67C23A;">{{ statistics.completed || 0 }}</div>
						</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="hover" body-style="padding: 15px;">
						<div class="stat-item">
							<div class="stat-label">整体合格率</div>
							<div class="stat-value" style="color: #E6A23C;">{{ statistics.qualifyRate || '0%' }}</div>
						</div>
					</el-card>
				</el-col>
			</el-row>
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="工单号" prop="orderNo" width="140"></el-table-column>
				<el-table-column label="工单名称" prop="orderName" min-width="150"></el-table-column>
				<el-table-column label="成品名称" prop="productName" width="150"></el-table-column>
				<el-table-column label="规格" prop="productSpec" width="120"></el-table-column>
				<el-table-column label="计划数量" prop="planQuantity" width="100"></el-table-column>
				<el-table-column label="已完成数量" prop="completedQuantity" width="100"></el-table-column>
				<el-table-column label="合格数量" prop="qualifiedQuantity" width="100"></el-table-column>
				<el-table-column label="合格率" prop="qualifyRate" width="80">
					<template #default="scope">
						{{ scope.row.qualifyRate || '0%' }}
					</template>
				</el-table-column>
				<el-table-column label="计划开始" prop="planStartDate" width="120"></el-table-column>
				<el-table-column label="计划结束" prop="planEndDate" width="120"></el-table-column>
				<el-table-column label="优先级" prop="priority" width="90">
					<template #default="scope">
						<el-tag v-if="scope.row.priority === 1" type="info">普通</el-tag>
						<el-tag v-else-if="scope.row.priority === 2" type="warning">紧急</el-tag>
						<el-tag v-else-if="scope.row.priority === 3" type="danger">加急</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 1" type="info">待生产</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="primary">生产中</el-tag>
						<el-tag v-else-if="scope.row.status === 3" type="warning">已暂停</el-tag>
						<el-tag v-else-if="scope.row.status === 4" type="success">已完成</el-tag>
						<el-tag v-else-if="scope.row.status === 5" type="danger">已取消</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="300">
					<template #default="scope">
						<el-button v-auth="'mes:workorder:update'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button type="primary" size="small" link @click="view(scope.row)">查看</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'mes:workorder:start'" v-if="scope.row.status === 1" @click="startWorkOrder(scope.row)">开始</el-dropdown-item>
									<el-dropdown-item v-auth="'mes:workorder:pause'" v-if="scope.row.status === 2" @click="pauseWorkOrder(scope.row)">暂停</el-dropdown-item>
									<el-dropdown-item v-auth="'mes:workorder:complete'" v-if="scope.row.status === 2 || scope.row.status === 3" @click="completeWorkOrder(scope.row)">完成</el-dropdown-item>
									<el-dropdown-item v-auth="'mes:workorder:cancel'" v-if="scope.row.status !== 4 && scope.row.status !== 5" @click="cancelWorkOrder(scope.row)">取消</el-dropdown-item>
									<el-dropdown-item v-auth="'mes:workorder:record'" v-if="scope.row.status === 2" @click="record(scope.row)">报工</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>

	<el-dialog v-model="dialog.record" title="报工记录" width="600px" destroy-on-close>
		<el-form :model="recordForm" ref="recordFormRef" label-width="100px">
			<el-form-item label="工单号">
				<span>{{ recordForm.orderNo }}</span>
			</el-form-item>
			<el-form-item label="成品名称">
				<span>{{ recordForm.productName }}</span>
			</el-form-item>
			<el-form-item label="已完成数量">
				<span>{{ recordForm.completedQuantity || 0 }}</span>
			</el-form-item>
			<el-form-item label="本次合格数" prop="qualifiedQuantity" :rules="[{ required: true, message: '请输入合格数量', trigger: 'blur' }]">
				<el-input-number v-model="recordForm.qualifiedQuantity" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
			</el-form-item>
			<el-form-item label="本次不合格数" prop="unqualifiedQuantity">
				<el-input-number v-model="recordForm.unqualifiedQuantity" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
			</el-form-item>
			<el-form-item label="工位名称" prop="workStationName">
				<el-input v-model="recordForm.workStationName" placeholder="请输入工位名称" clearable></el-input>
			</el-form-item>
			<el-form-item label="备注" prop="remark">
				<el-input v-model="recordForm.remark" type="textarea" :rows="3" placeholder="请输入备注"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.record = false">取消</el-button>
			<el-button type="primary" @click="submitRecord">保存</el-button>
		</template>
	</el-dialog>

	<el-dialog v-model="dialog.view" title="工单详情" width="900px" destroy-on-close>
		<el-tabs v-if="detailData.id">
			<el-tab-pane label="基本信息">
				<el-descriptions :column="2" border>
					<el-descriptions-item label="工单号">{{ detailData.orderNo }}</el-descriptions-item>
					<el-descriptions-item label="工单名称">{{ detailData.orderName }}</el-descriptions-item>
					<el-descriptions-item label="成品名称">{{ detailData.productName }}</el-descriptions-item>
					<el-descriptions-item label="规格">{{ detailData.productSpec }}</el-descriptions-item>
					<el-descriptions-item label="BOM名称">{{ detailData.bomName }}</el-descriptions-item>
					<el-descriptions-item label="计划数量">{{ detailData.planQuantity }}</el-descriptions-item>
					<el-descriptions-item label="已完成数量">{{ detailData.completedQuantity }}</el-descriptions-item>
					<el-descriptions-item label="合格数量">{{ detailData.qualifiedQuantity }}</el-descriptions-item>
					<el-descriptions-item label="合格率">{{ detailData.qualifyRate }}</el-descriptions-item>
					<el-descriptions-item label="计划开始">{{ detailData.planStartDate }}</el-descriptions-item>
					<el-descriptions-item label="计划结束">{{ detailData.planEndDate }}</el-descriptions-item>
					<el-descriptions-item label="工位名称">{{ detailData.workStationName || '-' }}</el-descriptions-item>
					<el-descriptions-item label="优先级">
						<el-tag v-if="detailData.priority === 1" type="info">普通</el-tag>
						<el-tag v-else-if="detailData.priority === 2" type="warning">紧急</el-tag>
						<el-tag v-else-if="detailData.priority === 3" type="danger">加急</el-tag>
					</el-descriptions-item>
					<el-descriptions-item label="状态">
						<el-tag v-if="detailData.status === 1" type="info">待生产</el-tag>
						<el-tag v-else-if="detailData.status === 2" type="primary">生产中</el-tag>
						<el-tag v-else-if="detailData.status === 3" type="warning">已暂停</el-tag>
						<el-tag v-else-if="detailData.status === 4" type="success">已完成</el-tag>
						<el-tag v-else-if="detailData.status === 5" type="danger">已取消</el-tag>
					</el-descriptions-item>
					<el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
				</el-descriptions>
			</el-tab-pane>
			<el-tab-pane label="报工记录">
				<el-table :data="recordList" border size="small">
					<el-table-column prop="workStationName" label="工位" width="120"></el-table-column>
					<el-table-column prop="qualifiedQuantity" label="合格数量" width="100"></el-table-column>
					<el-table-column prop="unqualifiedQuantity" label="不合格数量" width="100"></el-table-column>
					<el-table-column prop="operatorName" label="操作人" width="100"></el-table-column>
					<el-table-column prop="remark" label="备注"></el-table-column>
					<el-table-column prop="createTime" label="报工时间" width="160"></el-table-column>
				</el-table>
				<div v-if="recordList.length === 0" style="text-align: center; padding: 30px; color: #999;">暂无报工记录</div>
			</el-tab-pane>
		</el-tabs>
	</el-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'mes_workorder_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false,
				record: false,
				view: false
			},
			apiObj: this.$API.mes.workOrder.page,
			selection: [],
			search: {
				orderNo: null,
				orderName: null,
				productId: null,
				status: null
			},
			statistics: {
				total: 0,
				producing: 0,
				completed: 0,
				qualifyRate: '0%'
			},
			detailData: {},
			recordList: [],
			recordForm: {
				workOrderId: null,
				orderNo: '',
				productName: '',
				completedQuantity: 0,
				qualifiedQuantity: 0,
				unqualifiedQuantity: 0,
				workStationName: '',
				remark: ''
			}
		}
	},
	watch: {
		'dialog.view'(val) {
			if (!val) {
				this.detailData = {}
				this.recordList = []
			}
		}
	},
	async mounted() {
		await this.loadStatistics()
	},
	methods: {
		async loadStatistics() {
			try {
				const res = await this.$API.mes.workOrder.statistics.get()
				if (res.data) {
					this.statistics = res.data
				}
			} catch (e) {
				console.error('加载统计信息失败', e)
			}
		},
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
		view(row){
			this.loadDetail(row.id)
		},
		async loadDetail(id) {
			const res = await this.$API.mes.workOrder.detail.get(id)
			this.detailData = res.data || {}
			this.dialog.view = true
			this.loadRecordList(id)
		},
		async loadRecordList(workOrderId) {
			try {
				const res = await this.$API.mes.workOrder.recordList.get(workOrderId)
				this.recordList = res.data || []
			} catch (e) {
				this.recordList = []
			}
		},
		async del(row){
			await this.$API.mes.workOrder.delete.post(row.id);
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.mes.workOrder.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.loadStatistics()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async startWorkOrder(row) {
			await this.$confirm('确定开始该工单吗？', '提示', { type: 'warning' })
			await this.$API.mes.workOrder.start.post(row.id)
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("工单已开始")
		},
		async pauseWorkOrder(row) {
			await this.$confirm('确定暂停该工单吗？', '提示', { type: 'warning' })
			await this.$API.mes.workOrder.pause.post(row.id)
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("工单已暂停")
		},
		async completeWorkOrder(row) {
			await this.$confirm('确定完成该工单吗？', '提示', { type: 'warning' })
			await this.$API.mes.workOrder.complete.post(row.id)
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("工单已完成")
		},
		async cancelWorkOrder(row) {
			await this.$confirm('确定取消该工单吗？', '提示', { type: 'warning' })
			await this.$API.mes.workOrder.cancel.post(row.id)
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("工单已取消")
		},
		record(row) {
			this.recordForm = {
				workOrderId: row.id,
				orderNo: row.orderNo,
				productName: row.productName,
				completedQuantity: row.completedQuantity || 0,
				qualifiedQuantity: 0,
				unqualifiedQuantity: 0,
				workStationName: '',
				remark: ''
			}
			this.dialog.record = true
		},
		async submitRecord() {
			await this.$API.mes.workOrder.record.post(this.recordForm)
			this.dialog.record = false
			this.$refs.table.refresh()
			this.loadStatistics()
			this.$message.success("报工成功")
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
.stat-item {
	text-align: center;
}
.stat-label {
	font-size: 14px;
	color: #999;
	margin-bottom: 8px;
}
.stat-value {
	font-size: 24px;
	font-weight: bold;
	color: #333;
}
</style>
