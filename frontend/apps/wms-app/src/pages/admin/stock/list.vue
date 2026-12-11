<template>
	<view class="stock-list-page">
		<view class="search-bar">
			<view class="search-input">
				<uv-icon name="search" size="18" color="#9ca3af"></uv-icon>
				<input type="text" v-model="keyword" placeholder="搜索商品名称/编码" placeholder-class="placeholder" @confirm="handleSearch" />
			</view>
		</view>

		<view class="filter-bar">
			<view class="filter-chips">
				<view class="filter-chip" :class="{'active': filterType === 'all'}" @click="filterType = 'all'">全部</view>
				<view class="filter-chip" :class="{'active': filterType === 'low'}" @click="filterType = 'low'">低库存</view>
				<view class="filter-chip" :class="{'active': filterType === 'out'}" @click="filterType = 'out'">缺货</view>
			</view>
		</view>

		<view class="stock-list" v-if="stockList.length > 0">
			<view class="stock-card" v-for="item in stockList" :key="item.id" @click="goDetail(item)">
				<view class="card-main">
					<view class="stock-info">
						<text class="product-name">{{ item.productName }}</text>
						<text class="product-code">{{ item.productCode || '—' }}</text>
					</view>
					<view class="stock-qty" :class="getStockClass(item.quantity)">
						<text class="qty-num">{{ item.quantity || 0 }}</text>
						<text class="qty-label">库存</text>
					</view>
				</view>
				<view class="card-footer">
					<view class="location-info">
						<uv-icon name="map" size="14" color="#9ca3af"></uv-icon>
						<text class="location-text">{{ item.warehouseName || '—' }} · {{ item.locationName || '—' }}</text>
					</view>
					<view class="stock-tag" :class="getStockClass(item.quantity)">{{ getStockText(item.quantity) }}</view>
				</view>
			</view>
		</view>

		<view class="empty-state" v-else-if="!loading">
			<uv-icon name="bag" size="64" color="#d1d5db"></uv-icon>
			<text class="empty-text">暂无库存数据</text>
		</view>

		<uv-loadmore :status="loadStatus" />

		<view class="fab-btn" @click="goInbound">
			<uv-icon name="plus" size="28" color="#fff"></uv-icon>
		</view>

		<tabbar ref="tabbar" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			keyword: '',
			filterType: 'all',
			stockList: [],
			loading: false,
			loadStatus: 'loadmore',
			pageNum: 1,
			pageSize: 20
		}
	},
	onLoad() {
		this.loadStockList()
	},
	onShow() {
		this.$nextTick(() => this.$refs.tabbar?.init())
	},
	onPullDownRefresh() {
		this.pageNum = 1
		this.stockList = []
		this.loadStockList().then(() => uni.stopPullDownRefresh())
	},
	onReachBottom() {
		if (this.loadStatus !== 'nomore') {
			this.pageNum++
			this.loadStockList()
		}
	},
	watch: {
		filterType() {
			this.pageNum = 1
			this.stockList = []
			this.loadStockList()
		}
	},
	methods: {
		async loadStockList() {
			this.loading = true
			this.loadStatus = 'loading'
			try {
				const params = {
					pageNumber: this.pageNum,
					pageSize: this.pageSize,
					keyword: this.keyword,
					filter: this.filterType
				}
				const res = await this.$API.wms.stock.page.get(params)
				if (res.code === 200) {
					const records = res.data?.records || []
					if (this.pageNum === 1) {
						this.stockList = records
					} else {
						this.stockList = [...this.stockList, ...records]
					}
					this.loadStatus = records.length < this.pageSize ? 'nomore' : 'loadmore'
				}
			} catch (e) {
				console.error('加载库存失败', e)
				this.loadStatus = 'loadmore'
			}
			this.loading = false
		},
		handleSearch() {
			this.pageNum = 1
			this.stockList = []
			this.loadStockList()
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
		goDetail(item) {
			uni.navigateTo({ url: `/pages/admin/stock/detail?id=${item.id}` })
		},
		goInbound() {
			uni.navigateTo({ url: '/pages/admin/stock/inbound' })
		}
	}
}
</script>

<style lang="scss" scoped>
.stock-list-page {
	min-height: 100vh;
	background: #f8fafc;
	padding-bottom: 140rpx;
}

.search-bar {
	padding: 24rpx 32rpx;
	background: #fff;

	.search-input {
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
}

.filter-bar {
	padding: 20rpx 32rpx;
	background: #fff;

	.filter-chips {
		display: flex;
		gap: 16rpx;

		.filter-chip {
			padding: 12rpx 28rpx;
			background: #f3f4f6;
			border-radius: 20rpx;
			font-size: 24rpx;
			color: #6b7280;

			&.active {
				background: #dbeafe;
				color: #3b82f6;
			}
		}
	}
}

.stock-list {
	padding: 24rpx 32rpx;

	.stock-card {
		background: #fff;
		border-radius: 20rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

		.card-main {
			display: flex;
			justify-content: space-between;
			margin-bottom: 20rpx;

			.stock-info {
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
				}
			}

			.stock-qty {
				text-align: center;
				padding: 12rpx 24rpx;
				background: #f0fdf4;
				border-radius: 16rpx;

				&.low { background: #fef3c7; }
				&.out { background: #fee2e2; }

				.qty-num {
					font-size: 36rpx;
					font-weight: 700;
					color: #10b981;
					display: block;
				}

				&.low .qty-num { color: #f59e0b; }
				&.out .qty-num { color: #ef4444; }

				.qty-label {
					font-size: 20rpx;
					color: #6b7280;
				}
			}
		}

		.card-footer {
			display: flex;
			align-items: center;
			justify-content: space-between;

			.location-info {
				display: flex;
				align-items: center;
				gap: 8rpx;

				.location-text {
					font-size: 24rpx;
					color: #9ca3af;
				}
			}

			.stock-tag {
				padding: 8rpx 20rpx;
				border-radius: 12rpx;
				font-size: 22rpx;
				font-weight: 500;
				background: #f0fdf4;
				color: #10b981;

				&.low { background: #fef3c7; color: #f59e0b; }
				&.out { background: #fee2e2; color: #ef4444; }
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

.fab-btn {
	position: fixed;
	right: 40rpx;
	bottom: 200rpx;
	width: 112rpx;
	height: 112rpx;
	background: linear-gradient(135deg, #3b82f6, #1d4ed8);
	border-radius: 28rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 12rpx 32rpx rgba(59, 130, 246, 0.4);
	z-index: 100;
}
</style>
