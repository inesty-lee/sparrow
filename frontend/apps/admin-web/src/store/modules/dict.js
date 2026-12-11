import API from "@/api";

export default {
	namespaced:true,
	state: {
		dictData: {}
	},
	mutations: {
		getDictByCode(state, code) {
			return state.dictData[code]
		},
		setDictByCode(state, data) {
			const {code, list} = data;
			state.dictData[code] = list
		}
	},
	actions: {
		async getDictByCode({state, commit}, payload) {
			const { code } = payload
			if (state.dictData[code]) {
				return state.dictData[code]
			} else {
				const data = (await API.setting.dict.options.get(payload)).data
				commit('setDictByCode', { code: code, list: data } );
				return data
			}
		}
	}
}
