<template>
  <div class="sc-form-designer">
    <div class="designer-left">
      <div class="panel-title">字段类型</div>
      <div class="field-list">
        <div 
          v-for="field in fieldTypes" 
          :key="field.type" 
          class="field-item"
          draggable="true"
          @dragstart="handleDragStart($event, field)"
          @click="handleFieldClick(field)"
        >
          <el-icon><component :is="field.icon" /></el-icon>
          <span>{{ field.label }}</span>
        </div>
      </div>
    </div>
    
    <div class="designer-center">
      <div class="panel-title">
        <span>表单设计区域</span>
        <el-button type="primary" size="small" @click="handlePreview">预览</el-button>
      </div>
      <div 
        class="form-canvas"
        @dragover.prevent
        @drop="handleDrop"
      >
        <div v-if="!fields.length" class="empty-tip">
          从左侧拖拽字段到此处
        </div>
        <div v-else class="field-container">
          <div 
            v-for="(field, index) in fields" 
            :key="field._uid"
            class="field-wrapper"
            :class="{ active: activeIndex === index }"
            @click="activeIndex = index"
          >
            <div class="field-label">{{ field.label }}</div>
            <div class="field-type">[{{ getFieldTypeLabel(field.type) }}]</div>
            <div class="field-actions">
              <el-button type="primary" link size="small" @click.stop="moveField(index, -1)">
                <el-icon><ArrowUp /></el-icon>
              </el-button>
              <el-button type="primary" link size="small" @click.stop="moveField(index, 1)">
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <el-button type="danger" link size="small" @click.stop="removeField(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="designer-right">
      <div class="panel-title">字段属性</div>
      <div v-if="activeField" class="property-panel">
        <el-form label-width="80px" size="small">
          <el-form-item label="字段名">
            <el-input v-model="activeField.field" placeholder="英文字段名" @input="emitChange" />
          </el-form-item>
          <el-form-item label="标签">
            <el-input v-model="activeField.label" placeholder="显示标签" @input="emitChange" />
          </el-form-item>
          <el-form-item label="占位">
            <el-select v-model="activeField.span" style="width: 100%" @change="emitChange">
              <el-option :value="24" label="整行" />
              <el-option :value="12" label="半行" />
              <el-option :value="8" label="1/3行" />
              <el-option :value="6" label="1/4行" />
            </el-select>
          </el-form-item>
          <el-form-item label="占位提示">
            <el-input v-model="activeField.placeholder" placeholder="placeholder" @input="emitChange" />
          </el-form-item>
          <el-form-item label="必填">
            <el-switch v-model="activeField.required" @change="emitChange" />
          </el-form-item>
          <el-form-item label="禁用">
            <el-switch v-model="activeField.disabled" @change="emitChange" />
          </el-form-item>
          <el-form-item label="默认值">
            <el-input v-model="activeField.defaultValue" placeholder="字段默认值" @input="emitChange" />
          </el-form-item>
          
          <template v-if="activeField.type === 'input'">
            <el-form-item label="最大长度">
              <el-input-number v-model="activeField.maxlength" :min="0" @change="emitChange" />
            </el-form-item>
          </template>
          
          <template v-if="activeField.type === 'textarea'">
            <el-form-item label="行数">
              <el-input-number v-model="activeField.rows" :min="2" :max="10" @change="emitChange" />
            </el-form-item>
          </template>
          
          <template v-if="activeField.type === 'number'">
            <el-form-item label="最小值">
              <el-input-number v-model="activeField.min" @change="emitChange" />
            </el-form-item>
            <el-form-item label="最大值">
              <el-input-number v-model="activeField.max" @change="emitChange" />
            </el-form-item>
            <el-form-item label="步长">
              <el-input-number v-model="activeField.step" :min="0.1" :precision="1" @change="emitChange" />
            </el-form-item>
            <el-form-item label="精度">
              <el-input-number v-model="activeField.precision" :min="0" :max="10" @change="emitChange" />
            </el-form-item>
          </template>
          
          <template v-if="activeField.type === 'select' || activeField.type === 'radio' || activeField.type === 'checkbox'">
            <el-form-item label="选项">
              <div class="options-editor">
                <div v-for="(opt, i) in activeField.options" :key="i" class="option-row">
                  <el-input v-model="opt.label" placeholder="标签" style="width: 80px" @input="emitChange" />
                  <el-input v-model="opt.value" placeholder="值" style="width: 80px" @input="emitChange" />
                  <el-button type="danger" link @click="removeOption(i)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
                <el-button type="primary" link @click="addOption">+ 添加选项</el-button>
              </div>
            </el-form-item>
          </template>
          
          <template v-if="activeField.type === 'date' || activeField.type === 'datetime'">
            <el-form-item label="格式">
              <el-input v-model="activeField.format" placeholder="YYYY-MM-DD" @input="emitChange" />
            </el-form-item>
          </template>
          
          <template v-if="activeField.type === 'calculate'">
            <el-form-item label="公式类型">
              <el-select v-model="activeField.formulaType" style="width: 100%" @change="emitChange">
                <el-option value="math" label="数学计算" />
                <el-option value="date" label="日期计算" />
                <el-option value="text" label="文本处理" />
                <el-option value="condition" label="条件表达式" />
              </el-select>
            </el-form-item>
            <el-form-item label="精度">
              <el-input-number v-model="activeField.precision" :min="0" :max="10" @change="emitChange" />
            </el-form-item>
            <el-form-item label="公式">
              <FormulaEditor 
                v-model:formula="activeField.formula" 
                :fields="fields"
                @update:formula="emitChange"
              />
            </el-form-item>
          </template>
          
          <template v-if="activeField.type === 'upload'">
            <el-form-item label="最大数量">
              <el-input-number v-model="activeField.limit" :min="1" :max="20" @change="emitChange" />
            </el-form-item>
            <el-form-item label="文件类型">
              <el-input v-model="activeField.accept" placeholder="如: .pdf,.doc,.xlsx" @input="emitChange" />
            </el-form-item>
            <el-form-item label="提示文字">
              <el-input v-model="activeField.tip" placeholder="上传提示" @input="emitChange" />
            </el-form-item>
          </template>
        </el-form>
        
        <div class="linkage-section">
          <div class="section-header">
            <span>字段联动</span>
            <el-switch v-model="activeField.enableLinkage" @change="emitChange" />
          </div>
          <LinkageEditor 
            v-if="activeField.enableLinkage"
            v-model:linkageRules="activeField.linkageRules"
            :fields="fields"
            @update:linkageRules="emitChange"
          />
        </div>
      </div>
      <div v-else class="empty-tip">
        请选择一个字段
      </div>
    </div>
    
    <el-dialog v-model="previewVisible" title="表单预览" width="600px" destroy-on-close>
      <sc-form-render :schema="previewSchema" :model="previewData" />
    </el-dialog>
  </div>
