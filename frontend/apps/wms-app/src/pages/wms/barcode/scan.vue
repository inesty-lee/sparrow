<template>
	<view class="scan-container">
		<view class="scan-area">
			<view class="scan-frame">
				<view class="scan-line"></view>
			</view>
			<text class="scan-tip">将条码放入框内，即可自动扫描</text>
		</view>

		<view class="manual-input">
			<uv-input 
				v-model="barcode" 
				placeholder="手动输入条码"
				border="surround"
				@confirm="handleScan"
			>
				<template #suffix>
					<uv-button type="primary" text="查询" size="small" @click="handleScan"></uv-button>
				</template>
			</uv-input>
		</view>

		<view class="scan-result" v-if="scanResult">
			<view class="result-header">
				<uv-icon name="checkmark-circle" size="24" color="#4caf50"></uv-icon>
				<text class="result-title">扫描成功</text>
			</view>
			
			<view class="result-card">
				<view class="result-item">
					<text class="result-label">条码</text>
					<text class="result-value">{{ scanResult.barcode }}</text>
				</view>
				<view class="result-item">
					<text class="result-label">商品名称</text>
					<text class="result-value">{{ scanResult.productName }}</text>
				</view>
				<view class="result-item">
					<text class="result-label">商品编码</text>
					<text class="result-value">{{ scanResult.productCode }}</text>
				</view>
				<view class="result-item">
					<text class="result-label">库存数量</text>
					<text class="result-value highlight">{{ scanResult.quantity || 0 }}</text>
				</view>
			</view>

			<view class="result-actions">
				<uv-button type="primary" text="入库" @click="handleInbound" :customStyle="{flex: 1, marginRight: '8px'}"></uv-button>
				<uv-button type="error" text="出库" @click="handleOutbound" :customStyle="{flex: 1, marginLeft: '8px'}"></uv-button>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			barcode: '',
			scanResult: null
		}
	},
	methods: {
		async handleScan() {
			if (!this.barcode) {
				uni.showToast({ title: '请输入条码', icon: 'none' })
				return
			}

			uni.showLoading({ title: '查询中...' })
			try {
				const res = await this.$API.wms.barcode.scan.get(this.barcode)
				uni.hideLoading()
				
				if (res.code === 200) {
					this.scanResult = res.data
				} else {
					uni.showToast({ title: res.msg || '查询失败', icon: 'none' })
				}
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '查询失败', icon: 'none' })
				console.error('扫描查询失败', e)
			}
		},
		handleInbound() {
			uni.navigateTo({
				url: `/pages/wms/inbound/index?productId=${this.scanResult.productId}`
			})
		},
		handleOutbound() {
			uni.navigateTo({
				url: `/pages/wms/outbound/index?productId=${this.scanResult.productId}`
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.scan-container {
	min-height: 100vh;
	background: #000;
	padding: 20px;
}

.scan-area {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 60px 0;
	
	.scan-frame {
		width: 280px;
		height: 280px;
		border: 2px solid rgba(255, 255, 255, 0.3);
		border-radius: 12px;
		position: relative;
		overflow: hidden;
		
		&::before,
		&::after {
			content: '';
			position: absolute;
			width: 40px;
			height: 40px;
			border: 3px solid #667eea;
		}
		
		&::before {
			top: -2px;
			left: -2px;
			border-right: none;
			border-bottom: none;
			border-radius: 12px 0 0 0;
		}
		
		&::after {
			top: -2px;
			right: -2px;
			border-left: none;
			border-bottom: none;
			border-radius: 0 12px 0 0;
		}
		
		.scan-line {
			position: absolute;
			top: 0;
			left: 0;
			right: 0;
			height: 2px;
			background: linear-gradient(90deg, transparent, #667eea, transparent);
			animation: scan 2s linear infinite;
		}
	}
	
	.scan-tip {
		color: rgba(255, 255, 255, 0.6);
		font-size: 14px;
		margin-top: 20px;
	}
}

@keyframes scan {
	0% {
		top: 0;
	}
	100% {
		top: 100%;
	}
}

.manual-input {
	background: #fff;
	border-radius: 12px;
	padding: 16px;
	margin-bottom: 20px;
}

.scan-result {
	background: #fff;
	border-radius: 12px;
	padding: 20px;
	
	.result-header {
		display: flex;
		align-items: center;
		margin-bottom: 16px;
		
		.result-title {
			font-size: 18px;
			font-weight: bold;
			color: #333;
			margin-left: 8px;
		}
	}
	
	.result-card {
		background: #f8f9fa;
		border-radius: 12px;
		padding: 16px;
		margin-bottom: 16px;
		
		.result-item {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 12px 0;
			border-bottom: 1px solid #e0e0e0;
			
			&:last-child {
				border-bottom: none;
			}
			
			.result-label {
				font-size: 14px;
				color: #999;
			}
			
			.result-value {
				font-size: 15px;
				color: #333;
				font-weight: 500;
				
				&.highlight {
					color: #667eea;
					font-size: 18px;
				}
			}
		}
	}
	
	.result-actions {
		display: flex;
	}
}
</style>
