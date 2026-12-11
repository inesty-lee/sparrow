<template>
    <view class="btn-box">
        <view v-if="showBtn">
            <uv-button text="下载" icon="download" :loading="progress != 0" @click="download(filePath)"></uv-button>
        </view>
        <view v-else>
            <uv-loading-icon v-if="progress != 0"></uv-loading-icon>
            <uv-text type="primary" prefixIcon="download" text="下载" :iconStyle="{color: $COLOR.primary}"
                @click="download(filePath)" v-else></uv-text>
        </view>
    </view>
</template>

<script>
import tool from '@/utils/tool'

export default {
        props: {
            filePath: {
                type: String,
                default: ''
            },
            showBtn: {
                type: Boolean,
                default: false
            }
        },
        data() {
            return {
                progress: 0
            }
        },
        methods: {
            // 下载
            download(url) {
                if (url) {
                    // #ifdef H5
                    let urlArr = url.split('/')
                    let a = document.createElement('a');
                    a.download = urlArr[urlArr.length - 1];
					let newVal = url.indexOf('http') != -1 ? url : import.meta.env.VITE_APP_IMAGE_URL + '?key='+tool.crypto.MD5(url + 'crep-view-file-key')
					+'&fileName='+url;
                    a.href = newVal;
                    a.target = '_blank';
                    document.body.appendChild(a);
                    a.click();
                    document.body.removeChild(a);
                    // #endif
                    // #ifdef APP-PLUS || MP-WEIXIN
                    const downloadTask = uni.downloadFile({
                        url: import.meta.env.VITE_APP_IMAGE_URL + url,
                        success: (res) => {
                            if (res.statusCode === 200) {
                                console.log('下载文件成功');
                                // 保存文件到本地
                                uni.saveFile({
                                    tempFilePath: res.tempFilePath,
                                    success: (res2) => {
                                        uni.showModal({
                                            title: '保存文件成功',
                                            content: '文件已保存到：' + res2.savedFilePath,
                                            cancelText: '我知道了',
                                            confirmText: '打开文件',
                                            success: (res3) => {
                                                if (res3.confirm) {
                                                    // 打开文件
                                                    uni.openDocument({
                                                        filePath: res2
                                                            .savedFilePath,
                                                        showMenu: true,
                                                        success: (res4) => {
                                                            console.log(
                                                                '打开文件成功'
                                                            );
                                                        },
                                                        fail: (err) => {
                                                            uni.showToast({
                                                                icon: 'none',
                                                                title: '打开文件失败'
                                                            })
                                                        }
                                                    });
                                                }
                                            }
                                        });
                                    },
                                    fail: (err) => {
                                        uni.showToast({
                                            icon: 'none',
                                            title: '保存文件失败'
                                        })
                                    }
                                });
                            }
                        },
                        fail: (err) => {
                            uni.showToast({
                                icon: 'none',
                                title: '下载文件失败'
                            })
                        }
                    });
                    // 监听下载进度
                    downloadTask.onProgressUpdate((res) => {
                        if (res.progress < 100) {
                            this.progress = res.progress;
                        } else {
                            this.progress = 0;
                        }
                    })
                    // #endif
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: '未找到下载文件'
                    })
                }
            }
        }
    };
</script>

<style scoped lang="scss">
    .btn-box {
        min-width: 50px;
        text-align: center;
    }
</style>