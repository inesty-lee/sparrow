import http from "@/utils/request"

export default {
	page: {
		url: `/post/page`,
		name: "岗位分页列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/post/list`,
		name: "岗位列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
	save: {
		url: `/post/save`,
		name: "新增岗位",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/post/update`,
		name: "更新岗位",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/post/delete`,
		name: "删除岗位",
		post: async function (data) {
			return await http.post(this.url, null, {params: data});
		}
	}
}
