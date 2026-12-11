<template>
    <view>
        <view class="custom-cell">
            <uv-cell-group :border="false">
                <uv-cell isLink name="/pages/account/reset-password" @click="cellChange">
                    <template v-slot:icon>
                        <view class="pr-2">
                            <uv-image :src="$FILTER.staticFilter('/images/cell/reset_password.png')" width="24px"
                                height="24px"></uv-image>
                        </view>
                    </template>
                    <template v-slot:title>
                        <text class="fz-lg">修改密码</text>
                    </template>
                </uv-cell>
                <uv-cell isLink name="/pages/account/telephone-binding" @click="cellChange">
                    <template v-slot:icon>
                        <view class="pr-2">
                            <uv-image :src="$FILTER.staticFilter('/images/cell/telephone_binding.png')" width="24px"
                                height="24px"></uv-image>
                        </view>
                    </template>
                    <template v-slot:title>
                        <text class="fz-lg">绑定手机</text>
                    </template>
                </uv-cell>
                <uv-cell isLink name="/pages/account/email-binding" @click="cellChange">
                    <template v-slot:icon>
                        <view class="pr-2">
                            <uv-image :src="$FILTER.staticFilter('/images/cell/email_binding.png')" width="24px"
                                height="24px"></uv-image>
                        </view>
                    </template>
                    <template v-slot:title>
                        <text class="fz-lg">绑定邮箱</text>
                    </template>
                </uv-cell>
                <uv-cell isLink name="/pages/account/wechat-unbind" @click="cellChange">
                    <template v-slot:icon>
                        <view class="pr-2">
                            <uv-image :src="$FILTER.staticFilter('/images/cell/wechat_unbind.png')" width="24px"
                                height="24px"></uv-image>
                        </view>
                    </template>
                    <template v-slot:title>
                        <text class="fz-lg">解绑微信账号</text>
                    </template>
                </uv-cell>
            </uv-cell-group>
        </view>
    </view>
</template>

<script>
    export default {
        data() {
            return {

            }
        },
        onLoad(options) {

        },
        methods: {
            // 点击单元格菜单
            cellChange(e) {
                if (e.name) {
                    uni.$uv.route({
                        url: e.name
                    });
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: '功能正在研发中...'
                    })
                }
            },
        }
    }
</script>

<style scoped lang="scss">

</style>