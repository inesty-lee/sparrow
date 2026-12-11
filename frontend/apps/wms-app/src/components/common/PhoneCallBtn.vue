<template>
    <view class="btn-box" @click="handlePhoneCall(telephone)">
        <view class="d-flex justify-content-center">
            <uv-icon name="server-fill" size="24px" color="#999"></uv-icon>
        </view>
        <view class="text-muted fz-sm">咨询</view>
    </view>
</template>

<script>
    export default {
        props: {
            telephone: {
                type: [String, Number],
                default: ''
            }
        },
        data() {
            return {

            }
        },
        created() {

        },
        methods: {
            // 拨号
            handlePhoneCall(telephone) {
                if (telephone) {
                    uni.showModal({
                        title: '温馨提示',
                        content: '确定拨打电话' + telephone + '？',
                        success: (res) => {
                            if (res.confirm) {
                                uni.makePhoneCall({
                                    phoneNumber: telephone
                                });
                            }
                        }
                    })
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: '暂未设置联系电话'
                    });
                }
            }
        }
    }
</script>

<style scoped lang="scss">
    .btn-box {
        min-width: 50px;
        text-align: center;
    }
</style>