import http from "@/utils/request"

export default {
	page: {
		url: `/user/page`,
		name: "用户分页列表",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: `/user/detail`,
		name: "获取用户详情",
		get: async function(id){
			return await http.get(`${this.url}/${id}`);
		}
	},
	save: {
		url: `/user/save`,
		name: "添加用户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/user/update`,
		name: "更新用户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/user/delete/`,
		name: "删除用户",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	resetPassword: {
		url: `/user/password/reset`,
		name: "重置密码",
		post: async function(params){
			return await http.post(this.url, null, { params });
		}
	},
	changePassword: {
		url: `/user/password/update`,
		name: "修改密码",
		post: async function(params){
			return await http.post(this.url, null, { params });
		}
	},
	changeState: {
		url: `/user/state/update`,
		name: "启用/禁用用户",
		post: async function(params){
			return await http.post(this.url, null, { params });
		}
	},
	checkUsername: {
		url: `/user/username/check`,
		name: "检查用户名",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	checkPhone: {
		url: `/user/phone/check`,
		name: "检查手机号",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	checkEmail: {
		url: `/user/email/check`,
		name: "检查邮箱",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	export: {
		url: `/user/export`,
		name: "导出用户",
		post: async function(data){
			return await http.post(this.url, data || {});
		}
	},
	import: {
		url: `/user/import`,
		name: "批量导入用户",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	importTemplate: {
		url: `/user/import-template`,
		name: "下载用户导入模板",
		get: async function(){
			return await http.download(this.url);
		}
	}
}
