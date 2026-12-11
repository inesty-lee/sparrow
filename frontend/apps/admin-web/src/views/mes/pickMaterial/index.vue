<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'mes:pickMaterial:save'" type="primary" icon="el-icon-plus" @click="generatePickMaterial">生成领料单</el-button>
				<el-button v-auth="'mes:pickMaterial:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.pickNo" placeholder="领料单号" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.workOrderNo" placeholder="工单号" clearable style="width: 150px;"></el-input>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="领料单号" prop="pickNo" width="150"></el-table-column>
				<el-table-column label="工单号" prop="workOrderNo" width="150"></el-table-column>
				<el-table-column label="仓库名称" prop="warehouseName" width="120"></el-table-column>
				<el-table-column label="状态" prop="status" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 1" type="warning">待领料</el-tag>
						<el-tag v-else-if="scope.row.status === 2" type="success">已领料</el-tag>
						<el-tag v-else-if="scope.row.status === 3" type="info">已取消</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="总数量" prop="totalQuantity" width="100"></el-table-column>
				<el-table-column label="领料人" prop="pickerName" width="100"></el-table-column>
				<el-table-column label="领料时间" prop="pickTime" width="160"></el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button type="primary" size="small" link @click="viewDetail(scope.row)">查看</el-button>
						<el-button v-auth="'mes:pickMaterial:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
						<el-dropdown v-if="scope.row.status === 1" @command="(command) => handleMoreCommand(command, scope.row)">
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'mes:pickMaterial:confirm'" command="confirm">确认领料</el-dropdown-item>
									<el-dropdown-item v-auth="'mes:pickMaterial:cancel'" command="cancel">取消</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialog.detail" title="领料单详情" width="900px" destroy-on-close>
		<el-descriptions :column="2" border style="margin-bottom: 20px;">
			<el-descriptions-item label="领料单号">{{ detailData.pickNo || '-' }}</el-descriptions-item>
			<el-descriptions-item label="工单号">{{ detailData.workOrderNo || '-' }}</el-descriptions-item>
			<el-descriptions-item label="仓库名称">{{ detailData.warehouseName || '-' }}</el-descriptions-item>
			<el-descriptions-item label="状态">
				<el-tag v-if="detailData.status === 1" type="warning">待领料</el-tag>
				<el-tag v-else-if="detailData.status === 2" type="success">已领料</el-tag>
				<el-tag v-else-if="detailData.status === 3" type="info">已取消</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="总数量">{{ detailData.totalQuantity || '-' }}</el-descriptions-item>
			<el-descriptions-item label="领料人">{{ detailData.pickerName || '-' }}</el-descriptions-item>
			<el-descriptions-item label="领料时间">{{ detailData.pickTime || '-' }}</el-descriptions-item>
			<el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
		</el-descriptions>
		<el-divider content-position="left">领料明细</el-divider>
		<el-table :data="detailItems" border size="small" v-if="detailItems.length > 0">
			<el-table-column label="#" type="index" width="50"></el-table-column>
			<el-table-column label="物料名称" prop="materialName" min-width="150"></el-table-column>
			<el-table-column label="规格" prop="spec" width="120"></el-table-column>
			<el-table-column label="单位" prop="unit" width="80"></el-table-column>
			<el-table-column label="计划数量" prop="planQuantity" width="100"></el-table-column>
			<el-table-column label="实际数量" prop="actualQuantity" width="100"></el-table-column>
			<el-table-column label="备注" prop="remark"></el-table-column>
		</el-table>
		<span v-else style="color: #999;">暂无领料明细</span>
	</el-dialog>

	<el-dialog v-model="dialog.generate" title="生成领料单" width="500px" destroy-on-close>
		<el-form :model="generateForm" ref="generateFormRef" label-width="100px">
			<el-form-item label="选择工单" prop="workOrderId" :rules="[{ required: true, message: '请选择工单', trigger: 'change' }]">
				<sc-select
					v-model="generateForm.workOrderId"
					:apiObj="$API.mes.workOrder.list"
					placeholder="请选择工单"
					clearable
					:props="{ value: 'id', label: 'workOrderNo'}"
					@change="handleWorkOrderChange"
				/>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.generate = false">取消</el-button>
			<el-button type="primary" @click="submitGenerate">生成</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'mes_pickmaterial_index',
	data() {
		return {
			dialog: {
				detail: false,
				generate: false
			},
			apiObj: this.$API.mes.pickMaterial.page,
			selection: [],
			search: {
				pickNo: null,
				workOrderNo: null
			},
			detailData: {},
			detailItems: [],
			generateForm: {
				workOrderId: null,
				workOrderNo: null
			}
		}
	},
	methods: {
		async viewDetail(row){
			this.detailData = row
			this.dialog.detail = true
			await this.loadDetailItems(row.id)
		},
		async loadDetailItems(pickId){
			const res = await this.$API.mes.pickMaterial.details.get(pickId)
			this.detailItems = res.data || []
		},
		async del(row){
			await this.$confirm(`确定删除领料单"${row.pickNo}"吗？`, '提示', { type: 'warning' })
			await this.$API.mes.pickMaterial.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.mes.pickMaterial.delete.post(item.id)
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async handleMoreCommand(command, row){
			if (command === 'confirm') {
				await this.confirmPick(row)
			} else if (command === 'cancel') {
				await this.cancelPick(row)
			}
		},
		async confirmPick(row){
			await this.$confirm(`确认领料单"${row.pickNo}"已领料吗？`, '提示', { type: 'warning' })
			await this.$API.mes.pickMaterial.confirm.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("确认领料成功")
		},
		async cancelPick(row){
			await this.$confirm(`确定取消领料单"${row.pickNo}"吗？`, '提示', { type: 'warning' })
			await this.$API.mes.pickMaterial.cancel.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("取消领料单成功")
		},
		generatePickMaterial(){
			this.generateForm = {
				workOrderId: null,
				workOrderNo: null
			}
			this.dialog.generate = true
		},
		handleWorkOrderChange(val){
			if (val) {
				const selected = this.$refs.generateFormRef.$refs.scSelectRef.currentValue
				if (selected && selected.workOrderNo) {
					this.generateForm.workOrderNo = selected.workOrderNo
				}
			} else {
				this.generateForm.workOrderNo = null
			}
		},
		async submitGenerate(){
			if (!this.generateForm.workOrderId) {
				this.$message.warning('请选择工单')
				return
			}
			await this.$API.mes.pickMaterial.createByWorkOrder.post(this.generateForm.workOrderId)
			this.dialog.generate = false
			this.$refs.table.refresh()
			this.$message.success("生成领料单成功")
		},
		selectionChange(selection){
			this.selection = selection
		},
		upsearch(){
			this.$refs.table.upData(this.search)
		}
	}
}
</script>

<style scoped>
</style>
