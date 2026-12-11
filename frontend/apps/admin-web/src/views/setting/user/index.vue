<template>
	<el-container>
		<el-aside width="220px" >
			<el-container>
				<el-header>
					<el-input placeholder="输入关键字进行过滤" v-model="deptFilterText" clearable></el-input>
				</el-header>
				<el-main class="nopadding">
					<el-tree class="menu"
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
					</el-tree>
				</el-main>
			</el-container>
		</el-aside>

		<el-container>
			<el-header>
				<div class="left-panel">
					<el-button v-auth="'system:user:add'" type="primary" icon="el-icon-plus" @click="showAddDialog()">添加用户</el-button>
					<el-button v-auth="'system:user:delete'" type="danger" plain :disabled="selection.length === 0" @click="batchDel">批量删除</el-button>
					<el-dropdown v-auth="'system:user:export'" split-button type="primary" @click="handleExport">
						导出
						<template #dropdown>
							<el-dropdown-menu>
								<el-dropdown-item @click="showExportDialog">字段配置</el-dropdown-item>
							</el-dropdown-menu>
						</template>
					</el-dropdown>
					<el-button v-auth="'system:user:import'" type="success" plain icon="el-icon-upload2" @click="dialog.import = true">导入</el-button>
					<!--<el-button type="success" plain icon="el-icon-download" @click="showExportDialog" :loading="exporting">导出</el-button>-->
				</div>
				<div class="right-panel">
					<div class="right-panel-search">
						<el-input v-model="search.username" placeholder="用户名" clearable style="width: 150px; margin-right: 10px;"></el-input>
						<el-input v-model="search.phone" placeholder="手机号" clearable style="width: 150px; margin-right: 10px;"></el-input>
						<el-select v-model="search.state" placeholder="状态" clearable style="width: 120px; margin-right: 10px;">
							<el-option label="正常" :value="1"></el-option>
							<el-option label="禁用" :value="0"></el-option>
						</el-select>
						<el-select v-model="search.userCategory" placeholder="账号类型" clearable style="width: 130px; margin-right: 10px;">
							<el-option label="平台账号" value="PLATFORM"></el-option>
							<el-option label="B端账号" value="B"></el-option>
							<el-option label="C端账号" value="C"></el-option>
						</el-select>
						<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
						<el-button icon="el-icon-refresh" @click="resetSearch">重置</el-button>
					</div>
				</div>
			</el-header>
			<el-main class="nopadding">
				<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange" stripe>
					<el-table-column type="selection" width="50"></el-table-column>
					<el-table-column label="用户名" prop="username" width="120"></el-table-column>
					<el-table-column label="账号类型" prop="userCategory" width="100">
						<template #default="scope">
							<el-tag :type="categoryTag(scope.row.userCategory)" size="small">{{ categoryLabel(scope.row.userCategory) }}</el-tag>
						</template>
					</el-table-column>
					<el-table-column label="昵称" prop="nickname" width="120"></el-table-column>
					<el-table-column label="真实姓名" prop="realName" width="120"></el-table-column>
					<el-table-column label="手机号" prop="phone" width="130"></el-table-column>
					<el-table-column label="邮箱" prop="email" min-width="180"></el-table-column>
					<el-table-column label="部门" prop="deptNames" min-width="200" show-overflow-tooltip>
						<template #default="scope">
							<el-tag v-for="dept in scope.row.deptNames" :key="dept" size="small" style="margin-right: 4px;">{{ dept }}</el-tag>
							<span v-if="!scope.row.deptNames || scope.row.deptNames.length === 0">-</span>
						</template>
					</el-table-column>
					<el-table-column label="岗位" prop="postNames" min-width="200">
						<template #default="scope">
							<el-tag v-for="post in scope.row.postNames" :key="post" type="success" size="small" style="margin-right: 4px;">{{ post }}</el-tag>
							<span v-if="!scope.row.postNames || scope.row.postNames.length === 0">-</span>
						</template>
					</el-table-column>
					<el-table-column label="角色" prop="roleNames" min-width="200">
						<template #default="scope">
							<el-tag v-for="role in scope.row.roleNames" :key="role" size="small" style="margin-right: 4px;">{{ role }}</el-tag>
							<span v-if="!scope.row.roleNames || scope.row.roleNames.length === 0">-</span>
						</template>
					</el-table-column>
					<el-table-column label="状态" prop="state" width="80">
						<template #default="scope">
							<el-switch
								v-auth="'system:user:state'"
								v-model="scope.row.state"
								:active-value="1"
								:inactive-value="0"
								@change="handleStateChange(scope.row)"
							/>
						</template>
					</el-table-column>
					<el-table-column label="创建时间" prop="createTime" width="170"></el-table-column>
					<el-table-column label="操作" fixed="right" align="center" width="220">
						<template #default="scope">
							<el-button v-auth="'system:user:update'" type="primary" link size="small" @click="showEditDialog(scope.row)">编辑</el-button>
							<el-button v-auth="'system:user:resetPwd'" type="warning" link size="small" @click="handleResetPassword(scope.row)">重置密码</el-button>
							<el-popconfirm title="确定删除该用户吗？" @confirm="handleDelete(scope.row)">
								<template #reference>
									<el-button v-auth="'system:user:delete'" type="danger" link size="small">删除</el-button>
								</template>
							</el-popconfirm>
						</template>
					</el-table-column>
				</scTable>
			</el-main>
		</el-container>
	</el-container>
	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSaveSuccess" @closed="dialog.save = false"></save-dialog>
	<export-excel v-if="dialog.export" ref="exportDialog" @closed="dialog.export = false"></export-excel>
	<import-excel v-if="dialog.import" @success="handleImportSuccess" @closed="dialog.import = false"></import-excel>
