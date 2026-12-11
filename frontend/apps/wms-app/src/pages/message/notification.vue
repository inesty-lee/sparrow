<template>
    <view class="page-container">
        <view class="header-actions">
            <view class="unread-count" v-if="unreadCount > 0">
                <text class="count-text">{{ unreadCount }} 条未读</text>
            </view>
            <view class="read-all-btn" v-if="unreadCount > 0" @click="markAllRead">
                <text>全部已读</text>
            </view>
        </view>
        
        <view class="message-list" v-if="list.data && list.data.length > 0">
            <view class="message-item" v-for="(item, index) in list.data" :key="index" @click="goDetail(item)">
                <view class="message-header">
                    <view class="message-type">
                        <text class="type-tag" :class="getTypeClass(item.type)">{{ getTypeName(item.type) }}</text>
                    </view>
                    <view class="message-status">
                        <view class="unread-dot" v-if="item.readStatus === 0"></view>
                        <text class="message-time">{{ item.ctime }}</text>
                    </view>
                </view>
                <view class="message-title">{{ item.title }}</view>
                <view class="message-content uv-line-2">{{ stripHtml(item.remark || item.content) }}</view>
            </view>
            <uv-load-more :status="list.loadStatus" line @loadmore="loadMore" />
        </view>
        
        <view v-else>
            <view class="loading-container" v-if="list.loadStatus === 'loading'">
                <uv-loading-icon />
            </view>
            <uv-empty text="暂无消息" v-else />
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
            unreadCount: 0,
            list: {
                loadStatus: 'loadmore',
                params: {
                    pageNumber: 1,
                    pageSize: 20,
                    readStatus: null
                },
                data: []
            }
        }
    },
    onLoad(options) {
        this.getUnreadCount();
        this.getList();
    },
    onShow() {
        this.getUnreadCount();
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
        search() {
            this.list.params.pageNumber = 1;
            this.list.data = [];
            this.getList();
            this.getUnreadCount();
        },
        async getUnreadCount() {
            try {
                const res = await this.$API.message.unreadCount.get();
                if (res.code === 200) {
                    this.unreadCount = res.data || 0;
                }
            } catch (error) {
                console.error('获取未读数量失败:', error);
            }
        },
        async getList() {
            this.list.loadStatus = 'loading';
            try {
                const res = await this.$API.message.page.get(this.list.params);
                if (res.code === 200) {
                    const rows = res.data.records || [];
                    const totalPage = res.data.totalPage || 1;
                    this.list.data.push(...rows);
                    this.list.loadStatus = this.list.params.pageNumber < totalPage ? 'loadmore' : 'nomore';
                } else {
                    this.list.loadStatus = 'nomore';
                }
            } catch (error) {
                console.error('获取消息列表失败:', error);
                this.list.loadStatus = 'nomore';
            }
        },
        loadMore() {
            if (this.list.loadStatus === 'loadmore') {
                this.list.params.pageNumber += 1;
                this.getList();
            }
        },
        async markAllRead() {
            try {
                const res = await this.$API.message.readAll.post();
                if (res.code === 200) {
                    uni.showToast({
                        icon: 'success',
                        title: '已全部标记为已读'
                    });
                    this.unreadCount = 0;
                    this.search();
                }
            } catch (error) {
                console.error('标记已读失败:', error);
            }
        },
        goDetail(item) {
            uni.$uv.route({
                url: '/pages/message/notification-detail',
                params: {
                    id: item.id
                }
            });
        },
        getTypeName(type) {
            const types = {
                1: '系统通知',
                2: '业务消息',
                3: '待办事项'
            };
            return types[type] || '消息';
        },
        getTypeClass(type) {
            const classes = {
                1: 'type-system',
                2: 'type-business',
                3: 'type-todo'
            };
            return classes[type] || '';
        },
        stripHtml(html) {
            if (!html) return '';
            return html.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&').replace(/&quot;/g, '"');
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

.header-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background-color: var(--bg-card);
    border-bottom: 1px solid var(--border-color);
}

.unread-count {
    .count-text {
        font-size: 14px;
        color: var(--text-secondary);
    }
}

.read-all-btn {
    padding: 6px 12px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 14px;
    
    text {
        font-size: 12px;
        color: #fff;
    }
}

.message-list {
    padding: 0 16px;
}

.message-item {
    padding: 16px;
    margin-top: 12px;
    background-color: var(--bg-card);
    border-radius: 12px;
    box-shadow: 0 2px 8px var(--shadow-color);
    transition: background-color 0.3s ease;
    
    &:first-child {
        margin-top: 12px;
    }
}

.message-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;
}

.message-type {
    .type-tag {
        display: inline-block;
        padding: 2px 8px;
        font-size: 11px;
        border-radius: 4px;
        
        &.type-system {
            background-color: var(--info-light);
            color: #409EFF;
        }
        
        &.type-business {
            background-color: var(--success-light);
            color: #67C23A;
        }
        
        &.type-todo {
            background-color: var(--warning-light);
            color: #E6A23C;
        }
    }
}

.message-status {
    display: flex;
    align-items: center;
    gap: 6px;
}

.unread-dot {
    width: 8px;
    height: 8px;
    background-color: #ff4d4f;
    border-radius: 50%;
}

.message-time {
    font-size: 12px;
    color: var(--text-muted);
}

.message-title {
    font-size: 16px;
    font-weight: 500;
    color: var(--text-color);
    margin-bottom: 6px;
}

.message-content {
    font-size: 13px;
    color: var(--text-secondary);
    line-height: 1.5;
}

.loading-container {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 50vh;
}
</style>
