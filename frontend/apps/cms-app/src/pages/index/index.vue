<template>
    <view class="page-container">
        <view class="home-header">
            <view class="header-title">{{ appTitle }}</view>
            <view class="header-search" @click="goSearch">
                <uv-icon name="search" size="16" color="#999"></uv-icon>
                <text class="search-text">搜索文章</text>
            </view>
        </view>

        <view class="banner-section" v-if="topList.length > 0">
            <swiper class="banner-swiper" :autoplay="true" :interval="3000" :duration="500" circular>
                <swiper-item v-for="(item, index) in topList" :key="index" @click="goDetail(item)">
                    <view class="banner-card">
                        <uv-image
                            v-if="item.coverImage"
                            :src="$FILTER.imgUrlFilter(item.coverImage)"
                            width="100%" height="160px"
                            radius="8px"
                            mode="aspectFill"
                        ></uv-image>
                        <view class="banner-title uv-line-1">{{ item.title }}</view>
                    </view>
                </swiper-item>
            </swiper>
        </view>

        <view class="category-section" v-if="categoryList.length > 0">
            <view class="section-header">
                <text class="section-title">栏目分类</text>
                <text class="section-more" @click="goAllCategories">全部</text>
            </view>
            <scroll-view scroll-x class="category-grid">
                <view class="grid-item" v-for="cat in categoryList" :key="cat.id" @click="goCategory(cat)">
                    <view class="grid-icon">
                        <uv-icon :name="cat.icon || 'grid-fill'" size="24" color="#667eea"></uv-icon>
                    </view>
                    <text class="grid-name">{{ cat.name }}</text>
                </view>
            </scroll-view>
        </view>

        <view class="recommend-section" v-if="recommendList.length > 0">
            <view class="section-header">
                <text class="section-title">热门推荐</text>
            </view>
            <scroll-view scroll-x class="recommend-scroll">
                <view class="recommend-card" v-for="(item, index) in recommendList" :key="index" @click="goDetail(item)">
                    <uv-image
                        v-if="item.coverImage"
                        :src="$FILTER.imgUrlFilter(item.coverImage)"
                        width="140px" height="90px"
                        radius="6px"
                        mode="aspectFill"
                    ></uv-image>
                    <view class="recommend-placeholder" v-else>
                        <uv-icon name="file-text-fill" size="30" color="#ddd"></uv-icon>
                    </view>
                    <text class="recommend-title uv-line-2">{{ item.title }}</text>
                </view>
            </scroll-view>
        </view>

        <view class="latest-section">
            <view class="section-header">
                <text class="section-title">最新文章</text>
            </view>
            <view class="custom-list" v-if="latestList.length > 0">
                <uv-list>
                    <uv-list-item v-for="(item, index) in latestList" :key="index">
                        <view class="article-item" @click="goDetail(item)">
                            <view class="article-content">
                                <view class="article-title uv-line-2">{{ item.title }}</view>
                                <view class="article-summary uv-line-2" v-if="item.summary">{{ item.summary }}</view>
                                <view class="article-meta">
                                    <text class="meta-item" v-if="item.categoryName">
                                        <uv-tag :text="item.categoryName" type="primary" size="mini" plain></uv-tag>
                                    </text>
                                    <text class="meta-item">{{ item.publishTime || item.createTime }}</text>
                                    <view class="meta-item" v-if="item.viewCount">
                                        <uv-icon name="eye" size="12" color="#999"></uv-icon>
                                        <text>{{ item.viewCount }}</text>
                                    </view>
                                    <view class="meta-item" v-if="item.commentCount">
                                        <uv-icon name="chat" size="12" color="#999"></uv-icon>
                                        <text>{{ item.commentCount }}</text>
                                    </view>
                                </view>
                            </view>
                            <view class="article-cover" v-if="item.coverImage">
                                <uv-image :src="$FILTER.imgUrlFilter(item.coverImage)" width="100px" height="70px"
                                    radius="4px" mode="aspectFill"></uv-image>
                            </view>
                        </view>
                    </uv-list-item>
                </uv-list>
            </view>
            <uv-empty text="暂无文章" v-else-if="!loading" />
        </view>

        <view class="friendlink-section" v-if="friendLinkList.length > 0">
            <view class="section-header">
                <text class="section-title">友情链接</text>
            </view>
            <view class="friendlink-grid">
                <view class="friendlink-item" v-for="link in friendLinkList" :key="link.id" @click="goLink(link)">
                    <uv-image v-if="link.logo" :src="$FILTER.imgUrlFilter(link.logo)" width="32px" height="32px" radius="4px" mode="aspectFill"></uv-image>
                    <view class="link-icon-placeholder" v-else>
                        <uv-icon name="link" size="16" color="#667eea"></uv-icon>
                    </view>
                    <text class="link-name">{{ link.name }}</text>
                </view>
            </view>
        </view>

        <view class="custom-back-top">
            <uv-back-top :scroll-top="scrollTop" />
        </view>
        <tabbar ref="tabbar" />
    </view>
</template>

