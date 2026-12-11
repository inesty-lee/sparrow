export default {
    data() {
        return {
            dictDataMap: {},
			crepDict:{}
        }
    },
    methods: {
        getDictDataMap(categorys) {
            if (categorys && Array.isArray(categorys) && categorys.length > 0) {
                categorys.forEach((category, index) => {
                    this.$store.dispatch('dict/getDict', category).then((res) => {
                        this.dictDataMap[category] = res
                    })
                })
            }
        },
		crepDictData(dictTypes) {
		    if (dictTypes && Array.isArray(dictTypes) && dictTypes.length > 0) {
				this.$store.dispatch('dict/getCrepDict', dictTypes).then((res) => {
					this.crepDict = res
				})
		    }
		}
    }
}