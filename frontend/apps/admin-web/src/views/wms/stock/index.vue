<template>
	<el-container>
		<el-header>
			<div class="right-panel">
				<div class="right-panel-search">
					<el-input v-model="search.keyword" placeholder="商品名称/编码" clearable style="width: 200px;"></el-input>
					<sc-select
						v-model="search.warehouseId"
						:apiObj="$API.wms.warehouse.list"
						placeholder="仓库"
						clearable
						style="width: 150px;"
						:props="{ value: 'id', label: 'name' }"
					/>
					<el-button type="primary" icon="el-icon-search" @click="upsearch">搜索</el-button>
				</div>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="table" :apiObj="apiObj" row-key="id" @selection-change="selectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="#" type="index" width="50"></el-table-column>
				<el-table-column label="商品名称" prop="productName" min-width="150"></el-table-column>
				<el-table-column label="商品编码" prop="productCode" width="120"></el-table-column>
				<el-table-column label="仓库名称" prop="warehouseName" width="120"></el-table-column>
				<el-table-column label="当前库存" prop="quantity" width="100" align="right"></el-table-column>
				<el-table-column label="可用库存" prop="availableQuantity" width="100" align="right"></el-table-column>
				<el-table-column label="锁定库存" prop="lockedQuantity" width="100" align="right"></el-table-column>
				<el-table-column label="成本单价" prop="costPrice" width="100" align="right">
					<template #default="scope">
						<span>¥{{ scope.row.costPrice || '0.00' }}</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" fixed="right" align="center" width="150">
					<template #default="scope">
						<el-dropdown>
							<el-button type="primary" link size="small">
								更多 <i class="el-icon-arrow-down el-icon--right"></i>
							</el-button>
							<template #dropdown>
								<el-dropdown-menu>
									<el-dropdown-item @click="viewRecords(scope.row)">库存记录</el-dropdown-item>
									<el-dropdown-item v-auth="'wms:stock:adjust'" @click="adjust(scope.row)">调整库存</el-dropdown-item>
								</el-dropdown-menu>
							</template>
						</el-dropdown>
					</template>
				</el-table-column>
			</scTable>
		</el-main>
	</el-container>

	<el-dialog v-model="dialog.records" title="库存记录" width="900px" destroy-on-close>
		<div v-if="recordData.id">
			<div style="margin-bottom: 15px;">
				<el-descriptions :column="3" border size="small">
					<el-descriptions-item label="商品名称">{{ recordData.productName }}</el-descriptions-item>
					<el-descriptions-item label="商品编码">{{ recordData.productCode }}</el-descriptions-item>
					<el-descriptions-item label="仓库名称">{{ recordData.warehouseName }}</el-descriptions-item>
					<el-descriptions-item label="当前库存">{{ recordData.quantity }}</el-descriptions-item>
					<el-descriptions-item label="可用库存">{{ recordData.availableQuantity }}</el-descriptions-item>
					<el-descriptions-item label="锁定库存">{{ recordData.lockedQuantity }}</el-descriptions-item>
				</el-descriptions>
			</div>
			<el-table :data="recordList" border size="small" max-height="400">
				<el-table-column prop="orderType" label="单据类型" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.orderType === 'purchase'" size="small">采购入库</el-tag>
						<el-tag v-else-if="scope.row.orderType === 'sale'" size="small" type="warning">销售出库</el-tag>
						<el-tag v-else-if="scope.row.orderType === 'adjust'" size="small" type="info">库存调整</el-tag>
						<el-tag v-else-if="scope.row.orderType === 'check'" size="small" type="success">盘点</el-tag>
						<el-tag v-else-if="scope.row.orderType === 'transfer_in'" size="small">调拨入库</el-tag>
						<el-tag v-else-if="scope.row.orderType === 'transfer_out'" size="small" type="warning">调拨出库</el-tag>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderNo" label="单据编号" width="150"></el-table-column>
				<el-table-column label="记录类型" width="100">
					<template #default="scope">
						<el-tag :type="scope.row.quantity >= 0 ? 'success' : 'warning'" size="small">
							{{ scope.row.quantity >= 0 ? '入库' : '出库' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="变动数量" width="100" align="right">
					<template #default="scope">
						<span :style="{ color: scope.row.quantity >= 0 ? '#67c23a' : '#e6a23c' }">
							{{ scope.row.quantity >= 0 ? '+' : '' }}{{ scope.row.quantity }}
						</span>
					</template>
				</el-table-column>
				<el-table-column label="变动前" width="100" align="right">
					<template #default="scope">
						<span>{{ scope.row.beforeQuantity || 0 }}</span>
					</template>
				</el-table-column>
				<el-table-column label="变动后" width="100" align="right">
					<template #default="scope">
						<span>{{ scope.row.afterQuantity || 0 }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="operator" label="操作人" width="100"></el-table-column>
				<el-table-column prop="createTime" label="操作时间" width="160"></el-table-column>
			</el-table>
			<div style="margin-top: 15px; text-align: right;">
				<el-pagination
					v-model:current-page="recordPagination.page"
					v-model:page-size="recordPagination.pageSize"
					:total="recordPagination.total"
					layout="total, prev, pager, next"
					@current-change="loadRecords"
				/>
			</div>
		</div>
	</el-dialog>

	<el-dialog v-model="dialog.adjust" title="调整库存" width="500px" destroy-on-close>
		<el-form :model="adjustForm" ref="adjustFormRef" label-width="100px">
			<el-form-item label="商品名称">
				<span>{{ adjustForm.productName }}</span>
			</el-form-item>
			<el-form-item label="商品编码">
				<span>{{ adjustForm.productCode }}</span>
			</el-form-item>
			<el-form-item label="仓库名称">
				<span>{{ adjustForm.warehouseName }}</span>
			</el-form-item>
			<el-form-item label="当前库存">
				<span>{{ adjustForm.currentQuantity }}</span>
			</el-form-item>
			<el-form-item label="调整数量" prop="quantity" :rules="[{ required: true, message: '请输入调整数量', trigger: 'blur' }]">
				<el-input-number
					v-model="adjustForm.quantity"
					:precision="0"
					:step="1"
					placeholder="正数增加，负数减少"
					style="width: 100%;"
				/>
				<div style="color: #909399; font-size: 12px; margin-top: 5px;">
					正数表示增加库存，负数表示减少库存
				</div>
			</el-form-item>
			<el-form-item label="调整后库存">
				<span :style="{ color: adjustForm.quantity > 0 ? '#67c23a' : adjustForm.quantity < 0 ? '#e6a23c' : '' }">
					{{ adjustForm.currentQuantity + (adjustForm.quantity || 0) }}
				</span>
			</el-form-item>
			<el-form-item label="调整原因" prop="remark">
				<el-input
					v-model="adjustForm.remark"
					type="textarea"
					:rows="3"
					placeholder="请输入调整原因"
				></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="dialog.adjust = false">取消</el-button>
			<el-button type="primary" @click="submitAdjust" :loading="submitLoading">确认调整</el-button>
		</template>
	</el-dialog>
</template>

<script>
export default {
	name: 'wms_stock_index',
	data() {
		return {
			dialog: {
				records: false,
				adjust: false
			},
			apiObj: this.$API.wms.stock.page,
			selection: [],
			search: {
				keyword: null,
				warehouseId: null
			},
			recordData: {},
			recordList: [],
			recordPagination: {
				page: 1,
				pageSize: 10,
				total: 0
			},
			adjustForm: {
				id: null,
				productName: '',
				productCode: '',
				warehouseName: '',
				warehouseId: null,
				productId: null,
				currentQuantity: 0,
				quantity: null,
				remark: ''
			},
			submitLoading: false
		}
	},
	methods: {
		selectionChange(selection) {
			this.selection = selection
		},
		upsearch() {
			this.$refs.table.upData(this.search)
		},
		async viewRecords(row) {
			this.recordData = row
			this.recordPagination.page = 1
			this.dialog.records = true
			await this.loadRecords()
		},
		async loadRecords() {
			const res = await this.$API.wms.stock.recordPage.get({
				pageNumber: this.recordPagination.page,
				pageSize: this.recordPagination.pageSize,
				productId: this.recordData.productId,
				warehouseId: this.recordData.warehouseId
			})
			this.recordList = res.data.records || []
			this.recordPagination.total = res.data.totalRow || 0
		},
		adjust(row) {
			this.adjustForm = {
				id: row.id,
				productName: row.productName,
				productCode: row.productCode,
				warehouseName: row.warehouseName,
				warehouseId: row.warehouseId,
				productId: row.productId,
				currentQuantity: row.quantity,
				quantity: null,
				remark: ''
			}
			this.dialog.adjust = true
		},
		async submitAdjust() {
			if (this.adjustForm.quantity === null || this.adjustForm.quantity === 0) {
				this.$message.warning('请输入调整数量')
				return
			}
			this.submitLoading = true
			try {
				await this.$API.wms.stock.adjust.post({
					id: this.adjustForm.id,
					warehouseId: this.adjustForm.warehouseId,
					productId: this.adjustForm.productId,
					quantity: this.adjustForm.quantity,
					recordType: 3,
					orderType: 'adjust',
					remark: this.adjustForm.remark
				})
				this.$message.success('库存调整成功')
				this.dialog.adjust = false
				this.$refs.table.refresh()
			} catch (e) {
				console.error(e)
			} finally {
				this.submitLoading = false
			}
		}
	}
}
</script>

<style scoped>
</style>
