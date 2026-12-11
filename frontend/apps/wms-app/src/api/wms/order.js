import http from "@/utils/request"

export default {
	list: {
		url: '/wms/order/list',
		name: "订单列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	page: {
		url: '/wms/order/page',
		name: "订单分页",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: '/wms/order/',
		name: "订单详情",
		get: async function(id) {
			return await http.get(this.url + id);
		}
	},
	confirm: {
		url: '/wms/order/confirm/',
		name: "确认订单",
		post: async function(id) {
			return await http.post(this.url + id);
		}
	},
	complete: {
		url: '/wms/order/complete/',
		name: "完成订单",
		post: async function(id) {
			return await http.post(this.url + id);
		}
	},
	cancel: {
		url: '/wms/order/cancel/',
		name: "取消订单",
		post: async function(id) {
			return await http.post(this.url + id);
		}
	},
	stats: {
		url: '/wms/order/stats',
		name: "订单统计",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	}
}
