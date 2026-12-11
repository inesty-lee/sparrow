import {getToken, removeToken} from '@/utils/auth'

// request 拦截器
const requestInterceptors = (vm) => {
    uni.$uv.http.interceptors.request.use((config) => {
        const token = getToken();
        if (token) {
            config.header['Authorization'] = 'Bearer ' + token
        }
        return config
    }, (config) => {
        Promise.reject(config)
    })
}

// response 拦截器
const responseInterceptors = (vm) => {
    uni.$uv.http.interceptors.response.use((response) => {
        return response;
    }, (response) => {
        let MessageBox_401_show = false
        const status = response.statusCode;
        if (status == 404) {
            uni.showToast({
                icon: 'none',
                title: 'Status:404，正在请求不存在的服务器记录！'
            });
        } else if (status == 403) {
            uni.showToast({
                icon: 'none',
                title: 'Status:403，权限不足！'
            });
        } else if (status == 500) {
            uni.showToast({
                icon: 'none',
                title: 'Status:500，服务器发生错误！'
            });
        } else if (status == 503) {
            uni.showToast({
                icon: 'none',
                title: '当前服务不可用,请稍后再试！'
            });
        } else if (status == 429) {
            uni.showToast({
                icon: 'none',
                title: '访问过于频繁,请稍后重试！'
            });
        } else if (status == 401) {
            if (!MessageBox_401_show) {
                MessageBox_401_show = true;
                uni.showModal({
                    title: '无权限访问',
                    content: '当前用户已被登出或无权限访问当前资源，请尝试重新登录后再操作。',
                    confirmText: '重新登录',
                    showCancel: true,
                    success: function(res) {
                        if (res.confirm) {
                            MessageBox_401_show = false;
                            removeToken();
                            uni.$uv.route({
                                url: '/pages/account/login/index'
                            });
                         } else if (res.cancel) {
                            MessageBox_401_show = false;
                        }
                    }
                });
            }
        } else {
            uni.showToast({
                icon: 'none',
                title: 'Status:' + status + '，未知错误！'
            });
        }
        return Promise.reject(response)
    })
}

const http = {
    // 初始化请求配置
    init: function() {
        uni.$uv.http.setConfig((defaultConfig) => {
            defaultConfig.baseURL = import.meta.env.VITE_PROXY === 'true' ? '/api' : import.meta.env.VITE_APP_API_BASEURL;
            defaultConfig.timeout = 60000;
            return defaultConfig
        })
        requestInterceptors();
        responseInterceptors();
    },

    /** get 请求
     * @param  {string} url 接口地址
     * @param  {object} params 请求参数
     * @param  {object} config 参数
     */
    get: function(url, params = {}, config = {}) {
        return new Promise((resolve, reject) => {
            uni.$uv.http.get(url, {
                params: params,
                ...config
            }).then((response) => {
				console.log(response)
                resolve(response.data);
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
            uni.$uv.http.post(url, data, {
                ...config
            }).then((response) => {
                resolve(response.data);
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
            uni.$uv.http.put(url, data, {
                ...config
            }).then((response) => {
                resolve(response.data);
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
            uni.$uv.http.delete(url, data, {
                ...config
            }).then((response) => {
                resolve(response.data);
            }).catch((error) => {
                reject(error);
            })
        })
    },

    /** download 请求
     * @param  {string} url 接口地址
     * @param  {object} params 请求参数
     * @param  {object} config 参数
     */
    download: function(url, params = {}, config = {}) {
        return new Promise((resolve, reject) => {
            uni.$uv.http.download(url, {
                params: params,
                ...config
            }).then((response) => {
                resolve(response.data);
            }).catch((error) => {
                reject(error);
            })
        })
    },
	
	downloadBlob: function(url, params = {}, config = {}) {
	    return new Promise((resolve, reject) => {
	        uni.$uv.http.download(url, {
	            params: params,
				responseType: 'blob',
	            ...config
	        }).then((response) => {
	            resolve(response);
	        }).catch((error) => {
	            reject(error);
	        })
	    })
	},

    /** upload 请求
     * @param  {string} url 接口地址
     * @param  {object} params 请求参数
     * @param  {object} config 参数
     */
    upload: function(url, params = {}, config = {}) {
        return new Promise((resolve, reject) => {
            uni.$uv.http.upload(url, {
                params: params,
                ...config
            }).then((response) => {
                resolve(response.data);
            }).catch((error) => {
                reject(error);
            })
        })
    }
}

export default http;