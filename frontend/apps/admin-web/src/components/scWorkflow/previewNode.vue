<template>
  <div class="preview-node-wrap">
    <div v-if="node.type === 0" class="node-box start-node">
      <div class="node-title" style="background: #67c23a;">
        <el-icon><UserFilled /></el-icon>
        <span>{{ node.nodeName || '发起人' }}</span>
      </div>
      <div class="node-content">发起流程</div>
    </div>

    <div v-else-if="node.type === 1" class="node-box approver-node">
      <div class="node-title" style="background: #ff943e;">
        <el-icon><UserFilled /></el-icon>
        <span>{{ node.nodeName || '审批人' }}</span>
      </div>
      <div class="node-content">
        <div class="approver-info">
          <el-tag :type="getExamineModeTagType(node)" size="small" class="mode-tag">
            {{ getExamineModeText(node) }}
          </el-tag>
        </div>
        <div class="approver-names">
          <template v-if="node.setType === 4">
            <template v-if="getSelfSelectText(node)">
              <el-tag type="success" size="small" style="margin-right: 4px;">已选择</el-tag>
              <span>{{ getSelfSelectText(node) }}</span>
            </template>
            <template v-else>
              <el-tag type="warning" size="small">需自选审批人</el-tag>
            </template>
          </template>
          <template v-else>
            <template v-if="getResolvedApproverText(node)">
              <span>{{ getResolvedApproverText(node) }}</span>
            </template>
            <template v-else>
              <template v-if="node.setType === 2">
                <el-tag type="danger" size="small">未找到主管</el-tag>
                <span class="hint-text">（请检查：用户是否关联部门、部门是否设置主管）</span>
              </template>
              <template v-else-if="node.setType === 7">
                <el-tag type="danger" size="small">未找到主管链</el-tag>
                <span class="hint-text">（请检查：组织架构是否完整配置）</span>
              </template>
              <template v-else-if="node.setType === 3">
                <el-tag type="danger" size="small">角色无成员</el-tag>
                <span class="hint-text">（该角色下没有用户）</span>
              </template>
              <template v-else>
                <span class="placeholder">未设置审批人</span>
              </template>
            </template>
          </template>
        </div>
      </div>
    </div>

    <div v-else-if="node.type === 2" class="node-box send-node">
      <div class="node-title" style="background: #409eff;">
        <el-icon><Promotion /></el-icon>
        <span>{{ node.nodeName || '抄送人' }}</span>
      </div>
      <div class="node-content">
        <span v-if="getSendText(node)">{{ getSendText(node) }}</span>
        <span v-else class="placeholder">未设置抄送人</span>
      </div>
    </div>

    <div v-else-if="node.type === 4" class="branch-wrap">
      <div class="branch-add">条件分支</div>
      <div class="branch-box">
        <div 
          v-for="(condition, index) in node.conditionNodes" 
          :key="index"
          class="condition-col"
        >
          <div class="condition-node">
            <div class="condition-box">
              <div class="condition-title">{{ condition.nodeName || `条件${index + 1}` }}</div>
              <div class="condition-content">
                <span v-if="getConditionText(condition)">{{ getConditionText(condition) }}</span>
                <span v-else class="placeholder">未设置条件</span>
              </div>
            </div>
          </div>
          <preview-node 
            v-if="condition.childNode" 
            :node="condition.childNode"
            :selected-approvers="selectedApprovers"
            :user-list="userList"
            :resolved-approvers="resolvedApprovers"
          />
        </div>
      </div>
      <div class="node-line" v-if="node.childNode"></div>
      <preview-node 
        v-if="node.childNode" 
        :node="node.childNode"
        :selected-approvers="selectedApprovers"
        :user-list="userList"
        :resolved-approvers="resolvedApprovers"
      />
    </div>

    <div class="node-line" v-if="node.childNode && node.type !== 4"></div>
    <preview-node 
      v-if="node.childNode && node.type !== 4" 
      :node="node.childNode"
      :selected-approvers="selectedApprovers"
      :user-list="userList"
      :resolved-approvers="resolvedApprovers"
    />
  </div>
