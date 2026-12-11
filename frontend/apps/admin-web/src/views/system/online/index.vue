<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-input v-model="search.keyword" placeholder="账号 / 昵称" clearable style="width: 200px; margin-right: 10px;" @keyup.enter="handleSearch" />
				<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
				<el-button icon="el-icon-refresh" @click="handleRefresh">刷新</el-button>
			</div>
			<div class="right-panel"></div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" :params="search" row-key="rowKey" stripe>
				<el-table-column label="账号" prop="username" min-width="140"></el-table-column>
				<el-table-column label="昵称" prop="nickname" min-width="140"></el-table-column>
				<el-table-column label="账号类型" prop="userCategory" width="110" align="center">
					<template #default="scope">
						<el-tag size="small" :type="scope.row.userCategory === 'PLATFORM' ? 'warning' : 'info'">
							{{ userCategoryLabel(scope.row.userCategory) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="认证域" prop="realm" width="100" align="center">
					<template #default="scope">
						<el-tag size="small" effect="plain">{{ realmLabel(scope.row.realm) }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="登录时间" prop="loginTime" width="180">
					<template #default="scope">
						{{ formatTime(scope.row.loginTime) }}
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="120">
					<template #default="scope">
						<el-popconfirm title="确定强制该用户下线？" @confirm="handleKick(scope.row)">
							<template #reference>
								<el-button type="danger" link>强制下线</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
</template>

<script>
export default {
	name: 'SysOnline',
	data() {
		return {
			apiObj: null,
			search: { keyword: '' }
		}
	},
	created() {
		this.apiObj = this.$API.system.online.page
	},
	methods: {
		handleSearch() {
			this.$refs.table.refresh()
		},
		handleRefresh() {
			this.$refs.table.refresh()
		},
		formatTime(ts) {
			if (!ts) return '-'
			// 后端 Long 统一序列化为字符串，时间戳需要先转成数字再构造 Date
			const value = typeof ts === 'string' && /^\d+$/.test(ts) ? Number(ts) : ts
			const d = new Date(value)
			if (isNaN(d.getTime())) return '-'
			const pad = n => String(n).padStart(2, '0')
			return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
		},
		realmLabel(realm) {
			return { admin: '管理端', b: '商家端', c: '消费者端' }[realm] || realm || '管理端'
		},
		userCategoryLabel(category) {
			return { PLATFORM: '平台账号', B: '商家账号', C: '消费者' }[category] || '-'
		},
		async handleKick(row) {
			try {
				await this.$API.system.online.kick.post(row.loginId, row.realm || 'admin')
				this.$message.success('已强制下线')
				this.$refs.table.refresh()
			} catch (e) {
				this.$message.error(e?.message || '操作失败')
			}
		}
	}
}
</script>

<style scoped>
</style>
