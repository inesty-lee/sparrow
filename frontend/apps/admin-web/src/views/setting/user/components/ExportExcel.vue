<template>
	<el-dialog title="数据导出" v-model="visible" width="1300" :close-on-click-modal="false" destroy-on-close
			   @closed="$emit('closed')">
		<div class="export-template-container">
			<!-- 最左侧：模板列表 -->
			<div class="template-list-panel">
				<div class="panel-title">
					<span>模板列表</span>
					<el-button v-auth="'system:exportTemplate:save'" type="primary" icon="el-icon-plus" size="small" @click="createNewTemplate">新建</el-button>
				</div>
				<div class="panel-content">
					<div v-for="item in templateList" :key="item.id"
						 class="template-item"
						 :class="{ active: templateId === item.id }"
						 @click="selectTemplate(item.id)">
						<div class="template-info">
							<span class="template-name">{{ item.templateName }}</span>
							<el-tag v-if="item.isDefault === 1" size="small" type="success">默认</el-tag>
						</div>
						<div class="template-actions" @click.stop>
							<el-tooltip v-if="item.isDefault !== 1" content="设为默认" placement="top">
								<el-button v-auth="'system:exportTemplate:setDefault'" size="small" text @click="setAsDefault(item.id)">
									<el-icon><Star/></el-icon>
								</el-button>
							</el-tooltip>
							<el-tooltip v-else content="默认模板" placement="top">
								<el-button size="small" text style="color: #67c23a;">
									<el-icon><StarFilled/></el-icon>
								</el-button>
							</el-tooltip>
							<el-tooltip content="删除" placement="top">
								<el-button v-auth="'system:exportTemplate:delete'" size="small" text @click="deleteTemplate(item.id)">
									<el-icon><Delete/></el-icon>
								</el-button>
							</el-tooltip>
						</div>
					</div>
					<div v-if="templateList.length === 0" class="empty-tip">
						暂无模板，请点击上方"新建"按钮创建
					</div>
				</div>
			</div>

			<!-- 中间：可选字段 -->
			<div class="transfer-panel left-panel">
				<div class="panel-title">可选字段</div>
				<div class="panel-content">
					<el-checkbox-group v-model="leftChecked" class="checkbox-group">
						<div v-for="item in leftData" :key="item.key" class="checkbox-item">
							<el-checkbox :label="item.key">{{ item.label }}</el-checkbox>
						</div>
					</el-checkbox-group>
				</div>
			</div>

			<!-- 穿梭按钮 -->
			<div class="transfer-buttons">
				<el-button type="primary" @click="moveToRight" circle>
					<el-icon><ArrowRight/></el-icon>
				</el-button>
				<el-button type="primary" @click="moveToLeft" circle style="margin-right: 10px;">
					<el-icon><ArrowLeft/></el-icon>
				</el-button>
			</div>

			<!-- 右侧：已选字段 -->
			<div class="transfer-panel right-panel">
				<div class="panel-title">
					已选字段
					<el-button type="primary" link icon="el-icon-plus" @click="createNewHeader" size="small">
						新建父级表头
					</el-button>
				</div>
				<div class="panel-content right-content">
					<draggable v-model="rightData" group="right-fields" animation="300" handle=".drag-handle"
							   item-key="id" class="drag-container">
						<template #item="{ element: item }">
							<div class="right-item" :class="{ 'is-header': item.isHeader }">
								<div class="first-level">
									<div class="drag-handle" :class="{ 'header-drag-handle': item.isHeader }">
										<el-icon><Grid/></el-icon>
									</div>
									<el-input v-if="item.editing" v-model="item.label" size="small"
											  @blur="saveItemLabel(item)" @keyup.enter="saveItemLabel(item)"
											  :placeholder="item.isHeader ? '表头名称' : '字段名称'"/>
									<span v-else class="item-label" :class="{ 'header-label': item.isHeader }">
										<el-icon v-if="item.isHeader"><Folder/></el-icon>
										{{ item.label }}
										<el-tag v-if="item.isHeader" size="small" type="info" effect="plain">表头</el-tag>
									</span>
									<div class="item-actions">
										<el-button v-if="item.isHeader" size="small" text icon="el-icon-plus" @click="showAddSubMenu(item)">新增子表头</el-button>
										<el-button v-if="item.children && item.children.length"
												   :icon="item.expand ? 'el-icon-arrow-up' : 'el-icon-arrow-down'" size="small" text
												   @click="toggleExpand(item)"/>
										<el-button icon="el-icon-edit" size="small" text @click="startEdit(item)"/>
										<el-button icon="el-icon-delete" size="small" text @click="removeFromRight(item)"/>
									</div>
								</div>
								<div v-if="item.children && item.children.length && item.expand" class="second-level">
									<draggable v-model="item.children" group="child-fields" animation="300"
											   handle=".child-drag-handle" item-key="key">
										<template #item="{ element: child }">
											<div class="second-item">
												<div class="child-drag-handle"><el-icon><Grid/></el-icon></div>
												<el-input v-if="child.editing" v-model="child.label" size="small"
														  @blur="saveItemLabel(child)" @keyup.enter="saveItemLabel(child)"/>
												<span v-else class="child-label">{{ child.label }}</span>
												<div class="child-actions">
													<el-button icon="el-icon-edit" size="small" text @click="startEdit(child)"/>
													<el-button icon="el-icon-delete" size="small" text @click="removeChild(item, child)"/>
												</div>
											</div>
										</template>
									</draggable>
								</div>
							</div>
						</template>
					</draggable>
					<div v-if="rightData.length === 0" class="empty-tip">
						暂无已选字段，请从左侧添加或新建表头
					</div>
				</div>
			</div>
		</div>

		<!-- 表头结构预览 -->
		<div class="preview-section">
			<div class="preview-header">
				<span>表头结构预览</span>
			</div>
			<div class="preview-content table-preview">
				<el-table :data="tablePreviewData" border style="width: 100%" max-height="200">
					<el-table-column v-for="(column, index) in tableColumns" :key="index" :label="column.label" align="center">
						<template v-if="column.children && column.children.length">
							<el-table-column v-for="(child, childIndex) in column.children" :key="childIndex"
											 :label="child.label" align="center">
								<template #default><span class="preview-cell">示例数据</span></template>
							</el-table-column>
						</template>
						<template v-else>
							<span class="preview-cell">示例数据</span>
						</template>
					</el-table-column>
				</el-table>
				<div v-if="tableColumns.length === 0" class="preview-empty">
					<el-tag>暂无表头结构，请添加字段或表头</el-tag>
