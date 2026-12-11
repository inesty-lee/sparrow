<template>
	<view class="wms-home">
		<view class="header-section">
			<view class="header-bg"></view>
			<view class="header-content">
				<view class="header-top">
					<view class="brand">
						<text class="brand-name">仓储中心</text>
						<text class="brand-sub">Warehouse</text>
					</view>
					<view class="header-actions">
						<view class="action-icon" @click="goScan">
							<uv-icon name="scan" size="22" color="#fff"></uv-icon>
						</view>
						<view class="action-icon" @click="goSearch">
							<uv-icon name="search" size="22" color="#fff"></uv-icon>
						</view>
					</view>
				</view>
				<view class="stats-row">
					<view class="stat-item">
						<text class="stat-value">{{ statsData.productCount }}</text>
						<text class="stat-label">商品种类</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value">{{ statsData.stockCount }}</text>
						<text class="stat-label">库存总量</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value highlight">{{ statsData.todayIn }}</text>
						<text class="stat-label">今日入库</text>
					</view>
					<view class="stat-divider"></view>
					<view class="stat-item">
						<text class="stat-value warning">{{ statsData.todayOut }}</text>
						<text class="stat-label">今日出库</text>
					</view>
				</view>
			</view>
		</view>

		<view class="quick-section">
			<view class="section-title">
				<text class="title-text">快捷功能</text>
				<text class="title-tag">内部</text>
			</view>
			<view class="quick-grid">
				<view class="quick-item" v-for="(item, idx) in quickActions" :key="idx" @click="navigateTo(item.path)">
					<view class="quick-icon" :style="{background: item.color}">
						<uv-icon :name="item.icon" size="28" color="#fff"></uv-icon>
					</view>
					<text class="quick-name">{{ item.name }}</text>
				</view>
			</view>
		</view>

		<view class="products-section">
			<view class="section-title">
				<text class="title-text">商品展示</text>
				<view class="title-actions">
					<text class="more-btn" @click="goSearch">查看全部</text>
					<uv-icon name="arrow-right" size="14" color="#6b7280"></uv-icon>
				</view>
			</view>

			<scroll-view scroll-x class="product-scroll" v-if="products.length > 0">
				<view class="product-track">
					<view class="product-card" v-for="item in products" :key="item.id" @click="goProductDetail(item)">
						<view class="product-image">
							<uv-image :src="item.image || defaultImage" width="100%" height="100%" mode="aspectFill" radius="16rpx"></uv-image>
							<view class="product-tag hot" v-if="item.isHot">热销</view>
							<view class="product-tag new" v-else-if="item.isNew">新品</view>
						</view>
						<view class="product-info">
							<text class="product-name">{{ item.name }}</text>
							<view class="product-bottom">
								<text class="product-price">¥{{ item.price || '0.00' }}</text>
								<view class="product-stock" :class="{'low': item.stock < 10}">
									<text class="stock-text">库存 {{ item.stock || 0 }}</text>
								</view>
							</view>
						</view>
					</view>
				</view>
			</scroll-view>

			<view class="empty-products" v-else-if="!loading">
				<uv-icon name="box" size="48" color="#d1d5db"></uv-icon>
				<text class="empty-text">暂无商品数据</text>
			</view>
		</view>

		<view class="recent-section" v-if="recentOperations.length > 0">
			<view class="section-title">
				<text class="title-text">最近操作</text>
			</view>
			<view class="recent-list">
				<view class="recent-item" v-for="item in recentOperations" :key="item.id">
					<view class="recent-icon" :class="item.type">
						<uv-icon :name="item.type === 'in' ? 'arrow-down' : 'arrow-up'" size="18" color="#fff"></uv-icon>
					</view>
					<view class="recent-content">
						<text class="recent-name">{{ item.productName }}</text>
						<text class="recent-time">{{ item.time }}</text>
					</view>
					<text class="recent-qty" :class="item.type">{{ item.type === 'in' ? '+' : '-' }}{{ item.qty }}</text>
				</view>
			</view>
		</view>

		<view class="fab-btn" @click="showQuickMenu = true">
			<uv-icon name="plus" size="28" color="#fff"></uv-icon>
		</view>

		<uv-popup :show="showQuickMenu" mode="bottom" round="24" @close="showQuickMenu = false">
			<view class="quick-menu">
				<view class="menu-title">快捷操作</view>
				<view class="menu-grid">
					<view class="menu-item" @click="handleQuickAction('inbound')">
						<view class="menu-icon in">
							<uv-icon name="arrow-down" size="26" color="#fff"></uv-icon>
						</view>
						<text class="menu-text">快速入库</text>
					</view>
					<view class="menu-item" @click="handleQuickAction('outbound')">
						<view class="menu-icon out">
							<uv-icon name="arrow-up" size="26" color="#fff"></uv-icon>
						</view>
						<text class="menu-text">快速出库</text>
					</view>
					<view class="menu-item" @click="handleQuickAction('check')">
						<view class="menu-icon check">
							<uv-icon name="checkbox-mark" size="26" color="#fff"></uv-icon>
						</view>
						<text class="menu-text">快速盘点</text>
					</view>
					<view class="menu-item" @click="handleQuickAction('scan')">
						<view class="menu-icon scan">
							<uv-icon name="scan" size="26" color="#fff"></uv-icon>
						</view>
						<text class="menu-text">扫码查询</text>
					</view>
				</view>
				<view class="menu-cancel" @click="showQuickMenu = false">取消</view>
			</view>
		</uv-popup>

		<tabbar ref="tabbar" />
	</view>
