<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button type="primary" icon="el-icon-plus" @click="showAddDialog()"></el-button>
				<el-button type="danger" plain icon="el-icon-delete" :disabled="selection.length===0" @click="batch('table','note')"></el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input class="input250" v-model="list.params.title" placeholder="请输入笔记主题搜索" clearable @clear="clearSearch('title')"></el-input>
					<el-button type="primary" icon="el-icon-search" @click="search" ></el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id" @selection-change="selectionChange" stripe>
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="ID" prop="id" width="50"></el-table-column>
				<el-table-column label="笔记主题" prop="title" >
					<template #default="{row}">
						<div class="name">{{row.title}}</div>
						<div style="color:#909399">
							创建于：<span v-time="row.ctime" format="yyyy-MM-dd hh:mm"></span>
						</div>
					</template>
				</el-table-column>

				<el-table-column label="操作" fixed="right" align="right" width="300">
					<template #default="scope">
						<el-popconfirm title="确定删除吗？" @confirm="del('table','note',scope.row.id)">
							<template #reference>
								<el-button plain type="danger" size="small">删除</el-button>
							</template>
						</el-popconfirm>
						<el-button type="primary" plain size="small" @click="showEditDialog(scope.row)">编辑</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>
	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSaveSuccess" @closed="dialog.save=false"></save-dialog>
</template>

<script>
import saveDialog from './save'
import listMix from '@/mixins/listMix'

export default {
		name: 'Note',
		mixins:[listMix],
		components: {
			saveDialog,
		},
		data() {
			return {
				list: {
					apiObj: this.$API.table.note.list,
					params:{ title:'' },
				}
			}
		},
		mounted() {},
		methods: {}
	}
</script>

<style>
</style>
