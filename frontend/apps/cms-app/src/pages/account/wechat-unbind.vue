<template>
	<view class="column-layout">
		<view class="scroll-box">

			<view class="box-body" v-if="binded.wechatName">
				<view class="wechat bg-primary p-2">
					<view class="d-flex justify-content-center">
						<uv-avatar :src="$FILTER.imgUrlFilter(binded.wechatAvatar)" size="64"></uv-avatar>
					</view>
					<view class="text-center mt-2">
						<text class="fz-xlg fw-lg">{{binded.wechatName}}</text>
					</view>
				</view>
				<uv-list border>
					<uv-list-item :show-extra-icon="true" border clickable :extra-icon="{icon:'email'}" :title="`登录账号 `+data.loginEmail" @click="bindEmail"></uv-list-item>
					<uv-list-item :show-extra-icon="true" border clickable :extra-icon="{icon:'phone'}" :title="`绑定手机 ` +data.loginPhone" @click="bindPhone"></uv-list-item>
				</uv-list>
			</view>

			<view v-else>
				<view class="box-body" v-if="loading">
					<uv-loading-icon />
				</view>
				<uv-empty text="暂无绑定微信账号" v-else />
			</view>
		</view>
		<view class="fixed-box">
			<view class="box-body">
				<uv-button type="primary" text="解绑" :loading="loading" @click="handleSubmit"></uv-button>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				loading: false,
				// 已绑定数据
				binded: {
					wechatAvatar: '',
					wechatName: ''
				},
				data:{}
			}
		},
		onLoad(options) {
			// 获取已绑定数据
			this.getBinded();
		},
		methods: {
			// 获取已绑定数据
			async getBinded() {
				this.loading = true;
				let res = await this.$API.student.info.myUser.get();
				if(res.data){
					this.loading = false
				    this.binded.wechatName = res.data.realName
					this.binded.wechatAvatar = res.data.headFileName
					this.data = res.data || {}
				}
			},
			// 绑定按钮
			handleSubmit() {
				this.loading = true;
				// 模拟后台接口交互数据
				setTimeout(() => {
					uni.showToast({
						icon: 'none',
						title: '操作成功'
					});
					// 移除loading效果
					this.loading = false;
				}, 1000)
			}
		}
	}
</script>

<style scoped lang="scss">

</style>