<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="800" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="工单名称" prop="orderName">
						<el-input v-model="form.orderName" placeholder="请输入工单名称" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="成品" prop="productId">
						<sc-select
							v-model="form.productId"
							:apiObj="$API.wms.product.list"
							placeholder="请选择成品"
							clearable
							style="width: 100%;"
							:props="{ label: 'productName', value: 'id' }"
							@change="handleProductChange"
						/>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="成品规格">
						<el-input v-model="form.productSpec" placeholder="选择成品后自动填充" readonly></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="BOM清单" prop="bomId">
						<sc-select
							v-model="form.bomId"
							:apiObj="bomApiObj"
							placeholder="请选择BOM清单"
							clearable
							style="width: 100%;"
							:props="{ label: 'bomName', value: 'id' }"
							:query="{ productId: form.productId }"
							@change="handleBomChange"
						/>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="计划数量" prop="planQuantity">
						<el-input-number v-model="form.planQuantity" :min="1" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="计划开始" prop="planStartDate">
						<el-date-picker v-model="form.planStartDate" type="date" placeholder="选择计划开始日期" style="width: 100%;" value-format="YYYY-MM-DD"></el-date-picker>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="计划结束" prop="planEndDate">
						<el-date-picker v-model="form.planEndDate" type="date" placeholder="选择计划结束日期" style="width: 100%;" value-format="YYYY-MM-DD"></el-date-picker>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="优先级" prop="priority">
						<el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%;">
							<el-option label="普通" :value="1"></el-option>
							<el-option label="紧急" :value="2"></el-option>
							<el-option label="加急" :value="3"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="工位名称" prop="workStationName">
						<el-input v-model="form.workStationName" placeholder="请输入工位名称" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="24">
					<el-form-item label="备注" prop="remark">
						<el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保 存</el-button>
		</template>
	</sc-dialog>
</template>

<script>
export default {
	name: 'mes_workorder_save',
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增工单',
				edit: '编辑工单'
			},
			visible: false,
			isSaving: false,
			productList: [],
			bomApiObj: this.$API.mes.bom.list,
			form: {
				id: null,
				orderName: '',
				productId: null,
				productName: '',
				productSpec: '',
				bomId: null,
				bomName: '',
				planQuantity: 1,
				planStartDate: '',
				planEndDate: '',
				priority: 1,
				workStationName: '',
				remark: ''
			},
			rules: {
				orderName: [
					{required: true, message: '请输入工单名称', trigger: 'blur'}
				],
				productId: [
					{required: true, message: '请选择成品', trigger: 'change'}
				],
				planQuantity: [
					{required: true, message: '请输入计划数量', trigger: 'blur'}
				],
				planStartDate: [
					{required: true, message: '请选择计划开始日期', trigger: 'change'}
				],
				planEndDate: [
					{required: true, message: '请选择计划结束日期', trigger: 'change'}
				]
			}
		}
	},
	methods: {
		open(mode='add'){
			this.mode = mode;
			this.visible = true;
			if (mode === 'add') {
				this.form = {
					id: null,
					orderName: '',
					productId: null,
					productName: '',
					productSpec: '',
					bomId: null,
					bomName: '',
					planQuantity: 1,
					planStartDate: '',
					planEndDate: '',
					priority: 1,
					workStationName: '',
					remark: ''
				}
			}
			return this;
		},
		async handleProductChange(productId) {
			if (productId) {
				const res = await this.$API.wms.product.list.get({ id: productId })
				if (res.data && res.data.length > 0) {
					const product = res.data.find(p => p.id === productId)
					if (product) {
						this.form.productName = product.productName
						this.form.productSpec = product.productSpec
					}
				}
				this.form.bomId = null
			} else {
				this.form.productName = ''
				this.form.productSpec = ''
				this.form.bomId = null
			}
		},
		handleBomChange(bomId) {
			if (bomId) {
				this.form.bomName = ''
			} else {
				this.form.bomName = ''
			}
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						const submitData = { ...this.form }
						if (this.mode === 'add') {
							await this.$API.mes.workOrder.save.post(submitData);
						} else {
							await this.$API.mes.workOrder.update.post(submitData);
						}
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败: " + (error.message || '未知错误'));
					} finally {
						this.isSaving = false;
					}
				}
			})
		},
		async setData(id){
			const res = await this.$API.mes.workOrder.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.orderName = data.orderName
			this.form.productId = data.productId
			this.form.productName = data.productName
			this.form.productSpec = data.productSpec
			this.form.bomId = data.bomId
			this.form.bomName = data.bomName
			this.form.planQuantity = data.planQuantity
			this.form.planStartDate = data.planStartDate
			this.form.planEndDate = data.planEndDate
			this.form.priority = data.priority
			this.form.workStationName = data.workStationName
			this.form.remark = data.remark
		},
	}
}
</script>
