<template>
    <movable-area class="movable-area">
        <movable-view class="fixed-ball" direction="vertical" :y="top">
            <view class="fixed-ball-item bg-primary" @click="goHome">
                <uv-icon name="home-fill" color="#fff" size="24px"></uv-icon>
            </view>
        </movable-view>
    </movable-area>
</template>

<script>
    export default {
        data() {
            return {
                // 悬浮按钮与页面顶部的距离
                top: 0
            }
        },
        created() {
            let systemInfo = uni.getSystemInfoSync();
            this.top = systemInfo.safeArea.height - 180;
        },
        methods: {
            // 返回首页
            goHome() {
                uni.$uv.route({
                    url: '/pages/index/index'
                });
            }
        }
    }
</script>

<style lang="scss" scoped>
    .movable-area {
        width: 100%;
        height: 100%;
        position: fixed;
        top: 0;
        left: 0;
        z-index: 3;
        pointer-events: none;
    }

    .fixed-ball {
        width: 55px;
        height: 180px;
        left: auto;
        right: var(--window-right);
        pointer-events: auto;

        .fixed-ball-item {
            width: 40px;
            height: 40px;
            border-radius: 100%;
            background-color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 0 10px rgba(0, 0, 0, .2);

            &+.fixed-ball-item {
                margin-top: 10px;
            }
        }
    }
</style>