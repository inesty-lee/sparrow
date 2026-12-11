<template>
	<view class="detail-page">
		<view class="product-header">
			<view class="product-image">
				<uv-image :src="stockInfo.productImage || defaultImage" width="100%" height="100%" mode="aspectFill" radius="24rpx"></uv-image>
			</view>
			<view class="product-info">
				<text class="product-name">{{ stockInfo.productName || '加载中...' }}</text>
				<text class="product-code">{{ stockInfo.productCode || '—' }}</text>
				<view class="product-price">
					<text class="price-symbol">¥</text>
					<text class="price-value">{{ stockInfo.price || '0.00' }}</text>
				</view>
			</view>
		</view>

		<view class="stock-overview">
			<view class="overview-item main">
				<view class="overview-icon">
					<uv-icon name="bag" size="28" color="#fff"></uv-icon>
				</view>
				<view class="overview-body">
					<text class="overview-value">{{ stockInfo.quantity || 0 }}</text>
					<text class="overview-label">当前库存</text>
				</view>
				<view class="stock-status" :class="getStockClass(stockInfo.quantity)">
					{{ getStockText(stockInfo.quantity) }}
				</view>
			</view>
			<view class="overview-item">
				<view class="overview-icon sub">
					<uv-icon name="bell" size="24" color="#fff"></uv-icon>
				</view>
				<view class="overview-body">
					<text class="overview-value small">{{ stockInfo.alertQuantity || 0 }}</text>
					<text class="overview-label">预警值</text>
				</view>
			</view>
		</view>

		<view class="info-section">
			<view class="section-title">库存信息</view>
			<view class="info-grid">
				<view class="info-item">
					<view class="info-icon blue">
						<uv-icon name="home" size="20" color="#fff"></uv-icon>
					</view>
					<view class="info-content">
						<text class="info-label">所属仓库</text>
						<text class="info-value">{{ stockInfo.warehouseName || '—' }}</text>
					</view>
				</view>
				<view class="info-item">
					<view class="info-icon purple">
						<uv-icon name="map" size="20" color="#fff"></uv-icon>
					</view>
					<view class="info-content">
						<text class="info-label">库位编号</text>
						<text class="info-value">{{ stockInfo.locationName || '—' }}</text>
					</view>
				</view>
				<view class="info-item">
					<view class="info-icon green">
						<uv-icon name="calendar" size="20" color="#fff"></uv-icon>
					</view>
					<view class="info-content">
						<text class="info-label">更新时间</text>
						<text class="info-value">{{ stockInfo.updateTime || '—' }}</text>
					</view>
				</view>
				<view class="info-item">
					<view class="info-icon orange">
						<uv-icon name="scan" size="20" color="#fff"></uv-icon>
					</view>
					<view class="info-content">
						<text class="info-label">条码</text>
						<text class="info-value">{{ stockInfo.barcode || '—' }}</text>
					</view>
				</view>
			</view>
		</view>

		<view class="record-section">
			<view class="section-header">
				<text class="section-title">库存流水</text>
				<text class="record-count">{{ recordList.length }} 条记录</text>
			</view>

			<view class="record-list" v-if="recordList.length > 0">
				<view class="record-item" v-for="(item, idx) in recordList" :key="idx">
					<view class="record-left">
						<view class="record-icon" :class="item.type === 'in' ? 'in' : 'out'">
							<uv-icon :name="item.type === 'in' ? 'arrow-down' : 'arrow-up'" size="18" color="#fff"></uv-icon>
						</view>
						<view class="record-line" v-if="idx < recordList.length - 1"></view>
					</view>
					<view class="record-content">
						<view class="record-header">
							<text class="record-type">{{ item.type === 'in' ? '入库' : '出库' }}</text>
							<text class="record-qty" :class="item.type === 'in' ? 'in' : 'out'">
								{{ item.type === 'in' ? '+' : '-' }}{{ item.quantity }}
							</text>
						</view>
						<text class="record-time">{{ item.createTime }}</text>
						<text class="record-remark">{{ item.remark || '无备注信息' }}</text>
					</view>
				</view>
			</view>

			<view class="empty-records" v-else>
				<uv-icon name="file-text" size="48" color="#d1d5db"></uv-icon>
				<text class="empty-text">暂无流水记录</text>
			</view>
		</view>

		<view class="action-bar">
			<view class="action-btn inbound" @click="handleInbound">
				<uv-icon name="arrow-down" size="22" color="#fff"></uv-icon>
				<text class="action-text">入库</text>
			</view>
			<view class="action-btn outbound" @click="handleOutbound">
				<uv-icon name="arrow-up" size="22" color="#fff"></uv-icon>
				<text class="action-text">出库</text>
			</view>
			<view class="action-btn check" @click="handleCheck">
				<uv-icon name="checkbox-mark" size="22" color="#fff"></uv-icon>
				<text class="action-text">盘点</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			stockId: null,
			defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20product%20box%20clean&image_size=square',
			stockInfo: {},
			recordList: []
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
				this.getStockRecords()
			])
		},
		async getStockDetail() {
			try {
				const res = await this.$API.wms.stock.detail.get(this.stockId)
				if (res.code === 200) {
					this.stockInfo = res.data || {}
				}
			} catch (e) {
				console.error('获取库存详情失败', e)
			}
		},
		async getStockRecords() {
			try {
				const res = await this.$API.wms.stock.record.get({
					stockId: this.stockId,
					pageNumber: 1,
					pageSize: 20
				})
				if (res.code === 200) {
					this.recordList = res.data?.records || []
				}
			} catch (e) {
				console.error('获取库存流水失败', e)
			}
		},
		getStockClass(quantity) {
			if (quantity <= 0) return 'out'
			if (quantity < 10) return 'low'
			return 'normal'
		},
		getStockText(quantity) {
			if (quantity <= 0) return '缺货'
			if (quantity < 10) return '低库存'
			return '正常'
		},
		handleInbound() {
			uni.navigateTo({ url: `/pages/wms/inbound/index?stockId=${this.stockId}` })
		},
		handleOutbound() {
			uni.navigateTo({ url: `/pages/wms/outbound/index?stockId=${this.stockId}` })
		},
		handleCheck() {
			uni.navigateTo({ url: `/pages/wms/check/index?stockId=${this.stockId}` })
		}
	}
}
</script>

