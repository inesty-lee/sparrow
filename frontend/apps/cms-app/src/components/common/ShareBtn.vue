<template>
    <view>
        <view class="btn-box" @click="open">
            <view class="d-flex justify-content-center">
                <uv-icon name="share-fill" size="24px" color="#999"></uv-icon>
            </view>
            <view class="text-muted fz-sm">分享</view>
        </view>
        <uv-popup mode="bottom" round="10" ref="popup" :closeOnClickOverlay="true" :closeable="false">
            <view class="box-body">
                <view class="normal-title justify-content-center m-0">
                    <view class="title-main">选择分享类型</view>
                </view>
            </view>
            <view class="box-body">
                <uv-row gutter="15">
                    <uv-col span="3">
                        <view class="text-center" @click="handleShare('point')">
                            <view class="d-flex justify-content-center">
                                <uv-image :src="$FILTER.staticFilter('/images/share/wechat_friend.png')" width="32px"
                                    height="32px"></uv-image>
                            </view>
                            <view class="mt-1">好友或群聊</view>
                        </view>
                    </uv-col>
                    <uv-col span="3">
                        <view class="text-center" @click="handleShare('point')">
                            <view class="d-flex justify-content-center">
                                <uv-image :src="$FILTER.staticFilter('/images/share/wechat_moments.png')" width="32px"
                                    height="32px"></uv-image>
                            </view>
                            <view class="mt-1">朋友圈</view>
                        </view>
                    </uv-col>
                    <uv-col span="3" v-if="posterLink">
                        <view class="text-center" @click="handleShare('poster')">
                            <view class="d-flex justify-content-center">
                                <uv-image :src="$FILTER.staticFilter('/images/share/poster.png')" width="32px"
                                    height="32px"></uv-image>
                            </view>
                            <view class="mt-1">生成海报</view>
                        </view>
                    </uv-col>
                    <!-- #ifdef H5 -->
                    <uv-col span="3">
                        <view class="text-center" @click="handleShare('copyUrl')">
                            <view class="d-flex justify-content-center">
                                <uv-image :src="$FILTER.staticFilter('/images/share/copy_url.png')" width="32px"
                                    height="32px"></uv-image>
                            </view>
                            <view class="mt-1">复制链接</view>
                        </view>
                    </uv-col>
                    <!-- #endif -->
                </uv-row>
            </view>
        </uv-popup>
        <uv-overlay :show="pointShow" :opacity="0.8" @click="pointShow = false">
            <view class="box-body text-white fz-lg">
                <view class="d-flex align-items-center justify-content-end gap-y-sm">
                    <uv-icon name="arrow-upward" color="#fff" size="32px"></uv-icon>
                </view>
                <view class="d-flex align-items-center justify-content-end gap-y-sm">
                    <view>1、点击右上角</view>
                    <view class="ml-1 mr-1">
                        <uv-icon name="more-dot-fill" color="#fff" size="24px"></uv-icon>
                    </view>
                    <view>按钮</view>
                </view>
                <view class="d-flex align-items-center justify-content-end gap-y-sm">
                    <view>2、转发给朋友或者分享到朋友圈</view>
                </view>
            </view>
        </uv-overlay>
        <!-- #ifdef H5 -->
        <view class="poster-box" v-if="posterShow">
            <view class="box-body text-center">
                <text class="fz-lg">长按保存图片到相册</text>
            </view>
            <view class="d-flex justify-content-center">
                <uv-image mode="widthFix" radius="10" :src="posterUrl" width="300px" height="auto"
                    v-if="posterUrl"></uv-image>
                <uv-loading-icon v-else></uv-loading-icon>
            </view>
            <view class="d-flex justify-content-center">
                <view class="box-body">
                    <uv-icon name="close-circle" color="#fff" size="32px" @click="posterShow = false"></uv-icon>
                </view>
            </view>
        </view>
        <view class="web-view-box" v-if="posterUrl || posterShow">
            <web-view :src="posterLink"></web-view>
        </view>
        <!-- #endif -->
    </view>
</template>

<script>
    export default {
        props: {
            posterLink: {
                type: String,
                default: ''
            }
        },
        data() {
            return {
                // 分享指引
                pointShow: false,
                // 分享海报
                posterShow: false,
                // 海报图片地址
                posterUrl: ''
            }
        },
        mounted() {
            // #ifdef H5
            // 监听web-view页面信息
            window.addEventListener('message', this.handleMessage);
            // #endif
        },
        methods: {
            open() {
                // 打开弹窗
                this.$refs.popup.open();
            },
            close() {
                // 关闭弹窗
                this.$refs.popup.close();
            },
            // 分享
            handleShare(type) {
                if (type == "copyUrl") {
                    // 复制链接
                    uni.setClipboardData({
                        data: window.location.href,
                        success: () => {
                            uni.showToast({
                                title: '复制成功',
                                icon: 'none'
                            })
                        }
                    });
                } else if (type == "point") {
                    // 打开分享指引
                    this.pointShow = true;
                    // 5秒后关闭分享指引
                    setTimeout(() => {
                        this.pointShow = false;
                    }, 5000)
                } else if (type == "poster") {
                    // #ifdef H5
                    // 打开分享海报
                    this.posterShow = true;
                    // #endif
                    // #ifdef MP-WEIXIN
                    uni.$uv.route({
                        url: '/pages/public/webview',
                        params: {
                            link: encodeURIComponent(this.posterLink),
                            title: '分享海报'
                        }
                    });
                    // #endif
                }
                // 关闭弹窗
                this.close();
            },
            // 接收web-view页面信息
            handleMessage(e) {
                this.posterUrl = e.data.posterUrl;
            }
        }
    }
</script>

<style scoped lang="scss">
    .btn-box {
        min-width: 50px;
        text-align: center;
    }

    .poster-box {
        position: fixed;
        top: 0;
        bottom: 0;
        left: 0;
        right: 0;
        z-index: 9;
        background-color: rgba(0, 0, 0, .8);
        color: $white;
    }

    .web-view-box {
        position: absolute;
        top: 0;
        left: -2000px;
        z-index: -1;
        width: 0;
        height: 0;
        overflow: hidden;
    }
</style>