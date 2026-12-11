<template>
	<view class="stock-list-page">
		<view class="search-header">
			<view class="search-box">
				<uv-icon name="search" size="20" color="#9ca3af"></uv-icon>
				<input type="text" v-model="keyword" placeholder="搜索商品名称/编码/条码" placeholder-class="placeholder" @confirm="handleSearch" class="search-input" />
				<view class="search-scan" @click="goScan" v-if="!keyword">
					<uv-icon name="scan" size="20" color="#3b82f6"></uv-icon>
				</view>
				<view class="search-clear" @click="handleClear" v-else>
					<uv-icon name="close-circle-fill" size="20" color="#9ca3af"></uv-icon>
				</view>
			</view>
		</view>

		<scroll-view scroll-x class="warehouse-tabs" v-if="warehouseList.length > 0">
			<view class="tabs-track">
				<view class="tab-item" :class="{'active': currentWarehouse === idx}" v-for="(item, idx) in warehouseList" :key="idx" @click="handleWarehouseChange(idx)">
					<text class="tab-text">{{ item.name }}</text>
				</view>
			</view>
		</scroll-view>

		<view class="filter-bar">
			<view class="filter-chips">
				<view class="filter-chip" :class="{'active': sortType === 'all'}" @click="sortType = 'all'">全部</view>
				<view class="filter-chip" :class="{'active': sortType === 'low'}" @click="sortType = 'low'">低库存</view>
				<view class="filter-chip" :class="{'active': sortType === 'out'}" @click="sortType = 'out'">缺货</view>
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
			<uv-icon name="box" size="64" color="#d1d5db"></uv-icon>
			<text class="empty-title">暂无库存数据</text>
			<text class="empty-desc">请尝试其他搜索条件</text>
		</view>

		<uv-loadmore :status="loadStatus" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			keyword: '',
			currentWarehouse: 0,
			sortType: 'all',
			warehouseList: [
				{ name: '全部仓库' },
				{ name: '主仓库' },
				{ name: '分仓库' }
			],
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
	onPullDownRefresh() {
		this.pageNum = 1
		this.stockList = []
		this.loadStockList().then(() => {
			uni.stopPullDownRefresh()
		})
	},
	onReachBottom() {
		if (this.loadStatus !== 'nomore') {
			this.pageNum++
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
					keyword: this.keyword
				}
				if (this.currentWarehouse > 0) {
					params.warehouseId = this.warehouseList[this.currentWarehouse].id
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
				console.error('加载库存列表失败', e)
				this.loadStatus = 'loadmore'
			}
			this.loading = false
		},
		handleSearch() {
			this.pageNum = 1
			this.stockList = []
			this.loadStockList()
		},
		handleClear() {
			this.keyword = ''
			this.handleSearch()
		},
		handleWarehouseChange(index) {
			this.currentWarehouse = index
			this.pageNum = 1
			this.stockList = []
			this.loadStockList()
		},
		goDetail(item) {
			uni.navigateTo({ url: `/pages/wms/stock/detail?id=${item.id}` })
		},
		goScan() {
			uni.navigateTo({ url: '/pages/wms/barcode/scan' })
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
		}
	}
}
</script>

<style lang="scss" scoped>
.stock-list-page {
	min-height: 100vh;
	background: #f8fafc;
}

.search-header {
	padding: 24rpx 32rpx;
	background: #fff;

	.search-box {
		display: flex;
		align-items: center;
		background: #f3f4f6;
		border-radius: 24rpx;
		padding: 20rpx 24rpx;

		.search-input {
			flex: 1;
			font-size: 28rpx;
			color: #1f2937;
			margin-left: 16rpx;
		}

		.placeholder { color: #9ca3af; }

		.search-scan, .search-clear {
			padding: 8rpx;
		}
	}
}

.warehouse-tabs {
	background: #fff;
	border-bottom: 1rpx solid #f3f4f6;
	white-space: nowrap;

	.tabs-track {
		display: inline-flex;
		padding: 20rpx 32rpx;
		gap: 16rpx;
	}

	.tab-item {
		padding: 16rpx 32rpx;
		border-radius: 20rpx;
		transition: all 0.2s ease;

		&.active {
			background: linear-gradient(135deg, #3b82f6, #1d4ed8);
		}

		.tab-text {
			font-size: 26rpx;
			color: #6b7280;
		}

		&.active .tab-text {
			color: #fff;
			font-weight: 500;
		}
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
			transition: all 0.2s ease;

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

				&.low {
					background: #fef3c7;
					color: #f59e0b;
				}

				&.out {
					background: #fee2e2;
					color: #ef4444;
				}
			}
		}
	}
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 120rpx 0;

	.empty-title {
		font-size: 32rpx;
		font-weight: 500;
		color: #374151;
		margin-top: 24rpx;
	}

	.empty-desc {
		font-size: 26rpx;
		color: #9ca3af;
		margin-top: 12rpx;
	}
}
</style>
