import http from "@/utils/request"

export default {
	page: {
		url: `/tenant/page`,
		name: "租户分页列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/tenant/save`,
		name: "新增租户",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/tenant/update`,
		name: "更新租户",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/tenant/delete`,
		name: "删除租户",
		post: async function (data) {
			return await http.post(this.url, null, {params: data});
		}
	}
}
