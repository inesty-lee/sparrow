<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'system:message:send'" type="primary" icon="el-icon-plus" @click="showSendDialog">发送消息</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.title" placeholder="消息标题" clearable style="width: 200px; margin-right: 10px;"></el-input>
					<el-select v-model="search.type" placeholder="消息类型" clearable style="width: 150px; margin-right: 10px;">
						<el-option label="系统通知" :value="1"></el-option>
						<el-option label="业务消息" :value="2"></el-option>
						<el-option label="待办事项" :value="3"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
					<el-button icon="el-icon-refresh" @click="resetSearch">重置</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" :params="search" row-key="id" stripe>
				<el-table-column label="消息标题" prop="title" min-width="220"></el-table-column>
				<el-table-column label="消息摘要" prop="remark" min-width="320" show-overflow-tooltip>
					<template #default="{row}">
						{{ plainText(row.remark) }}
					</template>
				</el-table-column>
				<el-table-column label="消息类型" prop="type" width="120" align="center">
					<template #default="{row}">
						<el-tag v-if="row.type === 1" type="info">系统通知</el-tag>
						<el-tag v-else-if="row.type === 2" type="success">业务消息</el-tag>
						<el-tag v-else-if="row.type === 3" type="warning">待办事项</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="发送者" prop="senderName" width="120"></el-table-column>
				<el-table-column label="创建时间" prop="ctime" width="170">
					<template #default="{row}">
						<span v-time="row.ctime" format="yyyy-MM-dd hh:mm:ss"></span>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button type="primary" link size="small" @click="showDetail(scope.row)">详情</el-button>
						<el-popconfirm title="确定删除该消息吗？删除后所有接收者将无法查看此消息。" @confirm="handleDelete(scope.row)">
							<template #reference>
								<el-button v-auth="'system:message:delete'" type="danger" link size="small">删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="sendDialog.visible" :title="sendDialog.title" width="1000px" destroy-on-close>
		<el-form :model="sendDialog.form" :rules="sendDialog.rules" ref="sendFormRef" label-width="100px">
			<el-form-item label="消息标题" prop="title">
				<el-input v-model="sendDialog.form.title" placeholder="请输入消息标题" maxlength="100" show-word-limit></el-input>
			</el-form-item>
			<el-form-item label="消息内容" prop="content">
				<sc-editor v-model="sendDialog.form.content" style="width:100%" :height="300" placeholder="请输入消息内容"></sc-editor>
			</el-form-item>
			<el-form-item label="消息类型" prop="type">
				<el-select v-model="sendDialog.form.type" placeholder="请选择消息类型" style="width: 100%;">
					<el-option label="系统通知" :value="1"></el-option>
					<el-option label="业务消息" :value="2"></el-option>
					<el-option label="待办事项" :value="3"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="接收用户" prop="receiverIds">
				<el-select v-model="sendDialog.form.receiverIds" multiple filterable placeholder="不选择则发送给所有用户" style="width: 100%;">
					<el-option v-for="user in userList" :key="user.id" :label="user.nickname || user.username" :value="user.id"></el-option>
				</el-select>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="sendDialog.visible = false">取消</el-button>
			<el-button type="primary" @click="handleSend" :loading="sendDialog.loading">发送</el-button>
		</template>
	</el-dialog>

	<detail-dialog v-if="detailVisible" ref="detailDialog" @closed="detailVisible=false"></detail-dialog>
</template>

<script>
import {defineAsyncComponent} from 'vue'
import scTable from "@/components/scTable/index.vue"
import detailDialog from '@/views/user-center/message/detail.vue'

const scEditor = defineAsyncComponent(() => import('@/components/scEditor'))

export default {
	name: 'MessageManage',
	components: {
		scTable,
		scEditor,
		detailDialog
	},
	data() {
		return {
			apiObj: this.$API.system.message.managePage,
			search: {
				title: '',
				type: null
			},
			userList: [],
			sendDialog: {
				visible: false,
				title: '发送消息',
				loading: false,
				form: {
					title: '',
					content: '',
					type: 2,
					receiverIds: []
				},
				rules: {
					title: [{ required: true, message: '请输入消息标题', trigger: 'blur' }],
					content: [{ required: true, message: '请输入消息内容', trigger: 'blur' }],
					type: [{ required: true, message: '请选择消息类型', trigger: 'change' }]
				}
			},
			detailVisible: false
		}
	},
	mounted() {
		this.loadUserList()
	},
	methods: {
		async loadUserList() {
			try {
				const res = await this.$API.system.user.page.get({ pageSize: 1000 })
				if (res.code === 200) {
					this.userList = res.data?.records || []
				}
			} catch (e) {
				console.error('加载用户列表失败', e)
			}
		},
		handleSearch() {
			this.$refs.table.reload(this.search)
		},
		resetSearch() {
			this.search = {
				title: '',
				type: null
			}
			this.$refs.table.reload(this.search)
		},
		showSendDialog() {
			this.sendDialog.form = {
				title: '',
				content: '',
				type: 2,
				receiverIds: []
			}
			this.sendDialog.visible = true
		},
		async handleSend() {
			try {
				await this.$refs.sendFormRef.validate()
			} catch (e) {
				return
			}

			this.sendDialog.loading = true
			try {
				const res = await this.$API.system.message.send.post(this.sendDialog.form)
				if (res.code === 200) {
					this.$message.success('消息发送成功')
					this.sendDialog.visible = false
					this.$refs.table.refresh()
				} else {
					this.$message.error(res.message || '发送失败')
				}
			} catch (e) {
				this.$message.error('发送失败')
			} finally {
				this.sendDialog.loading = false
			}
		},
		async handleDelete(row) {
			try {
				const res = await this.$API.system.message.manageDelete.delete(row.id)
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
		showDetail(row) {
			this.detailVisible = true
			this.$nextTick(() => {
				this.$refs.detailDialog.open(row)
			})
		},
		plainText(value) {
			if (!value) return ''
			return String(value).replace(/<[^>]+>/g, '').trim()
		}
	}
}
</script>

<style scoped>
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
</style>
