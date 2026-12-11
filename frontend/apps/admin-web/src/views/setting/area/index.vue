<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button type="primary" icon="el-icon-plus" @click="showAddDialog()"></el-button>
				<el-button icon="el-icon-refresh" @click="refresh"></el-button>
			</div>
			<div class="right-panel">
				<el-tag v-if="version" type="info" effect="plain">数据版本 {{ version.versionCode }}</el-tag>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :data="data" :hide-do="true" :hide-pagination="true" row-key="id" stripe
						 lazy :load="loadChildren" :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
				<el-table-column label="区域名称" prop="areaName"></el-table-column>
				<el-table-column label="区域编码" prop="areaCode"></el-table-column>
				<el-table-column label="区域级别" prop="level" align="center">
					<template #default="{row}">
						<el-tag :type="getLevelType(row.level)">
							{{ getLevelText(row.level) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="排序" prop="sort" align="center"></el-table-column>
				<el-table-column label="状态" prop="status" align="center">
					<template #default="{row}">
						<el-tag :type="row.status === 1 ? 'success' : 'danger'">
							{{ row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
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
	name: 'AreaManagement',
	mixins: [listMix],
	components: {
		saveDialog
	},
	data() {
		return {
			
			data: [],
			params: {},
			version: null
		}
	},
	mounted() {
		this.loadData()
		this.loadVersion()
	},
	methods: {
		handleSaveSuccess() {
			this.refresh()
		},
		async loadData() {
			// 只加载根节点，子级在展开时按需请求
			let res = await this.$API.system.area.list.get({ parentId: 0 })
			this.data = res.data || []
		},
		async loadChildren(row, treeNode, resolve) {
			let res = await this.$API.system.area.list.get({ parentId: row.id })
			resolve(res.data || [])
		},
		refresh() {
			this.data = []
			this.loadData()
		},
		async loadVersion() {
			const res = await this.$API.system.area.versions.get()
			this.version = (res.data || [])[0] || null
		},
		getLevelText(level) {
			const levels = {
				0: '国家',
				1: '省',
				2: '市',
				3: '区县',
				4: '乡镇'
			}
			return levels[level] || '未知'
		},
		getLevelType(level) {
			const types = {
				0: 'info',
				1: 'primary',
				2: 'success',
				3: 'warning',
				4: 'danger'
			}
			return types[level] || 'info'
		},
		async delItem(row) {
			await this.$API.system.area.delete.post({ serializableId: row.id })
			this.$message.success('删除成功')
			await this.loadData()
		}
	}
}
</script>

<style scoped>
</style>
