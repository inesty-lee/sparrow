import API from "@/api";

export default {
    namespaced: true,
    state: {
        dictData: {}
    },
    mutations: {
        setDict(state, {
            key,
            val
        }) {
            state.dictData[key] = val
        }
    },
    actions: {
        async getDict({
            state,
            commit
        }, category) {
            let dict = [];
            if (state.dictData[category]) {
                dict = state.dictData[category]
            } else {
                const {
                    data
                } = await API.dict.dict.list.get({
                    category: category
                })
                if (data && Array.isArray(data)) {
                    commit('setDict', {
                        key: category,
                        val: data
                    });
                    dict = data
                }
            }
            return dict
        },
		async getCrepDict({
		    state,
		    commit
		}, categorys) {
		    let res = await API.dict.crepDict.list.post(categorys)
		    return res.data
		}
    }
}