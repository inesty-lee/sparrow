<template>
  <view class="column-layout">
    <view class="scroll-box">
      <uv-alert title="温馨提示" description="为了您的账户安全以及方便接收平台短信，请绑定您的手机" closable/>
      <view class="box-body bg-white form-vertical">
        <uv-form ref="form" :model="form" :rules="rules" errorType="toast" labelPosition="top" labelWidth="100%">
          <uv-form-item>
            <view class="flex-fill text-center">
              <text>已绑定手机：</text>
              <text class="text-danger">{{ form.phoneVerify === 1 ? form.oldLoginPhone : '未绑定' }}</text>
            </view>
          </uv-form-item>
          <uv-form-item label="新手机号码" prop="loginPhone" borderBottom>
            <uni-easyinput v-model="form.loginPhone" placeholder="请输入新手机号"></uni-easyinput>
          </uv-form-item>
          <uv-form-item label="图片验证码" prop="code" borderBottom>
            <uni-easyinput v-model="form.code" placeholder="请输入图片验证码"></uni-easyinput>
            <view class="pl-3">
              <uv-image width="100px" height="35px" :src="captchaImage" @click="getCaptchaImage"></uv-image>
            </view>
          </uv-form-item>
          <uv-form-item label="短信验证码" prop="verifyCode" borderBottom>
            <uni-easyinput v-model="form.verifyCode" placeholder="请输入短信验证码"></uni-easyinput>
            <view class="pl-3">
              <uv-code ref="code" @change="codeChange" :seconds="seconds"></uv-code>
              <uv-button type="success" size="small" :text="tips" @click="getCode"></uv-button>
            </view>
          </uv-form-item>
        </uv-form>
      </view>
    </view>
    <view class="fixed-box">
      <view class="box-body">
        <uv-button type="primary" text="绑定" :loading="loading" @click="handleSubmit"></uv-button>
      </view>
    </view>
  </view>
</template>

<script>
import UvImage from "../../uni_modules/uv-image/components/uv-image/uv-image";

export default {
  components: {UvImage},
  data() {
    return {
      loading: false,
      captchaImage: '',
      // 已绑定数据
      binded: {
        telephone: ''
      },
      // 验证码倒计时
      tips: '',
      seconds: 60,
      // 验证规则
      rules: {
        password: [{
          required: true,
          message: '请输入登录密码'
        }],
        telephone: [{
          required: true,
          message: '请输入新手机号码'
        }],
        phoneCode: [{
          required: true,
          message: '请输入短信验证码'
        }]
      },
      // 表单数据
      form: {
        // 登录密码
        password: '',
        // 新手机号码
        loginPhone: '',
        // 短信验证码
        verifyCode: '',
        code: '',
      }
    }
  },
  onLoad(options) {
    // 获取已绑定数据
    this.getBinded();
    this.getCaptchaImage()
  },
  mounted() {
    // #ifdef MP-WEIXIN
    this.$refs['form'].setRules(this.rules)
    // #endif
  },
  methods: {
    // 获取已绑定数据
    async getBinded() {
      this.loading = true;
      let res = await this.$API.account.info.get();
      if (res.data) {
        this.loading = false;
        this.form.phoneVerify = res.data.phoneVerify
        if (this.form.phoneVerify === 1) {
          this.form.oldLoginPhone = res.data.phone
        } else {
          this.form.loginPhone = res.data.phone
        }
      }
    },
    // 获取验证码
    async getCode() {
      if (uni.$uv.test.mobile(this.form.loginPhone)) {
        if (!this.form.code) {
          uni.showToast({
            icon: 'none',
            title: '请输入图片验证码'
          });
          return;
        }
        let data = {phonenumber: this.form.loginPhone, uuid: this.form.uuid, code: this.form.code}
        let res = await this.$API.common.sendMobileCode.post(data);
        if (!res.code) {
          this.$refs.code.start();
          uni.showToast({
            icon: 'none',
            title: '发送成功'
          });
        } else {
          uni.showToast({
            icon: 'none',
            title: res.msg
          });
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
    // 绑定按钮
    handleSubmit() {
      this.$refs['form'].validate().then(async () => {
        // 通过验证后要做的事情写在这里
        this.loading = true;
        let data = this.form;
        let res = await this.$API.account.phoneVerify.post(data);
        this.loading = false;
        if (!res.code) {
          await this.getBinded();
          uni.showToast({
            icon: 'none',
            title: '操作成功'
          });
        } else {
          uni.showToast({
            icon: 'none',
            title: res.msg
          });
        }
      }).catch((error) => {
        console.log(error)
      })
    },
    async getCaptchaImage() {
      let res = await this.$API.common.captchaImage.get();
      if (res.data) {
        this.captchaImage = "data:image/gif;base64," + res.data.img
        this.form.uuid = res.data.uuid
      }
    },
  }
}
</script>

<style scoped lang="scss">

</style>