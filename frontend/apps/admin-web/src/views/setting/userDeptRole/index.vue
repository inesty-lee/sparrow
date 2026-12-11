<template>
	<el-container>
		<el-aside width="280px">
			<el-container>
				<el-header>
					<el-input placeholder="输入关键字进行过滤" v-model="deptFilterText" clearable>
						<template #prefix>
							<el-icon><el-icon-search /></el-icon>
						</template>
					</el-input>
				</el-header>
				<el-main class="nopadding">
					<el-tree
						ref="deptTree"
						:data="deptTreeData"
						:props="deptTreeProps"
						node-key="id"
						highlight-current
						default-expand-all
						:filter-node-method="filterDeptNode"
						@node-click="handleDeptNodeClick"
						:expand-on-click-node="false"
					>
						<template #default="{ node, data }">
							<span class="custom-tree-node">
								<el-icon style="margin-right: 4px;"><el-icon-office-building /></el-icon>
								<span>{{ data.deptName }}</span>
							</span>
						</template>
					</el-tree>
				</el-main>
			</el-container>
		</el-aside>

		<el-container>
			<el-header>
				<div class="left-panel">
					<span v-if="currentDeptName" class="dept-title">
						<el-icon><el-icon-office-building /></el-icon>
						{{ currentDeptName }} - 用户角色配置
					</span>
					<span v-else class="dept-title">请选择部门</span>
				</div>
				<div class="right-panel">
					<el-button v-auth="'system:userDeptRole:batchSave'" type="primary" :disabled="!currentDeptId" @click="handleBatchSave">保存配置</el-button>
				</div>
			</el-header>
			<el-main class="nopadding">
				<el-empty v-if="!currentDeptId" description="请在左侧选择部门" :image-size="200"></el-empty>
				<scTable v-else ref="table" :data="userList" row-key="userId" stripe :hide-pagination="true" :hide-do="true">
					<el-table-column label="用户名" prop="username" width="120"></el-table-column>
					<el-table-column label="昵称" prop="nickname" width="120"></el-table-column>
					<el-table-column label="角色配置" min-width="300">
						<template #default="scope">
							<el-select
								v-model="scope.row.roleIds"
								multiple
								placeholder="请选择角色"
								style="width: 100%;"
								@change="handleRoleChange(scope.row)"
							>
								<el-option
									v-for="role in roleList"
									:key="role.id"
									:label="role.roleName"
									:value="role.id"
								/>
							</el-select>
						</template>
					</el-table-column>
					<el-table-column label="当前角色" min-width="200">
						<template #default="scope">
							<el-tag
								v-for="roleName in scope.row.roleNames"
								:key="roleName"
								type="success"
								size="small"
								style="margin-right: 4px;"
							>
								{{ roleName }}
							</el-tag>
							<span v-if="!scope.row.roleNames || scope.row.roleNames.length === 0" style="color: #999;">未配置</span>
						</template>
					</el-table-column>
					<el-table-column label="操作" width="100" fixed="right">
						<template #default="scope">
							<el-button v-auth="'system:userDeptRole:save'" type="primary" link size="small" @click="handleSaveSingle(scope.row)">保存</el-button>
						</template>
					</el-table-column>
				</scTable>
			</el-main>
		</el-container>
	</el-container>
</template>

<script>
export default {
	name: 'UserDeptRole',
	data() {
		return {
			deptTreeData: [],
			deptFilterText: '',
			deptTreeProps: {
				children: 'children',
				label: 'deptName'
			},
			currentDeptId: null,
			currentDeptName: '',
			userList: [],
			roleList: [],
			changedUsers: new Set()
		}
	},
	watch: {
		deptFilterText(val) {
			this.$refs.deptTree?.filter(val)
		}
	},
	mounted() {
		this.loadDeptTree()
		this.loadRoleList()
	},
	methods: {
		async loadDeptTree() {
			try {
				const res = await this.$API.system.dept.tree.get()
				this.deptTreeData = res.data || []
			} catch (e) {
				this.deptTreeData = []
			}
		},

		async loadRoleList() {
			try {
				const res = await this.$API.system.role.list.get()
				this.roleList = res.data || []
			} catch (e) {
				this.roleList = []
			}
		},

		filterDeptNode(value, data) {
			if (!value) return true
			return data.deptName.indexOf(value) !== -1
		},

		async handleDeptNodeClick(data) {
			this.currentDeptId = data.id
			this.currentDeptName = data.deptName
			await this.loadUserList()
		},

		async loadUserList() {
			if (!this.currentDeptId) {
				this.userList = []
				return
			}
			try {
				const res = await this.$API.system.userDeptRole.usersByDept.get(this.currentDeptId)
				this.userList = res.data || []
				this.changedUsers.clear()
			} catch (e) {
				this.userList = []
			}
		},

		handleRoleChange(row) {
			this.changedUsers.add(row.userId)
		},

		async handleSaveSingle(row) {
			try {
				const res = await this.$API.system.userDeptRole.save.post({
					userId: row.userId,
					deptId: this.currentDeptId,
					roleIds: row.roleIds || []
				})
				if (res.code === 200) {
					this.$message.success('保存成功')
					this.changedUsers.delete(row.userId)
					await this.loadUserList()
				} else {
					this.$message.error(res.message || '保存失败')
				}
			} catch (e) {
				this.$message.error('保存失败')
			}
		},

		async handleBatchSave() {
			if (this.userList.length === 0) {
				this.$message.warning('没有需要保存的数据')
				return
			}

			const saveList = this.userList.map(user => ({
				userId: user.userId,
				deptId: this.currentDeptId,
				roleIds: user.roleIds || []
			}))

			try {
				const res = await this.$API.system.userDeptRole.batchSave.post(saveList)
				if (res.code === 200) {
					this.$message.success('批量保存成功')
					this.changedUsers.clear()
					await this.loadUserList()
				} else {
					this.$message.error(res.message || '批量保存失败')
				}
			} catch (e) {
				this.$message.error('批量保存失败')
			}
		}
	}
}
</script>

<style scoped>
.custom-tree-node {
	display: flex;
	align-items: center;
	font-size: 14px;
}

.dept-title {
	display: flex;
	align-items: center;
	font-size: 16px;
	font-weight: 500;
	color: #303133;
}

.dept-title .el-icon {
	margin-right: 6px;
}
</style>
