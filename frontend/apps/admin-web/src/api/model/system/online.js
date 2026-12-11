import http from "@/utils/request"

export default {
	page: { url: `/system/online/page`, get: async function(params) { return await http.get(this.url, params); } },
	kick: { url: `/system/online/kick/`, post: async function(loginId, realm) { return await http.post(this.url + loginId, null, { params: { realm } }); } }
}
