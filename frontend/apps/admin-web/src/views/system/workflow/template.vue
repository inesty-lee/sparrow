<template>
  <el-container>
    <el-header>
      <div class="left-panel">
        <el-input v-model="search.name" placeholder="模板名称" clearable style="width: 200px; margin-right: 10px;" @keyup.enter="handleSearch" />
        <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
      </div>
      <div class="right-panel">
        <el-button v-auth="'system:wf:template:add'" type="primary" icon="el-icon-plus" @click="handleAdd">新增模板</el-button>
      </div>
    </el-header>
    <el-main class="nopadding">
      <scTable ref="table" :apiObj="apiObj" :params="search" row-key="id" stripe>
        <el-table-column label="模板名称" prop="name" min-width="150"></el-table-column>
        <el-table-column label="模板类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.templateType === 2 ? 'warning' : 'success'" size="small">{{ scope.row.templateTypeDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="描述" prop="description" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="表单状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.formSchema" type="success" size="small">已设计</el-tag>
            <el-tag v-else type="info" size="small">未设计</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="业务字段" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.bizDisplaySchema" type="warning" size="small">已配置</el-tag>
            <el-tag v-else type="info" size="small">未配置</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="流程状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.processDefinition" type="success" size="small">已设计</el-tag>
            <el-tag v-else type="info" size="small">未设计</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="state" width="100" align="center">
          <template #default="scope">
            <el-switch
              v-auth="'system:wf:template:update'"
              v-model="scope.row.state"
              :active-value="1"
              :inactive-value="0"
              @change="handleStateChange(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="170"></el-table-column>
        <el-table-column label="操作" fixed="right" align="center" width="400">
          <template #default="scope">
            <el-button type="primary" size="small" plain @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="scope.row.templateType === 1" type="warning" size="small" plain @click="handleDesignForm(scope.row)">设计表单</el-button>
            <el-button v-if="scope.row.templateType === 2" type="warning" size="small" plain @click="handleConfigBizFields(scope.row)">配置字段</el-button>
            <el-button type="success" size="small" plain @click="handleDesign(scope.row)">设计流程</el-button>
            <el-popconfirm title="确定删除此模板？" @confirm="handleDelete(scope.row)">
              <template #reference>
                <el-button v-auth="'system:wf:template:delete'" type="danger" size="small" plain>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </scTable>
    </el-main>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        <el-form-item label="模板类型" prop="templateType">
          <div class="type-cards">
            <div class="type-card" :class="{ active: form.templateType === 1 }" @click="form.templateType = 1">
              <div class="type-card-title">在线表单审批</div>
              <div class="type-card-desc">发起人在线填写表单后走审批，不关联业务数据。创建后点击【设计表单】绘制表单。</div>
            </div>
            <div class="type-card" :class="{ active: form.templateType === 2 }" @click="form.templateType = 2">
              <div class="type-card-title">业务单据审批</div>
              <div class="type-card-desc">由业务模块自动发起（如文章发布）。创建后点击【配置字段】选择业务模块并配置审批单展示字段。</div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入模板描述" />
        </el-form-item>
        <el-form-item label="排序号" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="designDialogVisible"
      :title="'流程设计 - ' + designTemplate.name"
      fullscreen
      destroy-on-close
      class="workflow-design-dialog"
    >
      <div class="workflow-design-container">
        <sc-workflow v-model="processDefinition"></sc-workflow>
      </div>
      <template #footer>
        <div class="design-footer">
          <el-button @click="designDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="designSaveLoading" @click="handleDesignSave">保存流程</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="formDesignDialogVisible"
      :title="'表单设计 - ' + formDesignTemplate.name"
      fullscreen
      destroy-on-close
      class="form-design-dialog"
    >
      <div class="form-design-container">
        <sc-form-designer v-model="formSchema"></sc-form-designer>
      </div>
      <template #footer>
        <div class="design-footer">
          <el-button @click="formDesignDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="formDesignSaveLoading" @click="handleFormDesignSave">保存表单</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 业务字段配置弹窗（可视化设计器） -->
    <el-dialog
      v-model="bizFieldDialogVisible"
      :title="'业务字段配置 - ' + bizFieldTemplate.name"
      fullscreen
      destroy-on-close
      class="biz-field-design-dialog"
    >
      <el-row :gutter="16" class="biz-designer">
        <!-- 字段库：勾选真实业务字段，自动带出中文名/类型/英文key -->
        <el-col :span="7">
          <div class="designer-toolbar">
            <span class="designer-toolbar-title">字段库</span>
            <el-tag v-if="!catalogLoading && catalogGroups.length > 0" size="small" type="success">勾选即展示</el-tag>
          </div>
          <div class="catalog-panel">
            <!-- 业务模块：业务人员在下拉中选择本模板对应的业务模块，再勾选字段 -->
            <el-select
              v-model="bizModule"
              placeholder="请选择业务模块（如：合同）"
              clearable
              filterable
              size="small"
              style="width: 100%; margin-bottom: 8px;"
              @change="onBizModuleChange"
            >
              <el-option v-for="m in moduleOptions" :key="m.value" :value="m.value" :label="m.name" />
            </el-select>
            <el-input v-model="catalogSearch" placeholder="搜索字段" size="small" clearable style="margin-bottom: 8px;" />
            <div v-if="catalogLoading" style="padding: 20px; text-align: center; color: #909399;">字段目录加载中...</div>
            <template v-else-if="catalogGroups.length > 0">
              <div v-for="group in catalogGroups" v-show="catalogGroupVisible(group)" :key="group.name" class="catalog-group">
                <div class="catalog-group-title">{{ group.name }}</div>
                <div
                  v-for="item in catalogGroupFields(group)"
                  :key="item.key"
                  class="catalog-item"
                  :class="{ 'is-checked': isCatalogChecked(item.key) }"
                  @click="toggleCatalogItem(group, item)"
                >
                  <el-checkbox :model-value="isCatalogChecked(item.key)" @click.stop />
                  <span class="catalog-label">{{ item.label }}</span>
                </div>
              </div>
            </template>
            <el-empty v-else :description="bizModule ? '该业务模块暂未接入字段目录，请联系管理员' : '请先选择业务模块，再勾选字段' " :image-size="50" />
          </div>
        </el-col>
        <!-- 设计区（拖拽排序） -->
        <el-col :span="9">
          <div class="designer-toolbar">
            <span class="designer-toolbar-title">设计区（拖拽排序）</span>
            <div>
              <el-button type="info" link @click="showDesignGuide = true">使用说明</el-button>
              <el-button type="primary" link @click="addBizSection">+ 添加分组</el-button>
            </div>
          </div>
          <div class="designer-list">
            <draggable v-model="bizSections" group="sections" animation="300" handle=".section-drag-handle" item-key="_uid">
              <template #item="{ element: section, index: sIdx }">
                <div class="section-card">
                  <div class="section-card-head">
                    <el-icon class="section-drag-handle"><Rank /></el-icon>
                    <el-input v-model="section.title" placeholder="分组标题（如：基本信息，可留空）" size="small" style="flex: 1;" />
                    <el-button type="danger" link size="small" @click="bizSections.splice(sIdx, 1)">删除分组</el-button>
                  </div>
                  <draggable v-model="section.fields" group="fields" animation="300" handle=".field-drag-handle" item-key="_uid">
                    <template #item="{ element: field, index: fIdx }">
                      <div class="field-row">
                        <el-icon class="field-drag-handle"><Rank /></el-icon>
                        <!-- 手工新增且未填key的字段行：补填英文key（一般用不到） -->
                        <el-input
                          v-if="field.type !== 'divider' && !field.field"
                          v-model="field.field"
                          placeholder="英文key"
                          size="small"
                          class="field-key-input"
                        />
                        <el-tag v-if="field.type === 'divider'" size="small" type="info" class="field-divider-tag">分割线</el-tag>
                        <!-- 显示标签为主文本 -->
                        <el-input v-model="field.label" placeholder="显示标签" size="small" :title="field.field" class="field-label-input" />
                        <!-- 目录字段类型只读展示；仅手工新增字段显示类型下拉 -->
                        <el-tag v-if="field.type !== 'divider' && field.typeLocked" size="small" effect="plain" class="field-type-readonly">{{ typeText(field.type) }}</el-tag>
                        <el-select v-else-if="field.type !== 'divider'" v-model="field.type" size="small" class="field-type-select" placeholder="类型">
                          <el-option value="text" label="文本" />
                          <el-option value="money" label="金额" />
                          <el-option value="date" label="日期" />
                          <el-option value="datetime" label="日期时间" />
                          <el-option value="file" label="文件" />
                          <el-option value="image" label="图片" />
                          <el-option value="link" label="链接" />
                          <el-option value="html" label="富文本" />
                          <el-option value="divider" label="分割线" />
                          <el-option value="tag" label="标签" />
                        </el-select>
                        <!-- 附件ID：目录勾选已自动关联，仅手工添加为空时才出现 -->
                        <el-input v-if="(field.type === 'file' || field.type === 'image') && !field.fileIdField" v-model="field.fileIdField" placeholder="附件ID(选填)" size="small" class="field-fileid-input" />
                        <!-- 标签颜色（仅状态类字段） -->
                        <el-select v-if="field.type === 'tag'" v-model="field.tagType" size="small" class="field-tagcolor-select">
                          <el-option value="primary" label="蓝色" />
                          <el-option value="success" label="绿色" />
                          <el-option value="warning" label="橙色" />
                          <el-option value="danger" label="红色" />
                          <el-option value="info" label="灰色" />
                        </el-select>
                        <!-- 整行：勾选=整行(适合长文本)，不勾选=半行 -->
                        <el-checkbox
                          v-if="field.type !== 'divider'"
                          :model-value="field.span === 2"
                          @change="field.span = $event ? 2 : 1"
                        >整行</el-checkbox>
                        <el-tooltip content="移除该字段" placement="top">
                          <el-button type="danger" link size="small" @click="section.fields.splice(fIdx, 1)">
                            <el-icon><Delete /></el-icon>
                          </el-button>
                        </el-tooltip>
                      </div>
                    </template>
                  </draggable>
                </div>
              </template>
            </draggable>
            <el-empty v-if="bizSections.length === 0" description="点击右上角添加分组" :image-size="60" />
          </div>
        </el-col>
        <!-- 实时预览 -->
        <el-col :span="8">
          <div class="designer-toolbar">
            <span class="designer-toolbar-title">实时预览</span>
          </div>
          <div class="designer-preview">
            <biz-data-viewer :schema="previewSchema" :data="mockData" :column="2" />
          </div>
        </el-col>
      </el-row>
      <template #footer>
        <div class="biz-field-footer">
          <div>
            <el-button @click="copyBizDesign">复制字段设计</el-button>
            <el-button @click="pasteBizDesign">粘贴字段设计</el-button>
          </div>
          <div>
            <el-button @click="bizFieldDialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="bizFieldSaveLoading" @click="handleBizFieldSave">保存配置</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <!-- 业务字段设计使用说明 -->
    <el-dialog
      v-model="showDesignGuide"
      title="业务字段设计说明"
      width="720px"
      top="5vh"
      destroy-on-close
    >
      <div class="design-guide">
        <h3>一、功能概述</h3>
        <p>本页面用于配置该业务发起审批时，详情页<b>展示哪些字段、按什么顺序和排版展示</b>。配置保存后，提交审批预览、审批处理页、流程详情等页面都会按此统一展示。</p>

        <h3>二、三步完成配置（推荐）</h3>
        <ol>
          <li><b>勾选字段</b>：左侧「字段库」已按真实业务数据整理好该业务的所有字段（已按基本信息、期限、客户等自动分组），<b>勾选</b>需要展示的字段即可，无需填写任何英文代码。可用顶部搜索框快速查找。</li>
          <li><b>调整展示</b>：中间设计区拖动字段左侧手柄（≡图标）调整先后顺序；长内容字段（备注等）可勾选「整行」占满整行。</li>
          <li><b>预览保存</b>：确认右侧实时预览效果后，点击「保存配置」生效。</li>
        </ol>
        <p>取消勾选某字段会把它从设计区移除；勾选时字段会自动归入对应分组，不需要手动建分组，也不能手动加字段（字段都来自左侧字段库）。</p>

        <h3>三、字段配置项说明</h3>
        <table class="guide-table">
          <thead>
            <tr><th style="width:100px">配置项</th><th>说明</th></tr>
          </thead>
          <tbody>
            <tr><td>显示标签</td><td>字段在详情页左侧显示的标题文字，可直接修改为想要的叫法。</td></tr>
            <tr><td>类型</td><td>字段的展示类型（文本/金额/日期等），从字段库勾选时已自动确定，无需选择。</td></tr>
            <tr><td>整行</td><td>勾选后该字段在详情页占满整行（适合备注、内容等长文本）；不勾选则与其它字段并排占半行。</td></tr>
            <tr><td>标签颜色</td><td>仅状态/分类类字段（如合同状态）使用，选择标签显示的颜色。</td></tr>
            <tr><td>删除</td><td>把该字段从展示配置里移除（点行尾的垃圾桶图标）。</td></tr>
          </tbody>
        </table>

        <h3>四、字段类型说明</h3>
        <table class="guide-table">
          <thead>
            <tr><th style="width:100px">类型</th><th style="width:120px">适用场景</th><th>说明</th></tr>
          </thead>
          <tbody>
            <tr><td>文本</td><td>普通文字</td><td>默认类型，直接显示字段值。</td></tr>
            <tr><td>金额</td><td>金额类字段</td><td>自动格式化为人民币货币格式（如 ¥1,234.00）。</td></tr>
            <tr><td>日期</td><td>日期字段</td><td>格式化为 YYYY/MM/DD 显示。</td></tr>
            <tr><td>日期时间</td><td>日期时间字段</td><td>格式化为 YYYY/MM/DD HH:mm:ss 显示。</td></tr>
            <tr><td>文件</td><td>附件字段</td><td>显示为可点击的文件名，点击弹出预览（附件关联已由目录自动带出）。</td></tr>
            <tr><td>图片</td><td>图片字段</td><td>显示缩略图，点击可大图预览（附件关联已由目录自动带出）。</td></tr>
            <tr><td>链接</td><td>URL字段</td><td>显示为可点击的链接，新窗口打开。</td></tr>
            <tr><td>富文本</td><td>HTML内容</td><td>按HTML格式渲染（如合同内容关键点等）。</td></tr>
            <tr><td>分割线</td><td>分组内分隔</td><td>显示一条分割线，用于字段较多时视觉分隔（一般由历史配置保留，新配置不会出现）。</td></tr>
            <tr><td>标签</td><td>状态/分类</td><td>以彩色标签形式显示（如合同状态：履行中、已终止），颜色可在字段行上调整。</td></tr>
          </tbody>
        </table>

        <h3>五、附件类字段</h3>
        <p>附件（合同附件、已盖章附件等）从字段库勾选即可：展示和预览所需的内容已全部自动关联，无需手动配置任何隐藏字段或ID。</p>

        <h3>六、实时预览</h3>
        <p>右侧实时预览当前配置效果（模拟数据），修改即刷新，方便随时确认排版。</p>

        <h3>七、使用建议</h3>
        <ul>
          <li>只从左侧字段库勾选需要展示的字段；字段库里没有的内容，请联系管理员补充，不要自行添加。</li>
          <li>内容较长的字段（备注、内容等）建议勾选「整行」占满整行。</li>
          <li>同一字段如需调整叫法，只改「显示标签」即可。</li>
          <li>配置完成后点击「保存配置」生效。</li>
        </ul>
      </div>
      <template #footer>
        <el-button type="primary" @click="showDesignGuide = false">我知道了</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script>
import scWorkflow from '@/components/scWorkflow'
import scFormDesigner from '@/components/scFormDesigner'
import draggable from 'vuedraggable'
import BizDataViewer from '@/components/BizDataViewer/index.vue'
import { InfoFilled, Rank, Delete } from '@element-plus/icons-vue'

export default {
  name: 'workflowTemplate',
  components: {
    'sc-workflow': scWorkflow,
    'sc-form-designer': scFormDesigner,
    draggable,
    BizDataViewer,
    InfoFilled,
    Rank,
    Delete
  },
  data() {
    return {
      apiObj: null,
      search: { name: '' },
      dialogVisible: false,
      dialogTitle: '新增模板',
      submitLoading: false,
      form: {
        id: null,
        name: '',
        templateType: 1,
        description: '',
        sort: 0
      },
      rules: {
        name: [{ required: true, message: '请输入模板名称', trigger: 'blur' }]
      },
      designDialogVisible: false,
      designSaveLoading: false,
      designTemplate: {},
      processDefinition: null,
      formDesignDialogVisible: false,
      formDesignSaveLoading: false,
      formDesignTemplate: {},
      formSchema: null,
      // 业务字段配置
      bizFieldDialogVisible: false,
      bizFieldSaveLoading: false,
      bizFieldTemplate: {},
      bizSections: [],
      showDesignGuide: false,
      // 字段库（后端字段目录）
      catalogGroups: [],
      catalogLoading: false,
      catalogSearch: '',
      // 业务模块（配置字段时业务人员选择，后端返回可用模块）
      moduleOptions: [],
      bizModule: ''
    }
  },
  computed: {
    // 预览用的 schema
    previewSchema() {
      return { sections: this.bizSections }
    },
    // 根据当前配置生成模拟数据
    mockData() {
      return this.generateMockData()
    }
  },
  created() {
    this.apiObj = this.$API.workflow.workflow.template.page
  },
  methods: {
    handleSearch() {
      this.$refs.table.refresh()
    },
    handleAdd() {
      this.dialogTitle = '新增模板'
      this.form = { id: null, name: '', templateType: 1, description: '', sort: 0 }
      this.dialogVisible = true
    },
    async handleEdit(row) {
      this.dialogTitle = '编辑模板'
      try {
        const res = await this.$API.workflow.workflow.template.detail.get(row.id)
        this.form = {
          id: res.data.id,
          name: res.data.name,
          templateType: res.data.templateType || 1,
          description: res.data.description,
          sort: res.data.sort
        }
        this.dialogVisible = true
      } catch (e) {
        this.$message.error(e.message || '获取详情失败')
      }
    },
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
        this.submitLoading = true
        const submitData = { ...this.form }
        if (this.form.id) {
          try {
            const res = await this.$API.workflow.workflow.template.detail.get(this.form.id)
            if (res.data.processDefinition) {
              submitData.processDefinition = res.data.processDefinition
            }
            if (res.data.formSchema) {
              submitData.formSchema = res.data.formSchema
            }
            if (res.data.bizDisplaySchema) {
              submitData.bizDisplaySchema = res.data.bizDisplaySchema
            }
          } catch (e) {
          }
        }
        await this.$API.workflow.workflow.template.save.post(submitData)
        this.$message.success('保存成功')
        this.dialogVisible = false
        this.$refs.table.refresh()
      } catch (e) {
        if (e !== false) {
          this.$message.error(e.message || '保存失败')
        }
      } finally {
        this.submitLoading = false
      }
    },
    async handleDelete(row) {
      try {
        await this.$API.workflow.workflow.template.delete.delete(row.id)
        this.$message.success('删除成功')
        this.$refs.table.refresh()
      } catch (e) {
        this.$message.error(e.message || '删除失败')
      }
    },
    async handleStateChange(row) {
      try {
        await this.$API.workflow.workflow.template.updateState.post(row.id, row.state)
        this.$message.success('状态更新成功')
      } catch (e) {
        this.$message.error(e.message || '状态更新失败')
        row.state = row.state === 1 ? 0 : 1
      }
    },
    async handleDesign(row) {
      this.designTemplate = { ...row }
      try {
        const res = await this.$API.workflow.workflow.template.detail.get(row.id)
        if (res.data.processDefinition) {
          this.processDefinition = JSON.parse(res.data.processDefinition)
        } else {
          this.processDefinition = {
            nodeName: "发起人",
            type: 0,
            nodeRoleList: [],
            childNode: null
          }
        }
        this.designDialogVisible = true
      } catch (e) {
        this.$message.error(e.message || '获取模板详情失败')
      }
    },
    async handleDesignSave() {
      if (!this.processDefinition) {
        this.$message.warning('请先设计流程')
        return
      }
      if (!this.hasApproverNode(this.processDefinition)) {
        this.$message.warning('流程中至少需要一个审批节点')
        return
      }
      try {
        this.designSaveLoading = true
        const res = await this.$API.workflow.workflow.template.detail.get(this.designTemplate.id)
        await this.$API.workflow.workflow.template.save.post({
          id: this.designTemplate.id,
          name: this.designTemplate.name,
          templateType: this.designTemplate.templateType,
          description: this.designTemplate.description,
          sort: this.designTemplate.sort,
          formSchema: res.data.formSchema,
          bizDisplaySchema: res.data.bizDisplaySchema,
          processDefinition: JSON.stringify(this.processDefinition)
        })
        this.$message.success('流程保存成功')
        this.designDialogVisible = false
        this.$refs.table.refresh()
      } catch (e) {
        this.$message.error(e.message || '保存失败')
      } finally {
        this.designSaveLoading = false
      }
    },
    hasApproverNode(node) {
      if (!node) return false
      if (node.type === 1) return true
      if (node.childNode && this.hasApproverNode(node.childNode)) return true
      if (node.conditionNodes) {
        for (const cn of node.conditionNodes) {
          if (this.hasApproverNode(cn)) return true
          if (cn.childNode && this.hasApproverNode(cn.childNode)) return true
        }
      }
      return false
    },
    async handleDesignForm(row) {
      this.formDesignTemplate = { ...row }
      try {
        const res = await this.$API.workflow.workflow.template.detail.get(row.id)
        if (res.data.formSchema) {
          this.formSchema = JSON.parse(res.data.formSchema)
        } else {
          this.formSchema = { fields: [] }
        }
        this.formDesignDialogVisible = true
      } catch (e) {
        this.$message.error(e.message || '获取模板详情失败')
      }
    },
    async handleFormDesignSave() {
      if (!this.formSchema || !this.formSchema.fields || this.formSchema.fields.length === 0) {
        this.$message.warning('请至少添加一个表单字段')
        return
      }
      for (let i = 0; i < this.formSchema.fields.length; i++) {
        const field = this.formSchema.fields[i]
        if (!field.field || !field.label) {
          this.$message.warning(`第 ${i + 1} 个字段的字段名和标签不能为空`)
          return
        }
      }
      try {
        this.formDesignSaveLoading = true
        const res = await this.$API.workflow.workflow.template.detail.get(this.formDesignTemplate.id)
        await this.$API.workflow.workflow.template.save.post({
          id: this.formDesignTemplate.id,
          name: this.formDesignTemplate.name,
          templateType: this.formDesignTemplate.templateType,
          description: this.formDesignTemplate.description,
          sort: this.formDesignTemplate.sort,
          formSchema: JSON.stringify(this.formSchema),
          bizDisplaySchema: res.data.bizDisplaySchema,
          processDefinition: res.data.processDefinition
        })
        this.$message.success('表单保存成功')
        this.formDesignDialogVisible = false
        this.$refs.table.refresh()
      } catch (e) {
        this.$message.error(e.message || '保存失败')
      } finally {
        this.formDesignSaveLoading = false
      }
    },
    /**
     * 配置业务字段（模块发起类模板）：先选业务模块再勾选字段
     */
    async handleConfigBizFields(row) {
      this.bizFieldTemplate = { ...row }
      this.catalogGroups = []
      this.catalogSearch = ''
      this.bizModule = ''
      await this.loadBizModules()
      // 模板已绑定的业务模块自动选中（保存配置时会把所选模块写回模板 bizType，同一模块可绑定多个模板）
      const bound = row.bizType || ''
      if (bound && this.moduleOptions.some(m => m.value === bound)) {
        this.bizModule = bound
      }
      try {
        const res = await this.$API.workflow.workflow.template.detail.get(row.id)
        if (res.data.bizDisplaySchema) {
          const schema = JSON.parse(res.data.bizDisplaySchema)
          // 兼容新旧格式
          if (schema.sections) {
            // 新格式：分组结构
            this.bizSections = schema.sections.map(s => ({
              _uid: this.genUid(),
              title: s.title || '',
              fields: (s.fields || []).map(f => this.normalizeField(f))
            }))
          } else if (schema.fields) {
            // 旧格式：平铺字段，包装成一个无标题分组
            this.bizSections = [{
              _uid: this.genUid(),
              title: '',
              fields: schema.fields.map(f => this.normalizeField(f))
            }]
          } else {
            this.bizSections = []
          }
        } else {
          this.bizSections = []
        }
        this.bizFieldDialogVisible = true
        // 已有模块绑定则自动加载字段目录
        if (this.bizModule) {
          this.loadBizFieldCatalog()
        }
      } catch (e) {
        this.$message.error(e.message || '获取模板详情失败')
      }
    },
    /**
     * 加载可用业务模块列表（合同、五险一金等，供业务人员下拉选择）
     */
    async loadBizModules() {
      try {
        const res = await this.$API.workflow.workflow.bizField.modules.get()
        this.moduleOptions = res.data || []
      } catch (e) {
        this.moduleOptions = []
      }
    },
    /**
     * 切换业务模块：清空已勾选/加载的字段，重新拉取该模块的字段目录
     */
    async onBizModuleChange() {
      this.catalogSearch = ''
      if (this.bizSections && this.bizSections.length) {
        this.bizSections = []
      }
      this.catalogGroups = []
      if (this.bizModule) {
        this.loadBizFieldCatalog()
      }
    },
    /**
     * 按当前选中业务模块拉取字段目录
     */
    async loadBizFieldCatalog() {
      if (!this.bizModule) {
        this.catalogGroups = []
        return
      }
      this.catalogLoading = true
      try {
        const res = await this.$API.workflow.workflow.bizField.catalog.get({
          module: this.bizModule
        })
        this.catalogGroups = (res.data || []).map(g => ({
          name: g.name || '',
          fields: (g.fields || []).map(f => ({
            key: f.key,
            label: f.label || f.key,
            type: f.type || 'text',
            span: f.span || 1,
            fileIdField: f.fileIdField || '',
            tagType: f.tagType || 'primary',
            hint: f.hint || ''
          }))
        }))
      } catch (e) {
        this.catalogGroups = []
      } finally {
        this.catalogLoading = false
      }
    },
    // 某分组下（含搜索过滤）的字段
    catalogGroupFields(group) {
      const q = (this.catalogSearch || '').trim().toLowerCase()
      const list = group.fields || []
      if (!q) return list
      return list.filter(f => (f.label || '').toLowerCase().includes(q) || (f.key || '').toLowerCase().includes(q))
    },
    // 搜索后分组是否还有可见字段
    catalogGroupVisible(group) {
      const q = (this.catalogSearch || '').trim()
      return !q || this.catalogGroupFields(group).length > 0
    },
    // 字段当前是否已在设计区
    isCatalogChecked(key) {
      return (this.bizSections || []).some(s => (s.fields || []).some(f => f.field === key))
    },
    // 勾选/取消勾选：勾选即按目录分组加入设计区，取消即移除
    toggleCatalogItem(group, item) {
      if (this.isCatalogChecked(item.key)) {
        this.bizSections.forEach(s => {
          const idx = (s.fields || []).findIndex(f => f.field === item.key)
          if (idx > -1) s.fields.splice(idx, 1)
        })
      } else {
        let section = this.bizSections.find(s => s.title === group.name)
        if (!section) {
          section = { _uid: this.genUid(), title: group.name || '', fields: [] }
          this.bizSections.push(section)
        }
        if (!section.fields.some(f => f.field === item.key)) {
          section.fields.push({
            _uid: this.genUid(),
            field: item.key,
            label: item.label || item.key,
            span: item.span || 1,
            type: item.type || 'text',
            hidden: false,
            fileIdField: item.fileIdField || '',
            tagType: item.tagType || 'primary',
            // 目录带入的字段：类型由目录确定，设计区只读
            typeLocked: true
          })
        }
      }
    },
    /**
     * 生成唯一ID（用于 draggable item-key）
     */
    genUid() {
      return Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    },
    /**
     * 规范化字段配置（补全所有属性）
     */
    normalizeField(f) {
      return {
        _uid: this.genUid(),
        field: f.field || '',
        label: f.label || '',
        span: f.span || 1,
        type: f.type || 'text',
        hidden: f.hidden === true,
        fileIdField: f.fileIdField || '',
        tagType: f.tagType || 'primary',
        // 已保存的字段视为已定型（类型不再让用户重选），仅有值的字段才锁定
        typeLocked: !!f.field
      }
    },
    /**
     * 字段类型中文名（目录已定类型，设计区只读展示用）
     */
    typeText(type) {
      const map = { text: '文本', money: '金额', date: '日期', datetime: '日期时间', file: '文件', image: '图片', link: '链接', html: '富文本', tag: '标签', divider: '分割线' }
      return map[type] || type || '文本'
    },
    /**
     * 添加分组
     */
    addBizSection() {
      this.bizSections.push({
        _uid: this.genUid(),
        title: '',
        fields: []
      })
    },
    /**
     * 根据当前配置生成模拟数据（用于实时预览）
     */
    generateMockData() {
      const data = {}
      const htmlFields = ['contractContent', 'content', 'description', 'remark', 'summary']
      this.bizSections.forEach(section => {
        (section.fields || []).forEach(field => {
          if (field.type === 'divider' || !field.field) return
          if (field.type === 'html' || (field.type === 'text' && htmlFields.includes(field.field))) {
            data[field.field] = '<p>示例<b>富文本</b>内容，支持HTML标签</p>'
          } else if (field.type === 'money') {
            data[field.field] = '12345.67'
          } else if (field.type === 'date') {
            data[field.field] = '2024-01-15'
          } else if (field.type === 'datetime') {
            data[field.field] = '2024-01-15 14:30:00'
          } else if (field.type === 'file') {
            // 附件仅给名称示意；不构造假附件ID，预览处会按"无ID纯文本"展示，避免误导可点击
            data[field.field] = '示例文件.pdf,报告.docx'
          } else if (field.type === 'image') {
            if (field.fileIdField) {
              data[field.fileIdField] = ''
            } else {
              // 内联占位图，避免依赖外部图片服务
              const placeholder = `<svg xmlns="http://www.w3.org/2000/svg" width="80" height="80"><rect width="80" height="80" fill="#f0f2f5"/><text x="40" y="45" font-size="13" fill="#a8abb2" text-anchor="middle">图片</text></svg>`
              data[field.field] = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(placeholder)
            }
          } else if (field.type === 'link') {
            data[field.field] = 'https://example.com'
          } else if (field.type === 'tag') {
            data[field.field] = '示例标签'
          } else {
            data[field.field] = '示例文本'
          }
        })
      })
      return data
    },
    /**
     * 复制当前字段设计（跨模板复用：可粘贴到另一个模板的「配置字段」）
     */
    copyBizDesign() {
      const clean = this.bizSections.map(s => ({
        title: s.title || '',
        fields: (s.fields || []).map(f => {
          const { _uid, typeLocked, ...rest } = f
          return rest
        })
      }))
      localStorage.setItem('wf_biz_display_schema_draft', JSON.stringify(clean))
      this.$message.success('已复制字段设计，可到其他模板的「配置字段」里粘贴')
    },
    /**
     * 粘贴之前复制的字段设计，覆盖当前设计区内容
     */
    pasteBizDesign() {
      const raw = localStorage.getItem('wf_biz_display_schema_draft')
      if (!raw) {
        this.$message.warning('暂无可粘贴的字段设计，请先在某个模板点击「复制字段设计」')
        return
      }
      try {
        const data = JSON.parse(raw)
        if (!Array.isArray(data)) throw new Error('bad')
        this.bizSections = data.map(s => ({
          _uid: this.genUid(),
          title: (s && s.title) || '',
          fields: ((s && s.fields) || []).map(f => this.normalizeField(f))
        }))
        this.catalogSearch = ''
        this.$message.success('已粘贴字段设计，请确认业务模块一致后保存')
      } catch (e) {
        this.$message.error('粘贴内容无效')
      }
    },
    /**
     * 保存业务字段配置
     */
    async handleBizFieldSave() {
      // 模块发起模板必须先选业务模块（字段配置与模块绑定）
      if (!this.bizModule) {
        this.$message.warning('请先在上方选择业务模块')
        return
      }
      // 空配置引导：详情页至少要展示一个字段才有意义
      const fieldCount = this.bizSections.reduce((n, s) => n + (s.fields || []).length, 0)
      if (fieldCount === 0) {
        this.$message.warning('请先从左侧「字段库」勾选至少一个字段')
        return
      }
      // 验证字段配置
      for (let s = 0; s < this.bizSections.length; s++) {
        const section = this.bizSections[s]
        for (let i = 0; i < section.fields.length; i++) {
          const field = section.fields[i]
          if (field.type === 'divider') continue
          if (!field.field || !field.label) {
            this.$message.warning(`第 ${s + 1} 组第 ${i + 1} 个字段的字段名和标签不能为空`)
            return
          }
        }
      }

      try {
        this.bizFieldSaveLoading = true
        const res = await this.$API.workflow.workflow.template.detail.get(this.bizFieldTemplate.id)
        // 保存时清除 _uid、typeLocked（仅用于编辑器内部状态，不入库）
        const cleanSections = this.bizSections.map(s => ({
          title: s.title || '',
          fields: (s.fields || []).map(f => {
            const { _uid, typeLocked, ...rest } = f
            return rest
          })
        }))
        await this.$API.workflow.workflow.template.save.post({
          id: this.bizFieldTemplate.id,
          name: this.bizFieldTemplate.name,
          templateType: this.bizFieldTemplate.templateType,
          // 把所选业务模块绑定到模板（模块发起模板专属），后续发起审批/快照/回调由后端按模板绑定解析
          bizType: this.bizModule,
          description: this.bizFieldTemplate.description,
          sort: this.bizFieldTemplate.sort,
          formSchema: res.data.formSchema,
          processDefinition: res.data.processDefinition,
          bizDisplaySchema: JSON.stringify({ sections: cleanSections })
        })
        this.$message.success('业务字段配置保存成功')
        this.bizFieldDialogVisible = false
        this.$refs.table.refresh()
      } catch (e) {
        this.$message.error(e.message || '保存失败')
      } finally {
        this.bizFieldSaveLoading = false
      }
    }
  }
}
</script>

