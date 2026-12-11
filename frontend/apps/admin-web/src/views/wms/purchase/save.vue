<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="1400" destroy-on-close @closed="$emit('closed')">
		<div style="display: flex; gap: 20px; min-height: 500px;">
			<div style="flex: 0 0 350px;">
				<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
					<el-form-item label="供应商" prop="supplierId">
						<sc-select
							v-model="form.supplierId"
							:apiObj="$API.wms.supplier.list"
							placeholder="请选择供应商"
							clearable
							style="width: 100%;"
							:props="{ value: 'id', label: 'name' }"
						/>
					</el-form-item>
					<el-form-item label="仓库" prop="warehouseId">
						<sc-select
							v-model="form.warehouseId"
							:apiObj="$API.wms.warehouse.list"
							placeholder="请选择仓库"
							clearable
							style="width: 100%;"
							:props="{ value: 'id', label: 'name' }"
						/>
					</el-form-item>
					<el-form-item label="采购日期" prop="orderDate">
						<el-date-picker
							v-model="form.orderDate"
							type="date"
							placeholder="请选择采购日期"
							value-format="YYYY-MM-DD"
							style="width: 100%;"
						/>
					</el-form-item>
					<el-form-item label="优惠金额" prop="discountAmount">
						<el-input-number
							v-model="form.discountAmount"
							:min="0"
							:precision="2"
							:step="1"
							placeholder="请输入优惠金额"
							style="width: 100%;"
						/>
					</el-form-item>
					<el-form-item label="已付款" prop="paidAmount">
						<el-input-number
							v-model="form.paidAmount"
							:min="0"
							:precision="2"
							:step="1"
							placeholder="请输入已付款"
							style="width: 100%;"
						/>
					</el-form-item>
					<el-form-item label="备注" prop="remark">
						<el-input
							v-model="form.remark"
							type="textarea"
							:rows="3"
							placeholder="请输入备注"
						></el-input>
					</el-form-item>
				</el-form>
			</div>
			<div style="flex: 1;">
				<div style="margin-bottom: 10px;">
					<el-button type="primary" size="small" icon="el-icon-plus" @click="addItem">添加商品</el-button>
				</div>
				<el-table :data="form.items" border size="small" max-height="500">
					<el-table-column prop="productName" label="商品名称" min-width="120"></el-table-column>
					<el-table-column prop="productCode" label="商品编码" width="100"></el-table-column>
					<el-table-column prop="categoryName" label="分类" width="80"></el-table-column>
					<el-table-column prop="spec" label="规格" width="80"></el-table-column>
					<el-table-column prop="unit" label="单位" width="60"></el-table-column>
					<el-table-column prop="quantity" label="数量" width="130">
						<template #default="scope">
							<el-input-number
								v-model="scope.row.quantity"
								:min="1"
								:precision="0"
								:step="1"
								size="small"
								@change="calcSubtotal(scope.row)"
								style="width: 100%;"
							/>
						</template>
					</el-table-column>
					<el-table-column prop="price" label="单价" width="130">
						<template #default="scope">
							<el-input-number
								v-model="scope.row.price"
								:min="0"
								:precision="2"
								:step="0.1"
								size="small"
								@change="calcSubtotal(scope.row)"
								style="width: 100%;"
							/>
						</template>
					</el-table-column>
					<el-table-column prop="subtotal" label="小计" width="100">
						<template #default="scope">
							<span style="color: #e6a23c;">¥{{ scope.row.subtotal }}</span>
						</template>
					</el-table-column>
					<el-table-column label="操作" width="60" fixed="right">
						<template #default="scope">
							<el-button type="danger" link size="small" @click="removeItem(scope.$index)">删除</el-button>
						</template>
					</el-table-column>
				</el-table>
				<div style="margin-top: 15px; text-align: right;">
					<el-descriptions :column="1" border size="small">
						<el-descriptions-item label="总金额">
							<span style="color: #e6a23c; font-size: 18px; font-weight: bold;">¥{{ form.totalAmount }}</span>
						</el-descriptions-item>
						<el-descriptions-item label="应付金额">
							<span style="color: #67c23a; font-size: 18px; font-weight: bold;">¥{{ form.totalAmount - form.discountAmount }}</span>
						</el-descriptions-item>
					</el-descriptions>
				</div>
			</div>
		</div>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保 存</el-button>
		</template>
	</sc-dialog>

	<el-dialog v-model="dialog.productSelect" title="选择商品" width="900px" destroy-on-close>
		<div style="margin-bottom: 15px;">
			<el-input v-model="productSearch" placeholder="搜索商品名称/编码" clearable style="width: 200px;" @keyup.enter="loadProducts"></el-input>
			<el-button type="primary" icon="el-icon-search" @click="loadProducts" style="margin-left: 10px;">搜索</el-button>
		</div>
		<el-table
			ref="productTable"
			:data="productList"
			border
			size="small"
			max-height="400"
			@selection-change="productSelectionChange"
		>
			<el-table-column type="selection" width="50"></el-table-column>
			<el-table-column prop="name" label="商品名称" min-width="120"></el-table-column>
			<el-table-column prop="code" label="商品编码" width="100"></el-table-column>
			<el-table-column prop="categoryName" label="分类" width="80"></el-table-column>
			<el-table-column prop="spec" label="规格" width="80"></el-table-column>
			<el-table-column prop="unitName" label="单位" width="60"></el-table-column>
			<el-table-column prop="price" label="参考单价" width="90">
				<template #default="scope">
					<span>¥{{ scope.row.price || '0.00' }}</span>
				</template>
			</el-table-column>
		</el-table>
		<template #footer>
			<el-button @click="dialog.productSelect = false">取 消</el-button>
			<el-button type="primary" @click="confirmProductSelect">确 定</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	emits: ['success', 'closed'],
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增采购单',
				edit: '编辑采购单'
			},
			visible: false,
			isSaving: false,
			dialog: {
				productSelect: false
			},
			productSearch: '',
			productList: [],
			productSelection: [],
			form: {
				id: null,
				supplierId: null,
				warehouseId: null,
				orderDate: '',
				discountAmount: 0,
				paidAmount: 0,
				remark: '',
				totalAmount: 0,
				items: []
			},
			rules: {
				supplierId: [
					{required: true, message: '请选择供应商', trigger: 'change'}
				],
				warehouseId: [
					{required: true, message: '请选择仓库', trigger: 'change'}
				],
				orderDate: [
					{required: true, message: '请选择采购日期', trigger: 'change'}
				]
			}
		}
	},
	watch: {
		'form.items': {
			deep: true,
			handler() {
				this.calcTotalAmount()
			}
		},
		'form.discountAmount': {
			handler() {
				this.calcTotalAmount()
			}
		}
	},
	methods: {
		open(mode='add'){
			this.mode = mode;
			this.visible = true;
			if (mode === 'add') {
				this.form = {
					id: null,
					supplierId: null,
					warehouseId: null,
					orderDate: '',
					discountAmount: 0,
					paidAmount: 0,
					remark: '',
					totalAmount: 0,
					items: []
				}
			}
			return this;
		},
		calcSubtotal(row){
			row.subtotal = (row.quantity || 0) * (row.price || 0)
			this.calcTotalAmount()
		},
		calcTotalAmount(){
			let total = 0
			for (const item of this.form.items) {
				total += (item.quantity || 0) * (item.price || 0)
			}
			this.form.totalAmount = Math.round(total * 100) / 100
		},
		addItem(){
			this.productSearch = ''
			this.loadProducts()
			this.dialog.productSelect = true
		},
		async loadProducts(){
			const res = await this.$API.wms.product.page.get({
				page: 1,
				pageSize: 100,
				keyword: this.productSearch || null
			})
			this.productList = res.data.records || []
		},
		productSelectionChange(selection){
			this.productSelection = selection
		},
		confirmProductSelect(){
			for (const product of this.productSelection) {
				const exists = this.form.items.some(item => item.productId === product.id)
				if (!exists) {
					this.form.items.push({
						productId: product.id,
						productName: product.name,
						productCode: product.code,
						categoryName: product.categoryName,
						unitId: product.unitId,
						unit: product.unitName,
						spec: product.spec || '',
						warehouseId: this.form.warehouseId,
						warehouseName: '',
						quantity: 1,
						price: product.price || 0,
						subtotal: product.price || 0
					})
				}
			}
			if (this.form.warehouseId) {
				this.updateItemsWarehouse()
			}
			this.dialog.productSelect = false
			this.calcTotalAmount()
		},
		updateItemsWarehouse(){
			for (const item of this.form.items) {
				item.warehouseId = this.form.warehouseId
				const warehouse = this.$API.wms.warehouse.list
				item.warehouseName = ''
			}
		},
		removeItem(index){
			this.form.items.splice(index, 1)
			this.calcTotalAmount()
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					if (this.form.items.length === 0) {
						this.$message.warning('请添加采购商品')
						return
					}
					this.isSaving = true;
					try {
						const submitData = {
							id: this.form.id,
							supplierId: this.form.supplierId,
							warehouseId: this.form.warehouseId,
							orderDate: this.form.orderDate,
							discountAmount: this.form.discountAmount,
							paidAmount: this.form.paidAmount,
							remark: this.form.remark,
							totalAmount: this.form.totalAmount,
							items: this.form.items.map(item => ({
								productId: item.productId,
								unitId: item.unitId,
								warehouseId: item.warehouseId,
								quantity: item.quantity,
								price: item.price,
								amount: item.subtotal
							}))
						}
						if (this.mode === 'add') {
							await this.$API.wms.purchase.save.post(submitData);
						} else {
							await this.$API.wms.purchase.update.post(submitData);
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
			const res = await this.$API.wms.purchase.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.supplierId = data.supplierId
			this.form.warehouseId = data.warehouseId
			this.form.orderDate = data.orderDate
			this.form.discountAmount = data.discountAmount || 0
			this.form.paidAmount = data.paidAmount || 0
			this.form.remark = data.remark || ''
			this.form.totalAmount = data.totalAmount || 0
			this.form.items = (data.items || []).map(item => ({
				productId: item.productId,
				productName: item.productName,
				productCode: item.productCode,
				spec: item.spec || '',
				unit: item.unit || '个',
				warehouseId: item.warehouseId,
				warehouseName: item.warehouseName || '',
				quantity: item.quantity,
				price: item.price,
				subtotal: item.subtotal || (item.quantity * item.price)
			}))
		}
	}
}
</script>
