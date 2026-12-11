// 静态路由配置
// 书写格式与动态路由格式一致，全部经由框架统一转换
// 比较动态路由在meta中多加入了role角色权限，为数组类型。一个菜单是否有权限显示，取决于它以及后代菜单是否有权限。
// routes 显示在左侧菜单中的路由(显示顺序在动态路由之前)

const routes = [
	{
		name: "控制台",
		path: "/dashboard",
		component: "home",
		meta: {
			icon: "el-icon-house",
			title: "控制台",
		}
	},
	{
		name: "three-js-lab",
		path: "/setting/three-lab",
		component: "demo/three/index",
		meta: {
			icon: "el-icon-monitor",
			title: "three.js实验室",
			hidden: true
		}
	},
	{
		name: "个人中心",
		path: "/usercenter",
		component: "user-center",
		meta: {
			icon: "el-icon-house",
			title: "个人中心",
			hidden: true
		}
	},
	{
		name: "system",
		path: "/system",
		meta: {
			icon: "el-icon-setting",
			title: "系统功能",
			hidden: true
		},
		children: [
			{
				name: "todo",
				path: "/system/todo",
				component: "user-center/todo/index",
				meta: {
					icon: "el-icon-document-checked",
					title: "待办中心",
					hidden: true
				}
			},
			{
				name: "done",
				path: "/system/done",
				component: "user-center/done/index",
				meta: {
					icon: "el-icon-circle-check",
					title: "已办中心",
					hidden: true
				}
			},
			{
				name: "message",
				path: "/system/message",
				component: "user-center/message/index",
				meta: {
					icon: "el-icon-message",
					title: "消息中心",
					hidden: true
				}
			}
		]
	}
]

export default routes;
