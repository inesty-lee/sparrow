<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button type="primary" icon="el-icon-plus" @click="showAddDialog()"></el-button>
				<el-button type="danger" plain icon="el-icon-delete" :disabled="selection.length===0" @click="batchDelete()"></el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input class="input250" v-model="list.params.postName" placeholder="请输入岗位名称搜索" clearable @clear="clearSearch('postName')"></el-input>
					<el-button type="primary" icon="el-icon-search" @click="search"></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id" @selection-change="selectionChange" stripe>
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="岗位名称" prop="postName"></el-table-column>
				<el-table-column label="岗位编码" prop="postCode"></el-table-column>
				<el-table-column label="岗位描述" prop="description"></el-table-column>
				<el-table-column label="排序" prop="sort" align="center"></el-table-column>
				<el-table-column label="状态" prop="status" align="center">
					<template #default="{row}">
						<el-tag :type="row.status === 1 ? 'success' : 'danger'">
							{{ row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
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
	name: 'PostManagement',
	mixins: [listMix],
	components: {
		saveDialog
	},
	data() {
		return {
			list: {
				apiObj: this.$API.system.post.page,
				params: {
					postName: ''
				}
			}
		}
	},
	mounted() {},
	methods: {
		delItem(row) {
			this.$API.system.post.delete.post({ serializableId: row.id }).then(() => {
				this.$message.success('删除成功')
				this.$refs.table.refresh()
			}).catch(() => {})
		},
		batchDelete() {
			this.$confirm(`确定删除选中的 ${this.selection.length} 个岗位吗？`, '提示', {
				type: 'warning',
				confirmButtonText: '删除',
				confirmButtonClass: 'el-button--danger'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.system.post.delete.post({ serializableId: item.id })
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