<script>
export default {
    data() {
        return {
            scrollTop: 0,
            appTitle: import.meta.env.VITE_APP_TITLE || 'CMS系统',
            loading: false,
            topList: [],
            recommendList: [],
            latestList: [],
            categoryList: [],
            friendLinkList: []
        }
    },
    onLoad(options) {
        uni.setNavigationBarTitle({
            title: this.appTitle
        })
        this.getHomeData();
    },
    onShow() {
        this.$nextTick(() => {
            this.$refs.tabbar.init();
        })
    },
    onPullDownRefresh() {
        this.getHomeData();
        setTimeout(() => {
            uni.stopPullDownRefresh();
        }, 1000);
    },
    onPageScroll(e) {
        this.scrollTop = e.scrollTop;
    },
    methods: {
        async getHomeData() {
            this.loading = true;
            try {
                const res = await this.$API.article.home.get();
                if (res.code === 200) {
                    const data = res.data;
                    this.topList = data.topList || [];
                    this.recommendList = data.recommendList || [];
                    this.latestList = data.latestList || [];
                }
            } catch (e) {
                console.error('获取首页数据失败', e);
            }
            this.getCategoryList();
            this.getFriendLinkList();
            this.loading = false;
        },
        async getCategoryList() {
            try {
                const res = await this.$API.category.list.get();
                if (res.code === 200) {
                    this.categoryList = (res.data || []).slice(0, 8);
                }
            } catch (e) {
                console.error('获取分类列表失败', e);
            }
        },
        goDetail(item) {
            uni.$uv.route({
                url: '/pages/notice/detail',
                params: {
                    id: item.id,
                    name: item.title || '文章详情'
                }
            });
        },
        goSearch() {
            uni.$uv.route({
                url: '/pages/notice/list',
                params: {}
            });
        },
        goCategory(cat) {
            uni.$uv.route({
                url: '/pages/notice/list',
                params: {
                    categoryId: cat.id
                }
            });
        },
        goAllCategories() {
            uni.$uv.route({
                url: '/pages/notice/list',
                params: {}
            });
        },
        async getFriendLinkList() {
            try {
                const res = await this.$API.category.friendlink.get();
                if (res.code === 200) {
                    this.friendLinkList = res.data || [];
                }
            } catch (e) {
                console.error('获取友链列表失败', e);
            }
        },
        goLink(link) {
            if (link.url) {
                uni.$uv.route({
                    url: '/pages/public/webview',
                    params: { url: link.url, name: link.name }
                });
            }
        }
    }
}
</script>

<style scoped lang="scss">
.page-container {
    min-height: 100vh;
    background-color: var(--bg-color);
    transition: background-color 0.3s ease;
    padding-bottom: 60px;
}

.home-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    background-color: #667eea;

    .header-title {
        font-size: 18px;
        font-weight: 600;
        color: #fff;
    }

    .header-search {
        display: flex;
        align-items: center;
        padding: 6px 12px;
        background-color: rgba(255, 255, 255, 0.2);
        border-radius: 16px;

        .search-text {
            margin-left: 4px;
            font-size: 13px;
            color: rgba(255, 255, 255, 0.8);
        }
    }
}

.banner-section {
    padding: 12px 0;
    background-color: #667eea;

    .banner-swiper {
        margin: 0 12px;
        height: 170px;
    }

    .banner-card {
        position: relative;
        height: 160px;
        border-radius: 8px;
        overflow: hidden;

        .banner-title {
            position: absolute;
            bottom: 0;
            left: 0;
            right: 0;
            padding: 8px 12px;
            background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
            color: #fff;
            font-size: 14px;
            font-weight: 500;
        }
    }
}

.section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 16px 10px;

    .section-title {
        font-size: 16px;
        font-weight: 600;
        color: var(--text-color);
    }

    .section-more {
        font-size: 13px;
        color: var(--text-muted);
    }
}

.category-grid {
    white-space: nowrap;
    padding: 4px 12px 8px;

    .grid-item {
        display: inline-flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        width: 72px;
        padding: 8px 4px;

        .grid-icon {
            width: 44px;
            height: 44px;
            display: flex;
            align-items: center;
            justify-content: center;
            background-color: rgba(102, 126, 234, 0.1);
            border-radius: 12px;
            margin-bottom: 4px;
        }

        .grid-name {
            font-size: 12px;
            color: var(--text-secondary);
            max-width: 64px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
    }
}

.recommend-scroll {
    white-space: nowrap;
    padding: 0 16px 8px;

    .recommend-card {
        display: inline-block;
        width: 140px;
        margin-right: 10px;
        vertical-align: top;

        .recommend-placeholder {
            width: 140px;
            height: 90px;
            background-color: var(--bg-color);
            border-radius: 6px;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .recommend-title {
            display: block;
            margin-top: 6px;
            font-size: 13px;
            color: var(--text-color);
            line-height: 1.4;
        }
    }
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
            flex-wrap: wrap;
            gap: 6px;
            font-size: 12px;
            color: var(--text-muted);

            .meta-item {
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

.friendlink-section {
    margin: 0 16px 16px;
    background-color: var(--bg-card);
    border-radius: 12px;
    padding: 0 16px 12px;
    box-shadow: 0 2px 12px var(--shadow-color);

    .friendlink-grid {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;
    }

    .friendlink-item {
        display: flex;
        align-items: center;
        padding: 8px 12px;
        background-color: var(--bg-color);
        border-radius: 8px;
        min-width: 120px;

        .link-icon-placeholder {
            width: 32px;
            height: 32px;
            display: flex;
            align-items: center;
            justify-content: center;
            background-color: rgba(102, 126, 234, 0.1);
            border-radius: 4px;
        }

        .link-name {
            margin-left: 8px;
            font-size: 13px;
            color: var(--text-secondary);
            max-width: 100px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
    }
}
</style>
