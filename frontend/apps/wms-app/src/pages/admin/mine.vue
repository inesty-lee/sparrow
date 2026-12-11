<template>
	<view class="page">
		<view class="header">
			<view class="header-bg"></view>
			<view class="header-content">
				<view class="user-info">
					<view class="avatar">
						<text class="avatar-text">{{ avatarText }}</text>
					</view>
					<view class="info">
						<text class="name">{{ userInfo.nickname || userInfo.username || '管理员' }}</text>
						<view class="badge">
							<text class="badge-text">管理员</text>
						</view>
					</view>
				</view>
				<view class="stats">
					<view class="stat-item">
						<text class="stat-value">{{ stats.todayOrders }}</text>
						<text class="stat-label">今日订单</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ stats.pendingOrders }}</text>
						<text class="stat-label">待处理</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ stats.lowStock }}</text>
						<text class="stat-label">库存预警</text>
					</view>
				</view>
			</view>
		</view>

		<view class="menu-section">
			<view class="menu-card">
				<view class="menu-item" @click="goPage('/pages/admin/order/list')">
					<view class="menu-icon menu-icon-secondary">
						<uv-icon name="file-text" size="20" color="#8B5CF6"></uv-icon>
					</view>
					<text class="menu-label">订单管理</text>
					<uv-icon name="arrow-right" size="16" color="#CBD5E1"></uv-icon>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @click="goPage('/pages/admin/stock/list')">
					<view class="menu-icon menu-icon-success">
						<uv-icon name="bag" size="20" color="#10B981"></uv-icon>
					</view>
					<text class="menu-label">库存管理</text>
					<uv-icon name="arrow-right" size="16" color="#CBD5E1"></uv-icon>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @click="goPage('/pages/admin/product/list')">
					<view class="menu-icon menu-icon-warning">
						<uv-icon name="goods" size="20" color="#F59E0B"></uv-icon>
					</view>
					<text class="menu-label">商品管理</text>
					<uv-icon name="arrow-right" size="16" color="#CBD5E1"></uv-icon>
				</view>
			</view>
		</view>

		<view class="menu-section">
			<view class="menu-card">
				<view class="menu-item" @click="goPage('/pages/account/setting')">
					<view class="menu-icon menu-icon-info">
						<uv-icon name="setting" size="20" color="#0EA5E9"></uv-icon>
					</view>
					<text class="menu-label">账号设置</text>
					<uv-icon name="arrow-right" size="16" color="#CBD5E1"></uv-icon>
				</view>
				<view class="menu-divider"></view>
				<view class="menu-item" @click="handleLogout">
					<view class="menu-icon menu-icon-danger">
						<uv-icon name="backspace" size="20" color="#EF4444"></uv-icon>
					</view>
					<text class="menu-label logout">退出登录</text>
					<uv-icon name="arrow-right" size="16" color="#CBD5E1"></uv-icon>
				</view>
			</view>
		</view>

		<tabbar ref="tabbar" />
	</view>
</template>

<script>
import { getToken, removeToken } from '@/utils/auth'

