import http from "@/utils/request"

export default {
	stockOverview: {
		url: `/wms/report/stock/overview`,
		name: "库存概览",
		get: async function(){
			return await http.get(this.url);
		}
	},
	stockByWarehouse: {
		url: `/wms/report/stock/by-warehouse`,
		name: "按仓库统计库存",
		get: async function(){
			return await http.get(this.url);
		}
	},
	lowStock: {
		url: `/wms/report/stock/low-stock`,
		name: "低库存预警商品",
		get: async function(){
			return await http.get(this.url);
		}
	},
	stockRecordPage: {
		url: `/wms/report/stock/record/page`,
		name: "库存记录分页",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	inboundSummary: {
		url: `/wms/report/inbound/summary`,
		name: "入库统计",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	outboundSummary: {
		url: `/wms/report/outbound/summary`,
		name: "出库统计",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	purchaseSummary: {
		url: `/wms/report/purchase/summary`,
		name: "采购统计",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	purchaseDetailPage: {
		url: `/wms/report/purchase/detail/page`,
		name: "采购明细分页",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	purchaseProductRank: {
		url: `/wms/report/purchase/product-rank`,
		name: "采购商品排名",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	saleSummary: {
		url: `/wms/report/sale/summary`,
		name: "销售统计",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	saleDetailPage: {
		url: `/wms/report/sale/detail/page`,
		name: "销售明细分页",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	saleProductRank: {
		url: `/wms/report/sale/product-rank`,
		name: "销售商品排名",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	monthlyTrend: {
		url: `/wms/report/trend/monthly`,
		name: "月度趋势",
		get: async function(params){
			return await http.get(this.url, params);
		}
	}
}
