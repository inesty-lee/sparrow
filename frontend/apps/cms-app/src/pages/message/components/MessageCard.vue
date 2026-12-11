<template>
    <view class="box-body bg-white" :class="{'box-card':type=='card'}">
        <view @click="chatRoom(item)">
            <view class="d-flex align-items-center">
                <view class="flex-shrink-0 pr-2">
                    <view class="position-relative">
                        <uv-avatar :src="$FILTER.imgUrlFilter(item.fromAvatar)" size="48"></uv-avatar>
                        <view class="dot-badge" v-if="badgeShow && item.unreadFlag == 1">
                            <uv-badge :isDot="true"></uv-badge>
                        </view>
                    </view>
                </view>
                <view class="flex-fill">
                    <view class="d-flex align-items-center">
                        <view class="flex-fill uv-line-1">
                            <text class="fz-lg">{{item.fromName}}</text>
                        </view>
                        <view class="flex-shrink-0 text-muted" v-if="item.lastMessage">
                            <uni-dateformat :date="item.lastMessage.createTime" format="yyyy-MM-dd"
                                :threshold="[60000,2592000000]"></uni-dateformat>
                        </view>
                    </view>
                    <view class="pt-1 text-muted" v-if="item.lastMessage">
                        <view v-if="item.lastMessage.type=='image'">
                            [图片]
                        </view>
                        <view class="uv-line-1" v-if="item.lastMessage.type=='text'">
                            <text class="muted">{{item.lastMessage.content}}</text>
                        </view>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script>
    export default {
        props: {
            item: {
                type: Object,
                default () {
                    return {}
                }
            },
            type: {
                type: String,
                default: 'list'
            }
        },
        data() {
            return {
                badgeShow: true
            }
        },
        created() {

        },
        methods: {
            // 聊天室
            chatRoom(item) {
                uni.$uv.route({
                    url: '/pages/message/chat-room',
                    params: {
                        chatRoomId: item.chatRoomId,
                        otherId: item.fromId,
                        otherAvatar: item.fromAvatar ? encodeURIComponent(item.fromAvatar) : '',
                        otherName: item.fromName,
                        ownId: item.toId,
                        ownAvatar: item.toAvatar ? encodeURIComponent(item.toAvatar) : '',
                        ownName: item.toName
                    }
                })
                // 隐藏红点
                this.badgeShow = false;
            }
        }
    }
</script>

<style scoped lang="scss">

</style>