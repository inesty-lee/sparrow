<template>
	<el-dialog
		v-model="dialogVisible"
		:title="title"
		width="90%"
		top="5vh"
		destroy-on-close
		custom-class="detail-dialog"
	>
		<div class="detail-layout">
			<div class="detail-body">
				<div class="detail-main">
					<div class="detail-header">
						<el-descriptions :column="4" border size="default">
							<el-descriptions-item label="流程标题" label-class-name="detail-label">{{ data.title }}</el-descriptions-item>
							<el-descriptions-item label="申请人" label-class-name="detail-label">{{ data.applicantName }}</el-descriptions-item>
							<el-descriptions-item label="模板名称" label-class-name="detail-label">{{ data.templateName }}</el-descriptions-item>
							<el-descriptions-item label="状态" label-class-name="detail-label">
								<el-tag :type="getStatusType(data.status)" size="default">{{ data.statusDesc }}</el-tag>
							</el-descriptions-item>
							<el-descriptions-item label="申请时间" label-class-name="detail-label">{{ data.createTime }}</el-descriptions-item>
							<el-descriptions-item label="完成时间" label-class-name="detail-label">{{ data.finishTime || '-' }}</el-descriptions-item>
							<el-descriptions-item v-if="showParentLink && data.parentInstanceId" label="原流程" label-class-name="detail-label">
								<el-link type="primary" @click="$emit('view-parent', data.parentInstanceId)">查看原流程 (ID: {{ data.parentInstanceId }})</el-link>
							</el-descriptions-item>
						</el-descriptions>
					</div>

					<biz-data-viewer :schema="schema" :data="bizData" :column="2" />
				</div>

				<div class="detail-side">
					<div class="side-section">
						<div class="section-header">
							<span class="section-title">审批节点</span>
							<el-button v-if="showRecord" type="primary" link size="small" @click="recordVisible = true">审批记录</el-button>
						</div>
						<div class="timeline-content">
							<el-timeline v-if="data.tasks && data.tasks.length > 0">
								<el-timeline-item
									v-for="task in data.tasks"
									:key="task.id || task.nodeId"
									:type="getTaskTimelineType(task.status)"
									:hollow="task.status === 0 || task.status === -1"
									size="large"
								>
									<div class="task-card">
										<div class="task-header">
											<span class="task-name">{{ task.nodeName }}</span>
											<div class="task-tags">
												<el-tag v-if="task.nodeType === 2" size="small" type="info">抄送</el-tag>
												<el-tag v-if="task.nodeType !== 2 && task.examineMode && task.examineMode !== 1 && task.assignees && task.assignees.length > 1" size="small" type="warning">{{ task.examineModeDesc }}</el-tag>
												<el-tag v-if="task.nodeType !== 2" size="small" :type="getTaskStatusType(task.status)">{{ task.statusDesc }}</el-tag>
											</div>
										</div>
										<div v-if="task.assignees && task.assignees.length > 0" class="assignee-list">
											<div v-for="assignee in task.assignees" :key="assignee.id" class="assignee-item">
												<div class="assignee-main">
													<span class="assignee-name">{{ assignee.userName }}</span>
													<el-tag v-if="task.nodeType !== 2" size="small" :type="getAssigneeStatusType(assignee.status)">{{ assignee.statusDesc }}</el-tag>
													<span v-if="assignee.transferToName" class="transfer-info">→ {{ assignee.transferToName }}</span>
												</div>
												<div v-if="assignee.finishTime" class="assignee-time">{{ assignee.finishTime }}</div>
											</div>
										</div>
									</div>
								</el-timeline-item>
							</el-timeline>
							<el-empty v-else description="暂无审批节点" :image-size="60" />
						</div>
					</div>
				</div>
			</div>
		</div>

		<!-- 审批记录弹窗（仅在开启 showRecord 时提供入口，随详情弹窗一并渲染） -->
		<el-dialog
			v-model="recordVisible"
			title="审批记录"
			width="600px"
			destroy-on-close
			append-to-body
		>
			<div class="record-dialog-content">
				<el-timeline v-if="data.records && data.records.length > 0">
					<el-timeline-item
						v-for="record in data.records"
						:key="record.id"
						:type="getRecordTimelineType(record.action)"
						size="large"
					>
						<div class="record-card">
							<div class="record-header">
								<span class="record-node">{{ record.nodeName }}</span>
								<el-tag size="small" :type="getRecordActionType(record.action)">{{ record.actionDesc }}</el-tag>
							</div>
							<div class="record-body">
								<div class="record-user">
									<span class="record-name">{{ record.approverName }}</span>
									<span v-if="record.transferToName" class="record-transfer">→ {{ record.transferToName }}</span>
								</div>
								<div v-if="record.comment" class="record-comment">{{ record.comment }}</div>
								<div class="record-time">{{ record.createTime }}</div>
							</div>
						</div>
					</el-timeline-item>
				</el-timeline>
				<el-empty v-else description="暂无审批记录" />
			</div>
		</el-dialog>
	</el-dialog>
</template>

<script>
import BizDataViewer from '@/components/BizDataViewer/index.vue'

/**
 * 审批实例详情弹窗（流程详情 / 审批进度 通用外壳）
 * 由外部传入实例详情 data 与业务数据 schema/bizData（schema/bizData 由各页面按模板配置生成）
 * 差异点通过 props 控制：审批中心可开启"审批记录/查看原流程"，业务侧只读场景保持精简
 */
