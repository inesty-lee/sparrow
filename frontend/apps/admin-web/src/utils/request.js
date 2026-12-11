import axios from 'axios';
import {ElMessageBox, ElNotification} from 'element-plus';
import sysConfig from "@/config";
import globalConfig from "@/config";
import tool from '@/utils/tool';
import router from '@/router';

axios.defaults.baseURL = ''

axios.defaults.timeout = sysConfig.TIMEOUT

// HTTP request 拦截器
axios.interceptors.request.use(
	(config) => {
		let token = tool.token.get();
		if (token) {
			config.headers[sysConfig.TOKEN_NAME] = sysConfig.TOKEN_PREFIX + token
		}
		if (!sysConfig.REQUEST_CACHE && config.method === 'get') {
			config.params = config.params || {};
			let time = new Date().getTime();
			config.params['_'] = modifyTimestamp(time);
			config.params['_sign'] = tool.crypto.MD5(modifyTimestamp(time).toString() + sysConfig.PASSWORD_AES_ENCRYPT_key);
		}
		// FormData 不设置 Content-Type，让浏览器自动处理
		if (!(config.data instanceof FormData)) {
			Object.assign(config.headers, sysConfig.HEADERS)
		}
		return config;
	},
	(error) => {
		return Promise.reject(error);
	}
);

function modifyTimestamp(originalTimestamp) {
	// 将时间戳转换为字符串
	let timestampStr = originalTimestamp.toString();
	// 提取前12位
	let first12Digits = timestampStr.substring(0, 12);
	// 计算前12位数字的和
	let sum = 0;
	for (let digit of first12Digits) {
		sum += parseInt(digit);
	}
	// 取模10
	let lastDigit = sum % 10;
	// 生成新的时间戳
	let modifiedTimestampStr = first12Digits + lastDigit;
	return parseInt(modifiedTimestampStr);
}

//FIX 多个API同时401时疯狂弹窗BUG
let MessageBox_401_show = false

// HTTP response 拦截器
axios.interceptors.response.use(
	(response) => {
		const res = response.data;
		// 如果是 Blob 类型（文件下载），直接返回
		if (response.config.responseType === 'blob') {
			return response;
		}
		// 业务成功，返回完整响应（scTable等组件需要完整结构）
		if (res.code === 200) {
			return res;
		}
		ElNotification.error({
			title: '请求错误',
			message: res.message || "请求错误！"
		});
		return Promise.reject(res);
	},
	(error) => {
		if (error.response) {
			if (error.response.status === 400){
				ElNotification.error({
					title: '请求错误',
					message: error.response.data.message || "Status:400，请求错误！"
				});
			}else if (error.response.status === 404) {
				ElNotification.error({
					title: '请求错误',
					message: "Status:404，正在请求不存在的服务器记录！"
				});
			} else if (error.response.status === 403) {
				ElNotification.error({
					title: '权限不足',
					message: error.response.data.message || "Status:403，权限不足！"
				});
			} else if (error.response.status === 500) {
				ElNotification.error({
					title: '请求错误',
					message: error.response.data.message || "Status:500，服务器发生错误！"
				});
			} else if (error.response.status === 503) {
				ElNotification.error({
					title: '系统繁忙',
					message: "当前服务不可用,请稍后再试！"
				});
			} else if (error.response.status === 429) {
				ElNotification.error({
					title: '系统繁忙',
					message: "访问过于频繁,请稍后重试！"
				});
			} else if (error.response.status === 401) {
				if (!MessageBox_401_show) {
					MessageBox_401_show = true
					ElMessageBox.confirm('当前用户已被登出或无权限访问当前资源，请尝试重新登录后再操作。', '无权限访问', {
						type: 'error',
						closeOnClickModal: false,
						center: true,
						confirmButtonText: '重新登录',
						beforeClose: (action, instance, done) => {
							MessageBox_401_show = false
							done()
						}
					}).then(() => {
						router.replace({
							path: '/login'
						});
					}).catch(() => {})
				}
			} else {
				ElNotification.error({
					title: '请求错误',
					message: error.message || `Status:${error.response.status}，未知错误！`
				});
			}
		} else {
			ElNotification.error({
				title: '请求错误',
				message: "请求服务器无响应！"
			});
		}
		return Promise.reject(error.response);
	}
);

