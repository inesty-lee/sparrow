<template>
  <div class="workflow-preview">
    <div class="preview-scale">
      <div class="preview-node" v-if="processDefinition">
        <preview-node 
          :node="processDefinition" 
          :selected-approvers="selectedApprovers"
          :user-list="userList"
          :resolved-approvers="resolvedApprovers"
        />
        <div class="end-node">
          <div class="end-node-circle"></div>
          <div class="end-node-text">流程结束</div>
        </div>
      </div>
      <el-empty v-else description="未配置流程" />
    </div>
  </div>
</template>

<script>
import previewNode from './previewNode.vue'

export default {
  name: 'workflowPreview',
  components: { previewNode },
  props: {
    processDefinition: { type: Object, default: () => null },
    selectedApprovers: { type: Object, default: () => ({}) },
    userList: { type: Array, default: () => [] },
    resolvedApprovers: { type: Object, default: () => ({}) }
  }
}
</script>

<style scoped>
.workflow-preview {
  width: 100%;
  background: #f6f8f9;
  padding: 20px;
  border-radius: 8px;
}
.preview-scale {
  display: inline-block;
  position: relative;
  width: 100%;
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.preview-node {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.end-node {
  border-radius: 50%;
  font-size: 14px;
  color: rgba(25, 31, 37, .4);
  text-align: left;
  margin-top: 20px;
}
.end-node-circle {
  width: 10px;
  height: 10px;
  margin: auto;
  border-radius: 50%;
  background: #dbdcdc;
}
.end-node-text {
  margin-top: 5px;
  text-align: center;
}
</style>
