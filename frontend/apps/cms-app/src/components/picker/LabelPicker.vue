<template>
    <view class="custom-popup">
        <view class="input-disabled" @click="open">
            <slot>
                <uni-easyinput v-model="inputValue" :placeholder="placeholder" :suffixIcon="suffixIcon" disabled />
            </slot>
        </view>
        <uv-popup mode="right" ref="popup" :customStyle="{'width':width+'px'}" :closeOnClickOverlay="false" closeable>
            <view class="column-layout">
                <view class="fixed-box">
                    <view class="box-body">
                        <view class="normal-title m-0">
                            <view class="title-main">选择标签</view>
                            <view class="title-sub" v-if="maxChecked > 1">（最多可选{{maxChecked}}项）</view>
                        </view>
                    </view>
                </view>
                <view class="scroll-box">
                    <view class="box-body">
                        <uni-data-checkbox v-model="selected" mode="tag" multiple :selectedColor="$COLOR.primary"
                            :max="maxChecked" :localdata="options" :map="{text:'text',value:'value'}"
                            @change="handlePicker"></uni-data-checkbox>
                    </view>
                </view>
                <view class="fixed-box">
                    <view class="box-body">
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
    export default {
        name: 'LabelPicker',
        props: {
            placeholder: {
                type: String,
                default: '请选择标签'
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
            // 本地数据
            localdata: {
                type: Array,
                default () {
                    return []
                }
            },
            // 最大可选数量，范围1~8
            maxChecked: {
                type: Number,
                default: 8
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
                options: [],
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
                    this.update(val)
                },
                immediate: true
            },
            // 监听本地数据
            localdata: {
                handler(val) {
                    if (Array.isArray(val)) {
                        this.options = val
                        this.update(this.modelValue)
                    }
                },
                once: true
            }
        },
        mounted() {
            let systemInfo = uni.getSystemInfoSync();
            this.width = systemInfo.windowWidth;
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
            // 更新数据
            update(val) {
                let selected = [];
                let labels = [];
                let inputValue = '';
                if (val && val.length > 0) {
                    labels = this.getName(val)
                    selected = this.$TOOL.objCopy(val)
                    inputValue = labels.join(',')
                } else {
                    inputValue = this.unlimited ? this.unlimitedText : ''
                }
                this.selected = selected
                this.labels = labels
                this.inputValue = inputValue
            },
            // 获取数据name值
            getName(selected) {
                let labels = [];
                selected.forEach(item => {
                    this.options.forEach(item2 => {
                        if (item2.value == item) {
                            labels.push(item2.text)
                        }
                    })
                })
                return labels
            },
            // 选择
            handlePicker(e) {
                this.selected = e.detail.value;
                this.labels = this.getName(e.detail.value)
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

</style>