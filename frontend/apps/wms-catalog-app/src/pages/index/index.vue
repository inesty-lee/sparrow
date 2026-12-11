<template>
    <view class="page">
        <view class="hero">
            <view class="hero-kicker">PRODUCT CATALOG</view>
            <view class="hero-title">{{ companyName }}</view>
            <view class="hero-sub">精选产品 · 稳定供应 · 欢迎咨询</view>
        </view>

        <view class="search">
            <input
                v-model="keyword"
                class="search-input"
                confirm-type="search"
                placeholder="搜索产品名称"
                @confirm="search"
            />
            <text class="search-btn" @click="search">搜索</text>
        </view>

        <view class="chips">
            <view :class="['chip', activeCategory === null ? 'active' : '']" @click="selectCategory(null)">全部</view>
            <view
                v-for="category in categories"
                :key="category.id"
                :class="['chip', activeCategory === category.id ? 'active' : '']"
                @click="selectCategory(category.id)"
            >{{ category.name }}</view>
        </view>

        <view v-if="loading && list.length === 0" class="state">加载中...</view>
        <view v-else-if="list.length === 0" class="state">暂无产品</view>

        <view class="grid">
            <view v-for="item in list" :key="item.id" class="card" @click="openDetail(item)">
                <image v-if="item.imageUrl" :src="resolveAssetUrl(item.imageUrl)" mode="aspectFill" class="thumb" />
                <view v-else class="thumb thumb-placeholder">{{ (item.name || '产').slice(0, 1) }}</view>
                <view class="card-body">
                    <view class="name">{{ item.name }}</view>
                    <view class="meta">{{ metaText(item) }}</view>
                    <view class="price">{{ formatPrice(item.price) }}</view>
                </view>
            </view>
        </view>

        <view v-if="list.length" class="footer">
            {{ finished ? '已经到底了' : (loading ? '加载中...' : '上拉加载更多') }}
        </view>

        <catalog-nav current="products" />
    </view>
</template>

<script>
import { get, resolveAssetUrl } from '@/utils/http'

export default {
    data() {
        return {
            companyName: import.meta.env.VITE_APP_COMPANY_NAME || 'Sparrow 产品中心',
            keyword: '',
            categories: [],
            activeCategory: null,
            list: [],
            pageNumber: 1,
            pageSize: 10,
            total: 0,
            loading: false,
            finished: false
        }
    },
    onLoad() {
        this.loadCategories()
        this.loadProducts(true)
    },
    onPullDownRefresh() {
        this.loadProducts(true).finally(() => uni.stopPullDownRefresh())
    },
    onReachBottom() {
        if (!this.finished && !this.loading) {
            this.loadProducts(false)
        }
    },
    methods: {
        async loadCategories() {
            try {
                this.categories = await get('/api/open/v1/catalog/categories') || []
            } catch (e) {
                this.categories = []
            }
        },
        async loadProducts(reset) {
            if (this.loading) return
            this.loading = true
            const page = reset ? 1 : this.pageNumber
            try {
                const data = await get('/api/open/v1/catalog/products', {
                    pageNumber: page,
                    pageSize: this.pageSize,
                    categoryId: this.activeCategory,
                    keyword: this.keyword || undefined
                })
                const records = data.records || []
                this.list = reset ? records : this.list.concat(records)
                this.total = Number(data.totalRow || 0)
                this.pageNumber = page + 1
                this.finished = this.list.length >= this.total
            } catch (e) {
                uni.showToast({ title: e.message || '加载失败', icon: 'none' })
            } finally {
                this.loading = false
            }
        },
        search() {
            this.loadProducts(true)
        },
        selectCategory(id) {
            if (this.activeCategory === id) return
            this.activeCategory = id
            this.loadProducts(true)
        },
        openDetail(item) {
            uni.navigateTo({ url: `/pages/product/detail?id=${item.id}` })
        },
        resolveAssetUrl,
        metaText(item) {
            return [item.spec, item.model, item.color].filter(Boolean).join(' / ') || '规格欢迎咨询'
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
    padding-bottom: 140rpx;
}

.hero {
    padding: 56rpx 40rpx 48rpx;
    background: linear-gradient(135deg, #10233f 0%, #1f4d8a 100%);
    color: #ffffff;
}

.hero-kicker {
    font-size: 22rpx;
    letter-spacing: 6rpx;
    opacity: 0.65;
}

.hero-title {
    margin-top: 18rpx;
    font-size: 44rpx;
    font-weight: 700;
    line-height: 1.3;
}

.hero-sub {
    margin-top: 12rpx;
    font-size: 26rpx;
    opacity: 0.78;
}

.search {
    display: flex;
    align-items: center;
    margin: -28rpx 32rpx 0;
    padding: 10rpx 12rpx 10rpx 28rpx;
    border-radius: 999rpx;
    background: #ffffff;
    box-shadow: 0 12rpx 32rpx rgba(16, 35, 63, 0.12);
}

.search-input {
    flex: 1;
    height: 64rpx;
    font-size: 28rpx;
}

.search-btn {
    padding: 0 28rpx;
    height: 64rpx;
    line-height: 64rpx;
    border-radius: 999rpx;
    background: #1f6feb;
    color: #ffffff;
    font-size: 26rpx;
}

.chips {
    display: flex;
    flex-wrap: wrap;
    margin-top: 28rpx;
    padding: 0 32rpx;
}

.chip {
    display: inline-block;
    margin: 0 16rpx 16rpx 0;
    padding: 12rpx 28rpx;
    border-radius: 999rpx;
    background: #ffffff;
    color: #5c6470;
    font-size: 26rpx;
}

.chip.active {
    background: #1f2329;
    color: #ffffff;
}

.state {
    padding: 80rpx 0;
    text-align: center;
    color: #8a8f99;
    font-size: 26rpx;
}

.grid {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    padding: 24rpx 32rpx 0;
}

.card {
    width: calc(50% - 12rpx);
    margin-bottom: 24rpx;
    border-radius: 20rpx;
    background: #ffffff;
    overflow: hidden;
    box-shadow: 0 8rpx 24rpx rgba(16, 35, 63, 0.06);
}

.thumb {
    width: 100%;
    height: 300rpx;
    background: #eef1f6;
}

.thumb-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 80rpx;
    font-weight: 700;
    color: #c2cad6;
}

.card-body {
    padding: 20rpx 22rpx 24rpx;
}

.name {
    font-size: 28rpx;
    font-weight: 600;
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
}

.meta {
    margin-top: 8rpx;
    font-size: 22rpx;
    color: #8a8f99;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
}

.price {
    margin-top: 14rpx;
    color: #d9480f;
    font-size: 30rpx;
    font-weight: 700;
}

.footer {
    padding: 20rpx 0 40rpx;
    text-align: center;
    font-size: 24rpx;
    color: #a0a6b0;
}
</style>