<!--					<el-empty style="height: 50px;" description="暂无表头结构，请添加字段或表头"/>-->
				</div>
			</div>
		</div>

		<!-- 底部：模板名称和保存 -->
		<div class="footer-buttons">
			<span class="template-label">模板名称：</span>
			<el-input v-model="templateName" placeholder="请输入模板名称" class="template-name-input"/>
			<el-button v-auth="'system:exportTemplate:save'" type="primary" @click="saveAsTemplate">保存模板</el-button>
		</div>

		<!-- 添加子字段对话框 -->
		<el-dialog v-model="addSubDialog.visible" title="添加子字段" width="400px">
			<div class="sub-field-select">
				<p class="dialog-tip">为表头 "{{ addSubDialog.headerLabel }}" 选择子字段：</p>
				<el-checkbox-group v-model="addSubDialog.selectedFields">
					<div v-for="item in availableLeftFields" :key="item.key" class="dialog-checkbox-item">
						<el-checkbox :label="item.key">{{ item.label }}</el-checkbox>
					</div>
				</el-checkbox-group>
			</div>
			<template #footer>
				<el-button @click="addSubDialog.visible = false">取消</el-button>
				<el-button type="primary" @click="confirmAddSubFields">确认添加</el-button>
			</template>
		</el-dialog>

		<template #footer>
			<el-button @click="visible = false">取 消</el-button>
			<el-button type="primary" :loading="isSaving" @click="handleExport">导出</el-button>
		</template>
	</el-dialog>
</template>

<script>
import formMix from "@/mixins/formMix"
import {ArrowLeft, ArrowRight, Delete, Folder, Grid, Star, StarFilled} from '@element-plus/icons-vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import draggable from 'vuedraggable'

