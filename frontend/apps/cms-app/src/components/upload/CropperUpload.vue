<template>
    <uv-popup mode="bottom" round="10" ref="popup" :closeOnClickOverlay="false" closeable>
        <view class="box-body">
            <view class="normal-title m-0">
                <view class="title-main">图片剪裁</view>
            </view>
        </view>
        <view class='cropper-content'>
            <view v-if="isShowImg" class="uni-corpper"
                :style="'width:'+cropperInitW+'px;height:'+cropperInitH+'px;background:#000'">
                <view class="uni-corpper-content"
                    :style="'width:'+cropperW+'px;height:'+cropperH+'px;left:'+cropperL+'px;top:'+cropperT+'px'">
                    <image :src="imageSrc" :style="'width:'+cropperW+'px;height:'+cropperH+'px'"></image>
                    <view class="uni-corpper-crop-box" @touchstart.stop="contentStartMove"
                        @touchmove.stop="contentMoveing"
                        :style="'left:'+cutL+'px;top:'+cutT+'px;right:'+cutR+'px;bottom:'+cutB+'px'">
                        <view class="uni-cropper-view-box">
                            <view class="uni-cropper-dashed-h"></view>
                            <view class="uni-cropper-dashed-v"></view>
                            <view class="uni-cropper-line-t" data-drag="top" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove">
                            </view>
                            <view class="uni-cropper-line-r" data-drag="right" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-line-b" data-drag="bottom" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-line-l" data-drag="left" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove">
                            </view>
                            <view class="uni-cropper-point point-t" data-drag="top" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-point point-tr" data-drag="topTight"></view>
                            <view class="uni-cropper-point point-r" data-drag="right" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-point point-rb" data-drag="rightBottom"
                                @touchstart.stop="dragStart" @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-point point-b" data-drag="bottom" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-point point-bl" data-drag="bottomLeft"></view>
                            <view class="uni-cropper-point point-l" data-drag="left" @touchstart.stop="dragStart"
                                @touchmove.stop="dragMove"></view>
                            <view class="uni-cropper-point point-lt" data-drag="leftTop"></view>
                        </view>
                    </view>
                </view>
            </view>
        </view>
        <view class='box-body'>
            <uv-button type="primary" text="剪裁并上传" :loading="loading" @click="handleCropping"></uv-button>
        </view>
        <canvas canvas-id="myCanvas"
            :style="'position:absolute;border: 1px solid red; width:'+imageW+'px;height:'+imageH+'px;top:-9999px;left:-9999px;'"></canvas>
    </uv-popup>
</template>

