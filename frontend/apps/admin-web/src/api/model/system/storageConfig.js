import http from "@/utils/request"

export default {
	list: {
		url: '/sys/storage-config/list',
		name: "获取存储配置列表",
		get: async function () {
			return await http.get(this.url);
		}
	},
	detail: {
		url: '/sys/storage-config',
		name: "获取存储配置详情",
		get: async function (id) {
			return await http.get(`${this.url}/${id}`);
		}
	},
	save: {
		url: '/sys/storage-config',
		name: "新增存储配置",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},
	update: {
		url: '/sys/storage-config',
		name: "修改存储配置",
		put: async function (data) {
			return await http.put(this.url, data);
		}
	},
	delete: {
		url: '/sys/storage-config',
		name: "删除存储配置",
		delete: async function (id) {
			return await http.delete(`${this.url}/${id}`);
		}
	},
	setDefault: {
		url: '/sys/storage-config',
		name: "设为默认",
		put: async function (id) {
			return await http.put(`${this.url}/${id}/default`);
		}
	},
	updateState: {
		url: '/sys/storage-config',
		name: "更新状态",
		put: async function (id, state) {
			return await http.put(`${this.url}/${id}/state`, null, {params: {state}});
		}
	},
	testConnection: {
		url: '/sys/storage-config',
		name: "测试连接",
		post: async function (id) {
			return await http.post(`${this.url}/${id}/test`);
		}
	}
}
