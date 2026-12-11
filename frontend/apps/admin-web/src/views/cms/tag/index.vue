<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'cms:tag:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'cms:tag:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.name" placeholder="标签名称" clearable></el-input>
					<el-input v-model="search.code" placeholder="标签编码" clearable></el-input>
					<el-select v-model="search.status" placeholder="状态" clearable>
						<el-option label="启用" :value="1"></el-option>
						<el-option label="禁用" :value="0"></el-option>
					</el-select>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange" stripe>
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="标签名称" prop="name"></el-table-column>
				<el-table-column label="标签编码" prop="code"></el-table-column>
				<el-table-column label="颜色" prop="color">
					<template #default="scope">
						<el-tag :color="scope.row.color">{{ scope.row.color || '默认' }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="排序" prop="sortOrder"></el-table-column>
				<el-table-column label="状态" prop="status">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">{{ scope.row.status === 1 ? '启用' : '禁用' }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime"></el-table-column>
				<el-table-column label="操作" fixed="right" width="220">
					<template #default="scope">
						<el-button v-auth="'cms:tag:update'" type="primary" link size="small" @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'cms:tag:update'" v-if="scope.row.status === 1" type="warning" link size="small" @click="changeState(scope.row, 0)">禁用</el-button>
						<el-button v-auth="'cms:tag:update'" v-else type="success" link size="small" @click="changeState(scope.row, 1)">启用</el-button>
						<el-button v-auth="'cms:tag:delete'" type="danger" link size="small" @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<save-dialog v-if="dialog.save" ref="saveDialog" @success="handleSuccess" @closed="dialog.save=false"></save-dialog>
</template>

<script>
import saveDialog from './save'

export default {
		name: 'tag_index',
		components: {
			saveDialog
		},
		data() {
			return {
				dialog: {
					save: false
				},
				apiObj: this.$API.cms.tag.page,
				selection: [],
				search: {
					name: null,
					code: null,
					status: null
				}
			}
		},
		methods: {
			// 添加
			add(){
				this.dialog.save = true
				this.$nextTick(() => {
					this.$refs.saveDialog.open()
				})
			},
			// 编辑
			edit(row){
				this.dialog.save = true
				this.$nextTick(() => {
					this.$refs.saveDialog.open('edit').setData(row)
				})
			},
			// 删除
			async del(row){
				this.$confirm(`确定删除标签【${row.name}】吗？`, '提示', {
					type: 'warning'
				}).then(async () => {
					await this.$API.cms.tag.delete.post(row.id)
					this.$refs.table.refresh()
					this.$message.success("删除成功")
				}).catch(() => {

				})
			},
			// 批量删除
			async batch_del(){
				this.$confirm(`确定删除选中的 ${this.selection.length} 项吗？`, '提示', {
					type: 'warning'
				}).then(() => {
					const ids = this.selection.map(item => item.id)
					console.log(ids)
					// 这里需要后端支持批量删除接口
					this.$message.warning("批量删除功能待实现")
				}).catch(() => {

				})
			},
			// 启用/禁用
			async changeState(row, state){
				await this.$API.cms.tag.changeState.post({id: row.id, state: state})
				this.$message.success("操作成功")
				this.$refs.table.refresh()
			},
			// 表格选择后回调事件
			selectionChange(selection){
				this.selection = selection;
			},
			// 搜索
			upsearch(){
				this.$refs.table.upData(this.search)
			},
			// 本地更新数据
			handleSuccess(){
				this.$refs.table.refresh()
			}
		}
	}
</script>

<style>
</style>
