import http from "@/utils/request"

export default {
    // 分页查询日志（合并操作日志和登录日志）
    page: {
        url: '/log/page',
        name: "日志列表",
        get: async function(params) {
            return await http.get(this.url, params);
        }
    },

    // 查询日志详情
    detail: {
        url: '/log',
        name: "日志详情",
        get: async function(id) {
            return await http.get(`${this.url}/${id}`);
        }
    },

    // 批量删除日志
    deleteBatch: {
        url: '/log/batch',
        name: "批量删除日志",
        delete: async function(ids) {
            return await http.delete(this.url, ids);
        }
    },

    // 清空日志
    clear: {
        url: '/log/clear',
        name: "清空日志",
        delete: async function(params) {
            const { days = 30, logType } = params || {};
            let url = `${this.url}?days=${days}`;
            if (logType) {
                url += `&logType=${logType}`;
            }
            return await http.delete(url);
        }
    }
}