export default {
	data() {
		return {
			userInfo: {},
			stats: {
				todayOrders: 0,
				pendingOrders: 0,
				lowStock: 0
			}
		}
	},
	computed: {
		avatarText() {
			const name = this.userInfo?.nickname || this.userInfo?.username || '管'
			return name.charAt(0)
		}
	},
	onLoad() {
		this.loadData()
	},
	onShow() {
		this.loadData()
		this.$nextTick(() => this.$refs.tabbar?.init())
	},
	methods: {
		async loadData() {
			await Promise.all([
				this.loadUserInfo(),
				this.loadStats()
			])
		},
		async loadUserInfo() {
			const token = getToken()
			if (!token) {
				this.userInfo = {}
				return
			}

			const cachedInfo = this.$TOOL.data.get('USER_INFO')
			if (cachedInfo) {
				this.userInfo = cachedInfo
			}

			try {
				const res = await this.$API.login.userInfo.get()
				if (res.code === 200 && res.data) {
					this.userInfo = res.data
					this.$TOOL.data.set('USER_INFO', res.data)
				}
			} catch (e) {
				console.error('获取用户信息失败', e)
			}
		},
		async loadStats() {
			try {
				const res = await this.$API.wms.order.stats.get()
				if (res.code === 200 && res.data) {
					this.stats = res.data
				}
			} catch (e) {
				console.error('获取统计失败', e)
			}
		},
		goPage(url) {
			if (url === '/pages/admin/order/list' || url === '/pages/admin/stock/list') {
				uni.reLaunch({ url })
				return
			}
			uni.navigateTo({ url })
		},
		handleLogout() {
			uni.showModal({
				title: '提示',
				content: '确定退出登录吗？',
				success: async (res) => {
					if (res.confirm) {
						try {
							await this.$API.login.logout.delete()
						} catch (e) {
							console.error('退出登录失败', e)
						}
						this.$TOOL.data.remove('USER_INFO')
						removeToken()
						this.userInfo = {}
						uni.showToast({ title: '已退出登录', icon: 'success' })
						setTimeout(() => {
							uni.redirectTo({ url: '/pages/account/login/index' })
						}, 1500)
					}
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #F1F5F9;
}

.header {
	position: relative;
	padding-bottom: 32rpx;

	.header-bg {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		height: 320rpx;
		background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 50%, #60A5FA 100%);
		border-radius: 0 0 60rpx 60rpx;
	}

	.header-content {
		position: relative;
		z-index: 1;
		padding: 80rpx 32rpx 0;
	}
}

.user-info {
	display: flex;
	align-items: center;
	gap: 24rpx;
	padding: 24rpx;
	background: rgba(255, 255, 255, 0.15);
	border-radius: 24rpx;
	margin-bottom: 24rpx;

	.avatar {
		width: 108rpx;
		height: 108rpx;
		background: linear-gradient(135deg, #fff 0%, #E0E7FF 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);

		.avatar-text {
			font-size: 44rpx;
			font-weight: 700;
			color: #3B82F6;
		}
	}

	.info {
		flex: 1;

		.name {
			font-size: 36rpx;
			font-weight: 700;
			color: #fff;
			display: block;
			margin-bottom: 8rpx;
		}

		.badge {
			display: inline-block;
			background: rgba(245, 158, 11, 0.9);
			padding: 6rpx 16rpx;
			border-radius: 20rpx;

			.badge-text {
				font-size: 22rpx;
				font-weight: 600;
				color: #fff;
			}
		}
	}
}

.stats {
	display: flex;
	align-items: center;
	background: #fff;
	border-radius: 20rpx;
	padding: 24rpx 16rpx;
	box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);

	.stat-item {
		flex: 1;
		text-align: center;

		.stat-value {
			font-size: 36rpx;
			font-weight: 700;
			color: #1E293B;
			display: block;
			margin-bottom: 4rpx;
		}

		.stat-label {
			font-size: 22rpx;
			color: #64748B;
		}
	}

	.stat-divider {
		width: 2rpx;
		height: 48rpx;
		background: #E2E8F0;
	}
}

.menu-section {
	padding: 0 32rpx;
	margin-top: 24rpx;
}

.menu-card {
	background: #fff;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

	.menu-item {
		display: flex;
		align-items: center;
		padding: 28rpx 24rpx;

		.menu-icon {
			width: 48rpx;
			height: 48rpx;
			border-radius: 14rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-right: 20rpx;
		}

		.menu-icon-primary { background: rgba(59, 130, 246, 0.1); }
		.menu-icon-secondary { background: rgba(139, 92, 246, 0.1); }
		.menu-icon-success { background: rgba(16, 185, 129, 0.1); }
		.menu-icon-warning { background: rgba(245, 158, 11, 0.1); }
		.menu-icon-info { background: rgba(14, 165, 233, 0.1); }
		.menu-icon-danger { background: rgba(239, 68, 68, 0.1); }

		.menu-label {
			flex: 1;
			font-size: 28rpx;
			font-weight: 500;
			color: #1E293B;

			&.logout {
				color: #EF4444;
			}
		}
	}

	.menu-divider {
		height: 2rpx;
		background: #F1F5F9;
		margin: 0 24rpx;
	}
}
</style>
