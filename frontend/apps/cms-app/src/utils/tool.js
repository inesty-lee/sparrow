/*
 * @Description: uniapp工具集
 */

import CryptoJS from 'crypto-js';

const sysConfig = {
    //是否加密localStorage, 为空不加密，可填写AES(模式ECB,移位Pkcs7)加密
    LS_ENCRYPTION: '',

    //localStorageAES加密秘钥，位数建议填写8的倍数
    LS_ENCRYPTION_key: '2XNN4K8LC0ELVWN4',
    PASSWORD_AES_ENCRYPT_key: '>hello,123456!!!',
}

const tool = {}

/* localStorage */
tool.data = {
    set(key, data, datetime = 0) {
        //加密
        if (sysConfig.LS_ENCRYPTION === "AES") {
            data = tool.crypto.AES.encrypt(JSON.stringify(data), sysConfig.LS_ENCRYPTION_key)
        }
        let cacheValue = {
            content: data,
            datetime: parseInt(datetime) === 0 ? 0 : new Date().getTime() + parseInt(datetime) * 1000
        }
        return uni.setStorageSync(key, JSON.stringify(cacheValue))
    },
    get(key) {
        try {
            const value = JSON.parse(uni.getStorageSync(key))
            if (value) {
                let nowTime = new Date().getTime()
                if (nowTime > value.datetime && value.datetime != 0) {
                    uni.removeStorageSync(key)
                    return null;
                }
                //解密
                if (sysConfig.LS_ENCRYPTION === "AES") {
                    value.content = JSON.parse(tool.crypto.AES.decrypt(value.content, sysConfig
                        .LS_ENCRYPTION_key))
                }
                return value.content
            }
            return null
        } catch (err) {
            return null
        }
    },
    remove(key) {
        return uni.removeStorageSync(key)
    },
    clear() {
        return uni.clearStorageSync()
    }
}

/*sessionStorage*/
tool.session = {
    set(table, settings) {
        let _set = JSON.stringify(settings)
        return uni.setStorageSync(table, _set);
    },
    get(table) {
        let data = uni.getStorageSync(table);
        try {
            data = JSON.parse(data)
        } catch (err) {
            return null
        }
        return data;
    },
    remove(table) {
        return uni.removeStorageSync(table);
    },
    clear() {
        return uni.clearStorageSync();
    }
}

/* 复制对象 */
tool.objCopy = function(obj) {
    return JSON.parse(JSON.stringify(obj));
}

/* 日期格式化 */
tool.dateFormat = function(date, fmt = 'yyyy-MM-dd hh:mm:ss') {
    date = new Date(date)
    var o = {
        "M+": date.getMonth() + 1, //月份
        "d+": date.getDate(), //日
        "h+": date.getHours(), //小时
        "m+": date.getMinutes(), //分
        "s+": date.getSeconds(), //秒
        "q+": Math.floor((date.getMonth() + 3) / 3), //季度
        "S": date.getMilliseconds() //毫秒
    };
    if (/(y+)/.test(fmt)) {
        fmt = fmt.replace(RegExp.$1, (date.getFullYear() + "").substr(4 - RegExp.$1.length));
    }
    for (var k in o) {
        if (new RegExp("(" + k + ")").test(fmt)) {
            fmt = fmt.replace(RegExp.$1, (RegExp.$1.length == 1) ? (o[k]) : (("00" + o[k]).substr(("" + o[k])
                .length)));
        }
    }
    return fmt;
}

tool.dateToTime = function(date) {
    return Date.parse(date) / 1000;
}

/* 千分符 */
tool.groupSeparator = function(num) {
    num = num + '';
    if (!num.includes('.')) {
        num += '.'
    }
    return num.replace(/(\d)(?=(\d{3})+\.)/g, function($0, $1) {
        return $1 + ',';
    }).replace(/\.$/, '');
}

/*格式化表单数据*/
tool.formatFormData = function(fields, data, translate = 'n') {
    Object.keys(data).forEach(key => {
        if (translate === 's' && fields.includes(key)) {
            data[key] = data[key].toString()
        }
        if (translate === 'n' && fields.includes(key)) {
            data[key] = parseInt(data[key])
        }
    })
    return data
}

/* 常用加解密 */
tool.crypto = {
    //MD5加密
    MD5(data) {
        return CryptoJS.MD5(data).toString()
    },
    //BASE64加解密
    BASE64: {
        encrypt(data) {
            return CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(data))
        },
        decrypt(cipher) {
            return CryptoJS.enc.Base64.parse(cipher).toString(CryptoJS.enc.Utf8)
        }
    },
    //AES加解密
    AES: {
        encrypt(data, secretKey, config = {}) {
            secretKey = secretKey || sysConfig.PASSWORD_AES_ENCRYPT_key
            if (secretKey.length % 8 != 0) {
                console.warn("[SCUI error]: 秘钥长度需为8的倍数，否则解密将会失败。")
            }
            const result = CryptoJS.AES.encrypt(data, CryptoJS.enc.Utf8.parse(secretKey), {
                iv: CryptoJS.enc.Utf8.parse(config.iv || ""),
                mode: CryptoJS.mode[config.mode || "ECB"],
                padding: CryptoJS.pad[config.padding || "Pkcs7"]
            })
            return result.toString()
        },
        decrypt(cipher, secretKey, config = {}) {
            secretKey = secretKey || sysConfig.PASSWORD_AES_ENCRYPT_key
            const result = CryptoJS.AES.decrypt(cipher, CryptoJS.enc.Utf8.parse(secretKey), {
                iv: CryptoJS.enc.Utf8.parse(config.iv || ""),
                mode: CryptoJS.mode[config.mode || "ECB"],
                padding: CryptoJS.pad[config.padding || "Pkcs7"]
            })
            return CryptoJS.enc.Utf8.stringify(result);
        }
    }
}

/* 判断是否在微信浏览器中 */
tool.isWechat = function() {
    let wechatFlag = false;
    let ua = window.navigator.userAgent.toLowerCase();
    if (ua.match(/micromessenger/i) == "micromessenger") {
        wechatFlag = true;
    }
    return wechatFlag
}

/* 获取浏览器地址参数 */
tool.getQueryObject = function(url) {
    let newUrl = url ? url : window.location.href;
    let search = newUrl.substring(newUrl.lastIndexOf('?') + 1)
    let obj = {}
    let reg = /([^?&=]+)=([^?&=]*)/g
    search.replace(reg, (rs, $1, $2) => {
        let name = decodeURIComponent($1)
        let val = decodeURIComponent($2)
        val = String(val)
        obj[name] = val
        return rs
    })
    return obj
}

tool.file = {
	viewFile: (attachmentId) => {
		if (!attachmentId) return ''
		if (typeof attachmentId === 'string' && (attachmentId.startsWith('http://') || attachmentId.startsWith('https://'))) {
			return attachmentId
		}
		const sign = tool.crypto.MD5(attachmentId + 'attachment_sign_key_2024')
		return `${import.meta.env.VITE_APP_API_BASEURL}/attachment/download/${attachmentId}?sign=${sign}`
	}
}

export default tool