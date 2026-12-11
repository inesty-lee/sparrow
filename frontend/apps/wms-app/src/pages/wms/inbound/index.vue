<template>
	<view class="inbound-container">
		<view class="form-section">
			<view class="form-item">
				<text class="form-label required">商品</text>
				<view class="form-value" @click="selectProduct">
					<text :class="{'placeholder': !selectedProduct}">{{ selectedProduct?.name || '请选择商品' }}</text>
					<uv-icon name="arrow-right" size="16" color="#999"></uv-icon>
				</view>
			</view>
			
			<view class="form-item">
				<text class="form-label required">入库数量</text>
				<uv-input 
					v-model="quantity" 
					type="number"
					placeholder="请输入入库数量"
					border="none"
					:customStyle="{textAlign: 'right'}"
				></uv-input>
			</view>
			
			<view class="form-item">
				<text class="form-label">仓库</text>
				<view class="form-value" @click="selectWarehouse">
					<text :class="{'placeholder': !selectedWarehouse}">{{ selectedWarehouse?.name || '请选择仓库' }}</text>
					<uv-icon name="arrow-right" size="16" color="#999"></uv-icon>
				</view>
			</view>
			
			<view class="form-item">
				<text class="form-label">库位</text>
				<view class="form-value" @click="selectLocation">
					<text :class="{'placeholder': !selectedLocation}">{{ selectedLocation?.name || '请选择库位' }}</text>
					<uv-icon name="arrow-right" size="16" color="#999"></uv-icon>
				</view>
			</view>
			
			<view class="form-item">
				<text class="form-label">备注</text>
				<uv-textarea 
					v-model="remark" 
					placeholder="请输入备注信息"
					:maxlength="200"
					count
				></uv-textarea>
			</view>
		</view>

		<view class="action-section">
			<uv-button type="primary" text="确认入库" @click="handleSubmit" :disabled="!canSubmit"></uv-button>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			productId: null,
			selectedProduct: null,
			quantity: '',
			selectedWarehouse: null,
			selectedLocation: null,
			remark: ''
		}
	},
	computed: {
		canSubmit() {
			return this.selectedProduct && this.quantity > 0
		}
	},
	onLoad(options) {
		if (options.productId) {
			this.productId = options.productId
			this.loadProduct()
		}
	},
	methods: {
		async loadProduct() {
			try {
				const res = await this.$API.wms.product.detail.get(this.productId)
				if (res.code === 200) {
					this.selectedProduct = res.data
				}
			} catch (e) {
				console.error('加载商品信息失败', e)
			}
		},
		selectProduct() {
			uni.navigateTo({
				url: '/pages/wms/product/select',
				events: {
					onSelected: (product) => {
						this.selectedProduct = product
						this.productId = product.id
					}
				}
			})
		},
		selectWarehouse() {
			uni.navigateTo({
				url: '/pages/wms/warehouse/select',
				events: {
					onSelected: (warehouse) => {
						this.selectedWarehouse = warehouse
					}
				}
			})
		},
		selectLocation() {
			if (!this.selectedWarehouse) {
				uni.showToast({ title: '请先选择仓库', icon: 'none' })
				return
			}
			uni.navigateTo({
				url: `/pages/wms/location/select?warehouseId=${this.selectedWarehouse.id}`,
				events: {
					onSelected: (location) => {
						this.selectedLocation = location
					}
				}
			})
		},
		async handleSubmit() {
			if (!this.canSubmit) {
				return
			}

			uni.showLoading({ title: '提交中...' })
			try {
				const data = {
					productId: this.productId,
					quantity: parseInt(this.quantity),
					warehouseId: this.selectedWarehouse?.id,
					locationId: this.selectedLocation?.id,
					remark: this.remark
				}

				const res = await this.$API.wms.stock.inbound.post(data)
				uni.hideLoading()
				
				if (res.code === 200) {
					uni.showToast({ title: '入库成功', icon: 'success' })
					setTimeout(() => {
						uni.navigateBack()
					}, 1500)
				} else {
					uni.showToast({ title: res.msg || '入库失败', icon: 'none' })
				}
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '入库失败', icon: 'none' })
				console.error('入库失败', e)
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.inbound-container {
	min-height: 100vh;
	background: #f5f7fa;
	padding-bottom: 80px;
}

.form-section {
	background: #fff;
	margin-bottom: 12px;
	
	.form-item {
		display: flex;
		align-items: flex-start;
		padding: 16px;
		border-bottom: 1px solid #f0f0f0;
		
		&:last-child {
			border-bottom: none;
		}
		
		.form-label {
			width: 80px;
			font-size: 15px;
			color: #333;
			line-height: 24px;
			
			&.required::before {
				content: '*';
				color: #f44336;
				margin-right: 4px;
			}
		}
		
		.form-value {
			flex: 1;
			display: flex;
			align-items: center;
			justify-content: flex-end;
			
			text {
				font-size: 15px;
				color: #333;
				
				&.placeholder {
					color: #999;
				}
			}
		}
	}
}

.action-section {
	position: fixed;
	bottom: 0;
	left: 0;
	right: 0;
	background: #fff;
	padding: 12px 16px;
	box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
}
</style>
