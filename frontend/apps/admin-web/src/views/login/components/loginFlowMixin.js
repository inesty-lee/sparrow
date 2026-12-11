import {ElNotification} from "element-plus";

/**
 * 登录表单公共逻辑：
 * 1. 图形验证码的加载与状态（captchaId/captchaImage/loadCaptcha）
 * 2. 登录成功后的公共流程：保存 token -> 拉取用户上下文 -> 保存权限菜单 -> 跳转主页
 */
export default {
	data() {
		return {
			captchaId: "",
			captchaImage: "",
		}
	},
	created() {
		this.loadCaptcha()
	},
	methods: {
		async loadCaptcha() {
			try {
				let res = await this.$API.system.login.captcha.get()
				this.captchaId = res.data.captchaId
				this.captchaImage = res.data.imageBase64
			} catch (e) {
				console.error('获取验证码失败:', e)
			}
		},
		async afterLogin(tokenRes, rememberSeconds) {
			this.$TOOL.token.set(tokenRes.data.token, rememberSeconds)

			// 获取用户信息、权限、菜单
			try {
				let {data: userContext} = await this.$API.system.login.userInfo.get()
				const userInfo = {
					userId: userContext.userId,
					username: userContext.username,
					nickname: userContext.nickname,
					phone: userContext.phone,
					email: userContext.email,
					avatar: userContext.avatar,
					deptId: userContext.deptId
				}
				this.$TOOL.data.set("USER_INFO", userInfo)

				if (userContext.permissions) {
					this.$TOOL.data.set("PERMISSIONS", userContext.permissions)
				}
				if (userContext.menuList && userContext.menuList.length > 0) {
					this.$TOOL.data.set("MENU", userContext.menuList)
				}

				ElNotification({
					title: `欢迎回来`,
					message: `${userContext.nickname}，登录成功！`,
					type: 'success',
					offset: 50,
					duration: 2000
				})

				await this.$router.replace({path: '/home'})
				return true
			} catch (userContextError) {
				console.error('获取用户上下文失败:', userContextError)
				this.$message.error('获取用户信息失败，请重新登录')
				return false
			}
		}
	}
}
