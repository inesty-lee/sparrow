<template>
    <view class="form-vertical form-circle form-center">
        <uv-form ref="form" :model="form" :rules="rules" errorType="toast" labelPosition="top" labelWidth="100%">
            <uv-form-item prop="telephone">
                <uni-easyinput v-model="form.telephone" placeholder="请输入手机号码"></uni-easyinput>
            </uv-form-item>
            <uv-form-item prop="phoneCode">
                <uni-easyinput v-model="form.phoneCode" placeholder="短信验证码"></uni-easyinput>
                <view class="pl-3">
                    <uv-code ref="code" @change="codeChange" :seconds="seconds"></uv-code>
                    <uv-button type="success" size="large" :text="tips" @click="getCode"></uv-button>
                </view>
            </uv-form-item>
            <uv-form-item>
                <view class="flex-fill">
                    <uv-button type="primary" text="登录" size="large" :loading="loading"
                        @click="handleLogin"></uv-button>
                </view>
            </uv-form-item>
            <uv-form-item>
                <view class="flex-fill">
                    <view class="text-primary">
                        <uv-text text="创建新账号" color="#fff"></uv-text>
                    </view>
                </view>
            </uv-form-item>
        </uv-form>
    </view>
</template>

<script>
    export default {
        data() {
            return {
                loading: false,
                // 验证码倒计时
                tips: '',
                seconds: 60,
                // 表单数据
                form: {
                    // 手机号码
                    telephone: '',
                    // 短信验证码
                    phoneCode: ''
                },
                // 验证规则
                rules: {
                    telephone: [{
                        required: true,
                        message: '请输入手机号码'
                    }],
                    phoneCode: [{
                        required: true,
                        message: '请输入短信验证码'
                    }]
                }
            }
        },
        created() {

        },
        mounted() {
            // #ifdef MP-WEIXIN
            this.$refs['form'].setRules(this.rules)
            // #endif
        },
        methods: {
            // 获取验证码
            getCode() {
                if (uni.$uv.test.mobile(this.form.telephone)) {
                    if (this.$refs.code.canGetCode) {
                        uni.showLoading({
                            title: '正在获取验证码'
                        })
                        setTimeout(() => {
                            uni.hideLoading();
                            // 通知验证码组件内部开始倒计时
                            this.$refs.code.start();
                        }, 1000);
                    }
                } else {
                    uni.showToast({
                        icon: 'none',
                        title: '请输入正确的手机号码'
                    });
                }
            },
            codeChange(text) {
                this.tips = text;
            },
            // 登录
            handleLogin() {
                this.$refs['form'].validate().then(async () => {
                    // 通过验证后要做的事情写在这里
                    this.loading = true;
                    let user = await this.$API.login.token.post({
                        telephone: this.form.telephone,
                        phoneCode: this.form.phoneCode
                    });
                    // 移除loading效果
                    this.loading = false;
                    if (user.code === 200) {
                        // 触发父级的回调
                        this.$emit('success', user.data);
                    } else {
                        uni.showToast({
                            icon: 'none',
                            title: user.msg
                        });
                    }
                }).catch((error) => {
                    console.log(error)
                })
            }
        }
    }
</script>

<style scoped lang="scss">

</style>