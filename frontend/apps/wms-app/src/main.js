import {createSSRApp} from 'vue'
import App from './App'
import store from './store'
import uvUI from '@/uni_modules/uv-ui-tools'
import http from "@/utils/request"
import color from './utils/color'
import filter from './utils/filter'
import tool from './utils/tool'
import api from './api'
import {permission, rolePermission} from './utils/permission'
// #ifdef H5
import quill from "quill";

window.Quill = quill;
// #endif


export function createApp() {
    const app = createSSRApp(App);
    // 使用vuex
    app.use(store);
    // 使用uv-ui
    app.use(uvUI, {
        mpShare: true
    });
    // 修改uv-ui默认参数
    uni.$uv.setConfig({
        props: {
            text: {
                size: {
                    default: 14
                }
            },
            button: {
                shape: {
                    default: 'circle'
                },
                throttleTime: {
                    default: 500
                }
            },
            album: {
                singleSize: {
                    default: 80
                },
                multipleSize: {
                    default: 80
                }
            },
            loadmore: {
                loadmoreText: {
                    default: '点击加载更多'
                }
            },
            readMore: {
                color: {
                    default: '#409EFF'
                },
                showHeight: {
                    default: 200
                },
                toggle: {
                    default: true
                },
                textIndent: {
                    default: 'inherit'
                }
            },
            tabs: {
                itemStyle: {
                    default: () => ({
                        'padding': '0 15px',
                        'height': '50px'
                    })
                },
                inactiveStyle: {
                    default: () => ({
                        'color': '#333',
                        'font-size': '14px'
                    })
                },
                activeStyle: {
                    default: () => ({
                        'color': '#409EFF',
                        'font-size': '14px',
                        'font-weight': 'bold'
                    })
                },
                lineColor: {
                    default: '#409EFF'
                }
            }
        }
    });
    // 初始化请求配置
    http.init();
    // 挂载全局对象
    app.config.globalProperties.$COLOR = color;
    app.config.globalProperties.$FILTER = filter;
    app.config.globalProperties.$TOOL = tool;
    app.config.globalProperties.$HTTP = http;
    app.config.globalProperties.$API = api;
    app.config.globalProperties.$AUTH = permission;
    app.config.globalProperties.$ROLE = rolePermission;

    return {
        app
    }
}