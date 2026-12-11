<template>
    <view class="page-container">
        <view v-if="loading" class="loading-container">
            <uv-loading-icon mode="circle" size="40"></uv-loading-icon>
        </view>
        
        <view v-else-if="info.userId" class="user-page">
            <view class="header-section">
                <view class="header-bg"></view>
                <view class="header-content">
                    <view class="user-info">
                        <view class="avatar-wrapper">
                            <uv-avatar :src="$FILTER.imgUrlFilter(info.avatar)" size="72"></uv-avatar>
                            <view class="vip-badge">VIP</view>
                        </view>
                        <view class="user-text">
                            <text class="username">{{ info.nickname || info.username }}</text>
                            <text class="user-desc">{{ info.deptName || info.email || '这个人很懒，什么都没写' }}</text>
                        </view>
                    </view>
                    <view class="stats-row">
                        <view class="stat-item">
                            <text class="stat-num">0</text>
                            <text class="stat-label">文章</text>
                        </view>
                        <view class="stat-divider"></view>
                        <view class="stat-item">
                            <text class="stat-num">{{ favoriteCount }}</text>
                            <text class="stat-label">收藏</text>
                        </view>
                        <view class="stat-divider"></view>
                        <view class="stat-item">
                            <text class="stat-num">0</text>
                            <text class="stat-label">关注</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="content-section">
                <view class="menu-card">
                    <view class="menu-item" @click="goWms">
                        <view class="menu-icon">
                            <text>📦</text>
                        </view>
                        <text class="menu-title">仓储管理</text>
                        <view class="menu-arrow">
                            <text class="arrow-icon">›</text>
                        </view>
                    </view>
                    <view class="menu-item" @click="cellChange({name: '/pages/account/account-setting'})">
                        <view class="menu-icon">
                            <uv-image src="/static/images/cell/account_setting.png" width="24px" height="24px"></uv-image>
                        </view>
                        <text class="menu-title">账号设置</text>
                        <view class="menu-arrow">
                            <text class="arrow-icon">›</text>
                        </view>
                    </view>
                    <view class="menu-item" @click="goCmsPage('contact-us')">
                        <view class="menu-icon">
                            <uv-image src="/static/images/cell/contact_us.png" width="24px" height="24px"></uv-image>
                        </view>
                        <text class="menu-title">联系我们</text>
                        <view class="menu-arrow">
                            <text class="arrow-icon">›</text>
                        </view>
                    </view>
                </view>
                
                <view class="menu-card">
                    <view class="menu-item">
                        <view class="menu-icon theme-icon">
                            <text>🌙</text>
                        </view>
                        <text class="menu-title">深色模式</text>
                        <switch :checked="isDarkMode" @change="toggleDarkMode" color="#667eea" style="transform: scale(0.8);" />
                    </view>
                    <view class="menu-item" @click="goNotification">
                        <view class="menu-icon">
                            <text>🔔</text>
                        </view>
                        <text class="menu-title">消息通知</text>
                        <view class="menu-badge" v-if="unreadCount > 0">
                            <text>{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
                        </view>
                        <view class="menu-arrow">
                            <text class="arrow-icon">›</text>
                        </view>
                    </view>
                </view>
                
                <button class="logout-btn" @click="logout">
                    <text>退出登录</text>
                </button>
            </view>
        </view>
        
        <view v-else class="not-login-container">
            <view class="not-login-content">
                <view class="logo-wrapper">
                    <uv-image src="/static/images/logo.svg" width="100px" height="100px" radius="50px"></uv-image>
                </view>
                <text class="not-login-title">欢迎使用麻雀</text>
                <text class="not-login-subtitle">登录后享受更多精彩功能</text>
                <button class="login-btn" @click="goLogin">
                    <text>立即登录</text>
                </button>
            </view>
        </view>
        
        <tabbar ref="tabbar" />
    </view>
</template>

<script>
import {getToken, removeToken} from '@/utils/auth'
import {mapGetters, mapMutations} from 'vuex'

export default {
    data() {
        return {
            loading: false,
            logoutLoading: false,
            unreadCount: 0,
            favoriteCount: 0,
            info: {
                userId: null
            }
        }
    },
    computed: {
        ...mapGetters('global', ['isDarkMode'])
    },
    onShow() {
        this.$nextTick(() => {
            this.$refs.tabbar.init();
        })
        this.getInfo();
        this.getUnreadCount();
        this.getFavoriteCount();
    },
    methods: {
        ...mapMutations('global', ['toggleDarkModeState']),
        goWms() {
            uni.switchTab({
                url: '/pages/wms/index'
            });
        },
        cellChange(e) {
            if (e.name) {
                uni.$uv.route({
                    url: e.name
                });
            }
        },
        goLogin() {
            uni.$uv.route({
                url: '/pages/account/login/index'
            });
        },
        goUserCenter() {
            uni.$uv.route({
                url: '/pages/user-center/index'
            });
        },
        goNotification() {
            uni.$uv.route({
                url: '/pages/message/notification'
            });
        },
        goCmsPage(slug) {
            uni.$uv.route({
                url: '/pages/public/cms-page',
                params: { slug }
            });
        },
        toggleDarkMode(e) {
            this.$store.commit('global/setDarkMode', e.detail.value)
        },
        async getUnreadCount() {
            try {
                const res = await this.$API.message.unreadCount.get();
                if (res.code === 200) {
                    this.unreadCount = res.data || 0;
                }
            } catch (error) {
                console.error('获取未读消息数量失败:', error);
            }
        },
        async getFavoriteCount() {
            try {
                const res = await this.$API.article.favoriteCount.get();
                if (res.code === 200) {
                    this.favoriteCount = res.data || 0;
                }
            } catch (error) {}
        },
        async getInfo() {
            let token = getToken();
            if (!token) {
                this.info = { userId: null };
                return;
            }
            this.loading = true;
            try {
                let res = await this.$API.login.userInfo.get();
                console.log('用户信息响应:', res);
                if (res.code === 200) {
                    const userContext = res.data;
                    this.info = {
                        userId: userContext.userId,
                        username: userContext.username,
                        nickname: userContext.nickname,
                        phone: userContext.phone,
                        email: userContext.email,
                        avatar: userContext.avatar,
                        deptId: userContext.deptId,
                        deptName: userContext.deptName
                    };
                    this.$TOOL.data.set("USER_INFO", this.info);
                } else {
                    console.error('获取用户信息失败:', res.msg);
                    uni.showToast({
                        icon: 'none',
                        title: res.msg || '获取用户信息失败'
                    });
                }
            } catch (error) {
                console.error('获取用户信息失败:', error);
            }
            this.loading = false;
        },
        async logout() {
            uni.showModal({
                title: '提示',
                content: '确定要退出登录吗？',
                success: async (res) => {
                    if (res.confirm) {
                        this.logoutLoading = true;
                        try {
                            let result = await this.$API.login.logout.delete();
                            if (result.code === 200) {
                                removeToken();
                                this.$TOOL.data.remove("USER_INFO");
                                this.info = { userId: null };
                                uni.$uv.route({
                                    url: '/pages/account/login/index'
                                });
                            }
                        } catch (error) {
                            console.error('退出登录失败:', error);
                        }
                        this.logoutLoading = false;
                    }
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

.loading-container {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 50vh;
}

.header-section {
    position: relative;
    padding-bottom: 20px;
}

.header-bg {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 200px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 0 0 30px 30px;
}

.header-content {
    position: relative;
    z-index: 1;
    padding: 40px 20px 0;
}

.user-info {
    display: flex;
    align-items: center;
    margin-bottom: 24px;
}

.avatar-wrapper {
    position: relative;
    margin-right: 16px;
}

.vip-badge {
    position: absolute;
    bottom: 0;
    right: 0;
    background: linear-gradient(135deg, #ffd700, #ffb347);
    color: #fff;
    font-size: 10px;
    padding: 2px 6px;
    border-radius: 8px;
    font-weight: bold;
}

.user-text {
    display: flex;
    flex-direction: column;
}

.username {
    font-size: 22px;
    font-weight: 600;
    color: #fff;
    margin-bottom: 4px;
}

.user-desc {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.8);
}

.stats-row {
    display: flex;
    align-items: center;
    justify-content: center;
    background: var(--bg-card);
    border-radius: 16px;
    padding: 20px;
    box-shadow: 0 4px 20px var(--shadow-color);
    transition: background-color 0.3s ease;
}

.stat-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
}

.stat-num {
    font-size: 20px;
    font-weight: 600;
    color: var(--text-color);
}

.stat-label {
    font-size: 12px;
    color: var(--text-muted);
    margin-top: 4px;
}

.stat-divider {
    width: 1px;
    height: 30px;
    background: var(--border-color);
}

.content-section {
    padding: 0 16px 20px;
}

.menu-card {
    background: var(--bg-card);
    border-radius: 16px;
    margin-bottom: 16px;
    overflow: hidden;
    box-shadow: 0 2px 12px var(--shadow-color);
    transition: background-color 0.3s ease;
}

.menu-item {
    display: flex;
    align-items: center;
    padding: 16px;
    border-bottom: 1px solid var(--border-color);
    
    &:last-child {
        border-bottom: none;
    }
    
    &:active {
        background: var(--primary-light);
    }
}

.menu-icon {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
}

.theme-icon {
    font-size: 18px;
}

.menu-title {
    flex: 1;
    font-size: 15px;
    color: var(--text-color);
}

.menu-arrow {
    color: var(--text-muted);
}

.menu-badge {
    min-width: 18px;
    height: 18px;
    padding: 0 5px;
    background: #ff4d4f;
    border-radius: 9px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 6px;
    
    text {
        font-size: 10px;
        color: #fff;
    }
}

.arrow-icon {
    font-size: 20px;
    font-weight: 300;
}

.logout-btn {
    width: 100%;
    height: 48px;
    border: none;
    border-radius: 24px;
    background: var(--bg-card);
    color: #ff4d4f;
    font-size: 16px;
    font-weight: 500;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-top: 20px;
    box-shadow: 0 2px 12px var(--shadow-color);
    
    &:active {
        background: var(--danger-light);
    }
}

.not-login-container {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 80vh;
    padding: 20px;
}

.not-login-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
}

.logo-wrapper {
    margin-bottom: 24px;
    box-shadow: 0 10px 40px rgba(102, 126, 234, 0.3);
    border-radius: 50px;
}

.not-login-title {
    font-size: 24px;
    font-weight: 600;
    color: var(--text-color);
    margin-bottom: 8px;
}

.not-login-subtitle {
    font-size: 14px;
    color: var(--text-muted);
    margin-bottom: 32px;
}

.login-btn {
    width: 220px;
    height: 48px;
    border: none;
    border-radius: 24px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #ffffff;
    font-size: 16px;
    font-weight: 500;
    display: flex;
    align-items: center;
    justify-content: center;
    box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
    
    &:active {
        transform: scale(0.98);
        box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
    }
}
</style>
