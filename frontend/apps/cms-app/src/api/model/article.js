import http from "@/utils/request"

export default {
	page: {
		url: '/api/cms/article/page',
		name: "文章分页列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	detail: {
		url: '/api/cms/article/detail',
		name: "文章详情",
		get: async function(id) {
			return await http.get(this.url + '/' + id);
		}
	},
	recommend: {
		url: '/api/cms/article/recommend',
		name: "推荐文章",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	top: {
		url: '/api/cms/article/top',
		name: "置顶文章",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	home: {
		url: '/api/cms/article/home',
		name: "首页数据",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	like: {
		url: '/api/cms/article/like',
		name: "点赞文章",
		post: async function(id) {
			return await http.post(this.url + '/' + id);
		}
	},
	favoriteToggle: {
		url: '/api/cms/favorite/toggle',
		name: "切换收藏",
		post: async function(articleId) {
			return await http.post(this.url + '/' + articleId);
		}
	},
	favoriteCheck: {
		url: '/api/cms/favorite/check',
		name: "检查收藏状态",
		get: async function(articleId) {
			return await http.get(this.url + '/' + articleId);
		}
	},
	favoritePage: {
		url: '/api/cms/favorite/page',
		name: "收藏列表",
		get: async function(params) {
			return await http.get(this.url, params);
		}
	},
	favoriteCount: {
		url: '/api/cms/favorite/count',
		name: "收藏数",
		get: async function() {
			return await http.get(this.url);
		}
	}
}
