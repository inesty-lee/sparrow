<template>
	<el-container class="approval-container">
		<el-main>
			<el-tabs v-model="activeTab" type="border-card"  @tab-click="handleTabChange">
				<el-tab-pane label="待我审批" name="pending">
					<div class="search-bar">
						<el-input v-model="search.pending.title" placeholder="流程标题" clearable style="width: 200px" @keyup.enter="refreshTable('pending')" />
						<el-select v-model="search.pending.bizType" placeholder="按业务模块筛选" clearable style="width: 150px; margin-left: 10px" @change="refreshTable('pending')">
						<el-option v-for="item in bizTypeList" :key="item.value" :value="item.value" :label="item.name" />
					</el-select>
						<el-button type="primary" icon="el-icon-search" style="margin-left: 10px" @click="refreshTable('pending')">搜索</el-button>
					</div>
					<scTable ref="pendingTable" :apiObj="pendingApi" :params="search.pending" row-key="id" stripe>
						<el-table-column label="流程标题" prop="title" min-width="200" show-overflow-tooltip></el-table-column>
						<el-table-column label="申请人" prop="applicantName" width="120"></el-table-column>
						<el-table-column label="业务类型" prop="bizType" width="150"></el-table-column>
						<el-table-column label="状态" width="100" align="center">
							<template #default="scope">
								<el-tag :type="getStatusType(scope.row.status)">{{ scope.row.statusDesc }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="申请时间" prop="createTime" width="170"></el-table-column>
						<el-table-column label="操作" fixed="right" width="150">
							<template #default="scope">
								<el-button v-auth="'system:wfInstance:approve'" type="primary" link @click="handleApprove(scope.row)">审批</el-button>
								<el-button type="info" link @click="handleDetail(scope.row)">详情</el-button>
							</template>
						</el-table-column>
					</scTable>
				</el-tab-pane>
				<el-tab-pane label="我发起的" name="applied">
					<div class="search-bar">
						<el-input v-model="search.applied.title" placeholder="流程标题" clearable style="width: 200px" @keyup.enter="refreshTable('applied')" />
						<el-select v-model="search.applied.bizType" placeholder="按业务模块筛选" clearable style="width: 150px; margin-left: 10px" @change="refreshTable('applied')">
						<el-option v-for="item in bizTypeList" :key="item.value" :value="item.value" :label="item.name" />
					</el-select>
						<el-select v-model="search.applied.status" placeholder="状态" clearable style="width: 120px; margin-left: 10px" @change="refreshTable('applied')">
							<el-option :value="0" label="审批中" />
							<el-option :value="1" label="已通过" />
							<el-option :value="2" label="已拒绝" />
							<el-option :value="3" label="已撤回" />
						</el-select>
						<el-button type="primary" icon="el-icon-search" style="margin-left: 10px" @click="refreshTable('applied')">搜索</el-button>
					</div>
					<scTable ref="appliedTable" :apiObj="appliedApi" :params="search.applied" row-key="id" stripe>
						<el-table-column label="流程标题" prop="title" min-width="200" show-overflow-tooltip></el-table-column>
						<el-table-column label="状态" width="100" align="center">
							<template #default="scope">
								<el-tag :type="getStatusType(scope.row.status)">{{ scope.row.statusDesc }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="申请时间" prop="createTime" width="170"></el-table-column>
						<el-table-column label="完成时间" prop="finishTime" width="170"></el-table-column>
						<el-table-column label="操作" fixed="right" width="200">
							<template #default="scope">
								<el-button type="info" link @click="handleDetail(scope.row)">详情</el-button>
								<el-popconfirm v-if="scope.row.status === 0" title="确定撤回此申请？" @confirm="handleCancel(scope.row)">
									<template #reference>
										<el-button v-auth="'system:wfInstance:cancel'" type="warning" link>撤回</el-button>
									</template>
								</el-popconfirm>
								<el-popconfirm v-if="scope.row.status === 0" title="确定催办当前审批人？" @confirm="handleUrge(scope.row)">
									<template #reference>
										<el-button type="primary" link>催办</el-button>
									</template>
								</el-popconfirm>
								<el-button v-if="scope.row.status === 2" type="primary" link @click="handleResubmit(scope.row)">重新发起</el-button>
							</template>
						</el-table-column>
					</scTable>
				</el-tab-pane>
				<el-tab-pane label="我已审批" name="approved">
					<div class="search-bar">
						<el-input v-model="search.approved.title" placeholder="流程标题" clearable style="width: 200px" @keyup.enter="refreshTable('approved')" />
						<el-input v-model="search.approved.applicantName" placeholder="申请人" clearable style="width: 120px; margin-left: 10px" @keyup.enter="refreshTable('approved')" />
						<el-select v-model="search.approved.status" placeholder="状态" clearable style="width: 120px; margin-left: 10px" @change="refreshTable('approved')">
							<el-option :value="0" label="审批中" />
							<el-option :value="1" label="已通过" />
							<el-option :value="2" label="已拒绝" />
							<el-option :value="3" label="已撤回" />
						</el-select>
						<el-button type="primary" icon="el-icon-search" style="margin-left: 10px" @click="refreshTable('approved')">搜索</el-button>
					</div>
					<scTable ref="approvedTable" :apiObj="approvedApi" :params="search.approved" row-key="id" stripe>
						<el-table-column label="流程标题" prop="title" min-width="200" show-overflow-tooltip></el-table-column>
						<el-table-column label="申请人" prop="applicantName" width="120"></el-table-column>
						<el-table-column label="状态" width="100" align="center">
							<template #default="scope">
								<el-tag :type="getStatusType(scope.row.status)">{{ scope.row.statusDesc }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="完成时间" prop="finishTime" width="170"></el-table-column>
						<el-table-column label="操作" fixed="right" width="100">
							<template #default="scope">
								<el-button type="info" link @click="handleDetail(scope.row)">详情</el-button>
							</template>
						</el-table-column>
					</scTable>
				</el-tab-pane>
				<el-tab-pane label="抄送给我" name="cc">
					<div class="search-bar">
						<el-input v-model="search.cc.title" placeholder="流程标题" clearable style="width: 200px" @keyup.enter="refreshTable('cc')" />
						<el-select v-model="search.cc.bizType" placeholder="按业务模块筛选" clearable style="width: 150px; margin-left: 10px" @change="refreshTable('cc')">
						<el-option v-for="item in bizTypeList" :key="item.value" :value="item.value" :label="item.name" />
					</el-select>
						<el-button type="primary" icon="el-icon-search" style="margin-left: 10px" @click="refreshTable('cc')">搜索</el-button>
					</div>
					<scTable ref="ccTable" :apiObj="ccApi" :params="search.cc" row-key="id" stripe>
						<el-table-column label="流程标题" prop="title" min-width="200" show-overflow-tooltip></el-table-column>
						<el-table-column label="申请人" prop="applicantName" width="120"></el-table-column>
						<el-table-column label="业务类型" prop="bizType" width="150"></el-table-column>
						<el-table-column label="状态" width="100" align="center">
							<template #default="scope">
								<el-tag :type="getStatusType(scope.row.status)">{{ scope.row.statusDesc }}</el-tag>
							</template>
						</el-table-column>
						<el-table-column label="申请时间" prop="createTime" width="170"></el-table-column>
						<el-table-column label="操作" fixed="right" width="100">
							<template #default="scope">
								<el-button type="info" link @click="handleDetail(scope.row)">详情</el-button>
							</template>
						</el-table-column>
					</scTable>
				</el-tab-pane>
			</el-tabs>
		</el-main>

		<el-dialog
			v-model="approveDialogVisible"
			title="审批操作"
			width="1200"
			destroy-on-close
			custom-class="approve-dialog"
		>
			<div class="approve-layout">
				<div class="approve-header">
					<el-descriptions :column="4"  border size="small">
						<el-descriptions-item label="流程标题">{{ currentInstance.title }}</el-descriptions-item>
						<el-descriptions-item label="申请人">{{ currentInstance.applicantName }}</el-descriptions-item>
						<el-descriptions-item label="模板名称">{{ currentInstance.templateName }}</el-descriptions-item>
						<el-descriptions-item label="申请时间">{{ currentInstance.createTime }}</el-descriptions-item>
					</el-descriptions>
				</div>

				<div class="approve-body">
					<div class="approve-main">
						<biz-data-viewer :schema="approveBizSchema" :data="approveBizData" :column="2" />
					</div>

					<div class="approve-side">
						<div class="section-title">审批操作</div>
						<el-form ref="approveFormRef" :model="approveForm" label-width="80px" size="small">
							<el-form-item label="审批动作" prop="action">
								<el-radio-group v-model="approveForm.action">
									<el-radio :value="1">通过</el-radio>
									<el-radio :value="2">拒绝</el-radio>
									<el-radio :value="3">回退</el-radio>
									<el-radio :value="4">转交</el-radio>
								</el-radio-group>
							</el-form-item>
							<el-form-item v-if="approveForm.action === 4" label="转交给" prop="transferToId">
								<el-select v-model="approveForm.transferToId" placeholder="选择用户" filterable style="width: 100%;">
									<el-option v-for="u in userList" :key="u.id" :value="u.id" :label="u.realName || u.nickname || u.user"/>
								</el-select>
							</el-form-item>
							<el-form-item label="审批意见" prop="comment">
								<el-input v-model="approveForm.comment" type="textarea" :rows="5" placeholder="请输入审批意见"/>
							</el-form-item>
						</el-form>
					</div>
				</div>
			</div>
			<template #footer>
				<el-button @click="approveDialogVisible = false">取消</el-button>
				<el-button type="primary" :loading="approveLoading" @click="submitApprove">提交</el-button>
			</template>
		</el-dialog>

		<approval-detail-dialog
			v-model="detailDialogVisible"
			title="流程详情"
			:data="detailData"
			:schema="detailBizSchema"
			:biz-data="detailBizData"
			show-record
			show-parent-link
			@view-parent="viewParentInstance"
		/>

		<el-dialog
			v-model="resubmitDialogVisible"
			title="重新发起申请"
			width="600px"
			destroy-on-close
		>
			<el-form ref="resubmitFormRef" :model="resubmitForm" label-width="100px">
				<el-form-item label="原流程标题">
					<span>{{ resubmitOriginalTitle }}</span>
				</el-form-item>
				<el-form-item label="新流程标题" prop="title">
					<el-input v-model="resubmitForm.title" placeholder="不填则使用原标题" />
				</el-form-item>
				<el-form-item label="备注">
					<span>重新发起将创建新的审批流程，原流程记录保留供查看</span>
				</el-form-item>
			</el-form>
			<template #footer>
			<el-button @click="resubmitDialogVisible = false">取消</el-button>
			<el-button type="primary" :loading="resubmitLoading" @click="submitResubmit">确认重新发起</el-button>
		</template>
	</el-dialog>
</el-container>
</template>

<script>
import scFormRender from '@/components/scFormDesigner/render.vue'
import BizDataViewer from '@/components/BizDataViewer/index.vue'
import ApprovalDetailDialog from '@/components/ApprovalDetailDialog.vue'

export default {
	name: 'workflowApproval',
	components: { scFormRender, BizDataViewer, ApprovalDetailDialog },
	data() {
		return {
			activeTab: 'pending',
			pendingApi: null,
			appliedApi: null,
			approvedApi: null,
			ccApi: null,
			search: {
				pending: { title: '', bizType: '' },
				applied: { title: '', bizType: '', status: '' },
				approved: { title: '', applicantName: '', status: '' },
				cc: { title: '', bizType: '' }
			},
			bizTypeList: [],
			approveDialogVisible: false,
			approveLoading: false,
			currentInstance: {},
			approveForm: {
				instanceId: null,
				action: 1,
				comment: '',
				transferToId: null
			},
			userList: [],
			detailDialogVisible: false,
			detailData: {},
			resubmitDialogVisible: false,
			resubmitLoading: false,
			resubmitOriginalTitle: '',
			resubmitForm: {
				instanceId: null,
				title: ''
			}
		}
	},
	created() {
		this.pendingApi = this.$API.workflow.workflow.instance.myPending
		this.appliedApi = this.$API.workflow.workflow.instance.myApplied
		this.approvedApi = this.$API.workflow.workflow.instance.myApproved
		this.ccApi = this.$API.workflow.workflow.instance.myCc
		this.loadUsers()
		this.loadBizTypes()
	},
	computed: {
		// 审批弹窗业务数据 schema
		approveBizSchema() {
			return this.buildBizSchema(this.currentInstance)
		},
		// 审批弹窗业务数据
		approveBizData() {
			return this.buildBizData(this.currentInstance)
		},
		// 详情弹窗业务数据 schema
		detailBizSchema() {
			return this.buildBizSchema(this.detailData)
		},
		// 详情弹窗业务数据
		detailBizData() {
			return this.buildBizData(this.detailData)
		}
	},
	methods: {
		async loadBizTypes() {
			try {
				const res = await this.$API.workflow.workflow.bizField.modules.get()
				// 审批筛选选项取已接入审批字段目录的业务模块（如 contract），用于只看某模块的审批
				this.bizTypeList = res.data || []
			} catch (e) {
				console.error(e)
			}
		},
		refreshTable(tab) {
			const getFilterParams = (params) => {
				const result = {}
				Object.keys(params).forEach(key => {
					if (params[key] !== '' && params[key] !== null && params[key] !== undefined) {
						result[key] = params[key]
					}
				})
				return result
			}

			if (tab === 'pending' && this.$refs.pendingTable) {
				this.$refs.pendingTable.reload(getFilterParams(this.search.pending))
			} else if (tab === 'applied' && this.$refs.appliedTable) {
				this.$refs.appliedTable.reload(getFilterParams(this.search.applied))
			} else if (tab === 'approved' && this.$refs.approvedTable) {
				this.$refs.approvedTable.reload(getFilterParams(this.search.approved))
			} else if (tab === 'cc' && this.$refs.ccTable) {
				this.$refs.ccTable.reload(getFilterParams(this.search.cc))
			}
		},
		async loadUsers() {
			try {
				const res = await this.$API.system.user.page.get({pageSize: 1000})
				this.userList = res.data?.records || res.data?.rows || []
			} catch (e) {
				console.error(e)
			}
		},
		handleTabChange(tab) {
			this.$nextTick(() => {
				if (tab === 'pending' && this.$refs.pendingTable) {
					this.$refs.pendingTable.refresh()
				} else if (tab === 'applied' && this.$refs.appliedTable) {
					this.$refs.appliedTable.refresh()
				} else if (tab === 'approved' && this.$refs.approvedTable) {
					this.$refs.approvedTable.refresh()
				}
			})
		},
		async handleApprove(row) {
			try {
				const res = await this.$API.workflow.workflow.instance.detail.get(row.id)
				this.currentInstance = res.data || {}
				this.approveForm = {
					instanceId: row.id,
					action: 1,
					comment: '',
					transferToId: null
				}
				await this.fillAttachmentIds(this.currentInstance)
				this.approveDialogVisible = true
			} catch (e) {
				this.$message.error(e.message || '获取详情失败')
			}
		},
		async submitApprove() {
			if (this.approveForm.action === 4 && !this.approveForm.transferToId) {
				this.$message.warning('请选择转交目标用户')
				return
			}
			try {
				this.approveLoading = true
				await this.$API.workflow.workflow.instance.approve.post(this.approveForm)
				this.$message.success('审批成功')
				this.approveDialogVisible = false
				this.$refs.pendingTable?.refresh()
			} catch (e) {
				this.$message.error(e.message || '审批失败')
			} finally {
				this.approveLoading = false
			}
		},
		async handleCancel(row) {
			try {
				await this.$API.workflow.workflow.instance.cancel.post(row.id)
				this.$message.success('撤回成功')
				this.$refs.appliedTable?.refresh()
			} catch (e) {
				this.$message.error(e.message || '撤回失败')
			}
		},
		async handleUrge(row) {
			try {
				await this.$API.workflow.workflow.instance.urge.post(row.id)
				this.$message.success('催办成功，已通知审批人')
			} catch (e) {
				this.$message.error(e.message || '催办失败')
			}
		},
		async handleDetail(row) {
			try {
				const res = await this.$API.workflow.workflow.instance.detail.get(row.id)
				this.detailData = res.data || {}
				await this.fillAttachmentIds(this.detailData)
				this.detailDialogVisible = true
			} catch (e) {
				this.$message.error(e.message || '获取详情失败')
			}
		},
		handleResubmit(row) {
			this.resubmitOriginalTitle = row.title
			this.resubmitForm = {
				instanceId: row.id,
				title: ''
			}
			this.resubmitDialogVisible = true
		},
		async submitResubmit() {
			try {
				this.resubmitLoading = true
				const res = await this.$API.workflow.workflow.instance.resubmit.post(this.resubmitForm)
				this.$message.success('重新发起成功，新流程ID: ' + res.data)
				this.resubmitDialogVisible = false
				this.$refs.appliedTable?.refresh()
			} catch (e) {
				this.$message.error(e.message || '重新发起失败')
			} finally {
				this.resubmitLoading = false
			}
		},
		async viewParentInstance(parentInstanceId) {
			try {
				const res = await this.$API.workflow.workflow.instance.detail.get(parentInstanceId)
				this.detailData = res.data || {}
				await this.fillAttachmentIds(this.detailData)
			} catch (e) {
				this.$message.error(e.message || '获取原流程详情失败')
			}
		},
		parseFormSchema(schema) {
			if (!schema) return { fields: [] }
			try {
				return JSON.parse(schema)
			} catch (e) {
				return { fields: [] }
			}
		},
		parseFormData(data) {
			if (!data) return {}
			if (typeof data === 'string') {
				try {
					return JSON.parse(data)
				} catch (e) {
					return {}
				}
			}
			return data
		},
		/**
		 * 解析业务展示字段配置
		 */
		parseBizDisplaySchema(data) {
			if (!data) return null
			if (typeof data === 'string') {
				try {
					return JSON.parse(data)
				} catch (e) {
					return null
				}
			}
			return data
		},
		/**
		 * 补齐审批详情/处理页的附件ID
		 * 附件预览必须有附件ID；若实例 formData 里缺模板配置的附件ID字段（如 contractFiles），
		 * 则按 bizType+bizId 实时回查业务快照补齐（兼容历史单据、后端补全未生效等情况）。
		 */
		async fillAttachmentIds(instance) {
			if (!instance || !instance.bizType || !instance.bizId) return
			const formData = this.parseFormData(instance.formData)
			const schema = this.parseBizDisplaySchema(instance.bizDisplaySchema)
			if (!formData || !schema) return
			// 收集模板配置了但当前数据缺失的附件ID字段
			const missingKeys = []
			;(schema.sections || []).forEach(section => {
				;(section.fields || []).forEach(field => {
					if ((field.type === 'file' || field.type === 'image') && field.fileIdField) {
						const val = formData[field.fileIdField]
						if (val === undefined || val === null || val === '') missingKeys.push(field.fileIdField)
					}
				})
			})
			if (missingKeys.length === 0) return
			try {
				const res = await this.$API.workflow.workflow.bizField.snapshot.get({
					bizType: instance.bizType,
					bizId: instance.bizId
				})
				const snap = res.data || {}
				let changed = false
				missingKeys.forEach(key => {
					if (snap[key] !== undefined && snap[key] !== null && snap[key] !== '') {
						formData[key] = snap[key]
						changed = true
					}
				})
				if (changed) instance.formData = JSON.stringify(formData)
			} catch (e) {
				// 未接入字段目录提供者的业务忽略
			}
		},
		/**
		 * 构建业务展示 schema（供 BizDataViewer 使用）
		 * 优先级：bizDisplaySchema > formSchema > 从 formData 自动生成
		 */
		buildBizSchema(instance) {
			const formData = this.parseFormData(instance.formData)
			if (!formData || Object.keys(formData).length === 0) return { sections: [] }

			const htmlFields = ['contractContent', 'content', 'description', 'remark', 'summary']
			const fileFields = ['contractFiles', 'files', 'attachments', 'file', 'fileList']

			// 优先使用 bizDisplaySchema
			const bizSchema = this.parseBizDisplaySchema(instance.bizDisplaySchema)
			if (bizSchema && Array.isArray(bizSchema.sections)) {
				const schema = JSON.parse(JSON.stringify(bizSchema))
				schema.sections.forEach(section => {
					(section.fields || []).forEach(field => {
						if ((!field.type || field.type === 'text') && htmlFields.includes(field.field)) {
							field.type = 'html'
						}
					})
				})
				return { sections: schema.sections }
			}

			// 其次使用 formSchema（菜单发起审批）
			const formSchema = this.parseFormSchema(instance.formSchema)
			if (formSchema && formSchema.fields && formSchema.fields.length > 0) {
				return { sections: [{ title: '', fields: formSchema.fields.map(f => ({
					field: f.field,
					label: f.label,
					// 上传控件存的是 [{id,name,url}]，交给 BizDataViewer 以文件方式渲染，可点击预览
					type: f.type === 'upload' ? 'file' : 'text',
					span: 1
				})) }] }
			}

			// 没有 schema，从 formData 自动生成
			return { sections: [{ title: '', fields: Object.keys(formData).filter(k => k !== 'id').map(k => {
				let type = 'text'
				if (fileFields.includes(k)) type = 'file'
				else if (htmlFields.includes(k)) type = 'html'
				return { field: k, label: k, type, span: 1 }
			}) }] }
		},
		/**
		 * 构建业务展示数据（供 BizDataViewer 使用）
		 * formSchema 模式下需预处理选项值为 label
		 */
		buildBizData(instance) {
			const formData = this.parseFormData(instance.formData)
			if (!formData) return {}

			// bizDisplaySchema 模式：直接返回原始数据，BizDataViewer 处理
			const bizSchema = this.parseBizDisplaySchema(instance.bizDisplaySchema)
			if (bizSchema) return formData

			// formSchema 模式：预处理 select/radio/checkbox 选项值
			const formSchema = this.parseFormSchema(instance.formSchema)
			if (formSchema && formSchema.fields) {
				const processed = {}
				for (const field of formSchema.fields) {
					const value = formData[field.field]
					if (value === null || value === undefined || value === '') continue
					if (field.type === 'select' || field.type === 'radio') {
						const opt = (field.options || []).find(o => o.value === value)
						processed[field.field] = opt ? opt.label : value
					} else if (field.type === 'checkbox' && Array.isArray(value)) {
						processed[field.field] = value.map(v => {
							const opt = (field.options || []).find(o => o.value === v)
							return opt ? opt.label : v
						}).join(', ')
					} else if (Array.isArray(value) && field.type !== 'upload') {
						// upload 字段保留原始对象数组（含附件ID/URL），交给 BizDataViewer 渲染为可点击附件
						processed[field.field] = value.map(v => v.name || v).join(', ')
					} else {
						processed[field.field] = value
					}
				}
				return processed
			}

			return formData
		},
		getStatusType(status) {
			const map = {0: 'warning', 1: 'success', 2: 'danger', 3: 'info'}
			return map[status] || 'info'
		}
	}
}
</script>

<style scoped>

.search-bar {
	padding: 10px 15px;
	background: #fff;
	border-bottom: 1px solid #ebeef5;
	display: flex;
	align-items: center;
	flex-wrap: wrap;
	gap: 5px;
}
.approval-container :deep(.el-tabs__content) {
	flex: 1;
	overflow: hidden;
}
.approval-container :deep(.el-tab-pane) {
	height: 100%;
}
.approval-container :deep(.scTable) {
	height: 100% !important;
}
.approval-container :deep(.scTable-table) {
	height: calc(100% - 50px) !important;
}
.approval-container :deep(.scTable-page) {
	height: 50px !important;
	display: flex !important;
	align-items: center;
	justify-content: space-between;
	background: #fff;
}

.section-title {
	font-weight: 600;
	font-size: 14px;
	color: #303133;
	padding-left: 8px;
	border-left: 3px solid #409eff;
}

.approve-layout {
	display: flex;
	flex-direction: column;
	height: 550px;
}
.approve-header {
	flex-shrink: 0;
	margin-bottom: 15px;
}
.approve-body {
	flex: 1;
	display: flex;
	gap: 20px;
	overflow: hidden;
}
.approve-main {
	flex: 1;
	overflow-y: auto;
	background: #f8f9fa;
	border-radius: 8px;
	padding: 15px;
}
.approve-side {
	width: 320px;
	flex-shrink: 0;
	background: #fff;
	border: 1px solid #e4e7ed;
	border-radius: 8px;
	padding: 15px;
	overflow-y: auto;
}
</style>

<style>
.approve-dialog .el-dialog__body {
	padding: 15px 20px;
}
</style>
