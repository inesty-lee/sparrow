<template>
	<el-dialog
		v-model="visible"
		title="批量导入用户"
		width="620px"
		destroy-on-close
		@closed="$emit('closed')">

		<div class="import-steps">
			<div class="step-item">
				<span class="step-index">1</span>
				<span class="step-text">下载模板，按表头填写数据</span>
				<el-button type="primary" link :loading="templateLoading" @click="downloadTemplate">下载模板</el-button>
			</div>
			<div class="step-item">
				<span class="step-index">2</span>
				<span class="step-text">上传填写好的 Excel 文件</span>
			</div>
		</div>

		<el-upload
			ref="upload"
			drag
			:auto-upload="false"
			:limit="1"
			accept=".xlsx,.xls"
			:on-change="handleFileChange"
			:on-exceed="handleExceed">
			<el-icon class="upload-icon"><UploadFilled /></el-icon>
			<div class="el-upload__text">将文件拖到此处，或<em>点击选择</em></div>
			<template #tip>
				<div class="el-upload__tip">仅支持 .xlsx / .xls，单次导入建议不超过 500 行</div>
			</template>
		</el-upload>

		<!-- 导入结果 -->
		<div v-if="result" class="import-result">
			<el-alert
				:type="result.fail > 0 ? 'warning' : 'success'"
				:closable="false"
				show-icon>
				<template #title>
					导入完成：共 {{ result.total }} 行，成功 <b>{{ result.success }}</b> 行，失败 <b>{{ result.fail }}</b> 行
				</template>
			</el-alert>
			<el-table v-if="result.errors && result.errors.length" :data="result.errors" size="small" max-height="220" style="margin-top: 10px;">
				<el-table-column label="行号" prop="row" width="80" align="center"></el-table-column>
				<el-table-column label="失败原因" prop="message" show-overflow-tooltip></el-table-column>
			</el-table>
			<div v-if="result.success > 0" class="import-tip">
				导入用户的初始密码为 123456，首次登录后请提示用户修改；「部门」为必填列（登录需关联部门）。
			</div>
		</div>

		<template #footer>
			<el-button @click="visible = false">关闭</el-button>
			<el-button type="primary" :loading="importLoading" :disabled="!file" @click="submitImport">开始导入</el-button>
		</template>
	</el-dialog>
</template>

<script>
import { UploadFilled } from '@element-plus/icons-vue'

export default {
	name: 'ImportExcel',
	components: { UploadFilled },
	emits: ['success', 'closed'],
	data() {
		return {
			visible: true,
			file: null,
			importLoading: false,
			templateLoading: false,
			result: null
		}
	},
	methods: {
		handleFileChange(uploadFile) {
			this.file = uploadFile.raw
			this.result = null
		},
		handleExceed() {
			this.$refs.upload.clearFiles()
			this.$message.warning('一次只能上传一个文件，已清空重选')
		},
		async downloadTemplate() {
			this.templateLoading = true
			try {
				const blob = await this.$API.system.user.importTemplate.get()
				const url = window.URL.createObjectURL(new Blob([blob]))
				const link = document.createElement('a')
				link.href = url
				link.download = '用户导入模板.xlsx'
				link.click()
				window.URL.revokeObjectURL(url)
			} catch (e) {
				this.$message.error(e?.message || '模板下载失败')
			} finally {
				this.templateLoading = false
			}
		},
		async submitImport() {
			if (!this.file) {
				return
			}
			this.importLoading = true
			try {
				const formData = new FormData()
				formData.append('file', this.file)
				const res = await this.$API.system.user.import.post(formData)
				this.result = res.data
				if (this.result.fail === 0) {
					this.$message.success(`全部导入成功，共 ${this.result.success} 条`)
				}
				this.$emit('success')
			} catch (e) {
				this.$message.error(e?.message || '导入失败')
			} finally {
				this.importLoading = false
			}
		}
	}
}
</script>

<style scoped>
.import-steps {
	display: flex;
	flex-direction: column;
	gap: 8px;
	margin-bottom: 16px;
}

.step-item {
	display: flex;
	align-items: center;
	gap: 8px;
	font-size: 13px;
	color: #4b5058;
}

.step-index {
	width: 20px;
	height: 20px;
	border-radius: 50%;
	background: #6366f1;
	color: #fff;
	font-size: 12px;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.upload-icon {
	font-size: 44px;
	color: #a0a4ad;
	margin-bottom: 6px;
}

.import-result {
	margin-top: 14px;
}

.import-tip {
	margin-top: 8px;
	font-size: 12px;
	color: #8a8f99;
}
</style>
