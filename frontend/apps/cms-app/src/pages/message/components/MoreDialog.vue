<template>
    <view v-if="show">
        <view class="mask-box" @click="close"></view>
        <view class="position-relative box-body bg-white uv-border-top">
            <uv-row gutter="15">
                <uv-col span="3">
                    <view class="text-center pt-1 pb-1" @click="chooseImage">
                        <view class="d-flex justify-content-center">
                            <view class="box-body bg-light rounded-lg">
                                <uv-icon name="photo-fill" size="30px"></uv-icon>
                            </view>
                        </view>
                        <view class="mt-1">照片</view>
                    </view>
                </uv-col>
            </uv-row>
        </view>
    </view>
</template>

<script>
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
                show: false
            }
        },
        created() {

        },
        methods: {
            open() {
                // 打开弹窗
                this.show = true;
            },
            close() {
                // 关闭弹窗
                this.show = false;
            },
            // 选择图片
            chooseImage() {
                // #ifdef MP-WEIXIN
                uni.chooseMedia({
                    count: 1,
                    mediaType: ['image'],
                    sourceType: ['album'],
                    success: (res) => {
                        this.uploadFile({
                            file: res.tempFiles[0].tempFilePath
                        });
                    }
                });
                // #endif
                // #ifndef MP-WEIXIN
                uni.chooseImage({
                    count: 1,
                    sourceType: ['album'],
                    success: (res) => {
                        this.uploadFile({
                            file: res.tempFiles[0].path
                        });
                    },
                })
                // #endif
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
                if (data && data.fileName) {
                    // 触发父级的回调
                    this.$emit('callback', {
                        value: data.fileName,
                        type: 'image'
                    });
                    // 关闭弹窗
                    this.close();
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

<style scoped lang="scss">
    .mask-box {
        position: fixed;
        top: 0;
        bottom: 0;
        left: 0;
        right: 0;
        background-color: transparent;
    }
</style>