import http from "@/utils/request"

export default {
	// 分页查询文章列表
	page: {
		url: `/cms/article/page`,
		name: "分页查询文章列表",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	// 获取文章详情
	detail: {
		url: `/cms/article/detail/`,
		name: "获取文章详情",
		get: async function(id){
			return await http.get(this.url + id);
		}
	},
	// 新增文章
	save: {
		url: `/cms/article/save`,
		name: "新增文章",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	// 修改文章
	update: {
		url: `/cms/article/update`,
		name: "修改文章",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	// 删除文章
	delete: {
		url: `/cms/article/delete/`,
		name: "删除文章",
		post: async function(id){
			return await http.post(this.url + id);
		}
	},
	// 发布/下架文章
	updateStatus: {
		url: `/cms/article/status/update`,
		name: "发布/下架文章",
		post: async function(data){
			return await http.post(this.url, null, { params: data });
		}
	},
	// 设置置顶状态
	updateTop: {
		url: `/cms/article/top/update`,
		name: "设置置顶状态",
		post: async function(data){
			return await http.post(this.url, null, { params: data });
		}
	},
	// 设置推荐状态
	updateRecommend: {
		url: `/cms/article/recommend/update`,
		name: "设置推荐状态",
		post: async function(data){
			return await http.post(this.url, null, { params: data });
		}
	},
	// 发起审批
	submitApproval: {
		url: `/cms/article/submit-approval`,
		name: "发起文章发布审批",
		post: async function(data){
			return await http.post(this.url, data);
		}
	}
}