<script>
    let sysInfo = uni.getSystemInfoSync();
    let SCREEN_WIDTH = sysInfo.screenWidth
    let PAGE_X, // 手按下的x位置
        PAGE_Y, // 手按下y的位置 
        PR = sysInfo.pixelRatio, // dpi
        T_PAGE_X, // 手移动的时候x的位置
        T_PAGE_Y, // 手移动的时候Y的位置
        CUT_L, // 初始化拖拽元素的left值
        CUT_T, // 初始化拖拽元素的top值
        CUT_R, // 初始化拖拽元素的right值
        CUT_B, // 初始化拖拽元素的bottom值
        CUT_W, // 初始化拖拽元素的宽度
        CUT_H, //  初始化拖拽元素的高度
        IMG_RATIO, // 图片比例
        IMG_REAL_W, // 图片实际的宽度
        IMG_REAL_H, // 图片实际的高度
        DRAFG_MOVE_RATIO = 1, // 移动时候的比例,
        INIT_DRAG_POSITION = 100, // 初始化屏幕宽度和裁剪区域的宽度之差，用于设置初始化裁剪的宽度
        DRAW_IMAGE_W = sysInfo.screenWidth // 设置生成的图片宽度

    export default {
        props: {
            // 文件标识
            bucketName: {
                type: String,
                default: 'userPic'
            }
        },
        data() {
            return {
                loading: false,
                imageSrc: '',
                isShowImg: false,
                // 初始化的宽高
                cropperInitW: SCREEN_WIDTH,
                cropperInitH: SCREEN_WIDTH,
                // 动态的宽高
                cropperW: SCREEN_WIDTH,
                cropperH: SCREEN_WIDTH,
                // 动态的left和top值
                cropperL: 0,
                cropperT: 0,
                transL: 0,
                transT: 0,
                // 图片缩放值
                scaleP: 0,
                imageW: 0,
                imageH: 0,
                // 裁剪框的宽高
                cutL: 0,
                cutT: 0,
                cutB: SCREEN_WIDTH,
                cutR: '100%',
                qualityWidth: DRAW_IMAGE_W,
                innerAspectRadio: DRAFG_MOVE_RATIO
            }
        },
        methods: {
            open() {
                this.chooseImage()
            },
            close() {
                // 关闭弹窗
                this.$refs.popup.close();
            },
            setData(obj) {
                Object.keys(obj).forEach((key) => {
                    this.$set(this.$data, key, obj[key])
                });
            },
            chooseImage() {
                // #ifdef MP-WEIXIN
                uni.chooseMedia({
                    count: 1,
                    mediaType: ['image'],
                    sourceType: ['album'],
                    success: (res) => {
                        this.setData({
                            imageSrc: res.tempFiles[0].tempFilePath
                        })
                        this.loadImage();
                    }
                });
                // #endif
                // #ifndef MP-WEIXIN
                uni.chooseImage({
                    count: 1,
                    sourceType: ['album'],
                    success: (res) => {
                        this.setData({
                            imageSrc: res.tempFiles[0].path
                        })
                        this.loadImage();
                    },
                })
                // #endif
            },
            loadImage() {
                uni.getImageInfo({
                    src: this.imageSrc,
                    success: (res) => {
                        // 打开弹窗
                        this.$refs.popup.open();
                        IMG_RATIO = res.width / res.height
                        if (IMG_RATIO >= 1) {
                            IMG_REAL_W = SCREEN_WIDTH
                            IMG_REAL_H = SCREEN_WIDTH / IMG_RATIO
                        } else {
                            IMG_REAL_W = SCREEN_WIDTH * IMG_RATIO
                            IMG_REAL_H = SCREEN_WIDTH
                        }
                        let minRange = IMG_REAL_W > IMG_REAL_H ? IMG_REAL_W : IMG_REAL_H
                        INIT_DRAG_POSITION = minRange > INIT_DRAG_POSITION ? INIT_DRAG_POSITION : minRange
                        // 根据图片的宽高显示不同的效果，保证图片可以正常显示
                        if (IMG_RATIO >= 1) {
                            let cutT = Math.ceil((SCREEN_WIDTH / IMG_RATIO - (SCREEN_WIDTH / IMG_RATIO)) /
                                2);
                            let cutB = cutT;
                            let cutL = Math.ceil((SCREEN_WIDTH - IMG_REAL_H) / 2);
                            let cutR = cutL;
                            this.setData({
                                cropperW: SCREEN_WIDTH,
                                cropperH: SCREEN_WIDTH / IMG_RATIO,
                                // 初始化left值和right值
                                cropperL: Math.ceil((SCREEN_WIDTH - SCREEN_WIDTH) / 2),
                                cropperT: Math.ceil((SCREEN_WIDTH - SCREEN_WIDTH / IMG_RATIO) / 2),
                                cutL: cutL,
                                cutT: cutT,
                                cutR: cutR,
                                cutB: cutB,
                                // 图片缩放值
                                imageW: IMG_REAL_W,
                                imageH: IMG_REAL_H,
                                scaleP: IMG_REAL_W / SCREEN_WIDTH,
                                qualityWidth: DRAW_IMAGE_W,
                                innerAspectRadio: IMG_RATIO
                            })
                        } else {
                            let cutL = Math.ceil((SCREEN_WIDTH * IMG_RATIO - (SCREEN_WIDTH * IMG_RATIO)) /
                                2);
                            let cutR = cutL;
                            let cutT = Math.ceil((SCREEN_WIDTH - IMG_REAL_W) / 2);
                            let cutB = cutT;
                            this.setData({
                                cropperW: SCREEN_WIDTH * IMG_RATIO,
                                cropperH: SCREEN_WIDTH,
                                // 初始化left值和right值
                                cropperL: Math.ceil((SCREEN_WIDTH - SCREEN_WIDTH * IMG_RATIO) / 2),
                                cropperT: Math.ceil((SCREEN_WIDTH - SCREEN_WIDTH) / 2),
                                cutL: cutL,
                                cutT: cutT,
                                cutR: cutR,
                                cutB: cutB,
                                // 图片缩放值
                                imageW: IMG_REAL_W,
                                imageH: IMG_REAL_H,
                                scaleP: IMG_REAL_W / SCREEN_WIDTH,
                                qualityWidth: DRAW_IMAGE_W,
                                innerAspectRadio: IMG_RATIO
                            })
                        }
                        this.setData({
                            isShowImg: true
                        })
                    }
                })
            },
            // 拖动时候触发的touchStart事件
            contentStartMove(e) {
                PAGE_X = e.touches[0].pageX
                PAGE_Y = e.touches[0].pageY
            },
            // 拖动时候触发的touchMove事件
            contentMoveing(e) {
                var dragLengthX = (PAGE_X - e.touches[0].pageX) * DRAFG_MOVE_RATIO
                var dragLengthY = (PAGE_Y - e.touches[0].pageY) * DRAFG_MOVE_RATIO
                // 左移
                if (dragLengthX > 0) {
                    if (this.cutL - dragLengthX < 0) dragLengthX = this.cutL
                } else {
                    if (this.cutR + dragLengthX < 0) dragLengthX = -this.cutR
                }
                if (dragLengthY > 0) {
                    if (this.cutT - dragLengthY < 0) dragLengthY = this.cutT
                } else {
                    if (this.cutB + dragLengthY < 0) dragLengthY = -this.cutB
                }
                this.setData({
                    cutL: this.cutL - dragLengthX,
                    cutT: this.cutT - dragLengthY,
                    cutR: this.cutR + dragLengthX,
                    cutB: this.cutB + dragLengthY
                })
                PAGE_X = e.touches[0].pageX
                PAGE_Y = e.touches[0].pageY
            },
            // 设置大小的时候触发的touchStart事件
            dragStart(e) {
                T_PAGE_X = e.touches[0].pageX
                T_PAGE_Y = e.touches[0].pageY
                CUT_L = this.cutL
                CUT_R = this.cutR
                CUT_B = this.cutB
                CUT_T = this.cutT
            },
            // 设置大小的时候触发的touchMove事件
            dragMove(e) {
                var dragType = e.target.dataset.drag
                switch (dragType) {
                    case 'right':
                        var dragLength = (T_PAGE_X - e.touches[0].pageX) * DRAFG_MOVE_RATIO
                        if (CUT_R + dragLength < 0) dragLength = -CUT_R
                        if (CUT_B + dragLength < 0) dragLength = -CUT_B
                        this.setData({
                            cutR: CUT_R + dragLength,
                            cutB: CUT_B + dragLength
                        })
                        break;
                    case 'left':
                        var dragLength = (T_PAGE_X - e.touches[0].pageX) * DRAFG_MOVE_RATIO
                        if (CUT_L - dragLength < 0) dragLength = CUT_L
                        if (CUT_B - dragLength < 0) dragLength = CUT_B
                        if ((CUT_L - dragLength) > (this.cropperW - this.cutR)) dragLength = CUT_L - (this.cropperW -
                            this.cutR)
                        this.setData({
                            cutL: CUT_L - dragLength,
                            cutB: CUT_B - dragLength
                        })
                        break;
                    case 'top':
                        var dragLength = (T_PAGE_Y - e.touches[0].pageY) * DRAFG_MOVE_RATIO
                        if (CUT_T - dragLength < 0) dragLength = CUT_T
                        if (CUT_R - dragLength < 0) dragLength = CUT_R
                        if ((CUT_T - dragLength) > (this.cropperH - this.cutB)) dragLength = CUT_T - (this.cropperH -
                            this.cutB)
                        this.setData({
                            cutT: CUT_T - dragLength,
                            cutR: CUT_R - dragLength
                        })
                        break;
                    case 'bottom':
                        var dragLength = (T_PAGE_Y - e.touches[0].pageY) * DRAFG_MOVE_RATIO
                        if (CUT_B + dragLength < 0) dragLength = -CUT_B
                        if (CUT_R + dragLength < 0) dragLength = -CUT_R
                        this.setData({
                            cutB: CUT_B + dragLength,
                            cutR: CUT_R + dragLength
                        })
                        break;
                    case 'rightBottom':
                        var dragLength = (T_PAGE_X - e.touches[0].pageX) * DRAFG_MOVE_RATIO
                        if (CUT_R + dragLength < 0) dragLength = -CUT_R
                        if (CUT_B + dragLength < 0) dragLength = -CUT_B
                        this.setData({
                            cutR: CUT_R + dragLength,
                            cutB: CUT_B + dragLength
                        })
                        break;
                    default:
                        break;
                }
            },
            // 剪裁并上传
            handleCropping() {
                this.loading = true;
                // 将图片写入画布
                const ctx = uni.createCanvasContext('myCanvas', this);
                ctx.drawImage(this.imageSrc, 0, 0, IMG_REAL_W, IMG_REAL_H);
                ctx.draw(true, () => {
                    // 获取画布要裁剪的位置和宽度，均为百分比 * 画布中图片的宽度，保证了在微信小程序中裁剪的图片模糊、位置不对的问题，canvasT = (this.cutT / this.cropperH) * (this.imageH / pixelRatio)
                    var canvasW = ((this.cropperW - this.cutL - this.cutR) / this.cropperW) * IMG_REAL_W;
                    var canvasH = ((this.cropperH - this.cutT - this.cutB) / this.cropperH) * IMG_REAL_H;
                    var canvasL = (this.cutL / this.cropperW) * IMG_REAL_W;
                    var canvasT = (this.cutT / this.cropperH) * IMG_REAL_H;
                    uni.canvasToTempFilePath({
                        x: canvasL,
                        y: canvasT,
                        width: canvasW,
                        height: canvasH,
                        destWidth: canvasW,
                        destHeight: canvasH,
                        quality: 0.5,
                        canvasId: 'myCanvas',
                        success: (response) => {
                            // 上传文件
                            this.uploadFile({
                                file: response.tempFilePath
                            })
                        }
                    }, this);
                });
            },
            // 上传文件
            async uploadFile(params) {
                let {
                    code,
                    data,
                    msg
                } = await this.$API.common.upload.upload({
                    bucketName: this.bucketName
                }, {
                    filePath: params.file
                });
                // 移除loading效果
                this.loading = false;
                if (data && data.fileName) {
                    this.$emit('success', data.fileName)
                    // 关闭弹窗
                    this.close()
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: msg
                    });
                }
            }
        }
    }