var http = {

	/** get 请求
	 * @param  {string} url 接口地址
	 * @param  {object} params 请求参数
	 * @param  {object} config 参数
	 */
	get: function(url, params = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'get',
				url: `${globalConfig.API_URL}` + url,
				params: params,
				...config
			}).then((data) => {
				resolve(data);  // ✅ 直接返回 data，拦截器已处理
			}).catch((error) => {
				reject(error);
			})
		})
	},
	getAESData: function(url, params = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'get',
				url: `${globalConfig.API_URL}` + url,
				params: params,
				...config
			}).then((response) => {
				if (process.env.NODE_ENV === 'development') {
					resolve(response.data)
				} else {
					let res = response.data
					res.data = JSON.parse(tool.crypto.AES.decrypt(res.data, sysConfig
						.PASSWORD_AES_ENCRYPT_key))
					resolve(res);
				}
			}).catch((error) => {
				reject(error);
			})
		})
	},

	/** post 请求
	 * @param  {string} url 接口地址
	 * @param  {object} data 请求参数
	 * @param  {object} config 参数
	 */
	post: function(url, data = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'post',
				url: `${globalConfig.API_URL}` + url,
				data: data,
				...config
			}).then((data) => {
				resolve(data);  // ✅ 直接返回 data
			}).catch((error) => {
				reject(error);
			})
		})
	},

	/** put 请求
	 * @param  {string} url 接口地址
	 * @param  {object} data 请求参数
	 * @param  {object} config 参数
	 */
	put: function(url, data = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'put',
				url: `${globalConfig.API_URL}` + url,
				data: data,
				...config
			}).then((data) => {
				resolve(data);  // ✅ 直接返回 data
			}).catch((error) => {
				reject(error);
			})
		})
	},

	/** patch 请求
	 * @param  {string} url 接口地址
	 * @param  {object} data 请求参数
	 * @param  {object} config 参数
	 */
	patch: function(url, data = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'patch',
				url: `${globalConfig.API_URL}` + url,
				data: data,
				...config
			}).then((data) => {
				resolve(data);  // ✅ 直接返回 data
			}).catch((error) => {
				reject(error);
			})
		})
	},

	/** delete 请求
	 * @param  {string} url 接口地址
	 * @param  {object} data 请求参数
	 * @param  {object} config 参数
	 */
	delete: function(url, data = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'delete',
				url: `${globalConfig.API_URL}` + url,
				data: data,
				...config
			}).then((data) => {
				resolve(data);  // ✅ 直接返回 data
			}).catch((error) => {
				reject(error);
			})
		})
	},
	download: function(url, params = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'get',
				url: `${globalConfig.API_URL}` + url,
				params: params,
				responseType: 'blob',
				...config
			}).then((response) => {
				resolve(response.data);
			}).catch((error) => {
				reject(error);
			})
		})
	},
	downloadPost: function(url, params = {}, config = {}) {
		return new Promise((resolve, reject) => {
			axios({
				method: 'post',
				url: `${globalConfig.API_URL}` + url,
				data: params,
				responseType: 'blob',
				...config
			}).then((response) => {
				resolve(response.data);
			}).catch((error) => {
				reject(error);
			})
		})
	},
	/** jsonp 请求
	 * @param  {string} url 接口地址
	 * @param  {string} name JSONP回调函数名称
	 */
	jsonp: function(url, name = 'jsonp') {
		return new Promise((resolve) => {
			var script = document.createElement('script')
			var _id = `jsonp${Math.ceil(Math.random() * 1000000)}`
			script.id = _id
			script.type = 'text/javascript'
			script.src = url
			window[name] = (response) => {
				resolve(response)
				document.getElementsByTagName('head')[0].removeChild(script)
				try {
					delete window[name];
				} catch (e) {
					window[name] = undefined;
				}
			}
			document.getElementsByTagName('head')[0].appendChild(script)
		})
	}
}

export default http;
