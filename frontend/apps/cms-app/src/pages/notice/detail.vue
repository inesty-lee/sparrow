<template>
    <view class="page-container">
        <view class="article-content" v-if="info.id">
            <view class="article-header">
                <view class="article-title">{{ info.title }}</view>
                <view class="article-meta">
                    <text class="meta-item">发布于 {{ info.publishTime || info.createTime }}</text>
                    <view class="meta-item" v-if="info.viewCount">
                        <uv-icon name="eye" size="13" color="#999"></uv-icon>
                        <text>{{ info.viewCount }}</text>
                    </view>
                    <view class="meta-item" v-if="info.likeCount">
                        <uv-icon name="thumb-up" size="13" color="#999"></uv-icon>
                        <text>{{ info.likeCount }}</text>
                    </view>
                </view>
            </view>

            <view class="article-cover" v-if="info.coverImage">
                <uv-image :src="$FILTER.imgUrlFilter(info.coverImage)" width="100%" mode="widthFix" radius="8px"></uv-image>
            </view>

            <view class="article-body">
                <view class="article-summary" v-if="info.summary">
                    <text>{{ info.summary }}</text>
                </view>
                <view class="rich-text-content">
                    <uv-parse selectable :content="info.content"></uv-parse>
                </view>
            </view>

            <view class="article-tags" v-if="info.tagNames && info.tagNames.length > 0">
                <view class="tag-item" v-for="(tag, index) in info.tagNames" :key="index">
                    <text># {{ tag }}</text>
                </view>
            </view>

            <view class="article-end">
                <text class="end-text">— END —</text>
            </view>
        </view>

        <view class="action-bar" v-if="info.id">
            <view class="action-item" @click="handleLike">
                <uv-icon :name="liked ? 'thumb-up-fill' : 'thumb-up'" size="20" :color="liked ? '#667eea' : '#666'"></uv-icon>
                <text class="action-text" :style="{ color: liked ? '#667eea' : '#666' }">{{ likeCount || '点赞' }}</text>
            </view>
            <view class="action-item" @click="scrollToComment">
                <uv-icon name="chat" size="18" color="#666"></uv-icon>
                <text class="action-text">{{ commentCount > 0 ? commentCount : '评论' }}</text>
            </view>
            <view class="action-item" @click="handleFavorite">
                <uv-icon :name="favorited ? 'star-fill' : 'star'" size="20" :color="favorited ? '#ff9900' : '#666'"></uv-icon>
                <text class="action-text" :style="{ color: favorited ? '#ff9900' : '#666' }">{{ favorited ? '已收藏' : '收藏' }}</text>
            </view>
            <view class="action-item" @click="handleShare">
                <uv-icon name="share" size="18" color="#666"></uv-icon>
                <text class="action-text">分享</text>
            </view>
        </view>

        <view class="comment-section" v-if="info.id" id="commentSection">
            <view class="section-header">
                <text class="section-title">评论 ({{ commentCount }})</text>
            </view>

            <view class="comment-input-bar">
                <input
                    class="comment-input"
                    v-model="newCommentContent"
                    placeholder="写下你的评论..."
                    confirm-type="send"
                    @confirm="submitComment"
                />
                <view class="send-btn" @click="submitComment">
                    <uv-icon name="arrow-right-circle-fill" size="28" color="#667eea"></uv-icon>
                </view>
            </view>

            <view class="comment-list" v-if="commentList.length > 0">
                <view class="comment-item" v-for="(item, idx) in commentList" :key="idx">
                    <view class="comment-avatar">
                        <view class="avatar-circle">
                            <text>{{ (item.userName || '匿').charAt(0) }}</text>
                        </view>
                    </view>
                    <view class="comment-body">
                        <view class="comment-header">
                            <text class="comment-name">{{ item.userName || '匿名用户' }}</text>
                            <text class="comment-time">{{ item.createTime }}</text>
                        </view>
                        <text class="comment-content">{{ item.content }}</text>
                        <view class="comment-replies" v-if="item.children && item.children.length > 0">
                            <view class="reply-item" v-for="(reply, rIdx) in item.children" :key="rIdx">
                                <text class="reply-name">{{ reply.userName || '匿名用户' }}</text>
                                <text class="reply-content">{{ reply.content }}</text>
                                <text class="reply-time">{{ reply.createTime }}</text>
                            </view>
                        </view>
                    </view>
                </view>
            </view>
            <uv-empty text="暂无评论，来抢沙发吧～" mode="message" v-else></uv-empty>
        </view>

        <view class="loading-container" v-if="loading">
            <uv-loading-icon mode="circle" size="40"></uv-loading-icon>
        </view>
        <view class="empty-container" v-if="!loading && !info.id">
            <uv-empty text="文章不存在或已删除" />
        </view>
    </view>
