<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-select v-model="search.status" placeholder="处理状态" clearable style="width: 120px; margin-right: 10px;">
					<el-option label="待处理" :value="0"></el-option>
					<el-option label="已处理" :value="1"></el-option>
				</el-select>
				<el-select v-model="search.type" placeholder="反馈类型" clearable style="width: 140px; margin-right: 10px;">
					<el-option label="功能异常" value="bug"></el-option>
					<el-option label="产品建议" value="suggestion"></el-option>
					<el-option label="投诉举报" value="complaint"></el-option>
					<el-option label="其他" value="other"></el-option>
				</el-select>
				<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
				<el-button icon="el-icon-refresh" @click="resetSearch">重置</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" stripe>
				<el-table-column label="ID" prop="id" width="80"></el-table-column>
				<el-table-column label="反馈类型" prop="typeText" width="100">
					<template #default="scope">
						<el-tag :type="getTypeTagType(scope.row.type)" size="small">{{ scope.row.typeText }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="问题描述" prop="content" min-width="200" show-overflow-tooltip></el-table-column>
				<el-table-column label="图片" prop="images" width="120">
					<template #default="scope">
						<el-image 
							v-if="scope.row.images && scope.row.images.length > 0"
							:src="scope.row.images[0]" 
							:preview-src-list="scope.row.images"
							style="width: 60px; height: 60px;"
							fit="cover"
						/>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="联系方式" prop="contact" width="140"></el-table-column>
				<el-table-column label="状态" prop="statusText" width="100">
					<template #default="scope">
						<el-tag :type="scope.row.status === 0 ? 'warning' : 'success'" size="small">{{ scope.row.statusText }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="提交时间" prop="createTime" width="170"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="180">
					<template #default="scope">
						<el-button type="primary" link size="small" @click="showDetail(scope.row)">查看</el-button>
						<el-button v-if="scope.row.status === 0" type="success" link size="small" @click="showReply(scope.row)">回复</el-button>
						<el-button v-if="scope.row.status === 0" type="warning" link size="small" @click="handleProcess(scope.row)">处理</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="detailVisible" title="反馈详情" width="600px" destroy-on-close>
		<el-descriptions :column="1" border>
			<el-descriptions-item label="反馈类型">
				<el-tag :type="getTypeTagType(detail.type)" size="small">{{ detail.typeText }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="问题描述">{{ detail.content }}</el-descriptions-item>
			<el-descriptions-item label="图片" v-if="detail.images && detail.images.length > 0">
				<el-image 
					v-for="(img, index) in detail.images" 
					:key="index"
					:src="img" 
					:preview-src-list="detail.images"
					style="width: 80px; height: 80px; margin-right: 8px;"
					fit="cover"
				/>
			</el-descriptions-item>
			<el-descriptions-item label="联系方式">{{ detail.contact || '-' }}</el-descriptions-item>
			<el-descriptions-item label="状态">
				<el-tag :type="detail.status === 0 ? 'warning' : 'success'" size="small">{{ detail.statusText }}</el-tag>
			</el-descriptions-item>
			<el-descriptions-item label="提交时间">{{ detail.createTime }}</el-descriptions-item>
			<el-descriptions-item label="回复内容" v-if="detail.reply">{{ detail.reply }}</el-descriptions-item>
			<el-descriptions-item label="回复时间" v-if="detail.replyTime">{{ detail.replyTime }}</el-descriptions-item>
		</el-descriptions>
	</el-dialog>

	<el-dialog v-model="replyVisible" title="回复反馈" width="500px" destroy-on-close>
		<el-form :model="replyForm" label-width="80px">
			<el-form-item label="问题描述">
				<el-input :model-value="replyForm.content" type="textarea" :rows="3" readonly></el-input>
			</el-form-item>
			<el-form-item label="回复内容" required>
				<el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容"></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="replyVisible = false">取消</el-button>
			<el-button type="primary" @click="submitReply" :loading="replyLoading">提交</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'feedback',
	data() {
		return {
			apiObj: this.$API.system.feedback.adminPage,
			search: {
				status: null,
				type: null
			},
			detailVisible: false,
			detail: {},
			replyVisible: false,
			replyForm: {
				id: null,
				content: '',
				reply: ''
			},
			replyLoading: false
		}
	},
	methods: {
		getTypeTagType(type) {
			const map = {
				bug: 'danger',
				suggestion: 'primary',
				complaint: 'warning',
				other: 'info'
			}
			return map[type] || 'info'
		},
		handleSearch() {
			this.$refs.table.upData(this.search)
		},
		resetSearch() {
			this.search = {
				status: null,
				type: null
			}
			this.$refs.table.upData()
		},
		async showDetail(row) {
			const res = await this.$API.system.feedback.detail.get(row.id)
			if (res.code === 200) {
				this.detail = res.data
				this.detailVisible = true
			}
		},
		showReply(row) {
			this.replyForm = {
				id: row.id,
				content: row.content,
				reply: ''
			}
			this.replyVisible = true
		},
		async submitReply() {
			if (!this.replyForm.reply) {
				this.$message.warning('请输入回复内容')
				return
			}
			this.replyLoading = true
			try {
				const res = await this.$API.system.feedback.reply.post(this.replyForm.id, { reply: this.replyForm.reply })
				if (res.code === 200) {
					this.$message.success('回复成功')
					this.replyVisible = false
					this.$refs.table.refresh()
				}
			} finally {
				this.replyLoading = false
			}
		},
		async handleProcess(row) {
			try {
				await this.$confirm('确定标记为已处理吗？', '提示', { type: 'warning' })
				const res = await this.$API.system.feedback.process.post(row.id)
				if (res.code === 200) {
					this.$message.success('操作成功')
					this.$refs.table.refresh()
				}
			} catch (e) {}
		}
	}
}
</script>

<style scoped>
</style>
