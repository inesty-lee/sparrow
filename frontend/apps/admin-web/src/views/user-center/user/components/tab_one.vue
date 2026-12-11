<template>
	<el-form :model="form" :rules="rules" ref="form" label-width="180px">
		<el-form-item label="" prop="title">
			<el-alert title="您的邮箱已完成验证，如需修改请按流程操作" v-if="form.emailVerify===1" type="success"
					  show-icon style="width: 500px"/>
			<el-alert title="您的邮箱未完成验证，请按以下操作完成验证" v-else type="warning" show-icon
					  style="width: 500px"/>
		</el-form-item>
		<el-form-item label="邮箱" prop="loginEmail" v-if="form.emailVerify!==1">
			<el-input v-model="form.loginEmail" placeholder="请输入邮箱" clearable style="width: 500px"></el-input>
		</el-form-item>
		<el-form-item label="邮箱" prop="oldLoginEmail" v-if="form.emailVerify===1">
			<el-input v-model="form.oldLoginEmail" disabled placeholder="请输入邮箱" clearable
					  style="width: 500px"></el-input>
		</el-form-item>
		<!--分已验证和未验证两种情况-->
		<el-form-item label="新邮箱" prop="loginEmail" v-if="form.emailVerify===1">
			<el-input v-model="form.loginEmail" placeholder="请输入邮箱" clearable style="width: 500px"></el-input>
		</el-form-item>
		<el-form-item label="输入图片验证码" prop="code">
			<div class="flex">
				<div class="flex-item">
					<el-input v-model="form.code" placeholder="输入图片验证码" clearable></el-input>
				</div>
				<div class="button mg-l-30">
					<el-image class="image" style="width: 50%;" title="看不清点击刷新" :src="captchaImage"
							  @click="getCaptchaImage"></el-image>
				</div>
			</div>
		</el-form-item>
		<el-form-item label="输入验证码" prop="verifyCode">
			<div class="flex">
				<div class="flex-item">
					<el-input v-model="form.verifyCode" placeholder="请输入邮箱验证码" clearable></el-input>
				</div>
				<div class="button mg-l-30">
					<el-button type="primary" @click="sendEmailCode" :disabled="emialCodeBtnState">{{
							emailCodeBtn
						}}
					</el-button>
				</div>
				<div class="mg-l-30">(当天已获取可直接验证)</div>
			</div>

		</el-form-item>
	</el-form>
	<div class="tips fc-9">
		<!--		<div>* 验证您的登录邮箱，方便为您找回密码、及时接收HR和平台的来信</div>-->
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
			emialCodeBtnState: false,
			COUNT_MINUTES: 300,
			emailCodeBtn: "获取邮箱验证码",
			isSaving: false,
			captchaImage: "",
			form: {
				uuid: '',
				loginEmail: '',
				oldLoginEmail: null,
				emailVerify: '',
				newPhone: '',
				verifyCode: '',
				code: '',
			},
			rules: {
				loginEmail: [{required: true, message: '请输入邮箱'}],
				verifyCode: [{required: true, message: '请输入邮箱验证码'}],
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
					let res = await this.$API.system.common.account.emailVerify.post(data);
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
		async sendEmailCode() {
			if (!this.form.loginEmail) {
				await this.$alert("请输入邮箱地址", "提示", {
					type: "error",
					showClose: false,
					center: true
				})
				return;
			}
			if (!this.form.code) {
				await this.$alert("请输入图片验证码", "提示", {
					type: "error",
					showClose: false,
					center: true
				})
				return;
			}
			let data = {email: this.form.loginEmail, uuid: this.form.uuid, code: this.form.code}
			this.emailCodeBtnState = true;
			let res = await this.$API.system.common.sendEmailCode.post(data);
			let that = this;
			if (!res.code) {
				let phoneCountMinute = this.COUNT_MINUTES;
				let phoneIntervalIdVar = setInterval(function () {
					if (phoneCountMinute <= 0) {
						that.emailCodeBtnState = false
						that.emailCodeBtn = "获取邮箱验证码";
						clearInterval(phoneIntervalIdVar);
					} else {
						phoneCountMinute--;
						that.emailCodeBtn = phoneCountMinute + "秒后重新获取";
					}
				}, 1000);
			} else {
				this.emailCodeBtnState = false;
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
				this.form.emailVerify = res.data.emailVerify
				if (this.form.emailVerify === 1) {
					this.form.oldLoginEmail = res.data.email
				} else {
					this.form.loginEmail = res.data.email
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