</script>

<style lang="scss" scoped>
    .cropper-content {
        // min-height: 750rpx;
        width: 100%;
    }

    .uni-corpper {
        position: relative;
        overflow: hidden;
        -webkit-user-select: none;
        -moz-user-select: none;
        -ms-user-select: none;
        user-select: none;
        -webkit-tap-highlight-color: transparent;
        -webkit-touch-callout: none;
        box-sizing: border-box;
    }

    .uni-corpper-content {
        position: relative;
    }

    .uni-corpper-content image {
        display: block;
        width: 100%;
        min-width: 0 !important;
        max-width: none !important;
        height: 100%;
        min-height: 0 !important;
        max-height: none !important;
        image-orientation: 0deg !important;
        margin: 0 auto;
    }

    /* 移动图片效果 */

    .uni-cropper-drag-box {
        position: absolute;
        top: 0;
        right: 0;
        bottom: 0;
        left: 0;
        cursor: move;
        background: rgba(0, 0, 0, 0.6);
        z-index: 1;
    }

    /* 内部的信息 */

    .uni-corpper-crop-box {
        position: absolute;
        background: rgba(255, 255, 255, 0.3);
        z-index: 2;
    }

    .uni-corpper-crop-box .uni-cropper-view-box {
        position: relative;
        display: block;
        width: 100%;
        height: 100%;
        overflow: visible;
        outline: 1rpx solid #3c9cff;
        outline-color: rgba(102, 153, 255, .75)
    }

    /* 横向虚线 */

    .uni-cropper-dashed-h {
        position: absolute;
        top: 33.33333333%;
        left: 0;
        width: 100%;
        height: 33.33333333%;
        border-top: 1rpx dashed rgba(255, 255, 255, 0.5);
        border-bottom: 1rpx dashed rgba(255, 255, 255, 0.5);
    }

    /* 纵向虚线 */

    .uni-cropper-dashed-v {
        position: absolute;
        left: 33.33333333%;
        top: 0;
        width: 33.33333333%;
        height: 100%;
        border-left: 1rpx dashed rgba(255, 255, 255, 0.5);
        border-right: 1rpx dashed rgba(255, 255, 255, 0.5);
    }

    /* 四个方向的线  为了之后的拖动事件*/

    .uni-cropper-line-t {
        position: absolute;
        display: block;
        width: 100%;
        background-color: #3c9cff;
        top: 0;
        left: 0;
        height: 1rpx;
        opacity: 0.1;
        cursor: n-resize;
    }

    .uni-cropper-line-t::before {
        content: '';
        position: absolute;
        top: 50%;
        right: 0rpx;
        width: 100%;
        -webkit-transform: translate3d(0, -50%, 0);
        transform: translate3d(0, -50%, 0);
        bottom: 0;
        height: 41rpx;
        background: transparent;
        z-index: 11;
    }

    .uni-cropper-line-r {
        position: absolute;
        display: block;
        background-color: #3c9cff;
        top: 0;
        right: 0rpx;
        width: 1rpx;
        opacity: 0.1;
        height: 100%;
        cursor: e-resize;
    }

    .uni-cropper-line-r::before {
        content: '';
        position: absolute;
        top: 0;
        left: 50%;
        width: 41rpx;
        -webkit-transform: translate3d(-50%, 0, 0);
        transform: translate3d(-50%, 0, 0);
        bottom: 0;
        height: 100%;
        background: transparent;
        z-index: 11;
    }

    .uni-cropper-line-b {
        position: absolute;
        display: block;
        width: 100%;
        background-color: #3c9cff;
        bottom: 0;
        left: 0;
        height: 1rpx;
        opacity: 0.1;
        cursor: s-resize;
    }

    .uni-cropper-line-b::before {
        content: '';
        position: absolute;
        top: 50%;
        right: 0rpx;
        width: 100%;
        -webkit-transform: translate3d(0, -50%, 0);
        transform: translate3d(0, -50%, 0);
        bottom: 0;
        height: 41rpx;
        background: transparent;
        z-index: 11;
    }

    .uni-cropper-line-l {
        position: absolute;
        display: block;
        background-color: #3c9cff;
        top: 0;
        left: 0;
        width: 1rpx;
        opacity: 0.1;
        height: 100%;
        cursor: w-resize;
    }

    .uni-cropper-line-l::before {
        content: '';
        position: absolute;
        top: 0;
        left: 50%;
        width: 41rpx;
        -webkit-transform: translate3d(-50%, 0, 0);
        transform: translate3d(-50%, 0, 0);
        bottom: 0;
        height: 100%;
        background: transparent;
        z-index: 11;
    }

    .uni-cropper-point {
        width: 5rpx;
        height: 5rpx;
        background-color: #3c9cff;
        opacity: .75;
        position: absolute;
        z-index: 3;
    }

    .point-t {
        top: -3rpx;
        left: 50%;
        margin-left: -3rpx;
        cursor: n-resize;
    }

    .point-tr {
        top: -3rpx;
        left: 100%;
        margin-left: -3rpx;
        cursor: n-resize;
    }

    .point-r {
        top: 50%;
        left: 100%;
        margin-left: -3rpx;
        margin-top: -3rpx;
        cursor: n-resize;
    }

    .point-rb {
        left: 100%;
        top: 100%;
        -webkit-transform: translate3d(-50%, -50%, 0);
        transform: translate3d(-50%, -50%, 0);
        cursor: n-resize;
        width: 36rpx;
        height: 36rpx;
        background-color: #3c9cff;
        position: absolute;
        z-index: 1112;
        opacity: 1;
    }

    .point-b {
        left: 50%;
        top: 100%;
        margin-left: -3rpx;
        margin-top: -3rpx;
        cursor: n-resize;
    }

    .point-bl {
        left: 0%;
        top: 100%;
        margin-left: -3rpx;
        margin-top: -3rpx;
        cursor: n-resize;
    }

    .point-l {
        left: 0%;
        top: 50%;
        margin-left: -3rpx;
        margin-top: -3rpx;
        cursor: n-resize;
    }

    .point-lt {
        left: 0%;
        top: 0%;
        margin-left: -3rpx;
        margin-top: -3rpx;
        cursor: n-resize;
    }

    /* 裁剪框预览内容 */

    .uni-cropper-viewer {
        position: relative;
        width: 100%;
        height: 100%;
        overflow: hidden;
    }

    .uni-cropper-viewer image {
        position: absolute;
        z-index: 2;
    }
</style>