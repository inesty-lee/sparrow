import http from "@/utils/request"

export default {
	feedback: {
		post: (data) => http.post('/sys/feedback', data),
		page: (params) => http.get('/sys/feedback/page', { params })
	}
}
