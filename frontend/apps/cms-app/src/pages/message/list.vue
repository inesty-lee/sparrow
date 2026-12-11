<template>
    <view>
        <view class="fixed-top" style="z-index:10;">
            <view class="box-body-sm bg-white">
                <uv-search v-model="list.params.searchName" placeholder="搜索联系人" :animation="true" @custom="search"
                    @search="search" @clear="search"></uv-search>
            </view>
        </view>
        <uv-gap height="54" />
        <view class="custom-list" v-if="list.data && list.data.length>0">
            <uv-list>
                <uv-list-item v-for="(item,index) in list.data" :key="index">
                    <view>
                        <MessageCard :item="item" />
                    </view>
                </uv-list-item>
            </uv-list>
            <uv-load-more :status="list.loadStatus" line @loadmore="loadMore" />
        </view>
        <view v-else>
            <view class="box-body" v-if="list.loadStatus=='loading'">
                <uv-loading-icon />
            </view>
            <uv-empty text="暂无数据" v-else />
        </view>
        <!-- 返回顶部 -->
        <view class="custom-back-top">
            <uv-back-top :scroll-top="scrollTop" />
        </view>
        <!-- 底部导航栏 -->
        <tabbar ref="tabbar" />
    </view>
</template>

<script>
import MessageCard from './components/MessageCard'

export default {
        components: {
            MessageCard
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
                        // 搜索关键词
                        searchName: ''
                    },
                    // 数据
                    data: []
                }
            }
        },
        onLoad(options) {
            // 搜索
            this.search();
        },
        onShow() {
            this.$nextTick(() => {
                // 初始化底部导航栏
                this.$refs.tabbar.init();
            })
        },
        onPullDownRefresh() {
            // 搜索
            this.search();
            // 停止下拉刷新动画
            setTimeout(() => {
                uni.stopPullDownRefresh();
            }, 1000);
        },
        onReachBottom() {
            // 加载更多
            this.loadMore();
        },
        onPageScroll(e) {
            this.scrollTop = e.scrollTop;
        },
        methods: {
            // 搜索
            search() {
                // 重置为空列表
                this.list.params.pageNumber = 1;
                this.list.data = [];
                // 查询列表数据
                this.getList(this.list.params);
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
                    // 发送人
                    fromId: 101,
                    fromAvatar: 'https://img1.baidu.com/it/u=2575189188,1905374098&fm=253&fmt=auto&app=138&f=JPEG?w=634&h=500',
                    fromName: '广西小蜜蜂科技有限公司',
                    // 接收人
                    toId: 201,
                    toAvatar: '',
                    toName: '张三',
                    // 是否有未读消息
                    unreadFlag: 1,
                    // 最后一条消息
                    lastMessage: {
                        // 消息类型，text为文本，image为图片
                        type: 'text',
                        // 消息内容
                        content: '请问一下这个岗位还在招人吗？',
                        // 发送时间
                        createTime: '2024-12-15 12:32'
                    }
                }, {
                    chatRoomId: 2,
                    // 发送人
                    fromId: 101,
                    fromAvatar: 'https://img1.baidu.com/it/u=2575189188,1905374098&fm=253&fmt=auto&app=138&f=JPEG?w=634&h=500',
                    fromName: '广西超级大蜜蜂科技有限公司',
                    // 接收人
                    toId: 201,
                    toAvatar: '',
                    toName: '李四',
                    // 是否有未读消息
                    unreadFlag: 0,
                    // 最后一条消息
                    lastMessage: {
                        // 消息类型，text为文本，image为图片
                        type: 'image',
                        // 消息内容
                        content: 'https://img1.baidu.com/it/u=2575189188,1905374098&fm=253&fmt=auto&app=138&f=JPEG?w=634&h=500',
                        // 发送时间
                        createTime: '2024-11-15 16:32'
                    }
                }];
                // 赋值
                this.list.data.push(...rows);
                // 判断是否没有更多了
                this.list.loadStatus = this.list.params.pageNumber < totalPage ? 'loadmore' : 'nomore';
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

</style>