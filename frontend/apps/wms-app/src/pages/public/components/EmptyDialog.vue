<template>
    <uv-popup mode="right" ref="popup" :customStyle="{'width':'350px'}" :closeOnClickOverlay="false" closeable>
        <view class="column-layout">
            <view class="fixed-box">
                <view class="box-body">
                    <view class="normal-title m-0">
                        <view class="title-main">空弹窗</view>
                    </view>
                </view>
            </view>
            <view class="scroll-box">
                <view class="box-body">
                    我是弹窗内容
                </view>
            </view>
            <view class="fixed-box">
                <view class="box-body">
                    <uv-button type="primary" text="确定" :loading="loading" @click="handleSubmit"></uv-button>
                </view>
            </view>
        </view>
    </uv-popup>
</template>

<script>
    export default {
        data() {
            return {
                loading: false,
                // 验证规则
                rules: {

                },
                // 表单数据
                form: {

                }
            }
        },
        created() {

        },
        methods: {
            open(row) {
                if (row) {
                    // 填充数据
                    this.setData(row)
                } else {
                    // 重置数据
                    this.form = this.$options.data().form;
                }
                // 打开弹窗
                this.$refs.popup.open();
            },
            close() {
                // 关闭弹窗
                this.$refs.popup.close();
            },
            // 填充数据
            setData(data) {
                Object.assign(this.form, data)
            },
            // 确定按钮
            handleSubmit() {
                this.loading = true;
                // 模拟后台接口交互数据
                setTimeout(() => {
                    // 移除loading效果
                    this.loading = false;
                    // 触发父级的回调
                    this.$emit("success")
                    // 关闭弹窗
                    this.close()
                }, 1000)
            }
        }
    }
</script>

<style scoped lang="scss">

</style>