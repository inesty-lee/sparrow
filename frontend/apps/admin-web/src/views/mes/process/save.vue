<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="600" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="工序编码" prop="processCode">
						<el-input v-model="form.processCode" placeholder="请输入工序编码" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="工序名称" prop="processName">
						<el-input v-model="form.processName" placeholder="请输入工序名称" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="工序类型" prop="processType">
						<el-select v-model="form.processType" placeholder="请选择工序类型" style="width: 100%;" clearable>
							<el-option label="炼胶" value="炼胶"></el-option>
							<el-option label="硫化" value="硫化"></el-option>
							<el-option label="成型" value="成型"></el-option>
							<el-option label="检验" value="检验"></el-option>
							<el-option label="包装" value="包装"></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="工位数量" prop="workStation">
						<el-input-number v-model="form.workStation" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="预计时长" prop="duration">
						<el-input-number v-model="form.duration" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="排序" prop="sort">
						<el-input-number v-model="form.sort" :min="0" controls-position="right"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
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
	name: 'mes_process_save',
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增工序',
				edit: '编辑工序'
			},
			visible: false,
			isSaving: false,
			form: {
				id: null,
				processCode: '',
				processName: '',
				processType: '',
				workStation: 0,
				duration: 0,
				sort: 0,
				status: 1,
				remark: ''
			},
			rules: {
				processName: [
					{required: true, message: '请输入工序名称', trigger: 'blur'}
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
					processCode: '',
					processName: '',
					processType: '',
					workStation: 0,
					duration: 0,
					sort: 0,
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
							await this.$API.mes.process.save.post(this.form);
						} else {
							await this.$API.mes.process.update.post(this.form);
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
			const res = await this.$API.mes.process.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.processCode = data.processCode
			this.form.processName = data.processName
			this.form.processType = data.processType
			this.form.workStation = data.workStation || 0
			this.form.duration = data.duration || 0
			this.form.sort = data.sort || 0
			this.form.status = data.status
			this.form.remark = data.remark || ''
		}
	}
}
</script>