</template>

<script>
import saveDialog from './save.vue'
import ListMix from "@/mixins/listMix"
import ExportExcel from "./components/ExportExcel.vue";
import ImportExcel from "./components/ImportExcel.vue";

export default {
	name: 'UserManagement',
	mixins: [ListMix],
	components: {
		saveDialog,
		ExportExcel,
		ImportExcel
	},
	data() {
		return {
			apiObj: this.$API.system.user.page,
			dialog: {
				save: false,
				export: false,
				import: false
			},
			menuLoading: false,
			search: {
				username: '',
				phone: '',
				state: null,
				userCategory: null,
				deptId: null
			},
			selection: [],
			exporting: false,
			// 部门树相关
			deptTreeData: [],
			deptFilterText: '',
			deptTreeProps: {
				children: 'children',
				label: 'deptName'
			},
			currentDeptId: null
		}
	},
	watch: {
		deptFilterText(val) {
			this.$refs.deptTree?.filter(val)
		}
	},
	mounted() {
		this.loadDeptTree()
	},
	methods: {
		// 加载部门树
		async loadDeptTree() {
			try {
				const res = await this.$API.system.dept.tree.get()
				this.deptTreeData = res.data || []
			} catch (e) {
				this.deptTreeData = []
			}
		},
		// 部门树过滤
		filterDeptNode(value, data) {
			if (!value) return true
			return data.deptName.indexOf(value) !== -1
		},
		// 点击部门节点
		handleDeptNodeClick(data) {
			this.currentDeptId = data.id
			this.search.deptId = data.id
			this.$refs.table.reload(this.search)
		},
		// 清除部门筛选
		handleClearDept() {
			this.currentDeptId = null
			this.search.deptId = null
			this.$refs.deptTree?.setCurrentKey(null)
			this.$refs.table.reload(this.search)
		},
		// 搜索
		handleSearch() {
			this.$refs.table.reload(this.search)
		},
		// 重置搜索
		resetSearch() {
			this.search = {
				username: '',
				phone: '',
				state: null,
				userCategory: null,
				deptId: this.currentDeptId
			}
			this.$refs.table.reload(this.search)
		},
		// 删除用户
		async handleDelete(row) {
			try {
				let res = await this.$API.system.user.delete.post(row.id)
				if (res.code === 200) {
					this.$message.success("删除成功")
					this.$refs.table.refresh()
				} else {
					this.$message.error(res.message || "删除失败")
				}
			} catch (e) {
				this.$message.error("删除失败")
			}
		},
		// 批量删除
		batchDel() {
			this.$confirm(`确定删除选中的 ${this.selection.length} 个用户吗？`, '提示', {
				type: 'warning',
				confirmButtonText: '确定',
				cancelButtonText: '取消'
			}).then(async () => {
				try {
					let ids = this.selection.map(v => v.id)
					let res = await this.$API.system.user.batchDelete.post(ids)
					if (res.code === 200) {
						this.$message.success("批量删除成功")
						this.$refs.table.refresh()
					} else {
						this.$message.error(res.message || "批量删除失败")
					}
				} catch (e) {
					this.$message.error("批量删除失败")
				}
			}).catch(() => {})
		},
		// 状态切换
		async handleStateChange(row) {
			try {
				let res = await this.$API.system.user.changeState.post({ id: row.id, state: row.state })
				if (res.code === 200) {
					this.$message.success(row.state === 1 ? "用户已启用" : "用户已禁用")
				} else {
					// 恢复原状态
					row.state = row.state === 1 ? 0 : 1
					this.$message.error(res.message || "操作失败")
				}
			} catch (e) {
				row.state = row.state === 1 ? 0 : 1
				this.$message.error("操作失败")
			}
		},
		// 重置密码
		handleResetPassword(row) {
			this.$prompt('请输入新密码', '重置密码', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				inputPattern: /^(?=.*[A-Za-z])(?=.*\d)\S{8,32}$/,
				inputErrorMessage: '密码长度8-32位，需同时包含字母和数字'
			}).then(async ({ value }) => {
				try {
					let res = await this.$API.system.user.resetPassword.post({ id: row.id, newPassword: value })
					if (res.code === 200) {
						this.$message.success("密码重置成功")
					} else {
						this.$message.error(res.message || "密码重置失败")
					}
				} catch (e) {
					this.$message.error("密码重置失败")
				}
			}).catch(() => {})
		},
		// 选择变化
		selectionChange(selection) {
			this.selection = selection
		},
		// 账号类型展示
		categoryLabel(category) {
			return { PLATFORM: '平台账号', B: 'B端账号', C: 'C端账号' }[category] || 'B端账号'
		},
		categoryTag(category) {
			return { PLATFORM: 'danger', B: 'primary', C: 'success' }[category] || 'info'
		},
		// 保存成功回调
		handleSaveSuccess() {
			this.$refs.table.refresh()
		},
		// 导入成功回调（刷新列表，弹窗保留结果展示）
		handleImportSuccess() {
			this.$refs.table.refresh()
		},

		showExportDialog() {
			this.dialog.export = true
		    this.$nextTick(() => {
				this.$refs.exportDialog.open()
			})
		},
		// 导出用户
		async handleExport() {
			this.exporting = true
			try {
				let res = await this.$API.system.user.export.post(this.search)
				if (res.code === 200) {
					this.$message.success('导出任务已创建，请在任务中心查看')
				} else {
					this.$message.error(res.message || '导出失败')
				}
			} catch (e) {
				this.$message.error('导出失败')
			} finally {
				this.exporting = false
			}
		}
	}
}
</script>

<style scoped>

</style>


