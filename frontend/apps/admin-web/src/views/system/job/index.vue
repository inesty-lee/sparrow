<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-input v-model="search.jobName" placeholder="任务名称" clearable style="width: 200px; margin-right: 10px;" @keyup.enter="handleSearch" />
				<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
			</div>
			<div class="right-panel">
				<el-button v-auth="'system:job:add'" type="primary" icon="el-icon-plus" @click="handleAdd">新增任务</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" :params="search" row-key="id" stripe>
				<el-table-column label="任务名称" prop="jobName" min-width="150" show-overflow-tooltip></el-table-column>
				<el-table-column label="处理器" prop="handlerName" min-width="160" show-overflow-tooltip></el-table-column>
				<el-table-column label="cron 表达式" prop="cron" width="140"></el-table-column>
				<el-table-column label="下次执行" prop="nextFireTime" width="160"></el-table-column>
				<el-table-column label="状态" width="90" align="center">
					<template #default="scope">
						<el-switch
							v-if="hasPerm('system:job:update')"
							v-model="scope.row.status"
							:active-value="1"
							:inactive-value="0"
							@change="handleStateChange(scope.row)"
						/>
						<el-tag v-else :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
							{{ scope.row.status === 1 ? '运行中' : '已停止' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="260">
					<template #default="scope">
						<el-button type="primary" link @click="handleLogs(scope.row)">日志</el-button>
						<el-popconfirm v-auth="'system:job:run'" title="确定立即执行一次该任务？" @confirm="handleRun(scope.row)">
							<template #reference>
								<el-button type="success" link>执行一次</el-button>
							</template>
						</el-popconfirm>
						<el-button v-auth="'system:job:update'" type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
						<el-popconfirm v-auth="'system:job:delete'" title="确定删除此任务？" @confirm="handleDelete(scope.row)">
							<template #reference>
								<el-button type="danger" link>删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>

		<!-- 新增/编辑 -->
		<el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
			<el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
				<el-form-item label="任务名称" prop="jobName">
					<el-input v-model="form.jobName" placeholder="请输入任务名称" />
				</el-form-item>
				<el-form-item label="任务处理器" prop="handlerName">
					<el-select v-model="form.handlerName" placeholder="请选择任务处理器" :loading="handlersLoading" style="width: 100%">
						<el-option v-for="h in handlers" :key="h.value" :label="h.name" :value="h.value"></el-option>
					</el-select>
					<div class="form-tip">下拉选项来自系统中实现 SysJobHandler 接口的处理器</div>
				</el-form-item>
				<el-form-item label="cron 表达式" prop="cron">
					<sc-cron v-model="form.cron" placeholder="请输入或生成 Cron 定时规则" clearable></sc-cron>
				</el-form-item>
				<el-form-item label="任务参数" prop="param">
					<el-input v-model="form.param" type="textarea" :rows="2" placeholder="选填，传入处理器的参数" />
				</el-form-item>
				<el-form-item label="备注" prop="remark">
					<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="dialogVisible = false">取消</el-button>
				<el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
			</template>
		</el-dialog>

		<!-- 执行日志 -->
		<el-dialog v-model="logDialogVisible" :title="'执行日志 - ' + logJobName" width="900px" destroy-on-close>
			<el-table :data="logList" v-loading="logLoading" stripe>
				<el-table-column label="开始时间" prop="startTime" width="170"></el-table-column>
				<el-table-column label="耗时(ms)" prop="duration" width="100" align="center"></el-table-column>
				<el-table-column label="结果" width="80" align="center">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
							{{ scope.row.status === 1 ? '成功' : '失败' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="执行结果" prop="result" min-width="150" show-overflow-tooltip></el-table-column>
				<el-table-column label="异常信息" prop="error" min-width="200" show-overflow-tooltip></el-table-column>
			</el-table>
			<el-pagination
				style="margin-top: 12px; justify-content: flex-end;"
				:current-page="logPage"
				:page-size="logPageSize"
				:total="logTotal"
				layout="total, prev, pager, next"
				@current-change="handleLogPageChange"
			/>
		</el-dialog>
	</el-container>
</template>

<script>
import { permission as hasPerm } from '@/utils/permission'
import scCron from '@/components/scCron'
export default {
	name: 'SysJob',
	components: {
		scCron
	},
	data() {
		return {
			apiObj: null,
			search: { jobName: '' },
			dialogVisible: false,
			dialogTitle: '新增任务',
			submitLoading: false,
			handlers: [],
			handlersLoading: false,
			form: { id: null, jobName: '', handlerName: '', cron: '', param: '', remark: '' },
			rules: {
				jobName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
				handlerName: [{ required: true, message: '请选择任务处理器', trigger: 'change' }],
				cron: [{ required: true, message: '请输入 cron 表达式', trigger: 'blur' }]
			},
			logDialogVisible: false,
			logJobId: null,
			logJobName: '',
			logList: [],
			logLoading: false,
			logPage: 1,
			logPageSize: 10,
			logTotal: 0
		}
	},
	created() {
		this.apiObj = this.$API.system.job.page
		this.loadHandlers()
	},
	methods: {
		hasPerm,
		handleSearch() {
			this.$refs.table.refresh()
		},
		async loadHandlers() {
			try {
				const res = await this.$API.system.job.handlers.get()
				this.handlers = res.data || []
			} catch (e) {
				console.error('获取处理器列表失败:', e)
			}
		},
		handleAdd() {
			this.dialogTitle = '新增任务'
			this.form = { id: null, jobName: '', handlerName: '', cron: '', param: '', remark: '' }
			this.dialogVisible = true
		},
		async handleEdit(row) {
			this.dialogTitle = '编辑任务'
			this.form = { id: row.id, jobName: row.jobName, handlerName: row.handlerName, cron: row.cron, param: row.param, remark: row.remark }
			this.dialogVisible = true
		},
		async handleSubmit() {
			try {
				await this.$refs.formRef.validate()
				this.submitLoading = true
				if (this.form.id) {
					await this.$API.system.job.update.post(this.form)
				} else {
					await this.$API.system.job.save.post(this.form)
				}
				this.$message.success('保存成功')
				this.dialogVisible = false
				this.$refs.table.refresh()
			} catch (e) {
				if (e !== false) {
					this.$message.error(e.message || '保存失败')
				}
			} finally {
				this.submitLoading = false
			}
		},
		async handleStateChange(row) {
			try {
				await this.$API.system.job.state.post(row.id, row.status)
				this.$message.success(row.status === 1 ? '已启用' : '已停止')
			} catch (e) {
				row.status = row.status === 1 ? 0 : 1
				this.$message.error(e.message || '操作失败')
			}
		},
		async handleRun(row) {
			try {
				await this.$API.system.job.run.post(row.id)
				this.$message.success('已触发执行，请稍后查看日志')
			} catch (e) {
				this.$message.error(e.message || '触发失败')
			}
		},
		async handleDelete(row) {
			try {
				await this.$API.system.job.delete.delete(row.id)
				this.$message.success('删除成功')
				this.$refs.table.refresh()
			} catch (e) {
				this.$message.error(e.message || '删除失败')
			}
		},
		handleLogs(row) {
			this.logJobId = row.id
			this.logJobName = row.jobName
			this.logDialogVisible = true
			this.logPage = 1
			this.loadLogs()
		},
		async loadLogs() {
			this.logLoading = true
			try {
				const res = await this.$API.system.job.logs.get({ jobId: this.logJobId, pageNumber: this.logPage, pageSize: this.logPageSize })
				this.logList = res.data.records || []
				this.logTotal = res.data.totalRow || 0
			} catch (e) {
				this.$message.error(e.message || '获取日志失败')
			} finally {
				this.logLoading = false
			}
		},
		handleLogPageChange(page) {
			this.logPage = page
			this.loadLogs()
		}
	}
}
</script>

<style scoped>
.form-tip {
	display: flex;
	align-items: center;
	gap: 4px;
	font-size: 12px;
	color: #8a8f99;
	line-height: 1.6;
	margin-top: 4px;
	width: 100%;
}
</style>
