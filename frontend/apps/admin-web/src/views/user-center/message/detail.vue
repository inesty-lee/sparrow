<template>
	<el-dialog v-model="visible" title="消息详情" width="780px" append-to-body @closed="handleClosed" destroy-on-close>
		<div v-loading="loading" class="message-detail">
			<div class="detail-head">
				<div class="head-top">
					<h3 class="detail-title">{{ message.title || '消息详情' }}</h3>
					<div class="head-tags">
						<el-tag :type="typeTag.type" size="small">{{ typeTag.text }}</el-tag>
						<el-tag v-if="hasReadStatus"
								:type="message.readStatus === 0 ? 'danger' : 'success'" size="small">
							{{ message.readStatus === 0 ? '未读' : '已读' }}
						</el-tag>
					</div>
				</div>
				<div class="detail-meta">
					<span class="meta-item">
						<el-icon><User/></el-icon>
						{{ message.senderName || '系统' }}
					</span>
					<span class="meta-item">
						<el-icon><Clock/></el-icon>
						<span v-time="message.ctime" format="yyyy-MM-dd hh:mm:ss"></span>
					</span>
				</div>
			</div>

			<div class="detail-body">
				<div class="body-title">消息内容</div>
				<div v-if="message.content" class="message-content" v-html="message.content"></div>
				<div v-else class="content-empty">暂无内容</div>
				<div v-if="message.link" class="detail-link" @click="handleGoLink">
					<el-icon><Link/></el-icon>
					<span>{{ message.link }}</span>
				</div>
				<div v-if="message.attachment" class="detail-link">
					<el-icon><Document/></el-icon>
					<a :href="message.attachment" target="_blank">点击下载附件</a>
				</div>
			</div>
		</div>
		<template #footer>
			<el-button v-if="message.link" type="primary" @click="handleGoLink">查看详情</el-button>
			<el-button @click="visible = false">关闭</el-button>
		</template>
	</el-dialog>
</template>

<script>
import {Clock, Document, Link, User} from '@element-plus/icons-vue'

export default {
	name: 'message-detail',
	components: { Clock, Document, Link, User },
	data() {
		return {
			visible: false,
			loading: false,
			message: {}
		}
	},
	computed: {
		hasReadStatus() {
			return this.message.readStatus !== undefined && this.message.readStatus !== null
		},
		typeTag() {
			const map = {
				1: {text: '系统通知', type: 'info'},
				2: {text: '业务消息', type: 'success'},
				3: {text: '待办事项', type: 'warning'}
			}
			return map[this.message.type] || {text: this.message.typeDesc || '消息', type: 'info'}
		}
	},
	methods: {
		async open(idOrRow) {
			this.visible = true
			// 消息管理直接传列表行，消息中心传消息ID
			if (idOrRow && typeof idOrRow === 'object') {
				this.message = idOrRow
				this.loading = false
				return
			}
			this.loading = true
			try {
				const { data } = await this.$API.system.message.detail.get(idOrRow)
				this.message = data || {}
				if (this.message.readStatus === 0) {
					await this.$API.system.message.read.post(idOrRow)
					this.$emit('success')
				}
			} catch (e) {
				console.error('加载消息详情失败:', e)
				this.$message.error('加载失败')
			} finally {
				this.loading = false
			}
		},
		handleGoLink() {
			if (this.message.link) {
				this.visible = false
				this.$router.push(this.message.link)
			}
		},
		handleClosed() {
			this.message = {}
			this.$emit('closed')
		}
	}
}
</script>

<style scoped>
.message-detail {
	min-height: 120px;
}

.detail-head {
	padding-bottom: 16px;
	border-bottom: 1px solid var(--border-light);
}

.head-top {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 16px;
}

.detail-title {
	margin: 0;
	font-size: 18px;
	font-weight: 600;
	line-height: 1.4;
	color: var(--text-primary);
	word-break: break-word;
}

.head-tags {
	display: flex;
	flex-shrink: 0;
	gap: 6px;
}

.detail-meta {
	display: flex;
	flex-wrap: wrap;
	gap: 8px 18px;
	margin-top: 12px;
	font-size: 12px;
	color: var(--text-muted);
}

.meta-item {
	display: flex;
	align-items: center;
	gap: 5px;
}

.detail-body {
	padding-top: 18px;
}

.body-title {
	margin-bottom: 10px;
	font-size: 13px;
	font-weight: 600;
	color: var(--text-primary);
}

.message-content,
.content-empty {
	max-height: 46vh;
	overflow: auto;
	padding: 16px 18px;
	background: var(--bg-muted);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-md);
	line-height: 1.8;
	word-break: break-word;
	color: var(--text-secondary);
}

.content-empty {
	color: var(--text-muted);
}

.message-content :deep(img) {
	max-width: 100%;
	border-radius: 8px;
}

.message-content :deep(p) {
	margin: 0 0 10px;
}

.message-content :deep(a) {
	color: var(--theme-primary);
}

.detail-link {
	display: flex;
	align-items: center;
	gap: 6px;
	margin-top: 14px;
	font-size: 13px;
	color: var(--theme-primary);
	word-break: break-all;
	cursor: pointer;
}

.detail-link a {
	color: var(--theme-primary);
	text-decoration: none;
}
</style>
