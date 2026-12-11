import http from "@/utils/request"

export default {
	usersByDept: {
		url: `/user-dept-role/users-by-dept`,
		name: "获取部门下的用户列表及其角色配置",
		get: async function (deptId) {
			return await http.get(this.url + '/' + deptId);
		}
	},

	userRoles: {
		url: `/user-dept-role/user-roles`,
		name: "获取用户在指定部门下的角色ID列表",
		get: async function (userId, deptId) {
			return await http.get(this.url + '/' + userId + '/' + deptId);
		}
	},

	save: {
		url: `/user-dept-role/save`,
		name: "保存用户部门角色配置",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},

	batchSave: {
		url: `/user-dept-role/batch-save`,
		name: "批量保存用户部门角色配置",
		post: async function (data) {
			return await http.post(this.url, data);
		}
	},

	delete: {
		url: `/user-dept-role/user`,
		name: "删除用户在指定部门下的所有角色配置",
		delete: async function (userId, deptId) {
			return await http.delete(this.url + '/' + userId + '/dept/' + deptId);
		}
	},
	batchGetUserDeptRoles: {
		url: `/user-dept-role/batch-get`,
		name: "批量获取用户在部门下的角色配置",
		post: async function (userIds, deptId) {
			return await http.post(this.url + '?deptId=' + deptId, userIds);
		}
	}
}
