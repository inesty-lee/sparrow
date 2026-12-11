import http from "@/utils/request"

export default {
    info: {
        url: `/account/info`,
        name: "当前账号信息",
        get: async function(params) {
            return await http.get(this.url, params);
        }
    },
    updateAvatar: {
        url: `/account/updateAvatar`,
        name: "账号信息-更换头像",
        get: async function(params) {
            return await http.get(this.url, params);
        }
    },
    modifyPassword: {
        url: `/account/modifyPassword`,
        name: "修改当前账号密码",
        post: async function(data) {
            return await http.post(this.url, data);
        }
    },
    emailVerify: {
        url: `/account/emailVerify`,
        name: "当前账号-验证邮箱",
        post: async function(data) {
            return await http.post(this.url, data);
        }
    },
    phoneVerify: {
        url: `/account/phoneVerify`,
        name: "当前账号-验证手机号",
        post: async function(data) {
            return await http.post(this.url, data);
        }
    },
    bindWx: {
        url: `/account/bind-wx`,
        name: "当前账号-绑定微信",
        post: async function(data) {
            return await http.post(this.url, data);
        }
    },
    unbindWx: {
        url: `/account/unbind-wx`,
        name: "当前账号-取消绑定微信",
        post: async function(data) {
            return await http.post(this.url, data);
        }
    }




}
