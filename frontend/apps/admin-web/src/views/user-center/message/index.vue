<template>
	<el-container>
		<el-header>
			<div class="left-panel">
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input class="input250" v-model="list.params.title" placeholder="请输入" clearable @clear="clearSearch('title')"></el-input>
					<el-select v-model="list.params.readStatus" placeholder="读取状态" clearable style="width: 120px; margin-right: 10px;">
						<el-option label="未读" :value="0"></el-option>
						<el-option label="已读" :value="1"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="search"></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id"
					 @selection-change="selectionChange" stripe>
<!--				<el-table-column type="selection" width="50"></el-table-column>-->
				<el-table-column label="消息主题" min-width="240">
					<template #default="{row}">
						<div class="name">{{ row.title }}</div>
						<div style="color:#909399">
							创建于：<span v-time="row.ctime" format="yyyy-MM-dd hh:mm"></span>
						</div>
					</template>
				</el-table-column>
				<el-table-column label="消息摘要" min-width="320" show-overflow-tooltip>
					<template #default="{row}">
						{{ plainText(row.remark) }}
					</template>
				</el-table-column>
				<el-table-column label="消息类型" align="center" prop="type">
					<template #default="{row}">
						<el-tag v-if="row.type === 1" type="info" size="small">系统通知</el-tag>
						<el-tag v-else-if="row.type === 2" type="success" size="small">业务消息</el-tag>
						<el-tag v-else-if="row.type === 3" type="warning" size="small">待办事项</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="状态" align="center" prop="readStatus" width="80">
					<template #default="{row}">
						<el-tag v-if="row.readStatus === 0" type="danger" size="small">未读</el-tag>
						<el-tag v-else type="success" size="small">已读</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="阅读时间" align="center" width="170">
					<template #default="{row}">
						<span v-if="row.readTime" v-time="row.readTime" format="yyyy-MM-dd hh:mm:ss"></span>
						<span v-else>—</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="120">
					<template #default="scope">
						<el-button type="primary" plain text size="small" @click="showDetail(scope.row.id)">详情</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
	<detail-dialog v-if="dialog.detail" ref="detailDialog" @success="handleDetailSuccess" @closed="dialog.detail=false"></detail-dialog>
</template>

<script>
import detailDialog from './detail'
import listMix from '@/mixins/listMix'

export default {
	name: 'message-list',
	mixins: [listMix],
	components: {
		detailDialog,
	},
	data() {
		return {
			list: {
				apiObj: this.$API.system.message.page,
				params: { title: '', readStatus: null },
			},
			dialog: {
				detail: false
			}
		}
	},
	methods: {
		showDetail(id) {
			this.dialog.detail = true
			this.$nextTick(() => {
				this.$refs.detailDialog.open(id)
			})
		},
		handleDetailSuccess() {
			this.$refs.table.refresh()
		},
		plainText(value) {
			if (!value) return ''
			return String(value).replace(/<[^>]+>/g, '').trim()
		}
	}
}
</script>

<style>
</style>
