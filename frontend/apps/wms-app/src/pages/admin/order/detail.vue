<template>
	<view class="order-detail-page">
		<view class="status-card" :class="getStatusClass(order.status)">
			<view class="status-icon">
				<uv-icon :name="getStatusIcon(order.status)" size="36" color="#fff"></uv-icon>
			</view>
			<view class="status-info">
				<text class="status-text">{{ getStatusText(order.status) }}</text>
				<text class="status-desc">{{ getStatusDesc(order.status) }}</text>
			</view>
		</view>

		<view class="customer-section">
			<view class="section-title">客户信息</view>
			<view class="customer-info">
				<view class="info-row">
					<text class="info-label">客户</text>
					<text class="info-value">{{ order.customerName || '—' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">电话</text>
					<text class="info-value phone" @click="callPhone(order.customerPhone)">{{ order.customerPhone || '—' }}</text>
				</view>
				<view class="info-row">
					<text class="info-label">地址</text>
					<text class="info-value">{{ order.customerAddress || '—' }}</text>
				</view>
			</view>
		</view>

		<view class="products-section">
			<view class="section-title">商品清单</view>
			<view class="product-item" v-for="item in order.products" :key="item.productId">
				<view class="product-image">
					<uv-image :src="getProductImage(item)" width="120rpx" height="120rpx" mode="aspectFill" radius="12rpx"></uv-image>
				</view>
				<view class="product-info">
					<text class="product-name">{{ item.productName }}</text>
					<text class="product-spec">{{ item.productSpec || '—' }}</text>
					<view class="product-bottom">
						<text class="product-price">¥{{ item.price }}</text>
						<text class="product-qty">x{{ item.quantity }}</text>
					</view>
				</view>
			</view>
			<view class="empty" v-if="!order.products || order.products.length === 0">
				<text class="empty-text">暂无商品</text>
			</view>
		</view>

		<view class="info-section">
			<view class="info-row">
				<text class="info-label">订单编号</text>
				<text class="info-value">{{ order.orderNo }}</text>
			</view>
			<view class="info-row">
				<text class="info-label">下单时间</text>
				<text class="info-value">{{ order.createTime }}</text>
			</view>
			<view class="info-row" v-if="order.remark">
				<text class="info-label">备注</text>
				<text class="info-value">{{ order.remark }}</text>
			</view>
			<view class="info-row total">
				<text class="info-label">订单总额</text>
				<text class="info-value price">¥{{ order.totalAmount }}</text>
			</view>
		</view>

		<view class="action-bar" v-if="order.status === 0 || order.status === 1">
			<view class="action-btn cancel" v-if="order.status === 0" @click="handleCancel">
				<text class="btn-text">取消订单</text>
			</view>
			<view class="action-btn confirm" v-if="order.status === 0" @click="handleConfirm">
				<text class="btn-text">确认接单</text>
			</view>
			<view class="action-btn complete" v-if="order.status === 1" @click="handleComplete">
				<text class="btn-text">标记完成</text>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=stationery%20product&image_size=square',
			orderId: null,
			order: {
				status: 0,
				products: []
			}
		}
	},
	onLoad(options) {
		this.orderId = options.id
		this.loadDetail()
	},
	methods: {
		getProductImage(item) {
			if (item.productImage) {
				return this.$FILTER.imgUrlFilter(item.productImage)
			}
			return this.defaultImage
		},
		async loadDetail() {
			try {
				const res = await this.$API.wms.order.detail.get(this.orderId)
				if (res.code === 200) {
					this.order = res.data || { status: 0, products: [] }
				}
			} catch (e) {
				console.error('加载订单详情失败', e)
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
		getStatusDesc(status) {
			const map = {
				0: '请确认订单并开始备货',
				1: '备货完成后请标记订单完成',
				2: '订单已完成',
				3: '订单已取消'
			}
			return map[status] || ''
		},
		getStatusIcon(status) {
			const map = {
				0: 'clock',
				1: 'checkmark',
				2: 'checkmark',
				3: 'close'
			}
			return map[status] || 'file-text'
		},
		callPhone(phone) {
			if (phone) {
				uni.makePhoneCall({ phoneNumber: phone })
			}
		},
		async handleConfirm() {
			uni.showModal({
				title: '确认接单',
				content: '确定接单并开始备货吗？',
				success: async (res) => {
					if (res.confirm) {
						try {
							const result = await this.$API.wms.order.confirm.post(this.orderId)
							if (result.code === 200) {
								uni.showToast({ title: '已接单', icon: 'success' })
								this.loadDetail()
							}
						} catch (e) {
							uni.showToast({ title: '操作失败', icon: 'none' })
						}
					}
				}
			})
		},
		async handleComplete() {
			uni.showModal({
				title: '标记完成',
				content: '确定订单已完成出库吗？',
				success: async (res) => {
					if (res.confirm) {
						try {
							const result = await this.$API.wms.order.complete.post(this.orderId)
							if (result.code === 200) {
								uni.showToast({ title: '订单已完成', icon: 'success' })
								this.loadDetail()
							}
						} catch (e) {
							uni.showToast({ title: '操作失败', icon: 'none' })
						}
					}
				}
			})
		},
		async handleCancel() {
			uni.showModal({
				title: '取消订单',
				content: '确定取消该订单吗？',
				success: async (res) => {
					if (res.confirm) {
						try {
							const result = await this.$API.wms.order.cancel.post(this.orderId)
							if (result.code === 200) {
								uni.showToast({ title: '已取消', icon: 'success' })
								this.loadDetail()
							}
						} catch (e) {
							uni.showToast({ title: '操作失败', icon: 'none' })
						}
					}
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.order-detail-page {
	min-height: 100vh;
	background: #f8fafc;
	padding-bottom: 160rpx;
}

.status-card {
	display: flex;
	align-items: center;
	padding: 40rpx 32rpx;
	gap: 24rpx;

	&.pending { background: linear-gradient(135deg, #f59e0b, #d97706); }
	&.processing { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
	&.completed { background: linear-gradient(135deg, #10b981, #059669); }
	&.cancelled { background: linear-gradient(135deg, #6b7280, #4b5563); }

	.status-icon {
		width: 80rpx;
		height: 80rpx;
		background: rgba(255, 255, 255, 0.2);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.status-info {
		.status-text {
			font-size: 36rpx;
			font-weight: 700;
			color: #fff;
			display: block;
			margin-bottom: 8rpx;
		}

		.status-desc {
			font-size: 26rpx;
			color: rgba(255, 255, 255, 0.8);
		}
	}
}

.customer-section {
	background: #fff;
	padding: 32rpx;
	margin-bottom: 20rpx;

	.section-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2937;
		margin-bottom: 20rpx;
	}

	.customer-info {
		.info-row {
			display: flex;
			margin-bottom: 16rpx;

			&:last-child { margin-bottom: 0; }

			.info-label {
				width: 100rpx;
				font-size: 26rpx;
				color: #9ca3af;
				flex-shrink: 0;
			}

			.info-value {
				flex: 1;
				font-size: 26rpx;
				color: #1f2937;

				&.phone {
					color: #3b82f6;
					text-decoration: underline;
				}
			}
		}
	}
}

.products-section {
	background: #fff;
	padding: 32rpx;
	margin-bottom: 20rpx;

	.section-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2937;
		margin-bottom: 24rpx;
	}

	.product-item {
		display: flex;
		align-items: center;
		margin-bottom: 24rpx;

		&:last-child { margin-bottom: 0; }

		.product-image {
			flex-shrink: 0;
			margin-right: 20rpx;
		}

		.product-info {
			flex: 1;

			.product-name {
				font-size: 28rpx;
				font-weight: 500;
				color: #1f2937;
				display: block;
				margin-bottom: 8rpx;
			}

			.product-spec {
				font-size: 22rpx;
				color: #9ca3af;
				display: block;
				margin-bottom: 8rpx;
			}

			.product-bottom {
				display: flex;
				justify-content: space-between;

				.product-price {
					font-size: 28rpx;
					font-weight: 600;
					color: #ef4444;
				}

				.product-qty {
					font-size: 24rpx;
					color: #9ca3af;
				}
			}
		}
	}

	.empty {
		padding: 40rpx 0;
		text-align: center;

		.empty-text {
			font-size: 26rpx;
			color: #9ca3af;
		}
	}
}

.info-section {
	background: #fff;
	padding: 32rpx;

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

			&.price {
				font-size: 32rpx;
				font-weight: 700;
				color: #ef4444;
			}
		}

		&.total {
			border-top: 1rpx solid #f3f4f6;
			padding-top: 24rpx;
			margin-top: 8rpx;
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
		padding: 28rpx 0;
		border-radius: 16rpx;
		text-align: center;

		&.cancel {
			background: #f3f4f6;
			.btn-text { color: #6b7280; }
		}

		&.confirm {
			background: linear-gradient(135deg, #3b82f6, #1d4ed8);
			.btn-text { color: #fff; }
		}

		&.complete {
			background: linear-gradient(135deg, #10b981, #059669);
			.btn-text { color: #fff; }
		}

		.btn-text {
			font-size: 30rpx;
			font-weight: 600;
		}
	}
}
</style>
