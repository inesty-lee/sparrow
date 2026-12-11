export default {
	data() {
		return {
			dialog: {
				save: false,
				info: false
			},
			selection: []
		}
	},
	methods: {
		showAddDialog() {
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('add')
			})
		},
		showEditDialog(row) {
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row)
			})
		},
		showInfoDialog(row) {
			this.dialog.info = true
			this.$nextTick(() => {
				this.$refs.infoDialog.open().setData(row)
			})
		},

		async del(module,table,id) {
			let res = await this.$API[module][table].delete.delete({ids:id});
			if (!res.code) {
				this.$refs.table.upData()
				this.$message.success("删除成功")
			} else {
				await this.$alert(res.message, "提示", {type: 'error'})
			}
		},
		batch(module,table) {
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning',
				confirmButtonText: '删除',
				confirmButtonClass: 'el-button--danger'
			}).then(async () => {
				let ids = this.selection.map(v => v.id)
				let res = await this.$API[module][table].delete.delete({ids: ids})
				if (!res.code) {
					this.$refs.table.upData()
				} else {
					await this.$alert(res.msg, "提示", {type: 'error'})
				}
			}).catch((e) => {
				console.log(e)
			})
		},

		selectionChange(selection) {
			this.selection = selection
		},
		handleSaveSuccess() {
			this.$refs.table.refresh()
		},
		search(callBackFn) {
			this.$refs.table.upData()
			if (callBackFn && typeof(callBackFn) === "function") {
				callBackFn();
			}
		},
		clearSearch(key){
			this.list.params[key] = ''
			this.$refs.table.upData()
		}
	}
}
