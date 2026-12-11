import http from "@/utils/request"

export default {
	product: {
		list: {
			url: '/wms/product/list',
			name: "商品列表",
			get: async function(params) {
				return await http.get(this.url, params);
			}
		},
		page: {
			url: '/wms/product/page',
			name: "商品分页",
			get: async function(params) {
				return await http.get(this.url, params);
			}
		},
		detail: {
			url: '/wms/product/detail/',
			name: "商品详情",
			get: async function(id) {
				return await http.get(this.url + id);
			}
		}
	},
	stock: {
		list: {
			url: '/mobile/wms/stock/list',
			name: "库存列表",
			get: async function(params) {
				return await http.get(this.url, params);
			}
		},
		page: {
			url: '/mobile/wms/stock/page',
			name: "库存分页",
			get: async function(params) {
				return await http.get(this.url, params);
			}
		},
		detail: {
			url: '/mobile/wms/stock/',
			name: "库存详情",
			get: async function(id) {
				return await http.get(this.url + id);
			}
		},
		record: {
			url: '/mobile/wms/stock/record',
			name: "库存流水",
			get: async function(params) {
				return await http.get(this.url, params);
			}
		}
	},
	barcode: {
		scan: {
			url: '/mobile/wms/barcode/scan',
			name: "条码扫描",
			get: async function(barcode) {
				return await http.get(this.url, { barcode });
			}
		}
	},
	check: {
		list: {
			url: '/mobile/wms/check/list',
			name: "盘点列表",
			get: async function() {
				return await http.get(this.url);
			}
		},
		quick: {
			url: '/mobile/wms/check/quick',
			name: "快速盘点",
			post: async function(data) {
				return await http.post(this.url, data);
			}
		}
	}
}
