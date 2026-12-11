<template>
	<view class="inbound-page">
		<view class="form-section">
			<view class="form-item">
				<text class="form-label">商品</text>
				<view class="form-value" @click="selectProduct">
					<text class="value-text" :class="{'placeholder': !form.productName}">{{ form.productName || '请选择商品' }}</text>
					<uv-icon name="arrow-right" size="18" color="#9ca3af"></uv-icon>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">入库数量</text>
				<input type="number" v-model="form.quantity" placeholder="请输入数量" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">仓库</text>
				<view class="form-value" @click="selectWarehouse">
					<text class="value-text" :class="{'placeholder': !form.warehouseName}">{{ form.warehouseName || '请选择仓库' }}</text>
					<uv-icon name="arrow-right" size="18" color="#9ca3af"></uv-icon>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">库位</text>
				<input type="text" v-model="form.location" placeholder="请输入库位" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">备注</text>
				<textarea v-model="form.remark" placeholder="请输入备注（选填）" class="form-textarea"></textarea>
			</view>
		</view>

		<view class="submit-btn" @click="handleSubmit">
			<text class="btn-text">确认入库</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			form: {
				productId: '',
				productName: '',
				quantity: '',
				warehouseId: '',
				warehouseName: '',
				location: '',
				remark: ''
			}
		}
	},
	onLoad(options) {
		if (options.stockId) {
			this.loadStockInfo(options.stockId)
		}
	},
	methods: {
		async loadStockInfo(stockId) {
			try {
				const res = await this.$API.wms.stock.detail.get(stockId)
				if (res.code === 200) {
					const data = res.data || {}
					this.form.productId = data.productId
					this.form.productName = data.productName
					this.form.warehouseId = data.warehouseId
					this.form.warehouseName = data.warehouseName
					this.form.location = data.locationName
				}
			} catch (e) {
				console.error('加载库存信息失败', e)
			}
		},
		selectProduct() {
			uni.navigateTo({
				url: '/pages/admin/product/list?select=1',
				events: {
					onProductSelected: (product) => {
						this.form.productId = product.id
						this.form.productName = product.name
					}
				}
			})
		},
		selectWarehouse() {
			uni.showActionSheet({
				itemList: ['主仓库', '分仓库', '临时仓'],
				success: (res) => {
					const warehouses = ['主仓库', '分仓库', '临时仓']
					this.form.warehouseId = res.tapIndex + 1
					this.form.warehouseName = warehouses[res.tapIndex]
				}
			})
		},
		async handleSubmit() {
			if (!this.form.productId) {
				uni.showToast({ title: '请选择商品', icon: 'none' })
				return
			}
			if (!this.form.quantity || this.form.quantity <= 0) {
				uni.showToast({ title: '请输入入库数量', icon: 'none' })
				return
			}

			uni.showLoading({ title: '提交中...' })
			try {
				const res = await this.$API.wms.stock.inbound.post({
					productId: this.form.productId,
					quantity: parseInt(this.form.quantity),
					warehouseId: this.form.warehouseId,
					location: this.form.location,
					remark: this.form.remark
				})
				uni.hideLoading()

				if (res.code === 200) {
					uni.showToast({ title: '入库成功', icon: 'success' })
					setTimeout(() => {
						uni.navigateBack()
					}, 1500)
				}
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '入库失败', icon: 'none' })
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.inbound-page {
	min-height: 100vh;
	background: #f8fafc;
	padding: 24rpx 32rpx;
}

.form-section {
	background: #fff;
	border-radius: 20rpx;
	padding: 8rpx 32rpx;

	.form-item {
		padding: 28rpx 0;
		border-bottom: 1rpx solid #f3f4f6;

		&:last-child { border-bottom: none; }

		.form-label {
			font-size: 28rpx;
			color: #6b7280;
			display: block;
			margin-bottom: 16rpx;
		}

		.form-input {
			width: 100%;
			height: 80rpx;
			background: #f8fafc;
			border-radius: 12rpx;
			padding: 0 24rpx;
			font-size: 28rpx;
			color: #1f2937;
		}

		.form-textarea {
			width: 100%;
			height: 160rpx;
			background: #f8fafc;
			border-radius: 12rpx;
			padding: 20rpx 24rpx;
			font-size: 28rpx;
			color: #1f2937;
		}

		.form-value {
			display: flex;
			align-items: center;
			justify-content: space-between;
			height: 80rpx;
			background: #f8fafc;
			border-radius: 12rpx;
			padding: 0 24rpx;

			.value-text {
				font-size: 28rpx;
				color: #1f2937;

				&.placeholder { color: #9ca3af; }
			}
		}
	}
}

.submit-btn {
	margin-top: 40rpx;
	padding: 32rpx 0;
	background: linear-gradient(135deg, #10b981, #059669);
	border-radius: 20rpx;
	text-align: center;

	.btn-text {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff;
	}
}
</style>
