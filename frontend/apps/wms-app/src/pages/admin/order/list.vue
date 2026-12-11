<template>
	<view class="order-list-page">
		<scroll-view scroll-x class="status-tabs">
			<view class="tabs-track">
				<view class="tab-item" :class="{'active': currentStatus === ''}" @click="currentStatus = ''">全部</view>
				<view class="tab-item" :class="{'active': currentStatus === 0}" @click="currentStatus = 0">待处理</view>
				<view class="tab-item" :class="{'active': currentStatus === 1}" @click="currentStatus = 1">已确认</view>
				<view class="tab-item" :class="{'active': currentStatus === 2}" @click="currentStatus = 2">已完成</view>
			</view>
		</scroll-view>

		<view class="order-list" v-if="orders.length > 0">
			<view class="order-card" v-for="item in orders" :key="item.id" @click="goDetail(item)">
				<view class="order-header">
					<view class="order-no-wrap">
						<text class="order-no">{{ item.orderNo }}</text>
						<view class="order-status" :class="getStatusClass(item.status)">{{ getStatusText(item.status) }}</view>
					</view>
					<text class="order-time">{{ item.createTime }}</text>
				</view>
				<view class="order-customer">
					<uv-icon name="account" size="16" color="#9ca3af"></uv-icon>
					<text class="customer-name">{{ item.customerName || '—' }}</text>
					<text class="customer-phone">{{ item.customerPhone || '—' }}</text>
				</view>
				<view class="order-footer">
					<text class="order-count">共{{ item.totalCount || 0 }}件商品</text>
					<text class="order-amount">¥{{ item.totalAmount }}</text>
				</view>
			</view>
		</view>

		<view class="empty-state" v-else-if="!loading">
			<uv-icon name="empty-data" size="64" color="#d1d5db"></uv-icon>
			<text class="empty-text">暂无订单</text>
		</view>

		<uv-loadmore :status="loadStatus" />

		<tabbar ref="tabbar" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			currentStatus: '',
			orders: [],
			loading: false,
			loadStatus: 'loadmore',
			pageNum: 1,
			pageSize: 10
		}
	},
	onLoad(options) {
		if (options.status !== undefined && options.status !== '') {
			this.currentStatus = parseInt(options.status)
		}
		this.loadOrders()
	},
	onShow() {
		this.$nextTick(() => this.$refs.tabbar?.init())
	},
	onPullDownRefresh() {
		this.pageNum = 1
		this.orders = []
		this.loadOrders().then(() => uni.stopPullDownRefresh())
	},
	onReachBottom() {
		if (this.loadStatus !== 'nomore') {
			this.pageNum++
			this.loadOrders()
		}
	},
	watch: {
		currentStatus() {
			this.pageNum = 1
			this.orders = []
			this.loadOrders()
		}
	},
	methods: {
		async loadOrders() {
			this.loading = true
			this.loadStatus = 'loading'
			try {
				const params = {
					pageNumber: this.pageNum,
					pageSize: this.pageSize
				}
				if (this.currentStatus !== '') {
					params.status = this.currentStatus
				}
				const res = await this.$API.wms.order.list.get(params)
				if (res.code === 200) {
					const records = res.data?.records || []
					if (this.pageNum === 1) {
						this.orders = records
					} else {
						this.orders = [...this.orders, ...records]
					}
					this.loadStatus = records.length < this.pageSize ? 'nomore' : 'loadmore'
				}
			} catch (e) {
				console.error('加载订单失败', e)
				this.loadStatus = 'loadmore'
			}
			this.loading = false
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
		goDetail(item) {
			uni.navigateTo({ url: `/pages/admin/order/detail?id=${item.id}` })
		}
	}
}
</script>

<style lang="scss" scoped>
.order-list-page {
	min-height: 100vh;
	background: #f8fafc;
	padding-bottom: 40rpx;
}

.status-tabs {
	background: #fff;
	border-bottom: 1rpx solid #f3f4f6;
	white-space: nowrap;

	.tabs-track {
		display: inline-flex;
		padding: 24rpx 32rpx;
		gap: 32rpx;
	}

	.tab-item {
		font-size: 28rpx;
		color: #6b7280;
		padding-bottom: 8rpx;
		border-bottom: 4rpx solid transparent;

		&.active {
			color: #3b82f6;
			font-weight: 600;
			border-bottom-color: #3b82f6;
		}
	}
}

.order-list {
	padding: 24rpx 32rpx;

	.order-card {
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

		.order-header {
			margin-bottom: 16rpx;

			.order-no-wrap {
				display: flex;
				align-items: center;
				gap: 16rpx;
				margin-bottom: 8rpx;

				.order-no {
					font-size: 28rpx;
					font-weight: 600;
					color: #1f2937;
				}

				.order-status {
					padding: 6rpx 16rpx;
					border-radius: 8rpx;
					font-size: 22rpx;

					&.pending { background: #fef3c7; color: #f59e0b; }
					&.processing { background: #dbeafe; color: #3b82f6; }
					&.completed { background: #d1fae5; color: #10b981; }
					&.cancelled { background: #f3f4f6; color: #9ca3af; }
				}
			}

			.order-time {
				font-size: 24rpx;
				color: #9ca3af;
			}
		}

		.order-customer {
			display: flex;
			align-items: center;
			gap: 12rpx;
			margin-bottom: 16rpx;
			padding: 16rpx;
			background: #f8fafc;
			border-radius: 12rpx;

			.customer-name {
				font-size: 26rpx;
				font-weight: 500;
				color: #1f2937;
			}

			.customer-phone {
				font-size: 24rpx;
				color: #6b7280;
			}
		}

		.order-footer {
			display: flex;
			justify-content: space-between;
			align-items: center;

			.order-count {
				font-size: 24rpx;
				color: #9ca3af;
			}

			.order-amount {
				font-size: 32rpx;
				font-weight: 700;
				color: #ef4444;
			}
		}
	}
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 120rpx 0;

	.empty-text {
		font-size: 28rpx;
		color: #9ca3af;
		margin-top: 20rpx;
	}
}
</style>
