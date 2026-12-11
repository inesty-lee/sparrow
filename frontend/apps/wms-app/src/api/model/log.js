import http from "@/utils/request";

export default {
	page: {
		url: '/sysLog/page',
		name: "日志列表",
		get: async function (params) {
			return await http.get(this.url, params);
		}
	},
}