<style scoped>
/* 模板类型选择卡片 */
.type-cards {
	display: flex;
	flex-direction: column;
	gap: 10px;
	width: 100%;
}

.type-card {
	border: 1px solid #e4e7ec;
	border-radius: 10px;
	padding: 12px 14px;
	cursor: pointer;
	transition: all 0.2s;
	background: #fff;
}

.type-card:hover {
	border-color: #b6bdf5;
}

.type-card.active {
	border-color: #6366f1;
	background: #f5f6ff;
	box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.12);
}

.type-card-title {
	font-size: 14px;
	font-weight: 600;
	color: #17181c;
}

.type-card.active .type-card-title {
	color: #6366f1;
}

.type-card-desc {
	font-size: 12px;
	color: #8a8f99;
	line-height: 1.6;
	margin-top: 4px;
}

.dark .type-card {
	border-color: #2a2e37;
	background: #1d2027;
}

.dark .type-card:hover {
	border-color: #4a5060;
}

.dark .type-card.active {
	border-color: #6366f1;
	background: rgba(99, 102, 241, 0.08);
	box-shadow: 0 0 0 2px rgba(99, 102, 241, 0.15);
}

.dark .type-card-title {
	color: #e7e9ee;
}

.dark .type-card.active .type-card-title {
	color: #818cf8;
}

