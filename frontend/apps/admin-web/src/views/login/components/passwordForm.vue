<template>
	<el-form ref="loginForm" :model="form" :rules="rules" label-width="0" size="large" class="modern-login-form">
		<el-form-item prop="username" class="form-item">
			<el-input
				v-model="form.username"
				clearable
				:placeholder="$t('login.userPlaceholder')"
				class="modern-input">
				<template #prefix>
					<el-icon class="input-icon">
						<User/>
					</el-icon>
				</template>
			</el-input>
		</el-form-item>

		<el-form-item prop="password" class="form-item">
			<el-input
				v-model="form.password"
				clearable
				show-password
				:placeholder="$t('login.PWPlaceholder')"
				class="modern-input">
				<template #prefix>
					<el-icon class="input-icon">
						<Lock/>
					</el-icon>
				</template>
			</el-input>
		</el-form-item>

		<el-form-item prop="captchaCode" class="form-item captcha-item">
			<div class="captcha-row">
				<el-input
					v-model="form.captchaCode"
					clearable
					placeholder="请输入验证码"
					class="modern-input captcha-input"
					@keyup.enter="login">
					<template #prefix>
						<el-icon class="input-icon">
							<Key/>
						</el-icon>
					</template>
				</el-input>
				<img v-if="captchaImage" :src="captchaImage" class="captcha-image" title="点击刷新" @click="loadCaptcha"/>
				<div v-else class="captcha-image captcha-loading" @click="loadCaptcha">加载中</div>
			</div>
		</el-form-item>

		<el-form-item class="form-options">
			<el-col :span="12">
				<el-checkbox v-model="form.autologin" class="remember-checkbox">
					{{ $t('login.rememberMe') }}
				</el-checkbox>
			</el-col>
			<el-col :span="12" class="forgot-password">
				<span class="forgot-link" @click="forgotPassword">
					{{ $t('login.forgetPassword') }}？
				</span>
			</el-col>
		</el-form-item>

		<el-form-item class="login-button-item">
			<el-button type="primary"
				size="large" :loading="isLogin"
				class="login-btn" @click="login">
				<span v-if="!isLogin">{{ $t('login.signIn') }}</span>
				<span v-else>登录中...</span>
			</el-button>
		</el-form-item>
	</el-form>
</template>

<script>
import {Lock, User, Key} from '@element-plus/icons-vue'
import sysConfig from "@/config";
import loginFlow from './loginFlowMixin'

export default {
	components: {
		User,
		Lock,
		Key
	},
	mixins: [loginFlow],
	inject: ['getTenantCode'],
	data() {
		return {
			form: {
				username: "admin",
				password: "123456",
				autologin: false,
				captchaCode: "",
			},
			rules: {
				username: [
					{required: true, message: this.$t('login.userError'), trigger: 'blur'},
				],
				password: [
					{required: true, message: this.$t('login.PWError'), trigger: 'blur'}
				],
				captchaCode: [
					{required: true, message: '请输入验证码', trigger: 'blur'}
				]
			},
			isLogin: false,
		}
	},
	methods: {
		forgotPassword() {
			this.$message.info('请联系管理员重置密码')
		},
		async login() {
			try {
				let validate = await this.$refs.loginForm.validate().catch(() => {
				})
				if (!validate) {
					return false
				}

				this.isLogin = true
				let data = {
					loginType: "USERNAME_PASSWORD",
					clientType: "admin",
					username: this.form.username,
					password: this.$TOOL.crypto.AES.encrypt(
						this.form.password,
						sysConfig.PASSWORD_AES_ENCRYPT_key
					),
					tenantCode: this.getTenantCode ? this.getTenantCode() : '',
					captchaId: this.captchaId,
					captchaCode: this.form.captchaCode
				}

				let res = await this.$API.system.login.token.post(data)
				await this.afterLogin(res, this.form.autologin ? 24 * 60 * 60 : 0)
			} catch (error) {
				// 登录失败刷新验证码
				this.loadCaptcha()
				this.form.captchaCode = ''
			} finally {
				this.isLogin = false
			}
		},
	}
}
</script>

