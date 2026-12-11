<template>
	<view class="check-container">
		<view class="search-section">
			<uv-search 
				v-model="keyword" 
				placeholder="搜索商品名称/编码" 
				:showAction="false"
				@search="handleSearch"
			></uv-search>
		</view>

		<view class="check-list" v-if="checkList.length > 0">
			<view class="check-card" v-for="(item, index) in checkList" :key="index">
				<view class="check-header">
					<view class="product-info">
						<text class="product-name">{{ item.productName }}</text>
						<text class="product-code">{{ item.productCode }}</text>
					</view>
					<view class="stock-info">
						<text class="stock-label">系统库存</text>
						<text class="stock-value">{{ item.systemQuantity || 0 }}</text>
					</view>
				</view>
				
				<view class="check-body">
					<view class="input-row">
						<text class="input-label">实际库存</text>
						<uv-input 
							v-model="item.actualQuantity" 
							type="number"
							placeholder="请输入实际库存"
							border="surround"
							:customStyle="{flex: 1, marginLeft: '12px'}"
						></uv-input>
					</view>
					<view class="diff-row" v-if="item.actualQuantity !== ''">
						<text class="diff-label">差异</text>
						<text class="diff-value" :class="getDiffClass(item)">
							{{ getDiffText(item) }}
						</text>
					</view>
				</view>
			</view>
		</view>

		<uv-empty text="暂无盘点数据" v-else mode="data"></uv-empty>

		<view class="action-bar">
			<uv-button type="primary" text="提交盘点结果" @click="handleSubmit" :disabled="!canSubmit"></uv-button>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			keyword: '',
			checkList: []
		}
	},
	computed: {
		canSubmit() {
			return this.checkList.some(item => item.actualQuantity !== '' && item.actualQuantity !== undefined)
		}
	},
	onLoad() {
		this.loadCheckList()
	},
	methods: {
		async loadCheckList() {
			uni.showLoading({ title: '加载中...' })
			try {
				const res = await this.$API.wms.check.list.get()
				uni.hideLoading()
				
				if (res.code === 200) {
					this.checkList = (res.data || []).map(item => ({
						...item,
						actualQuantity: ''
					}))
				}
			} catch (e) {
				uni.hideLoading()
				console.error('加载盘点列表失败', e)
			}
		},
		handleSearch() {
			this.loadCheckList()
		},
		getDiffClass(item) {
			const diff = parseInt(item.actualQuantity || 0) - parseInt(item.systemQuantity || 0)
			if (diff > 0) return 'positive'
			if (diff < 0) return 'negative'
			return 'zero'
		},
		getDiffText(item) {
			const diff = parseInt(item.actualQuantity || 0) - parseInt(item.systemQuantity || 0)
			if (diff > 0) return `+${diff}`
			if (diff < 0) return `${diff}`
			return '0'
		},
		async handleSubmit() {
			const checkData = this.checkList.filter(item => 
				item.actualQuantity !== '' && item.actualQuantity !== undefined
			)

			if (checkData.length === 0) {
				uni.showToast({ title: '请至少填写一项实际库存', icon: 'none' })
				return
			}

			uni.showLoading({ title: '提交中...' })
			try {
				const res = await this.$API.wms.check.quick.post(checkData)
				uni.hideLoading()
				
				if (res.code === 200) {
					uni.showToast({ title: '盘点成功', icon: 'success' })
					setTimeout(() => {
						uni.navigateBack()
					}, 1500)
				} else {
					uni.showToast({ title: res.msg || '盘点失败', icon: 'none' })
				}
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '盘点失败', icon: 'none' })
				console.error('盘点失败', e)
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.check-container {
	min-height: 100vh;
	background: #f5f7fa;
	padding-bottom: 80px;
}

.search-section {
	padding: 12px 16px;
	background: #fff;
}

.check-list {
	padding: 12px 16px;
}

.check-card {
	background: #fff;
	border-radius: 12px;
	padding: 16px;
	margin-bottom: 12px;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
	
	.check-header {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		margin-bottom: 16px;
		
		.product-info {
			flex: 1;
			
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
			flex-direction: column;
			align-items: flex-end;
			
			.stock-label {
				font-size: 12px;
				color: #999;
				margin-bottom: 4px;
			}
			
			.stock-value {
				font-size: 18px;
				font-weight: bold;
				color: #667eea;
			}
		}
	}
	
	.check-body {
		.input-row {
			display: flex;
			align-items: center;
			margin-bottom: 12px;
			
			.input-label {
				font-size: 14px;
				color: #666;
			}
		}
		
		.diff-row {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 12px;
			background: #f8f9fa;
			border-radius: 8px;
			
			.diff-label {
				font-size: 14px;
				color: #666;
			}
			
			.diff-value {
				font-size: 18px;
				font-weight: bold;
				
				&.positive {
					color: #4caf50;
				}
				
				&.negative {
					color: #f44336;
				}
				
				&.zero {
					color: #999;
				}
			}
		}
	}
}

.action-bar {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background: #fff;
	padding: 12px 16px;
	box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
}
</style>
