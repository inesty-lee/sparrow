<template>
	<view class="stock-detail-page">
		<view class="product-header">
			<view class="product-info">
				<text class="product-name">{{ stock.productName || '加载中...' }}</text>
				<text class="product-code">{{ stock.productCode || '—' }}</text>
			</view>
			<view class="stock-qty" :class="getStockClass(stock.quantity)">
				<text class="qty-num">{{ stock.quantity || 0 }}</text>
				<text class="qty-label">当前库存</text>
			</view>
		</view>

		<view class="info-section">
			<view class="info-row">
				<text class="info-label">所属仓库</text>
				<text class="info-value">{{ stock.warehouseName || '—' }}</text>
			</view>
			<view class="info-row">
				<text class="info-label">库位编号</text>
				<text class="info-value">{{ stock.locationName || '—' }}</text>
			</view>
			<view class="info-row">
				<text class="info-label">预警值</text>
				<text class="info-value">{{ stock.alertQuantity || 0 }}</text>
			</view>
			<view class="info-row">
				<text class="info-label">更新时间</text>
				<text class="info-value">{{ stock.updateTime || '—' }}</text>
			</view>
		</view>

		<view class="record-section">
			<view class="section-title">库存流水</view>
			<view class="record-list" v-if="records.length > 0">
				<view class="record-item" v-for="item in records" :key="item.id">
					<view class="record-icon" :class="item.type">
						<uv-icon :name="item.type === 'in' ? 'arrow-down' : 'arrow-up'" size="18" color="#fff"></uv-icon>
					</view>
					<view class="record-content">
						<view class="record-header">
							<text class="record-type">{{ item.type === 'in' ? '入库' : '出库' }}</text>
							<text class="record-qty" :class="item.type">{{ item.type === 'in' ? '+' : '-' }}{{ item.quantity }}</text>
						</view>
						<text class="record-time">{{ item.createTime }}</text>
					</view>
				</view>
			</view>
			<view class="empty-records" v-else>
				<text class="empty-text">暂无流水记录</text>
			</view>
		</view>

		<view class="action-bar">
			<view class="action-btn inbound" @click="goInbound">
				<uv-icon name="arrow-down" size="22" color="#fff"></uv-icon>
				<text class="btn-text">入库</text>
			</view>
			<view class="action-btn outbound" @click="goOutbound">
				<uv-icon name="arrow-up" size="22" color="#fff"></uv-icon>
				<text class="btn-text">出库</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			stockId: null,
			stock: {},
			records: []
		}
	},
	onLoad(options) {
		this.stockId = options.id
		this.loadData()
	},
	methods: {
		async loadData() {
			await Promise.all([
				this.getStockDetail(),
				this.getRecords()
			])
		},
		async getStockDetail() {
			try {
				const res = await this.$API.wms.stock.detail.get(this.stockId)
				if (res.code === 200) {
					this.stock = res.data || {}
				}
			} catch (e) {
				console.error('获取库存详情失败', e)
			}
		},
		async getRecords() {
			try {
				const res = await this.$API.wms.stock.record.get({ stockId: this.stockId })
				if (res.code === 200) {
					this.records = res.data?.records || []
				}
			} catch (e) {
				console.error('获取流水失败', e)
			}
		},
		getStockClass(quantity) {
			if (quantity <= 0) return 'out'
			if (quantity < 10) return 'low'
			return 'normal'
		},
		goInbound() {
			uni.navigateTo({ url: `/pages/admin/stock/inbound?stockId=${this.stockId}` })
		},
		goOutbound() {
			uni.navigateTo({ url: `/pages/admin/stock/outbound?stockId=${this.stockId}` })
		}
	}
}
</script>

<style lang="scss" scoped>
.stock-detail-page {
	min-height: 100vh;
	background: #f8fafc;
	padding-bottom: 160rpx;
}

.product-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	background: #fff;
	padding: 32rpx;
	margin-bottom: 20rpx;

	.product-info {
		flex: 1;

		.product-name {
			font-size: 34rpx;
			font-weight: 700;
			color: #1f2937;
			display: block;
			margin-bottom: 8rpx;
		}

		.product-code {
			font-size: 26rpx;
			color: #9ca3af;
		}
	}

	.stock-qty {
		text-align: center;
		padding: 20rpx 32rpx;
		background: #f0fdf4;
		border-radius: 20rpx;

		&.low { background: #fef3c7; }
		&.out { background: #fee2e2; }

		.qty-num {
			font-size: 48rpx;
			font-weight: 700;
			color: #10b981;
			display: block;
		}

		&.low .qty-num { color: #f59e0b; }
		&.out .qty-num { color: #ef4444; }

		.qty-label {
			font-size: 24rpx;
			color: #6b7280;
		}
	}
}

.info-section {
	background: #fff;
	padding: 32rpx;
	margin-bottom: 20rpx;

	.info-row {
		display: flex;
		justify-content: space-between;
		padding: 16rpx 0;

		.info-label {
			font-size: 28rpx;
			color: #6b7280;
		}

		.info-value {
			font-size: 28rpx;
			color: #1f2937;
		}
	}
}

.record-section {
	background: #fff;
	padding: 32rpx;

	.section-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2937;
		margin-bottom: 24rpx;
	}

	.record-list {
		.record-item {
			display: flex;
			align-items: center;
			gap: 20rpx;
			margin-bottom: 20rpx;

			.record-icon {
				width: 56rpx;
				height: 56rpx;
				border-radius: 50%;
				display: flex;
				align-items: center;
				justify-content: center;

				&.in { background: linear-gradient(135deg, #10b981, #059669); }
				&.out { background: linear-gradient(135deg, #f59e0b, #d97706); }
			}

			.record-content {
				flex: 1;

				.record-header {
					display: flex;
					justify-content: space-between;
					margin-bottom: 8rpx;

					.record-type {
						font-size: 28rpx;
						font-weight: 500;
						color: #1f2937;
					}

					.record-qty {
						font-size: 28rpx;
						font-weight: 700;

						&.in { color: #10b981; }
						&.out { color: #f59e0b; }
					}
				}

				.record-time {
					font-size: 24rpx;
					color: #9ca3af;
				}
			}
		}
	}

	.empty-records {
		padding: 40rpx;
		text-align: center;

		.empty-text {
			font-size: 26rpx;
			color: #9ca3af;
		}
	}
}

.action-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background: #fff;
	padding: 24rpx 32rpx;
	display: flex;
	gap: 20rpx;
	box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.06);

	.action-btn {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		padding: 28rpx 0;
		border-radius: 16rpx;

		&.inbound { background: linear-gradient(135deg, #10b981, #059669); }
		&.outbound { background: linear-gradient(135deg, #f59e0b, #d97706); }

		.btn-text {
			font-size: 30rpx;
			font-weight: 600;
			color: #fff;
		}
	}
}
</style>
