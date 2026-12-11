<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-button v-auth="'wms:barcode:add'" type="primary" icon="el-icon-plus" @click="generate">生成条码</el-button>
			</div>
			<div class="right-panel">
				<el-input v-model="searchBarcode" placeholder="条码" clearable style="width: 150px;"></el-input>
				<el-button type="primary" icon="el-icon-search" @click="search">搜索</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="条码" prop="barcode" min-width="200"></el-table-column>
				<el-table-column label="商品" prop="productId" width="150">
					<template #default="scope">
						{{ getProductName(scope.row.productId) }}
					</template>
				</el-table-column>
				<el-table-column label="条码类型" prop="barcodeType" width="100">
					<template #default="scope">
						{{ scope.row.barcodeType || 'EAN13' }}
					</template>
				</el-table-column>
				<el-table-column label="状态" prop="status" width="80">
					<template #default="scope">
						<el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
							{{ scope.row.status === 1 ? '已使用' : '未使用' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="160"></el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-button type="primary" size="small" link @click="print(scope.row)">打印</el-button>
						<el-button v-auth="'wms:barcode:delete'" v-if="scope.row.status === 0" type="danger" size="small" link @click="del(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialogVisible" title="生成条码" width="500px" destroy-on-close>
		<el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
			<el-form-item label="商品" prop="productId">
				<el-select v-model="form.productId" placeholder="请选择商品" style="width: 100%;">
					<el-option v-for="item in productList" :key="item.id" :label="item.name" :value="item.id"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="生成数量" prop="quantity">
				<el-input-number v-model="form.quantity" :min="1" :max="100" style="width: 100%;"></el-input-number>
			</el-form-item>
			<el-form-item label="条码类型" prop="barcodeType">
				<el-select v-model="form.barcodeType" style="width: 100%;">
					<el-option label="EAN13" value="EAN13"></el-option>
					<el-option label="CODE128" value="CODE128"></el-option>
					<el-option label="QR Code" value="QRCODE"></el-option>
				</el-select>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialogVisible = false">取消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">生成</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'wms_barcode_index',
	data() {
		return {
			apiObj: this.$API.wms.barcode.page,
			dialogVisible: false,
			isSaving: false,
			searchBarcode: '',
			productList: [],
			form: {
				productId: null,
				quantity: 1,
				barcodeType: 'EAN13'
			},
			rules: {
				productId: [{required: true, message: '请选择商品', trigger: 'change'}],
				quantity: [{required: true, message: '请输入数量', trigger: 'blur'}]
			}
		}
	},
	mounted() {
		this.loadProductList()
	},
	methods: {
		async loadProductList() {
			const res = await this.$API.wms.product.list.get()
			this.productList = res.data || []
		},
		getProductName(productId) {
			const product = this.productList.find(p => p.id === productId)
			return product ? product.name : productId
		},
		search(){
			this.$refs.table.reload({
				barcode: this.searchBarcode
			})
		},
		generate(){
			this.form = {
				productId: null,
				quantity: 1,
				barcodeType: 'EAN13'
			}
			this.dialogVisible = true
		},
		print(row) {
			this.$message.info("打印功能开发中")
		},
		async del(row) {
			await this.$confirm(`确定删除条码"${row.barcode}"吗？`, '提示', { type: 'warning' })
			await this.$API.wms.barcode.delete.post(row.id)
			this.$refs.table.refresh()
			this.$message.success("删除成功")
		},
		submit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						await this.$API.wms.barcode.generate.post(this.form)
						this.dialogVisible = false
						this.$refs.table.refresh()
						this.$message.success("生成成功")
					} catch (error) {
						this.$message.error("生成失败")
					} finally {
						this.isSaving = false
					}
				}
			})
		},
		selectionChange(selection) {
			this.selection = selection
		}
	}
}
</script>