.dark .type-card-desc {
	color: #8b909c;
}

.workflow-design-container {
	height: calc(100vh - 140px);
	overflow: auto;
	background: #f6f8f9;
	display: flex;
	justify-content: center;
}
.form-design-container {
  height: calc(100vh - 140px);
  overflow: hidden;
}
.design-footer {
  text-align: center;
}
.form-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
/* 业务字段可视化设计器 */
.biz-designer {
  height: calc(100vh - 160px);
}
.designer-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 10px;
}
.designer-toolbar-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}
/* 配置弹窗底部：复制/粘贴 在左，取消/保存 在右 */
.biz-field-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}
.designer-list {
  max-height: calc(100vh - 220px);
  overflow-y: auto;
  padding-right: 4px;
}
.designer-preview {
  max-height: calc(100vh - 220px);
  overflow-y: auto;
  padding-right: 4px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
}
/* 字段库 */
.catalog-panel {
  max-height: calc(100vh - 220px);
  overflow-y: auto;
  padding-right: 4px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 10px 12px;
}
.catalog-group {
  margin-bottom: 10px;
}
.catalog-group-title {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  padding: 6px 0;
  border-bottom: 1px dashed #ebeef5;
  margin-bottom: 4px;
}
.catalog-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 5px 6px;
  border-radius: 4px;
  cursor: pointer;
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
}
.catalog-item:hover {
  background: #f5f7fa;
}
.catalog-item.is-checked .catalog-label {
  color: var(--el-color-primary);
}
.catalog-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}
.section-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  margin-bottom: 12px;
  overflow: hidden;
}
.section-card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}
.section-drag-handle,
.field-drag-handle {
  cursor: move;
  color: #c0c4cc;
  font-size: 16px;
}
.section-drag-handle:hover,
.field-drag-handle:hover {
  color: var(--el-color-primary);
}
.field-row {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  border-bottom: 1px solid #f0f0f0;
  flex-wrap: wrap;
}
.field-row:hover {
  background: #f9fafc;
}
/* 字段行内控件尺寸 */
.field-key-input {
  width: 110px;
  flex-shrink: 0;
}
.field-divider-tag {
  width: 90px;
  justify-content: center;
  flex-shrink: 0;
}
.field-label-input {
  flex: 1;
  min-width: 140px;
}
.field-type-select {
  width: 100px;
  flex-shrink: 0;
}
.field-fileid-input {
  width: 130px;
  flex-shrink: 0;
}
.field-tagcolor-select {
  width: 86px;
  flex-shrink: 0;
}
.field-row .el-checkbox {
  margin-right: 6px;
  flex-shrink: 0;
}
/* 目录确定类型的只读展示 */
.field-type-readonly {
  margin-right: 0;
  flex-shrink: 0;
  color: #909399;
  background: #f5f7fa;
}

