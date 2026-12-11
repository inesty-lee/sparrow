<template>
	<el-card shadow="never" header="个人信息">
		<div class="account-body" v-loading="loading">
			<div class="info-grid">
				<div class="info-item" v-for="item in infoItems" :key="item.key">
					<div class="info-icon">
						<el-icon><component :is="item.icon"/></el-icon>
					</div>
					<div class="info-content">
						<div class="info-label">{{ item.label }}</div>
						<div class="info-value">{{ form[item.key] || '—' }}</div>
					</div>
				</div>
			</div>
			<p class="account-tip">账号信息由系统管理员维护，如需修改请联系管理员。</p>
		</div>
	</el-card>
</template>

<script>
export default {
	props: {
		userInfo: {
			type: Object,
			default: () => {}
		}
	},
	data() {
		return {
			loading: false,
			infoItems: [
				{ label: '登录账号', key: 'username', icon: 'el-icon-user' },
				{ label: '姓名', key: 'realName', icon: 'el-icon-postcard' },
				{ label: '手机号', key: 'phone', icon: 'el-icon-iphone' },
				{ label: '邮箱', key: 'email', icon: 'el-icon-message' }
			],
			form: {
				username: '',
				realName: '',
				phone: '',
				email: ''
			}
		}
	},
	mounted() {
		this.getInfo()
	},
	methods: {
		async getInfo() {
			this.loading = true
			try {
				const res = await this.$API.system.common.account.info.get()
				if (res.data) {
					this.form.username = res.data.username || ''
					this.form.realName = res.data.realName || ''
					this.form.phone = res.data.phone || ''
					this.form.email = res.data.email || ''
				}
			} catch (e) {
				console.error('获取账号信息失败:', e)
			} finally {
				this.loading = false
			}
		}
	}
}
</script>

<style scoped>
.account-body {
	max-width: 760px;
}

.info-grid {
	display: grid;
	grid-template-columns: repeat(2, minmax(0, 1fr));
	gap: 12px;
}

.info-item {
	display: flex;
	align-items: center;
	gap: 14px;
	padding: 16px 18px;
	background: var(--bg-muted);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-md);
}

.info-icon {
	width: 38px;
	height: 38px;
	flex-shrink: 0;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 10px;
	background: var(--theme-gradient-active);
	color: var(--theme-primary);
	font-size: 18px;
}

.info-content {
	min-width: 0;
}

.info-label {
	margin-bottom: 5px;
	font-size: 12px;
	color: var(--text-muted);
}

.info-value {
	font-size: 14px;
	font-weight: 500;
	color: var(--text-primary);
	word-break: break-all;
}

.account-tip {
	margin: 16px 0 0;
	font-size: 12px;
	color: var(--text-muted);
}

@media (max-width: 768px) {
	.info-grid {
		grid-template-columns: 1fr;
	}
}
</style>
