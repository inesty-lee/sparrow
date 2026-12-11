<template>
	<!-- 弹窗模式 -->
	<el-dialog 
		v-if="displayMode === 'dialog'"
		title="发起审批" 
		v-model="visible" 
		width="100vw" 
		top="0"
		destroy-on-close 
		:close-on-click-modal="false"
	>
		<div class="apply-content">
			<slot name="header"></slot>
			<ApprovalFlowContent
				ref="flowContentRef"
				:mode="mode"
				:template-type="templateType"
				:biz-id="bizId"
				:biz-data="bizData"
				:default-title="defaultTitle"
				:show-form-step="showFormStep"
				@success="handleSuccess"
			/>
		</div>
	</el-dialog>
	
	<!-- 页面模式 -->
	<div v-if="displayMode === 'page'" class="apply-page-container">
		<div class="apply-content">
			<slot name="header">
				<el-header>
					<div class="left-panel">
						<span class="title">发起审批</span>
					</div>
				</el-header>
			</slot>
			<ApprovalFlowContent
				ref="flowContentRef"
				:mode="mode"
				:template-type="templateType"
				:biz-id="bizId"
				:biz-data="bizData"
				:default-title="defaultTitle"
				:show-form-step="showFormStep"
				@success="handleSuccess"
			/>
		</div>
	</div>
</template>

<script>
import ApprovalFlowContent from './ApprovalFlowContent.vue'

export default {
	name: 'ApprovalFlowDialog',
	components: { ApprovalFlowContent },
	props: {
		// 显示模式：dialog=弹窗，page=页面
		displayMode: {
			type: String,
			default: 'dialog',
			validator: (v) => ['dialog', 'page'].includes(v)
		},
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
		// 业务ID（业务发起时传入，用于拉取该业务数据快照）
		bizId: {
			type: Number,
			default: null
		},
		// 业务数据（作为表单数据传入）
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
	emits: ['success', 'closed'],
	data() {
		return {
			visible: false
		}
	},
	methods: {
		open() {
			if (this.displayMode === 'dialog') {
				this.visible = true
			}
			this.$nextTick(() => {
				this.$refs.flowContentRef?.reset()
			})
			return this
		},
		setData(data) {
			this.$nextTick(() => {
				this.$refs.flowContentRef?.setData(data)
			})
		},
		handleSuccess(data) {
			if (this.displayMode === 'dialog') {
				this.visible = false
			}
			this.$emit('success', data)
		}
	}
}
</script>

<style scoped>
.apply-page-container {
	height: 100%;
	background: #f5f7fa;
}
.apply-page-container :deep(.el-header) {
	background: #fff;
	border-bottom: 1px solid #e4e7ed;
	display: flex;
	align-items: center;
	height: 50px;
}
.apply-content {
	max-width: 100%;
	margin: 0 auto;
	padding: 20px;
}
.title {
	font-size: 16px;
	font-weight: 500;
}
</style>