/* 使用说明文档样式 */
.design-guide {
  max-height: 70vh;
  overflow-y: auto;
  line-height: 1.7;
  color: #303133;
  font-size: 14px;
}
.design-guide h3 {
  margin: 18px 0 8px;
  font-size: 15px;
  color: var(--el-color-primary);
}
.design-guide h3:first-child {
  margin-top: 0;
}
.design-guide p {
  margin: 6px 0;
}
.design-guide ol,
.design-guide ul {
  margin: 6px 0;
  padding-left: 22px;
}
.design-guide li {
  margin: 4px 0;
}
.design-guide b {
  color: #f56c6c;
}
.design-guide .guide-table {
  width: 100%;
  border-collapse: collapse;
  margin: 8px 0;
  font-size: 13px;
}
.design-guide .guide-table th,
.design-guide .guide-table td {
  border: 1px solid #ebeef5;
  padding: 6px 10px;
  text-align: left;
  vertical-align: top;
}
.design-guide .guide-table th {
  background: #f5f7fa;
  font-weight: 600;
  color: #606266;
}
</style>

<style>
.workflow-design-dialog .el-dialog__body,
.form-design-dialog .el-dialog__body {
  padding: 0;
}
.biz-field-design-dialog .el-dialog__body {
  padding: 15px 20px;
}
</style>