</template>

<script>
import { 
  Delete, ArrowUp, ArrowDown, 
  Calendar, ChatDotSquare, Document, 
  List, Location, Money, 
  Picture, Timer, Select, EditPen,
  Operation
} from '@element-plus/icons-vue'
import scFormRender from './render.vue'
import FormulaEditor from './formulaEditor.vue'
import LinkageEditor from './linkageEditor.vue'

let uidCounter = 0

export default {
  name: 'scFormDesigner',
  components: {
    Delete, ArrowUp, ArrowDown,
    Calendar, ChatDotSquare, Document,
    List, Location, Money,
    Picture, Timer, Select, EditPen, Operation,
    scFormRender, FormulaEditor, LinkageEditor
  },
  props: {
    modelValue: { type: Object, default: () => null }
  },
  data() {
    return {
      fields: [],
      activeIndex: -1,
      previewVisible: false,
      previewData: {},
      previewSchema: { fields: [] },
      isInternalChange: false,
      fieldTypes: [
        { type: 'input', label: '单行文本', icon: 'EditPen', defaultValue: { type: 'input', field: '', label: '文本', placeholder: '', required: false, span: 24 } },
        { type: 'textarea', label: '多行文本', icon: 'ChatDotSquare', defaultValue: { type: 'textarea', field: '', label: '多行文本', placeholder: '', required: false, span: 24, rows: 3 } },
        { type: 'number', label: '数字', icon: 'Money', defaultValue: { type: 'number', field: '', label: '数字', placeholder: '', required: false, span: 12, min: 0, step: 1, precision: 0 } },
        { type: 'calculate', label: '计算字段', icon: 'Operation', defaultValue: { type: 'calculate', field: '', label: '计算结果', span: 12, formula: '', formulaType: 'math', precision: 2 } },
        { type: 'select', label: '下拉选择', icon: 'Select', defaultValue: { type: 'select', field: '', label: '下拉选择', placeholder: '请选择', required: false, span: 12, options: [] } },
        { type: 'radio', label: '单选框', icon: 'List', defaultValue: { type: 'radio', field: '', label: '单选', required: false, span: 24, options: [] } },
        { type: 'checkbox', label: '多选框', icon: 'List', defaultValue: { type: 'checkbox', field: '', label: '多选', required: false, span: 24, options: [] } },
        { type: 'date', label: '日期', icon: 'Calendar', defaultValue: { type: 'date', field: '', label: '日期', placeholder: '请选择日期', required: false, span: 12, format: 'YYYY-MM-DD' } },
        { type: 'datetime', label: '日期时间', icon: 'Timer', defaultValue: { type: 'datetime', field: '', label: '日期时间', placeholder: '请选择日期时间', required: false, span: 12, format: 'YYYY-MM-DD HH:mm:ss' } },
        { type: 'upload', label: '文件上传', icon: 'Picture', defaultValue: { type: 'upload', field: '', label: '附件', required: false, span: 24, limit: 5, accept: '', tip: '' } }
      ],
      linkageRules: []
    }
  },
  computed: {
    activeField() {
      return this.activeIndex >= 0 ? this.fields[this.activeIndex] : null
    }
  },
  watch: {
    modelValue: {
      immediate: true,
      handler(val) {
        if (this.isInternalChange) return
        if (val && val.fields && Array.isArray(val.fields)) {
          this.fields = val.fields.map(f => ({ ...f, _uid: f._uid || ++uidCounter }))
        } else {
          this.fields = []
        }
        this.activeIndex = -1
      }
    }
  },
  methods: {
    getFieldTypeLabel(type) {
      const field = this.fieldTypes.find(f => f.type === type)
      return field ? field.label : type
    },
    handleDragStart(e, field) {
      e.dataTransfer.setData('field', JSON.stringify(field.defaultValue))
    },
    handleFieldClick(field) {
      const newField = { ...field.defaultValue }
      newField.field = `field_${Date.now()}`
      newField._uid = ++uidCounter
      this.fields.push(newField)
      this.activeIndex = this.fields.length - 1
      this.emitChange()
    },
    handleDrop(e) {
      const fieldData = e.dataTransfer.getData('field')
      if (fieldData) {
        const field = JSON.parse(fieldData)
        field.field = `field_${Date.now()}`
        field._uid = ++uidCounter
        this.fields.push(field)
        this.activeIndex = this.fields.length - 1
        this.emitChange()
      }
    },
    moveField(index, direction) {
      const newIndex = index + direction
      if (newIndex < 0 || newIndex >= this.fields.length) return
      const temp = this.fields[index]
      this.fields[index] = this.fields[newIndex]
      this.fields[newIndex] = temp
      this.activeIndex = newIndex
      this.emitChange()
    },
    removeField(index) {
      this.fields.splice(index, 1)
      if (this.activeIndex >= this.fields.length) {
        this.activeIndex = this.fields.length - 1
      }
      this.emitChange()
    },
    addOption() {
      if (!this.activeField.options) {
        this.activeField.options = []
      }
      this.activeField.options.push({ label: '', value: '' })
      this.emitChange()
    },
    removeOption(index) {
      this.activeField.options.splice(index, 1)
      this.emitChange()
    },
    emitChange() {
      this.isInternalChange = true
      const exportFields = this.fields.map(f => {
        const { _uid, ...rest } = f
        return rest
      })
      this.$emit('update:modelValue', { fields: exportFields })
      this.$nextTick(() => {
        this.isInternalChange = false
      })
    },
    handlePreview() {
      const exportFields = this.fields.map(f => {
        const { _uid, ...rest } = f
        return rest
      })
      this.previewSchema = { fields: exportFields }
      this.previewData = {}
      this.previewVisible = true
    }
  }
}
</script>

