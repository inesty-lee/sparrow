<template>
  <el-form 
    ref="formRef" 
    :model="model" 
    :rules="computedRules" 
    :label-width="labelWidth"
  >
    <el-row :gutter="20">
      <template v-for="field in schema.fields" :key="field.field">
        <el-col v-show="isFieldVisible(field)" :span="field.span || 24">
          <el-form-item :label="field.label" :prop="field.field">
            <template v-if="field.type === 'input'">
              <el-input 
                v-model="model[field.field]" 
                :placeholder="field.placeholder"
                :maxlength="field.maxlength"
                :disabled="field.disabled"
                :readonly="disabled"
                clearable
                @input="onFieldChange(field)"
              />
            </template>
            
            <template v-else-if="field.type === 'textarea'">
              <el-input 
                v-model="model[field.field]" 
                type="textarea"
                :placeholder="field.placeholder"
                :rows="field.rows || 3"
                :disabled="field.disabled"
                :readonly="disabled"
                @input="onFieldChange(field)"
              />
            </template>
            
            <template v-else-if="field.type === 'number'">
              <el-input-number 
                v-model="model[field.field]" 
                :placeholder="field.placeholder"
                :min="field.min"
                :max="field.max"
                :step="field.step || 1"
                :precision="field.precision || 0"
                :disabled="field.disabled || disabled"
                style="width: 100%"
                @change="onFieldChange(field)"
              />
            </template>
            
            <template v-else-if="field.type === 'calculate'">
              <el-input 
                :model-value="getCalculatedValue(field)"
                readonly
                disabled
                style="width: 100%"
              >
                <template #prefix>
                  <span style="color: #409eff;">ƒ</span>
                </template>
              </el-input>
            </template>
            
            <template v-else-if="field.type === 'select'">
              <el-select 
                v-model="model[field.field]" 
                :placeholder="field.placeholder || '请选择'"
                :disabled="field.disabled || disabled"
                clearable
                style="width: 100%"
                @change="onFieldChange(field)"
              >
                <el-option 
                  v-for="opt in getFieldOptions(field)" 
                  :key="opt.value"
                  :label="opt.label" 
                  :value="opt.value"
                />
              </el-select>
            </template>
            
            <template v-else-if="field.type === 'radio'">
              <el-radio-group 
                v-model="model[field.field]"
                :disabled="field.disabled || disabled"
                @change="onFieldChange(field)"
              >
                <el-radio 
                  v-for="opt in getFieldOptions(field)" 
                  :key="opt.value"
                  :label="opt.value"
                >
                  {{ opt.label }}
                </el-radio>
              </el-radio-group>
            </template>
            
            <template v-else-if="field.type === 'checkbox'">
              <el-checkbox-group 
                v-model="model[field.field]"
                :disabled="field.disabled || disabled"
                @change="onFieldChange(field)"
              >
                <el-checkbox 
                  v-for="opt in getFieldOptions(field)" 
                  :key="opt.value"
                  :label="opt.value"
                >
                  {{ opt.label }}
                </el-checkbox>
              </el-checkbox-group>
            </template>
            
            <template v-else-if="field.type === 'date'">
              <el-date-picker 
                v-model="model[field.field]" 
                type="date"
                :placeholder="field.placeholder || '请选择日期'"
                :format="field.format || 'YYYY-MM-DD'"
                :value-format="field.format || 'YYYY-MM-DD'"
                :disabled="field.disabled || disabled"
                style="width: 100%"
                @change="onFieldChange(field)"
              />
            </template>
            
            <template v-else-if="field.type === 'datetime'">
              <el-date-picker 
                v-model="model[field.field]" 
                type="datetime"
                :placeholder="field.placeholder || '请选择日期时间'"
                :format="field.format || 'YYYY-MM-DD HH:mm:ss'"
                :value-format="field.format || 'YYYY-MM-DD HH:mm:ss'"
                :disabled="field.disabled || disabled"
                style="width: 100%"
                @change="onFieldChange(field)"
              />
            </template>
            
            <template v-else-if="field.type === 'upload'">
              <sc-upload-file
                v-model="model[field.field]"
                :limit="field.limit || 5"
                :accept="field.accept || ''"
                :disabled="field.disabled || disabled"
                :tip="field.tip || ''"
              />
            </template>
            
            <template v-else>
              <el-input 
                v-model="model[field.field]" 
                :placeholder="field.placeholder"
                :disabled="field.disabled"
                :readonly="disabled"
                @input="onFieldChange(field)"
              />
            </template>
          </el-form-item>
        </el-col>
      </template>
    </el-row>
  </el-form>
</template>

<script>
import scUploadFile from '@/components/scUpload/file.vue'

