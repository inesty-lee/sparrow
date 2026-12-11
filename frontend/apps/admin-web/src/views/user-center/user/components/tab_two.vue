<template>
	<el-form :model="form" :rules="rules" ref="form" label-width="180px">
		<el-form-item label="">
			<el-alert title="您已完成手机验证" v-if="form.phoneVerify===1" type="success" show-icon
					  style="width: 500px"/>
			<el-alert title="您尚未完成手机验证" v-else type="warning" show-icon style="width: 500px"/>
		</el-form-item>
		<el-form-item label="登录手机" prop="loginPhone" v-if="form.phoneVerify!==1">
			<el-input v-model="form.loginPhone" placeholder="请输入手机号码" clearable style="width: 500px"></el-input>
		</el-form-item>
		<el-form-item label="登录手机" prop="oldLoginPhone" v-if="form.phoneVerify===1">
			<el-input v-model="form.oldLoginPhone" disabled placeholder="请输入手机号码" clearable
					  style="width: 500px"></el-input>
		</el-form-item>
		<!--分已验证和未验证两种情况-->
		<el-form-item label="新手机" prop="loginPhone" v-if="form.phoneVerify===1">
			<el-input v-model="form.loginPhone" placeholder="请输入手机号码" clearable style="width: 500px"></el-input>
		</el-form-item>
		<el-form-item label="输入图片验证码" prop="code">
			<div class="flex">
				<div class="flex-item">
					<el-input v-model="form.code" placeholder="请输入图片验证码" clearable></el-input>
				</div>
				<div class="button mg-l-30">
					<el-image class="image" style="width: 50%;" title="看不清点击刷新" :src="captchaImage"
							  @click="getCaptchaImage"></el-image>
				</div>
			</div>
		</el-form-item>
		<el-form-item label="输入手机验证码" prop="verifyCode">
			<div class="flex">
				<div class="flex-item">
					<el-input v-model="form.verifyCode" placeholder="请输入手机验证码" clearable></el-input>
				</div>
				<div class="button mg-l-30">
					<el-button type="primary" @click="sendMobileCode" :disabled="phoneCodeBtnState">{{
							phoneCodeBtn
						}}
					</el-button>
				</div>
			</div>

		</el-form-item>
	</el-form>
	<div class="tips fc-9">
		<!--		<div>* 验证您的手机后方便为您找回密码、及时接收HR和平台的来电</div>-->
		<!--		<div>* 如您一直无法收到验证码，请拨打本地测试学院就业网免费服务线热0773-3812345</div>-->
	</div>
	<div class="btns">
		<el-button>取 消</el-button>
		<el-button type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
	</div>
</template>
<script>
export default {
	data() {
		return {
			phoneCodeBtnState: false,
			COUNT_MINUTES: 120,
			phoneCodeBtn: "获取手机验证码",
			isSaving: false,
			captchaImage: "",
			form: {
				uuid: '',
				loginPhone: '',
				phoneVerify: '',
				newPhone: '',
				verifyCode: '',
				code: '',
				state: 0
			},
			rules: {
				loginPhone: [{required: true, message: '请输入手机号码'}],
				verifyCode: [{required: true, message: '请输入手机验证码'}],
				code: [{required: true, message: '请输入图片验证码'}],
			}
		}
	},
	mounted() {
		this.getInfo()
		this.getCaptchaImage()
	},
	methods: {
		submit() {
			this.$refs.form.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					let data = this.form;
					let res = await this.$API.system.common.account.phoneVerify.post(data);
					this.isSaving = false;
					if (!res.code) {
						await this.getInfo();
						this.$message.success("操作成功")
					} else {
						await this.$alert(res.msg, "提示", {
							type: 'error'
						})
					}
				}
			}).catch((e) => {
				console.log(e)
			})
		},
		setData(data) {
			Object.assign(this.form, data)
		},
		async getCaptchaImage() {
			let res = await this.$API.system.common.captchaImage.get();
			if (res.data) {
				this.captchaImage = "data:image/gif;base64," + res.data.img
				this.form.uuid = res.data.uuid
			}
		},
		async sendMobileCode() {
			if (!this.form.loginPhone) {
				this.$alert("请输入手机号码", "提示", {
					type: "error",
					showClose: false,
					center: true
				})
				return;
			}
			if (!this.form.code) {
				this.$alert("请输入图片验证码", "提示", {
					type: "error",
					showClose: false,
					center: true
				})
				return;
			}
			let data = {phonenumber: this.form.loginPhone, uuid: this.form.uuid, code: this.form.code}
			this.phoneCodeBtnState = true;
			let res = await this.$API.system.common.sendMobileCode.post(data);
			let that = this;
			if (!res.code) {
				let phoneCountMinute = this.COUNT_MINUTES;
				let phoneIntervalIdVar = setInterval(function () {
					if (phoneCountMinute <= 0) {
						that.phoneCodeBtnState = false
						that.phoneCodeBtn = "获取手机验证码";
						clearInterval(phoneIntervalIdVar);
					} else {
						phoneCountMinute--;
						that.phoneCodeBtn = phoneCountMinute + "秒后重新获取";
					}
				}, 1000);
			} else {
				this.phoneCodeBtnState = false;
				this.$alert(res.msg, "提示", {
					type: "error",
					showClose: false,
					center: true
				})
			}
		},
		async getInfo() {
			let res = await this.$API.system.common.account.info.get();
			if (res.data) {
				this.form.phoneVerify = res.data.phoneVerify
				if (this.form.phoneVerify === 1) {
					this.form.oldLoginPhone = res.data.phone
				} else {
					this.form.loginPhone = res.data.phone
				}
			}
		}
	}
}
</script>
<style scoped lang="scss">
.tips {
	padding-left: 100px;
	font-size: 14px;
	line-height: 32px;
}

.btns {
	width: 600px;
	margin: 50px auto;
}
</style>
