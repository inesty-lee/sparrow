<template>
	<div class="flow-content">
		<el-steps :active="currentStep" finish-status="success" simple style="margin-bottom: 20px;">
			<el-step title="选择流程" />
			<el-step title="填写表单" v-if="mode === 'menu' && showFormStep" />
			<el-step title="选择审批人" />
			<el-step title="确认提交" />
		</el-steps>

		<!-- 步骤1：选择流程 -->
		<div v-show="currentStep === 0" class="step-content">
			<div class="template-list">
				<div 
					v-for="tpl in templateList" 
					:key="tpl.id"
					class="template-card"
					:class="{ active: selectedTemplate?.id === tpl.id }"
					@click="handleSelectTemplate(tpl)"
				>
					<div class="template-icon">
						<el-icon size="32"><Document /></el-icon>
					</div>
					<div class="template-info">
						<div class="template-name">{{ tpl.name }}</div>
						<div class="template-desc">{{ tpl.description || '暂无描述' }}</div>
						<div class="template-tags">
							<el-tag v-if="tpl.formSchema" type="success" size="small">表单</el-tag>
							<el-tag v-if="tpl.bizDisplaySchema" type="warning" size="small">业务字段</el-tag>
							<el-tag v-if="tpl.processDefinition" type="primary" size="small">流程</el-tag>
						</div>
					</div>
					<div class="template-preview-btn">
						<el-button 
							v-if="tpl.processDefinition" 
							type="primary" 
							link 
							size="small"
							@click.stop="handlePreviewFlow(tpl)"
						>
							查看流程
						</el-button>
					</div>
				</div>
				<el-empty v-if="!templateList.length" description="暂无可用的流程模板" />
			</div>
			<div class="step-actions">
				<el-button type="primary" :disabled="!selectedTemplate" @click="handleNextStep1">下一步</el-button>
			</div>
		</div>

		<!-- 步骤2：填写表单（菜单模式） -->
		<div v-show="currentStep === 1 && mode === 'menu' && showFormStep" class="step-content">
			<el-row :gutter="20">
				<el-col :span="14">
					<el-card shadow="never" class="form-card">
						<template #header>
							<div class="card-header">
								<span>{{ selectedTemplate?.name }} - 表单填写</span>
							</div>
						</template>
						<sc-form-render 
							v-if="formSchema" 
							ref="formRenderRef"
							:schema="formSchema" 
							:model="formData"
						/>
						<el-empty v-if="!formSchema" description="该流程未配置表单" />
					</el-card>
				</el-col>
				<el-col :span="10">
					<el-card shadow="never" class="flow-card">
						<template #header>
							<div class="card-header">
								<span>流程预览</span>
							</div>
						</template>
						<workflow-preview 
							:process-definition="processDefinition" 
							:resolved-approvers="resolvedApprovers"
						/>
					</el-card>
				</el-col>
			</el-row>
			<div class="step-actions">
				<el-button @click="currentStep = 0">上一步</el-button>
				<el-button type="primary" @click="handleNextStep2">下一步</el-button>
			</div>
		</div>

		<!-- 步骤2/3：选择审批人 -->
		<div v-show="currentStep === selectApproverStep" class="step-content">
			<el-card shadow="never" v-if="selfSelectNodes.length > 0">
				<template #header>
					<div class="card-header">
						<span>选择审批人</span>
						<el-tag type="warning" size="small">以下节点需要您选择审批人</el-tag>
					</div>
				</template>
				<el-form label-width="120px">
					<el-form-item 
						v-for="node in selfSelectNodes" 
						:key="node.nodeId"
						:label="node.nodeName"
						required
					>
						<el-select 
							v-model="selectedApprovers[node.nodeId]" 
							:multiple="node.examineMode !== 3"
							filterable
							placeholder="请选择审批人"
							style="width: 100%"
						>
							<el-option 
								v-for="u in userList" 
								:key="u.id" 
								:value="u.id" 
								:label="u.realName || u.nickname || u.user"
							/>
						</el-select>
						<div class="node-tip">
							<el-icon><InfoFilled /></el-icon>
							<span>{{ getNodeSelectTip(node) }}</span>
						</div>
					</el-form-item>
				</el-form>
			</el-card>
			<el-card shadow="never" v-else>
				<el-result icon="success" title="无需选择审批人" sub-title="当前流程所有审批节点已预设审批人">
					<template #extra>
						<el-button type="primary" @click="currentStep = confirmStep">下一步</el-button>
					</template>
				</el-result>
			</el-card>
			<div class="step-actions" v-if="selfSelectNodes.length > 0">
				<el-button @click="currentStep = mode === 'menu' && showFormStep ? 1 : 0">上一步</el-button>
				<el-button type="primary" @click="handleNextStep3">下一步</el-button>
			</div>
		</div>

		<!-- 步骤3/4：确认提交 -->
		<div v-show="currentStep === confirmStep" class="step-content">
			<el-row :gutter="20">
				<el-col :span="18">
					<el-card shadow="never">
						<template #header>
							<div class="card-header">
								<span>确认提交</span>
							</div>
						</template>
						<el-form label-width="100px">
							<el-form-item label="流程模板">
								<el-input :model-value="selectedTemplate?.name" disabled />
							</el-form-item>
							<el-form-item label="流程标题">
								<el-input v-model="submitTitle" placeholder="请输入流程标题（如：张三的请假申请）" />
							</el-form-item>
						</el-form>
						
						<!-- 业务数据预览 -->
						<el-divider content-position="left" v-if="mode === 'business' && hasBizData">业务数据</el-divider>
						<biz-data-viewer v-if="mode === 'business' && hasBizData" :schema="bizPreviewSchema" :data="bizPreviewData" :column="2" />

						<!-- 表单数据预览 -->
						<el-divider content-position="left" v-if="mode === 'menu' && hasFormData">表单数据预览</el-divider>
						<biz-data-viewer v-if="mode === 'menu' && hasFormData" :schema="formPreviewSchema" :data="formPreviewData" :column="2" />

						<!-- 自选审批人预览 -->
						<div v-if="selfSelectNodes.length > 0">
							<el-divider content-position="left">自选审批人</el-divider>
							<el-descriptions :column="1" border>
								<el-descriptions-item 
									v-for="node in selfSelectNodes" 
									:key="node.nodeId"
									:label="node.nodeName"
								>
									{{ getSelectedApproverNames(node.nodeId) }}
								</el-descriptions-item>
							</el-descriptions>
						</div>
					</el-card>
				</el-col>
				<el-col :span="6">
					<el-card shadow="never" class="flow-card">
						<template #header>
							<div class="card-header">
								<span>审批流程</span>
							</div>
						</template>
						<workflow-preview 
							:process-definition="processDefinition" 
							:selected-approvers="selectedApprovers"
							:user-list="userList"
							:resolved-approvers="resolvedApprovers"
						/>
					</el-card>
				</el-col>
			</el-row>
			<div class="step-actions">
				<el-button @click="handlePrevStepConfirm">上一步</el-button>
				<el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交申请</el-button>
			</div>
		</div>

		<!-- 流程预览弹窗 -->
	<el-dialog
		v-model="previewDialogVisible"
		:title="previewTemplate?.name + ' - 流程预览'"
		width="700px"
		destroy-on-close
		append-to-body
	>
		<workflow-preview
			:process-definition="previewProcessDefinition"
			:resolved-approvers="previewResolvedApprovers"
		/>
	</el-dialog>
