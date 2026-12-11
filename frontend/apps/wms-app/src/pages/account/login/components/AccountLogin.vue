<template>
    <view class="form-vertical form-circle form-center">
        <uv-form ref="form" :model="form" :rules="rules" errorType="toast" labelPosition="top" labelWidth="100%">
            <uv-form-item prop="username">
                <uni-easyinput v-model="form.username" placeholder="请输入账号"></uni-easyinput>
            </uv-form-item>
            <uv-form-item prop="password">
                <uni-easyinput type="password" v-model="form.password" placeholder="请输入密码"></uni-easyinput>
            </uv-form-item>
            <uv-form-item>
                <view class="flex-fill">
                    <button class="login-btn" :class="{ 'loading': loading }" :disabled="loading" @click="handleLogin">
                        <text v-if="!loading">登录</text>
                        <text v-else>登录中...</text>
                    </button>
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
            form: {
                username: 'admin',
                password: '123456'
            },
            rules: {
                username: [{
                    required: true,
                    message: '请输入账号'
                }],
                password: [{
                    required: true,
                    message: '请输入密码'
                }]
            }
        }
    },
    mounted() {
        // #ifdef MP-WEIXIN
        this.$refs['form'].setRules(this.rules)
        // #endif
    },
    methods: {
        handleLogin() {
            this.$refs['form'].validate().then(async () => {
                this.loading = true;
                try {
                    let res = await this.$API.login.token.post({
                        loginType: "USERNAME_PASSWORD",
                        username: this.form.username,
                        password: this.$TOOL.crypto.AES.encrypt(this.form.password)
                    });
                    this.loading = false;
                    if (res.code === 200) {
                        this.$emit('success', res.data);
                    } else {
                        uni.showToast({
                            icon: 'none',
                            title: res.msg || '登录失败'
                        });
                    }
                } catch (error) {
                    this.loading = false;
                    console.log(error)
                }
            }).catch((error) => {
                console.log(error)
            })
        }
    }
}
</script>

<style scoped lang="scss">
.login-btn {
    width: 100%;
    height: 44px;
    border: none;
    border-radius: 22px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #ffffff;
    font-size: 16px;
    font-weight: 500;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
    
    &:active {
        transform: scale(0.98);
        box-shadow: 0 2px 10px rgba(102, 126, 234, 0.3);
    }
    
    &.loading {
        opacity: 0.7;
        cursor: not-allowed;
    }
    
    &[disabled] {
        opacity: 0.7;
        cursor: not-allowed;
    }
}
</style>