export default {
	name: 'UserExportDialog',
	mixins: [formMix],
	emits: ['success', 'closed'],
	components: { draggable, Folder, Grid, Star, StarFilled, Delete, ArrowRight, ArrowLeft },
	data() {
		return {
			moduleType: 'user',
			templateName: '',
			leftData: [],
			rightData: [],
			leftChecked: [],
			addSubDialog: {
				visible: false,
				headerId: null,
				headerLabel: '',
				selectedFields: []
			},
			tablePreviewData: [{id: 1, dummy: '示例数据'}],
			templateList: [],
			templateId: null
		}
	},
	computed: {
		tableColumns() {
			return this.rightData.map(item => {
				if (item.isHeader) {
					return {
						label: item.label,
						children: item.children.map(child => ({
							label: child.label,
							prop: child.key
						}))
					}
				} else {
					return { label: item.label, prop: item.key }
				}
			})
		},
		availableLeftFields() {
			if (!this.addSubDialog.headerId) return []
			const header = this.rightData.find(item => item.id === this.addSubDialog.headerId)
			const existingKeys = header?.children?.map(child => child.key) || []
			return this.leftData.filter(item => !existingKeys.includes(item.key))
		}
	},
	methods: {
		async open() {
			this.visible = true
			await this.loadAvailableColumns()
			await this.loadTemplateList()
		},
		async loadAvailableColumns() {
			try {
				const res = await this.$API.system.exportTemplate.availableColumns.get(this.moduleType)
				if (res.code === 200 && res.data) {
					this.leftData = res.data.map(item => ({
						key: item.field,
						label: item.title,
						width: item.width,
						dict: item.dict
					}))
				}
			} catch (e) {
				console.error('加载可用字段失败', e)
			}
		},
		async loadTemplateList() {
			try {
				const res = await this.$API.system.exportTemplate.list.get(this.moduleType)
				if (res.code === 200 && res.data) {
					this.templateList = res.data
					if (res.data.length > 0) {
						const defaultTemplate = res.data.find(t => t.isDefault === 1) || res.data[0]
						await this.selectTemplate(defaultTemplate.id)
					} else {
						this.resetTemplate()
					}
				}
			} catch (e) {
				console.error('加载模板列表失败', e)
			}
		},
		async selectTemplate(id) {
			this.templateId = id
			await this.loadTemplateDetail(id)
		},
		async loadTemplateDetail(id) {
			try {
				const res = await this.$API.system.exportTemplate.detail.get(id)
				if (res.code === 200 && res.data) {
					this.templateId = res.data.id
					this.templateName = res.data.templateName
					this.rightData = this.convertToRightData(res.data.columnConfig || [])
				}
			} catch (e) {
				console.error('加载模板详情失败', e)
			}
		},
		resetTemplate() {
			this.templateId = null
			this.templateName = ''
			this.rightData = []
		},
		createNewTemplate() {
			this.resetTemplate()
			this.templateName = '新模板'
		},
		async setAsDefault(id) {
			try {
				const res = await this.$API.system.exportTemplate.setDefault.put(id, this.moduleType)
				if (res.code === 200) {
					ElMessage.success('已设为默认模板')
					await this.loadTemplateList()
				}
			} catch (e) {
				console.error('设置默认模板失败', e)
				ElMessage.error('设置默认模板失败')
			}
		},
		async deleteTemplate(id) {
			try {
				await ElMessageBox.confirm('确定要删除该模板吗？', '提示', { type: 'warning' })
				const res = await this.$API.system.exportTemplate.delete.delete(id)
				if (res.code === 200) {
					ElMessage.success('删除成功')
					await this.loadTemplateList()
				}
			} catch (e) {
				if (e !== 'cancel') {
					console.error('删除模板失败', e)
					ElMessage.error('删除模板失败')
				}
			}
		},
		convertToRightData(columnConfig) {
			return columnConfig.map((col, index) => {
				if (col.children && col.children.length > 0) {
					return {
						id: 'header_' + Date.now() + '_' + index,
						label: col.title,
						isHeader: true,
						editing: false,
						expand: true,
						children: col.children.map(child => ({
							key: child.field,
							label: child.title,
							width: child.width,
							dict: child.dict,
							editing: false
						}))
					}
				} else {
					return {
						key: col.field,
						label: col.title,
						width: col.width,
						dict: col.dict,
						editing: false,
						id: 'field_' + Date.now() + '_' + index
					}
				}
			})
		},
		convertToColumnConfig() {
			return this.rightData.map(item => {
				if (item.isHeader) {
					return {
						field: item.id,
						title: item.label,
						children: (item.children || []).map(child => ({
							field: child.key,
							title: child.label,
							width: child.width,
							dict: child.dict
						}))
					}
				} else {
					return {
						field: item.key,
						title: item.label,
						width: item.width,
						dict: item.dict
					}
				}
			})
		},
		async saveAsTemplate() {
			if (!this.templateName) {
				ElMessage.warning('请输入模板名称')
				return
			}
			if (this.rightData.length === 0) {
				ElMessage.warning('请至少选择一个字段')
				return
			}
			const emptyHeaders = this.rightData.filter(item => item.isHeader && (!item.children || item.children.length === 0))
			if (emptyHeaders.length > 0) {
				const names = emptyHeaders.map(h => h.label).join('、')
				ElMessage.warning(`表头"${names}"没有子字段，请添加子字段或删除该表头`)
				return
			}
			try {
				const data = {
					id: this.templateId,
					templateName: this.templateName,
					moduleType: this.moduleType,
					columnConfig: this.convertToColumnConfig()
				}
				const res = await this.$API.system.exportTemplate.save.post(data)
				if (res.code === 200) {
					this.templateId = res.data
					ElMessage.success('模板保存成功')
					await this.loadTemplateList()
				}
			} catch (e) {
				console.error('保存模板失败', e)
				ElMessage.error('保存模板失败')
			}
		},
		async handleExport() {
			if (this.rightData.length === 0) {
				ElMessage.warning('请至少选择一个字段')
				return
			}
			const emptyHeaders = this.rightData.filter(item => item.isHeader && (!item.children || item.children.length === 0))
			if (emptyHeaders.length > 0) {
				const names = emptyHeaders.map(h => h.label).join('、')
				ElMessage.warning(`表头"${names}"没有子字段，请添加子字段或删除该表头`)
				return
			}
			try {
				const data = {
					templateId: this.templateId,
					columnConfig: this.convertToColumnConfig()
				}
				const res = await this.$API.system.user.export.post(data)
				if (res.code === 200) {
					ElMessage.success('导出任务已创建，请到待办中心查看进度')
					this.$router.push('/user-center/todo?tab=task')
				}
			} catch (e) {
				console.error('导出失败', e)
				ElMessage.error('导出失败')
			}
		},
		moveToRight() {
			const itemsToMove = this.leftData.filter(item => this.leftChecked.includes(item.key))
			itemsToMove.forEach(item => {
				if (!this.rightData.some(r => r.key === item.key && !r.isHeader)) {
					const newItem = {
						key: item.key,
						label: item.label,
						editing: false,
						id: 'field_' + Date.now() + '_' + Math.random()
					}
					this.rightData.push(newItem)
				}
			})
			this.leftChecked = []
		},
		removeFromRight(item) {
			const index = this.rightData.findIndex(i => i.id === item.id)
			if (index !== -1) {
				this.rightData.splice(index, 1)
			}
		},
		moveToLeft() {
			if (this.rightData.length > 0) {
				this.rightData.pop()
			}
		},
		createNewHeader() {
			const newHeader = {
				id: 'header_' + Date.now() + '_' + Math.random(),
				label: '新表头',
				isHeader: true,
				editing: true,
				expand: true,
				children: []
			}
			this.rightData.push(newHeader)
		},
		showAddSubMenu(header) {
			this.addSubDialog = {
				visible: true,
				headerId: header.id,
				headerLabel: header.label,
				selectedFields: []
			}
		},
		confirmAddSubFields() {
			const header = this.rightData.find(item => item.id === this.addSubDialog.headerId)
			if (header) {
				const selectedItems = this.leftData.filter(item =>
					this.addSubDialog.selectedFields.includes(item.key)
				)
				selectedItems.forEach(item => {
					if (!header.children.some(child => child.key === item.key)) {
						header.children.push({
							key: item.key,
							label: item.label,
							editing: false
						})
					}
				})
				header.expand = true
			}
			this.addSubDialog.visible = false
		},
		removeChild(header, child) {
			const index = header.children.findIndex(c => c.key === child.key)
			if (index !== -1) {
				header.children.splice(index, 1)
			}
		},
		startEdit(item) {
			item.editing = true
		},
		saveItemLabel(item) {
			item.editing = false
		},
		toggleExpand(item) {
			item.expand = !item.expand
		}
	}
}
</script>