</template>

<script>
export default {
	data() {
		return {
			defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20product%20box%20clean%20white%20background&image_size=square',
			statsData: {
				productCount: 0,
				stockCount: 0,
				todayIn: 0,
				todayOut: 0
			},
			quickActions: [
				{ name: '库存查询', icon: 'search', path: '/pages/wms/stock/list', color: 'linear-gradient(135deg, #3b82f6, #1d4ed8)' },
				{ name: '条码扫描', icon: 'scan', path: '/pages/wms/barcode/scan', color: 'linear-gradient(135deg, #8b5cf6, #6d28d9)' },
				{ name: '入库管理', icon: 'arrow-down', path: '/pages/wms/inbound/index', color: 'linear-gradient(135deg, #10b981, #059669)' },
				{ name: '出库管理', icon: 'arrow-up', path: '/pages/wms/outbound/index', color: 'linear-gradient(135deg, #f59e0b, #d97706)' },
				{ name: '库存盘点', icon: 'checkbox-mark', path: '/pages/wms/check/index', color: 'linear-gradient(135deg, #ec4899, #be185d)' },
				{ name: '库存预警', icon: 'error-circle', path: '/pages/wms/alert/list', color: 'linear-gradient(135deg, #ef4444, #dc2626)' }
			],
			products: [],
			recentOperations: [],
			loading: false,
			showQuickMenu: false
		}
	},
	onLoad() {
		this.loadData()
	},
	onShow() {
		this.$nextTick(() => {
			this.$refs.tabbar?.init()
		})
	},
	onPullDownRefresh() {
		this.loadData().then(() => {
			uni.stopPullDownRefresh()
		})
	},
	methods: {
		async loadData() {
			this.loading = true
			try {
				await Promise.all([
					this.getStats(),
					this.getProducts()
				])
			} catch (e) {
				console.error('加载数据失败', e)
			}
			this.loading = false
		},
		async getStats() {
			try {
				const res = await this.$API.wms.stock.list.get()
				if (res.code === 200) {
					const stockList = res.data || []
					this.statsData.stockCount = stockList.reduce((sum, item) => sum + (item.quantity || 0), 0)
					this.statsData.productCount = stockList.length
				}
			} catch (e) {
				console.error('获取统计数据失败', e)
			}
		},
		async getProducts() {
			try {
				const res = await this.$API.wms.product.page.get({ pageNumber: 1, pageSize: 10 })
				if (res.code === 200) {
					this.products = res.data?.records || []
				}
			} catch (e) {
				console.error('获取商品列表失败', e)
			}
		},
		navigateTo(url) {
			uni.navigateTo({ url })
		},
		goSearch() {
			uni.navigateTo({ url: '/pages/wms/stock/list' })
		},
		goScan() {
			uni.navigateTo({ url: '/pages/wms/barcode/scan' })
		},
		goProductDetail(item) {
			uni.navigateTo({ url: `/pages/wms/stock/detail?id=${item.id}` })
		},
		handleQuickAction(action) {
			this.showQuickMenu = false
			const routes = {
				inbound: '/pages/wms/inbound/index',
				outbound: '/pages/wms/outbound/index',
				check: '/pages/wms/check/index',
				scan: '/pages/wms/barcode/scan'
			}
			if (routes[action]) {
				uni.navigateTo({ url: routes[action] })
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.wms-home {
	min-height: 100vh;
	background: #f8fafc;
	padding-bottom: 140rpx;
}

.header-section {
	position: relative;

	.header-bg {
		height: 320rpx;
		background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
		border-radius: 0 0 48rpx 48rpx;
	}

	.header-content {
		position: absolute;
		top: 0;
		left: 0;
		right: 0;
		padding: 48rpx 32rpx 32rpx;
	}

	.header-top {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 40rpx;

		.brand {
			.brand-name {
				font-size: 40rpx;
				font-weight: 700;
				color: #fff;
				display: block;
			}

			.brand-sub {
				font-size: 24rpx;
				color: rgba(255, 255, 255, 0.7);
				letter-spacing: 2rpx;
			}
		}

		.header-actions {
			display: flex;
			gap: 20rpx;

			.action-icon {
				width: 72rpx;
				height: 72rpx;
				background: rgba(255, 255, 255, 0.2);
				border-radius: 20rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				backdrop-filter: blur(10rpx);
			}
		}
	}

	.stats-row {
		display: flex;
		align-items: center;
		background: #fff;
		border-radius: 24rpx;
		padding: 32rpx 24rpx;
		box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);

		.stat-item {
			flex: 1;
			text-align: center;

			.stat-value {
				font-size: 36rpx;
				font-weight: 700;
				color: #1f2937;
				display: block;

				&.highlight { color: #10b981; }
				&.warning { color: #f59e0b; }
			}

			.stat-label {
				font-size: 22rpx;
				color: #9ca3af;
				margin-top: 8rpx;
				display: block;
			}
		}

		.stat-divider {
			width: 1rpx;
			height: 60rpx;
			background: #e5e7eb;
		}
	}
}

.quick-section {
	padding: 40rpx 32rpx 24rpx;

	.section-title {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 28rpx;

		.title-text {
			font-size: 32rpx;
			font-weight: 600;
			color: #1f2937;
		}

		.title-tag {
			font-size: 22rpx;
			color: #6b7280;
			background: #f3f4f6;
			padding: 6rpx 16rpx;
			border-radius: 20rpx;
		}
	}

	.quick-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 24rpx;

		.quick-item {
			display: flex;
			flex-direction: column;
			align-items: center;
			padding: 32rpx 16rpx;
			background: #fff;
			border-radius: 24rpx;
			box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
			transition: all 0.2s ease;

			&:active {
				transform: scale(0.96);
			}

			.quick-icon {
				width: 80rpx;
				height: 80rpx;
				border-radius: 20rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 16rpx;
			}

			.quick-name {
				font-size: 26rpx;
				color: #374151;
				font-weight: 500;
			}
		}
	}
}

.products-section {
	padding: 24rpx 0;

	.section-title {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 32rpx;
		margin-bottom: 24rpx;

		.title-text {
			font-size: 32rpx;
			font-weight: 600;
			color: #1f2937;
		}

		.title-actions {
			display: flex;
			align-items: center;
			gap: 8rpx;

			.more-btn {
				font-size: 26rpx;
				color: #6b7280;
			}
		}
	}

	.product-scroll {
		white-space: nowrap;
		padding-left: 32rpx;
	}

	.product-track {
		display: inline-flex;
		gap: 24rpx;
		padding-right: 32rpx;
	}

	.product-card {
		width: 280rpx;
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

		.product-image {
			position: relative;
			width: 100%;
			height: 280rpx;
			background: #f8fafc;

			.product-tag {
				position: absolute;
				top: 16rpx;
				left: 16rpx;
				padding: 6rpx 16rpx;
				border-radius: 8rpx;
				font-size: 20rpx;
				font-weight: 500;
				color: #fff;

				&.hot { background: linear-gradient(135deg, #ef4444, #dc2626); }
				&.new { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
			}
		}

		.product-info {
			padding: 20rpx;

			.product-name {
				font-size: 26rpx;
				font-weight: 500;
				color: #1f2937;
				display: block;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
				margin-bottom: 12rpx;
			}

			.product-bottom {
				display: flex;
				align-items: center;
				justify-content: space-between;

				.product-price {
					font-size: 28rpx;
					font-weight: 700;
					color: #ef4444;
				}

				.product-stock {
					padding: 4rpx 12rpx;
					background: #f0fdf4;
					border-radius: 8rpx;

					&.low { background: #fef3c7; }

					.stock-text {
						font-size: 20rpx;
						color: #10b981;
					}

					&.low .stock-text { color: #f59e0b; }
				}
			}
		}
	}

	.empty-products {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 80rpx 0;

		.empty-text {
			font-size: 28rpx;
			color: #9ca3af;
			margin-top: 20rpx;
		}
	}
}

.recent-section {
	padding: 24rpx 32rpx;

	.section-title {
		margin-bottom: 20rpx;

		.title-text {
			font-size: 32rpx;
			font-weight: 600;
			color: #1f2937;
		}
	}

	.recent-list {
		background: #fff;
		border-radius: 20rpx;
		overflow: hidden;

		.recent-item {
			display: flex;
			align-items: center;
			padding: 24rpx;
			border-bottom: 1rpx solid #f3f4f6;

			&:last-child { border-bottom: none; }

			.recent-icon {
				width: 56rpx;
				height: 56rpx;
				border-radius: 14rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-right: 20rpx;

				&.in { background: linear-gradient(135deg, #10b981, #059669); }
				&.out { background: linear-gradient(135deg, #f59e0b, #d97706); }
			}

			.recent-content {
				flex: 1;

				.recent-name {
					font-size: 28rpx;
					font-weight: 500;
					color: #1f2937;
					display: block;
				}

				.recent-time {
					font-size: 22rpx;
					color: #9ca3af;
					margin-top: 6rpx;
					display: block;
				}
			}

			.recent-qty {
				font-size: 30rpx;
				font-weight: 700;

				&.in { color: #10b981; }
				&.out { color: #f59e0b; }
			}
		}
	}
}

.fab-btn {
	position: fixed;
	right: 40rpx;
	bottom: 180rpx;
	width: 112rpx;
	height: 112rpx;
	background: linear-gradient(135deg, #3b82f6, #1d4ed8);
	border-radius: 28rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 12rpx 32rpx rgba(59, 130, 246, 0.4);
	z-index: 100;

	&:active {
		transform: scale(0.9);
	}
}

.quick-menu {
	padding: 32rpx;
	background: #fff;
	border-radius: 32rpx 32rpx 0 0;

	.menu-title {
		font-size: 32rpx;
		font-weight: 600;
		color: #1f2937;
		text-align: center;
		margin-bottom: 32rpx;
	}

	.menu-grid {
		display: grid;
		grid-template-columns: repeat(4, 1fr);
		gap: 24rpx;
		margin-bottom: 32rpx;

		.menu-item {
			display: flex;
			flex-direction: column;
			align-items: center;

			.menu-icon {
				width: 96rpx;
				height: 96rpx;
				border-radius: 24rpx;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-bottom: 12rpx;

				&.in { background: linear-gradient(135deg, #10b981, #059669); }
				&.out { background: linear-gradient(135deg, #f59e0b, #d97706); }
				&.check { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }
				&.scan { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
			}

			.menu-text {
				font-size: 24rpx;
				color: #374151;
			}
		}
	}

	.menu-cancel {
		text-align: center;
		padding: 28rpx;
		background: #f3f4f6;
		border-radius: 16rpx;
		font-size: 28rpx;
		color: #6b7280;
	}
}
</style>
