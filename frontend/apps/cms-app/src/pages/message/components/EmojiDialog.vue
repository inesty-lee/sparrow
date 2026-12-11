<template>
    <view v-if="show">
        <view class="mask-box" @click="close"></view>
        <view class="position-relative box-body bg-white uv-border-top">
            <view class="emoji-box">
                <uv-row gutter="15">
                    <uv-col span="2" v-for="(item,index) in emojiData" :key="index">
                        <view class="text-center pt-1 pb-1" @click="chooseEmoji(item)">
                            <text class="fz-xlg">{{item}}</text>
                        </view>
                    </uv-col>
                </uv-row>
            </view>
        </view>
    </view>
</template>

<script>
import emoji from './emoji.js'

export default {
        props: {

        },
        data() {
            return {
                show: false,
                emojiData: []
            }
        },
        created() {
            this.emojiData = emoji;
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
            // 选择表情
            chooseEmoji(item) {
                // 触发父级的回调
                this.$emit('callback', {
                    value: item,
                    type: 'emoji'
                });
                // 关闭弹窗
                this.close();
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

    .emoji-box {
        height: 200px;
        overflow-y: scroll;
    }
</style>