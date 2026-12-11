<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:location:add'" type="primary" icon="el-icon-plus" @click="add">新增</el-button>
				<el-button v-auth="'wms:location:delete'" type="danger" plain icon="el-icon-delete" :disabled="selection.length==0" @click="batch_del">删除</el-button>
			</div>
			<div class="right-panel">
				<el-select v-model="searchWarehouseId" placeholder="所属仓库" clearable style="width: 150px;">
					<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
				<el-input v-model="searchCode" placeholder="库位编码" clearable style="width: 150px;"></el-input>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" :hidePagination="true" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="库位编码" prop="locationCode" width="120"></el-table-column>
				<el-table-column label="库位名称" prop="locationName" min-width="150"></el-table-column>
				<el-table-column label="所属仓库" prop="warehouseId" width="120">
					<template #default="scope">
						{{ getWarehouseName(scope.row.warehouseId) }}
					</template>
				</el-table-column>
				<el-table-column label="区域" prop="zone" width="80"></el-table-column>
				<el-table-column label="货架" prop="shelf" width="80"></el-table-column>
				<el-table-column label="层" prop="layer" width="60"></el-table-column>
				<el-table-column label="位" prop="position" width="60"></el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="small">
							{{ scope.row.status === 1 ? '启用' : '禁用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button v-auth="'wms:location:edit'" type="primary" size="small" link @click="edit(scope.row)">编辑</el-button>
						<el-button v-auth="'wms:location:delete'" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="库位编码" prop="locationCode">
						<el-input v-model="form.locationCode" placeholder="请输入库位编码"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="库位名称" prop="locationName">
						<el-input v-model="form.locationName" placeholder="请输入库位名称"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-form-item label="所属仓库" prop="warehouseId">
				<el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%;">
					<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
			</el-form-item>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="区域" prop="zone">
						<el-input v-model="form.zone" placeholder="如：A区"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="货架" prop="shelf">
						<el-input v-model="form.shelf" placeholder="如：01"></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="8">
					<el-form-item label="层" prop="layer">
						<el-input v-model="form.layer" placeholder="如：1"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="8">
					<el-form-item label="位" prop="position">
						<el-input v-model="form.position" placeholder="如：01"></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="8">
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
	name: 'wms_location_index',
	data() {
		return {
			apiObj: this.$API.wms.location.page,
			dialogVisible: false,
			dialogTitle: '新增库位',
			isSaving: false,
			selection: [],
			searchWarehouseId: null,
			searchCode: '',
			warehouseList: [],
			form: {
				id: null,
				warehouseId: null,
				locationCode: '',
				locationName: '',
				zone: '',
				shelf: '',
				layer: '',
				position: '',
				locationType: 1,
				status: 1,
				remark: ''
			},
			rules: {
				locationCode: [
					{required: true, message: '请输入库位编码', trigger: 'blur'}
				],
				locationName: [
					{required: true, message: '请输入库位名称', trigger: 'blur'}
				],
				warehouseId: [
					{required: true, message: '请选择所属仓库', trigger: 'change'}
				]
			}
		}
	},
	mounted() {
		this.loadWarehouseList()
	},
	methods: {
		async loadWarehouseList() {
			const res = await this.$API.wms.warehouse.list.get()
			this.warehouseList = res.data || []
		},
		getWarehouseName(warehouseId) {
			const warehouse = this.warehouseList.find(w => w.id === warehouseId)
			return warehouse ? warehouse.name : warehouseId
		},
		search(){
			this.$refs.table.reload({
				warehouseId: this.searchWarehouseId,
				locationCode: this.searchCode
			})
		},
		add(){
			this.form = {
				id: null,
				warehouseId: null,
				locationCode: '',
				locationName: '',
				zone: '',
				shelf: '',
				layer: '',
				position: '',
				locationType: 1,
				status: 1,
				remark: ''
			}
			this.dialogTitle = '新增库位'
			this.dialogVisible = true
		},
		edit(row){
			this.form = {
				id: row.id,
				warehouseId: row.warehouseId,
				locationCode: row.locationCode,
				locationName: row.locationName,
				zone: row.zone,
				shelf: row.shelf,
				layer: row.layer,
				position: row.position,
				locationType: row.locationType,
				status: row.status,
				remark: row.remark
			}
			this.dialogTitle = '编辑库位'
			this.dialogVisible = true
		},
		async del(row){
			await this.$confirm(`确定删除库位"${row.locationName}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.location.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		async batch_del(){
			const names = this.selection.map(s => s.locationName).join('、')
			this.$confirm(`确定删除选中的库位(${names})吗？`, '提示', {
				type: 'warning'
			}).then(async () => {
				for (const item of this.selection) {
					await this.$API.wms.location.delete.post(item.id);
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
						const api = this.form.id ? this.$API.wms.location.update : this.$API.wms.location.save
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
