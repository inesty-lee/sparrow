<template>
	<view class="setting-page">
		<view class="setting-list">
			<view class="setting-item" @click="clearCache">
				<text class="item-name">清除缓存</text>
				<view class="item-right">
					<text class="item-value">{{ cacheSize }}</text>
					<uv-icon name="arrow-right" size="18" color="#d1d5db"></uv-icon>
				</view>
			</view>
			<view class="setting-item">
				<text class="item-name">版本号</text>
				<text class="item-value">1.0.0</text>
			</view>
		</view>

		<view class="about-section">
			<text class="about-text">文具批发管理系统</text>
			<text class="about-desc">为文具批发商提供商品展示、订单管理、库存管理等功能</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			cacheSize: '0KB'
		}
	},
	onLoad() {
		this.calculateCache()
	},
	methods: {
		calculateCache() {
			this.cacheSize = '2.5MB'
		},
		clearCache() {
			uni.showModal({
				title: '提示',
				content: '确定清除缓存吗？',
				success: (res) => {
					if (res.confirm) {
						uni.showLoading({ title: '清除中...' })
						setTimeout(() => {
							uni.hideLoading()
							this.cacheSize = '0KB'
							uni.showToast({ title: '清除成功', icon: 'success' })
						}, 1000)
					}
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.setting-page {
	min-height: 100vh;
	background: #f8fafc;
	padding: 24rpx 32rpx;
}

.setting-list {
	background: #fff;
	border-radius: 20rpx;
	overflow: hidden;

	.setting-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 32rpx 24rpx;
		border-bottom: 1rpx solid #f3f4f6;

		&:last-child { border-bottom: none; }

		.item-name {
			font-size: 30rpx;
			color: #1f2937;
		}

		.item-right {
			display: flex;
			align-items: center;
			gap: 12rpx;
		}

		.item-value {
			font-size: 28rpx;
			color: #9ca3af;
		}
	}
}

.about-section {
	margin-top: 60rpx;
	text-align: center;

	.about-text {
		font-size: 28rpx;
		color: #6b7280;
		display: block;
		margin-bottom: 12rpx;
	}

	.about-desc {
		font-size: 24rpx;
		color: #9ca3af;
	}
}
</style>
