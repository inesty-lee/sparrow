export default {
	data() {
		return {
			dictItemList: [],
			crepDict:{},
			dictDataMap: {},
		}
	},
	methods: {
		async listDictItem(dictType) {
			if (!dictType) {
				return;
			}
			let res = await this.$API.dict.dictItem.list.get({dictType: dictType});
			this.dictItemList = res.data;
		},
		async listDictItemMulti(data) {
			if (!data) {
				return;
			}
			let res = await this.$API.dict.dictItem.listMulti.post(data);
			this.dictDataMap = res.data;
		},
		async crepDictData(dictTypes) {
			if (!dictTypes) {
				return;
			}
			let res = await this.$API.dict.crepDict.list.post(dictTypes);
			this.crepDict = res.data || {};
		},
		async childData(parentCategory, parentValue) {
			if (!parentCategory || !parentValue) {
				return;
			}
			let res = await this.$API.dict.crepDict.childList.get({parentCategory: parentCategory, parentDictValue: parentValue});
			if (!res.code) {
				return res.data
			}
		},
	}
}
