<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-input v-model="search.keyword" placeholder="参数名称/键" clearable style="width: 200px; margin-right: 10px;" @keyup.enter="handleSearch" />
				<el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
			</div>
			<div class="right-panel">
				<el-button type="primary" icon="el-icon-plus" @click="handleAdd">新增参数</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" :params="search" row-key="id" stripe>
				<el-table-column label="参数名称" prop="configName" min-width="180" show-overflow-tooltip></el-table-column>
				<el-table-column label="参数键" prop="configKey" min-width="200" show-overflow-tooltip>
					<template #default="scope">
						<span class="config-key">{{ scope.row.configKey }}</span>
					</template>
				</el-table-column>
				<el-table-column label="参数值" prop="configValue" min-width="160" show-overflow-tooltip></el-table-column>
				<el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="140">
					<template #default="scope">
						<el-button type="primary" link @click="handleEdit(scope.row)">编辑</el-button>
						<el-popconfirm title="确定删除此参数？" @confirm="handleDelete(scope.row)">
							<template #reference>
								<el-button type="danger" link>删除</el-button>
							</template>
						</el-popconfirm>
					</template>
				</el-table-column>
			</scTable>
		</el-main>

		<el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
			<el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
				<el-form-item label="参数名称" prop="configName">
					<el-input v-model="form.configName" placeholder="如：用户密码默认值" />
				</el-form-item>
				<el-form-item label="参数键" prop="configKey">
					<el-input v-model="form.configKey" placeholder="如：sys.user.defaultPassword" />
					<div class="form-tip">业务代码通过该键读取参数值，建议使用 模块.功能.名称 格式</div>
				</el-form-item>
				<el-form-item label="参数值" prop="configValue">
					<el-input v-model="form.configValue" type="textarea" :rows="2" placeholder="参数值" />
				</el-form-item>
				<el-form-item label="备注" prop="remark">
					<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="说明该参数的用途" />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="dialogVisible = false">取消</el-button>
				<el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
			</template>
		</el-dialog>
	</el-container>
</template>

<script>
export default {
	name: 'SysConfig',
	data() {
		return {
			apiObj: null,
			search: { keyword: '' },
			dialogVisible: false,
			dialogTitle: '新增参数',
			submitLoading: false,
			form: { id: null, configName: '', configKey: '', configValue: '', remark: '' },
			rules: {
				configName: [{ required: true, message: '请输入参数名称', trigger: 'blur' }],
				configKey: [{ required: true, message: '请输入参数键', trigger: 'blur' }]
			}
		}
	},
	created() {
		this.apiObj = this.$API.system.config.page
	},
	methods: {
		handleSearch() {
			this.$refs.table.refresh()
		},
		handleAdd() {
			this.dialogTitle = '新增参数'
			this.form = { id: null, configName: '', configKey: '', configValue: '', remark: '' }
			this.dialogVisible = true
		},
		handleEdit(row) {
			this.dialogTitle = '编辑参数'
			this.form = {
				id: row.id,
				configName: row.configName,
				configKey: row.configKey,
				configValue: row.configValue,
				remark: row.remark
			}
			this.dialogVisible = true
		},
		async handleSubmit() {
			try {
				await this.$refs.formRef.validate()
				this.submitLoading = true
				if (this.form.id) {
					await this.$API.system.config.update.post(this.form)
				} else {
					await this.$API.system.config.save.post(this.form)
				}
				this.$message.success('保存成功')
				this.dialogVisible = false
				this.$refs.table.refresh()
			} catch (e) {
				if (e !== false) {
					this.$message.error(e.message || '保存失败')
				}
			} finally {
				this.submitLoading = false
			}
		},
		async handleDelete(row) {
			try {
				await this.$API.system.config.delete.delete(row.id)
				this.$message.success('删除成功')
				this.$refs.table.refresh()
			} catch (e) {
				this.$message.error(e.message || '删除失败')
			}
		}
	}
}
</script>

<style scoped>
.config-key {
	font-family: Consolas, Monaco, monospace;
	font-size: 12px;
	background: #f3f4f6;
	padding: 2px 6px;
	border-radius: 4px;
	color: #4b5058;
}

.form-tip {
	font-size: 12px;
	color: #8a8f99;
	line-height: 1.6;
	margin-top: 4px;
	width: 100%;
}
</style>
