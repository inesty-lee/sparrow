import API from "@/api";
import tool from "@/utils/tool";

//上传配置

export default {
	apiObj: API.system.attachment.upload,			//上传请求API对象（附件管理）
	filename: "file",								//form请求时文件的key
	successCode: 200,								//请求完成代码
	maxSize: 10,									//最大文件大小 默认10MB
	parseData: function (res) {
		return {
			code: res.code,							//分析状态字段结构
			fileName: res.data.fileName,			//分析文件名称
			src: tool.file.viewFile(res.data.id),						//分析图片远程地址结构
			formValue: res.data.id,					//返回附件ID存储到业务表
			original: res.data.fileName,
			msg: res.message						//分析描述字段结构
		}
	},
	apiObjFile: API.system.attachment.upload,		//附件上传请求API对象
	maxSizeFile: 10									//最大文件大小 默认10MB
}
