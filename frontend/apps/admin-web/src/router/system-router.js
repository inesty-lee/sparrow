import config from "@/config"

//静态路由
const routes =  [
	{
		name: "layout",
		path: "/home",
		component: () => import( /* webpackChunkName: "layout" */ '@/layout'),
		redirect: config.DASHBOARD_URL || '/dashboard',
		children: []
	},
	{
		path: "/",
		redirect: "/login"
	},
	{
		path: "/login",
		component: () => import('@/views/login'),
		meta: {
			title: "登录"
		}
	},

]

export default routes;