<style scoped>
.export-template-container {
	display: flex;
	gap: 12px;
	margin-bottom: 16px;
}

.template-list-panel {
	width: 200px;
	border: 1px solid #dcdfe6;
	border-radius: 4px;
	background-color: #ffffff;
	display: flex;
	flex-direction: column;
	max-height: 400px;
}

.template-list-panel .panel-title {
	padding: 8px 12px;
	border-bottom: 1px solid #dcdfe6;
	background-color: #f5f7fa;
	font-size: 14px;
	font-weight: bold;
	display: flex;
	justify-content: space-between;
	align-items: center;
	flex-shrink: 0;
}

.template-list-panel .panel-content {
	flex: 1;
	overflow-y: auto;
	padding: 8px;
	min-height: 0;
}

.template-item {
	padding: 10px 12px;
	border-radius: 4px;
	cursor: pointer;
	margin-bottom: 6px;
	border: 1px solid transparent;
	transition: all 0.2s;
}

.template-item:hover {
	background-color: #f5f7fa;
}

.template-item.active {
	background-color: #ecf5ff;
	border-color: #409eff;
}

.template-info {
	display: flex;
	align-items: center;
	gap: 6px;
	margin-bottom: 6px;
}

.template-name {
	font-size: 14px;
	flex: 1;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.template-actions {
	display: flex;
	gap: 4px;
	justify-content: flex-end;
}

.transfer-panel {
	flex: 1;
	border: 1px solid #dcdfe6;
	border-radius: 4px;
	background-color: #ffffff;
	height: 400px;
	display: flex;
	flex-direction: column;
}

.panel-title {
	padding: 8px 12px;
	border-bottom: 1px solid #dcdfe6;
	background-color: #f5f7fa;
	font-size: 14px;
	font-weight: bold;
	display: flex;
	justify-content: space-between;
	align-items: center;
	flex-shrink: 0;
}

.panel-content {
	padding: 12px;
	flex: 1;
	overflow-y: auto;
	min-height: 0;
}

.left-panel .checkbox-group {
	display: flex;
	flex-direction: column;
	gap: 8px;
}

.checkbox-item {
	display: flex;
	align-items: center;
}

.transfer-buttons {
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	gap: 20px;
}

.right-content {
	display: flex;
	flex-direction: column;
	gap: 8px;
}

.drag-container {
	display: flex;
	flex-direction: column;
	gap: 8px;
}

.right-item {
	border: 1px solid #e4e7ed;
	border-radius: 4px;
	padding: 6px 8px;
	transition: all 0.3s;
	background-color: #ffffff;
}

.right-item.is-header {
	background-color: #f8f9fa;
	border-left: 3px solid #409eff;
}

.first-level {
	display: flex;
	align-items: center;
	gap: 4px;
	min-height: 32px;
}

.drag-handle {
	color: #909399;
	cursor: move;
	display: flex;
	align-items: center;
	margin-right: 4px;
	padding: 4px;
	border-radius: 4px;
}

.drag-handle:hover {
	background-color: #e4e7ed;
	color: #409eff;
}

.header-drag-handle {
	color: #409eff;
}

.child-drag-handle {
	color: #909399;
	cursor: move;
	display: flex;
	align-items: center;
	margin-right: 4px;
	padding: 2px 4px;
	border-radius: 4px;
}

.child-drag-handle:hover {
	background-color: #e4e7ed;
	color: #409eff;
}

.item-label {
	font-size: 14px;
	flex: 1;
	display: flex;
	align-items: center;
	gap: 4px;
	width: 140px;
}

.header-label {
	font-weight: bold;
	color: #409eff;
}

.item-actions,
.child-actions {
	display: flex;
	gap: 4px;
	flex-shrink: 0;
}

.second-level {
	margin-left: 24px;
	margin-top: 8px;
	border-left: 1px dashed #dcdfe6;
	padding-left: 8px;
}

.second-item {
	display: flex;
	align-items: center;
	gap: 4px;
	min-height: 28px;
	margin: 4px 0;
	padding: 2px 4px;
	border-radius: 4px;
	background-color: #ffffff;
}

.second-item:hover {
	background-color: #f5f7fa;
}

.child-label {
	font-size: 13px;
	color: #606266;
	flex: 1;
}

.empty-tip {
	color: #909399;
	font-size: 12px;
	text-align: center;
	padding: 20px 0;
}

.preview-section {
	border: 1px solid #dcdfe6;
	border-radius: 4px;
	background-color: #ffffff;
	margin-bottom: 16px;
}

.preview-header {
	padding: 8px 12px;
	border-bottom: 1px solid #dcdfe6;
	background-color: #f5f7fa;
	font-size: 14px;
	font-weight: bold;
}

.preview-content {
	padding: 12px;
	min-height: 100px;
}

.table-preview {
	overflow-x: auto;
}

.preview-cell {
	color: #909399;
	font-size: 12px;
}

.preview-empty {
	display: flex;
	justify-content: center;
	align-items: center;
	min-height: 90px;
}

.footer-buttons {
	display: flex;
	align-items: center;
	gap: 8px;
}

.template-label {
	font-size: 14px;
	font-weight: bold;
	white-space: nowrap;
}

.template-name-input {
	width: 200px;
}

:deep(.el-button.is-circle) {
	padding: 8px;
}

.dialog-tip {
	margin-bottom: 12px;
	font-size: 14px;
}

.dialog-checkbox-item {
	padding: 6px 0;
}

.sub-field-select {
	max-height: 300px;
	overflow-y: auto;
}

:deep(.el-table .el-table__header-wrapper th) {
	background-color: #f5f7fa;
	color: #303133;
	font-weight: 600;
}

:deep(.el-table--border) {
	border-radius: 4px;
}

.sortable-ghost {
	opacity: 0.5;
	background: #c8e9ff;
	border: 1px dashed #409eff;
}
</style>
