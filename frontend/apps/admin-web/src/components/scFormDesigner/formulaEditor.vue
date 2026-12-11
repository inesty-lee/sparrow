<template>
  <div class="formula-editor">
    <div class="formula-header">
      <el-radio-group v-model="formulaType" size="small" @change="onFormulaTypeChange">
        <el-radio-button value="math">数学计算</el-radio-button>
        <el-radio-button value="date">日期计算</el-radio-button>
        <el-radio-button value="text">文本处理</el-radio-button>
        <el-radio-button value="condition">条件表达式</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="formula-body">
      <div class="formula-fields">
        <div class="field-group-title">可用字段</div>
        <div class="field-list">
          <div 
            v-for="field in availableFields" 
            :key="field.field"
            class="field-chip"
            @click="insertField(field.field)"
          >
            {{ field.label }}
          </div>
        </div>
      </div>
      
      <div class="formula-operators">
        <div class="field-group-title">
          <span v-if="formulaType === 'math'">数学运算符</span>
          <span v-else-if="formulaType === 'date'">日期函数</span>
          <span v-else-if="formulaType === 'text'">文本函数</span>
          <span v-else>条件函数</span>
        </div>
        <div class="operator-list">
          <template v-if="formulaType === 'math'">
            <el-button size="small" @click="insertOperator('+')">+ 加</el-button>
            <el-button size="small" @click="insertOperator('-')">- 减</el-button>
            <el-button size="small" @click="insertOperator('*')">×</el-button>
            <el-button size="small" @click="insertOperator('/')">÷</el-button>
            <el-button size="small" @click="insertOperator('(')">(</el-button>
            <el-button size="small" @click="insertOperator(')')">)</el-button>
            <el-button size="small" @click="insertFunction('SUM')">SUM 求和</el-button>
            <el-button size="small" @click="insertFunction('AVG')">AVG 平均</el-button>
            <el-button size="small" @click="insertFunction('MAX')">MAX 最大</el-button>
            <el-button size="small" @click="insertFunction('MIN')">MIN 最小</el-button>
            <el-button size="small" @click="insertFunction('ROUND')">ROUND 四舍五入</el-button>
            <el-button size="small" @click="insertFunction('ABS')">ABS 绝对值</el-button>
          </template>
          
          <template v-else-if="formulaType === 'date'">
            <el-button size="small" @click="insertFunction('DATEDIF')">DATEDIF 日期差</el-button>
            <el-button size="small" @click="insertFunction('DATEADD')">DATEADD 日期加减</el-button>
            <el-button size="small" @click="insertFunction('TODAY')">TODAY 今天</el-button>
            <el-button size="small" @click="insertFunction('NOW')">NOW 现在</el-button>
            <el-button size="small" @click="insertFunction('YEAR')">YEAR 年</el-button>
            <el-button size="small" @click="insertFunction('MONTH')">MONTH 月</el-button>
            <el-button size="small" @click="insertFunction('DAY')">DAY 日</el-button>
          </template>
          
          <template v-else-if="formulaType === 'text'">
            <el-button size="small" @click="insertFunction('CONCAT')">CONCAT 拼接</el-button>
            <el-button size="small" @click="insertFunction('UPPER')">UPPER 大写</el-button>
            <el-button size="small" @click="insertFunction('LOWER')">LOWER 小写</el-button>
            <el-button size="small" @click="insertFunction('TRIM')">TRIM 去空格</el-button>
            <el-button size="small" @click="insertFunction('SUBSTR')">SUBSTR 截取</el-button>
            <el-button size="small" @click="insertFunction('REPLACE')">REPLACE 替换</el-button>
            <el-button size="small" @click="insertFunction('MONEY_CN')">金额大写</el-button>
          </template>
          
          <template v-else>
            <el-button size="small" @click="insertFunction('IF')">IF 条件</el-button>
            <el-button size="small" @click="insertOperator('==')">== 等于</el-button>
            <el-button size="small" @click="insertOperator('!=')">!= 不等于</el-button>
            <el-button size="small" @click="insertOperator('>')">&gt; 大于</el-button>
            <el-button size="small" @click="insertOperator('>=')">&gt;= 大于等于</el-button>
            <el-button size="small" @click="insertOperator('<')">&lt; 小于</el-button>
            <el-button size="small" @click="insertOperator('<=')">&lt;= 小于等于</el-button>
            <el-button size="small" @click="insertOperator('&&')">AND 且</el-button>
            <el-button size="small" @click="insertOperator('||')">OR 或</el-button>
          </template>
        </div>
      </div>
      
      <div class="formula-input">
        <div class="field-group-title">公式表达式</div>
        <el-input
          v-model="localFormula"
          type="textarea"
          :rows="3"
          placeholder="点击上方字段和运算符，或直接输入公式"
          @input="onFormulaChange"
        />
        <div class="formula-preview">
          <span class="preview-label">预览：</span>
          <code>{{ previewFormula }}</code>
        </div>
      </div>
      
      <div v-if="formulaType === 'condition'" class="formula-condition-result">
        <div class="field-group-title">条件结果</div>
        <el-form label-width="80px" size="small">
          <el-form-item label="满足时">
            <el-input v-model="conditionTrue" placeholder="条件为真时的值" @input="onConditionChange" />
          </el-form-item>
          <el-form-item label="不满足时">
            <el-input v-model="conditionFalse" placeholder="条件为假时的值" @input="onConditionChange" />
          </el-form-item>
        </el-form>
      </div>
    </div>
    
    <div class="formula-help">
      <el-collapse>
        <el-collapse-item title="使用帮助" name="help">
          <div class="help-content">
            <p><strong>数学计算示例：</strong></p>
            <ul>
              <li><code>{单价} * {数量}</code> - 单价乘以数量</li>
              <li><code>SUM({字段1}, {字段2}, {字段3})</code> - 多字段求和</li>
              <li><code>ROUND({金额} * 0.1, 2)</code> - 计算10%并保留2位小数</li>
            </ul>
            <p><strong>日期计算示例：</strong></p>
            <ul>
              <li><code>DATEDIF({开始日期}, {结束日期}, 'd')</code> - 计算天数差</li>
              <li><code>DATEADD({申请日期}, 30, 'd')</code> - 日期加30天</li>
              <li><code>TODAY()</code> - 获取今天日期</li>
            </ul>
            <p><strong>条件表达式示例：</strong></p>
            <ul>
              <li><code>IF({金额} > 10000, '需审批', '自动通过')</code></li>
              <li><code>IF({类型} == '紧急', 1, 0)</code></li>
            </ul>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FormulaEditor',
  props: {
    formula: { type: String, default: '' },
    fields: { type: Array, default: () => [] }
  },
  emits: ['update:formula'],
  data() {
    return {
      localFormula: '',
      formulaType: 'math',
      conditionTrue: '',
      conditionFalse: ''
    }
  },
  computed: {
    availableFields() {
      return this.fields.filter(f => f.field && f.field !== this.currentField)
    },
    currentField() {
      return this.fields.find(f => f._editing)?.field || ''
    },
    previewFormula() {
      if (!this.localFormula) return '（空）'
      return this.localFormula
        .replace(/\{(\w+)\}/g, (match, fieldName) => {
          const field = this.fields.find(f => f.field === fieldName)
          return field ? `[${field.label}]` : match
        })
    }
  },
  watch: {
    formula: {
      immediate: true,
      handler(val) {
        this.localFormula = val || ''
        this.parseConditionFormula()
      }
    }
  },
  methods: {
    parseConditionFormula() {
      const ifMatch = this.localFormula.match(/^IF\((.+),\s*(.+),\s*(.+)\)$/)
      if (ifMatch) {
        this.formulaType = 'condition'
        this.localFormula = ifMatch[1].trim()
        this.conditionTrue = ifMatch[2].trim().replace(/^['"]|['"]$/g, '')
        this.conditionFalse = ifMatch[3].trim().replace(/^['"]|['"]$/g, '')
      }
    },
    onFormulaTypeChange() {
      this.localFormula = ''
      this.conditionTrue = ''
      this.conditionFalse = ''
      this.onFormulaChange()
    },
    insertField(fieldName) {
      this.localFormula += `{${fieldName}}`
      this.onFormulaChange()
    },
    insertOperator(op) {
      this.localFormula += ` ${op} `
      this.onFormulaChange()
    },
    insertFunction(func) {
      if (func === 'TODAY' || func === 'NOW') {
        this.localFormula += `${func}()`
      } else if (func === 'IF') {
        this.localFormula = `IF(条件, 真值, 假值)`
        this.formulaType = 'condition'
      } else {
        this.localFormula += `${func}()`
      }
      this.onFormulaChange()
    },
    onFormulaChange() {
      this.$emit('update:formula', this.localFormula)
    },
    onConditionChange() {
      if (this.localFormula && this.conditionTrue !== undefined) {
        const fullFormula = `IF(${this.localFormula}, '${this.conditionTrue}', '${this.conditionFalse}')`
        this.$emit('update:formula', fullFormula)
      }
    }
  }
}
</script>

<style scoped>
.formula-editor {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fafafa;
}

.formula-header {
  padding: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.formula-body {
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.field-group-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.field-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.field-chip {
  padding: 4px 8px;
  background: #ecf5ff;
  border: 1px solid #b3d8ff;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.field-chip:hover {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}

.operator-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.formula-input {
  margin-top: 8px;
}

.formula-preview {
  margin-top: 8px;
  padding: 8px 12px;
  background: #fff;
  border-radius: 4px;
  font-size: 13px;
}

.preview-label {
  color: #909399;
  margin-right: 8px;
}

.formula-preview code {
  color: #409eff;
}

.formula-help {
  border-top: 1px solid #e4e7ed;
}

.help-content {
  font-size: 12px;
  color: #606266;
  line-height: 1.8;
}

.help-content ul {
  padding-left: 20px;
  margin: 4px 0;
}

.help-content code {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  color: #e6a23c;
}
</style>
