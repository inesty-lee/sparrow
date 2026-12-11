import TOOL from "@/utils/tool";

export default {
	namespaced: true,
	state: {
		userInfo: TOOL.data.get('USER_INFO') || {},
		token: TOOL.token.get() || '',
	},
	mutations: {
		setUserInfo(state, userInfo) {
			state.userInfo = userInfo
		},
		getUserInfo(state) {
			return state.userInfo
		}
	},

}
