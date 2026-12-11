<template>
    <view class="box-body">
        <view class="d-flex justify-content-center">
            <uv-image :src="$FILTER.staticFilter('images/404_icon.png')" width="300px" height="300px"></uv-image>
        </view>
        <view class="text-center pt-5 pb-5">
            <view class="fz-lg fw-lg">404错误</view>
            <view class="text-muted mt-2">您正在寻找的“{{nextPath}}”页面不存在</view>
        </view>
        <view class="d-flex justify-content-center">
            <uv-button type="primary" text="返回首页" @click="goHome"></uv-button>
        </view>
    </view>
</template>

<script>
    export default {
        data() {
            return {
                // 重定向页面
                nextPath: ''
            }
        },
        onLoad(options) {
            this.nextPath = options.path ? decodeURIComponent(options.path) : '';
        },
        methods: {
            // 返回首页
            goHome() {
                uni.$uv.route({
                    url: '/pages/index/index',
                    type: 'redirectTo'
                });
            }
        }
    }
</script>

<style scoped lang="scss">

</style>