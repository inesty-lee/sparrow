import http from "@/utils/request";

export default {
	page: {
		url: `/role/page`,
		name: "角色分页",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},

	list: {
		url: `/role/list`,
		name: "角色列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},

	add: {
		url: `/role/add`,
		name: '添加角色',
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: `/role/update`,
		name: '编辑角色',
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	delete: {
		url: `/role/delete/`,
		name: '删除角色',
		post: async function (id) {
			return await http.post(this.url + id);
		}
	},
	// 数据权限接口
	getMenuIds: {
		url: `/role/data-perm/menu/`,
		name: "查询角色菜单权限",
		get: async function (roleId) {
			return await http.get(this.url + roleId);
		}
	},
	grantMenu: {
		url: `/role/data-perm/menu`,
		name: "授予角色菜单权限",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	// 数据权限接口
	getAreaIds: {
		url: `/role/data-perm/area/`,
		name: "查询角色区域权限",
		get: async function (roleId) {
			return await http.get(this.url + roleId);
		}
	},
	grantArea: {
		url: `/role/data-perm/area`,
		name: "授予角色区域权限",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	getDeptIds: {
		url: `/role/data-perm/dept/`,
		name: "查询角色部门权限",
		get: async function (roleId) {
			return await http.get(this.url + roleId);
		}
	},
	grantDept: {
		url: `/role/data-perm/dept`,
		name: "授予角色部门权限",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	getPostIds: {
		url: `/role/data-perm/post/`,
		name: "查询角色岗位权限",
		get: async function (roleId) {
			return await http.get(this.url + roleId);
		}
	},
	grantPost: {
		url: `/role/data-perm/post`,
		name: "授予角色岗位权限",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	getDataScope: {
		url: `/role/data-scope/`,
		name: "查询角色数据范围",
		get: async function (roleId) {
			return await http.get(this.url + roleId);
		}
	},
	copy: {
		url: `/role/copy`,
		name: '复制角色',
		post: async function (data = {}) {
			return await http.post(this.url, data);
		}
	},
	getMenuScopes: {
		url: `/role/data-perm/menu-scope/`,
		name: "查询角色-菜单数据范围",
		get: async function (roleId) {
			return await http.get(this.url + roleId);
		}
	},
	grantMenuScopes: {
		url: `/role/data-perm/menu-scope`,
		name: "保存角色-菜单数据范围",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
}