<style lang="scss" scoped>
.detail-page {
	min-height: 100vh;
	background: #f8fafc;
	padding-bottom: 160rpx;
}

.product-header {
	background: #fff;
	padding: 32rpx;
	display: flex;
	gap: 24rpx;

	.product-image {
		width: 200rpx;
		height: 200rpx;
		background: #f3f4f6;
		border-radius: 24rpx;
		overflow: hidden;
		flex-shrink: 0;
	}

	.product-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: center;

		.product-name {
			font-size: 34rpx;
			font-weight: 700;
			color: #1f2937;
			display: block;
			margin-bottom: 8rpx;
		}

		.product-code {
			font-size: 24rpx;
			color: #9ca3af;
			display: block;
			margin-bottom: 16rpx;
		}

		.product-price {
			display: flex;
			align-items: baseline;

			.price-symbol {
				font-size: 26rpx;
				font-weight: 600;
				color: #ef4444;
				margin-right: 4rpx;
			}

			.price-value {
				font-size: 40rpx;
				font-weight: 700;
				color: #ef4444;
			}
		}
	}
}

.stock-overview {
	display: flex;
	gap: 20rpx;
	padding: 24rpx 32rpx;

	.overview-item {
		flex: 1;
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx;
		display: flex;
		align-items: center;
		gap: 16rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

		&.main {
			flex: 1.5;
			background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		}

		.overview-icon {
			width: 56rpx;
			height: 56rpx;
			background: rgba(255, 255, 255, 0.2);
			border-radius: 14rpx;
			display: flex;
			align-items: center;
			justify-content: center;

			&.sub {
				background: linear-gradient(135deg, #8b5cf6, #6d28d9);
			}
		}

		.overview-body {
			flex: 1;

			.overview-value {
				font-size: 40rpx;
				font-weight: 700;
				color: #fff;
				display: block;

				&.small { font-size: 32rpx; }
			}

			.overview-label {
				font-size: 22rpx;
				color: rgba(255, 255, 255, 0.8);
			}
		}

		.stock-status {
			padding: 8rpx 20rpx;
			background: rgba(255, 255, 255, 0.2);
			border-radius: 12rpx;
			font-size: 22rpx;
			color: #fff;
		}
	}
}

.info-section {
	padding: 24rpx 32rpx;

	.section-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2937;
		margin-bottom: 20rpx;
	}

	.info-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 16rpx;

		.info-item {
			background: #fff;
			border-radius: 16rpx;
			padding: 20rpx;
			display: flex;
			align-items: center;
			gap: 16rpx;

			.info-icon {
				width: 48rpx;
				height: 48rpx;
				border-radius: 12rpx;
				display: flex;
				align-items: center;
				justify-content: center;

				&.blue { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
				&.purple { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }
				&.green { background: linear-gradient(135deg, #10b981, #059669); }
				&.orange { background: linear-gradient(135deg, #f59e0b, #d97706); }
			}

			.info-content {
				flex: 1;
				min-width: 0;

				.info-label {
					font-size: 22rpx;
					color: #9ca3af;
					display: block;
					margin-bottom: 4rpx;
				}

				.info-value {
					font-size: 26rpx;
					font-weight: 500;
					color: #1f2937;
					display: block;
					overflow: hidden;
					text-overflow: ellipsis;
					white-space: nowrap;
				}
			}
		}
	}
}

.record-section {
	padding: 24rpx 32rpx;

	.section-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;

		.section-title {
			font-size: 30rpx;
			font-weight: 600;
			color: #1f2937;
		}

		.record-count {
			font-size: 24rpx;
			color: #9ca3af;
		}
	}

	.record-list {
		.record-item {
			display: flex;
			gap: 16rpx;
			margin-bottom: 8rpx;

			.record-left {
				display: flex;
				flex-direction: column;
				align-items: center;
				width: 48rpx;

				.record-icon {
					width: 48rpx;
					height: 48rpx;
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;

					&.in { background: linear-gradient(135deg, #10b981, #059669); }
					&.out { background: linear-gradient(135deg, #f59e0b, #d97706); }
				}

				.record-line {
					width: 2rpx;
					flex: 1;
					background: #e5e7eb;
					margin-top: 8rpx;
				}
			}

			.record-content {
				flex: 1;
				background: #fff;
				border-radius: 16rpx;
				padding: 20rpx;

				.record-header {
					display: flex;
					justify-content: space-between;
					align-items: center;
					margin-bottom: 8rpx;

					.record-type {
						font-size: 26rpx;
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
					font-size: 22rpx;
					color: #9ca3af;
					display: block;
					margin-bottom: 4rpx;
				}

				.record-remark {
					font-size: 24rpx;
					color: #6b7280;
				}
			}
		}
	}

	.empty-records {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 60rpx 0;
		background: #fff;
		border-radius: 16rpx;

		.empty-text {
			font-size: 26rpx;
			color: #9ca3af;
			margin-top: 16rpx;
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
		padding: 24rpx 0;
		border-radius: 16rpx;

		&:active { transform: scale(0.96); }

		&.inbound { background: linear-gradient(135deg, #10b981, #059669); }
		&.outbound { background: linear-gradient(135deg, #f59e0b, #d97706); }
		&.check { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }

		.action-text {
			font-size: 28rpx;
			font-weight: 600;
			color: #fff;
		}
	}
}
</style>
