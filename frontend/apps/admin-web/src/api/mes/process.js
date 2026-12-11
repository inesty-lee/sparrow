import http from "@/utils/request"

export default {
	page: {
		url: `/mes/process/page`,
		name: "工序分页查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	list: {
		url: `/mes/process/list`,
		name: "工序列表查询",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/mes/process/detail/`,
		name: "工序详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	save: {
		url: `/mes/process/save`,
		name: "新增工序",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/mes/process/update`,
		name: "修改工序",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/mes/process/delete/`,
		name: "删除工序",
		post: async function(id){
			return await http.post(this.url + id);
		}
	}
}