</div>
</template>

<script>
import { InfoFilled } from '@element-plus/icons-vue'
import scFormRender from '@/components/scFormDesigner/render.vue'
import workflowPreview from '@/components/scWorkflow/preview.vue'
import BizDataViewer from '@/components/BizDataViewer/index.vue'

export default {
	name: 'ApprovalFlowContent',
	components: { InfoFilled, scFormRender, workflowPreview, BizDataViewer },
	props: {
		// 模式：menu=菜单发起，business=业务发起
		mode: {
			type: String,
			default: 'menu',
			validator: (v) => ['menu', 'business'].includes(v)
		},
		// 模板类型筛选：1=业务模板，2=系统模板
		templateType: {
			type: Number,
			default: 1
		},
		// 业务ID
		bizId: {
			type: Number,
			default: null
		},
		// 业务数据（作为表单数据）
		bizData: {
			type: Object,
			default: () => ({})
		},
		// 默认审批标题
		defaultTitle: {
			type: String,
			default: ''
		},
		// 是否显示表单填写步骤
		showFormStep: {
			type: Boolean,
			default: true
		}
	},
	emits: ['success'],
	data() {
		return {
			currentStep: 0,
			templateList: [],
			selectedTemplate: null,
			formSchema: null,
			bizDisplaySchema: null, // 业务展示字段配置
			formData: {},
			processDefinition: null,
			submitTitle: '',
			submitLoading: false,
			previewDialogVisible: false,
			previewTemplate: null,
			previewProcessDefinition: null,
			userList: [],
			selfSelectNodes: [],
			selectedApprovers: {},
			resolvedApprovers: {},
			previewResolvedApprovers: {},
			// 内部存储的业务数据（避免修改props）
			internalBizId: null,
			internalBizData: {}
		}
	},
	watch: {
		// 监听bizData变化，更新内部数据
		bizData: {
			handler(newVal) {
				if (this.mode === 'business' && newVal && Object.keys(newVal).length > 0) {
					this.internalBizData = { ...newVal }
					this.formData = { ...newVal }
				}
			},
			immediate: true,
			deep: true
		}
	},
	computed: {
		selectApproverStep() {
			return this.showFormStep ? 2 : 1
		},
		confirmStep() {
			return this.showFormStep ? 3 : 2
		},
		// 是否有业务数据
		hasBizData() {
			return this.mode === 'business' && this.bizDisplaySchema && this.internalBizData && Object.keys(this.internalBizData).length > 0
		},
		// 业务数据预览 schema
		bizPreviewSchema() {
			if (!this.bizDisplaySchema) return { sections: [] }
			const htmlFields = ['contractContent', 'content', 'description', 'remark', 'summary']
			const schema = JSON.parse(JSON.stringify(this.bizDisplaySchema))
			;(schema.sections || []).forEach(section => {
				(section.fields || []).forEach(field => {
					if ((!field.type || field.type === 'text') && htmlFields.includes(field.field)) {
						field.type = 'html'
					}
				})
			})
			return { sections: schema.sections || [] }
		},
		// 业务数据预览 data
		bizPreviewData() {
			return this.internalBizData || {}
		},
		// 是否有表单数据
		hasFormData() {
			return this.mode === 'menu' && this.formSchema && this.formSchema.fields && this.formSchema.fields.length > 0
		},
		// 表单数据预览 schema
		formPreviewSchema() {
			if (!this.formSchema || !this.formSchema.fields) return { sections: [] }
			const htmlFields = ['contractContent', 'content', 'description', 'remark', 'summary']
			return { sections: [{ title: '', fields: this.formSchema.fields.map(f => {
				let type = 'text'
				if (f.type === 'file' || f.type === 'upload') type = 'file'
				else if (htmlFields.includes(f.field)) type = 'html'
				return { field: f.field, label: f.label, type, span: 1 }
			}) }] }
		},
		// 表单数据预览 data（预处理选项值为 label；upload 附件保留原始数组以便可点击预览）
		formPreviewData() {
			if (!this.formSchema || !this.formSchema.fields) return {}
			const processed = {}
			for (const field of this.formSchema.fields) {
				const value = this.formData[field.field]
				if (value === null || value === undefined || value === '') continue
				if (field.type === 'select' || field.type === 'radio') {
					const opt = (field.options || []).find(o => o.value === value)
					processed[field.field] = opt ? opt.label : value
				} else if (field.type === 'checkbox' && Array.isArray(value)) {
					processed[field.field] = value.map(v => {
						const opt = (field.options || []).find(o => o.value === v)
						return opt ? opt.label : v
					}).join(', ')
				} else if (Array.isArray(value) && field.type !== 'file' && field.type !== 'upload') {
					processed[field.field] = value.map(v => v.name || v).join(', ')
				} else {
					processed[field.field] = value
				}
			}
			return processed
		}
	},
	created() {
		this.loadTemplates()
		this.loadUsers()
	},
	methods: {
		/**
		 * 重置状态
		 */
		reset() {
			this.currentStep = 0
			this.selectedTemplate = null
			this.formSchema = null
			this.bizDisplaySchema = null
			this.formData = this.mode === 'business' ? { ...this.internalBizData } : {}
			this.processDefinition = null
			this.submitTitle = this.defaultTitle || ''
			this.selfSelectNodes = []
			this.selectedApprovers = {}
			this.resolvedApprovers = {}
		},
		/**
		 * 设置数据（业务模式）
		 */
		setData(data) {
			if (data.bizId) this.internalBizId = data.bizId
			if (data.bizData) {
				this.internalBizData = { ...data.bizData }
				this.formData = { ...data.bizData }
			}
			if (data.defaultTitle) this.submitTitle = data.defaultTitle
			// 业务详情快照在用户选定模板后加载（见 handleSelectTemplate），
			// 按模板ID请求（模板已绑定业务模块），补全行数据缺失的字段（附件ID、长文本等）
		},
		/**
		 * 按模板拉取该业务主键的真实数据快照，合并到内部业务数据
		 * （后端按模板绑定的业务模块找到提供者；业务模块已接入 WorkflowBizFieldProvider 时生效）
		 */
		async loadBizSnapshot(templateId) {
			if (this.mode !== 'business' || !templateId || !this.internalBizId) return
			try {
				const res = await this.$API.workflow.workflow.bizField.snapshot.get({
					templateId: templateId,
					bizId: this.internalBizId
				})
				const snap = res.data
				if (snap && Object.keys(snap).length) {
					this.internalBizData = { ...this.internalBizData, ...snap }
					this.formData = { ...this.formData, ...snap }
				}
			} catch (e) {
				// 未接入字段目录提供者的业务：快照为空，沿用行数据即可
				console.warn('业务快照加载失败', e)
			}
		},
		/**
		 * 加载模板列表
		 */
		async loadTemplates() {
			try {
				const res = await this.$API.workflow.workflow.template.list.get({ templateType: this.templateType })
				this.templateList = (res.data || []).filter(t => 
					t.state === 1 && t.processDefinition
				)
			} catch (e) {
				this.$message.error(e.message || '获取模板列表失败')
			}
		},
		/**
		 * 加载用户列表
		 */
		async loadUsers() {
			try {
				const res = await this.$API.system.user.page.get({ pageSize: 1000 })
				this.userList = res.data?.records || res.data?.rows || []
			} catch (e) {
				console.error(e)
			}
		},
		/**
		 * 选择模板
		 */
		async handleSelectTemplate(tpl) {
			console.log('=== 选择模板调试 ===')
			console.log('模板信息:', tpl)
			console.log('模板 bizDisplaySchema 原始值:', tpl.bizDisplaySchema)
			console.log('当前模式 mode:', this.mode)
			console.log('内部业务数据 internalBizData:', this.internalBizData)
			
			if (!tpl.processDefinition) {
				this.$message.warning('该模板未配置流程，请先设计流程')
				return
			}
			this.selectedTemplate = tpl
			
			// 解析表单（菜单模式）
			if (tpl.formSchema && this.mode === 'menu') {
				try {
					this.formSchema = JSON.parse(tpl.formSchema)
					this.formData = {}
				} catch (e) {
					this.formSchema = null
				}
			} else {
				this.formSchema = null
			}
			
			// 解析业务展示字段配置（业务模式）
			if (tpl.bizDisplaySchema && this.mode === 'business') {
				try {
					this.bizDisplaySchema = JSON.parse(tpl.bizDisplaySchema)
					this.formData = { ...this.internalBizData }
					console.log('解析后的 bizDisplaySchema:', this.bizDisplaySchema)
					console.log('合并后的 formData:', this.formData)
				} catch (e) {
					this.bizDisplaySchema = null
					console.error('解析 bizDisplaySchema 失败:', e)
				}
			} else {
				this.bizDisplaySchema = null
				console.log('未进入业务模式解析分支，原因:', !tpl.bizDisplaySchema ? '模板无 bizDisplaySchema' : 'mode 不是 business')
			}
			
			// 解析流程定义
			if (tpl.processDefinition) {
				try {
					this.processDefinition = JSON.parse(tpl.processDefinition)
					this.selfSelectNodes = this.findSelfSelectNodes(this.processDefinition)
					this.selectedApprovers = {}
					this.resolvedApprovers = {}
					
					// 解析审批人
					try {
						const res = await this.$API.workflow.workflow.template.resolveApprovers.post(tpl.id)
						this.resolvedApprovers = res.data || {}
					} catch (e) {
						console.error('解析审批人失败', e)
					}
				} catch (e) {
					this.processDefinition = null
				}
			}

			// 业务模式：模板已确定，按模板拉取业务快照补全预览/提交数据（附件ID等）
			if (this.mode === 'business') {
				this.loadBizSnapshot(tpl.id)
			}
		},
		/**
		 * 查找自选审批人节点
		 */
		findSelfSelectNodes(node, result = []) {
			if (!node) return result
			if (node.type === 1 && node.setType === 4) {
				result.push({
					nodeId: node.nodeId,
					nodeName: node.nodeName || '审批节点',
					examineMode: node.examineMode || 1
				})
			}
			if (node.childNode) {
				this.findSelfSelectNodes(node.childNode, result)
			}
			if (node.conditionNodes) {
				for (const cond of node.conditionNodes) {
					this.findSelfSelectNodes(cond, result)
					if (cond.childNode) {
						this.findSelfSelectNodes(cond.childNode, result)
					}
				}
			}
			return result
		},
		/**
		 * 获取节点选择提示
		 */
		getNodeSelectTip(node) {
			const modeMap = {
				1: '依次审批，需选择多个审批人按顺序审批',
				2: '会签，需选择多个审批人，所有人都通过才通过',
				3: '或签，只需选择一个审批人',
				4: '依次审批，需选择多个审批人按顺序审批'
			}
			return modeMap[node.examineMode] || '请选择审批人'
		},
		/**
		 * 预览流程
		 */
		async handlePreviewFlow(tpl) {
			this.previewTemplate = tpl
			if (tpl.processDefinition) {
				try {
					this.previewProcessDefinition = JSON.parse(tpl.processDefinition)
					this.previewResolvedApprovers = {}
					try {
						const res = await this.$API.workflow.workflow.template.resolveApprovers.post(tpl.id)
						this.previewResolvedApprovers = res.data || {}
					} catch (e) {
						console.error(e)
					}
					this.previewDialogVisible = true
				} catch (e) {
					this.$message.error('流程定义解析失败')
				}
			}
		},
		/**
		 * 步骤1下一步
		 */
		handleNextStep1() {
			// 菜单模式：下一步是填写表单（有表单）或选择审批人（无表单）
			if (this.mode === 'menu' && this.showFormStep) {
				this.currentStep = 1
			} else if (this.selfSelectNodes.length > 0) {
				this.currentStep = this.selectApproverStep
			} else {
				this.currentStep = this.confirmStep
			}
		},
		/**
		 * 步骤2下一步（表单验证，菜单模式）
		 */
		async handleNextStep2() {
			if (this.mode === 'menu' && this.formSchema && this.$refs.formRenderRef) {
				try {
					await this.$refs.formRenderRef.validate()
				} catch (e) {
					this.$message.warning('请完整填写表单')
					return
				}
			}
			if (this.selfSelectNodes.length > 0) {
				this.currentStep = this.selectApproverStep
			} else {
				this.currentStep = this.confirmStep
			}
		},
		/**
		 * 步骤3下一步（审批人验证）
		 */
		handleNextStep3() {
			for (const node of this.selfSelectNodes) {
				const approvers = this.selectedApprovers[node.nodeId]
				const isMultiple = node.examineMode !== 3
				if (isMultiple) {
					if (!approvers || approvers.length === 0) {
						this.$message.warning(`请为节点"${node.nodeName}"选择审批人`)
						return
					}
				} else {
					if (!approvers) {
						this.$message.warning(`请为节点"${node.nodeName}"选择审批人`)
						return
					}
				}
			}
			this.currentStep = this.confirmStep
		},
		/**
		 * 确认步骤上一步
		 */
		handlePrevStepConfirm() {
			if (this.selfSelectNodes.length > 0) {
				this.currentStep = this.selectApproverStep
			} else if (this.mode === 'menu' && this.showFormStep) {
				this.currentStep = 1
			} else {
				this.currentStep = 0
			}
		},
		/**
		 * 获取选中审批人姓名
		 */
		getSelectedApproverNames(nodeId) {
			const ids = this.selectedApprovers[nodeId]
			if (!ids) return '-'
			const idList = Array.isArray(ids) ? ids : [ids]
			return idList.map(id => {
				const u = this.userList.find(u => u.id === id)
				return u ? (u.realName || u.nickname || u.user) : id
			}).join('、') || '-'
		},
		/**
		 * 提交审批
		 */
		async handleSubmit() {
			console.log('=== 提交审批调试 ===')
			console.log('当前模式 mode:', this.mode)
			console.log('bizDisplaySchema:', this.bizDisplaySchema)
			console.log('internalBizData:', this.internalBizData)
			console.log('formData (表单数据):', this.formData)
			
			if (!this.submitTitle) {
				this.$message.warning('请输入流程标题')
				return
			}
			try {
				this.submitLoading = true
				
				// 格式化自选审批人
				const formattedApprovers = {}
				for (const node of this.selfSelectNodes) {
					const val = this.selectedApprovers[node.nodeId]
					formattedApprovers[node.nodeId] = Array.isArray(val) ? val : (val ? [val] : [])
				}
				
				// 构建formData
				// 业务模式：根据bizDisplaySchema提取业务数据，存储为{field: value}格式
				// 菜单模式：使用表单数据（普通对象）
				let formData = null
			if (this.mode === 'business') {
				// 业务模式：提取 bizDisplaySchema.sections 中定义的字段值
				formData = {}
				const sections = (this.bizDisplaySchema && this.bizDisplaySchema.sections) || []
				for (const section of sections) {
					for (const field of (section.fields || [])) {
						// divider 类型无数据字段，跳过
						if (field.type === 'divider') continue
						const value = this.internalBizData[field.field]
						if (value !== null && value !== undefined) {
							formData[field.field] = value
						}
						// 附件类字段：把行数据里已有的附件ID一并带上（ID字段由配置自动关联，无需人工填写）
						if ((field.type === 'file' || field.type === 'image') && field.fileIdField) {
							const idVal = this.internalBizData[field.fileIdField]
							if (idVal !== null && idVal !== undefined && idVal !== '') {
								formData[field.fileIdField] = idVal
							}
						}
					}
				}
			} else if (this.mode === 'menu' && this.formData) {
				// 菜单模式：formData存储为普通对象
				formData = this.formData
			}
				
				console.log('最终构建的 formData:', formData)
				
				// 构建提交数据
				// 后端以 templateId 定位模板并按模板绑定的业务模块处理，业务标识由模板携带
				const submitData = {
					templateId: this.selectedTemplate.id,
					title: this.submitTitle,
					formData: formData,
					selectedApprovers: formattedApprovers
				}
				if (this.mode === 'business') {
					submitData.bizId = this.internalBizId
				}
				
				console.log('提交数据 submitData:', submitData)
				
				const res = await this.$API.workflow.workflow.instance.start.post(submitData)
				console.log('提交响应:', res)
				if (res.code === 200) {
					this.$message.success('申请提交成功')
					this.$emit('success', res.data)
				} else {
					this.$message.error(res.message || '提交失败')
				}
			} catch (e) {
				console.error('提交失败:', e)
				this.$message.error(e.message || '提交失败')
			} finally {
				this.submitLoading = false
			}
		}
	}
}
</script>

