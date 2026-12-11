<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button type="primary" icon="el-icon-plus" @click="showAddDialog()"></el-button>
				<el-button icon="el-icon-refresh" @click="refresh"></el-button>
			</div>
			<div class="right-panel">
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :data="treeData" :hide-do="true" :hide-pagination="true" row-key="id" :default-expand-all="expandAll" stripe>
				<el-table-column label="部门名称" prop="deptName" width="180"></el-table-column>
				<el-table-column label="简称" prop="deptShortName" width="80"></el-table-column>
				<el-table-column label="部门编码" prop="deptCode" width="100"></el-table-column>
				<el-table-column label="类型" prop="deptType" width="80" align="center">
					<template #default="{row}">
						<el-tag v-if="row.deptType === 1" type="info" size="small">行政</el-tag>
						<el-tag v-else-if="row.deptType === 2" type="primary" size="small">业务</el-tag>
						<el-tag v-else-if="row.deptType === 3" type="warning" size="small">项目</el-tag>
						<el-tag v-else-if="row.deptType === 4" type="success" size="small">分公司</el-tag>
						<el-tag v-else-if="row.deptType === 5" type="danger" size="small">子公司</el-tag>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="层级" prop="deptLevel" width="70" align="center">
					<template #default="{row}">
						<span v-if="row.deptLevel === 1">总部</span>
						<span v-else-if="row.deptLevel === 2">中心</span>
						<span v-else-if="row.deptLevel === 3">部门</span>
						<span v-else-if="row.deptLevel === 4">小组</span>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="负责人" prop="leaderName" width="80"></el-table-column>
				<el-table-column label="联系电话" prop="phone" width="120"></el-table-column>
				<el-table-column label="排序" prop="sort" width="60" align="center"></el-table-column>
				<el-table-column label="状态" prop="status" width="80" align="center">
					<template #default="{row}">
						<el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
							{{ row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="160">
					<template #default="scope">
						<el-button type="primary" link size="small" @click="showEditDialog(scope.row)">编辑</el-button>
						<el-popconfirm title="确定删除吗？" @confirm="delItem(scope.row)">
							<template #reference>
								<el-button type="danger" link size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSaveDeptSuccess" @closed="dialog.save=false"></save-dialog>
</template>

<script>
import saveDialog from './save'
import listMix from '@/mixins/listMix'

export default {
	name: 'DeptManagement',
	mixins: [listMix],
	components: {
		saveDialog
	},
	data() {
		return {
			expandAll: true,
			treeData: [],
			params: {},
			list: {
				apiObj: this.$API.system.dept.tree,

			}
		}
	},
	mounted() {
		this.loadData()
	},
	methods: {
		async loadData() {
			let res = await this.$API.system.dept.tree.get(this.params)
			this.treeData = res.data
		},
		handleSaveDeptSuccess() {
			this.loadData()
		},
		refresh() {
			this.loadData()
		},
		async delItem(row) {
			await this.$API.system.dept.delete.post({ serializableId: row.id })
			await this.loadData()
			this.$message.success('删除成功')
		}
	}
}
</script>

<style scoped>
</style>
