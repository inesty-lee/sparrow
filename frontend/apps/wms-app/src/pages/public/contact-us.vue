<template>
    <view>
        <uv-image :src="$FILTER.staticFilter('images/contact_us.png')" mode="widthFix" width="100%"
            height="auto"></uv-image>
        <view class="box-body bg-white">
            <view class="normal-title">
                <view class="title-main">联系方式</view>
            </view>
            <view class="d-flex align-items-center gap-y">
                <uv-icon name="account-fill" size="32" color="info"></uv-icon>
                <view class="ml-2">
                    <view class="text-muted mb-1">联系人：</view>
                    <view class="fz-lg">{{info.contacts}}</view>
                </view>
            </view>
            <view class="d-flex align-items-center gap-y">
                <uv-icon name="phone-fill" size="32" color="info"></uv-icon>
                <view class="ml-2">
                    <view class="text-muted mb-1">联系电话：</view>
                    <view class="fz-lg">{{info.contactNumber}}</view>
                </view>
            </view>
            <view class="d-flex align-items-center gap-y">
                <uv-icon name="email-fill" size="32" color="info"></uv-icon>
                <view class="ml-2">
                    <view class="text-muted mb-1">联系邮箱：</view>
                    <view class="fz-lg">{{info.contactEmail}}</view>
                </view>
            </view>
            <view class="d-flex align-items-center gap-y">
                <uv-icon name="coupon-fill" size="32" color="info"></uv-icon>
                <view class="ml-2">
                    <view class="text-muted mb-1">邮政编码：</view>
                    <view class="fz-lg">{{info.postalCode}}</view>
                </view>
            </view>
            <view class="d-flex align-items-center gap-y">
                <uv-icon name="map-fill" size="32" color="info"></uv-icon>
                <view class="ml-2">
                    <view class="text-muted mb-1">联系地址：</view>
                    <view class="fz-lg">{{info.contactAddress}}</view>
                </view>
            </view>
        </view>
        <view class="box-body">
            <view class="text-muted text-center lh-lg">
                <view>
                    <text>主办单位：</text>
                    <text>{{info.hostOrganization}}</text>
                </view>
                <view>
                    <text>技术支持：</text>
                    <text>{{info.technicalSupport}}</text>
                </view>
                <view>
                    <text>{{info.recordNumber}}</text>
                </view>
            </view>
        </view>
    </view>
</template>

<script>
    export default {
        data() {
            return {
                loading: false,
                // 详情数据
                info: {
                    id: null
                }
            }
        },
        onLoad(options) {
            // 获取详情数据
            this.getInfo()
        },
        methods: {
            // 获取详情数据
            getInfo() {
                this.loading = true;
                // 模拟后台接口交互数据
                setTimeout(() => {
                    let data = {
                        id: 1,
                        // 联系人
                        contacts: '招生就业中心',
                        // 联系电话
                        contactNumber: '0773-5895162',
                        // 联系邮箱
                        contactEmail: 'jyb@glmc.edu.cn',
                        // 联系地址
                        contactAddress: '广西壮族自治区桂林市临桂区致远路1号',
                        // 邮编
                        postalCode: '541199',
                        // 主办单位
                        hostOrganization: '桂林医学院',
                        // 技术支持
                        technicalSupport: '广西大数据科技有限公司',
                        // 备案号
                        recordNumber: '桂ICP备06010128-1号'
                    };
                    // 赋值
                    this.info = data;
                    // 移除loading效果
                    this.loading = false;
                }, 1000)
            }
        }
    }
</script>

<style scoped lang="scss">

</style>