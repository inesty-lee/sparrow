<template>
    <view class="page" v-if="product">
        <swiper v-if="images.length" class="swiper" indicator-dots circular indicator-active-color="#ffffff">
            <swiper-item v-for="(image, index) in images" :key="index">
                <image :src="image" mode="aspectFill" class="swiper-image" />
            </swiper-item>
        </swiper>
        <view v-else class="swiper placeholder">{{ (product.name || '产').slice(0, 1) }}</view>

        <view class="panel">
            <view class="name">{{ product.name }}</view>
            <view class="price">{{ formatPrice(product.price) }}</view>
            <view class="tags">
                <text v-for="(item, index) in metaList" :key="index" class="tag">{{ item }}</text>
            </view>
            <view v-if="product.description" class="description">{{ product.description }}</view>
        </view>

        <view v-if="product.detail" class="panel">
            <view class="section-title">产品详情</view>
            <rich-text :nodes="detailHtml"></rich-text>
        </view>

        <view class="bottom-bar">
            <button class="contact-btn" @click="goContact">联系我们</button>
        </view>
    </view>

    <view v-else-if="error" class="state">{{ error }}</view>
    <view v-else class="state">加载中...</view>
</template>

<script>
import { get, resolveAssetUrl } from '@/utils/http'

export default {
    data() {
        return {
            id: null,
            product: null,
            error: ''
        }
    },
    computed: {
        images() {
            if (!this.product) return []
            const list = []
            if (this.product.imageUrl) list.push(resolveAssetUrl(this.product.imageUrl))
            ;(this.product.images || []).forEach(image => {
                const url = resolveAssetUrl(image)
                if (url && !list.includes(url)) list.push(url)
            })
            return list
        },
        metaList() {
            if (!this.product) return []
            return [
                this.product.categoryName,
                this.product.spec,
                this.product.model,
                this.product.color,
                this.product.unitName
            ].filter(Boolean)
        },
        detailHtml() {
            if (!this.product || !this.product.detail) return ''
            return this.product.detail.replace(
                /(src|href)=["'](\/[^"']+)["']/gi,
                (match, attr, url) => `${attr}="${resolveAssetUrl(url)}"`
            )
        }
    },
    onLoad(options) {
        this.id = options.id
        this.load()
    },
    methods: {
        async load() {
            if (!this.id) {
                this.error = '缺少商品参数'
                return
            }
            try {
                this.product = await get(`/api/open/v1/catalog/products/${this.id}`)
                if (this.product && this.product.name) {
                    uni.setNavigationBarTitle({ title: this.product.name })
                }
            } catch (e) {
                this.error = e.message || '商品不存在或已下架'
            }
        },
        goContact() {
            uni.switchTab({ url: '/pages/company/index' })
        },
        formatPrice(price) {
            if (price === null || price === undefined || price === '') return '面议'
            return `¥ ${Number(price).toFixed(2)}`
        }
    }
}
</script>

<style scoped lang="scss">
.page {
    min-height: 100vh;
    padding-bottom: 150rpx;
}

.swiper {
    width: 100%;
    height: 620rpx;
    background: #eef1f6;
}

.swiper-image {
    width: 100%;
    height: 100%;
}

.placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 140rpx;
    font-weight: 700;
    color: #c2cad6;
}

.panel {
    margin: 24rpx 32rpx 0;
    padding: 32rpx;
    border-radius: 20rpx;
    background: #ffffff;
}

.name {
    font-size: 36rpx;
    font-weight: 700;
    line-height: 1.4;
}

.price {
    margin-top: 16rpx;
    color: #d9480f;
    font-size: 40rpx;
    font-weight: 700;
}

.tags {
    display: flex;
    flex-wrap: wrap;
    margin-top: 18rpx;
}

.tag {
    margin: 0 12rpx 12rpx 0;
    padding: 8rpx 20rpx;
    border-radius: 8rpx;
    background: #f2f4f7;
    color: #5c6470;
    font-size: 24rpx;
}

.description {
    margin-top: 20rpx;
    color: #5c6470;
    font-size: 28rpx;
    line-height: 1.7;
}

.section-title {
    margin-bottom: 20rpx;
    font-size: 30rpx;
    font-weight: 600;
}

.bottom-bar {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    padding: 20rpx 32rpx calc(20rpx + env(safe-area-inset-bottom));
    background: #ffffff;
    box-shadow: 0 -8rpx 24rpx rgba(16, 35, 63, 0.06);
}

.contact-btn {
    height: 84rpx;
    line-height: 84rpx;
    border-radius: 999rpx;
    background: #1f6feb;
    color: #ffffff;
    font-size: 30rpx;
}

.state {
    padding: 160rpx 40rpx;
    text-align: center;
    color: #8a8f99;
    font-size: 28rpx;
}
</style>
