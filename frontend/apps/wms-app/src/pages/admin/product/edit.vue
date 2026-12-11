<template>
	<view class="product-edit-page">
		<view class="form-section">
			<view class="form-item">
				<text class="form-label required">商品名称</text>
				<input type="text" v-model="form.name" placeholder="请输入商品名称" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">商品编码</text>
				<input type="text" v-model="form.code" placeholder="请输入商品编码" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label required">价格</text>
				<input type="digit" v-model="form.price" placeholder="请输入价格" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">规格</text>
				<input type="text" v-model="form.spec" placeholder="请输入规格" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">分类</text>
				<view class="form-value" @click="selectCategory">
					<text class="value-text" :class="{'placeholder': !form.categoryName}">{{ form.categoryName || '请选择分类' }}</text>
					<uv-icon name="arrow-right" size="18" color="#9ca3af"></uv-icon>
				</view>
			</view>
			<view class="form-item">
				<text class="form-label">单位</text>
				<input type="text" v-model="form.unit" placeholder="请输入单位（如：件、盒）" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">预警库存</text>
				<input type="number" v-model="form.alertQuantity" placeholder="库存低于此值时预警" class="form-input" />
			</view>
			<view class="form-item">
				<text class="form-label">商品描述</text>
				<textarea v-model="form.description" placeholder="请输入商品描述（选填）" class="form-textarea"></textarea>
			</view>
		</view>

		<view class="submit-btn" @click="handleSubmit">
			<text class="btn-text">{{ isEdit ? '保存修改' : '添加商品' }}</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			productId: null,
			isEdit: false,
			form: {
				name: '',
				code: '',
				price: '',
				spec: '',
				category: '',
				categoryName: '',
				unit: '件',
				alertQuantity: 10,
				description: ''
			}
		}
	},
	onLoad(options) {
		if (options.id) {
			this.productId = options.id
			this.isEdit = true
			this.loadDetail()
		}
	},
	methods: {
		async loadDetail() {
			try {
				const res = await this.$API.wms.product.detail.get(this.productId)
				if (res.code === 200) {
					this.form = { ...this.form, ...res.data }
				}
			} catch (e) {
				console.error('加载商品详情失败', e)
			}
		},
		selectCategory() {
			uni.showActionSheet({
				itemList: ['笔类', '纸张', '文件夹', '装订用品', '修正用品', '其他'],
				success: (res) => {
					const categories = ['pen', 'paper', 'folder', 'stapler', 'correction', 'other']
					const names = ['笔类', '纸张', '文件夹', '装订用品', '修正用品', '其他']
					this.form.category = categories[res.tapIndex]
					this.form.categoryName = names[res.tapIndex]
				}
			})
		},
		async handleSubmit() {
			if (!this.form.name) {
				uni.showToast({ title: '请输入商品名称', icon: 'none' })
				return
			}
			if (!this.form.price) {
				uni.showToast({ title: '请输入价格', icon: 'none' })
				return
			}

			uni.showLoading({ title: '提交中...' })
			try {
				let res
				if (this.isEdit) {
					res = await this.$API.wms.product.update.put({ ...this.form, id: this.productId })
				} else {
					res = await this.$API.wms.product.create.post(this.form)
				}
				uni.hideLoading()

				if (res.code === 200) {
					uni.showToast({ title: this.isEdit ? '修改成功' : '添加成功', icon: 'success' })
					setTimeout(() => {
						uni.navigateBack()
					}, 1500)
				}
			} catch (e) {
				uni.hideLoading()
				uni.showToast({ title: '操作失败', icon: 'none' })
			}
		}
	}
}
</script>

<style lang="scss" scoped>
.product-edit-page {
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

			&.required::before {
				content: '*';
				color: #ef4444;
				margin-right: 4rpx;
			}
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
	background: linear-gradient(135deg, #3b82f6, #1d4ed8);
	border-radius: 20rpx;
	text-align: center;

	.btn-text {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff;
	}
}
</style>
