import http from "@/utils/request";

export default {
    page: {
        url: "/cms/page/page",
        name: "单页面分页列表",
        get: async function (params) {
            return await http.get(this.url, params);
        }
    },
    detail: {
        url: "/cms/page/detail",
        name: "单页面详情",
        get: async function (id) {
            return await http.get(this.url + "/" + id);
        }
    },
    save: {
        url: "/cms/page/save",
        name: "保存单页面",
        post: async function (data) {
            return await http.post(this.url, data);
        }
    },
    del: {
        url: "/cms/page/delete",
        name: "删除单页面",
        post: async function (id) {
            return await http.post(this.url + "/" + id);
        }
    }
};
