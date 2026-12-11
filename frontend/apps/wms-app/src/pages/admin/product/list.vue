<template>
	<view class="product-list-page">
		<view class="search-bar">
			<view class="search-input">
				<uv-icon name="search" size="18" color="#9ca3af"></uv-icon>
				<input type="text" v-model="keyword" placeholder="搜索商品名称/编码" placeholder-class="placeholder" @confirm="handleSearch" />
			</view>
			<view class="add-btn" @click="goEdit()">
				<uv-icon name="plus" size="20" color="#fff"></uv-icon>
			</view>
		</view>

		<view class="product-list" v-if="products.length > 0">
			<view class="product-item" v-for="item in products" :key="item.id" @click="goEdit(item)">
				<view class="product-image">
					<uv-image :src="item.image || defaultImage" width="120rpx" height="120rpx" mode="aspectFill" radius="12rpx"></uv-image>
				</view>
				<view class="product-info">
					<text class="product-name">{{ item.name }}</text>
					<text class="product-code">{{ item.code || '—' }}</text>
					<view class="product-bottom">
						<text class="product-price">¥{{ item.price }}</text>
						<view class="product-status" :class="{'off': item.status !== 1}">{{ item.status === 1 ? '上架' : '下架' }}</view>
					</view>
				</view>
				<view class="product-actions">
					<view class="action-btn" @click.stop="toggleStatus(item)">
						<uv-icon :name="item.status === 1 ? 'arrow-down' : 'arrow-up'" size="18" color="#6b7280"></uv-icon>
					</view>
				</view>
			</view>
		</view>

		<view class="empty-state" v-else-if="!loading">
			<uv-icon name="bag" size="64" color="#d1d5db"></uv-icon>
			<text class="empty-text">暂无商品</text>
		</view>

		<uv-loadmore :status="loadStatus" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=stationery%20product&image_size=square',
			keyword: '',
			products: [],
			loading: false,
			loadStatus: 'loadmore',
			pageNum: 1,
			pageSize: 20,
			selectMode: false
		}
	},
	onLoad(options) {
		this.selectMode = options.select === '1'
		this.loadProducts()
	},
	onPullDownRefresh() {
		this.pageNum = 1
		this.products = []
		this.loadProducts().then(() => uni.stopPullDownRefresh())
	},
	onReachBottom() {
		if (this.loadStatus !== 'nomore') {
			this.pageNum++
			this.loadProducts()
		}
	},
	methods: {
		async loadProducts() {
			this.loading = true
			this.loadStatus = 'loading'
			try {
				const params = {
					pageNumber: this.pageNum,
					pageSize: this.pageSize,
					keyword: this.keyword
				}
				const res = await this.$API.wms.product.page.get(params)
				if (res.code === 200) {
					const records = res.data?.records || []
					if (this.pageNum === 1) {
						this.products = records
					} else {
						this.products = [...this.products, ...records]
					}
					this.loadStatus = records.length < this.pageSize ? 'nomore' : 'loadmore'
				}
			} catch (e) {
				console.error('加载商品失败', e)
				this.loadStatus = 'loadmore'
			}
			this.loading = false
		},
		handleSearch() {
			this.pageNum = 1
			this.products = []
			this.loadProducts()
		},
		goEdit(item) {
			if (this.selectMode && item) {
				const eventChannel = this.getOpenerEventChannel()
				eventChannel.emit('onProductSelected', item)
				uni.navigateBack()
				return
			}
			const url = item ? `/pages/admin/product/edit?id=${item.id}` : '/pages/admin/product/edit'
			uni.navigateTo({ url })
		},
		async toggleStatus(item) {
			try {
				const res = await this.$API.wms.product.toggleStatus.post(item.id)
				if (res.code === 200) {
					item.status = item.status === 1 ? 0 : 1
					uni.showToast({ title: item.status === 1 ? '已上架' : '已下架', icon: 'success' })
				}
			} catch (e) {
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.product-list-page {
	min-height: 100vh;
	background: #f8fafc;
}

.search-bar {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 24rpx 32rpx;
	background: #fff;

	.search-input {
		flex: 1;
		display: flex;
		align-items: center;
		background: #f3f4f6;
		border-radius: 40rpx;
		padding: 20rpx 28rpx;

		input {
			flex: 1;
			font-size: 28rpx;
			color: #1f2937;
			margin-left: 16rpx;
		}

		.placeholder { color: #9ca3af; }
	}

	.add-btn {
		width: 72rpx;
		height: 72rpx;
		background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}
}

.product-list {
	padding: 24rpx 32rpx;

	.product-item {
		display: flex;
		align-items: center;
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

		.product-image {
			flex-shrink: 0;
			margin-right: 20rpx;
		}

		.product-info {
			flex: 1;

			.product-name {
				font-size: 30rpx;
				font-weight: 600;
				color: #1f2937;
				display: block;
				margin-bottom: 8rpx;
			}

			.product-code {
				font-size: 24rpx;
				color: #9ca3af;
				display: block;
				margin-bottom: 12rpx;
			}

			.product-bottom {
				display: flex;
				align-items: center;
				gap: 16rpx;

				.product-price {
					font-size: 28rpx;
					font-weight: 700;
					color: #ef4444;
				}

				.product-status {
					padding: 6rpx 16rpx;
					border-radius: 8rpx;
					font-size: 22rpx;
					background: #d1fae5;
					color: #10b981;

					&.off {
						background: #f3f4f6;
						color: #9ca3af;
					}
				}
			}
		}

		.product-actions {
			.action-btn {
				width: 56rpx;
				height: 56rpx;
				display: flex;
				align-items: center;
				justify-content: center;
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
