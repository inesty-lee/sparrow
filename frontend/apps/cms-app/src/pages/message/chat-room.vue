<template>
    <view class="chat-room">
        <view class="box-body">
            <view class="custom-list" v-if="list.data && list.data.length>0">
                <uv-load-more :status="list.loadStatus" line @loadmore="loadMore" />
                <uv-list>
                    <uv-list-item v-for="(item,index) in list.data" :key="index">
                        <view class="chat-box" :class="{'active':item.fromId==ownId}">
                            <view class="chat-item d-flex align-items-start" v-if="item.fromId==ownId">
                                <view class="flex-fill">
                                    <view class="fz-sm mb-2 text-right text-muted">
                                        <uni-dateformat :date="item.createTime"
                                            format="yyyy-MM-dd hh:mm"></uni-dateformat>
                                        <text class="ml-2">{{ownName}}</text>
                                    </view>
                                    <view class="d-flex justify-content-end">
                                        <view class="chat-content">
                                            <view v-if="item.type=='image'">
                                                <uv-image :src="$FILTER.imgUrlFilter(item.content)" mode="widthFix"
                                                    width="150px" height="auto"
                                                    @click="previewImage(item.content)"></uv-image>
                                            </view>
                                            <view class="rich-text" v-if="item.type=='text'">
                                                <uv-parse selectable
                                                    :content="$FILTER.htmlFilter(item.content)"></uv-parse>
                                            </view>
                                        </view>
                                    </view>
                                </view>
                                <view class="chat-avatar flex-shrink-0 pl-2">
                                    <uv-avatar :src="$FILTER.imgUrlFilter(ownAvatar)" size="48"></uv-avatar>
                                </view>
                            </view>
                            <view class="chat-item d-flex align-items-start" v-else>
                                <view class="chat-avatar flex-shrink-0 pr-2">
                                    <uv-avatar :src="$FILTER.imgUrlFilter(otherAvatar)" size="48"></uv-avatar>
                                </view>
                                <view class="flex-fill">
                                    <view class="fz-sm mb-2 text-left text-muted">
                                        <text class="mr-2">{{otherName}}</text>
                                        <uni-dateformat :date="item.createTime"
                                            format="yyyy-MM-dd hh:mm"></uni-dateformat>
                                    </view>
                                    <view class="d-flex justify-content-start">
                                        <view class="chat-content">
                                            <view v-if="item.type=='image'">
                                                <uv-image :src="$FILTER.imgUrlFilter(item.content)" mode="widthFix"
                                                    width="150px" height="auto"
                                                    @click="previewImage(item.content)"></uv-image>
                                            </view>
                                            <view class="rich-text" v-if="item.type=='text'">
                                                <uv-parse selectable
                                                    :content="$FILTER.htmlFilter(item.content)"></uv-parse>
                                            </view>
                                        </view>
                                    </view>
                                </view>
                            </view>
                        </view>
                    </uv-list-item>
                </uv-list>
            </view>
            <view v-else>
                <view class="box-body" v-if="list.loadStatus=='loading'">
                    <uv-loading-icon />
                </view>
                <uv-empty text="暂无数据" v-else />
            </view>
        </view>
        <uv-gap height="80"></uv-gap>
        <view class="fixed-bottom">
            <view class="box-body bg-white">
                <view class="d-flex align-items-end">
                    <view class="flex-fill">
                        <view class="input-box">
                            <view class="flex-fill input-transparent">
                                <uni-easyinput type="textarea" v-model="inputValue" placeholder="请输入内容" trim autoHeight
                                    :clearable="false" :focus="focus"
                                    @confirm="sendMsg(inputValue,'text')"></uni-easyinput>
                            </view>
                            <view class="flex-shrink-0 pt-1 pb-1" v-if="inputValue">
                                <uv-button type="primary" text="发送" @click="sendMsg(inputValue,'text')"></uv-button>
                            </view>
                        </view>
                    </view>
                    <view class="flex-shrink-0 pt-2 pb-2 pl-2">
                        <uv-icon
                            name="data:image/png;base64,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"
                            size="30px" @click="handleEmoji"></uv-icon>
                    </view>
                    <view class="flex-shrink-0 pt-2 pb-2 pl-2">
                        <uv-icon name="plus-circle" size="30px" @click="handleMore"></uv-icon>
                    </view>
                </view>
            </view>
            <EmojiDialog ref="emoji" @callback="emojiChange" />
            <MoreDialog ref="more" @callback="(e)=>{sendMsg(e.value,e.type)}" />
        </view>
        <!-- 底部锚点，用于一进入页面就定位到底部 -->
        <view class="bottomAnchor"></view>
    </view>
</template>

<script>
import EmojiDialog from './components/EmojiDialog.vue'
import MoreDialog from './components/MoreDialog.vue'

