<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'cms:friendlink:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="LOGO" width="80">
					<template #default="scope">
						<el-image v-if="scope.row.logo" :src="scope.row.logo" style="width: 40px; height: 40px;" fit="cover"></el-image>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="名称" prop="name" min-width="150"></el-table-column>
				<el-table-column label="URL" prop="url" min-width="250" show-overflow-tooltip></el-table-column>
				<el-table-column label="描述" prop="description" min-width="150" show-overflow-tooltip></el-table-column>
				<el-table-column label="排序" prop="sortOrder" width="80"></el-table-column>
				<el-table-column label="状态" width="80">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
						<el-tag v-else type="info">禁用</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button v-auth="'cms:friendlink:add'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'cms:friendlink:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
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
		name: 'friendlink_index',
		components: { saveDialog },
		data() {
			return {
				dialog: { save: false },
				apiObj: this.$API.cms.friendlink.page,
				selection: []
			}
		},
		methods: {
			add(){
				this.dialog.save = true
				this.$nextTick(() => { this.$refs.saveDialog.open() })
			},
			edit(row){
				this.dialog.save = true
				this.$nextTick(() => { this.$refs.saveDialog.open('edit').setData(row) })
			},
			async del(row){
				await this.$API.cms.friendlink.del.post(row.id);
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			},
			handleSuccess(){ this.$refs.table.refresh() }
		}
	}
</script>
