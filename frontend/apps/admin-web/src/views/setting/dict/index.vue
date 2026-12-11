<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button type="primary" icon="el-icon-plus" @click="showAddDialog()"></el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input class="input250" v-model="list.params.dictName" placeholder="分类名称" clearable @clear="clearSearch('dictName')"></el-input>
					<el-input class="input250" v-model="list.params.dictCode" placeholder="分类编码" clearable @clear="clearSearch('dictCode')"></el-input>
					<el-input class="input250" v-model="list.params.dictLabel" placeholder="字典标签" clearable @clear="clearSearch('dictLabel')"></el-input>
					<el-select v-model="list.params.status" placeholder="状态" clearable style="width: 110px;" @clear="clearSearch('status')">
						<el-option label="启用" :value="1"></el-option>
						<el-option label="禁用" :value="0"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="search"></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id">
				<el-table-column label="分类名称" prop="categoryName"></el-table-column>
				<el-table-column label="分类编码" prop="categoryCode"></el-table-column>
				<el-table-column label="字典标签" prop="dictLabel"></el-table-column>
				<el-table-column label="字典值" prop="dictValue"></el-table-column>
				<el-table-column label="排序" prop="sort" align="center"></el-table-column>
				<el-table-column label="状态" prop="status" align="center" >
					<template #default="{row}">
						<el-tag :type="row.status === 1 ? 'success' : 'danger'">
							{{ row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="200">
					<template #default="scope">
						<el-button type="primary" plain link @click="showEditDialog(scope.row)">编辑</el-button>
						<el-popconfirm title="确定删除吗？" @confirm="del(scope.row)">
							<template #reference>
								<el-button plain type="danger" link>删除</el-button>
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
	name: 'DictManagement',
	mixins: [listMix],
	components: {
		saveDialog
	},
	data() {
		return {
			expandAll: true,
			list: {
				apiObj: this.$API.system.dict.tree,
				params: {
					dictName: '',
					dictCode: '',
					dictLabel: '',
					status: null
				}
			}
		}
	},
	methods: {
		refresh() {
			this.$refs.table.refresh()
		},
		del(row) {
			this.$API.system.dict.delete.post({ serializableId: row.id });
			this.$message.success('删除成功')
			this.$refs.table.refresh()
		}
	}
}
</script>

<style scoped>
</style>
