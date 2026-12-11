<template>
  <div class="wf-start">
    <el-button type="primary" :loading="loading" @click="startApproval">
      <slot>发起审批</slot>
    </el-button>
  </div>
</template>

<script>
export default {
  name: 'WfStart',
  props: {
    // 业务类型（需要先配置对应的流程模板）
    bizType: { type: String, required: true },
    // 业务ID
    bizId: { type: [String, Number], required: true },
    // 流程标题
    title: { type: String, required: true },
    // 业务表单数据（用于条件分支判断）
    formData: { type: Object, default: () => ({}) }
  },
  emits: ['success', 'error'],
  data() {
    return {
      loading: false
    }
  },
  methods: {
    async startApproval() {
      if (!this.bizType || !this.bizId || !this.title) {
        this.$message.warning('缺少必要参数')
        return
      }
      try {
        this.loading = true
        const data = {
          bizType: this.bizType,
          bizId: this.bizId,
          title: this.title
        }
        if (this.formData && Object.keys(this.formData).length > 0) {
          data.formData = this.formData
        }
        const res = await this.$API.workflow.workflow.instance.start.post(data)
        this.$message.success('审批已发起')
        this.$emit('success', res.data)
      } catch (e) {
        this.$message.error(e.message || '发起审批失败')
        this.$emit('error', e)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.wf-start {
  display: inline-block;
}
</style>
