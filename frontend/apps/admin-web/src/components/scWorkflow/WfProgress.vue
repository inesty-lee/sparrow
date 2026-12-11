<template>
  <div class="wf-progress">
    <!-- 加载中 -->
    <div v-if="loading" class="loading">
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 无流程 -->
    <div v-else-if="!instance" class="no-workflow">
      <el-empty description="暂无审批流程" :image-size="80" />
    </div>

    <!-- 审批进度 -->
    <div v-else class="workflow-content">
      <!-- 状态栏 -->
      <div class="status-bar">
        <el-tag :type="statusType" size="large">{{ instance.statusDesc }}</el-tag>
        <span class="applicant">申请人: {{ instance.applicantName }}</span>
        <span class="time">{{ instance.createTime }}</span>
      </div>

      <!-- 审批任务时间线 -->
      <div v-if="instance.tasks && instance.tasks.length > 0" class="tasks">
        <el-divider content-position="left">审批进度</el-divider>
        <el-timeline>
          <el-timeline-item
            v-for="task in instance.tasks"
            :key="task.id"
            :type="getTaskTimelineType(task.status)"
            :hollow="task.status === 0"
            :timestamp="task.createTime"
            placement="top"
          >
            <div class="task-card">
              <div class="task-header">
                <span class="task-name">{{ task.nodeName }}</span>
                <el-tag size="small" :type="getTaskStatusType(task.status)">{{ task.statusDesc }}</el-tag>
                <el-tag v-if="task.nodeType === 2" size="small" type="info">抄送</el-tag>
                <el-tag v-if="task.examineMode" size="small">{{ task.examineModeDesc }}</el-tag>
              </div>
              <!-- 审批人 -->
              <div v-if="task.assignees && task.assignees.length > 0" class="assignee-list">
                <div v-for="assignee in task.assignees" :key="assignee.id" class="assignee-item">
                  <el-avatar :size="22" style="background: #409eff; font-size: 11px;">{{ (assignee.userName || '').substring(0, 1) }}</el-avatar>
                  <span class="assignee-name">{{ assignee.userName }}</span>
                  <el-tag size="small" :type="getAssigneeStatusType(assignee.status)">{{ assignee.statusDesc }}</el-tag>
                  <span v-if="assignee.transferToName" class="transfer">→ {{ assignee.transferToName }}</span>
                </div>
                <div v-for="assignee in task.assignees.filter(a => a.comment)" :key="'c-' + assignee.id" class="assignee-comment">
                  <span class="comment-user">{{ assignee.userName }}:</span> {{ assignee.comment }}
                </div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>

      <!-- 操作按钮 -->
      <div v-if="showActions" class="actions">
        <el-button v-if="canApprove" type="primary" @click="openApproveDialog">审批</el-button>
        <el-button v-if="canCancel" type="warning" @click="handleCancel">撤回</el-button>
      </div>
    </div>

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveVisible" title="审批" width="450px" append-to-body>
      <el-form label-width="80px">
        <el-form-item label="审批动作">
          <el-radio-group v-model="approveForm.action">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="2">拒绝</el-radio>
            <el-radio :value="3">回退</el-radio>
            <el-radio :value="4">转交</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="approveForm.action === 4" label="转交给">
          <el-select v-model="approveForm.transferToId" placeholder="选择用户" filterable style="width: 100%;">
            <el-option v-for="u in userList" :key="u.id" :value="u.id" :label="u.realName || u.nickname || u.user" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.comment" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitApprove">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'WfProgress',
  props: {
    // 业务类型
    bizType: { type: String, required: true },
    // 业务ID
    bizId: { type: [String, Number], required: true },
    // 是否显示操作按钮
    showActions: { type: Boolean, default: true }
  },
  emits: ['approved', 'cancelled', 'updated'],
  data() {
    return {
      loading: false,
      instance: null,
      currentUserId: null,
      approveVisible: false,
      submitLoading: false,
      approveForm: {
        instanceId: null,
        action: 1,
        comment: '',
        transferToId: null
      },
      userList: []
    }
  },
  computed: {
    statusType() {
      if (!this.instance) return 'info'
      const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
      return map[this.instance.status] || 'info'
    },
    canApprove() {
      if (!this.instance || this.instance.status !== 0) return false
      // 检查当前用户是否在待处理任务的 assignees 中
      const tasks = this.instance.tasks || []
      return tasks.some(task =>
        task.status === 0 &&
        task.assignees &&
        task.assignees.some(a => a.userId === this.currentUserId && a.status === 0)
      )
    },
    canCancel() {
      return this.instance &&
             this.instance.status === 0 &&
             this.instance.applicantId === this.currentUserId
    }
  },
  watch: {
    bizId: {
      handler() { this.loadInstance() },
      immediate: true
    }
  },
  created() {
    this.currentUserId = this.$store?.state?.user?.userInfo?.userId
    this.loadUsers()
  },
  methods: {
    async loadInstance() {
      if (!this.bizType || !this.bizId) return
      try {
        this.loading = true
        const res = await this.$API.workflow.workflow.instance.byBiz.get(this.bizType, this.bizId)
        this.instance = res.data
      } catch (e) {
        console.error(e)
        this.instance = null
      } finally {
        this.loading = false
      }
    },
    async loadUsers() {
      try {
        const res = await this.$API.system.user.page.get({ pageSize: 1000 })
        this.userList = res.data?.records || res.data?.rows || []
      } catch (e) {
        console.error(e)
      }
    },
    getTaskTimelineType(status) {
      const map = { 0: 'primary', 1: 'success', 2: 'danger' }
      return map[status] || 'info'
    },
    getTaskStatusType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'danger' }
      return map[status] || 'info'
    },
    getAssigneeStatusType(status) {
      const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
      return map[status] || 'info'
    },
    openApproveDialog() {
      this.approveForm = {
        instanceId: this.instance.id,
        action: 1,
        comment: '',
        transferToId: null
      }
      this.approveVisible = true
    },
    async submitApprove() {
      if (this.approveForm.action === 4 && !this.approveForm.transferToId) {
        this.$message.warning('请选择转交目标')
        return
      }
      try {
        this.submitLoading = true
        await this.$API.workflow.workflow.instance.approve.post(this.approveForm)
        this.$message.success('审批成功')
        this.approveVisible = false
        await this.loadInstance()
        this.$emit('approved', this.instance)
        this.$emit('updated', this.instance)
      } catch (e) {
        this.$message.error(e.message || '审批失败')
      } finally {
        this.submitLoading = false
      }
    },
    async handleCancel() {
      try {
        await this.$confirm('确定撤回此申请？', '提示', { type: 'warning' })
        await this.$API.workflow.workflow.instance.cancel.post(this.instance.id)
        this.$message.success('撤回成功')
        await this.loadInstance()
        this.$emit('cancelled', this.instance)
        this.$emit('updated', this.instance)
      } catch (e) {
        if (e !== 'cancel') {
          this.$message.error(e.message || '撤回失败')
        }
      }
    },
    // 公开方法：刷新
    refresh() {
      this.loadInstance()
    }
  }
}
</script>

<style scoped>
.wf-progress {
  padding: 15px;
}
.loading {
  padding: 20px;
}
.no-workflow {
  text-align: center;
  padding: 30px;
}
.status-bar {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}
.applicant, .time {
  color: #909399;
  font-size: 13px;
}
.tasks {
  margin-top: 20px;
}
.task-card {
  padding: 5px 0;
}
.task-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.task-name {
  font-weight: 600;
  font-size: 14px;
}
.assignee-list {
  padding-left: 5px;
}
.assignee-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 3px 0;
}
.assignee-name {
  color: #606266;
}
.transfer {
  color: #909399;
  font-size: 12px;
}
.assignee-comment {
  padding: 5px 8px;
  margin-top: 5px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 13px;
  color: #606266;
}
.comment-user {
  font-weight: 500;
  color: #303133;
}
.actions {
  margin-top: 20px;
  text-align: center;
}
</style>
