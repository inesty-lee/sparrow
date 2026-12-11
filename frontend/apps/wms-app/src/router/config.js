import {pages, subPackages} from '@/pages.json'

function getAllPages(key) {
    // 处理主包
    let mainPages = [
        ...pages
        .filter((page) => !key || page[key])
        .map((page) => ({
            ...page,
            path: `/${page.path}`
        }))
    ];
    // 处理分包
    let subPages = [];
    subPackages.forEach((subPageObj) => {
        const {
            root
        } = subPageObj;
        subPageObj.pages
            .filter((page) => !key || page[key])
            .forEach((page) => {
                subPages.push({
                    ...page,
                    path: `/${root}/${page.path}`
                })
            })
    })
    // 返回处理后的页面数据
    return [...mainPages, ...subPages]
}

const allPages = getAllPages('path').map((page) => page.path)
const needLoginPages = getAllPages('needLogin').map((page) => page.path)

export default {
    // 全部页面路径
    allPages: allPages,

    // 白名单，不需要登录的页面路径
    // whiteList: ['/pages/index/index'],

    // 黑名单，需要登录的页面路径
    blackList: needLoginPages,

    // getStorageSync 获取本地存储的用户登录标识
    uInfo: 'USER_INFO',

    // 登录页面地址，用于未登录时跳转
    loginPath: '/pages/account/login/index',

    // 404页面地址，用于找不到页面时跳转
    page404Path: '/pages/public/404'
}