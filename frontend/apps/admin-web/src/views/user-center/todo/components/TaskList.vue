<template>
	<el-container>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" stripe @data-change="onDataChange">
				<el-table-column label="任务名称" prop="taskName"></el-table-column>
				<el-table-column label="任务类型" prop="type" align="center">
					<template #default="{row}">
						<el-tag type="info" size="small">{{ row.typeDesc }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="state" align="center">
					<template #default="{row}">
						<el-tag v-if="row.state === 0" type="warning" size="small">执行中</el-tag>
						<el-tag v-else-if="row.state === 1" type="success" size="small">完成</el-tag>
						<el-tag v-else type="danger" size="small">失败</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="进度" prop="progress" width="200">
					<template #default="{row}">
						<el-progress :percentage="row.progress || 0" :status="row.state === 1 ? 'success' : (row.state === 2 ? 'exception' : '')"></el-progress>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createDate"></el-table-column>
				<el-table-column label="完成时间" prop="endTime"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button v-if="scope.row.state === 1 && scope.row.result" type="success" link size="small" @click="handleDownload(scope.row)">下载</el-button>
						<el-popconfirm v-if="scope.row.state !== 0" title="确定删除该任务吗？" @confirm="handleDelete(scope.row)">
							<template #reference>
								<el-button type="danger" link size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
</template>

<script>
import scTable from "@/components/scTable/index.vue"

export default {
	name: 'TaskList',
	components: {
		scTable
	},
	data() {
		return {
			apiObj: this.$API.system.task.page,
			timer: null,
			hasRunningTask: false
		}
	},
	mounted() {
		this.startAutoRefresh()
	},
	beforeUnmount() {
		this.stopAutoRefresh()
	},
	methods: {
		onDataChange(data) {
			const records = Array.isArray(data) ? data : (data?.records || [])
			this.hasRunningTask = records.some(item => item.state === 0)
			if (this.hasRunningTask) {
				this.startAutoRefresh()
			} else {
				this.stopAutoRefresh()
			}
		},
		startAutoRefresh() {
			if (this.timer) return
			this.timer = setInterval(() => {
				if (this.$refs.table) {
					this.$refs.table.refresh()
				}
			}, 5000)
		},
		stopAutoRefresh() {
			if (this.timer) {
				clearInterval(this.timer)
				this.timer = null
			}
		},
		handleDownload(row) {
			if (row.result) {
				window.open(row.result, '_blank')
			}
		},
		async handleDelete(row) {
			try {
				const res = await this.$API.system.task.delete.delete(row.id)
				if (res.code === 200) {
					this.$message.success('删除成功')
					this.$refs.table.refresh()
				} else {
					this.$message.error(res.message || '删除失败')
				}
			} catch (e) {
				this.$message.error('删除失败')
			}
		},
		refresh() {
			this.$refs.table.refresh()
		}
	}
}
</script>
