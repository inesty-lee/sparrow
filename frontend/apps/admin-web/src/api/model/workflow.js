import http from "@/utils/request"

export default {
    workflow: {
        // 流程模板
        template: {
            list: { url: '/wf/template/list', get: async function(params) { return await http.get(this.url, params); } },
            page: { url: '/wf/template/page', get: async function(params) { return await http.get(this.url, params); } },
            detail: { url: '/wf/template/', get: async function(id) { return await http.get(this.url + id); } },
            save: { url: '/wf/template/save', post: async function(data) { return await http.post(this.url, data); } },
            delete: { url: '/wf/template/', delete: async function(id) { return await http.delete(this.url + id); } },
            updateState: { url: '/wf/template/state/', post: async function(id, state) { return await http.post(this.url + id, null, { params: { state } }); } },
            resolveApprovers: { url: '/wf/template/resolveApprovers/', post: async function(templateId, applicantId) { return await http.post(this.url + templateId, null, { params: { applicantId } }); } },
        },
        // 流程实例
        instance: {
            start: { url: '/wf/instance/start', post: async function(data) { return await http.post(this.url, data); } },
            approve: { url: '/wf/instance/approve', post: async function(data) { return await http.post(this.url, data); } },
            cancel: { url: '/wf/instance/cancel/', post: async function(id) { return await http.post(this.url + id); } },
            urge: { url: '/wf/instance/urge/', post: async function(id) { return await http.post(this.url + id); } },
            detail: { url: '/wf/instance/', get: async function(id) { return await http.get(this.url + id); } },
            byBiz: { url: '/wf/instance/biz', get: async function(bizType, bizId) { return await http.get(this.url, { params: { bizType, bizId } }); } },
            myApplied: { url: '/wf/instance/my-applied', get: async function(params) { return await http.get(this.url, params); } },
            myPending: { url: '/wf/instance/my-pending', get: async function(params) { return await http.get(this.url, params); } },
            myPendingCount: { url: '/wf/instance/my-pending-count', get: async function() { return await http.get(this.url); } },
            myApproved: { url: '/wf/instance/my-approved', get: async function(params) { return await http.get(this.url, params); } },
            resubmit: { url: '/wf/instance/resubmit', post: async function(data) { return await http.post(this.url, data); } },
            myCc: { url: '/wf/instance/my-cc', get: async function(params) { return await http.get(this.url, params); } },
        },
        // 业务审批字段目录
        bizField: {
            modules: { url: '/wf/biz-field/modules', get: async function() { return await http.get(this.url); } },
            catalog: { url: '/wf/biz-field/catalog', get: async function(params) { return await http.get(this.url, params); } },
            snapshot: { url: '/wf/biz-field/snapshot', get: async function(params) { return await http.get(this.url, params); } }
        }
    }
}
