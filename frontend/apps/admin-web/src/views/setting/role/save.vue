<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="500" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" :disabled="mode==='show'" ref="dialogForm" label-width="100px"
		         label-position="left">
			<el-form-item label="角色名称" prop="roleName">
				<el-input v-model="form.roleName" clearable></el-input>
			</el-form-item>
			<el-form-item label="角色编码" prop="roleCode">
				<el-input v-model="form.roleCode" clearable></el-input>
			</el-form-item>
			<el-form-item label="备注" prop="roleDesc">
				<el-input v-model="form.roleDesc" clearable type="textarea"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button v-if="mode!=='show'" type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增',
				edit: '编辑',
				show: '查看'
			},
			visible: false,
			isSaving: false,
			//表单数据
			form: {
				id: "",
				roleName: "",
				roleCode: "",
				roleDesc: ""
			},
			//验证规则
			rules: {
				roleName: [
					{required: true, message: '请输入角色名称'}
				],
				roleCode: [
					{required: true, message: '请输入角色编码'}
				]
			}
		}
	},
	mounted() {},
	methods: {
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
		//表单提交方法
		submit() {
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					try {
						this.isSaving = true;
						if (this.mode === 'add') {
							await this.$API.system.role.add.post(this.form);
						}else {
							await this.$API.system.role.update.post(this.form);
						}
						this.$emit('success', this.form, this.mode)
						this.visible = false;
					}finally {
						this.isSaving = false;
					}
				}
			})
		},
		//表单注入数据
		setData(data) {
			this.form.id = data.id
			this.form.roleName = data.roleName
			this.form.roleCode = data.roleCode
			this.form.roleDesc = data.roleDesc
		}
	}
}
</script>

<style>
</style>
