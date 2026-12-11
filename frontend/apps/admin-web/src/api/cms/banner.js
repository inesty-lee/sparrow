import http from "@/utils/request";

export default {
    page: {
        url: "/cms/banner/page",
        name: "Banner分页列表",
        get: async function (params) {
            return await http.get(this.url, params);
        }
    },
    save: {
        url: "/cms/banner/save",
        name: "保存Banner",
        post: async function (data) {
            return await http.post(this.url, data);
        }
    },
    del: {
        url: "/cms/banner/delete",
        name: "删除Banner",
        post: async function (id) {
            return await http.post(this.url + "/" + id);
        }
    }
};