<style scoped>
/* ========== 表单 ========== */
.modern-login-form {
	margin-top: 4px;
}

.form-item {
	margin-bottom: 18px;
}

/* 输入框 */
.modern-input {
	height: 46px;
}

.modern-input :deep(.el-input__wrapper) {
	border-radius: 10px;
	padding: 0 14px;
	box-shadow: none;
	border: 1px solid #e4e7ec;
	background: #fff;
	transition: border-color 0.2s, box-shadow 0.2s;
}

.modern-input :deep(.el-input__wrapper:hover) {
	border-color: #cfd4dd;
}

.modern-input :deep(.el-input__wrapper.is-focus) {
	border-color: #6366f1;
	box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.12);
}

.modern-input :deep(.el-input__inner) {
	height: 44px;
	font-size: 14px;
	color: #17181c;
}

.modern-input :deep(.el-input__inner::placeholder) {
	color: #a0a4ad;
}

.input-icon {
	font-size: 16px;
	color: #9aa0ab;
	transition: color 0.2s;
}

.modern-input:focus-within .input-icon {
	color: #6366f1;
}

/* 图形验证码 */
.captcha-item {
	margin-bottom: 18px;
}

.captcha-row {
	display: flex;
	align-items: center;
	gap: 10px;
	width: 100%;
	flex-wrap: nowrap;
}

.captcha-input {
	flex: 1;
	min-width: 0;
}

.captcha-image {
	width: 132px;
	height: 46px;
	box-sizing: border-box;
	object-fit: fill;
	flex-shrink: 0;
	border-radius: 10px;
	cursor: pointer;
	border: 1px solid #e4e7ec;
	background: #f9fafb;
}

.captcha-loading {
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 12px;
	color: #a0a4ad;
}

/* 记住我 / 忘记密码 */
.form-options {
	margin-bottom: 20px;
}

.remember-checkbox {
	height: 20px;
}

.remember-checkbox :deep(.el-checkbox__label) {
	color: #8a8f99;
	font-size: 13px;
	font-weight: 400;
}

.remember-checkbox :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
	color: #6366f1;
}

.forgot-password {
	text-align: right;
}

.forgot-link {
	color: #6366f1;
	text-decoration: none;
	font-size: 13px;
	font-weight: 500;
	cursor: pointer;
}

.forgot-link:hover {
	color: #4f52e0;
}

/* 登录按钮 */
.login-button-item {
	margin-bottom: 16px;
}

.login-btn {
	width: 100%;
	height: 46px;
	border-radius: 10px;
	font-size: 15px;
	font-weight: 500;
	background: #16181d;
	border: none;
	color: #fff;
	transition: background 0.2s;
}

.login-btn:hover {
	background: #2b2f36;
}

.login-btn:active {
	background: #3a3f47;
}

.login-btn.is-loading {
	pointer-events: none;
	opacity: 0.85;
}


/* ========== 暗黑模式 ========== */
.dark .modern-input :deep(.el-input__wrapper) {
	border-color: #2a2e37;
	background: #1d2027;
}

.dark .modern-input :deep(.el-input__wrapper:hover) {
	border-color: #3a3f4b;
}

.dark .modern-input :deep(.el-input__inner) {
	color: #e7e9ee;
}

.dark .modern-input :deep(.el-input__inner::placeholder) {
	color: #6b7078;
}

.dark .input-icon {
	color: #6b7078;
}

.dark .captcha-image {
	border-color: #2a2e37;
	background: #1d2027;
}

.dark .remember-checkbox :deep(.el-checkbox__label) {
	color: #8b909c;
}


.dark .login-btn {
	background: #e7e9ee;
	color: #16181d;
}

.dark .login-btn:hover {
	background: #fff;
}
</style>
