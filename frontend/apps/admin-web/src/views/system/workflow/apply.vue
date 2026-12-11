<template>
	<ApprovalFlowDialog
		display-mode="page"
		mode="menu"
		template-type="1"
		:show-form-step="true"
		@success="handleSuccess"
	/>
</template>

<script>
import ApprovalFlowDialog from '@/components/ApprovalFlowDialog.vue'

export default {
	name: 'WorkflowApply',
	components: { ApprovalFlowDialog },
	methods: {
		handleSuccess(data) {
			this.$router.push('/system/workflow/approval')
		}
	}
}
</script>

<style scoped>
</style>