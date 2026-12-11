import http from "@/utils/request"

export default {
	list: {
		url: '/wms/stock/list',
		name: "库存列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	page: {
		url: '/wms/stock/page',
		name: "库存分页",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: '/wms/stock/',
		name: "库存详情",
		get: async function(id) {
			return await http.get(this.url + id);
		}
	},
	inbound: {
		url: '/wms/stock/inbound',
		name: "入库",
		post: async function(data) {
			return await http.post(this.url, data);
		}
	},
	outbound: {
		url: '/wms/stock/outbound',
		name: "出库",
		post: async function(data) {
			return await http.post(this.url, data);
		}
	},
	record: {
		url: '/wms/stock/record',
		name: "库存流水",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	}
}
