<template>
  <div class="linkage-editor">
    <div class="linkage-header">
      <el-button type="primary" size="small" @click="addRule">+ 添加联动规则</el-button>
    </div>
    
    <div v-if="!rules.length" class="empty-tip">
      暂无联动规则，点击上方按钮添加
    </div>
    
    <div v-else class="linkage-rules">
      <div v-for="(rule, index) in rules" :key="index" class="rule-item">
        <div class="rule-header">
          <span class="rule-title">规则 {{ index + 1 }}</span>
          <el-button type="danger" link size="small" @click="removeRule(index)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
        
        <div class="rule-body">
          <div class="rule-row">
            <span class="rule-label">当字段</span>
            <el-select v-model="rule.triggerField" placeholder="选择触发字段" size="small" style="width: 150px">
              <el-option v-for="f in availableFields" :key="f.field" :value="f.field" :label="f.label" />
            </el-select>
            <el-select v-model="rule.condition" placeholder="条件" size="small" style="width: 100px">
              <el-option value="eq" label="等于" />
              <el-option value="ne" label="不等于" />
              <el-option value="gt" label="大于" />
              <el-option value="gte" label="大于等于" />
              <el-option value="lt" label="小于" />
              <el-option value="lte" label="小于等于" />
              <el-option value="contains" label="包含" />
              <el-option value="changed" label="值变化时" />
            </el-select>
            <el-input v-model="rule.triggerValue" placeholder="值" size="small" style="width: 120px" />
          </div>
          
          <div class="rule-row">
            <span class="rule-label">则</span>
            <el-select v-model="rule.action" placeholder="执行动作" size="small" style="width: 120px">
              <el-option value="show" label="显示" />
              <el-option value="hide" label="隐藏" />
              <el-option value="setValue" label="设置值" />
              <el-option value="setRequired" label="设为必填" />
              <el-option value="setOptional" label="设为选填" />
              <el-option value="setOptions" label="设置选项" />
            </el-select>
            <span class="rule-label">目标字段</span>
            <el-select v-model="rule.targetField" placeholder="选择目标字段" size="small" style="width: 150px">
              <el-option v-for="f in availableFields" :key="f.field" :value="f.field" :label="f.label" />
            </el-select>
          </div>
          
          <div v-if="rule.action === 'setValue'" class="rule-row">
            <span class="rule-label">设置为</span>
            <el-input v-model="rule.actionValue" placeholder="值或公式如 {其他字段} * 2" size="small" style="flex: 1" />
          </div>
          
          <div v-if="rule.action === 'setOptions'" class="rule-row">
            <span class="rule-label">选项</span>
            <div class="options-input">
              <el-input 
                v-for="(opt, i) in rule.actionOptions" 
                :key="i"
                v-model="rule.actionOptions[i]" 
                placeholder="选项值" 
                size="small" 
                style="width: 100px; margin-right: 4px"
              />
              <el-button size="small" @click="addOption(rule)">+</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="linkage-help">
      <el-collapse>
        <el-collapse-item title="联动规则说明" name="help">
          <div class="help-content">
            <p><strong>示例场景：</strong></p>
            <ul>
              <li>选择「请假类型」为「病假」时，显示「病假证明」上传字段</li>
              <li>选择「金额」大于10000时，将「审批人」设为必填</li>
              <li>选择「省份」后，动态设置「城市」的下拉选项</li>
            </ul>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>
  </div>
</template>

<script>
import { Delete } from '@element-plus/icons-vue'

export default {
  name: 'LinkageEditor',
  components: { Delete },
  props: {
    linkageRules: { type: Array, default: () => [] },
    fields: { type: Array, default: () => [] }
  },
  emits: ['update:linkageRules'],
  computed: {
    availableFields() {
      return this.fields.filter(f => f.field)
    },
    rules: {
      get() {
        return this.linkageRules
      },
      set(val) {
        this.$emit('update:linkageRules', val)
      }
    }
  },
  methods: {
    addRule() {
      this.rules = [...this.rules, {
        triggerField: '',
        condition: 'eq',
        triggerValue: '',
        action: 'show',
        targetField: '',
        actionValue: '',
        actionOptions: ['']
      }]
    },
    removeRule(index) {
      const newRules = [...this.rules]
      newRules.splice(index, 1)
      this.rules = newRules
    },
    addOption(rule) {
      rule.actionOptions = [...rule.actionOptions, '']
    }
  }
}
</script>

<style scoped>
.linkage-editor {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fafafa;
}

.linkage-header {
  padding: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.empty-tip {
  padding: 20px;
  text-align: center;
  color: #909399;
}

.linkage-rules {
  padding: 10px;
}

.rule-item {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 10px;
}

.rule-header {
  padding: 8px 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rule-title {
  font-weight: 500;
  font-size: 13px;
}

.rule-body {
  padding: 12px;
}

.rule-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.rule-row:last-child {
  margin-bottom: 0;
}

.rule-label {
  font-size: 12px;
  color: #606266;
  white-space: nowrap;
}

.options-input {
  display: flex;
  align-items: center;
  flex: 1;
}

.linkage-help {
  border-top: 1px solid #e4e7ed;
}

.help-content {
  font-size: 12px;
  color: #606266;
  line-height: 1.8;
  padding: 10px;
}

.help-content ul {
  padding-left: 20px;
  margin: 4px 0;
}
</style>
