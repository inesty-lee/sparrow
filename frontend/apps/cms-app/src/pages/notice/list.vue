<template>
    <view class="page-container">
        <view class="fixed-top" style="z-index:10;">
            <view class="box-body-sm bg-white">
                <uv-search v-model="list.params.title" placeholder="搜索文章" :animation="true" @custom="search"
                    @search="search" @clear="search"></uv-search>
            </view>
            <view class="category-tabs" v-if="categoryList.length > 0">
                <scroll-view scroll-x class="category-scroll">
                    <view class="tab-item" :class="{ active: list.params.categoryId === null }" @click="selectCategory(null)">
                        全部
                    </view>
                    <view
                        v-for="cat in categoryList"
                        :key="cat.id"
                        class="tab-item"
                        :class="{ active: list.params.categoryId === cat.id }"
                        @click="selectCategory(cat.id)"
                    >
                        {{ cat.name }}
                    </view>
                </scroll-view>
            </view>
        </view>
        <uv-gap :height="categoryList.length > 0 ? 88 : 54" />
        <view class="custom-list" v-if="list.data && list.data.length>0">
            <uv-list>
                <uv-list-item v-for="(item,index) in list.data" :key="index">
                    <view class="article-item" @click="goDetail(item)">
                        <view class="article-content">
                            <view class="article-title uv-line-2">{{ item.title }}</view>
                            <view class="article-summary uv-line-2" v-if="item.summary">{{ item.summary }}</view>
                            <view class="article-meta">
                                <text class="meta-item">{{ item.publishTime || item.createTime }}</text>
                                <view class="meta-item" v-if="item.viewCount">
                                    <uv-icon name="eye" size="12" color="#999"></uv-icon>
                                    <text>{{ item.viewCount }}</text>
                                </view>
                                <view class="meta-item" v-if="item.commentCount">
                                    <uv-icon name="chat" size="12" color="#999"></uv-icon>
                                    <text>{{ item.commentCount }}</text>
                                </view>
                                <text class="meta-item" v-if="item.author">{{ item.author }}</text>
                            </view>
                        </view>
                        <view class="article-cover" v-if="item.coverImage">
                            <uv-image :src="$FILTER.imgUrlFilter(item.coverImage)" width="100px" height="70px"
                                radius="4px" mode="aspectFill"></uv-image>
                        </view>
                    </view>
                </uv-list-item>
            </uv-list>
            <uv-load-more :status="list.loadStatus" line @loadmore="loadMore" />
        </view>
        <view v-else>
            <view class="box-body" v-if="list.loadStatus=='loading'">
                <uv-loading-icon />
            </view>
            <uv-empty text="暂无文章" v-else />
        </view>
        <view class="custom-back-top">
            <uv-back-top :scroll-top="scrollTop" />
        </view>
    </view>
</template>

<script>
    export default {
        data() {
            return {
                scrollTop: 0,
                categoryList: [],
                list: {
                    loadStatus: 'loadmore',
                    params: {
                        pageNumber: 1,
                        pageSize: 20,
                        title: '',
                        categoryId: null
                    },
                    data: []
                }
            }
        },
        onLoad(options) {
            if (options.categoryId) {
                this.list.params.categoryId = Number(options.categoryId);
            }
            uni.setNavigationBarTitle({
                title: '文章列表'
            });
            this.getCategoryList();
            this.search();
        },
        onPullDownRefresh() {
            this.search();
            setTimeout(() => {
                uni.stopPullDownRefresh();
            }, 1000);
        },
        onReachBottom() {
            this.loadMore();
        },
        onPageScroll(e) {
            this.scrollTop = e.scrollTop;
        },
        methods: {
            async getCategoryList() {
                try {
                    const res = await this.$API.category.list.get();
                    if (res.code === 200) {
                        this.categoryList = res.data || [];
                    }
                } catch (e) {
                    console.error('获取分类列表失败', e);
                }
            },
            selectCategory(categoryId) {
                this.list.params.categoryId = categoryId;
                this.search();
            },
            search() {
                this.list.params.pageNumber = 1;
                this.list.data = [];
                this.getList();
            },
            async getList() {
                this.list.loadStatus = 'loading';
                try {
                    const res = await this.$API.article.page.get(this.list.params);
                    if (res.code === 200) {
                        const rows = res.data.records || [];
                        const totalPage = res.data.totalPage || res.data.pages || 1;
                        this.list.data.push(...rows);
                        this.list.loadStatus = this.list.params.pageNumber < totalPage ? 'loadmore' : 'nomore';
                    } else {
                        this.list.loadStatus = 'nomore';
                    }
                } catch (e) {
                    console.error('获取文章列表失败', e);
                    this.list.loadStatus = 'nomore';
                }
            },
            loadMore() {
                if (this.list.loadStatus === 'loadmore') {
                    this.list.params.pageNumber += 1;
                    this.getList();
                }
            },
            goDetail(item) {
                uni.$uv.route({
                    url: '/pages/notice/detail',
                    params: {
                        id: item.id,
                        name: '文章详情'
                    }
                });
            }
        }
    }
</script>

<style scoped lang="scss">
.page-container {
    min-height: 100vh;
    background-color: var(--bg-color);
    transition: background-color 0.3s ease;
}

.category-tabs {
    background-color: var(--bg-card);
    border-bottom: 1px solid var(--border-color);
    padding-top: 4px;
}

.category-scroll {
    white-space: nowrap;
    padding: 4px 0;
}

.tab-item {
    display: inline-block;
    padding: 6px 16px;
    margin: 0 4px;
    font-size: 14px;
    color: var(--text-secondary);
    border-radius: 16px;
    background-color: var(--bg-color);
    transition: all 0.2s;

    &:first-child {
        margin-left: 12px;
    }

    &:last-child {
        margin-right: 12px;
    }
}

.tab-item.active {
    color: #fff;
    background-color: #667eea;
    font-weight: 500;
}

.article-item {
    display: flex;
    padding: 15px;
    background-color: var(--bg-card);
    border-bottom: 1px solid var(--border-color);
    transition: background-color 0.3s ease;

    .article-content {
        flex: 1;
        min-width: 0;

        .article-title {
            font-size: 16px;
            font-weight: 500;
            color: var(--text-color);
            line-height: 1.4;
            margin-bottom: 8px;
        }

        .article-summary {
            font-size: 13px;
            color: var(--text-secondary);
            line-height: 1.5;
            margin-bottom: 8px;
        }

        .article-meta {
            display: flex;
            align-items: center;
            font-size: 12px;
            color: var(--text-muted);

            .meta-item {
                margin-right: 12px;
                display: flex;
                align-items: center;
                gap: 2px;
            }
        }
    }

    .article-cover {
        flex-shrink: 0;
        margin-left: 12px;
    }
}
</style>
