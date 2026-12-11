<template>
	<el-container>
		<el-header>
			<div class="right-panel">
				<el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 240px;" @change="loadData"></el-date-picker>
			</div>
		</el-header>
		<el-main class="nopadding">
			<el-tabs v-model="activeTab" @tab-change="handleTabChange">
				<el-tab-pane label="概览" name="overview">
					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="6">
							<el-card shadow="hover">
								<el-statistic title="商品总数" :value="stockOverview.totalProducts || 0">
									<template #suffix>种</template>
								</el-statistic>
							</el-card>
						</el-col>
						<el-col :span="6">
							<el-card shadow="hover">
								<el-statistic title="仓库总数" :value="stockOverview.totalWarehouses || 0">
									<template #suffix>个</template>
								</el-statistic>
							</el-card>
						</el-col>
						<el-col :span="6">
							<el-card shadow="hover">
								<el-statistic title="库存总金额" :value="stockOverview.totalStockAmount || 0" :precision="2">
									<template #prefix>¥</template>
								</el-statistic>
							</el-card>
						</el-col>
						<el-col :span="6">
							<el-card shadow="hover">
								<el-statistic title="低库存预警" :value="stockOverview.lowStockCount || 0">
									<template #suffix>种</template>
								</el-statistic>
							</el-card>
						</el-col>
					</el-row>

					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>采购统计</span>
								</template>
								<el-descriptions :column="2" border>
									<el-descriptions-item label="采购单数">{{ purchaseSummary.totalOrders || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="采购金额">¥{{ purchaseSummary.totalAmount || 0 }}</el-descriptions-item>
									<el-descriptions-item label="待处理">{{ purchaseSummary.pendingCount || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="已完成">{{ purchaseSummary.completedCount || 0 }} 单</el-descriptions-item>
								</el-descriptions>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>销售统计</span>
								</template>
								<el-descriptions :column="2" border>
									<el-descriptions-item label="销售单数">{{ saleSummary.totalOrders || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="销售金额">¥{{ saleSummary.totalAmount || 0 }}</el-descriptions-item>
									<el-descriptions-item label="待处理">{{ saleSummary.pendingCount || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="已完成">{{ saleSummary.completedCount || 0 }} 单</el-descriptions-item>
								</el-descriptions>
							</el-card>
						</el-col>
					</el-row>

					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>入库统计</span>
								</template>
								<el-descriptions :column="2" border>
									<el-descriptions-item label="入库单数">{{ inboundSummary.totalOrders || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="入库金额">¥{{ inboundSummary.totalAmount || 0 }}</el-descriptions-item>
									<el-descriptions-item label="采购入库">{{ inboundSummary.purchaseCount || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="其他入库">{{ inboundSummary.otherInboundCount || 0 }} 单</el-descriptions-item>
								</el-descriptions>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>出库统计</span>
								</template>
								<el-descriptions :column="2" border>
									<el-descriptions-item label="出库单数">{{ outboundSummary.totalOrders || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="出库金额">¥{{ outboundSummary.totalAmount || 0 }}</el-descriptions-item>
									<el-descriptions-item label="销售出库">{{ outboundSummary.saleCount || 0 }} 单</el-descriptions-item>
									<el-descriptions-item label="其他出库">{{ outboundSummary.otherOutboundCount || 0 }} 单</el-descriptions-item>
								</el-descriptions>
							</el-card>
						</el-col>
					</el-row>

					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>库存分布（按仓库）</span>
								</template>
								<div ref="stockPieChart" style="height: 300px;"></div>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>采购销售对比</span>
								</template>
								<div ref="compareBarChart" style="height: 300px;"></div>
							</el-card>
						</el-col>
					</el-row>

					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="24">
							<el-card shadow="hover">
								<template #header>
									<span>月度趋势</span>
								</template>
								<div ref="trendLineChart" style="height: 350px;"></div>
							</el-card>
						</el-col>
					</el-row>

					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>按仓库统计库存</span>
								</template>
								<el-table :data="stockByWarehouse" size="small" max-height="300">
									<el-table-column label="仓库名称" prop="warehouseName"></el-table-column>
									<el-table-column label="商品种类" prop="productCount"></el-table-column>
									<el-table-column label="库存数量" prop="totalQuantity"></el-table-column>
									<el-table-column label="库存金额" prop="totalAmount">
										<template #default="scope">
											¥{{ scope.row.totalAmount || 0 }}
										</template>
									</el-table-column>
								</el-table>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>低库存商品</span>
								</template>
								<el-table :data="lowStockList" size="small" max-height="300">
									<el-table-column label="商品名称" prop="productName"></el-table-column>
									<el-table-column label="当前库存" prop="currentStock"></el-table-column>
									<el-table-column label="最小库存" prop="minStock"></el-table-column>
									<el-table-column label="缺口" prop="shortage">
										<template #default="scope">
											<el-tag type="danger" size="small">{{ scope.row.shortage }}</el-tag>
										</template>
									</el-table-column>
								</el-table>
							</el-card>
						</el-col>
					</el-row>
				</el-tab-pane>

				<el-tab-pane label="库存报表" name="stock">
					<el-card shadow="hover">
						<template #header>
							<div style="display: flex; justify-content: space-between; align-items: center;">
								<span>库存记录</span>
								<div>
									<el-select v-model="stockRecordFilter.warehouseId" placeholder="选择仓库" clearable style="width: 150px; margin-right: 10px;" @change="loadStockRecordPage">
										<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
									</el-select>
									<el-select v-model="stockRecordFilter.recordType" placeholder="记录类型" clearable style="width: 150px;" @change="loadStockRecordPage">
										<el-option label="入库" :value="1"></el-option>
										<el-option label="出库" :value="2"></el-option>
									</el-select>
								</div>
							</div>
						</template>
						<el-table :data="stockRecordList" size="small" v-loading="stockRecordLoading">
							<el-table-column label="商品名称" prop="productName"></el-table-column>
							<el-table-column label="商品编号" prop="productCode"></el-table-column>
							<el-table-column label="仓库" prop="warehouseName"></el-table-column>
							<el-table-column label="业务类型" prop="orderType">
								<template #default="scope">
									{{ getOrderTypeText(scope.row.orderType) }}
								</template>
							</el-table-column>
							<el-table-column label="单号" prop="orderNo"></el-table-column>
							<el-table-column label="记录类型" prop="recordType">
								<template #default="scope">
									<el-tag :type="scope.row.recordType === 1 ? 'success' : 'danger'" size="small">
										{{ scope.row.recordType === 1 ? '入库' : '出库' }}
									</el-tag>
								</template>
							</el-table-column>
							<el-table-column label="数量" prop="quantity">
								<template #default="scope">
									<span :style="{color: scope.row.recordType === 1 ? 'green' : 'red'}">
										{{ scope.row.quantity }}
									</span>
								</template>
							</el-table-column>
							<el-table-column label="变动前" prop="beforeQuantity"></el-table-column>
							<el-table-column label="变动后" prop="afterQuantity"></el-table-column>
							<el-table-column label="金额" prop="amount">
								<template #default="scope">
									¥{{ scope.row.amount || 0 }}
								</template>
							</el-table-column>
							<el-table-column label="时间" prop="createTime" width="160"></el-table-column>
						</el-table>
						<el-pagination
							v-model:current-page="stockRecordPage.pageNumber"
							v-model:page-size="stockRecordPage.pageSize"
							:page-sizes="[10, 20, 50, 100]"
							layout="total, sizes, prev, pager, next, jumper"
							:total="stockRecordPage.totalRow"
							@size-change="loadStockRecordPage"
							@current-change="loadStockRecordPage"
							style="margin-top: 15px; justify-content: flex-end;">
						</el-pagination>
					</el-card>
				</el-tab-pane>

				<el-tab-pane label="采购报表" name="purchase">
					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>采购商品排名（按金额）</span>
								</template>
								<el-table :data="purchaseProductRank" size="small" max-height="400">
									<el-table-column label="排名" type="index" width="60"></el-table-column>
									<el-table-column label="商品名称" prop="productName"></el-table-column>
									<el-table-column label="商品编号" prop="productCode"></el-table-column>
									<el-table-column label="分类" prop="categoryName"></el-table-column>
									<el-table-column label="单位" prop="unitName"></el-table-column>
									<el-table-column label="采购数量" prop="totalQuantity"></el-table-column>
									<el-table-column label="采购金额" prop="totalAmount">
										<template #default="scope">
											¥{{ scope.row.totalAmount || 0 }}
										</template>
									</el-table-column>
									<el-table-column label="采购次数" prop="orderCount"></el-table-column>
								</el-table>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<div style="display: flex; justify-content: space-between; align-items: center;">
										<span>采购明细</span>
										<div>
											<el-select v-model="purchaseDetailFilter.warehouseId" placeholder="选择仓库" clearable style="width: 150px;" @change="loadPurchaseDetailPage">
												<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
											</el-select>
										</div>
									</div>
								</template>
								<el-table :data="purchaseDetailList" size="small" max-height="340" v-loading="purchaseDetailLoading">
									<el-table-column label="采购单号" prop="orderNo" width="140"></el-table-column>
									<el-table-column label="商品名称" prop="productName"></el-table-column>
									<el-table-column label="商品编号" prop="productCode"></el-table-column>
									<el-table-column label="仓库" prop="warehouseName"></el-table-column>
									<el-table-column label="数量" prop="quantity"></el-table-column>
									<el-table-column label="单价" prop="price">
										<template #default="scope">
											¥{{ scope.row.price || 0 }}
										</template>
									</el-table-column>
									<el-table-column label="金额" prop="amount">
										<template #default="scope">
											¥{{ scope.row.amount || 0 }}
										</template>
									</el-table-column>
									<el-table-column label="状态" prop="status">
										<template #default="scope">
											<el-tag :type="scope.row.status === 2 ? 'success' : 'info'" size="small">
												{{ scope.row.status === 2 ? '已完成' : '待处理' }}
											</el-tag>
										</template>
									</el-table-column>
								</el-table>
								<el-pagination
									v-model:current-page="purchaseDetailPage.pageNumber"
									v-model:page-size="purchaseDetailPage.pageSize"
									:page-sizes="[10, 20, 50]"
									layout="total, sizes, prev, pager, next"
									:total="purchaseDetailPage.totalRow"
									@size-change="loadPurchaseDetailPage"
									@current-change="loadPurchaseDetailPage"
									style="margin-top: 15px; justify-content: flex-end;"
									small>
								</el-pagination>
							</el-card>
						</el-col>
					</el-row>
				</el-tab-pane>

				<el-tab-pane label="销售报表" name="sale">
					<el-row :gutter="20" style="margin-bottom: 20px;">
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<span>销售商品排名（按金额）</span>
								</template>
								<el-table :data="saleProductRank" size="small" max-height="400">
									<el-table-column label="排名" type="index" width="60"></el-table-column>
									<el-table-column label="商品名称" prop="productName"></el-table-column>
									<el-table-column label="商品编号" prop="productCode"></el-table-column>
									<el-table-column label="分类" prop="categoryName"></el-table-column>
									<el-table-column label="单位" prop="unitName"></el-table-column>
									<el-table-column label="销售数量" prop="totalQuantity"></el-table-column>
									<el-table-column label="销售金额" prop="totalAmount">
										<template #default="scope">
											¥{{ scope.row.totalAmount || 0 }}
										</template>
									</el-table-column>
									<el-table-column label="销售次数" prop="orderCount"></el-table-column>
								</el-table>
							</el-card>
						</el-col>
						<el-col :span="12">
							<el-card shadow="hover">
								<template #header>
									<div style="display: flex; justify-content: space-between; align-items: center;">
										<span>销售明细</span>
										<div>
											<el-select v-model="saleDetailFilter.warehouseId" placeholder="选择仓库" clearable style="width: 150px; margin-right: 10px;" @change="loadSaleDetailPage">
												<el-option v-for="item in warehouseList" :key="item.id" :label="item.name" :value="item.id"></el-option>
											</el-select>
											<el-select v-model="saleDetailFilter.customerId" placeholder="选择客户" clearable style="width: 150px;" @change="loadSaleDetailPage">
												<el-option v-for="item in customerList" :key="item.id" :label="item.name" :value="item.id"></el-option>
											</el-select>
										</div>
									</div>
								</template>
								<el-table :data="saleDetailList" size="small" max-height="340" v-loading="saleDetailLoading">
									<el-table-column label="销售单号" prop="orderNo" width="140"></el-table-column>
									<el-table-column label="商品名称" prop="productName"></el-table-column>
									<el-table-column label="商品编号" prop="productCode"></el-table-column>
									<el-table-column label="仓库" prop="warehouseName"></el-table-column>
									<el-table-column label="客户" prop="customerName"></el-table-column>
									<el-table-column label="数量" prop="quantity"></el-table-column>
									<el-table-column label="单价" prop="price">
										<template #default="scope">
											¥{{ scope.row.price || 0 }}
										</template>
									</el-table-column>
									<el-table-column label="金额" prop="amount">
										<template #default="scope">
											¥{{ scope.row.amount || 0 }}
										</template>
									</el-table-column>
									<el-table-column label="状态" prop="status">
										<template #default="scope">
											<el-tag :type="scope.row.status === 2 ? 'success' : 'info'" size="small">
												{{ scope.row.status === 2 ? '已完成' : '待处理' }}
											</el-tag>
										</template>
									</el-table-column>
								</el-table>
								<el-pagination
									v-model:current-page="saleDetailPage.pageNumber"
									v-model:page-size="saleDetailPage.pageSize"
									:page-sizes="[10, 20, 50]"
									layout="total, sizes, prev, pager, next"
									:total="saleDetailPage.totalRow"
									@size-change="loadSaleDetailPage"
									@current-change="loadSaleDetailPage"
									style="margin-top: 15px; justify-content: flex-end;"
									small>
								</el-pagination>
							</el-card>
						</el-col>
					</el-row>
				</el-tab-pane>
			</el-tabs>
		</el-main>
	</el-container>
</template>

<script>
import * as echarts from 'echarts'

export default {
	name: 'wms_report_index',
	data() {
		return {
			activeTab: 'overview',
			dateRange: [],
			stockOverview: {},
			stockByWarehouse: [],
			lowStockList: [],
			purchaseSummary: {},
			saleSummary: {},
			inboundSummary: {},
			outboundSummary: {},
			monthlyTrend: [],
			warehouseList: [],
			customerList: [],
			stockRecordList: [],
			stockRecordLoading: false,
			stockRecordPage: {
				pageNumber: 1,
				pageSize: 20,
				totalRow: 0
			},
			stockRecordFilter: {
				warehouseId: null,
				recordType: null
			},
			purchaseDetailList: [],
			purchaseDetailLoading: false,
			purchaseDetailPage: {
				pageNumber: 1,
				pageSize: 10,
				totalRow: 0
			},
			purchaseDetailFilter: {
				warehouseId: null
			},
			purchaseProductRank: [],
			saleDetailList: [],
			saleDetailLoading: false,
			saleDetailPage: {
				pageNumber: 1,
				pageSize: 10,
				totalRow: 0
			},
			saleDetailFilter: {
				warehouseId: null,
				customerId: null
			},
			saleProductRank: [],
			stockPieChart: null,
			compareBarChart: null,
			trendLineChart: null
		}
	},
	mounted() {
		this.initDateRange()
		this.loadWarehouseList()
		this.loadCustomerList()
		this.loadData()
		this.initActiveTab()
		window.addEventListener('resize', this.handleResize)
	},
	beforeUnmount() {
		window.removeEventListener('resize', this.handleResize)
		if (this.stockPieChart) this.stockPieChart.dispose()
		if (this.compareBarChart) this.compareBarChart.dispose()
		if (this.trendLineChart) this.trendLineChart.dispose()
	},
	watch: {
		'$route.path': {
			handler(newPath) {
				this.initActiveTab()
			}
		}
	},
	methods: {
		handleResize() {
			if (this.stockPieChart) this.stockPieChart.resize()
			if (this.compareBarChart) this.compareBarChart.resize()
			if (this.trendLineChart) this.trendLineChart.resize()
		},
		initActiveTab() {
			const path = this.$route.path
			if (path.includes('/wms/report/stock')) {
				this.activeTab = 'stock'
				this.loadStockRecordPage()
			} else if (path.includes('/wms/report/purchase')) {
				this.activeTab = 'purchase'
				this.loadPurchaseDetailPage()
				this.loadPurchaseProductRank()
			} else if (path.includes('/wms/report/sale')) {
				this.activeTab = 'sale'
				this.loadSaleDetailPage()
				this.loadSaleProductRank()
			} else {
				this.activeTab = 'overview'
			}
		},
		initDateRange() {
			const end = new Date()
			const start = new Date()
			start.setMonth(start.getMonth() - 1)
			this.dateRange = [start, end]
		},
		async loadWarehouseList() {
			const res = await this.$API.wms.warehouse.list.get()
			this.warehouseList = res.data || []
		},
		async loadCustomerList() {
			const res = await this.$API.wms.customer.list.get()
			this.customerList = res.data || []
		},
		async loadData() {
			await this.loadStockOverview()
			await this.loadStockByWarehouse()
			await this.loadLowStock()
			await this.loadPurchaseSummary()
			await this.loadSaleSummary()
			await this.loadInboundSummary()
			await this.loadOutboundSummary()
			await this.loadMonthlyTrend()
			this.$nextTick(() => {
				this.initCharts()
			})
		},
		handleTabChange(tab) {
			if (tab === 'stock') {
				this.loadStockRecordPage()
			} else if (tab === 'purchase') {
				this.loadPurchaseDetailPage()
				this.loadPurchaseProductRank()
			} else if (tab === 'sale') {
				this.loadSaleDetailPage()
				this.loadSaleProductRank()
			}
		},
		initCharts() {
			this.initStockPieChart()
			this.initCompareBarChart()
			this.initTrendLineChart()
		},
		initStockPieChart() {
			if (!this.$refs.stockPieChart) return
			this.stockPieChart = echarts.init(this.$refs.stockPieChart)
			const option = {
				tooltip: {
					trigger: 'item',
					formatter: '{a} <br/>{b}: ¥{c} ({d}%)'
				},
				legend: {
					orient: 'vertical',
					left: 'left'
				},
				series: [
					{
						name: '库存金额',
						type: 'pie',
						radius: ['40%', '70%'],
						avoidLabelOverlap: false,
						itemStyle: {
							borderRadius: 10,
							borderColor: '#fff',
							borderWidth: 2
						},
						label: {
							show: true,
							formatter: '{b}: {d}%'
						},
						emphasis: {
							label: {
								show: true,
								fontSize: 14,
								fontWeight: 'bold'
							}
						},
						data: this.stockByWarehouse.map(item => ({
							value: item.totalAmount || 0,
							name: item.warehouseName
						}))
					}
				]
			}
			this.stockPieChart.setOption(option)
		},
		initCompareBarChart() {
			if (!this.$refs.compareBarChart) return
			this.compareBarChart = echarts.init(this.$refs.compareBarChart)
			const option = {
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					data: ['采购', '销售']
				},
				grid: {
					left: '3%',
					right: '4%',
					bottom: '3%',
					containLabel: true
				},
				xAxis: {
					type: 'category',
					data: ['单据数量', '商品数量', '金额']
				},
				yAxis: {
					type: 'value'
				},
				series: [
					{
						name: '采购',
						type: 'bar',
						data: [
							this.purchaseSummary.totalOrders || 0,
							this.purchaseSummary.totalQuantity || 0,
							this.purchaseSummary.totalAmount || 0
						],
						itemStyle: { color: '#409EFF' }
					},
					{
						name: '销售',
						type: 'bar',
						data: [
							this.saleSummary.totalOrders || 0,
							this.saleSummary.totalQuantity || 0,
							this.saleSummary.totalAmount || 0
						],
						itemStyle: { color: '#67C23A' }
					}
				]
			}
			this.compareBarChart.setOption(option)
		},
		initTrendLineChart() {
			if (!this.$refs.trendLineChart) return
			this.trendLineChart = echarts.init(this.$refs.trendLineChart)
			const months = this.monthlyTrend.map(item => item.month)
			const option = {
				tooltip: {
					trigger: 'axis'
				},
				legend: {
					data: ['采购金额', '销售金额', '入库金额', '出库金额']
				},
				grid: {
					left: '3%',
					right: '4%',
					bottom: '3%',
					containLabel: true
				},
				xAxis: {
					type: 'category',
					boundaryGap: false,
					data: months
				},
				yAxis: {
					type: 'value'
				},
				series: [
					{
						name: '采购金额',
						type: 'line',
						data: this.monthlyTrend.map(item => item.purchaseAmount || 0),
						itemStyle: { color: '#409EFF' }
					},
					{
						name: '销售金额',
						type: 'line',
						data: this.monthlyTrend.map(item => item.saleAmount || 0),
						itemStyle: { color: '#67C23A' }
					},
					{
						name: '入库金额',
						type: 'line',
						data: this.monthlyTrend.map(item => item.inboundAmount || 0),
						itemStyle: { color: '#E6A23C' }
					},
					{
						name: '出库金额',
						type: 'line',
						data: this.monthlyTrend.map(item => item.outboundAmount || 0),
						itemStyle: { color: '#F56C6C' }
					}
				]
			}
			this.trendLineChart.setOption(option)
		},
		async loadStockOverview() {
			const res = await this.$API.wms.report.stockOverview.get()
			this.stockOverview = res.data || {}
		},
		async loadStockByWarehouse() {
			const res = await this.$API.wms.report.stockByWarehouse.get()
			this.stockByWarehouse = res.data || []
		},
		async loadLowStock() {
			const res = await this.$API.wms.report.lowStock.get()
			this.lowStockList = res.data || []
		},
		async loadPurchaseSummary() {
			const params = this.getDateParams()
			const res = await this.$API.wms.report.purchaseSummary.get(params)
			this.purchaseSummary = res.data || {}
		},
		async loadSaleSummary() {
			const params = this.getDateParams()
			const res = await this.$API.wms.report.saleSummary.get(params)
			this.saleSummary = res.data || {}
		},
		async loadInboundSummary() {
			const params = this.getDateParams()
			const res = await this.$API.wms.report.inboundSummary.get(params)
			this.inboundSummary = res.data || {}
		},
		async loadOutboundSummary() {
			const params = this.getDateParams()
			const res = await this.$API.wms.report.outboundSummary.get(params)
			this.outboundSummary = res.data || {}
		},
		async loadMonthlyTrend() {
			const res = await this.$API.wms.report.monthlyTrend.get({ months: 6 })
			this.monthlyTrend = res.data || []
		},
		async loadStockRecordPage() {
			this.stockRecordLoading = true
			try {
				const params = {
					pageNumber: this.stockRecordPage.pageNumber,
					pageSize: this.stockRecordPage.pageSize,
					...this.getDateParams(),
					...this.stockRecordFilter
				}
				const res = await this.$API.wms.report.stockRecordPage.get(params)
				this.stockRecordList = res.data?.records || []
				this.stockRecordPage.totalRow = res.data?.totalRow || 0
			} finally {
				this.stockRecordLoading = false
			}
		},
		async loadPurchaseDetailPage() {
			this.purchaseDetailLoading = true
			try {
				const params = {
					pageNumber: this.purchaseDetailPage.pageNumber,
					pageSize: this.purchaseDetailPage.pageSize,
					...this.getDateParams(),
					...this.purchaseDetailFilter
				}
				const res = await this.$API.wms.report.purchaseDetailPage.get(params)
				this.purchaseDetailList = res.data?.records || []
				this.purchaseDetailPage.totalRow = res.data?.totalRow || 0
			} finally {
				this.purchaseDetailLoading = false
			}
		},
		async loadPurchaseProductRank() {
			const params = this.getDateParams()
			params.limit = 10
			const res = await this.$API.wms.report.purchaseProductRank.get(params)
			this.purchaseProductRank = res.data || []
		},
		async loadSaleDetailPage() {
			this.saleDetailLoading = true
			try {
				const params = {
					pageNumber: this.saleDetailPage.pageNumber,
					pageSize: this.saleDetailPage.pageSize,
					...this.getDateParams(),
					...this.saleDetailFilter
				}
				const res = await this.$API.wms.report.saleDetailPage.get(params)
				this.saleDetailList = res.data?.records || []
				this.saleDetailPage.totalRow = res.data?.totalRow || 0
			} finally {
				this.saleDetailLoading = false
			}
		},
		async loadSaleProductRank() {
			const params = this.getDateParams()
			params.limit = 10
			const res = await this.$API.wms.report.saleProductRank.get(params)
			this.saleProductRank = res.data || []
		},
		getDateParams() {
			if (this.dateRange && this.dateRange.length === 2) {
				const startDate = this.dateRange[0]
				const endDate = this.dateRange[1]
				return {
					startDate: startDate instanceof Date ? startDate.toISOString().split('T')[0] : startDate,
					endDate: endDate instanceof Date ? endDate.toISOString().split('T')[0] : endDate
				}
			}
			return {}
		},
		getOrderTypeText(orderType) {
			const typeMap = {
				'purchase': '采购入库',
				'sale': '销售出库',
				'other_inbound': '其他入库',
				'other_outbound': '其他出库',
				'transfer_in': '调拨入库',
				'transfer_out': '调拨出库',
				'adjust': '库存调整',
				'盘点调整': '盘点调整'
			}
			return typeMap[orderType] || orderType
		}
	}
}
</script>

<style scoped>
.el-card {
	margin-bottom: 0;
}
</style>
