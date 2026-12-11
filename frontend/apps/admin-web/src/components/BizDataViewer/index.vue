<template>
	<div class="biz-data-viewer">
		<div v-for="(section, sIdx) in renderSections" :key="sIdx" class="biz-section">
			<div v-if="section.title" class="section-title">{{ section.title }}</div>
			<div class="biz-content">
				<div class="biz-grid" :style="{ '--biz-col': column }">
					<template v-for="(field, fIdx) in section.fields" :key="fIdx">
						<!-- 分割线：跨整行 -->
						<div v-if="field.type === 'divider'" class="biz-grid-divider">
							<el-divider content-position="left">{{ field.label }}</el-divider>
						</div>
						<!-- 普通字段 -->
						<div v-else class="biz-grid-cell" :style="{ gridColumn: `span ${field.renderSpan}` }">
							<div class="biz-grid-label">{{ field.label }}</div>
							<div class="biz-grid-value">
								<!-- 文本 -->
								<template v-if="field.type === 'text'">{{ field.value || '-' }}</template>
								<!-- 金额 -->
								<template v-else-if="field.type === 'money'">
									<span class="biz-value-money">{{ formatMoney(field.value) }}</span>
								</template>
								<!-- 日期 -->
								<template v-else-if="field.type === 'date'">{{ formatDate(field.value) }}</template>
								<!-- 日期时间 -->
								<template v-else-if="field.type === 'datetime'">{{ formatDateTime(field.value) }}</template>
								<!-- 文件 -->
								<template v-else-if="field.type === 'file'">
									<template v-if="field.fileList && field.fileList.length">
										<template v-for="(file, idx) in field.fileList" :key="idx">
										<!-- 有附件ID可弹预览；有URL直接打开；都没有(历史数据只有名称)则降级为纯文本 -->
										<el-link
											v-if="file.id"
											type="primary"
											style="margin-right: 8px;"
											@click="openFilePreview(file)"
										>
											<el-icon><Document /></el-icon>{{ file.name }}
										</el-link>
										<el-link
											v-else-if="file.url"
											type="primary"
											style="margin-right: 8px;"
											@click="openFileUrl(file)"
										>
											<el-icon><Document /></el-icon>{{ file.name }}
										</el-link>
										<span v-else class="biz-file-text" :title="file.name">{{ file.name }}</span>
									</template>
									</template>
									<span v-else>-</span>
								</template>
								<!-- 链接 -->
								<template v-else-if="field.type === 'link'">
									<el-link v-if="field.value" type="primary" :href="field.value" target="_blank">{{ field.value }}</el-link>
									<span v-else>-</span>
								</template>
								<!-- 富文本 -->
								<template v-else-if="field.type === 'html'">
									<div v-if="field.value" v-html="field.value"></div>
									<span v-else>-</span>
								</template>
								<!-- 图片 -->
								<template v-else-if="field.type === 'image'">
									<div v-if="field.imageList && field.imageList.length" style="display: flex; gap: 8px; flex-wrap: wrap;">
										<el-image
											v-for="(url, idx) in field.imageList"
											:key="idx"
											:src="url"
											:preview-src-list="field.imageList"
											:initial-index="idx"
											fit="cover"
											style="width: 80px; height: 80px; border-radius: 4px;"
											preview-teleported
										/>
									</div>
									<span v-else>-</span>
								</template>
								<!-- 标签 -->
								<template v-else-if="field.type === 'tag'">
									<el-tag v-if="field.value" :type="field.tagType || 'primary'" size="small">{{ field.value }}</el-tag>
									<span v-else>-</span>
								</template>
								<!-- 默认文本 -->
								<template v-else>{{ field.value || '-' }}</template>
							</div>
						</div>
					</template>
				</div>
			</div>
		</div>
		<el-empty v-if="renderSections.length === 0" description="无业务数据" :image-size="60" />

		<!-- 文件预览组件 -->
		<file-preview ref="filePreview" />
	</div>
</template>

<script>
import { Document } from '@element-plus/icons-vue'
import FilePreview from '@/components/FilePreview/index.vue'

