<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:category:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:category:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<el-input v-model="searchName" placeholder="分类名称" clearable style="width: 150px;"></el-input>
				<el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px;">
					<el-option label="启用" :value="1"></el-option>
					<el-option label="禁用" :value="0"></el-option>
				</el-select>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" :hidePagination="true" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="分类名称" prop="name" min-width="150"></el-table-column>
				<el-table-column label="父级ID" prop="parentId" width="100"></el-table-column>
				<el-table-column label="层级" prop="level" width="80"></el-table-column>
				<el-table-column label="排序" prop="sort" width="80"></el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
							{{ scope.row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button v-auth="'wms:category:edit'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:category:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-form-item label="分类名称" prop="name">
				<el-input v-model="form.name" placeholder="请输入分类名称"></el-input>
			</el-form-item>
			<el-form-item label="父级ID" prop="parentId">
				<el-input-number v-model="form.parentId" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="层级" prop="level">
				<el-input-number v-model="form.level" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" controls-position="right"></el-input-number>
			</el-form-item>
			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialogVisible = false">取消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保存</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'wms_category_index',
	data() {
		return {
			apiObj: this.$API.wms.category.page,
			dialogVisible: false,
			dialogTitle: '新增分类',
			isSaving: false,
			selection: [],
			searchName: '',
			searchStatus: null,
			form: {
				id: null,
				name: '',
				parentId: 0,
				level: 1,
				sort: 0,
				status: 1
			},
			rules: {
				name: [
					{required: true, message: '请输入分类名称', trigger: 'blur'}
				]
			}
		}
	},
	methods: {
		search(){
			this.$refs.table.reload({
				name: this.searchName,
				status: this.searchStatus
			})
		},
		add(){
			this.form = {
				id: null,
				name: '',
				parentId: 0,
				level: 1,
				sort: 0,
				status: 1
			}
			this.dialogTitle = '新增分类'
			this.dialogVisible = true
		},
		edit(row){
			this.form = {
				id: row.id,
				name: row.name,
				parentId: row.parentId,
				level: row.level,
				sort: row.sort,
				status: row.status
			}
			this.dialogTitle = '编辑分类'
			this.dialogVisible = true
		},
		async del(row){
			await this.$confirm(`确定删除分类"${row.name}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.category.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			const names = this.selection.map(s => s.name).join('、')
			this.$confirm(`确定删除选中的分类(${names})吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.category.delete.post(item.id);
				}
				this.$refs.table.refresh()
				this.$message.success("删除成功")
			}).catch(() => {})
		},
		submit(){
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						const api = this.form.id ? this.$API.wms.category.update : this.$API.wms.category.save
						await api.post(this.form)
						this.dialogVisible = false
						this.$refs.table.refresh()
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败")
					} finally {
						this.isSaving = false
					}
				}
			})
		},
		selectionChange(selection){
			this.selection = selection
		}
	}
}
</script>
