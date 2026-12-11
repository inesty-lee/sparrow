<template>
	<view class="page">
		<view class="bg-shape"></view>
		<view class="content">
			<view class="header">
				<view class="logo">
					<uv-icon name="bag" size="48" color="#fff"></uv-icon>
				</view>
				<text class="title">文具批发</text>
				<text class="subtitle">WMS管理系统</text>
			</view>

			<view class="form">
				<view class="form-item">
					<view class="input-icon">
						<uv-icon name="account" size="20" color="#94A3B8"></uv-icon>
					</view>
					<input v-model="form.username" placeholder="请输入账号" class="input" />
				</view>
				<view class="form-item">
					<view class="input-icon">
						<uv-icon name="lock" size="20" color="#94A3B8"></uv-icon>
					</view>
					<input v-model="form.password" type="password" placeholder="请输入密码" class="input" />
				</view>
				<view class="form-item">
					<view class="input-icon">
						<uv-icon name="photo" size="20" color="#94A3B8"></uv-icon>
					</view>
					<input v-model="form.captchaCode" placeholder="请输入验证码" class="input" maxlength="4" />
					<image v-if="captchaImage" :src="captchaImage" class="captcha-image" mode="aspectFit"
						@click="loadCaptcha"></image>
					<view v-else class="captcha-image captcha-loading" @click="loadCaptcha">加载中</view>
				</view>
				<view class="login-btn" :class="{ 'loading': loading }" @click="handleLogin">
					<text class="btn-text">{{ loading ? '登录中...' : '登录' }}</text>
				</view>
			</view>

			<view class="footer">
				<text class="copyright">© 2024 文具批发管理系统</text>
			</view>
		</view>
	</view>
</template>

<script>
import { setToken } from '@/utils/auth'
import { CLIENT_ID } from '@/utils/client'

export default {
	data() {
		return {
			loading: false,
			captchaId: '',
			captchaImage: '',
			form: {
				username: '',
				password: '',
				captchaCode: ''
			}
		}
	},
	created() {
		this.loadCaptcha()
	},
	methods: {
		async loadCaptcha() {
			try {
				const res = await this.$API.login.captcha.get()
				if (res.code === 200) {
					this.captchaId = res.data.captchaId
					this.captchaImage = res.data.imageBase64
				}
			} catch (e) {
				console.error('获取验证码失败', e)
			}
		},
		async handleLogin() {
			if (!this.form.username) {
				uni.showToast({ title: '请输入账号', icon: 'none' })
				return
			}
			if (!this.form.password) {
				uni.showToast({ title: '请输入密码', icon: 'none' })
				return
			}
			if (!this.form.captchaCode) {
				uni.showToast({ title: '请输入验证码', icon: 'none' })
				return
			}

			this.loading = true
			try {
				const res = await this.$API.login.token.post({
					loginType: "USERNAME_PASSWORD",
					clientId: CLIENT_ID,
					username: this.form.username,
					password: this.$TOOL.crypto.AES.encrypt(this.form.password),
					captchaId: this.captchaId,
					captchaCode: this.form.captchaCode
				})

				if (res.code === 200) {
					const data = res.data
					setToken(data)
					this.$TOOL.data.set('USER_INFO', data)
					
					uni.showToast({ title: '登录成功', icon: 'success' })
					
					setTimeout(() => {
						const redirect = this.$TOOL.data.get('LOGIN_REDIRECT')
						this.$TOOL.data.remove('LOGIN_REDIRECT')
						
						if (redirect) {
							uni.reLaunch({ url: redirect })
						} else {
							uni.reLaunch({ url: '/pages/index/index' })
						}
					}, 1500)
				} else {
					uni.showToast({ title: res.msg || '登录失败', icon: 'none' })
					this.form.captchaCode = ''
					this.loadCaptcha()
				}
			} catch (error) {
				console.error('登录失败', error)
				uni.showToast({ title: '登录失败', icon: 'none' })
				this.form.captchaCode = ''
				this.loadCaptcha()
			}
			this.loading = false
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 50%, #0EA5E9 100%);
	position: relative;
	overflow: hidden;
}

.bg-shape {
	position: absolute;
	top: -200rpx;
	right: -200rpx;
	width: 600rpx;
	height: 600rpx;
	background: rgba(255, 255, 255, 0.05);
	border-radius: 50%;
}

.content {
	position: relative;
	z-index: 1;
	display: flex;
	flex-direction: column;
	min-height: 100vh;
	padding: 0 64rpx;
}

.header {
	padding-top: 160rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	margin-bottom: 80rpx;

	.logo {
		width: 120rpx;
		height: 120rpx;
		background: rgba(255, 255, 255, 0.2);
		border-radius: 32rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 32rpx;
	}

	.title {
		font-size: 48rpx;
		font-weight: 700;
		color: #fff;
		margin-bottom: 12rpx;
	}

	.subtitle {
		font-size: 26rpx;
		color: rgba(255, 255, 255, 0.7);
	}
}

.form {
	.form-item {
		display: flex;
		align-items: center;
		background: rgba(255, 255, 255, 0.95);
		border-radius: 16rpx;
		padding: 0 24rpx;
		margin-bottom: 24rpx;
		height: 96rpx;

		.input-icon {
			display: flex;
			align-items: center;
			justify-content: center;
			margin-right: 16rpx;
		}

		.input {
			flex: 1;
			font-size: 30rpx;
			color: #1E293B;
		}

		.captcha-image {
			width: 200rpx;
			height: 72rpx;
			margin-left: 16rpx;
			border-radius: 8rpx;
			background: #F1F5F9;
		}

		.captcha-loading {
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
			color: #94A3B8;
		}
	}

	.login-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		background: #fff;
		height: 96rpx;
		border-radius: 16rpx;
		margin-top: 32rpx;

		.btn-text {
			font-size: 32rpx;
			font-weight: 600;
			color: #3B82F6;
		}

		&.loading {
			opacity: 0.7;
		}
	}
}

.footer {
	flex: 1;
	display: flex;
	align-items: flex-end;
	justify-content: center;
	padding-bottom: 60rpx;

	.copyright {
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.5);
	}
}
</style>
