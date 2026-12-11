<template>
	<view class="page">
		<view class="header">
			<view class="header-content">
				<view class="header-top">
					<view class="back-btn"></view>
					<text class="header-title">工作台</text>
					<view class="header-badge">
						<uv-icon name="bell" size="20" color="#fff"></uv-icon>
						<view class="badge-dot" v-if="stats.pendingOrders > 0"></view>
					</view>
				</view>
			</view>
		</view>

		<view class="stats-container">
			<view class="stats">
				<view class="stat-card stat-primary">
					<view class="stat-icon">
						<uv-icon name="file-text" size="22" color="#fff"></uv-icon>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.todayOrders }}</text>
						<text class="stat-label">今日订单</text>
					</view>
				</view>
				<view class="stat-card stat-warning">
					<view class="stat-icon">
						<uv-icon name="clock" size="22" color="#fff"></uv-icon>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.pendingOrders }}</text>
						<text class="stat-label">待处理</text>
					</view>
				</view>
				<view class="stat-card stat-danger">
					<view class="stat-icon">
						<uv-icon name="info-circle" size="22" color="#fff"></uv-icon>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.lowStock }}</text>
						<text class="stat-label">库存预警</text>
					</view>
				</view>
			</view>
		</view>

		<view class="menu-section">
			<view class="section-header">
				<text class="section-title">快捷操作</text>
			</view>
			<view class="menu-grid">
				<view class="menu-item" @click="goPage('/pages/admin/order/list?status=0')">
					<view class="menu-icon-wrap menu-icon-primary">
						<uv-icon name="list" size="20" color="#3B82F6"></uv-icon>
					</view>
					<text class="menu-label">待处理订单</text>
					<view class="menu-count" v-if="stats.pendingOrders > 0">
						<text class="count-text">{{ stats.pendingOrders }}</text>
					</view>
				</view>
				<view class="menu-item" @click="goPage('/pages/admin/stock/list')">
					<view class="menu-icon-wrap menu-icon-secondary">
						<uv-icon name="bag" size="20" color="#8B5CF6"></uv-icon>
					</view>
					<text class="menu-label">库存管理</text>
				</view>
				<view class="menu-item" @click="goPage('/pages/admin/stock/inbound')">
					<view class="menu-icon-wrap menu-icon-success">
						<uv-icon name="download" size="20" color="#10B981"></uv-icon>
					</view>
					<text class="menu-label">入库</text>
				</view>
				<view class="menu-item" @click="goPage('/pages/admin/stock/outbound')">
					<view class="menu-icon-wrap menu-icon-warning">
						<uv-icon name="arrow-up" size="20" color="#F59E0B"></uv-icon>
					</view>
					<text class="menu-label">出库</text>
				</view>
				<view class="menu-item" @click="goPage('/pages/admin/product/list')">
					<view class="menu-icon-wrap menu-icon-info">
						<uv-icon name="bag" size="20" color="#0EA5E9"></uv-icon>
					</view>
					<text class="menu-label">商品管理</text>
				</view>
				<view class="menu-item" @click="goPage('/pages/admin/order/list')">
					<view class="menu-icon-wrap menu-icon-accent">
						<uv-icon name="file-text" size="20" color="#EC4899"></uv-icon>
					</view>
					<text class="menu-label">全部订单</text>
				</view>
			</view>
		</view>

		<view class="orders-section">
			<view class="section-header">
				<text class="section-title">最近订单</text>
			</view>
			<view class="orders" v-if="recentOrders.length > 0">
				<view class="order" v-for="item in recentOrders" :key="item.id" @click="goOrderDetail(item)">
					<view class="order-left">
						<text class="order-customer">{{ item.customerName || '客户' }}</text>
						<text class="order-time">{{ item.createTime }}</text>
					</view>
					<view class="order-right">
						<text class="order-amount">¥{{ item.totalAmount }}</text>
						<view class="order-status" :class="getStatusClass(item.status)">
							<text class="status-text">{{ getStatusText(item.status) }}</text>
						</view>
					</view>
				</view>
			</view>
			<view class="empty" v-else>
				<view class="empty-icon">
					<uv-icon name="empty-data" size="48" color="#94A3B8"></uv-icon>
				</view>
				<text class="empty-text">暂无订单</text>
			</view>
		</view>

		<tabbar ref="tabbar" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			stats: {
				todayOrders: 0,
				pendingOrders: 0,
				lowStock: 0
			},
			recentOrders: []
		}
	},
	onLoad() {
		this.loadData()
	},
	onShow() {
		this.$nextTick(() => this.$refs.tabbar?.init())
	},
	onPullDownRefresh() {
		this.loadData().then(() => uni.stopPullDownRefresh())
	},
	methods: {
		async loadData() {
			await Promise.all([
				this.getStats(),
				this.getRecentOrders()
			])
		},
		async getStats() {
			try {
				const res = await this.$API.wms.order.stats.get()
				if (res.code === 200 && res.data) {
					this.stats = res.data
				}
			} catch (e) {
				console.error('获取统计失败', e)
			}
		},
		async getRecentOrders() {
			try {
				const res = await this.$API.wms.order.page.get({ pageNumber: 1, pageSize: 5 })
				if (res.code === 200) {
					this.recentOrders = res.data?.records || []
				}
			} catch (e) {
				console.error('获取订单失败', e)
			}
		},
		getStatusText(status) {
			const map = {
				0: '待处理',
				1: '已确认',
				2: '已完成',
				3: '已取消'
			}
			return map[status] || '未知'
		},
		getStatusClass(status) {
			const map = {
				0: 'pending',
				1: 'processing',
				2: 'completed',
				3: 'cancelled'
			}
			return map[status] || 'pending'
		},
		goPage(url) {
			uni.navigateTo({ url })
		},
		goOrderDetail(item) {
			uni.navigateTo({ url: `/pages/admin/order/detail?id=${item.id}` })
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #F8FAFC;
	padding-bottom: 40rpx;
}

.header {
	background: linear-gradient(135deg, #1E40AF 0%, #3B82F6 100%);
	padding: 60rpx 32rpx 40rpx;

	.header-content {
		.header-top {
			display: flex;
			justify-content: space-between;
			align-items: center;
		}

		.back-btn {
			width: 56rpx;
			height: 56rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			background: rgba(255, 255, 255, 0.15);
			border-radius: 50%;
		}

		.header-title {
			font-size: 34rpx;
			font-weight: 600;
			color: #fff;
		}

		.header-badge {
			width: 56rpx;
			height: 56rpx;
			background: rgba(255, 255, 255, 0.2);
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
			position: relative;

			.badge-dot {
				position: absolute;
				top: 10rpx;
				right: 10rpx;
				width: 16rpx;
				height: 16rpx;
				background: #EF4444;
				border-radius: 50%;
			}
		}
	}
}

.stats-container {
	padding: 0 32rpx;
	margin-top: -20rpx;
	margin-bottom: 32rpx;
}

.stats {
	display: flex;
	gap: 16rpx;

	.stat-card {
		flex: 1;
		padding: 20rpx 16rpx;
		border-radius: 16rpx;
		background: #fff;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

		.stat-icon {
			width: 44rpx;
			height: 44rpx;
			border-radius: 12rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			margin-bottom: 12rpx;
		}

		.stat-content {
			.stat-value {
				font-size: 36rpx;
				font-weight: 700;
				color: #1E293B;
				display: block;
				margin-bottom: 4rpx;
				line-height: 1;
			}

			.stat-label {
				font-size: 22rpx;
				color: #64748B;
			}
		}

		&.stat-primary {
			.stat-icon { background: #3B82F6; }
		}

		&.stat-warning {
			.stat-icon { background: #F59E0B; }
		}

		&.stat-danger {
			.stat-icon { background: #EF4444; }
		}
	}
}

.menu-section {
	padding: 0 32rpx;
	margin-bottom: 32rpx;
}

.section-header {
	margin-bottom: 16rpx;

	.section-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #1E293B;
	}
}

.menu-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 16rpx;

	.menu-item {
		background: #fff;
		padding: 24rpx 16rpx;
		border-radius: 16rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 12rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
		position: relative;

		.menu-icon-wrap {
			width: 52rpx;
			height: 52rpx;
			border-radius: 14rpx;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		.menu-icon-primary { background: rgba(59, 130, 246, 0.1); }
		.menu-icon-secondary { background: rgba(139, 92, 246, 0.1); }
		.menu-icon-success { background: rgba(16, 185, 129, 0.1); }
		.menu-icon-warning { background: rgba(245, 158, 11, 0.1); }
		.menu-icon-info { background: rgba(14, 165, 233, 0.1); }
		.menu-icon-accent { background: rgba(236, 72, 153, 0.1); }

		.menu-label {
			font-size: 24rpx;
			font-weight: 500;
			color: #1E293B;
			text-align: center;
		}

		.menu-count {
			position: absolute;
			top: 12rpx;
			right: 12rpx;
			background: #EF4444;
			padding: 4rpx 10rpx;
			border-radius: 8rpx;

			.count-text {
				font-size: 20rpx;
				font-weight: 600;
				color: #fff;
			}
		}
	}
}

.orders-section {
	padding: 0 32rpx;
}

.orders {
	.order {
		background: #fff;
		display: flex;
		justify-content: space-between;
		padding: 24rpx 20rpx;
		margin-bottom: 16rpx;
		border-radius: 16rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

		.order-left {
			.order-customer {
				font-size: 28rpx;
				font-weight: 600;
				color: #1E293B;
				display: block;
				margin-bottom: 8rpx;
			}

			.order-time {
				font-size: 22rpx;
				color: #64748B;
			}
		}

		.order-right {
			text-align: right;

			.order-amount {
				font-size: 28rpx;
				font-weight: 700;
				color: #EF4444;
				display: block;
				margin-bottom: 8rpx;
			}

			.order-status {
				display: inline-flex;
				padding: 6rpx 14rpx;
				border-radius: 8rpx;

				.status-text {
					font-size: 22rpx;
					font-weight: 500;
				}

				&.pending {
					background: rgba(245, 158, 11, 0.1);
					.status-text { color: #F59E0B; }
				}
				&.processing {
					background: rgba(14, 165, 233, 0.1);
					.status-text { color: #0EA5E9; }
				}
				&.completed {
					background: rgba(16, 185, 129, 0.1);
					.status-text { color: #10B981; }
				}
				&.cancelled {
					background: rgba(148, 163, 184, 0.1);
					.status-text { color: #64748B; }
				}
			}
		}
	}
}

.empty {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 60rpx 0;

	.empty-icon {
		width: 120rpx;
		height: 120rpx;
		background: #F1F5F9;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 24rpx;
	}

	.empty-text {
		font-size: 28rpx;
		color: #64748B;
	}
}
</style>
