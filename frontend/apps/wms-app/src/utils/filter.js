import tool from '@/utils/tool'

const filter = {}

// html代码过滤
filter.htmlFilter = function(val) {
    let newVal = val ? val : '';
    if (newVal) {
        newVal = newVal.replace(/\r\n/g, '<br/>')
        newVal = newVal.replace(/\n/g, '<br/>')
    }
    return newVal;
}

// 静态文件地址过滤
filter.staticFilter = function(val) {
    return '/static/' + val;
}

// 图片地址过滤
filter.imgUrlFilter = function(val) {
    if (!val) return ''
    if (typeof val === 'string') {
        if (val.startsWith('http://') || val.startsWith('https://')) {
            return val
        }
        const sign = tool.crypto.MD5(val + 'attachment_sign_key_2024')
        return `${import.meta.env.VITE_APP_API_BASEURL}/attachment/download/${val}?sign=${sign}`
    } else if (typeof val === 'object' && Array.isArray(val)) {
        return val.map((item) => {
            if (item.startsWith('http://') || item.startsWith('https://')) {
                return item
            }
            const sign = tool.crypto.MD5(item + 'attachment_sign_key_2024')
            return `${import.meta.env.VITE_APP_API_BASEURL}/attachment/download/${item}?sign=${sign}`
        })
    }
    return val
}

// 相册图片地址过滤
filter.albumUrlFilter = function(val) {
    let newVal = [];
    if (val) {
        if (typeof val === 'string') {
            let valArr = val.split('/');
            let url = val;
            if (!(val.startsWith('http://') || val.startsWith('https://'))) {
                const sign = tool.crypto.MD5(val + 'attachment_sign_key_2024')
                url = `${import.meta.env.VITE_APP_API_BASEURL}/attachment/download/${val}?sign=${sign}`
            }
            newVal.push({
                name: valArr[valArr.length - 1],
                url: url,
                extname: ''
            })
        } else if (typeof val === 'object' && Array.isArray(val)) {
            newVal = val.map((item) => {
                let itemArr = item.split('/');
                let url = item;
                if (!(item.startsWith('http://') || item.startsWith('https://'))) {
                    const sign = tool.crypto.MD5(item + 'attachment_sign_key_2024')
                    url = `${import.meta.env.VITE_APP_API_BASEURL}/attachment/download/${item}?sign=${sign}`
                }
                return {
                    name: itemArr[itemArr.length - 1],
                    url: url,
                    extname: ''
                }
            })
        }
    }
    return newVal;
}

// 下拉数据过滤
filter.optionsFilter = function(val, emptyText) {
    let newVal = [];
    if (val) {
        newVal = val.map((item) => {
            item.text = item.label ? item.label : item.name;
            item.value = item.value ? item.value : item.dictValue;
            return item;
        });
        if (emptyText) {
            newVal.unshift({
                text: emptyText,
                value: ''
            })
        }
    }
    return newVal;
}

filter.actionsFilter = function(val, emptyText) {
    let newVal = [];
    if (val) {
        newVal = val.map((item) => {
            item.name = item.label ? item.label : item.name;
            item.value = item.value ? item.value : item.dictValue;
            return item;
        });
        if (emptyText) {
            newVal.unshift({
                text: emptyText,
                value: ''
            })
        }
    }
    return newVal;
}

export default filter