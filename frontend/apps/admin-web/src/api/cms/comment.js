import http from "@/utils/request";

export default {
    page: {
        url: "/cms/comment/page",
        name: "评论分页列表",
        get: async function (params) {
            return await http.get(this.url, params);
        }
    },
    save: {
        url: "/cms/comment/save",
        name: "发表评论",
        post: async function (data) {
            return await http.post(this.url, data);
        }
    },
    del: {
        url: "/cms/comment/delete",
        name: "删除评论",
        post: async function (id) {
            return await http.post(this.url + "/" + id);
        }
    },
    approve: {
        url: "/cms/comment/approve",
        name: "审核通过",
        post: async function (id) {
            return await http.post(this.url + "/" + id);
        }
    },
    reject: {
        url: "/cms/comment/reject",
        name: "审核拒绝",
        post: async function (id) {
            return await http.post(this.url + "/" + id);
        }
    }
};
