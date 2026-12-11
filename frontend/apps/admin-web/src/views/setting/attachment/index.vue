<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-upload
					ref="uploadRef"
					:action="uploadUrl"
					:headers="uploadHeaders"
					:show-file-list="false"
					:on-success="handleUploadSuccess"
					:on-error="handleUploadError"
					:before-upload="beforeUpload"
					multiple
				>
					<el-button type="primary" icon="el-icon-upload">上传文件</el-button>
				</el-upload>
				<el-button v-auth="'system:attachment:delete'" type="danger" plain :disabled="selection.length === 0" @click="batchDelete" style="margin-left: 10px;">批量删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.fileName" placeholder="文件名" clearable style="width: 200px; margin-right: 10px;"></el-input>
					<el-select v-model="search.bizType" placeholder="业务类型" clearable style="width: 150px; margin-right: 10px;">
						<el-option label="默认" value="default"></el-option>
						<el-option label="头像" value="avatar"></el-option>
						<el-option label="文档" value="document"></el-option>
						<el-option label="图片" value="image"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
					<el-button icon="el-icon-refresh" @click="resetSearch">重置</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange" stripe>
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="文件名" prop="fileName" min-width="200" show-overflow-tooltip>
					<template #default="scope">
						<el-link type="primary" @click="previewOrDownload(scope.row)">
							<el-icon v-if="isImage(scope.row.fileExt)" class="file-icon"><el-icon-picture /></el-icon>
							<el-icon v-else-if="isDocument(scope.row.fileExt)" class="file-icon"><el-icon-document /></el-icon>
							<el-icon v-else class="file-icon"><el-icon-folder /></el-icon>
							{{ scope.row.fileName }}
						</el-link>
					</template>
				</el-table-column>
				<el-table-column label="文件大小" prop="fileSizeStr" width="120"></el-table-column>
				<el-table-column label="文件类型" prop="fileExt" width="100">
					<template #default="scope">
						<el-tag size="small">{{ scope.row.fileExt || '-' }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="业务类型" prop="bizType" width="100">
					<template #default="scope">
						<el-tag type="info" size="small">{{ scope.row.bizType || 'default' }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="存储类型" prop="storageType" width="100">
					<template #default="scope">
						<el-tag :type="scope.row.storageType === 'local' ? 'success' : 'warning'" size="small">
							{{ getStorageTypeLabel(scope.row.storageType) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="上传者" prop="uploaderName" width="120"></el-table-column>
				<el-table-column label="上传时间" prop="createTime" width="170"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="180">
					<template #default="scope">
						<el-button type="primary" link size="small" @click="previewOrDownload(scope.row)">
							{{ isImage(scope.row.fileExt) ? '预览' : '下载' }}
						</el-button>
						<el-button type="success" link size="small" @click="copyUrl(scope.row)">复制链接</el-button>
						<el-popconfirm title="确定删除该文件吗？" @confirm="handleDelete(scope.row)">
							<template #reference>
								<el-button v-auth="'system:attachment:delete'" type="danger" link size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<!-- 图片预览 -->
	<el-image-viewer
		v-if="previewVisible"
		:url-list="[previewUrl]"
		@close="previewVisible = false"
	/>
</template>

<script>
import scTable from "@/components/scTable/index.vue"
import config from "@/config"
import tool from "@/utils/tool"

export default {
	name: 'AttachmentManagement',
	components: {
		scTable
	},
	data() {
		return {
			apiObj: this.$API.system.attachment.page,
			search: {
				fileName: '',
				bizType: null
			},
			selection: [],
			previewVisible: false,
			previewUrl: ''
		}
	},
	computed: {
		uploadUrl() {
			return config.API_URL + '/attachment/upload'
		},
		uploadHeaders() {
			return {
				'Authorization': 'Bearer ' + tool.token.get()
			}
		}
	},
	methods: {
		// 搜索
		handleSearch() {
			this.$refs.table.reload(this.search)
		},
		// 重置搜索
		resetSearch() {
			this.search = {
				fileName: '',
				bizType: null
			}
			this.$refs.table.reload({})
		},
		// 上传成功
		handleUploadSuccess(response) {
			if (response.code === 200) {
				this.$message.success('上传成功')
				this.$refs.table.refresh()
			} else {
				this.$message.error(response.message || '上传失败')
			}
		},
		// 上传失败
		handleUploadError() {
			this.$message.error('上传失败')
		},
		// 上传前检查
		beforeUpload(file) {
			const maxSize = 50 * 1024 * 1024 // 50MB
			if (file.size > maxSize) {
				this.$message.error('文件大小不能超过50MB')
				return false
			}
			return true
		},
		// 删除
		async handleDelete(row) {
			try {
				let res = await this.$API.system.attachment.delete.delete(row.id)
				if (res.code === 200) {
					this.$message.success('删除成功')
					this.$refs.table.refresh()
				} else {
					this.$message.error(res.message || '删除失败')
				}
			} catch (e) {
				this.$message.error('删除失败')
			}
		},
		// 批量删除
		batchDelete() {
			this.$confirm(`确定删除选中的 ${this.selection.length} 个文件吗？`, '提示', {
				type: 'warning',
				confirmButtonText: '确定',
				cancelButtonText: '取消'
			}).then(async () => {
				try {
					let ids = this.selection.map(v => v.id)
					let res = await this.$API.system.attachment.deleteBatch.delete(ids)
					if (res.code === 200) {
						this.$message.success('批量删除成功')
						this.$refs.table.refresh()
					} else {
						this.$message.error(res.message || '批量删除失败')
					}
				} catch (e) {
					this.$message.error('批量删除失败')
				}
			}).catch(() => {})
		},
		// 预览或下载
		previewOrDownload(row) {
			if (this.isImage(row.fileExt)) {
				this.previewUrl = row.url
				this.previewVisible = true
			} else {
				window.open(config.API_URL + `/attachment/download/${row.id}`, '_blank')
			}
		},
		// 复制链接
		copyUrl(row) {
			const url = row.url.startsWith('http') ? row.url : (window.location.origin + row.url)
			navigator.clipboard.writeText(url).then(() => {
				this.$message.success('链接已复制')
			}).catch(() => {
				this.$message.error('复制失败')
			})
		},
		// 判断是否图片
		isImage(ext) {
			return ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg'].includes((ext || '').toLowerCase())
		},
		// 判断是否文档
		isDocument(ext) {
			return ['doc', 'docx', 'pdf', 'xls', 'xlsx', 'ppt', 'pptx', 'txt'].includes((ext || '').toLowerCase())
		},
		// 获取存储类型标签
		getStorageTypeLabel(type) {
			const map = {
				'local': '本地',
				'aliyun_oss': '阿里云OSS',
				'minio': 'MinIO'
			}
			return map[type] || type
		},
		// 选择变化
		selectionChange(selection) {
			this.selection = selection
		}
	}
}
</script>

<style scoped>
.el-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	height: auto !important;
	padding: 15px 20px;
}
.left-panel {
	display: flex;
	align-items: center;
}
.right-panel {
	display: flex;
	align-items: center;
}
.right-panel-search {
	display: flex;
	align-items: center;
}
.file-icon {
	margin-right: 5px;
	vertical-align: middle;
}
</style>
