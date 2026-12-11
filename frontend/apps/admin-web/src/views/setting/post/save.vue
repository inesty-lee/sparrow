<template>
	<el-dialog
		v-model="visible"
		:title="mode === 'add' ? '添加岗位' : '编辑岗位'"
		width="500px"
		:close-on-click-modal="false"
		@closed="handleClosed"
	>
		<el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
			<el-form-item label="岗位名称" prop="postName">
				<el-input v-model="form.postName" placeholder="请输入岗位名称" clearable />
			</el-form-item>

			<el-form-item label="岗位编码" prop="postCode">
				<el-input v-model="form.postCode" placeholder="请输入岗位编码" clearable :disabled="mode === 'edit'" />
			</el-form-item>

			<el-form-item label="岗位描述" prop="description">
				<el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入岗位描述" />
			</el-form-item>

			<el-form-item label="显示排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" :max="999" />
			</el-form-item>

			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>

			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
			</el-form-item>
		</el-form>

		<template #footer>
			<el-button @click="visible = false">取消</el-button>
			<el-button type="primary" @click="handleSubmit" :loading="isSaving">确定</el-button>
		</template>
	</el-dialog>
</template>

<script>
import formMix from '@/mixins/formMix'

export default {
	name: 'PostSave',
	mixins: [formMix],
	emits: ['success', 'closed'],
	data() {
		return {
			form: {
				id: null,
				postName: '',
				postCode: '',
				description: '',
				sort: 0,
				status: 1,
				remark: ''
			},
			rules: {
				postName: [
					{ required: true, message: '请输入岗位名称', trigger: 'blur' }
				],
				postCode: [
					{ required: true, message: '请输入岗位编码', trigger: 'blur' },
					{ pattern: /^[A-Z][A-Z0-9_]*$/, message: '编码格式：大写字母开头，仅包含大写字母、数字、下划线', trigger: 'blur' }
				]
			}
		}
	},
	methods: {
		open(mode = 'add') {
			this.mode = mode
			this.visible = true
			if (mode === 'add') {
				this.resetForm()
			}
			return this
		},

		setData(data) {
			this.$nextTick(() => {
				Object.assign(this.form, {
					id: data.id,
					postName: data.postName,
					postCode: data.postCode,
					description: data.description,
					sort: data.sort,
					status: data.status,
					remark: data.remark
				})
			})
			return this
		},

		resetForm() {
			this.form = {
				id: null,
				postName: '',
				postCode: '',
				description: '',
				sort: 0,
				status: 1,
				remark: ''
			}
			this.$nextTick(() => {
				this.$refs.formRef?.clearValidate()
			})
		},

		handleSubmit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						if (this.mode === 'add') {
							await this.$API.system.post.save.post(this.form)
						} else {
							await this.$API.system.post.update.post(this.form)
						}
						this.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')
						this.visible = false
						this.$emit('success', this.form, this.mode)
					} catch (error) {
						// 错误已在拦截器处理
					} finally {
						this.isSaving = false
					}
				}
			})
		},

		handleClosed() {
			this.resetForm()
			this.$emit('closed')
		}
	}
}
</script>