export default {
	name: 'BizDataViewer',
	components: { Document, FilePreview },
	props: {
		// 业务展示配置 schema，支持两种格式：
		// 新格式：{ sections: [{ title, fields: [] }] }
		// 旧格式：{ fields: [] }（自动兼容）
		schema: {
			type: Object,
			default: () => ({})
		},
		// 业务数据对象
		data: {
			type: Object,
			default: () => ({})
		},
		// 列数
		column: {
			type: Number,
			default: 2
		}
	},
	computed: {
		// 预处理 schema，统一为 sections 格式，并预计算每个字段的渲染数据
		renderSections() {
			const rawSections = this.normalizeSections(this.schema)
			const data = this.data || {}
			return rawSections.map(section => {
				const fields = (section.fields || [])
					.map(field => {
						const item = { ...field }
						// 预取字段值（divider 无数据字段）
						item.value = field.type === 'divider' ? null : (data[field.field] ?? '')
						// 预计算跨度：divider 占整行，普通字段按配置，上限为 column
						let span = field.span || 1
						if (span > this.column) span = this.column
						item.renderSpan = field.type === 'divider' ? this.column : span
						// 文件类型：构建 {id, name} 列表
						if (field.type === 'file' && item.value) {
							item.fileList = this.buildFileList(item.value, field.fileIdField, data)
						}
						// 图片类型：构建 URL 列表
						if (field.type === 'image' && (item.value || (field.fileIdField && data[field.fileIdField]))) {
							item.imageList = this.buildImageList(item.value, field.fileIdField, data)
						}
						return item
					})
					.filter(field => {
						// 分割线始终保留
						if (field.type === 'divider') return true
						// 隐藏字段过滤
						if (field.hidden === true) return false
						return true
					})
				return {
					title: section.title || '',
					fields: fields
				}
			}).filter(section => section.fields.length > 0)
		}
	},
	methods: {
		/**
		 * 统一 schema 为 sections 格式
		 */
		normalizeSections(schema) {
			if (!schema || !Array.isArray(schema.sections)) return []
			return schema.sections
		},
		/**
		 * 构建文件预览列表 {id, name, url}[]
		 * 支持两种数据形态：
		 * 1) 数组：动态表单上传控件存的对象数组 [{id,name,url},...]
		 * 2) 字符串：名称逗号分隔 + fileIdField 指向数据里的附件ID字段（业务审批双字段）
		 * @param value 当前字段的值
		 * @param fileIdField 关联的ID字段名（指向隐藏字段保存的附件ID）
		 * @param data 完整业务数据
		 */
		buildFileList(value, fileIdField, data) {
			// 上传控件直接存的对象数组：每个元素自带附件ID/URL
			if (Array.isArray(value)) {
				return value.map(item => {
					const obj = typeof item === 'object' && item !== null ? item : {}
					return {
						id: obj.id != null && obj.id !== '' ? String(obj.id) : '',
						name: obj.name || '',
						url: obj.url || ''
					}
				}).filter(f => f.name)
			}
			const names = String(value || '').split(',').filter(v => v)
			// ID缺失时不回退用名称当ID，避免点预览找不到附件；无ID的文件渲染为纯文本
			const ids = (fileIdField && data && data[fileIdField])
				? String(data[fileIdField]).split(',').filter(v => v)
				: []
			return names.map((name, i) => ({
				id: ids.length ? (ids[i] || '') : '',
				name: name
			}))
		},
		/**
		 * 构建图片URL列表
		 * @param value 当前字段的值（URL，逗号分隔）
		 * @param fileIdField 关联的ID字段名（如有则用ID生成URL）
		 * @param data 完整业务数据
		 */
		buildImageList(value, fileIdField, data) {
			if (fileIdField) {
				// 配了附件ID字段但数据缺失：没有合法地址就返回空，避免渲染破图
				if (!data[fileIdField]) return []
				const ids = String(data[fileIdField]).split(',').filter(v => v)
				return ids.map(id => this.$TOOL?.file?.viewFile?.(id) || id)
			}
			return String(value || '').split(',').filter(v => v)
		},
		/**
		 * 打开文件预览
		 */
		openFilePreview(file) {
			if (file && file.id) {
				this.$refs.filePreview.open(file)
			}
		},
		/**
		 * 通过外部URL打开文件预览（上传对象自带 url 时使用）
		 */
		openFileUrl(file) {
			if (file && file.url) {
				this.$refs.filePreview.openUrl(file.url, file.name)
			}
		},
		formatMoney(value) {
			if (!value) return '-'
			const num = parseFloat(value)
			if (isNaN(num)) return value
			return num.toLocaleString('zh-CN', { style: 'currency', currency: 'CNY' })
		},
		formatDate(value) {
			if (!value) return '-'
			if (typeof value === 'string' && value.length <= 10) return value
			const date = new Date(value)
			if (isNaN(date.getTime())) return value
			return date.toLocaleDateString('zh-CN')
		},
		formatDateTime(value) {
			if (!value) return '-'
			const date = new Date(value)
			if (isNaN(date.getTime())) return value
			return date.toLocaleString('zh-CN')
		}
	}
}
</script>

<style scoped>
.biz-data-viewer .biz-section {
	margin-bottom: 16px;
}
.biz-data-viewer .section-title {
	font-size: 15px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 10px;
	padding-left: 8px;
	border-left: 3px solid var(--el-color-primary);
}
.biz-data-viewer .biz-content {
	background: #fff;
	border-radius: 6px;
	overflow: hidden;
}
/* CSS Grid 布局，替代 el-descriptions，完全可控的 span 支持 */
.biz-grid {
	display: grid;
	grid-template-columns: repeat(var(--biz-col, 2), minmax(0, 1fr));
	border: 1px solid var(--el-border-color, #ebeef5);
	border-right: 0;
	border-bottom: 0;
}
.biz-grid-divider {
	grid-column: 1 / -1;
	padding: 0 12px;
	border-bottom: 1px solid var(--el-border-color, #ebeef5);
	border-right: 1px solid var(--el-border-color, #ebeef5);
	background: #fafafa;
}
.biz-grid-divider :deep(.el-divider) {
	margin: 10px 0;
}
.biz-grid-cell {
	display: flex;
	border-bottom: 1px solid var(--el-border-color, #ebeef5);
	border-right: 1px solid var(--el-border-color, #ebeef5);
	min-width: 0;
}
.biz-grid-label {
	width: 130px;
	min-width: 130px;
	padding: 8px 12px;
	background: #fafafa;
	font-weight: 500;
	color: var(--el-text-color-regular, #606266);
	border-right: 1px solid var(--el-border-color, #ebeef5);
	white-space: nowrap;
	display: flex;
	align-items: center;
	box-sizing: border-box;
}
.biz-grid-value {
	flex: 1;
	padding: 8px 12px;
	color: var(--el-text-color-primary, #303133);
	min-width: 0;
	word-break: break-all;
	box-sizing: border-box;
}
.biz-value-money {
	color: #e6a23c;
	font-weight: 500;
}
/* 无附件ID时的纯文本文件名（不可点击预览） */
.biz-file-text {
	color: #909399;
	margin-right: 8px;
	word-break: break-all;
}
</style>
