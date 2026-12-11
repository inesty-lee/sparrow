<template>
    <view class="page-container">
        <view class="detail-card" v-if="!loading && message.id">
            <view class="detail-header">
                <view class="message-type">
                    <text class="type-tag" :class="getTypeClass(message.type)">{{ getTypeName(message.type) }}</text>
                </view>
                <view class="message-status">
                    <text class="status-tag" :class="message.readStatus === 0 ? 'unread' : 'read'">
                        {{ message.readStatus === 0 ? '未读' : '已读' }}
                    </text>
                </view>
            </view>
            
            <view class="detail-title">{{ message.title }}</view>
            
            <view class="detail-meta">
                <view class="meta-item">
                    <text class="meta-label">发送人：</text>
                    <text class="meta-value">{{ message.senderName || '系统' }}</text>
                </view>
                <view class="meta-item">
                    <text class="meta-label">发送时间：</text>
                    <text class="meta-value">{{ message.ctime }}</text>
                </view>
            </view>
            
            <view class="detail-content">
                <rich-text :nodes="message.content"></rich-text>
            </view>
            
            <view class="detail-actions" v-if="message.link">
                <button class="action-btn" @click="goLink">
                    <text>查看详情</text>
                </button>
            </view>
        </view>
        
        <view class="loading-container" v-if="loading">
            <uv-loading-icon mode="circle" size="40"></uv-loading-icon>
        </view>
    </view>
</template>

<script>
export default {
    data() {
        return {
            loading: false,
            message: {}
        }
    },
    onLoad(options) {
        if (options.id) {
            this.getDetail(options.id);
        }
    },
    methods: {
        async getDetail(id) {
            this.loading = true;
            try {
                const res = await this.$API.message.detail.get(id);
                if (res.code === 200) {
                    this.message = res.data || {};
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: res.msg || '获取消息详情失败'
                    });
                }
            } catch (error) {
                console.error('获取消息详情失败:', error);
                uni.showToast({
                    icon: 'none',
                    title: '获取消息详情失败'
                });
            }
            this.loading = false;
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
        goLink() {
            if (this.message.link) {
                uni.$uv.route({
                    url: this.message.link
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
    padding: 16px;
    transition: background-color 0.3s ease;
}

.detail-card {
    background-color: var(--bg-card);
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px var(--shadow-color);
    transition: background-color 0.3s ease;
}

.detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
}

.message-type {
    .type-tag {
        display: inline-block;
        padding: 4px 12px;
        font-size: 12px;
        border-radius: 6px;
        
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
    .status-tag {
        font-size: 12px;
        padding: 4px 8px;
        border-radius: 4px;
        
        &.unread {
            background-color: var(--danger-light);
            color: #ff4d4f;
        }
        
        &.read {
            background-color: var(--success-light);
            color: #67C23A;
        }
    }
}

.detail-title {
    font-size: 20px;
    font-weight: 600;
    color: var(--text-color);
    margin-bottom: 16px;
    line-height: 1.4;
}

.detail-meta {
    padding: 12px 0;
    border-top: 1px solid var(--border-color);
    border-bottom: 1px solid var(--border-color);
    margin-bottom: 16px;
}

.meta-item {
    display: flex;
    align-items: center;
    margin-bottom: 8px;
    
    &:last-child {
        margin-bottom: 0;
    }
}

.meta-label {
    font-size: 13px;
    color: var(--text-muted);
    width: 70px;
}

.meta-value {
    font-size: 13px;
    color: var(--text-secondary);
}

.detail-content {
    font-size: 15px;
    color: var(--text-color);
    line-height: 1.8;
    
    :deep(img) {
        max-width: 100%;
        height: auto;
    }
}

.detail-actions {
    margin-top: 20px;
    padding-top: 16px;
    border-top: 1px solid var(--border-color);
}

.action-btn {
    width: 100%;
    height: 44px;
    border: none;
    border-radius: 22px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
    font-size: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
}

.loading-container {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 50vh;
}
</style>
