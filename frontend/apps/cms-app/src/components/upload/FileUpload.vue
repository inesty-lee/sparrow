<template>
    <view class="custom-upload">
        <uni-file-picker :value="fileList" :limit="limit" file-mediatype="all" :file-extname="fileType"
            :auto-upload="false" @select="selectFile" @delete="deleteFile">
            <view :class="{'d-none':fileList.length >= limit}">
                <view class="box-body border rounded text-center">
                    <view class="d-flex justify-content-center">
                        <uv-icon name="plus-circle-fill" color="#333" size="32"></uv-icon>
                    </view>
                    <view class="text-muted mt-2" v-if="isShowTip">
                        <view>{{fileType.join("、")}}格式，文件不超过{{fileSize}}MB</view>
                        <view>若有多份文件，请合并为一个文件上传</view>
                    </view>
                </view>
            </view>
        </uni-file-picker>
    </view>
</template>

<script>
    export default {
        props: {
            // 父级的v-model值
            modelValue: {
                type: [String, Array],
                default: ''
            },
            // 数量限制
            limit: {
                type: Number,
                default: 1,
            },
            // 大小限制(MB)
            fileSize: {
                type: Number,
                default: 4,
            },
            // 文件类型
            fileType: {
                type: Array,
                default: () => ['doc', 'docx', 'xls', 'xlsx'],
            },
            // 文件标识
            bucketName: {
                type: String,
                default: 'userFile'
            },
            // 是否显示提示
            isShowTip: {
                type: Boolean,
                default: true
            }
        },
        data() {
            return {
                number: 0,
                fileList: []
            }
        },
        watch: {
            // 监听父级的v-model值
            modelValue: {
                handler(val) {
                    if (val) {
                        // 首先将值转为数组
                        const list = Array.isArray(val) ? val : val.split(',');
                        // 然后将数组转为对象数组
                        this.fileList = list.map(item => {
                            if (typeof item === "string") {
                                let itemArr = item.split('/');
                                let fullName = item.split('.');
                                let newItem = {
                                    name: itemArr[itemArr.length - 1],
                                    url: import.meta.env.VITE_APP_IMAGE_URL + item,
                                    extname: fullName[fullName.length - 1]
                                }
                                item = newItem
                            }
                            return item;
                        });
                    } else {
                        this.fileList = [];
                    }
                },
                immediate: true
            }
        },
        methods: {
            // 选择文件
            selectFile(e) {
                let file = e.tempFiles[0];
                // 校检文件类型
                if (this.fileType) {
                    const fileExt = file.extname;
                    const isTypeOk = this.fileType.indexOf(fileExt) >= 0;
                    if (!isTypeOk) {
                        uni.showToast({
                            icon: 'none',
                            title: '文件格式不正确'
                        })
                        return false;
                    }
                }
                // 校检文件大小
                if (this.fileSize) {
                    const isLt = file.size / 1024 / 1024 < this.fileSize;
                    if (!isLt) {
                        uni.showToast({
                            icon: 'none',
                            title: '文件大小不能超过' + this.fileSize + 'MB'
                        })
                        return false;
                    }
                }
                // 上传文件
                this.uploadFile({
                    file: e.tempFilePaths[0]
                })
            },
            // 上传文件
            async uploadFile(params) {
                let {
                    code,
                    data,
                    msg
                } = await this.$API.common.uploadFile.upload({
                    bucketName: this.bucketName
                }, {
                    filePath: params.file
                });
                if (data && data.fileName) {
                    let itemArr = data.fileName.split('/');
                    let fullName = data.fileName.split('.');
                    let newFile = {
                        name: itemArr[itemArr.length - 1],
                        url: data.fileName,
                        extname: fullName[fullName.length - 1]
                    }
                    let newFileList = [];
                    if (this.limit > 1) {
                        newFileList = this.$TOOL.objCopy(this.fileList);
                    }
                    newFileList.push(newFile);
                    this.$emit("update:modelValue", this.listToString(newFileList));
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: msg
                    });
                }
            },
            // 删除文件
            deleteFile(e) {
                let newFileList = this.$TOOL.objCopy(this.fileList);
                newFileList.splice(e.index, 1);
                this.$emit("update:modelValue", this.listToString(newFileList));
            },
            // 对象转成指定字符串分隔
            listToString(list, separator) {
                let array = [];
                separator = separator || ",";
                for (let i in list) {
                    if (list[i].url) {
                        array.push(list[i].url.replace(import.meta.env.VITE_APP_IMAGE_URL, ""))
                    }
                }
                if (this.limit > 1) {
                    return array;
                } else {
                    return array.join(separator);
                }
            }
        }
    };
</script>

<style scoped lang="scss">

</style>