import http from "@/utils/request"

export default {
	// 获取当前用户所属部门列表
	list: {
		url: `/user/dept/list`,
		name: "获取当前用户部门列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},

	// 切换当前用户部门
	switch: {
		url: `/user/dept/switch`,
		name: "切换当前用户部门",
		post: async function (deptId) {
			return await http.post(this.url, null, {params: {deptId}});
		}
	},
}
