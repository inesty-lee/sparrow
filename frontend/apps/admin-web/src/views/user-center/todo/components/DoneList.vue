<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-radio-group v-model="todoType" @change="handleTypeChange">
					<el-radio-button label="">全部</el-radio-button>
					<el-radio-button label="approval">审批</el-radio-button>
				</el-radio-group>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" :params="{ todoType }" row-key="id" stripe>
				<el-table-column label="类型" prop="todoTypeDesc" width="100" align="center">
					<template #default="{row}">
						<el-tag v-if="row.todoType === 'approval'" type="warning" size="small">审批</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="标题" prop="title" min-width="200">
					<template #default="{row}">
						<div class="title-cell">
							<span class="title">{{ row.title }}</span>
							<span class="summary">{{ row.summary }}</span>
						</div>
					</template>
				</el-table-column>
				<el-table-column label="发起人" prop="initiatorName" width="100" align="center"></el-table-column>
				<el-table-column label="处理结果" prop="result" width="100" align="center">
					<template #default="{row}">
						<el-tag v-if="row.status === 1" type="success" size="small">{{ row.result }}</el-tag>
						<el-tag v-else-if="row.status === 2" type="danger" size="small">{{ row.result }}</el-tag>
						<el-tag v-else type="info" size="small">{{ row.result }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="处理意见" prop="comment" min-width="150" show-overflow-tooltip>
					<template #default="{row}">
						{{ row.comment || '-' }}
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="170"></el-table-column>
				<el-table-column label="完成时间" prop="finishTime" width="170"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="100">
					<template #default="scope">
						<el-button v-if="scope.row.actionUrl" type="primary" link size="small" @click="handleView(scope.row)">查看</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
</template>

<script>
import scTable from "@/components/scTable/index.vue"

export default {
	name: 'DoneList',
	components: {
		scTable
	},
	data() {
		return {
			apiObj: this.$API.system.todo.donePage,
			todoType: ''
		}
	},
	methods: {
		handleTypeChange() {
			this.$refs.table.reload({ todoType: this.todoType })
		},
		handleView(row) {
			if (row.actionUrl) {
				this.$router.push(row.actionUrl)
			}
		},
		refresh() {
			this.$refs.table.refresh()
		}
	}
}
</script>

<style scoped>
.title-cell {
	display: flex;
	flex-direction: column;
}
.title-cell .title {
	font-weight: 500;
	color: #303133;
}
.title-cell .summary {
	font-size: 12px;
	color: #909399;
	margin-top: 4px;
}
</style>
