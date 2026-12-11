<template>
	<el-form :model="form" :rules="rules" ref="form" label-width="180px">
		<el-form-item label="登录密码" prop="oldPassword">
			<el-input show-password v-model="form.oldPassword" placeholder="请输入当前密码" clearable class="pwd-input"></el-input>
		</el-form-item>
		<el-form-item label="新密码" prop="newPassword">
			<el-input show-password v-model="form.newPassword" placeholder="请输入新密码" clearable class="pwd-input"></el-input>
		</el-form-item>
		<el-form-item label="确认新密码" prop="confirmPassword">
			<el-input show-password v-model="form.confirmPassword" placeholder="请再次输入新密码" clearable class="pwd-input"></el-input>
		</el-form-item>
	</el-form>
	<div class="btns">
		<el-button @click="resetForm">取 消</el-button>
		<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
	</div>
</template>
<script>
export default {
	data() {
		let validatePass = (rule, value, callback) => {
			if (value === '') {
				callback(new Error('请再次输入密码'));
			} else if (value !== this.form.newPassword) {
				callback(new Error('两次输入密码不一致!'));
			} else {
				callback();
			}
		};
		return {
			isSaving: false,
			form: {
				oldPassword: '',
				newPassword: '',
				confirmPassword: '',
			},
			rules: {
				oldPassword: [{ required: true, message: '请输入当前密码' }],
				newPassword: [
					{ required: true, message: '请输入新密码', trigger: 'blur' },
					{ min: 8, max: 32, message: '密码长度为8-32位', trigger: 'blur' },
					{ pattern: /^(?=.*[A-Za-z])(?=.*\d)\S{8,32}$/, message: '密码需同时包含字母和数字', trigger: 'blur' }
				],
				confirmPassword: [
					{ required: true, message: '请再次输入密码', trigger: 'blur' },
					{ validator: validatePass, trigger: 'blur' }
				],
			}
		}
	},
	methods: {
		submit() {
			this.$refs.form.validate(async (valid) => {
				if (!valid) return
				this.isSaving = true
				try {
					const res = await this.$API.system.common.account.modifyPassword.post({
						oldPassword: this.form.oldPassword,
						newPassword: this.form.newPassword
					})
					if (res.code === 200) {
						this.$message.success("密码修改成功，请重新登录")
						await this.$router.replace({ path: '/login' })
					} else {
						this.$message.error(res.message || '密码修改失败')
					}
				} finally {
					this.isSaving = false
				}
			}).catch((e) => {
				console.log(e)
			})
		},
		resetForm() {
			this.$refs.form.resetFields()
		}
	}
}
</script>
<style scoped lang="scss">
.pwd-input {
	width: 100%;
	max-width: 500px;
}

.btns {
	display: flex;
	justify-content: flex-end;
	gap: 8px;
	max-width: 680px;
	margin-top: 28px;
}
</style>
