import http from "@/utils/request"

export default {
	list: {
		url: '/api/cms/category/list',
		name: "分类列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	comment: {
		page: {
			url: '/api/cms/comment/page',
			name: "评论列表",
			get: async function(params) {
				return await http.get(this.url, params);
			}
		},
		save: {
			url: '/api/cms/comment/save',
			name: "发表评论",
			post: async function(data) {
				return await http.post(this.url, data);
			}
		},
		count: {
			url: '/api/cms/comment/count',
			name: "评论数量",
			get: async function(articleId) {
				return await http.get(this.url + '/' + articleId);
			}
		}
	},
	page: {
		url: '/api/cms/page',
		name: "单页面",
		get: async function(slug) {
			return await http.get(this.url + '/' + slug);
		}
	},
	banner: {
		url: '/api/cms/banner/list',
		name: "轮播图",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	friendlink: {
		url: '/api/cms/friendlink/list',
		name: "友情链接",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	}
}