<style scoped>
.flow-content {
	padding: 10px;
}
.step-content {
	min-height: 400px;
}
.template-list {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 16px;
	margin-bottom: 20px;
}
.template-card {
	display: flex;
	gap: 16px;
	padding: 16px;
	background: #fff;
	border: 2px solid #e4e7ed;
	border-radius: 8px;
	cursor: pointer;
	transition: all 0.2s;
	position: relative;
}
.template-card:hover {
	border-color: #409eff;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.template-card.active {
	border-color: #409eff;
	background: #ecf5ff;
}
.template-icon {
	width: 60px;
	height: 60px;
	background: #f0f2f5;
	border-radius: 8px;
	display: flex;
	align-items: center;
	justify-content: center;
	color: #409eff;
	flex-shrink: 0;
}
.template-info {
	flex: 1;
}
.template-name {
	font-size: 16px;
	font-weight: 500;
	margin-bottom: 6px;
}
.template-desc {
	font-size: 13px;
	color: #909399;
	margin-bottom: 8px;
}
.template-tags {
	display: flex;
	gap: 6px;
}
.template-preview-btn {
	position: absolute;
	right: 12px;
	top: 12px;
}
.step-actions {
	display: flex;
	justify-content: center;
	gap: 16px;
	margin-top: 20px;
}
.card-header {
	font-weight: 500;
	display: flex;
	align-items: center;
	gap: 10px;
}
.form-card {
	min-height: 400px;
}
.flow-card {
	min-height: 450px;
}
.flow-card :deep(.el-card__body) {
	max-height: 500px;
	overflow: auto;
}
.node-tip {
	display: flex;
	align-items: center;
	gap: 4px;
	color: #909399;
	font-size: 12px;
	margin-top: 4px;
}
.field-tip {
	display: flex;
	align-items: center;
	gap: 4px;
	color: #909399;
	font-size: 12px;
	margin-top: 10px;
}
</style>