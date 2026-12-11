import config from "@/config"
import http from "@/utils/request"

export default {
	home:{
	  url: `${config.API_URL}`,
	  name: "首页",
	  get: async function(){
		  return await http.get(this.url);
	  }
	},
	upload: {
		url: `/sysFile/upload`,
		name: "文件上传",
		post: async function(data){
			return await http.post(this.url, data,{
				headers: {
					//'response-status': 401
				}
			});
		}
	},
	uploadFile: {
		url: `/sysFile/upload`,
		name: "附件上传",
		post: async function(data, config={}){
			return await http.post(this.url, data, config);
		}
	},
	downloadFile: {
		url: `/sysFile/download`,
		name: "下载",
		get: async function(params){
			return await http.get(this.url, params);
		}
	},
	exportFile: {
		url: `${config.API_URL}/fileExport`,
		name: "导出附件",
		get: async function(data, config={}){
			return await http.get(this.url, data, config);
		}
	},
	importFile: {
		url: `${config.API_URL}/a/fileImport`,
		name: "导入附件",
		post: async function(data, config={}){
			return await http.post(this.url, data, config);
		}
	},
	file: {
		menu: {
			url: `${config.API_URL}/file/menu`,
			name: "获取文件分类",
			get: async function(){
				return await http.get(this.url);
			}
		},
		list: {
			url: `${config.API_URL}/file/list`,
			name: "获取文件列表",
			get: async function(params){
				return await http.get(this.url, params);
			}
		}
	},
	email:{
		send: {
			url: `${config.API_URL}/api/email/send`,
			name: "发送邮件",
			post: async function(data){
				return await http.post(this.url,data);
			}
		},
	},
	table: {
		delete: {
			url: `${config.API_URL}/system/table`,
			name: "删除数据",
			delete: async function(data){
				return await http.delete(this.url,data);
			}
		},
		batch: {
			url: `${config.API_URL}/system/table/batch`,
			name: "批量处理",
			save: async function(data, config={}){
				return await http.post(this.url, data, config);
			}
		},
		sort:{
			url: `${config.API_URL}/system/table/sort`,
			name: "数据排序",
			get: async function(params){
				return await http.get(this.url,params);
			}
		},
		state: {
			url: `${config.API_URL}/system/table/state`,
			name: "状态更改",
			get: async function(params){
				return await http.get(this.url, params);
			}
		}
	},

	captchaImage: {
		url: `/captchaImage`,
		name: "图片验证码",
		get: async function(){
			return await http.get(this.url);
		}
	},
	sendMobileCode: {
		url: `/common/sendMobileValidateCode`,
		name: "发送短信验证码",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	sendEmailCode: {
		url: `/common/sendEmailValidateCode`,
		name: "发送短信验证码",
		post: async function(data){
			return await http.post(this.url, data);
		}
	},
	account: {
		modifyPassword: {
			url: `/account/modifyPassword`,
			name: "更新密码",
			post: async function(data){
				return await http.post(this.url, data);
			}
		},
		phoneVerify: {
			url: '/account/phoneVerify',
			name: "手机号码验证",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		emailVerify: {
			url: '/account/emailVerify',
			name: "邮箱验证",
			post: async function (data) {
				return await http.post(this.url, data);
			}
		},
		info: {
			url: '/account/info',
			name: "账号基本信息",
			get: async function () {
				return await http.get(this.url);
			}
		},
		updateAvatar: {
			url: '/account/updateAvatar',
			name: "账号基本信息",
			get: async function (params) {
				return await http.get(this.url, params);
			}
		},
	}
}
