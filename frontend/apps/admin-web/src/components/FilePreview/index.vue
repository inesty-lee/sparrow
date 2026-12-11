<template>
	<el-dialog 
		title="文件预览" 
		v-model="visible" 
		:width="previewWidth" 
		:close-on-click-modal="false"
		destroy-on-close
		@closed="handleClose">
		
		<!-- 加载中 -->
		<div v-if="loading" class="preview-loading">
			<el-icon class="is-loading"><Loading /></el-icon>
			<span>文件加载中...</span>
		</div>

		<!-- 图片预览 -->
		<div v-else-if="previewType === 'image'" class="preview-image">
			<el-image 
				:src="fileUrl" 
				:preview-src-list="[fileUrl]"
				:initial-index="0"
				fit="contain"
				style="max-width: 100%; max-height: 70vh;">
				<template #error>
					<div class="image-error">
						<el-icon><Picture /></el-icon>
						<span>图片加载失败</span>
					</div>
				</template>
			</el-image>
		</div>

		<!-- PDF预览 -->
		<div v-else-if="previewType === 'pdf'" class="preview-pdf">
			<iframe 
				:src="fileUrl" 
				style="width: 100%; height: 70vh; border: none;">
			</iframe>
		</div>

		<!-- Office文档预览 -->
		<div v-else-if="previewType === 'office'" class="preview-office">
			<div v-if="officePreviewError" class="office-error">
				<el-icon size="60"><Document /></el-icon>
				<p>Office文档预览失败</p>
				<p style="color: #999; font-size: 14px; margin-bottom: 20px;">可能原因：本地开发环境无法使用微软在线预览服务</p>
				<el-button type="primary" @click="handleDownload">
					<el-icon><Download /></el-icon>
					下载文件
				</el-button>
			</div>
			<iframe 
				v-else
				:src="officeViewerUrl" 
				style="width: 100%; height: 70vh; border: none;"
				@error="handleOfficeError">
			</iframe>
		</div>

		<!-- 文本文件预览 -->
		<div v-else-if="previewType === 'text'" class="preview-text">
			<pre style="max-height: 70vh; overflow: auto; background: #f5f5f5; padding: 15px; border-radius: 4px;">{{ textContent }}</pre>
		</div>

		<!-- 不支持预览 -->
		<div v-else class="preview-unsupported">
			<el-icon size="60"><Document /></el-icon>
			<p>该文件类型暂不支持在线预览</p>
			<p style="color: #999; font-size: 14px;">文件名：{{ fileName }}</p>
			<el-button type="primary" @click="handleDownload">
				<el-icon><Download /></el-icon>
				下载文件
			</el-button>
		</div>

		<template #footer>
			<div style="display: flex; justify-content: space-between; align-items: center;">
				<div style="color: #606266; font-size: 14px;">
					{{ fileName }}
				</div>
				<div>
					<el-button v-if="previewType !== 'unsupported'" @click="handleDownload">
						<el-icon><Download /></el-icon>
						下载文件
					</el-button>
					<el-button @click="visible = false">关闭</el-button>
				</div>
			</div>
		</template>
	</el-dialog>
</template>

<script>
import { Loading, Picture, Document, Download } from '@element-plus/icons-vue'

