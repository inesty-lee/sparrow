<template>
    <view class="custom-popup">
        <view class="input-disabled" @click="open">
            <slot>
                <uni-easyinput v-model="inputValue" :placeholder="placeholder" :suffixIcon="suffixIcon" readonly />
            </slot>
        </view>
        <uv-popup mode="right" ref="popup" :customStyle="{'width':width+'px'}" :closeOnClickOverlay="false" closeable>
            <view class="column-layout bg-light">
                <view class="fixed-box">
                    <view class="box-body">
                        <view class="normal-title m-0">
                            <view class="title-main">选择地区</view>
                            <view class="title-sub" v-if="maxChecked > 1">（最多可选{{maxChecked}}项）</view>
                        </view>
                    </view>
                </view>
                <view class="scroll-box">
                    <view class="picker-row">
                        <view class="picker-row-item">
                            <view class="picker-list">
                                <view class="picker-list-item text-muted">省份</view>
                                <view class="picker-list-item" :id="'first'+item.id"
                                    :class="{'active':item.id==firstSelected}" v-for="(item,index) in firstArray"
                                    :key="index" @click="handlePicker(item,'first')">
                                    {{item.name}}
                                </view>
                            </view>
                        </view>
                        <view class="picker-row-item">
                            <view class="picker-list">
                                <view class="picker-list-item text-muted">城市</view>
                                <view class="picker-list-item" :id="'second'+item.id"
                                    :class="{'active':item.id==secondSelected}" v-for="(item,index) in secondArray"
                                    :key="index" @click="handlePicker(item,'second')">{{item.name}}
                                </view>
                            </view>
                        </view>
                        <view class="picker-row-item">
                            <view class="picker-list">
                                <view class="picker-list-item text-muted">区县</view>
                                <view class="picker-list-item" :id="'third'+item.id"
                                    :class="{'active':item.id==thirdSelected}" v-for="(item,index) in thirdArray"
                                    :key="index" @click="handlePicker(item,'third')">{{item.name}}
                                </view>
                            </view>
                        </view>
                    </view>
                </view>
                <view class="fixed-box rounded-top-lg shadow">
                    <view class="box-body">
                        <view style="height: 80px;">
                            <view>当前选择：</view>
                            <view class="d-flex align-items-center" style="overflow-x: scroll;">
                                <view class="flex-shrink-0 pt-2 pr-2" v-for="(item,index) in labels" :key="item">
                                    <uv-tags type="success" :text="item" icon="close-circle" plain plainFill
                                        @click="tagClose(index)" />
                                </view>
                            </view>
                        </view>
                        <view class="d-flex align-items-center">
                            <view class="gap-x flex-fill">
                                <uv-button @click="handleUnlimited" v-if="unlimited">不限</uv-button>
                                <uv-button @click="close" v-else>取消</uv-button>
                            </view>
                            <view class="gap-x flex-fill">
                                <uv-button type="primary" @click="handleSubmit">确定</uv-button>
                            </view>
                        </view>
                    </view>
                </view>
            </view>
        </uv-popup>
    </view>
</template>

<script>
import region from './data/region.js'

