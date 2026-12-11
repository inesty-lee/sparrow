<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="1400" destroy-on-close @closed="$emit('closed')">
		<div style="display: flex; gap: 20px; min-height: 500px;">
			<div style="flex: 0 0 350px;">
				<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right">
					<el-form-item label="客户" prop="customerId">
						<sc-select
							v-model="form.customerId"
							:apiObj="$API.wms.customer.list"
							placeholder="请选择客户"
							clearable
							filterable
							style="width: 100%;"
							:props="{ value: 'id', label: 'name' }"
							@change="handleCustomerChange"
						/>
					</el-form-item>
					<el-form-item label="客户电话">
						<el-input v-model="form.customerPhone" placeholder="客户电话" disabled></el-input>
					</el-form-item>
					<el-form-item label="客户地址">
						<el-input v-model="form.customerAddress" placeholder="客户地址" disabled></el-input>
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
					<el-form-item label="销售日期" prop="orderDate">
						<el-date-picker
							v-model="form.orderDate"
							type="date"
							placeholder="请选择销售日期"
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
					<el-form-item label="已收款" prop="paidAmount">
						<el-input-number
							v-model="form.paidAmount"
							:min="0"
							:precision="2"
							:step="1"
							placeholder="请输入已收款"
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
					<el-table-column prop="stockQuantity" label="库存" width="70" align="right">
						<template #default="scope">
							<span :style="{ color: scope.row.stockQuantity > 0 ? '#67c23a' : '#f56c6c' }">
								{{ scope.row.stockQuantity || 0 }}
							</span>
						</template>
					</el-table-column>
					<el-table-column prop="quantity" label="数量" width="130">
						<template #default="scope">
							<el-input-number
								v-model="scope.row.quantity"
								:min="1"
								:max="scope.row.stockQuantity"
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
						<el-descriptions-item label="应收金额">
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

	<el-dialog v-model="dialog.productSelect" title="选择商品" width="1000px" destroy-on-close>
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
			<el-table-column type="selection" width="50" :selectable="canSelect"></el-table-column>
			<el-table-column prop="productName" label="商品名称" min-width="120"></el-table-column>
			<el-table-column prop="productCode" label="商品编码" width="100"></el-table-column>
			<el-table-column prop="categoryName" label="分类" width="80"></el-table-column>
			<el-table-column prop="spec" label="规格" width="80"></el-table-column>
			<el-table-column prop="unitName" label="单位" width="60"></el-table-column>
			<el-table-column prop="quantity" label="可用库存" width="90" align="right">
				<template #default="scope">
					<span :style="{ color: scope.row.availableQuantity > 0 ? '#67c23a' : '#f56c6c' }">
						{{ scope.row.availableQuantity || 0 }}
					</span>
				</template>
			</el-table-column>
			<el-table-column prop="costPrice" label="成本价" width="90">
				<template #default="scope">
					<span>¥{{ scope.row.costPrice || '0.00' }}</span>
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
				add: '新增销售单',
				edit: '编辑销售单'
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
				customerId: null,
				customerName: '',
				customerPhone: '',
				customerAddress: '',
				warehouseId: null,
				orderDate: '',
				discountAmount: 0,
				paidAmount: 0,
				remark: '',
				totalAmount: 0,
				items: []
			},
			rules: {
				customerId: [
					{required: true, message: '请选择客户', trigger: 'change'}
				],
				warehouseId: [
					{required: true, message: '请选择仓库', trigger: 'change'}
				],
				orderDate: [
					{required: true, message: '请选择销售日期', trigger: 'change'}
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
					customerId: null,
					customerName: '',
					customerPhone: '',
					customerAddress: '',
					warehouseId: null,
					orderDate: this.getCurrentDate(),
					discountAmount: 0,
					paidAmount: 0,
					remark: '',
					totalAmount: 0,
					items: []
				}
			}
			return this;
		},
		getCurrentDate(){
			const now = new Date();
			const year = now.getFullYear();
			const month = String(now.getMonth() + 1).padStart(2, '0');
			const day = String(now.getDate()).padStart(2, '0');
			return `${year}-${month}-${day}`;
		},
		async handleCustomerChange(customerId){
			if (customerId) {
				const res = await this.$API.wms.customer.list.get({id: customerId});
				if (res.data && res.data.length > 0) {
					const customer = res.data[0];
					this.form.customerName = customer.name;
					this.form.customerPhone = customer.phone || customer.mobile || '';
					this.form.customerAddress = customer.address || '';
				}
			} else {
				this.form.customerName = '';
				this.form.customerPhone = '';
				this.form.customerAddress = '';
			}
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
			if (!this.form.warehouseId) {
				this.$message.warning('请先选择仓库')
				return
			}
			this.productSearch = ''
			this.loadProducts()
			this.dialog.productSelect = true
		},
		async loadProducts(){
			const res = await this.$API.wms.stock.list.get({
				warehouseId: this.form.warehouseId,
				keyword: this.productSearch || null
			})
			this.productList = res.data || []
		},
		canSelect(row){
			return row.availableQuantity > 0
		},
		productSelectionChange(selection){
			this.productSelection = selection
		},
		confirmProductSelect(){
			for (const stock of this.productSelection) {
				const exists = this.form.items.some(item => item.productId === stock.productId)
				if (!exists) {
					this.form.items.push({
						productId: stock.productId,
						productName: stock.productName,
						productCode: stock.productCode,
						categoryName: stock.categoryName,
						unitId: stock.unitId,
						unit: stock.unitName,
						spec: stock.spec || '',
						warehouseId: this.form.warehouseId,
						warehouseName: '',
						quantity: 1,
						price: stock.costPrice || 0,
						subtotal: stock.costPrice || 0,
						stockQuantity: stock.availableQuantity
					})
				}
			}
			this.dialog.productSelect = false
			this.calcTotalAmount()
		},
		removeItem(index){
			this.form.items.splice(index, 1)
			this.calcTotalAmount()
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					if (this.form.items.length === 0) {
						this.$message.warning('请添加销售商品')
						return
					}
					this.isSaving = true;
					try {
						const submitData = {
							id: this.form.id,
							customerId: this.form.customerId,
							customerName: this.form.customerName,
							customerPhone: this.form.customerPhone,
							customerAddress: this.form.customerAddress,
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
							await this.$API.wms.sale.save.post(submitData);
						} else {
							await this.$API.wms.sale.update.post(submitData);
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
			const res = await this.$API.wms.sale.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.customerId = data.customerId
			this.form.customerName = data.customerName
			this.form.customerPhone = data.customerPhone || ''
			this.form.customerAddress = data.customerAddress || ''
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
