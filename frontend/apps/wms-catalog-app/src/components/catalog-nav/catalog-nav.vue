<template>
    <view class="catalog-nav">
        <view
            class="nav-item"
            :class="{ active: current === 'products' }"
            @click="go('/pages/index/index', 'products')"
        >
            <text class="nav-text">产品</text>
        </view>
        <view
            class="nav-item"
            :class="{ active: current === 'company' }"
            @click="go('/pages/company/index', 'company')"
        >
            <text class="nav-text">联系我们</text>
        </view>
    </view>
</template>

<script>
export default {
    name: 'CatalogNav',
    props: {
        current: {
            type: String,
            default: 'products'
        }
    },
    methods: {
        go(url, key) {
            if (key === this.current) return
            uni.reLaunch({ url })
        }
    }
}
</script>

<style scoped>
.catalog-nav {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 99;
    display: flex;
    height: 100rpx;
    padding-bottom: constant(safe-area-inset-bottom);
    padding-bottom: env(safe-area-inset-bottom);
    background: #ffffff;
    border-top: 1rpx solid #eef1f6;
}

.nav-item {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
}

.nav-text {
    font-size: 26rpx;
    color: #8a8f99;
}

.nav-item.active .nav-text {
    color: #1f6feb;
    font-weight: 600;
}
</style>