export default {
        name: 'RegionPicker',
        props: {
            placeholder: {
                type: String,
                default: '请选择地区'
            },
            // 右侧图标
            suffixIcon: {
                type: String,
                default: ''
            },
            // 父级的v-model值
            modelValue: {
                type: Array,
                default () {
                    return []
                }
            },
            // 数据源
            dataSource: {
                type: Object,
                default () {
                    return null
                }
            },
            // 设置当前显示
            currentDisplay: {
                type: Array,
                default () {
                    return [20, 407]
                }
            },
            // 最大可选数量，范围1~5
            maxChecked: {
                type: Number,
                default: 1
            },
            // 是否有不限按钮
            unlimited: {
                type: Boolean,
                default: false
            },
            unlimitedText: {
                type: String,
                default: '不限'
            }
        },
        data() {
            return {
                width: 0,
                inputValue: '',
                // 数据源
                options: {
                    0: []
                },
                firstArray: [],
                secondArray: [],
                thirdArray: [],
                // 预选值
                firstSelected: '',
                secondSelected: '',
                thirdSelected: '',
                // 已选id数组
                selected: [],
                // 已选name数组
                labels: []
            }
        },
        watch: {
            // 监听父级的v-model值
            modelValue: {
                handler(val) {
                    let selected = [];
                    let labels = [];
                    let inputValue = '';
                    if (val && val.length > 0) {
                        if (this.maxChecked > 1) {
                            val.forEach((item, index) => {
                                labels.push(this.getName(item))
                            })
                        } else {
                            labels.push(this.getName(val))
                        }
                        selected = this.$TOOL.objCopy(val)
                        inputValue = labels.join(',')
                    } else {
                        inputValue = this.unlimited ? this.unlimitedText : ''
                    }
                    this.selected = selected
                    this.labels = labels
                    this.inputValue = inputValue
                },
                immediate: true
            }
        },
        mounted() {
            let systemInfo = uni.getSystemInfoSync();
            this.width = systemInfo.windowWidth;
            this.options = this.dataSource ? this.dataSource : region;
            this.init(this.currentDisplay);
        },
        methods: {
            open() {
                // 打开弹窗
                this.$refs.popup.open();
            },
            close() {
                // 关闭弹窗
                this.$refs.popup.close();
            },
            // 初始化
            init(display) {
                this.firstArray = this.options[0];
                if (display.length == 0) {
                    let firstId = this.options[0][0].id;
                    display.push(firstId)
                    display.push(this.options[firstId][0].id)
                }
                display.forEach((item, index) => {
                    let all = [{
                        name: '全部区域',
                        id: item
                    }]
                    switch (index) {
                        case 0:
                            this.firstSelected = item;
                            this.secondArray = this.options[item]
                            break
                        case 1:
                            this.secondSelected = item;
                            this.thirdArray = all.concat(this.options[item] ? this.options[item] : [])
                            break
                    }
                })
            },
            // 获取数据name值
            getName(selected) {
                let options = this.dataSource ? this.dataSource : region;
                let labels = [];
                selected.forEach((item, index) => {
                    let keyName = index > 0 ? selected[index - 1] : 0;
                    options[keyName].forEach((item2) => {
                        if (item2.id == item) {
                            labels.push(item2.name)
                        }
                    })
                })
                return labels.join('-')
            },
            // 选择
            handlePicker(item, type) {
                if (type == 'first') {
                    let firstId = item.id;
                    if (!this.options[firstId]) {
                        return false
                    }
                    let secondId = this.options[firstId][0].id;
                    let all = [{
                        name: '全部区域',
                        id: secondId
                    }]
                    this.secondArray = this.options[firstId]
                    this.thirdArray = all.concat(this.options[secondId] ? this.options[secondId] : [])
                    this.firstSelected = firstId;
                    this.secondSelected = secondId;
                    this.thirdSelected = ''
                } else if (type == 'second') {
                    let secondId = item.id;
                    let all = [{
                        name: '全部区域',
                        id: secondId
                    }]
                    this.thirdArray = all.concat(this.options[secondId] ? this.options[secondId] : [])
                    this.secondSelected = secondId;
                    this.thirdSelected = ''
                } else if (type == 'third') {
                    let selected = [];
                    let labels = [];
                    let thirdId = item.id;
                    this.thirdSelected = thirdId
                    selected.push(this.firstSelected)
                    selected.push(this.secondSelected)
                    if (item.name != '全部区域') {
                        selected.push(this.thirdSelected)
                    }
                    labels.push(this.getName(selected))
                    if (this.maxChecked > 1) {
                        if (this.labels.includes(labels[0])) {
                            return false
                        } else {
                            this.selected.push(selected);
                            this.labels.push(labels[0]);
                        }
                    } else {
                        this.selected = selected;
                        this.labels = labels;
                        this.handleSubmit();
                    }
                }
            },
            // 删除已选
            tagClose(index) {
                if (this.maxChecked > 1) {
                    this.selected.splice(index, 1)
                    this.labels.splice(index, 1)
                } else {
                    this.selected = []
                    this.labels = []
                }
            },
            // 不限按钮
            handleUnlimited() {
                this.selected = []
                this.labels = []
                this.handleSubmit()
            },
            // 确定按钮
            handleSubmit() {
                if (this.labels.length > this.maxChecked) {
                    uni.showToast({
                        icon: 'none',
                        title: '最多可选' + this.maxChecked + '项'
                    });
                } else {
                    this.$emit("update:modelValue", this.selected)
                    this.$emit("change", {
                        selected: this.selected,
                        labels: this.labels
                    })
                    // 关闭弹窗
                    this.close()
                }
            }
        }
    }
</script>

<style lang="scss" scoped>
    .picker-row {
        display: flex;
        flex-direction: row;
        height: 100%;
    }

    .picker-row-item {
        width: 33.33%;
        flex: 1 1 auto;
        min-width: 0;
        min-height: 0;
        height: 100%;
        box-shadow: 1px 0 0 rgba(255, 255, 255, 1);
    }

    .picker-list {
        height: 100%;
        overflow-y: scroll;
    }

    .picker-list-item {
        padding-left: 15px;
        padding-top: 8px;
        padding-bottom: 8px;
        cursor: pointer;

        &.active {
            background-color: $primary;
            color: #fff;
        }
    }
</style>