</template>

<script>
import { UserFilled, Promotion } from '@element-plus/icons-vue'

export default {
  name: 'previewNode',
  components: { UserFilled, Promotion },
  props: {
    node: { type: Object, default: () => ({}) },
    selectedApprovers: { type: Object, default: () => ({}) },
    userList: { type: Array, default: () => [] },
    resolvedApprovers: { type: Object, default: () => ({}) }
  },
  methods: {
    getExamineModeText(node) {
      const mode = node.examineMode || 1
      const modeMap = {
        1: '依次审批',
        2: '会签',
        3: '或签',
        4: '依次审批'
      }
      return modeMap[mode] || '审批'
    },
    getExamineModeTagType(node) {
      const mode = node.examineMode || 1
      const typeMap = {
        1: '',
        2: 'warning',
        3: 'success',
        4: ''
      }
      return typeMap[mode] || ''
    },
    getResolvedApproverText(node) {
      const nodeId = node.nodeId
      const approvers = this.resolvedApprovers[nodeId]
      if (!approvers || approvers.length === 0) {
        return null
      }
      const names = approvers
        .filter(a => a.userName)
        .map(a => a.userName)
      if (names.length === 0) {
        return null
      }
      return names.join('、')
    },
    getSelfSelectText(node) {
      const nodeId = node.nodeId
      const approverIds = this.selectedApprovers[nodeId]
      if (!approverIds) {
        return null
      }
      const idList = Array.isArray(approverIds) ? approverIds : [approverIds]
      if (idList.length === 0) {
        return null
      }
      return idList.map(id => {
        const u = this.userList.find(u => u.id === id)
        return u ? (u.realName || u.nickname || u.user) : id
      }).join('、')
    },
    getSendText(node) {
      if (node.nodeUserList && node.nodeUserList.length > 0) {
        return node.nodeUserList.map(u => u.name).join('、')
      }
      return null
    },
    getConditionText(condition) {
      const conditionList = condition.conditionList
      if (!conditionList || conditionList.length === 0) {
        return null
      }
      const conditionMode = condition.conditionMode || 1
      const joinText = conditionMode === 1 ? ' 且 ' : ' 或 '
      return conditionList.map(c => {
        return `${c.label || c.field}${c.operator}${c.value}`
      }).join(joinText)
    }
  }
}
</script>

<style scoped>
.preview-node-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.node-box {
  display: flex;
  flex-direction: column;
  width: 200px;
  min-height: 60px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 5px 0 rgba(0, 0, 0, .1);
  cursor: default;
}

.node-title {
  height: 28px;
  line-height: 28px;
  color: #fff;
  padding: 0 12px;
  border-radius: 4px 4px 0 0;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}

.node-content {
  padding: 10px 12px;
  font-size: 13px;
  color: #606266;
}

.approver-info {
  margin-bottom: 6px;
}

.mode-tag {
  font-size: 11px;
}

.approver-names {
  line-height: 1.5;
}

.placeholder {
  color: #909399;
}

.hint-text {
  color: #909399;
  font-size: 11px;
  margin-left: 4px;
}

.node-line {
  width: 2px;
  height: 20px;
  background: #cacaca;
}

.branch-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 20px;
}

.branch-add {
  font-size: 13px;
  color: #909399;
  margin-bottom: 10px;
}

.branch-box {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  border-top: 2px solid #cacaca;
  border-bottom: 2px solid #cacaca;
}

.condition-col {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 150px;
}

.condition-node {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.condition-box {
  width: 150px;
  min-height: 60px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 5px 0 rgba(0, 0, 0, .1);
  border: 1px solid #15bc83;
}

.condition-title {
  padding: 8px 12px;
  font-size: 13px;
  font-weight: 500;
  color: #15bc83;
  border-bottom: 1px solid #e4e7ed;
}

.condition-content {
  padding: 8px 12px;
  font-size: 12px;
  color: #606266;
}
</style>
