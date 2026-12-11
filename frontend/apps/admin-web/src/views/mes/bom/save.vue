<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="900" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="BOM编码" prop="bomCode">
						<el-input v-model="form.bomCode" placeholder="请输入BOM编码" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="BOM名称" prop="bomName">
						<el-input v-model="form.bomName" placeholder="请输入BOM名称" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="成品" prop="productId">
						<el-select v-model="form.productId" placeholder="请选择成品" style="width: 100%;" clearable filterable @change="handleProductChange">
							<el-option
								v-for="item in productList"
								:key="item.id"
								:label="item.productName"
								:value="item.id"
							></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="成品规格" prop="productSpec">
						<el-input v-model="form.productSpec" placeholder="请输入成品规格" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="8">
					<el-form-item label="单位" prop="unit">
						<el-input v-model="form.unit" placeholder="请输入单位" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="8">
					<el-form-item label="生产数量" prop="quantity">
						<el-input-number v-model="form.quantity" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
				<el-col :span="8">
					<el-form-item label="损耗率" prop="lossRate">
						<el-input-number v-model="form.lossRate" :min="0" :precision="2" controls-position="right" style="width: 100%;">
							<template #suffix>%</template>
						</el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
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
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" clearable></el-input>
			</el-form-item>

			<el-divider content-position="left">物料明细</el-divider>

			<div class="materials-toolbar">
				<el-button type="primary" size="small" icon="el-icon-plus" @click="openMaterialDialog">添加物料</el-button>
			</div>

			<el-table :data="form.materials" border size="small" style="margin-bottom: 10px;">
				<el-table-column label="物料名称" prop="materialName" width="150"></el-table-column>
				<el-table-column label="物料规格" prop="materialSpec" width="120"></el-table-column>
				<el-table-column label="单位" prop="unit" width="80"></el-table-column>
				<el-table-column label="用量" prop="quantity" width="120">
					<template #default="scope">
						<el-input-number
							v-model="scope.row.quantity"
							:min="0"
							:precision="2"
							controls-position="right"
							size="small"
							style="width: 100%;"
						></el-input-number>
					</template>
				</el-table-column>
				<el-table-column label="损耗率(%)" prop="lossRate" width="120">
					<template #default="scope">
						<el-input-number
							v-model="scope.row.lossRate"
							:min="0"
							:precision="2"
							controls-position="right"
							size="small"
							style="width: 100%;"
						></el-input-number>
					</template>
				</el-table-column>
				<el-table-column label="总用量" prop="totalQuantity" width="100">
					<template #default="scope">
						{{ calculateTotalQuantity(scope.row) }}
					</template>
				</el-table-column>
				<el-table-column label="操作" width="80" fixed="right">
					<template #default="scope">
						<el-button type="danger" size="small" link @click="removeMaterial(scope.$index)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保 存</el-button>
		</template>
	</sc-dialog>

	<el-dialog v-model="dialog.materialSelect" title="选择物料" width="700px" destroy-on-close>
		<el-table ref="materialTable" :data="materialList" border size="small" @selection-change="handleMaterialSelectionChange">
			<el-table-column type="selection" width="50"></el-table-column>
			<el-table-column label="物料编码" prop="materialCode" width="120"></el-table-column>
			<el-table-column label="物料名称" prop="materialName" width="150"></el-table-column>
			<el-table-column label="物料规格" prop="materialSpec" width="120"></el-table-column>
			<el-table-column label="单位" prop="unit" width="80"></el-table-column>
		</el-table>
		<template #footer>
			<el-button @click="dialog.materialSelect = false">取消</el-button>
			<el-button type="primary" @click="confirmAddMaterial">确认添加</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'mes_bom_save',
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增BOM',
				edit: '编辑BOM'
			},
			visible: false,
			isSaving: false,
			productList: [],
			materialList: [],
			selectedMaterials: [],
			dialog: {
				materialSelect: false
			},
			form: {
				id: null,
				bomCode: '',
				bomName: '',
				productId: null,
				productName: '',
				productSpec: '',
				unit: '',
				quantity: 0,
				lossRate: 0,
				status: 1,
				remark: '',
				materials: []
			},
			rules: {
				bomName: [
					{required: true, message: '请输入BOM名称', trigger: 'blur'}
				]
			}
		}
	},
	async mounted() {
		await this.loadProductList()
	},
	methods: {
		async loadProductList() {
			const res = await this.$API.wms.product.list.get()
			this.productList = res.data || []
		},
		async loadMaterialList() {
			const res = await this.$API.mes.material.list.get()
			this.materialList = res.data || []
		},
		handleProductChange(productId) {
			if (productId) {
				const product = this.productList.find(p => p.id === productId)
				if (product) {
					this.form.productName = product.productName
					this.form.productSpec = product.productSpec || ''
					this.form.unit = product.unit || ''
				}
			} else {
				this.form.productName = ''
				this.form.productSpec = ''
				this.form.unit = ''
			}
		},
		calculateTotalQuantity(row) {
			if (!row.quantity) return 0
			const lossRate = row.lossRate || 0
			return (row.quantity * (1 + lossRate / 100)).toFixed(2)
		},
		openMaterialDialog() {
			this.selectedMaterials = []
			this.loadMaterialList()
			this.dialog.materialSelect = true
		},
		handleMaterialSelectionChange(selection) {
			this.selectedMaterials = selection
		},
		confirmAddMaterial() {
			for (const material of this.selectedMaterials) {
				const exists = this.form.materials.find(m => m.materialId === material.id)
				if (!exists) {
					this.form.materials.push({
						materialId: material.id,
						materialName: material.materialName,
						materialSpec: material.materialSpec || '',
						unit: material.unit || '',
						quantity: 0,
						lossRate: 0
					})
				}
			}
			this.dialog.materialSelect = false
		},
		removeMaterial(index) {
			this.form.materials.splice(index, 1)
		},
		open(mode='add'){
			this.mode = mode;
			this.visible = true;
			if (mode === 'add') {
				this.form = {
					id: null,
					bomCode: '',
					bomName: '',
					productId: null,
					productName: '',
					productSpec: '',
					unit: '',
					quantity: 0,
					lossRate: 0,
					status: 1,
					remark: '',
					materials: []
				}
			}
			return this;
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						const submitData = {
							id: this.form.id,
							bomCode: this.form.bomCode,
							bomName: this.form.bomName,
							productId: this.form.productId,
							productName: this.form.productName,
							productSpec: this.form.productSpec,
							unit: this.form.unit,
							quantity: this.form.quantity,
							lossRate: this.form.lossRate,
							status: this.form.status,
							remark: this.form.remark,
							materials: this.form.materials.map(m => ({
								materialId: m.materialId,
								quantity: m.quantity,
								lossRate: m.lossRate
							}))
						}
						if (this.mode === 'add') {
							await this.$API.mes.bom.save.post(submitData);
						} else {
							await this.$API.mes.bom.update.post(submitData);
						}
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败: " + (error.message || '未知错误'));
					} finally {
						this.isSaving = false;
					}
				}
			})
		},
		async setData(id){
			const res = await this.$API.mes.bom.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.bomCode = data.bomCode
			this.form.bomName = data.bomName
			this.form.productId = data.productId
			this.form.productName = data.productName
			this.form.productSpec = data.productSpec
			this.form.unit = data.unit
			this.form.quantity = data.quantity
			this.form.lossRate = data.lossRate
			this.form.status = data.status
			this.form.remark = data.remark || ''
			const materialsRes = await this.$API.mes.bom.materials.get(id)
			this.form.materials = (materialsRes.data || []).map(m => ({
				materialId: m.materialId,
				materialName: m.materialName,
				materialSpec: m.materialSpec || '',
				unit: m.unit || '',
				quantity: m.quantity,
				lossRate: m.lossRate
			}))
		},
	}
}
</script>

<style scoped>
.materials-toolbar {
	margin-bottom: 10px;
}
</style>