</template>

<script>
export default {
    data() {
        return {
            loading: false,
            info: {},
            liked: false,
            favorited: false,
            likeCount: 0,
            originalLikeCount: 0,
            commentCount: 0,
            commentList: [],
            commentPage: { pageNumber: 1, pageSize: 20 },
            newCommentContent: '',
            submitting: false
        }
    },
    onLoad(options) {
        if (options.id) {
            this.articleId = options.id;
            this.getDetail(options.id);
            this.getComments();
            this.getCommentCount();
            this.checkFavorite(options.id);
        }
    },
    onShareAppMessage() {
        return {
            title: this.info.title || '文章详情',
            path: '/pages/notice/detail?id=' + this.articleId
        }
    },
    methods: {
        async getDetail(id) {
            this.loading = true;
            try {
                const res = await this.$API.article.detail.get(id);
                if (res.code === 200) {
                    this.info = res.data || {};
                    this.likeCount = this.info.likeCount || 0;
                    this.originalLikeCount = this.likeCount;
                    if (this.info.title) {
                        uni.setNavigationBarTitle({ title: this.info.title });
                    }
                }
            } catch (e) {
                uni.showToast({ icon: 'none', title: '获取文章详情失败' });
            }
            this.loading = false;
        },
        async getComments() {
            try {
                const res = await this.$API.category.comment.page.get({ articleId: Number(this.articleId), pageNumber: 1, pageSize: 50 });
                if (res.code === 200) {
                    this.commentList = res.data.records || [];
                }
            } catch (e) {
                console.error('加载评论失败', e);
            }
        },
        async getCommentCount() {
            try {
                const res = await this.$API.category.comment.count.get(this.articleId);
                if (res.code === 200) {
                    this.commentCount = res.data || 0;
                }
            } catch (e) {}
        },
        async handleLike() {
            if (this.liked) return;
            this.liked = true;
            this.likeCount += 1;
            try {
                await this.$API.article.like.post(this.articleId);
            } catch (e) {
                this.liked = false;
                this.likeCount -= 1;
            }
        },
        async submitComment() {
            const content = this.newCommentContent.trim();
            if (!content) return;
            if (this.submitting) return;
            this.submitting = true;
            try {
                const res = await this.$API.category.comment.save.post({ articleId: Number(this.articleId), content: content });
                if (res.code === 200) {
                    this.newCommentContent = '';
                    uni.showToast({ icon: 'success', title: '评论成功' });
                    this.getComments();
                    this.getCommentCount();
                }
            } catch (e) {
                uni.showToast({ icon: 'none', title: '评论失败' });
            }
            this.submitting = false;
        },
        scrollToComment() {
            const query = uni.createSelectorQuery().in(this);
            query.select('#commentSection').boundingClientRect();
            query.selectViewport().scrollOffset();
            query.exec((res) => {
                if (res[0]) {
                    uni.pageScrollTo({ scrollTop: res[1].scrollTop + res[0].top - 60, duration: 300 });
                }
            });
        },
        handleShare() {
            uni.showShareMenu();
        },
        async checkFavorite(id) {
            try {
                const res = await this.$API.article.favoriteCheck.get(id);
                if (res.code === 200) {
                    this.favorited = res.data || false;
                }
            } catch (e) {}
        },
        async handleFavorite() {
            try {
                const res = await this.$API.article.favoriteToggle.post(this.articleId);
                if (res.code === 200) {
                    this.favorited = !this.favorited;
                    uni.showToast({ icon: 'none', title: this.favorited ? '收藏成功' : '已取消收藏' });
                }
            } catch (e) {
                uni.showToast({ icon: 'none', title: '操作失败' });
            }
        }
    }
}
</script>

