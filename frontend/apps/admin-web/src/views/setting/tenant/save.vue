<template>
	<el-dialog
		v-model="visible"
		:title="mode === 'add' ? '添加租户' : '编辑租户'"
		width="600px"
		:close-on-click-modal="false"
		@closed="handleClosed"
	>
		<el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
			<el-form-item label="租户名称" prop="tenantName">
				<el-input v-model="form.tenantName" placeholder="请输入租户名称" clearable />
			</el-form-item>

			<el-form-item label="联系人姓名" prop="contactName">
				<el-input v-model="form.contactName" placeholder="请输入联系人姓名" clearable />
			</el-form-item>

			<el-form-item label="联系电话" prop="contactPhone">
				<el-input v-model="form.contactPhone" placeholder="请输入联系人手机号" clearable />
			</el-form-item>

			<el-form-item label="联系邮箱" prop="contactEmail">
				<el-input v-model="form.contactEmail" placeholder="请输入联系人邮箱" clearable />
			</el-form-item>

			<el-form-item label="租户Logo" prop="logo">
				<el-input v-model="form.logo" placeholder="请输入Logo URL" clearable />
			</el-form-item>

			<el-form-item label="租户描述" prop="description">
				<el-input
					v-model="form.description"
					type="textarea"
					:rows="3"
					placeholder="请输入租户描述"
					clearable
				/>
			</el-form-item>

			<el-form-item label="最大用户数" prop="maxUsers">
				<el-input-number
					v-model="form.maxUsers"
					:min="1"
					:max="10000"
					placeholder="最大用户数"
				/>
			</el-form-item>

			<el-form-item label="过期时间" prop="expireTime">
				<el-date-picker
					v-model="form.expireTime"
					type="datetime"
					placeholder="请选择过期时间"
					format="YYYY-MM-DD HH:mm:ss"
					value-format="YYYY-MM-DD HH:mm:ss"
					style="width: 100%"
				/>
			</el-form-item>

			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>

			<el-form-item label="备注" prop="remark">
				<el-input
					v-model="form.remark"
					type="textarea"
					:rows="2"
					placeholder="请输入备注信息"
					clearable
				/>
			</el-form-item>
		</el-form>

		<template #footer>
			<span class="dialog-footer">
				<el-button @click="visible = false">取消</el-button>
				<el-button type="primary" @click="handleSubmit" :loading="isSaving">
					{{ isSaving ? '保存中...' : '确定' }}
				</el-button>
			</span>
		</template>
	</el-dialog>
</template>

<script>
import formMix from '@/mixins/formMix'

export default {
	name: 'TenantSave',
	mixins: [formMix],
	emits: ['success', 'closed'],
	data() {
		return {
			form: {
				id: null,
				tenantName: '',
				contactName: '',
				contactPhone: '',
				contactEmail: '',
				logo: '',
				description: '',
				status: 1,
				expireTime: '',
				maxUsers: 100,
				remark: ''
			},
			rules: {
				tenantName: [
					{ required: true, message: '请输入租户名称', trigger: 'blur' },
					{ min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
				],
				contactPhone: [
					{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
				],
				contactEmail: [
					{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
				],
				maxUsers: [
					{ required: true, message: '请输入最大用户数', trigger: 'blur' }
				]
			}
		}
	},
	methods: {
		// 打开对话框 - 兼容 listMix 的调用方式
		open(mode = 'add') {
			this.mode = mode
			this.visible = true
			if (mode === 'add') {
				this.resetForm()
			}
			return this // 返回 this 支持链式调用
		},

		// 设置数据 - 用于编辑模式
		setData(data) {
			this.$nextTick(() => {
				Object.assign(this.form, {
					id: data.id,
					tenantName: data.tenantName,
					contactName: data.contactName,
					contactPhone: data.contactPhone,
					contactEmail: data.contactEmail,
					logo: data.logo,
					description: data.description,
					status: data.status,
					expireTime: data.expireTime,
					maxUsers: data.maxUsers,
					remark: data.remark
				})
			})
			return this
		},

		// 重置表单
		resetForm() {
			this.form = {
				id: null,
				tenantName: '',
				contactName: '',
				contactPhone: '',
				contactEmail: '',
				logo: '',
				description: '',
				status: 1,
				expireTime: '',
				maxUsers: 100,
				remark: ''
			}
			this.$nextTick(() => {
				this.$refs.formRef?.clearValidate()
			})
		},

		// 提交表单
		handleSubmit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						if (this.mode === 'add') {
							await this.$API.system.tenant.save.post(this.form)
						} else {
							await this.$API.system.tenant.update.post(this.form)
						}
						// 成功（失败会抛异常，进 catch）
						this.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')
						this.visible = false
						this.$emit('success', this.form, this.mode)
					} catch (error) {
						// 错误提示已在拦截器中处理
					} finally {
						this.isSaving = false
					}
				} else {
					return false
				}
			})
		},

		// 对话框关闭回调
		handleClosed() {
			this.resetForm()
			this.$emit('closed')
		}
	}
}
</script>

<style scoped>
.dialog-footer {
	display: flex;
	justify-content: flex-end;
	gap: 10px;
}
</style>
