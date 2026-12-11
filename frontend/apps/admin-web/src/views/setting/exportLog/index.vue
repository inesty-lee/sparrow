<template>
	<el-container>
		<el-header>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-select v-model="search.exportType" placeholder="导出类型" clearable style="width: 150px; margin-right: 10px;">
						<el-option label="用户数据" value="user"></el-option>
						<el-option label="订单数据" value="order"></el-option>
					</el-select>
					<el-select v-model="search.status" placeholder="状态" clearable style="width: 120px; margin-right: 10px;">
						<el-option label="进行中" :value="0"></el-option>
						<el-option label="成功" :value="1"></el-option>
						<el-option label="失败" :value="2"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
					<el-button icon="el-icon-refresh" @click="resetSearch">重置</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" :params="search" row-key="id" stripe>
				<el-table-column label="导出名称" prop="exportName" min-width="150"></el-table-column>
				<el-table-column label="导出类型" prop="exportType" width="100" align="center">
					<template #default="{row}">
						<el-tag v-if="row.exportType === 'user'" type="primary" size="small">用户数据</el-tag>
						<el-tag v-else type="info" size="small">{{ row.exportType }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="文件名" prop="fileName" min-width="200" show-overflow-tooltip></el-table-column>
				<el-table-column label="文件大小" prop="fileSizeStr" width="100" align="center"></el-table-column>
				<el-table-column label="行数" prop="rowCount" width="80" align="center"></el-table-column>
				<el-table-column label="状态" prop="status" width="100" align="center">
					<template #default="{row}">
						<el-tag v-if="row.status === 0" type="warning" size="small">进行中</el-tag>
						<el-tag v-else-if="row.status === 1" type="success" size="small">成功</el-tag>
						<el-tag v-else type="danger" size="small">失败</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="耗时" prop="costTime" width="100" align="center">
					<template #default="{row}">
						{{ row.costTime ? row.costTime + 'ms' : '-' }}
					</template>
				</el-table-column>
				<el-table-column label="导出人" prop="exporterName" width="100" align="center"></el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="170"></el-table-column>
				<el-table-column label="完成时间" prop="finishTime" width="170"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button v-if="scope.row.status === 1 && scope.row.attachmentId" type="primary" link size="small" @click="handleDownload(scope.row)">下载</el-button>
						<el-button v-if="scope.row.status === 2" type="warning" link size="small" @click="showError(scope.row)">错误</el-button>
						<el-popconfirm title="确定删除该记录吗？" @confirm="handleDelete(scope.row)">
							<template #reference>
								<el-button v-auth="'system:exportLog:delete'" type="danger" link size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="errorDialog.visible" title="错误信息" width="500px">
		<el-input v-model="errorDialog.errorMsg" type="textarea" :rows="5" readonly></el-input>
	</el-dialog>
</template>

<script>
import scTable from "@/components/scTable/index.vue"

export default {
	name: 'ExportLog',
	components: {
		scTable
	},
	data() {
		return {
			apiObj: this.$API.system.exportLog.page,
			search: {
				exportType: '',
				status: null
			},
			errorDialog: {
				visible: false,
				errorMsg: ''
			}
		}
	},
	methods: {
		handleSearch() {
			this.$refs.table.reload(this.search)
		},
		resetSearch() {
			this.search = {
				exportType: '',
				status: null
			}
			this.$refs.table.reload(this.search)
		},
		handleDownload(row) {
			if (row.attachmentId) {
				window.open(this.$TOOL.file.viewFile(row.attachmentId), '_blank')
			}
		},
		showError(row) {
			this.errorDialog.errorMsg = row.errorMsg || '无错误信息'
			this.errorDialog.visible = true
		},
		async handleDelete(row) {
			try {
				const res = await this.$API.system.exportLog.delete.delete(row.id)
				if (res.code === 200) {
					this.$message.success('删除成功')
					this.$refs.table.refresh()
				} else {
					this.$message.error(res.message || '删除失败')
				}
			} catch (e) {
				this.$message.error('删除失败')
			}
		}
	}
}
</script>

<style scoped>
.right-panel {
	display: flex;
	align-items: center;
	justify-content: flex-end;
}
.right-panel-search {
	display: flex;
	align-items: center;
}
</style>
