<template>
	<el-dialog
		v-model="visible"
		:title="title"
		:width="width"
		:close-on-click-modal="false"
		destroy-on-close
		@closed="handleClosed"
	>
		<div class="user-select-container">
			<!-- 左侧：用户列表 -->
			<div class="user-select-left">
				<div class="search-bar">
					<el-input v-model="search.username" placeholder="用户名/姓名" clearable style="width: 150px;" @keyup.enter="handleSearch" />
					<el-input v-model="search.phone" placeholder="手机号" clearable style="width: 120px; margin-left: 8px;" @keyup.enter="handleSearch" />
					<el-button type="primary" icon="el-icon-search" @click="handleSearch" style="margin-left: 8px;" />
				</div>
				<div class="user-list-wrapper">
					<el-table
						ref="tableRef"
						:data="userList"
						v-loading="loading"
						highlight-current-row
						@current-change="handleCurrentChange"
						@selection-change="handleSelectionChange"
						height="100%"
					>
						<el-table-column v-if="multiple" type="selection" width="45" />
						<el-table-column label="用户名" prop="username" width="100" />
						<el-table-column label="姓名" prop="nickname" width="90" />
						<el-table-column label="手机号" prop="phone" width="110" />
						<el-table-column label="部门" prop="deptName" show-overflow-tooltip>
							<template #default="scope">
								{{ scope.row.deptNames?.join(',') || '-' }}
							</template>
						</el-table-column>
					</el-table>
				</div>
				<div class="pagination-bar">
					<el-pagination
						v-model:current-page="pageNumber"
						v-model:page-size="pageSize"
						:total="total"
						:page-sizes="[10, 20, 50]"
						layout="total, sizes, prev, pager, next"
						small
						@size-change="loadUserList"
						@current-change="loadUserList"
					/>
				</div>
			</div>
			<!-- 右侧：已选择用户 -->
			<div class="user-select-right">
				<div class="selected-header">
					<span>已选择 ({{ selectedUsers.length }})</span>
					<el-button v-if="selectedUsers.length > 0" type="danger" link size="small" @click="clearSelected">清空</el-button>
				</div>
				<div class="selected-list">
					<el-tag
						v-for="user in selectedUsers"
						:key="user.id"
						closable
						size="large"
						class="selected-tag"
						@close="removeSelected(user)"
					>
						{{ user.nickname || user.username }}
					</el-tag>
					<el-empty v-if="selectedUsers.length === 0" description="暂无选择" :image-size="60" />
				</div>
			</div>
		</div>
		<template #footer>
			<el-button @click="visible = false">取消</el-button>
			<el-button type="primary" @click="handleConfirm" :disabled="selectedUsers.length === 0">确定</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'UserSelect',
	emits: ['confirm', 'closed'],
	props: {
		modelValue: { type: Boolean, default: false },
		// 标题
		title: { type: String, default: '选择用户' },
		// 弹框宽度
		width: { type: String, default: '800px' },
		// 是否多选
		multiple: { type: Boolean, default: false },
		// 最大选择数量（多选时有效）
		maxCount: { type: Number, default: 0 },
		// 默认选中的用户ID列表
		defaultIds: { type: Array, default: () => [] },
		// 排除的用户ID列表（不可选择）
		excludeIds: { type: Array, default: () => [] },
		// 部门ID（用于筛选）
		deptId: { type: Number, default: null }
	},
	data() {
		return {
			visible: false,
			loading: false,
			userList: [],
			selectedUsers: [],
			pageNumber: 1,
			pageSize: 10,
			total: 0,
			search: {
				username: '',
				phone: ''
			}
		}
	},
	watch: {
		modelValue: {
			handler(val) {
				this.visible = val
				if (val) {
					this.init()
				}
			},
			immediate: true
		}
	},
	methods: {
		async init() {
			this.selectedUsers = []
			this.pageNumber = 1
			this.search = { username: '', phone: '' }
			await this.loadUserList()
			// 处理默认选中
			if (this.defaultIds.length > 0) {
				this.loadDefaultSelected()
			}
		},
		async loadUserList() {
			this.loading = true
			try {
				const params = {
					pageNumber: this.pageNumber,
					pageSize: this.pageSize,
					...this.search,
					state: 1 // 只查正常状态
				}
				if (this.deptId) {
					params.deptId = this.deptId
				}
				const res = await this.$API.system.user.page.get(params)
				if (res.code === 200) {
					// 过滤排除的用户
					if (this.excludeIds.length > 0) {
						this.userList = (res.data.records || []).filter(u => !this.excludeIds.includes(u.id))
					} else {
						this.userList = res.data.records || []
					}
					this.total = res.data.totalRow || 0
					// 恢复选中状态
					this.$nextTick(() => {
						if (this.multiple) {
							this.userList.forEach(row => {
								if (this.selectedUsers.some(s => s.id === row.id)) {
									this.$refs.tableRef?.toggleRowSelection(row, true)
								}
							})
						}
					})
				}
			} catch (e) {
				this.userList = []
			} finally {
				this.loading = false
			}
		},
		async loadDefaultSelected() {
			// 从用户列表中找默认选中的用户
			const allUsers = [...this.userList]
			for (const id of this.defaultIds) {
				if (!this.selectedUsers.some(u => u.id === id)) {
					const user = allUsers.find(u => u.id === id)
					if (user) {
						this.selectedUsers.push(user)
						this.$nextTick(() => {
							if (this.multiple) {
								this.$refs.tableRef?.toggleRowSelection(user, true)
							}
						})
					}
				}
			}
		},
		handleSearch() {
			this.pageNumber = 1
			this.loadUserList()
		},
		handleCurrentChange(row) {
			// 单选模式
			if (!this.multiple && row) {
				this.selectedUsers = [row]
			}
		},
		handleSelectionChange(selection) {
			// 多选模式
			if (this.multiple) {
				// 检查最大数量限制
				if (this.maxCount > 0 && selection.length > this.maxCount) {
					this.$message.warning(`最多只能选择 ${this.maxCount} 个用户`)
					// 恢复之前的选择
					this.$nextTick(() => {
						this.userList.forEach(row => {
							const isSelected = this.selectedUsers.some(s => s.id === row.id)
							this.$refs.tableRef?.toggleRowSelection(row, isSelected)
						})
					})
					return
				}
				this.selectedUsers = [...selection]
			}
		},
		removeSelected(user) {
			this.selectedUsers = this.selectedUsers.filter(u => u.id !== user.id)
			// 取消表格选中
			if (this.multiple) {
				const row = this.userList.find(u => u.id === user.id)
				if (row) {
					this.$refs.tableRef?.toggleRowSelection(row, false)
				}
			}
		},
		clearSelected() {
			this.selectedUsers = []
			if (this.multiple) {
				this.$refs.tableRef?.clearSelection()
			}
		},
		handleConfirm() {
			const result = this.multiple ? this.selectedUsers : this.selectedUsers[0]
			this.$emit('confirm', result)
			this.visible = false
		},
		handleClosed() {
			this.$emit('update:modelValue', false)
			this.$emit('closed')
		}
	}
}
</script>

<style scoped>
.user-select-container {
	display: flex;
	height: 450px;
	border: 1px solid var(--el-border-color-light);
	border-radius: 4px;
}
.user-select-left {
	flex: 1;
	display: flex;
	flex-direction: column;
	border-right: 1px solid var(--el-border-color-light);
}
.search-bar {
	padding: 10px;
	display: flex;
	align-items: center;
	border-bottom: 1px solid var(--el-border-color-light);
}
.user-list-wrapper {
	flex: 1;
	overflow: hidden;
}
.pagination-bar {
	padding: 10px;
	display: flex;
	justify-content: flex-end;
	border-top: 1px solid var(--el-border-color-light);
}
.user-select-right {
	width: 200px;
	display: flex;
	flex-direction: column;
}
.selected-header {
	padding: 10px 12px;
	display: flex;
	justify-content: space-between;
	align-items: center;
	border-bottom: 1px solid var(--el-border-color-light);
	font-weight: 500;
}
.selected-list {
	flex: 1;
	padding: 10px;
	overflow-y: auto;
}
.selected-tag {
	margin: 4px;
}
</style>
