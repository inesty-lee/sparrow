<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'system:role:add'" type="primary" icon="el-icon-plus"
						   @click="showAddDialog()"></el-button>
				<el-button v-auth="'system:role:grantMenu'" type="primary" plain :disabled="selection.length!==1"
						   @click="permission">权限设置
				</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.roleName" placeholder="角色名称" clearable></el-input>
					<el-button type="primary" icon="el-icon-search" @click="upsearch"></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :api-obj="apiObj" row-key="id" @selection-change="selectionChange" stripe>
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="角色名称" prop="roleName"></el-table-column>
				<el-table-column label="角色编码" prop="roleCode"></el-table-column>
				<el-table-column label="创建时间" prop="createTime"></el-table-column>
				<el-table-column label="备注" prop="roleDesc"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center">
					<template #default="scope">
						<el-popconfirm title="确定删除吗？" @confirm="del(scope.row, scope.$index)">
							<template #reference>
								<el-button v-auth="'system:role:delete'" plain type="danger" size="small">删除</el-button>
							</template>
						</el-popconfirm>
						<el-button v-auth="'system:role:grantMenu'" type="primary" plain size="small"
								   @click="showCopyDialog(scope.row)">复制
						</el-button>
						<el-button v-auth="'system:role:edit'" type="primary" plain size="small"
								   @click="showEditDialog(scope.row)">编辑
						</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSaveSuccess"
				 @closed="dialog.save=false"></save-dialog>
	<copy-dialog v-if="dialog.copy" ref="copyDialog" @success="handleSaveSuccess"
				 @closed="dialog.copy=false"></copy-dialog>
	<permission-dialog v-if="dialog.permission" ref="permissionDialog"
					   @closed="dialog.permission=false"></permission-dialog>
</template>

<script>
import saveDialog from './save.vue'
import copyDialog from './copy.vue'
import permissionDialog from './permission.vue'
import ScTable from "@/components/scTable/index.vue";
import ListMix from "@/mixins/listMix";

export default {
	name: 'role',
	mixins: [ListMix],
	components: {
		ScTable,
		saveDialog,
		copyDialog,
		permissionDialog
	},
	data() {
		return {
			roleList: [],
			dialog: {
				save: false,
				copy: false,
				permission: false
			},
			apiObj: this.$API.system.role.page,
			search: {
				roleName: null
			}
		}
	},
	methods: {
		async del(row) {
			await this.$API.system.role.delete.post(row.id);
			this.$refs.table.refresh()
			this.$message.success("操作成功")
		},
		//权限设置
		permission() {
			this.dialog.permission = true
			this.$nextTick(() => {
				this.$refs.permissionDialog.open(this.selection.map(item => item.id))
			})
		},
		//复制角色：左侧修改角色信息，右侧查看/调整要复制的菜单权限
		showCopyDialog(row) {
			this.dialog.copy = true
			this.$nextTick(() => {
				this.$refs.copyDialog.open(row)
			})
		},
		//搜索
		upsearch() {
			this.$refs.table.reload({roleName: this.search.roleName})
		},
		//本地更新数据
		handleSaveSuccess() {
			this.$refs.table.refresh()
		}
	}
}
</script>

<style>
</style>
