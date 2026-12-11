<template>
    <view class="page-container">
        <view class="cms-page-content" v-if="pageData.id">
            <view class="page-header">
                <text class="page-title">{{ pageData.title }}</text>
            </view>
            <view class="page-body">
                <uv-parse :content="pageData.content"></uv-parse>
            </view>
        </view>
        <view class="loading-container" v-if="loading">
            <uv-loading-icon mode="circle" size="40"></uv-loading-icon>
        </view>
        <view class="empty-container" v-if="!loading && !pageData.id">
            <uv-empty text="页面不存在" />
        </view>
    </view>
</template>

<script>
export default {
    data() {
        return {
            loading: false,
            slug: '',
            pageData: {}
        }
    },
    onLoad(options) {
        if (options.slug) {
            this.slug = options.slug;
            this.getPageData(options.slug);
        }
    },
    methods: {
        async getPageData(slug) {
            this.loading = true;
            try {
                const res = await this.$API.category.page.get(slug);
                if (res.code === 200 && res.data) {
                    this.pageData = res.data;
                    if (this.pageData.title) {
                        uni.setNavigationBarTitle({ title: this.pageData.title });
                    }
                }
            } catch (e) {
                console.error('获取页面数据失败', e);
            }
            this.loading = false;
        }
    }
}
</script>

<style scoped lang="scss">
.page-container {
    min-height: 100vh;
    background-color: var(--bg-color);
}

.cms-page-content {
    background-color: var(--bg-card);
    margin: 16px;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px var(--shadow-color);
}

.page-header {
    padding-bottom: 16px;
    border-bottom: 1px solid var(--border-color);
    margin-bottom: 16px;
}

.page-title {
    font-size: 22px;
    font-weight: 600;
    color: var(--text-color);
    line-height: 1.4;
}

.page-body {
    font-size: 15px;
    color: var(--text-color);
    line-height: 1.8;

    :deep(img) { max-width: 100%; height: auto; border-radius: 4px; }
    :deep(p) { margin-bottom: 12px; }
}

.loading-container, .empty-container {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 50vh;
}
</style>
