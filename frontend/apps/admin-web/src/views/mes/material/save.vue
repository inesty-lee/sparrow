<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="物料编码" prop="materialCode">
						<el-input v-model="form.materialCode" placeholder="请输入物料编码" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="物料名称" prop="materialName">
						<el-input v-model="form.materialName" placeholder="请输入物料名称" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="物料类型" prop="materialType">
						<el-select v-model="form.materialType" placeholder="请选择物料类型" style="width: 100%;" clearable>
							<el-option label="原料" value="raw"></el-option>
							<el-option label="辅料" value="auxiliary"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="规格" prop="spec">
						<el-input v-model="form.spec" placeholder="请输入规格" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="单位" prop="unit">
						<el-input v-model="form.unit" placeholder="请输入单位" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="状态" prop="status">
						<el-radio-group v-model="form.status">
							<el-radio :label="1">启用</el-radio>
							<el-radio :label="0">禁用</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="最小库存" prop="minStock">
						<el-input-number v-model="form.minStock" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="最大库存" prop="maxStock">
						<el-input-number v-model="form.maxStock" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" clearable></el-input>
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
	name: 'mes_material_save',
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增物料',
				edit: '编辑物料'
			},
			visible: false,
			isSaving: false,
			form: {
				id: null,
				materialCode: '',
				materialName: '',
				materialType: '',
				spec: '',
				unit: '',
				minStock: 0,
				maxStock: 0,
				status: 1,
				remark: ''
			},
			rules: {
				materialName: [
					{required: true, message: '请输入物料名称', trigger: 'blur'}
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
					materialCode: '',
					materialName: '',
					materialType: '',
					spec: '',
					unit: '',
					minStock: 0,
					maxStock: 0,
					status: 1,
					remark: ''
				}
			}
			return this;
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						if (this.mode === 'add') {
							await this.$API.mes.material.save.post(this.form);
						} else {
							await this.$API.mes.material.update.post(this.form);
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
			const res = await this.$API.mes.material.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.materialCode = data.materialCode
			this.form.materialName = data.materialName
			this.form.materialType = data.materialType
			this.form.spec = data.spec
			this.form.unit = data.unit
			this.form.minStock = data.minStock || 0
			this.form.maxStock = data.maxStock || 0
			this.form.status = data.status
			this.form.remark = data.remark || ''
		},
	}
}
</script>