export default {
  name: 'scFormRender',
  components: { scUploadFile },
  props: {
    schema: { type: Object, default: () => ({ fields: [] }) },
    model: { type: Object, default: () => ({}) },
    labelWidth: { type: String, default: '100px' },
    disabled: { type: Boolean, default: false }
  },
  data() {
    return {
      fieldVisibility: {},
      fieldRequired: {},
      fieldOptions: {}
    }
  },
  computed: {
    computedRules() {
      const rules = {}
      if (this.schema.fields) {
        this.schema.fields.forEach(field => {
          const isRequired = this.fieldRequired[field.field] !== undefined 
            ? this.fieldRequired[field.field] 
            : field.required
          if (isRequired) {
            rules[field.field] = [
              { required: true, message: `请输入${field.label}`, trigger: 'blur' }
            ]
          }
        })
      }
      return rules
    }
  },
  mounted() {
    this.initModel()
    this.initFieldStates()
    this.applyInitialLinkage()
  },
  methods: {
    initModel() {
      if (this.schema.fields) {
        this.schema.fields.forEach(field => {
          if (this.model[field.field] === undefined) {
            // 优先使用字段配置的默认值
            if (field.defaultValue !== undefined && field.defaultValue !== null && field.defaultValue !== '') {
              this.model[field.field] = field.defaultValue
            } else if (field.type === 'checkbox' || field.type === 'upload') {
              this.model[field.field] = []
            } else if (field.type === 'number') {
              this.model[field.field] = field.min || 0
            } else if (field.type === 'calculate') {
              this.model[field.field] = 0
            } else {
              this.model[field.field] = ''
            }
          }
        })
      }
    },
    initFieldStates() {
      if (this.schema.fields) {
        this.schema.fields.forEach(field => {
          // 如果字段有联动规则且动作是show，默认先隐藏
          if (field.enableLinkage && field.linkageRules) {
            const hasShowRule = field.linkageRules.some(r => r.action === 'show')
            if (hasShowRule) {
              this.fieldVisibility[field.field] = false
            } else {
              this.fieldVisibility[field.field] = true
            }
          } else {
            this.fieldVisibility[field.field] = true
          }
          this.fieldRequired[field.field] = field.required
          if (field.options) {
            this.fieldOptions[field.field] = [...field.options]
          }
        })
      }
    },
    applyInitialLinkage() {
      // 初始化时应用所有联动规则
      this.schema.fields.forEach(field => {
        if (field.enableLinkage && field.linkageRules) {
          field.linkageRules.forEach(rule => {
            const triggerValue = this.model[rule.triggerField]
            let conditionMet = false
            
            switch (rule.condition) {
              case 'eq':
                conditionMet = triggerValue == rule.triggerValue
                break
              case 'ne':
                conditionMet = triggerValue != rule.triggerValue
                break
              case 'gt':
                conditionMet = Number(triggerValue) > Number(rule.triggerValue)
                break
              case 'gte':
                conditionMet = Number(triggerValue) >= Number(rule.triggerValue)
                break
              case 'lt':
                conditionMet = Number(triggerValue) < Number(rule.triggerValue)
                break
              case 'lte':
                conditionMet = Number(triggerValue) <= Number(rule.triggerValue)
                break
              case 'contains':
                conditionMet = String(triggerValue).includes(rule.triggerValue)
                break
              case 'changed':
                conditionMet = false // 初始化时不触发changed
                break
            }
            
            if (conditionMet) {
              switch (rule.action) {
                case 'show':
                  this.fieldVisibility[rule.targetField] = true
                  break
                case 'hide':
                  this.fieldVisibility[rule.targetField] = false
                  break
                case 'setValue':
                  this.model[rule.targetField] = this.evaluateValue(rule.actionValue)
                  break
                case 'setRequired':
                  this.fieldRequired[rule.targetField] = true
                  break
                case 'setOptional':
                  this.fieldRequired[rule.targetField] = false
                  break
                case 'setOptions':
                  if (rule.actionOptions && rule.actionOptions.length > 0) {
                    this.fieldOptions[rule.targetField] = rule.actionOptions
                      .filter(v => v)
                      .map(v => ({ label: v, value: v }))
                  }
                  break
              }
            }
          })
        }
      })
    },
    isFieldVisible(field) {
      return this.fieldVisibility[field.field] !== false
    },
    getFieldOptions(field) {
      return this.fieldOptions[field.field] || field.options || []
    },
    onFieldChange(changedField) {
      this.schema.fields.forEach(field => {
        if (field.enableLinkage && field.linkageRules) {
          this.applyLinkageRules(field, changedField)
        }
      })
    },
    applyLinkageRules(field, changedField) {
      if (!field.linkageRules) return
      
      field.linkageRules.forEach(rule => {
        if (rule.triggerField !== changedField.field) return
        
        const triggerValue = this.model[rule.triggerField]
        let conditionMet = false
        
        switch (rule.condition) {
          case 'eq':
            conditionMet = triggerValue == rule.triggerValue
            break
          case 'ne':
            conditionMet = triggerValue != rule.triggerValue
            break
          case 'gt':
            conditionMet = Number(triggerValue) > Number(rule.triggerValue)
            break
          case 'gte':
            conditionMet = Number(triggerValue) >= Number(rule.triggerValue)
            break
          case 'lt':
            conditionMet = Number(triggerValue) < Number(rule.triggerValue)
            break
          case 'lte':
            conditionMet = Number(triggerValue) <= Number(rule.triggerValue)
            break
          case 'contains':
            conditionMet = String(triggerValue).includes(rule.triggerValue)
            break
          case 'changed':
            conditionMet = true
            break
        }
        
        if (conditionMet) {
          switch (rule.action) {
            case 'show':
              this.fieldVisibility[rule.targetField] = true
              break
            case 'hide':
              this.fieldVisibility[rule.targetField] = false
              break
            case 'setValue':
              this.model[rule.targetField] = this.evaluateValue(rule.actionValue)
              break
            case 'setRequired':
              this.fieldRequired[rule.targetField] = true
              break
            case 'setOptional':
              this.fieldRequired[rule.targetField] = false
              break
            case 'setOptions':
              if (rule.actionOptions && rule.actionOptions.length > 0) {
                this.fieldOptions[rule.targetField] = rule.actionOptions
                  .filter(v => v)
                  .map(v => ({ label: v, value: v }))
              }
              break
          }
        }
      })
    },
    evaluateValue(valueExpr) {
      if (!valueExpr) return ''
      if (!valueExpr.includes('{')) return valueExpr
      
      let result = valueExpr
      result = result.replace(/\{(\w+)\}/g, (match, fieldName) => {
        return this.model[fieldName] || 0
      })
      
      try {
        return eval(result)
      } catch (e) {
        return result
      }
    },
    getCalculatedValue(field) {
      if (!field.formula) return ''
      
      let formula = field.formula
      formula = formula.replace(/\{(\w+)\}/g, (match, fieldName) => {
        const val = this.model[fieldName]
        return val !== undefined && val !== '' ? val : 0
      })
      
      try {
        let result = this.evaluateFormula(formula, field.formulaType)
        if (typeof result === 'number' && !isNaN(result)) {
          const precision = field.precision || 2
          result = Number(result.toFixed(precision))
        }
        this.model[field.field] = result
        return result
      } catch (e) {
        console.warn('公式计算错误:', e)
        return ''
      }
    },
    evaluateFormula(formula, type) {
      const mathFuncs = {
        SUM: (...args) => args.reduce((a, b) => a + Number(b), 0),
        AVG: (...args) => args.reduce((a, b) => a + Number(b), 0) / args.length,
        MAX: (...args) => Math.max(...args.map(Number)),
        MIN: (...args) => Math.min(...args.map(Number)),
        ROUND: (num, decimals = 0) => {
          const factor = Math.pow(10, decimals)
          return Math.round(Number(num) * factor) / factor
        },
        ABS: (num) => Math.abs(Number(num)),
        CEIL: (num) => Math.ceil(Number(num)),
        FLOOR: (num) => Math.floor(Number(num)),
        SQRT: (num) => Math.sqrt(Number(num)),
        POW: (base, exp) => Math.pow(Number(base), Number(exp))
      }
      
      const dateFuncs = {
        TODAY: () => new Date().toISOString().split('T')[0],
        NOW: () => new Date().toISOString().replace('T', ' ').substring(0, 19),
        YEAR: (date) => new Date(date).getFullYear(),
        MONTH: (date) => new Date(date).getMonth() + 1,
        DAY: (date) => new Date(date).getDate(),
        DATEDIF: (start, end, unit = 'd') => {
          const s = new Date(start)
          const e = new Date(end)
          const diff = e - s
          switch (unit) {
            case 'd': return Math.floor(diff / (1000 * 60 * 60 * 24))
            case 'm': return Math.floor(diff / (1000 * 60 * 60 * 24 * 30))
            case 'y': return Math.floor(diff / (1000 * 60 * 60 * 24 * 365))
            default: return Math.floor(diff / (1000 * 60 * 60 * 24))
          }
        },
        DATEADD: (date, days, unit = 'd') => {
          const d = new Date(date)
          switch (unit) {
            case 'd': d.setDate(d.getDate() + Number(days)); break
            case 'm': d.setMonth(d.getMonth() + Number(days)); break
            case 'y': d.setFullYear(d.getFullYear() + Number(days)); break
          }
          return d.toISOString().split('T')[0]
        }
      }
      
      const textFuncs = {
        CONCAT: (...args) => args.join(''),
        UPPER: (str) => String(str).toUpperCase(),
        LOWER: (str) => String(str).toLowerCase(),
        TRIM: (str) => String(str).trim(),
        SUBSTR: (str, start, length) => String(str).substring(start, start + length),
        REPLACE: (str, search, replace) => String(str).replace(new RegExp(search, 'g'), replace),
        LEN: (str) => String(str).length,
        MONEY_CN: (num) => this.numberToChinese(Number(num))
      }
      
      const conditionFuncs = {
        IF: (condition, trueVal, falseVal) => condition ? trueVal : falseVal
      }
      
      const allFuncs = { ...mathFuncs, ...dateFuncs, ...textFuncs, ...conditionFuncs }
      
      let expr = formula
      Object.keys(allFuncs).forEach(funcName => {
        const regex = new RegExp(`${funcName}\\(([^)]*)\\)`, 'gi')
        expr = expr.replace(regex, (match, args) => {
          const argList = this.parseArgs(args)
          const result = allFuncs[funcName](...argList)
          return result
        })
      })
      
      if (expr.includes('IF(')) {
        return this.evaluateConditionExpression(expr)
      }
      
      try {
        const safeExpr = expr.replace(/[^0-9+\-*/.()%\s]/g, '')
        return eval(safeExpr)
      } catch (e) {
        return expr
      }
    },
    parseArgs(argsStr) {
      if (!argsStr || argsStr.trim() === '') return []
      
      const args = []
      let current = ''
      let parenCount = 0
      let inString = false
      let stringChar = ''
      
      for (let i = 0; i < argsStr.length; i++) {
        const char = argsStr[i]
        
        if ((char === '"' || char === "'") && !inString) {
          inString = true
          stringChar = char
          continue
        }
        if (char === stringChar && inString) {
          inString = false
          continue
        }
        if (inString) {
          current += char
          continue
        }
        
        if (char === '(') parenCount++
        if (char === ')') parenCount--
        
        if (char === ',' && parenCount === 0) {
          args.push(this.parseArgValue(current.trim()))
          current = ''
        } else {
          current += char
        }
      }
      
      if (current.trim()) {
        args.push(this.parseArgValue(current.trim()))
      }
      
      return args
    },
    parseArgValue(value) {
      if (value === 'true') return true
      if (value === 'false') return false
      if (!isNaN(Number(value)) && value !== '') return Number(value)
      return value
    },
    evaluateConditionExpression(expr) {
      const ifMatch = expr.match(/IF\((.+),\s*(.+),\s*(.+)\)/i)
      if (ifMatch) {
        const condition = ifMatch[1].trim()
        const trueVal = this.parseArgValue(ifMatch[2].trim())
        const falseVal = this.parseArgValue(ifMatch[3].trim())
        
        let condResult = false
        try {
          condResult = eval(condition)
        } catch (e) {
          console.warn('条件计算错误:', e)
        }
        
        return condResult ? trueVal : falseVal
      }
      return expr
    },
    numberToChinese(num) {
      if (isNaN(num)) return ''
      const digits = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖']
      const units = ['', '拾', '佰', '仟']
      const bigUnits = ['', '万', '亿']
      
      const [intPart, decPart] = Math.abs(num).toFixed(2).split('.')
      let result = num < 0 ? '负' : ''
      
      const intStr = String(intPart)
      let zeroFlag = false
      
      for (let i = 0; i < intStr.length; i++) {
        const digit = Number(intStr[i])
        const pos = intStr.length - 1 - i
        const unitPos = pos % 4
        const bigUnitPos = Math.floor(pos / 4)
        
        if (digit === 0) {
          zeroFlag = true
          if (unitPos === 0 && bigUnitPos > 0) {
            result += bigUnits[bigUnitPos]
          }
        } else {
          if (zeroFlag) {
            result += digits[0]
            zeroFlag = false
          }
          result += digits[digit] + units[unitPos]
          if (unitPos === 0 && bigUnitPos > 0) {
            result += bigUnits[bigUnitPos]
          }
        }
      }
      
      result += '元'
      
      if (decPart && Number(decPart) > 0) {
        const jiao = Number(decPart[0])
        const fen = Number(decPart[1])
        if (jiao > 0) result += digits[jiao] + '角'
        if (fen > 0) result += digits[fen] + '分'
      } else {
        result += '整'
      }
      
      return result
    },
    validate() {
      return this.$refs.formRef.validate()
    },
    resetFields() {
      this.$refs.formRef.resetFields()
    }
  }
}
</script>