<style scoped lang="scss">
.page-container {
    min-height: 100vh;
    background-color: var(--bg-color);
    padding-bottom: 100px;
}

.article-content {
    background-color: var(--bg-card);
    margin: 16px;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px var(--shadow-color);
}

.article-header {
    margin-bottom: 16px;
}

.article-title {
    font-size: 22px;
    font-weight: 600;
    color: var(--text-color);
    line-height: 1.4;
    margin-bottom: 10px;
}

.article-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    padding: 10px 0;
    border-top: 1px solid var(--border-color);
    border-bottom: 1px solid var(--border-color);

    .meta-item {
        font-size: 12px;
        color: var(--text-muted);
        display: flex;
        align-items: center;
        gap: 2px;
    }
}

.article-cover {
    margin-bottom: 16px;
    border-radius: 8px;
    overflow: hidden;
}

.article-summary {
    padding: 12px;
    background-color: var(--bg-color);
    border-left: 3px solid #667eea;
    border-radius: 8px;
    margin-bottom: 16px;

    text {
        font-size: 14px;
        color: var(--text-secondary);
        line-height: 1.6;
    }
}

.rich-text-content {
    font-size: 15px;
    color: var(--text-color);
    line-height: 1.8;

    :deep(img) { max-width: 100%; height: auto; border-radius: 4px; }
    :deep(p) { margin-bottom: 12px; }
}

.article-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 20px;
    padding-top: 16px;
    border-top: 1px solid var(--border-color);
}

.tag-item {
    padding: 4px 12px;
    background-color: rgba(102, 126, 234, 0.1);
    border-radius: 12px;
    text { font-size: 12px; color: #667eea; }
}

.article-end {
    text-align: center;
    padding: 30px 0 16px;
    .end-text { font-size: 13px; color: var(--text-muted); }
}

.action-bar {
    position: fixed;
    bottom: 0; left: 0; right: 0;
    display: flex;
    justify-content: space-around;
    align-items: center;
    padding: 10px 0;
    background-color: var(--bg-card);
    border-top: 1px solid var(--border-color);
    z-index: 100;
}

.action-item {
    display: flex;
    flex-direction: column;
    align-items: center;

    .action-text { font-size: 11px; margin-top: 2px; }
}

.comment-section {
    background-color: var(--bg-card);
    margin: 16px;
    border-radius: 12px;
    padding: 16px;
}

.section-header {
    margin-bottom: 12px;
    .section-title { font-size: 16px; font-weight: 600; color: var(--text-color); }
}

.comment-input-bar {
    display: flex;
    align-items: center;
    margin-bottom: 16px;

    .comment-input {
        flex: 1;
        height: 40px;
        background-color: var(--bg-color);
        border-radius: 20px;
        padding: 0 16px;
        font-size: 14px;
    }

    .send-btn { margin-left: 8px; }
}

.comment-item {
    display: flex;
    padding: 14px 0;
    border-bottom: 1px solid var(--border-color);

    .comment-avatar {
        margin-right: 12px;
        .avatar-circle {
            width: 36px; height: 36px;
            border-radius: 50%;
            background-color: #667eea;
            display: flex; align-items: center; justify-content: center;
            font-size: 15px; color: #fff;
        }
    }
}

.comment-body {
    flex: 1;
}

.comment-header {
    display: flex; align-items: center; margin-bottom: 6px;
    .comment-name { font-size: 14px; font-weight: 500; color: var(--text-color); margin-right: 10px; }
    .comment-time { font-size: 12px; color: var(--text-muted); }
}

.comment-content {
    font-size: 14px; color: var(--text-secondary); line-height: 1.6;
}

.comment-replies {
    margin-top: 10px; padding: 10px; background-color: var(--bg-color); border-radius: 8px;

    .reply-item { margin-bottom: 8px;
        &:last-child { margin-bottom: 0; }
    }
    .reply-name { font-size: 13px; font-weight: 500; color: #667eea; margin-right: 6px; }
    .reply-content { font-size: 13px; color: var(--text-secondary); }
    .reply-time { font-size: 11px; color: var(--text-muted); margin-left: 8px; }
}

.loading-container, .empty-container {
    display: flex; align-items: center; justify-content: center; height: 50vh;
}
</style>
