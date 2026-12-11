<template>
    <view class="page">
        <view class="header">
            <view class="header-kicker">ABOUT US</view>
            <view class="header-title">{{ companyName }}</view>
            <view class="header-sub">{{ slogan }}</view>
        </view>

        <view class="panel">
            <view class="section-title">公司介绍</view>
            <view class="paragraph">{{ intro }}</view>
        </view>

        <view class="panel">
            <view class="section-title">联系方式</view>
            <view class="row" @click="call">
                <text class="row-label">联系电话</text>
                <text class="row-value">{{ phone }}</text>
            </view>
            <view class="row">
                <text class="row-label">公司地址</text>
                <text class="row-value">{{ address }}</text>
            </view>
            <view class="row">
                <text class="row-label">营业时间</text>
                <text class="row-value">{{ businessHours }}</text>
            </view>
        </view>

        <view class="actions">
            <button class="primary" @click="call">拨打电话</button>
        </view>

        <catalog-nav current="company" />
    </view>
</template>

<script>
export default {
    data() {
        return {
            companyName: import.meta.env.VITE_APP_COMPANY_NAME || 'Sparrow 产品中心',
            slogan: import.meta.env.VITE_APP_COMPANY_SLOGAN || '专注产品与服务，期待与您合作',
            intro: import.meta.env.VITE_APP_COMPANY_INTRO || '我们专注于为客户提供稳定可靠的产品与配套服务，支持批量采购与定制咨询。',
            phone: import.meta.env.VITE_APP_COMPANY_PHONE || '400-000-0000',
            address: import.meta.env.VITE_APP_COMPANY_ADDRESS || '请在环境变量中配置公司地址',
            businessHours: import.meta.env.VITE_APP_COMPANY_HOURS || '周一至周五 09:00 - 18:00'
        }
    },
    methods: {
        call() {
            if (!this.phone) return
            uni.makePhoneCall({ phoneNumber: this.phone })
        }
    }
}
</script>

<style scoped lang="scss">
.page {
    min-height: 100vh;
    padding-bottom: 160rpx;
}

.header {
    padding: 56rpx 40rpx 48rpx;
    background: linear-gradient(135deg, #10233f 0%, #1f4d8a 100%);
    color: #ffffff;
}

.header-kicker {
    font-size: 22rpx;
    letter-spacing: 6rpx;
    opacity: 0.65;
}

.header-title {
    margin-top: 18rpx;
    font-size: 42rpx;
    font-weight: 700;
}

.header-sub {
    margin-top: 12rpx;
    font-size: 26rpx;
    opacity: 0.78;
}

.panel {
    margin: 24rpx 32rpx 0;
    padding: 32rpx;
    border-radius: 20rpx;
    background: #ffffff;
}

.section-title {
    margin-bottom: 18rpx;
    font-size: 30rpx;
    font-weight: 600;
}

.paragraph {
    color: #5c6470;
    font-size: 28rpx;
    line-height: 1.8;
}

.row {
    display: flex;
    justify-content: space-between;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f2f5;
}

.row:last-child {
    border-bottom: none;
}

.row-label {
    color: #8a8f99;
    font-size: 26rpx;
}

.row-value {
    flex: 1;
    margin-left: 32rpx;
    text-align: right;
    color: #1f2329;
    font-size: 26rpx;
}

.actions {
    padding: 40rpx 32rpx 0;
}

.primary {
    height: 84rpx;
    line-height: 84rpx;
    border-radius: 999rpx;
    background: #1f6feb;
    color: #ffffff;
    font-size: 30rpx;
}
</style>
