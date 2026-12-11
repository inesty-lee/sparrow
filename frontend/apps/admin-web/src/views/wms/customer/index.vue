<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:customer:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:customer:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<el-input v-model="searchName" placeholder="客户名称" clearable style="width: 150px;"></el-input>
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
				<el-table-column label="客户名称" prop="name" min-width="150"></el-table-column>
				<el-table-column label="客户编码" prop="code" width="120"></el-table-column>
				<el-table-column label="联系人" prop="contact" width="100"></el-table-column>
				<el-table-column label="电话" prop="phone" width="120"></el-table-column>
				<el-table-column label="手机" prop="mobile" width="120"></el-table-column>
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
						<el-button v-auth="'wms:customer:edit'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:customer:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="客户名称" prop="name">
						<el-input v-model="form.name" placeholder="请输入客户名称"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="客户编码" prop="code">
						<el-input v-model="form.code" placeholder="请输入客户编码"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="联系人" prop="contact">
						<el-input v-model="form.contact" placeholder="请输入联系人"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="电话" prop="phone">
						<el-input v-model="form.phone" placeholder="请输入电话"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="手机" prop="mobile">
						<el-input v-model="form.mobile" placeholder="请输入手机"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="邮箱" prop="email">
						<el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="地址" prop="address">
				<el-input v-model="form.address" placeholder="请输入地址"></el-input>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="状态" prop="status">
						<el-radio-group v-model="form.status">
							<el-radio :label="1">启用</el-radio>
							<el-radio :label="0">禁用</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注"></el-input>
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
	name: 'wms_customer_index',
	data() {
		return {
			apiObj: this.$API.wms.customer.page,
			dialogVisible: false,
			dialogTitle: '新增客户',
			isSaving: false,
			selection: [],
			searchName: '',
			searchStatus: null,
			form: {
				id: null,
				name: '',
				code: '',
				contact: '',
				phone: '',
				mobile: '',
				email: '',
				address: '',
				status: 1,
				remark: ''
			},
			rules: {
				name: [
					{required: true, message: '请输入客户名称', trigger: 'blur'}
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
				code: '',
				contact: '',
				phone: '',
				mobile: '',
				email: '',
				address: '',
				status: 1,
				remark: ''
			}
			this.dialogTitle = '新增客户'
			this.dialogVisible = true
		},
		edit(row){
			this.form = {
				id: row.id,
				name: row.name,
				code: row.code,
				contact: row.contact,
				phone: row.phone,
				mobile: row.mobile,
				email: row.email,
				address: row.address,
				status: row.status,
				remark: row.remark
			}
			this.dialogTitle = '编辑客户'
			this.dialogVisible = true
		},
		async del(row){
			await this.$confirm(`确定删除客户"${row.name}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.customer.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			const names = this.selection.map(s => s.name).join('、')
			this.$confirm(`确定删除选中的客户(${names})吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.customer.delete.post(item.id);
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
						const api = this.form.id ? this.$API.wms.customer.update : this.$API.wms.customer.save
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
