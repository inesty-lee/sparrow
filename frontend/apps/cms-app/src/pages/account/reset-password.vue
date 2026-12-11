<template>
    <view class="column-layout">
        <view class="scroll-box">
            <uv-alert title="温馨提示" description="为了您的账户安全，请定期更换登录密码" closable />
            <view class="box-body bg-white form-vertical">
                <uv-form ref="form" :model="form" :rules="rules" errorType="toast" labelPosition="top"
                    labelWidth="100%">
                    <uv-form-item label="原登录密码" prop="oldPassword" borderBottom>
                        <uni-easyinput v-model="form.oldPassword" type="password" placeholder="请输入原密码"></uni-easyinput>
                    </uv-form-item>
                    <uv-form-item label="新密码" prop="newPassword" borderBottom>
                        <uni-easyinput v-model="form.newPassword" type="password" placeholder="请输入新密码"></uni-easyinput>
                    </uv-form-item>
                    <uv-form-item label="确认新密码" prop="confirmPwd" borderBottom>
                        <uni-easyinput v-model="form.confirmPassword" type="password" placeholder="请再次输入新密码"></uni-easyinput>
                    </uv-form-item>
                </uv-form>
            </view>
        </view>
        <view class="fixed-box">
            <view class="box-body">
                <uv-button type="primary" text="确定" :loading="loading" @click="handleSubmit"></uv-button>
            </view>
        </view>
    </view>
</template>

<script>
    export default {
        data() {
            return {
                loading: false,
                // 验证规则
                rules: {
                  oldPassword: {
                        required: true,
                        message: '请输入原登录密码'
                    },
                  newPassword: {
                        required: true,
                        message: '请输入新密码'
                    },
	                confirmPassword: {
                        validator: (rule, value, callback) => {
                            if (this.form.newPassword !== value) {
                                callback(new Error('两次输入的密码不一致'))
                            } else {
                                callback()
                            }
                        }
                    }
                },
                // 表单数据
                form: {
                    // 原登录密码
                  oldPassword: '',
                    // 新密码
                  newPassword: '',
                    // 确认新密码
	                confirmPassword: ''
                }
            }
        },
        onLoad(options) {

        },
        mounted() {
            // #ifdef MP-WEIXIN
            this.$refs['form'].setRules(this.rules)
            // #endif
        },
        methods: {
            // 确定按钮
            handleSubmit() {
                this.$refs['form'].validate().then(async () => {
                    // 通过验证后要做的事情写在这里
                    this.loading = true;
	                let data = this.form;
	                let res = await this.$API.account.info.modifyPassword.post(data);
	                this.loading = false;
	                if (!res.code) {
		                uni.showToast({
			                icon: 'none',
			                title: '操作成功'
		                });
	                }else{
		                uni.showToast({
			                icon: 'none',
			                title: res.msg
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