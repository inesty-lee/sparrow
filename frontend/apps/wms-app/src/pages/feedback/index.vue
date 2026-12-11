<template>
	<view class="page">
		<view class="form-section">
			<view class="form-item">
				<text class="form-label">反馈类型</text>
				<view class="type-list">
					<view 
						class="type-item" 
						:class="{ active: form.type === item.value }" 
						v-for="item in typeList" 
						:key="item.value"
						@click="form.type = item.value"
					>
						<text class="type-text">{{ item.label }}</text>
					</view>
				</view>
			</view>

			<view class="form-item">
				<text class="form-label">问题描述</text>
				<textarea 
					class="form-textarea" 
					v-model="form.content" 
					placeholder="请详细描述您遇到的问题或建议，我们将尽快处理"
					:maxlength="500"
				></textarea>
				<view class="word-count">
					<text>{{ form.content.length }}/500</text>
				</view>
			</view>

			<view class="form-item">
				<text class="form-label">上传图片</text>
				<text class="form-tip">（选填，最多3张）</text>
				<view class="image-list">
					<view class="image-item" v-for="(img, index) in imageList" :key="index">
						<uv-image :src="img" width="160rpx" height="160rpx" mode="aspectFill"></uv-image>
						<view class="image-delete" @click="deleteImage(index)">
							<uv-icon name="close" size="12" color="#fff"></uv-icon>
						</view>
					</view>
					<view class="image-add" v-if="imageList.length < 3" @click="chooseImage">
						<uv-icon name="plus" size="24" color="#94A3B8"></uv-icon>
						<text class="add-text">添加图片</text>
					</view>
				</view>
			</view>

			<view class="form-item">
				<text class="form-label">联系方式</text>
				<text class="form-tip">（选填）</text>
				<input 
					class="form-input" 
					v-model="form.contact" 
					placeholder="请输入手机号或邮箱，方便我们联系您"
				/>
			</view>
		</view>

		<view class="submit-btn" :class="{ disabled: !canSubmit }" @click="handleSubmit">
			<text class="submit-text">提交反馈</text>
		</view>

		<view class="tips-section">
			<text class="tips-title">温馨提示</text>
			<text class="tips-content">• 您的反馈将帮助我们改进产品体验</text>
			<text class="tips-content">• 我们会在1-3个工作日内处理您的反馈</text>
			<text class="tips-content">• 如有紧急问题，请联系客服热线：400-xxx-xxxx</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			typeList: [
				{ label: '功能异常', value: 'bug' },
				{ label: '产品建议', value: 'suggestion' },
				{ label: '投诉举报', value: 'complaint' },
				{ label: '其他', value: 'other' }
			],
			form: {
				type: 'bug',
				content: '',
				contact: ''
			},
			imageList: []
		}
	},
	computed: {
		canSubmit() {
			return this.form.content.trim().length >= 10
		}
	},
	methods: {
		chooseImage() {
			uni.chooseImage({
				count: 3 - this.imageList.length,
				sizeType: ['compressed'],
				sourceType: ['album', 'camera'],
				success: (res) => {
					this.imageList = [...this.imageList, ...res.tempFilePaths].slice(0, 3)
				}
			})
		},
		deleteImage(index) {
			this.imageList.splice(index, 1)
		},
		async handleSubmit() {
			if (!this.canSubmit) {
				uni.showToast({ title: '请至少输入10个字', icon: 'none' })
				return
			}

			uni.showLoading({ title: '提交中...' })

			try {
				const uploadedUrls = []
				for (const img of this.imageList) {
					const url = await this.uploadImage(img)
					if (url) uploadedUrls.push(url)
				}

				const res = await this.$API.sys.feedback.post({
					type: this.form.type,
					content: this.form.content,
					images: uploadedUrls.join(','),
					contact: this.form.contact
				})

				uni.hideLoading()

				if (res.code === 200) {
					uni.showToast({ title: '提交成功', icon: 'success' })
					setTimeout(() => {
						uni.navigateBack()
					}, 1500)
				} else {
					uni.showToast({ title: res.message || '提交失败', icon: 'none' })
				}
			} catch (e) {
				uni.hideLoading()
				console.error('提交反馈失败', e)
				uni.showToast({ title: '提交失败，请重试', icon: 'none' })
			}
		},
		uploadImage(filePath) {
			return new Promise((resolve) => {
				uni.uploadFile({
					url: this.$CONFIG.API_URL + '/api/infra/file/upload',
					filePath: filePath,
					name: 'file',
					header: {
						'Authorization': this.$TOOL.data.get('TOKEN')
					},
					success: (res) => {
						try {
							const data = JSON.parse(res.data)
							if (data.code === 200 && data.data) {
								resolve(data.data)
							} else {
								resolve(null)
							}
						} catch (e) {
							resolve(null)
						}
					},
					fail: () => resolve(null)
				})
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.page {
	min-height: 100vh;
	background: #F1F5F9;
	padding: 24rpx 32rpx;
}

.form-section {
	background: #fff;
	border-radius: 20rpx;
	padding: 24rpx;
	margin-bottom: 32rpx;
}

.form-item {
	margin-bottom: 32rpx;

	&:last-child {
		margin-bottom: 0;
	}

	.form-label {
		font-size: 28rpx;
		font-weight: 600;
		color: #1E293B;
		display: block;
		margin-bottom: 16rpx;
	}

	.form-tip {
		font-size: 24rpx;
		color: #94A3B8;
		margin-left: 8rpx;
	}
}

.type-list {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;

	.type-item {
		padding: 16rpx 32rpx;
		background: #F1F5F9;
		border-radius: 12rpx;
		border: 2rpx solid transparent;
		transition: all 0.2s;

		&.active {
			background: #EFF6FF;
			border-color: #3B82F6;

			.type-text {
				color: #3B82F6;
			}
		}

		.type-text {
			font-size: 26rpx;
			color: #64748B;
		}
	}
}

.form-textarea {
	width: 100%;
	height: 240rpx;
	background: #F8FAFC;
	border-radius: 12rpx;
	padding: 20rpx;
	font-size: 28rpx;
	color: #1E293B;
	box-sizing: border-box;
}

.word-count {
	text-align: right;
	margin-top: 8rpx;

	text {
		font-size: 24rpx;
		color: #94A3B8;
	}
}

.image-list {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
	margin-top: 16rpx;

	.image-item {
		position: relative;

		.image-delete {
			position: absolute;
			top: -8rpx;
			right: -8rpx;
			width: 36rpx;
			height: 36rpx;
			background: #EF4444;
			border-radius: 50%;
			display: flex;
			align-items: center;
			justify-content: center;
		}
	}

	.image-add {
		width: 160rpx;
		height: 160rpx;
		background: #F8FAFC;
		border: 2rpx dashed #CBD5E1;
		border-radius: 12rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 8rpx;

		.add-text {
			font-size: 22rpx;
			color: #94A3B8;
		}
	}
}

.form-input {
	width: 100%;
	height: 80rpx;
	background: #F8FAFC;
	border-radius: 12rpx;
	padding: 0 20rpx;
	font-size: 28rpx;
	color: #1E293B;
	box-sizing: border-box;
}

.submit-btn {
	background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
	border-radius: 16rpx;
	padding: 28rpx;
	text-align: center;
	margin-bottom: 32rpx;
	box-shadow: 0 8rpx 24rpx rgba(59, 130, 246, 0.3);

	&.disabled {
		background: #CBD5E1;
		box-shadow: none;
	}

	.submit-text {
		font-size: 32rpx;
		font-weight: 600;
		color: #fff;
	}
}

.tips-section {
	background: #fff;
	border-radius: 20rpx;
	padding: 24rpx;

	.tips-title {
		font-size: 26rpx;
		font-weight: 600;
		color: #1E293B;
		display: block;
		margin-bottom: 16rpx;
	}

	.tips-content {
		font-size: 24rpx;
		color: #64748B;
		display: block;
		line-height: 1.8;
	}
}
</style>
