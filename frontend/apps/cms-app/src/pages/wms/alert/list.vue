<template>
	<view class="alert-container">
		<view class="alert-summary">
			<view class="summary-card">
				<view class="summary-item">
					<text class="summary-value">{{ alertList.length }}</text>
					<text class="summary-label">预警商品</text>
				</view>
				<view class="summary-divider"></view>
				<view class="summary-item">
					<text class="summary-value danger">{{ criticalCount }}</text>
					<text class="summary-label">严重缺货</text>
				</view>
			</view>
		</view>

		<view class="alert-list" v-if="alertList.length > 0">
			<view class="alert-card" v-for="(item, index) in alertList" :key="index" @click="goDetail(item)">
				<view class="alert-badge" :class="getAlertClass(item)">
					{{ getAlertText(item) }}
				</view>
				
				<view class="alert-content">
					<view class="product-info">
						<text class="product-name">{{ item.productName }}</text>
						<text class="product-code">{{ item.productCode }}</text>
					</view>
					
					<view class="stock-info">
						<view class="stock-item">
							<text class="stock-label">当前库存</text>
							<text class="stock-value" :class="getStockClass(item)">{{ item.quantity || 0 }}</text>
						</view>
						<view class="stock-item">
							<text class="stock-label">预警值</text>
							<text class="stock-value">{{ item.alertQuantity || 0 }}</text>
						</view>
					</view>
				</view>
				
				<view class="alert-action">
					<uv-button type="primary" text="立即入库" size="small" @click.stop="handleInbound(item)"></uv-button>
				</view>
			</view>
		</view>

		<uv-empty text="暂无预警数据" v-else mode="data"></uv-empty>
	</view>
</template>

<script>
export default {
	data() {
		return {
			alertList: []
		}
	},
	computed: {
		criticalCount() {
			return this.alertList.filter(item => item.quantity === 0).length
		}
	},
	onLoad() {
		this.loadAlertList()
	},
	onPullDownRefresh() {
		this.loadAlertList().then(() => {
			uni.stopPullDownRefresh()
		})
	},
	methods: {
		async loadAlertList() {
			try {
				const res = await this.$API.wms.stock.list.get({ alertStatus: 1 })
				if (res.code === 200) {
					this.alertList = res.data || []
				}
			} catch (e) {
				console.error('加载预警列表失败', e)
			}
		},
		getAlertClass(item) {
			if (item.quantity === 0) return 'critical'
			if (item.quantity < 5) return 'warning'
			return 'notice'
		},
		getAlertText(item) {
			if (item.quantity === 0) return '严重'
			if (item.quantity < 5) return '警告'
			return '注意'
		},
		getStockClass(item) {
			if (item.quantity === 0) return 'danger'
			if (item.quantity < 5) return 'warning'
			return 'normal'
		},
		goDetail(item) {
			uni.navigateTo({
				url: `/pages/wms/stock/detail?id=${item.id}`
			})
		},
		handleInbound(item) {
			uni.navigateTo({
				url: `/pages/wms/inbound/index?productId=${item.productId}`
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.alert-container {
	min-height: 100vh;
	background: #f5f7fa;
}

.alert-summary {
	padding: 16px;
	background: #fff;
	margin-bottom: 12px;
	
	.summary-card {
		display: flex;
		align-items: center;
		justify-content: space-around;
		padding: 20px;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		border-radius: 12px;
		
		.summary-item {
			display: flex;
			flex-direction: column;
			align-items: center;
			
			.summary-value {
				font-size: 32px;
				font-weight: bold;
				color: #fff;
				margin-bottom: 8px;
				
				&.danger {
					color: #f5576c;
				}
			}
			
			.summary-label {
				font-size: 14px;
				color: rgba(255, 255, 255, 0.8);
			}
		}
		
		.summary-divider {
			width: 1px;
			height: 40px;
			background: rgba(255, 255, 255, 0.3);
		}
	}
}

.alert-list {
	padding: 12px 16px;
}

.alert-card {
	background: #fff;
	border-radius: 12px;
	padding: 16px;
	margin-bottom: 12px;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
	position: relative;
	overflow: hidden;
	
	.alert-badge {
		position: absolute;
		top: 0;
		right: 0;
		padding: 4px 16px;
		border-radius: 0 12px 0 12px;
		font-size: 12px;
		font-weight: 500;
		
		&.critical {
			background: #f44336;
			color: #fff;
		}
		
		&.warning {
			background: #ff9800;
			color: #fff;
		}
		
		&.notice {
			background: #ffeb3b;
			color: #333;
		}
	}
	
	.alert-content {
		margin-bottom: 12px;
		padding-top: 8px;
		
		.product-info {
			margin-bottom: 12px;
			
			.product-name {
				font-size: 16px;
				font-weight: 500;
				color: #333;
				display: block;
				margin-bottom: 4px;
			}
			
			.product-code {
				font-size: 12px;
				color: #999;
			}
		}
		
		.stock-info {
			display: flex;
			background: #f8f9fa;
			border-radius: 8px;
			padding: 12px;
			
			.stock-item {
				flex: 1;
				display: flex;
				flex-direction: column;
				
				&:first-child {
					border-right: 1px solid #e0e0e0;
					padding-right: 12px;
				}
				
				&:last-child {
					padding-left: 12px;
				}
				
				.stock-label {
					font-size: 12px;
					color: #999;
					margin-bottom: 8px;
				}
				
				.stock-value {
					font-size: 20px;
					font-weight: bold;
					color: #333;
					
					&.danger {
						color: #f44336;
					}
					
					&.warning {
						color: #ff9800;
					}
				}
			}
		}
	}
	
	.alert-action {
		display: flex;
		justify-content: flex-end;
	}
}
</style>
