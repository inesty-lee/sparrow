import http from "@/utils/request"

export default {
	overview: {
		url: `/system/monitor/overview`,
		name: "运行监控总览",
		get: async function() {
			return await http.get(this.url);
		}
	}
}
