<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'crm:tag:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'crm:tag:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="标签名称" prop="tagName" min-width="150"></el-table-column>
				<el-table-column label="标签颜色" prop="color" width="120">
					<template #default="scope">
						<span :style="{ color: scope.row.color, fontWeight: 'bold' }">{{ scope.row.color }}</span>
					</template>
				</el-table-column>
				<el-table-column label="排序" prop="sort" width="80"></el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button v-auth="'crm:tag:update'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'crm:tag:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" :title="dialogTitle" width="400px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-form-item label="标签名称" prop="tagName">
				<el-input v-model="form.tagName" placeholder="请输入标签名称"></el-input>
			</el-form-item>
			<el-form-item label="标签颜色" prop="color">
				<el-color-picker v-model="form.color" show-alpha></el-color-picker>
				<span style="margin-left: 10px; color: #999;">支持透明色</span>
			</el-form-item>
			<el-form-item label="排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" controls-position="right"></el-input-number>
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
	name: 'crm_tag_index',
	data() {
		return {
			apiObj: this.$API.crm.tag.list,
			dialogVisible: false,
			dialogTitle: '新增标签',
			isSaving: false,
			selection: [],
			form: {
				id: null,
				tagName: '',
				color: '#667eea',
				sort: 0
			},
			rules: {
				tagName: [
					{required: true, message: '请输入标签名称', trigger: 'blur'}
				]
			}
		}
	},
	methods: {
		add(){
			this.form = {
				id: null,
				tagName: '',
				color: '#667eea',
				sort: 0
			}
			this.dialogTitle = '新增标签'
			this.dialogVisible = true
		},
		edit(row){
			this.form = {
				id: row.id,
				tagName: row.tagName,
				color: row.color,
				sort: row.sort
			}
			this.dialogTitle = '编辑标签'
			this.dialogVisible = true
		},
		async del(row){
			await this.$confirm(`确定删除标签"${row.tagName}"吗？`, '提示', { type: 'warning' })
			await this.$API.crm.tag.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			const names = this.selection.map(s => s.tagName).join('、')
			this.$confirm(`确定删除选中的标签(${names})吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.crm.tag.delete.post(item.id);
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
						const api = this.form.id ? this.$API.crm.tag.update : this.$API.crm.tag.save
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