export default {
	name: 'FilePreview',
	components: {
		Loading,
		Picture,
		Document,
		Download
	},
	data() {
		return {
			visible: false,
			loading: false,
			fileUrl: '',           // 文件访问URL
			fileId: '',            // 文件ID
			fileName: '',          // 文件名
			previewType: '',       // 预览类型：image, pdf, office, text, unsupported
			textContent: '',       // 文本内容
			officeViewerUrl: '',   // Office在线预览URL
			officePreviewError: false  // Office预览错误标志
		}
	},
	computed: {
		previewWidth() {
			// 根据预览类型调整对话框宽度
			switch (this.previewType) {
				case 'image':
					return '60%'
				case 'pdf':
				case 'office':
					return '90%'
				case 'text':
					return '70%'
				default:
					return '500px'
			}
		}
	},
	methods: {
		/**
		 * 打开文件预览
		 * @param {Object} file - 文件对象，包含 id 和 name
		 */
		async open(file) {
			if (!file || !file.id) {
				this.$message.error('文件信息不完整')
				return
			}

			this.visible = true
			this.loading = true
			this.fileId = file.id
			this.fileName = file.name || file.id
			this.fileUrl = this.$TOOL.file.viewFile(file.id)

			// 判断文件类型
			this.previewType = this.getPreviewType(this.fileName)

			// 如果是文本文件，加载内容
			if (this.previewType === 'text') {
				await this.loadTextContent()
			}

			// 如果是Office文档，生成在线预览URL
			if (this.previewType === 'office') {
				this.officeViewerUrl = this.getOfficeViewerUrl(this.fileUrl)
				console.log('Office预览URL:', this.officeViewerUrl)

				// 检查是否是本地环境
				if (this.fileUrl.includes('localhost') || this.fileUrl.includes('127.0.0.1') || window.location.hostname === 'localhost') {
					console.warn('警告：本地开发环境无法使用微软Office在线预览服务')
					// 不直接显示错误，先尝试预览，如果失败再显示
					this.officePreviewError = false
				}
			}

			this.loading = false
		},

		/**
		 * 通过URL打开文件预览（用于外部URL，如e签宝临时下载URL）
		 * @param {String} url - 文件访问URL
		 * @param {String} fileName - 文件名
		 */
		async openUrl(url, fileName) {
			if (!url) {
				this.$message.error('文件URL不能为空')
				return
			}

			this.visible = true
			this.loading = true
			this.fileId = ''
			this.fileName = fileName || '未命名文件'
			this.fileUrl = url

			// 判断文件类型
			this.previewType = this.getPreviewType(this.fileName)

			// 如果是文本文件，加载内容
			if (this.previewType === 'text') {
				await this.loadTextContent()
			}

			// 如果是Office文档，生成在线预览URL
			if (this.previewType === 'office') {
				this.officeViewerUrl = this.getOfficeViewerUrl(this.fileUrl)
				// 外部URL（如e签宝）通常公网可访问，不强制本地环境检查
				this.officePreviewError = false
			}

			this.loading = false
		},

		/**
		 * Office预览错误处理
		 */
		handleOfficeError() {
			console.error('Office文档预览失败')
			this.officePreviewError = true
		},

		/**
		 * 根据文件名判断预览类型
		 */
		getPreviewType(fileName) {
			if (!fileName) return 'unsupported'

			const ext = fileName.split('.').pop().toLowerCase()

			// 图片类型
			const imageExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg']
			if (imageExts.includes(ext)) {
				return 'image'
			}

			// PDF
			if (ext === 'pdf') {
				return 'pdf'
			}

			// Office文档
			const officeExts = ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx']
			if (officeExts.includes(ext)) {
				return 'office'
			}

			// 文本文件
			const textExts = ['txt', 'log', 'md', 'json', 'xml', 'html', 'css', 'js', 'java', 'py', 'sql', 'yml', 'yaml', 'properties', 'conf', 'config']
			if (textExts.includes(ext)) {
				return 'text'
			}

			// 其他类型暂不支持
			return 'unsupported'
		},

		/**
		 * 加载文本文件内容
		 */
		async loadTextContent() {
			try {
				const response = await fetch(this.fileUrl)
				if (response.ok) {
					this.textContent = await response.text()
				} else {
					this.textContent = '文件内容加载失败'
				}
			} catch (error) {
				console.error('加载文本文件失败:', error)
				this.textContent = '文件内容加载失败'
			}
		},

		/**
		 * 获取Office在线预览URL
		 * 使用微软Office Online Viewer
		 */
		getOfficeViewerUrl(fileUrl) {
			// 需要完整的URL
			let absoluteUrl = fileUrl
			
			// 如果不是http开头，拼接当前域名
			if (!fileUrl.startsWith('http')) {
				absoluteUrl = `${window.location.origin}${fileUrl}`
			}
			
			console.log('原始文件URL:', fileUrl)
			console.log('绝对路径URL:', absoluteUrl)
			
			// 检查URL是否可以被公网访问
			// 微软Office Online Viewer要求文件必须公网可访问
			if (absoluteUrl.includes('localhost') || absoluteUrl.includes('127.0.0.1') || absoluteUrl.includes('0.0.0.0')) {
				console.warn('提示：本地开发环境的文件无法被微软服务访问，预览可能会失败')
			}
			
			return `https://view.officeapps.live.com/op/view.aspx?src=${encodeURIComponent(absoluteUrl)}`
		},

		/**
		 * 下载文件
		 * 通过附件ID预览的文件走 /download 接口（记录操作日志）
		 * 通过外部URL预览的文件直接使用原URL
		 */
		handleDownload() {
			// 通过附件ID预览的文件，走 download 接口记录日志
			if (this.fileId) {
				const downloadUrl = this.$TOOL.file.downloadFile(this.fileId)
				window.open(downloadUrl, '_blank')
				return
			}
			// 外部URL直接下载
			if (this.fileUrl) {
				window.open(this.fileUrl, '_blank')
			}
		},

		/**
		 * 关闭对话框
		 */
		handleClose() {
			this.fileUrl = ''
			this.fileId = ''
			this.fileName = ''
			this.previewType = ''
			this.textContent = ''
			this.officeViewerUrl = ''
			this.officePreviewError = false
		}
	}
}
</script>

<style scoped>
.preview-loading {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	height: 300px;
	color: #409eff;
	font-size: 16px;
}

.preview-loading .el-icon {
	font-size: 40px;
	margin-bottom: 10px;
}

.preview-image {
	display: flex;
	justify-content: center;
	align-items: center;
	min-height: 300px;
}

.image-error {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	width: 100%;
	height: 300px;
	background: #f5f7fa;
	color: #909399;
}

.image-error .el-icon {
	font-size: 60px;
	margin-bottom: 10px;
}

.preview-pdf,
.preview-office {
	width: 100%;
}

.preview-text {
	max-height: 70vh;
	overflow: auto;
}

.preview-unsupported {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 60px 20px;
	color: #909399;
}

.preview-unsupported p {
	margin: 10px 0;
}

.preview-unsupported .el-icon {
	color: #c0c4cc;
}

.office-error {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	height: 70vh;
	color: #909399;
}

.office-error p {
	margin: 10px 0;
}

.office-error .el-icon {
	color: #c0c4cc;
}
</style>