export default {
	name: 'ApprovalDetailDialog',
	components: { BizDataViewer },
	props: {
		modelValue: { type: Boolean, default: false },
		title: { type: String, default: '流程详情' },
		data: { type: Object, default: () => ({}) },
		schema: { type: Object, default: () => ({ sections: [] }) },
		bizData: { type: Object, default: () => ({}) },
		// 是否显示"审批记录"入口（审批中心流程详情开启）
		showRecord: { type: Boolean, default: false },
		// 重新发起场景是否显示"查看原流程"链接
		showParentLink: { type: Boolean, default: false }
	},
	emits: ['update:modelValue', 'view-parent'],
	data() {
		return {
			recordVisible: false
		}
	},
	computed: {
		dialogVisible: {
			get() {
				return this.modelValue
			},
			set(val) {
				this.$emit('update:modelValue', val)
			}
		}
	},
	methods: {
		getStatusType(status) {
			const map = {0: 'warning', 1: 'success', 2: 'danger', 3: 'info'}
			return map[status] || 'info'
		},
		getTaskTimelineType(status) {
			const map = { '-1': 'info', 0: 'primary', 1: 'success', 2: 'danger' }
			return map[status] || 'info'
		},
		getTaskStatusType(status) {
			const map = { '-1': 'info', 0: 'warning', 1: 'success', 2: 'danger' }
			return map[status] || 'info'
		},
		getAssigneeStatusType(status) {
			const map = {0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'warning'}
			return map[status] || 'info'
		},
		getRecordTimelineType(action) {
			const map = {1: 'primary', 2: 'danger', 3: 'warning', 4: 'info', 5: 'primary'}
			return map[action] || 'info'
		},
		getRecordActionType(action) {
			const map = {1: 'success', 2: 'danger', 3: 'warning', 4: 'info', 5: 'primary'}
			return map[action] || 'info'
		}
	}
}
</script>

<style scoped>
.detail-layout {
	display: flex;
	flex-direction: column;
	height: 75vh;
	min-height: 500px;
}
.detail-body {
	flex: 1;
	display: flex;
	gap: 20px;
	overflow: hidden;
	min-height: 0;
}
.detail-main {
	flex: 1;
	overflow-y: auto;
	background: #f8f9fa;
	border-radius: 8px;
	padding: 20px;
	display: flex;
	flex-direction: column;
}
.detail-header {
	flex-shrink: 0;
	margin-bottom: 16px;
}
.detail-header :deep(.detail-label) {
	width: 80px;
	font-weight: 500;
}
.detail-side {
	width: 420px;
	flex-shrink: 0;
	background: #fff;
	border: 1px solid #e4e7ed;
	border-radius: 8px;
	padding: 16px;
	overflow: visible;
	display: flex;
	flex-direction: column;
}
.side-section {
	flex: 1;
	display: flex;
	flex-direction: column;
	min-height: 0;
}
.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 12px;
}
.section-title {
	font-weight: 600;
	font-size: 14px;
	color: #303133;
	padding-left: 8px;
	border-left: 3px solid #409eff;
}
.side-section .timeline-content {
	flex: 1;
	overflow-y: auto;
}
.timeline-content {
	flex: 1;
}
.task-card {
	background: #f8f9fa;
	padding: 14px 16px;
	border-radius: 8px;
	border: 1px solid #ebeef5;
}
.task-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 10px;
}
.task-name {
	font-weight: 600;
	font-size: 14px;
	color: #303133;
}
.task-tags {
	display: flex;
	align-items: center;
	gap: 6px;
}
.assignee-list {
	padding-left: 4px;
}
.assignee-item {
	padding: 6px 0;
}
.assignee-main {
	display: flex;
	align-items: center;
	gap: 8px;
	flex-wrap: wrap;
}
.assignee-name {
	color: #606266;
	font-size: 13px;
	font-weight: 500;
}
.assignee-time {
	font-size: 12px;
	color: #909399;
	margin-top: 4px;
	padding-left: 4px;
}
.transfer-info {
	color: #909399;
	font-size: 12px;
}
.record-card {
	background: #f8f9fa;
	padding: 14px;
	border-radius: 8px;
	border: 1px solid #ebeef5;
}
.record-header {
	display: flex;
	align-items: center;
	gap: 10px;
	margin-bottom: 10px;
}
.record-node {
	font-weight: 600;
	font-size: 14px;
	color: #303133;
}
.record-body {
	padding-left: 4px;
}
.record-user {
	display: flex;
	align-items: center;
	gap: 10px;
	margin-bottom: 8px;
}
.record-name {
	font-size: 14px;
	color: #606266;
	font-weight: 500;
}
.record-transfer {
	color: #909399;
	font-size: 13px;
}
.record-comment {
	padding: 10px 12px;
	background: #fff;
	border-radius: 4px;
	font-size: 14px;
	color: #606266;
	margin-bottom: 8px;
	line-height: 1.5;
}
.record-time {
	font-size: 12px;
	color: #909399;
}
.record-dialog-content {
	max-height: 60vh;
	overflow-y: auto;
}
</style>

<style>
.detail-dialog .el-dialog__body {
	padding: 15px 20px;
}
</style>
