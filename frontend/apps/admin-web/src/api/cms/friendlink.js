import http from "@/utils/request";

export default {
    page: {
        url: "/cms/friendlink/page",
        name: "友情链接分页列表",
        get: async function (params) {
            return await http.get(this.url, params);
        }
    },
    save: {
        url: "/cms/friendlink/save",
        name: "保存友情链接",
        post: async function (data) {
            return await http.post(this.url, data);
        }
    },
    del: {
        url: "/cms/friendlink/delete",
        name: "删除友情链接",
        post: async function (id) {
            return await http.post(this.url + "/" + id);
        }
    }
};