<style scoped>
.sc-form-designer {
  display: flex;
  height: 100%;
  background: #f5f7fa;
  gap: 1px;
}

.designer-left {
  width: 200px;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.designer-right {
  width: 500px;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.designer-center {
  flex: 1;
  background: #fff;
  display: flex;
  flex-direction: column;
  min-width: 400px;
}

.panel-title {
  padding: 12px 16px;
  background: #f5f7fa;
  font-weight: 500;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.field-list {
  padding: 12px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.field-item {
  padding: 8px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  transition: all 0.2s;
  user-select: none;
}

.field-item:hover {
  border-color: #409eff;
  background: #ecf5ff;
}

.form-canvas {
  flex: 1;
  padding: 16px;
  overflow: auto;
}

.empty-tip {
  color: #909399;
  text-align: center;
  padding: 40px;
}

.field-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-wrapper {
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.2s;
}

.field-wrapper:hover {
  border-color: #409eff;
}

.field-wrapper.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.field-label {
  font-weight: 500;
}

.field-type {
  color: #909399;
  font-size: 12px;
}

.field-actions {
  margin-left: auto;
  display: flex;
  gap: 4px;
}

.property-panel {
  padding: 12px;
  overflow: auto;
}

.options-editor {
  width: 100%;
}

.option-row {
  display: flex;
  gap: 4px;
  margin-bottom: 4px;
}

.linkage-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e4e7ed;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: 500;
  font-size: 13px;
}
</style>
