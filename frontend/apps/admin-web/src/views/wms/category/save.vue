<template>
	<el-dialog v-model="visible" :title="dialogTitle" width="500px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-form-item label="分类名称" prop="name">
				<el-input v-model="form.name" placeholder="请输入分类名称"></el-input>
			</el-form-item>
			<el-form-item label="父级ID" prop="parentId">
				<el-input-number v-model="form.parentId" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="层级" prop="level">
				<el-input-number v-model="form.level" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible = false">取消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保存</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'wms_category_save',
	data() {
		return {
			visible: false,
			dialogTitle: '新增分类',
			isSaving: false,
			form: {
				id: null,
				name: '',
				parentId: 0,
				level: 1,
				sort: 0,
				status: 1
			},
			rules: {
				name: [
					{required: true, message: '请输入分类名称', trigger: 'blur'}
				]
			}
		}
	},
	methods: {
		open(row){
			if(row){
				this.form = {
					id: row.id,
					name: row.name,
					parentId: row.parentId,
					level: row.level,
					sort: row.sort,
					status: row.status
				}
				this.dialogTitle = '编辑分类'
			}else{
				this.form = {
					id: null,
					name: '',
					parentId: 0,
					level: 1,
					sort: 0,
					status: 1
				}
				this.dialogTitle = '新增分类'
			}
			this.visible = true
		},
		submit(){
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						const api = this.form.id ? this.$API.wms.category.update : this.$API.wms.category.save
						await api.post(this.form)
						this.visible = false
						this.$emit("success")
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败")
					} finally {
						this.isSaving = false
					}
				}
			})
		}
	}
}
</script>
