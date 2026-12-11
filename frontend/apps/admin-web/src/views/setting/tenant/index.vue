<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button type="primary" icon="el-icon-plus" @click="showAddDialog()"></el-button>
				<el-button type="danger" plain icon="el-icon-delete" :disabled="selection.length===0" @click="batchDelete()"></el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input class="input250" v-model="list.params.tenantName" placeholder="请输入租户名称搜索" clearable @clear="clearSearch('tenantName')"></el-input>
					<el-input class="input250" v-model="list.params.tenantCode" placeholder="请输入租户编码搜索" clearable @clear="clearSearch('tenantCode')" style="margin-left: 10px;"></el-input>
					<el-button type="primary" icon="el-icon-search" @click="search"></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id" @selection-change="selectionChange" stripe>
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="租户名称" prop="tenantName"></el-table-column>
				<el-table-column label="租户编码" prop="tenantCode"></el-table-column>
				<el-table-column label="联系人" prop="contactName"></el-table-column>
				<el-table-column label="联系电话" prop="contactPhone"></el-table-column>
				<el-table-column label="联系邮箱" prop="contactEmail"></el-table-column>
				<el-table-column label="最大用户数" prop="maxUsers" align="center"></el-table-column>
				<el-table-column label="状态" prop="status" width="100" align="center">
					<template #default="{row}">
						<el-tag :type="row.status === 1 ? 'success' : 'danger'">
							{{ row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="过期时间" prop="expireTime"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="250">
					<template #default="scope">
						<el-button type="success" plain size="small" @click="goLogin(scope.row)">登录页</el-button>
						<el-button type="primary" plain size="small" @click="showEditDialog(scope.row)">编辑</el-button>
						<el-popconfirm title="确定删除吗？" @confirm="delItem(scope.row)">
							<template #reference>
								<el-button plain type="danger" size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSaveSuccess" @closed="dialog.save=false"></save-dialog>
</template>

<script>
import saveDialog from './save'
import listMix from '@/mixins/listMix'

export default {
	name: 'TenantManagement',
	mixins: [listMix],
	components: {
		saveDialog
	},
	data() {
		return {
			list: {
				apiObj: this.$API.system.tenant.page,
				params: {
					tenantName: '',
					tenantCode: ''
				}
			}
		}
	},
	mounted() {},
	methods: {
		// 打开租户登录页面
		goLogin(row) {
			// 在新窗口打开登录页，带上租户code
			const loginUrl = `${window.location.origin}${window.location.pathname}#/login?code=${row.tenantCode}`
			window.open(loginUrl, '_blank')
		},
		// 删除租户
		delItem(row) {
			this.$API.system.tenant.delete.post({ serializableId: row.id }).then(() => {
				this.$message.success('删除成功')
				this.$refs.table.refresh()
			}).catch(() => {
				// 错误提示已在拦截器中处理
			})
		},
		// 批量删除
		batchDelete() {
			this.$confirm(`确定删除选中的 ${this.selection.length} 个租户吗？`, '提示', {
				type: 'warning',
				confirmButtonText: '删除',
				confirmButtonClass: 'el-button--danger'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.system.tenant.delete.post({ serializableId: item.id })
				}
				this.$message.success('批量删除成功')
				this.$refs.table.refresh()
			}).catch(() => {})
		}
	}
}
</script>

<style scoped>
</style>