export default {
        components: {
            EmojiDialog,
            MoreDialog
        },
        data() {
            return {
                // 滚动条位置
                scrollTop: 0,
                // 列表
                list: {
                    // loadmore-加载前的状态，loading-加载中的状态，nomore-没有更多的状态
                    loadStatus: 'loadmore',
                    // 查询条件
                    params: {
                        // 当前页数
                        pageNumber: 1,
                        // 每页显示条数
                        pageSize: 20,
                        // 聊天室
                        chatRoomId: null
                    },
                    // 数据
                    data: []
                },
                // 输入框内容
                inputValue: '',
                // 是否获得焦点
                focus: false,
                // 自己
                ownId: null,
                ownAvatar: null,
                ownName: null,
                // 其他人
                otherId: null,
                otherAvatar: null,
                otherName: null
            }
        },
        onLoad(options) {
            if (options.chatRoomId) {
                this.list.params.chatRoomId = options.chatRoomId;
            }
            if (options.ownId) {
                this.ownId = options.ownId;
            }
            if (options.ownAvatar) {
                this.ownAvatar = options.ownAvatar;
            }
            if (options.ownName) {
                this.ownName = options.ownName;
            }
            if (options.otherId) {
                this.otherId = options.otherId;
            }
            if (options.otherAvatar) {
                this.otherAvatar = options.otherAvatar;
            }
            if (options.otherName) {
                this.otherName = options.otherName;
                uni.setNavigationBarTitle({
                    title: options.otherName
                })
            }
            // 查询列表数据
            this.getList(this.list.params);
        },
        onPullDownRefresh() {
            // 加载更多
            this.loadMore();
            // 停止下拉刷新动画
            setTimeout(() => {
                uni.stopPullDownRefresh();
            }, 1000);
        },
        methods: {
            // emoji表情
            handleEmoji() {
                this.focus = false;
                this.$refs.emoji.open();
            },
            // 选择表情回调
            emojiChange(e) {
                this.inputValue += e.value;
                this.focus = true;
            },
            // 更多操作
            handleMore() {
                this.$refs.more.open();
            },
            // 图片预览
            previewImage(imgUrl) {
                let imgArray = [];
                let img = this.$FILTER.imgUrlFilter(imgUrl);
                imgArray.push(img);
                uni.previewImage({
                    urls: imgArray
                })
            },
            // 发送消息
            sendMsg(val, type) {
                if (val) {
                    uni.showLoading({
                        title: '发送中...'
                    });
                    let data = {
                        chatRoomId: this.list.params.chatRoomId,
                        fromId: this.ownId,
                        toId: this.otherId,
                        // 消息类型，text为文本，image为图片
                        type: type,
                        // 消息内容
                        content: val,
                        // 发送时间
                        createTime: this.$TOOL.dateFormat(new Date())
                    };
                    // 模拟后台接口交互数据
                    setTimeout(() => {
                        // 赋值
                        this.list.data.push(data);
                        // 移除loading效果
                        uni.hideLoading()
                        // 清空输入框内容
                        this.inputValue = ''
                        // 定位到底部锚点
                        this.$nextTick(() => {
                            uni.pageScrollTo({
                                selector: '.bottomAnchor'
                            });
                        })
                    }, 1000)
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: '发送内容不能为空'
                    });
                }
            },
            // 查询列表数据
            async getList(params) {
                this.list.loadStatus = 'loading';
                // 后台接口交互数据
                // let {
                //     code,
                //     data
                // } = await this.$API.log.page.get(params);
                // let totalPage = data.totalPage;
                // let rows = data.records;
                let totalPage = 2;
                let rows = [{
                        chatRoomId: 1,
                        fromId: 201,
                        toId: 101,
                        // 消息类型，text为文本，image为图片
                        type: 'text',
                        // 消息内容
                        content: '请问一下这个岗位还在招人吗？',
                        // 发送时间
                        createTime: '2024-12-13 12:32'
                    },
                    {
                        chatRoomId: 1,
                        fromId: 101,
                        toId: 201,
                        // 消息类型，text为文本，image为图片
                        type: 'text',
                        // 消息内容
                        content: '你是想应聘该岗位吗？',
                        // 发送时间
                        createTime: '2024-12-13 13:32'
                    },
                    {
                        chatRoomId: 1,
                        fromId: 101,
                        toId: 201,
                        // 消息类型，text为文本，image为图片
                        type: 'image',
                        // 消息内容
                        content: 'https://img1.baidu.com/it/u=2575189188,1905374098&fm=253&fmt=auto&app=138&f=JPEG?w=634&h=500',
                        // 发送时间
                        createTime: '2024-12-13 14:32'
                    }
                ];
                // 赋值
                this.list.data.unshift(...rows);
                // 判断是否没有更多了
                this.list.loadStatus = this.list.params.pageNumber < totalPage ? 'loadmore' : 'nomore';
                // 定位到底部锚点
                if (this.list.params.pageNumber == 1) {
                    this.$nextTick(() => {
                        uni.pageScrollTo({
                            selector: '.bottomAnchor'
                        });
                    })
                }
            },
            // 加载更多
            loadMore() {
                if (this.list.loadStatus == 'loadmore') {
                    this.list.params.pageNumber += 1;
                    // 查询列表数据
                    this.getList(this.list.params);
                }
            }
        }
    }
</script>

<style scoped lang="scss">
    :deep() {
        .input-box {
            display: flex;
            align-items: end;
            background-color: $gray-200;
            border-radius: $border-radius-lg;
            padding: 0 10px;
            min-height: 50px;

            .uni-easyinput__content-textarea {
                min-height: 30px;
            }
        }
    }

    .chat-room {
        .chat-box {
            display: flex;
            justify-content: flex-start;

            .chat-item {
                padding: 5px 0;

                .chat-content {
                    padding: 10px 10px;
                    background-color: $white;
                    border-top-right-radius: 10px;
                    border-top-left-radius: 0;
                    border-bottom-right-radius: 10px;
                    border-bottom-left-radius: 10px;
                }
            }

            &.active {
                justify-content: flex-end;

                .chat-item {
                    .chat-content {
                        background-color: $primary;
                        color: $white;
                        border-top-right-radius: 0;
                        border-top-left-radius: 10px;
                    }
                }
            }
        }
    }
</style>