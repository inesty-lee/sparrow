<template>
	<sc-dialog title="成品入库报工" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-form-item label="工单" prop="workOrderId">
				<sc-select
					v-model="form.workOrderId"
					:apiObj="workOrderApiObj"
					placeholder="请选择工单"
					clearable
					style="width: 100%;"
					:props="{ value: 'id', label: 'workOrderNo' }"
					@change="handleWorkOrderChange"
				/>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="成品名称">
						<el-input v-model="form.productName" placeholder="自动填充" disabled></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="规格">
						<el-input v-model="form.productSpec" placeholder="自动填充" disabled></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="单位">
				<el-input v-model="form.unit" placeholder="自动填充" disabled></el-input>
			</el-form-item>
			<el-form-item label="仓库" prop="warehouseId">
				<sc-select
					v-model="form.warehouseId"
					:apiObj="$API.wms.warehouse.list"
					placeholder="请选择仓库"
					clearable
					style="width: 100%;"
					:props="{ value: 'id', label: 'warehouseName' }"
				/>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="8">
					<el-form-item label="入库数量" prop="quantity">
						<el-input-number
							v-model="form.quantity"
							:min="1"
							:precision="0"
							:step="1"
							placeholder="请输入"
							style="width: 100%;"
							@change="calcRejectQuantity"
						/>
					</el-form-item>
				</el-col>
				<el-col :span="8">
					<el-form-item label="合格数量" prop="qualifiedQuantity">
						<el-input-number
							v-model="form.qualifiedQuantity"
							:min="0"
							:precision="0"
							:step="1"
							placeholder="请输入"
							style="width: 100%;"
							@change="calcRejectQuantity"
						/>
					</el-form-item>
				</el-col>
				<el-col :span="8">
					<el-form-item label="不合格数量">
						<el-input-number
							v-model="form.rejectQuantity"
							:min="0"
							:precision="0"
							:step="1"
							placeholder="自动计算"
							disabled
							style="width: 100%;"
						/>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="操作人" prop="handler">
				<el-input v-model="form.handler" placeholder="请输入操作人" clearable></el-input>
			</el-form-item>
			<el-form-item label="备注">
				<el-input
					v-model="form.remark"
					type="textarea"
					:rows="3"
					placeholder="请输入备注"
				></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保 存</el-button>
		</template>
	</sc-dialog>
</template>

<script>
export default {
	name: 'mes_finished_save',
	emits: ['success', 'closed'],
	data() {
		return {
			visible: false,
			isSaving: false,
			workOrderApiObj: {
				get: async (params) => {
					const res = await this.$API.mes.workOrder.list.get({ status: 2, ...params })
					return {
						data: {
							list: res.data || [],
							total: (res.data || []).length
						}
					}
				}
			},
			form: {
				id: null,
				workOrderId: null,
				workOrderNo: '',
				productId: null,
				productName: '',
				productSpec: '',
				unit: '',
				warehouseId: null,
				warehouseName: '',
				quantity: 1,
				qualifiedQuantity: 0,
				rejectQuantity: 0,
				handler: '',
				remark: ''
			},
			rules: {
				workOrderId: [
					{required: true, message: '请选择工单', trigger: 'change'}
				],
				warehouseId: [
					{required: true, message: '请选择仓库', trigger: 'change'}
				],
				quantity: [
					{required: true, message: '请输入入库数量', trigger: 'blur'}
				],
				qualifiedQuantity: [
					{required: true, message: '请输入合格数量', trigger: 'blur'}
				]
			}
		}
	},
	methods: {
		open(mode='add'){
			this.visible = true;
			this.form = {
				id: null,
				workOrderId: null,
				workOrderNo: '',
				productId: null,
				productName: '',
				productSpec: '',
				unit: '',
				warehouseId: null,
				warehouseName: '',
				quantity: 1,
				qualifiedQuantity: 0,
				rejectQuantity: 0,
				handler: '',
				remark: ''
			}
			return this;
		},
		async handleWorkOrderChange(workOrderId){
			if (!workOrderId) {
				this.form.productId = null
				this.form.productName = ''
				this.form.productSpec = ''
				this.form.unit = ''
				return
			}
			const res = await this.$API.mes.workOrder.list.get({ status: 2 })
			const list = res.data || []
			const workOrder = list.find(item => item.id === workOrderId)
			if (workOrder) {
				this.form.productId = workOrder.productId
				this.form.productName = workOrder.productName || ''
				this.form.productSpec = workOrder.productSpec || ''
				this.form.unit = workOrder.unit || ''
			}
		},
		calcRejectQuantity(){
			this.form.rejectQuantity = (this.form.quantity || 0) - (this.form.qualifiedQuantity || 0)
			if (this.form.rejectQuantity < 0) {
				this.form.rejectQuantity = 0
			}
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						const submitData = {
							workOrderId: this.form.workOrderId,
							warehouseId: this.form.warehouseId,
							quantity: this.form.quantity,
							qualifiedQuantity: this.form.qualifiedQuantity,
							rejectQuantity: this.form.rejectQuantity,
							handler: this.form.handler,
							remark: this.form.remark
						}
						await this.$API.mes.finished.save.post(submitData);
						this.$emit('success', this.form)
						this.visible = false;
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败: " + (error.message || '未知错误'));
					} finally {
						this.isSaving = false;
					}
				}
			})
		}
	}
}
</script>
