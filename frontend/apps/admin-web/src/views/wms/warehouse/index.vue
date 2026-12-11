<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:warehouse:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:warehouse:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.name" placeholder="仓库名称" clearable style="width: 150px;"></el-input>
					<el-input v-model="search.code" placeholder="仓库编码" clearable style="width: 120px;"></el-input>
					<el-select v-model="search.type" placeholder="类型" clearable style="width: 100px;">
						<el-option label="总仓" :value="1"></el-option>
						<el-option label="分仓" :value="2"></el-option>
					</el-select>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 100px;">
						<el-option label="禁用" :value="0"></el-option>
						<el-option label="启用" :value="1"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="仓库名称" prop="name" min-width="150"></el-table-column>
				<el-table-column label="仓库编码" prop="code" width="120"></el-table-column>
				<el-table-column label="仓库地址" prop="address" min-width="200"></el-table-column>
				<el-table-column label="负责人" prop="manager" width="100"></el-table-column>
				<el-table-column label="联系电话" prop="phone" width="120"></el-table-column>
				<el-table-column label="类型" prop="type" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.type === 1" type="primary">总仓</el-tag>
						<el-tag v-else-if="scope.row.type === 2" type="success">分仓</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 0" type="danger">禁用</el-tag>
						<el-tag v-else type="success">启用</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="180">
					<template #default="scope">
						<el-button v-auth="'wms:warehouse:edit'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item v-auth="'wms:warehouse:edit'" @click="toggleStatus(scope.row)">
										{{ scope.row.status === 0 ? '启用' : '禁用' }}
									</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:warehouse:delete'" @click="del(scope.row)">删除</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>
</template>

<script>
import saveDialog from './save'

export default {
	name: 'wms_warehouse_index',
	components: {
		saveDialog
	},
	data() {
		return {
			dialog: {
				save: false
			},
			apiObj: this.$API.wms.warehouse.page,
			selection: [],
			search: {
				name: null,
				code: null,
				type: null,
				status: null
			}
		}
	},
	methods: {
		add(){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open()
			})
		},
		edit(row){
			this.dialog.save = true
			this.$nextTick(() => {
				this.$refs.saveDialog.open('edit').setData(row.id)
			})
		},
		async del(row){
			await this.$API.wms.warehouse.delete.post(row.id);
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.warehouse.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		async toggleStatus(row){
			const newStatus = row.status === 0 ? 1 : 0
			row.status = newStatus
			await this.$API.wms.warehouse.update.post({ id: row.id, status: newStatus })
			this.$refs.table.refresh()
			this.$message.success(newStatus === 1 ? "启用成功" : "禁用成功")
		},
		selectionChange(selection){
			this.selection = selection;
		},
		upsearch(){
			this.$refs.table.upData(this.search)
		},
		handleSuccess(){
			this.$refs.table.refresh()
		}
	}
}
</script>
