<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="仓库名称" prop="name">
						<el-input v-model="form.name" placeholder="请输入仓库名称" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="仓库编码" prop="code">
						<el-input v-model="form.code" placeholder="请输入仓库编码" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="仓库地址" prop="address">
				<el-input v-model="form.address" placeholder="请输入仓库地址" clearable></el-input>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="负责人" prop="manager">
						<el-input v-model="form.manager" placeholder="请输入负责人" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="联系电话" prop="phone">
						<el-input v-model="form.phone" placeholder="请输入联系电话" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="类型" prop="type">
						<el-select v-model="form.type" placeholder="请选择类型" style="width: 100%;" clearable>
							<el-option label="总仓" :value="1"></el-option>
							<el-option label="分仓" :value="2"></el-option>
						</el-select>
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
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增仓库',
				edit: '编辑仓库'
			},
			visible: false,
			isSaving: false,
			form: {
				id: null,
				name: '',
				code: '',
				address: '',
				manager: '',
				phone: '',
				type: null,
				status: 1,
				remark: ''
			},
			rules: {
				name: [
					{required: true, message: '请输入仓库名称', trigger: 'blur'}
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
					name: '',
					code: '',
					address: '',
					manager: '',
					phone: '',
					type: null,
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
							await this.$API.wms.warehouse.save.post(this.form);
						} else {
							await this.$API.wms.warehouse.update.post(this.form);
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
			const res = await this.$API.wms.warehouse.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.name = data.name
			this.form.code = data.code
			this.form.address = data.address
			this.form.manager = data.manager
			this.form.phone = data.phone
			this.form.type = data.type
			this.form.status = data.status
			this.form.remark = data.remark
		},
	}
}
</script>
