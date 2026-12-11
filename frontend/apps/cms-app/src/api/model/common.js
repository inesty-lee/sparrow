import http from "@/utils/request"

export default {
	upload: {
		url: `/sysFile/upload`,
		name: "文件上传",
		upload: async function(data, config = {}) {
			return await http.upload(this.url, data, config);
		}
	},
	uploadFile: {
		url: `/sysFile/upload`,
		name: "附件上传",
		upload: async function(data, config = {}) {
			return await http.upload(this.url, data, config);
		}
	},
	downloadFile: {
		url: `/sysFile/download`,
		name: "下载",
		download: async function(params) {
			return await http.download(this.url, params);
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
}
