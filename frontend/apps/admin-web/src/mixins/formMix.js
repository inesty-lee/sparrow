export default {
	data() {
		return {
			mode: "add",
			titleMap: {
				add:  '新增',
				edit: '编辑',
				show: '查看'
			},
			visible: false,
			isSaving: false,
		}
	},
	methods: {
		open(mode = 'add') {
			this.mode = mode;
			this.visible = true;
			return this
		},
	}
}
