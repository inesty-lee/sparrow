<template>
	<div class="login-container">
		<!-- 背景装饰：游动光球 / 同心圆环 / 几何轮廓 / 十字标记 -->
		<div class="bg-decor" aria-hidden="true">
			<div class="bg-sphere sphere-indigo"></div>
			<div class="bg-sphere sphere-violet"></div>
			<div class="bg-sphere sphere-cyan"></div>
			<svg class="decor-rings rings-a" viewBox="0 0 400 400" fill="none">
				<circle cx="200" cy="200" r="70" stroke="currentColor" stroke-opacity="0.5" stroke-width="1.5"/>
				<circle cx="200" cy="200" r="130" stroke="currentColor" stroke-opacity="0.35" stroke-width="1"/>
				<circle cx="200" cy="200" r="190" stroke="currentColor" stroke-opacity="0.22" stroke-width="1" stroke-dasharray="4 10"/>
			</svg>
			<svg class="decor-rings rings-b" viewBox="0 0 400 400" fill="none">
				<circle cx="200" cy="200" r="80" stroke="currentColor" stroke-opacity="0.45" stroke-width="1.5"/>
				<circle cx="200" cy="200" r="150" stroke="currentColor" stroke-opacity="0.3" stroke-width="1"/>
				<circle cx="200" cy="200" r="196" stroke="currentColor" stroke-opacity="0.18" stroke-width="1" stroke-dasharray="4 10"/>
			</svg>
			<div class="decor-square"></div>
			<div class="decor-plus plus-a"></div>
			<div class="decor-plus plus-b"></div>
			<div class="decor-plus plus-c"></div>
			<span class="particle p1"><span class="core"></span></span>
			<span class="particle p2"><span class="core"></span></span>
			<span class="particle p3"><span class="core"></span></span>
			<span class="particle p4"><span class="core"></span></span>
			<span class="particle p5"><span class="core"></span></span>
			<span class="particle p6"><span class="core"></span></span>
			<span class="particle p7"><span class="core"></span></span>
		</div>

		<!-- 顶部配置 -->
		<div class="config-panel">
			<el-button
				:icon="themeIcon"
				circle
				size="small"
				@click="configDark"
				class="config-btn">
			</el-button>
			<el-dropdown trigger="click" placement="bottom-end" @command="configLang">
				<el-button circle size="small" class="config-btn">
					<el-icon><Operation /></el-icon>
				</el-button>
				<template #dropdown>
					<el-dropdown-menu>
						<el-dropdown-item
							v-for="item in lang"
							:key="item.value"
							:command="item"
							:class="{ 'selected': config.lang == item.value }">
							{{ item.name }}
						</el-dropdown-item>
					</el-dropdown-menu>
				</template>
			</el-dropdown>
		</div>

		<!-- 登录卡片 -->
		<div class="login-card">
			<div class="card-header">
				<div class="logo-wrap">
					<svg viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
						<defs>
							<linearGradient id="logoGradient" x1="0%" y1="0%" x2="100%" y2="100%">
								<stop offset="0%" style="stop-color:#667eea"/>
								<stop offset="100%" style="stop-color:#764ba2"/>
							</linearGradient>
						</defs>
						<circle cx="50" cy="50" r="48" fill="url(#logoGradient)"/>
						<g transform="translate(12, 18)">
							<polygon points="28,8 36,4 40,12 32,16" fill="#f8fafc"/>
							<polygon points="36,4 44,6 40,12" fill="#e2e8f0"/>
							<polygon points="28,8 32,16 24,14" fill="#cbd5e1"/>
							<polygon points="24,14 32,16 28,22" fill="#f1f5f9"/>
							<polygon points="28,22 32,16 38,20" fill="#e2e8f0"/>
							<polygon points="32,16 40,12 38,20" fill="#f8fafc"/>
							<polygon points="40,12 44,6 48,14" fill="#cbd5e1"/>
							<polygon points="40,12 48,14 38,20" fill="#94a3b8"/>
							<polygon points="38,20 48,14 44,24" fill="#e2e8f0"/>
							<polygon points="28,22 38,20 36,28" fill="#f1f5f9"/>
							<polygon points="38,20 44,24 36,28" fill="#cbd5e1"/>
							<polygon points="36,28 44,24 48,32" fill="#f8fafc"/>
							<polygon points="28,22 36,28 32,34" fill="#e2e8f0"/>
							<polygon points="36,28 48,32 40,36" fill="#94a3b8"/>
							<polygon points="32,34 36,28 40,36" fill="#cbd5e1"/>
							<polygon points="40,36 48,32 52,40" fill="#f1f5f9"/>
							<polygon points="32,34 40,36 36,44" fill="#e2e8f0"/>
							<polygon points="40,36 52,40 44,48" fill="#cbd5e1"/>
							<polygon points="36,44 40,36 44,48" fill="#f8fafc"/>
							<polygon points="44,48 52,40 56,50" fill="#94a3b8"/>
							<polygon points="44,48 56,50 48,54" fill="#e2e8f0"/>
							<polygon points="24,14 28,22 20,24" fill="#cbd5e1"/>
							<polygon points="20,24 28,22 24,32" fill="#f1f5f9"/>
							<polygon points="28,22 32,34 24,32" fill="#e2e8f0"/>
							<polygon points="24,32 32,34 28,40" fill="#cbd5e1"/>
							<polygon points="32,34 36,44 28,40" fill="#f8fafc"/>
							<polygon points="24,32 28,40 20,38" fill="#94a3b8"/>
							<polygon points="20,38 28,40 24,48" fill="#e2e8f0"/>
							<polygon points="28,40 36,44 32,52" fill="#f1f5f9"/>
							<polygon points="28,40 32,52 24,48" fill="#cbd5e1"/>
							<polygon points="36,44 44,48 40,56" fill="#e2e8f0"/>
							<polygon points="36,44 40,56 32,52" fill="#94a3b8"/>
							<polygon points="16,18 24,14 20,24" fill="#f8fafc"/>
							<polygon points="16,18 20,24 12,26" fill="#e2e8f0"/>
							<polygon points="12,26 20,24 16,34" fill="#cbd5e1"/>
							<polygon points="20,24 24,32 16,34" fill="#f1f5f9"/>
							<polygon points="16,34 24,32 20,38" fill="#f8fafc"/>
							<polygon points="16,34 20,38 12,40" fill="#e2e8f0"/>
							<polygon points="12,40 20,38 16,48" fill="#cbd5e1"/>
							<polygon points="20,38 24,48 16,48" fill="#f1f5f9"/>
							<polygon points="20,38 24,32 24,48" fill="#94a3b8"/>
							<polygon points="56,50 64,46 60,56" fill="#cbd5e1"/>
							<polygon points="56,50 60,56 52,54" fill="#e2e8f0"/>
							<polygon points="52,54 60,56 54,62" fill="#f1f5f9"/>
							<polygon points="60,56 64,46 68,54" fill="#94a3b8"/>
							<polygon points="60,56 68,54 62,60" fill="#cbd5e1"/>
							<polygon points="54,62 60,56 62,60" fill="#e2e8f0"/>
							<circle cx="32" cy="10" r="2" fill="#667eea"/>
							<circle cx="32" cy="10" r="1" fill="#1e293b"/>
							<polygon points="20,10 24,8 24,12" fill="#f59e0b"/>
						</g>
					</svg>
				</div>
				<h1 class="login-title">欢迎回来</h1>
				<p class="login-subtitle">登录 {{ $CONFIG.APP_NAME }} · 麻雀虽小，五脏俱全</p>
			</div>

			<password-form></password-form>

			<!-- 底部信息 -->
			<div class="login-footer">
				© {{ new Date().getFullYear() }} {{ $CONFIG.APP_NAME }} {{ $CONFIG.APP_VER }}
			</div>
		</div>

	</div>
</template>

<script>
import passwordForm from './components/passwordForm'
import {Moon, Operation, Sunny} from '@element-plus/icons-vue'

export default {
	components: {
		passwordForm,
		Sunny,
		Moon,
		Operation
	},
	computed: {
		// 直接传图标组件：字符串形式要求全局注册原始名，而 scui 注册的是 ElIcon 前缀名，会解析失败
		themeIcon() {
			return this.config.dark ? Sunny : Moon
		}
	},
	provide() {
		return {
			getTenantCode: () => this.tenantCode
		}
	},
	data() {
		return {
			config: {
				lang: this.$TOOL.data.get('APP_LANG') || this.$CONFIG.LANG,
				dark: this.$TOOL.data.get('APP_DARK') || false
			},
			lang: [
				{
					name: '简体中文',
					value: 'zh-cn',
				},
				{
					name: 'English',
					value: 'en',
				}
			],
			tenantCode: '' // 租户编码
		}
	},
	watch:{
		// 监听路由参数变化
		'$route.query.code': {
			immediate: true,
			handler(newCode) {
				this.tenantCode = newCode || ''
			}
		},
		'config.dark'(val){
			if(val){
				document.documentElement.classList.add("dark")
				this.$TOOL.data.set("APP_DARK", val)
			}else{
				document.documentElement.classList.remove("dark")
				this.$TOOL.data.remove("APP_DARK")
			}
		},
		'config.lang'(val){
			this.$i18n.locale = val
			this.$TOOL.data.set("APP_LANG", val)
		}
	},
	created: function() {
		// 清除所有本地存储
		this.$TOOL.token.remove()
		this.$TOOL.data.remove("USER_INFO")
		this.$TOOL.data.remove("MENU")
		this.$TOOL.data.remove("PERMISSIONS")
		this.$TOOL.data.remove("grid")
		this.$store.commit("clearViewTags")
		this.$store.commit("clearKeepLive")
		this.$store.commit("clearIframeList")
	},
	mounted() {
		// 获取租户编码
		this.initTenantCode()
		// 粒子鼠标吸附效果
		this.initMagnetEffect()
	},
	beforeUnmount() {
		if (this._magnetCleanup) {
			this._magnetCleanup()
		}
	},
	methods: {
		/**
		 * 粒子鼠标吸附：光标靠近时粒子被"磁吸"过去，离开后弹性归位
		 * 平滑跟随交给 CSS transition（合成器驱动），不依赖 rAF，避免后台节流失效
		 */
		initMagnetEffect() {
			if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
				return
			}
			const container = this.$el
			if (!container) {
				return
			}
			const nodes = container.querySelectorAll('.particle')
			if (!nodes.length) {
				return
			}

			const RADIUS = 280      // 吸附作用半径（px）
			const STRENGTH = 0.5    // 吸附强度（越靠近吸得越深）
			let last = 0

			const applyMagnet = (mouseX, mouseY) => {
				nodes.forEach(el => {
					const centerX = el.offsetLeft + el.offsetWidth / 2
					const centerY = el.offsetTop + el.offsetHeight / 2
					const dx = mouseX - centerX
					const dy = mouseY - centerY
					const dist = Math.hypot(dx, dy)
					if (dist < RADIUS && dist > 0.5) {
						// 越近吸力越强，最多吸附到与光标距离的 50%
						const pull = (1 - dist / RADIUS) * STRENGTH
						el.style.transform = `translate3d(${(dx * pull).toFixed(1)}px, ${(dy * pull).toFixed(1)}px, 0)`
					} else {
						el.style.transform = 'translate3d(0, 0, 0)'
					}
				})
			}

			const onMove = e => {
				// 节流到约 25Hz，移动的平滑感由 transition 补足
				const now = performance.now()
				if (now - last < 40) {
					return
				}
				last = now
				const rect = container.getBoundingClientRect()
				applyMagnet(e.clientX - rect.left, e.clientY - rect.top)
			}
			const onLeave = () => {
				nodes.forEach(el => {
					el.style.transform = 'translate3d(0, 0, 0)'
				})
			}

			container.addEventListener('mousemove', onMove)
			container.addEventListener('mouseleave', onLeave)
			this._magnetCleanup = () => {
				container.removeEventListener('mousemove', onMove)
				container.removeEventListener('mouseleave', onLeave)
			}
		},
		initTenantCode() {
			// 优先从 Vue Router 获取
			let code = this.$route.query.code
			if (!code) {
				// 从 hash 后的参数获取
				const hash = window.location.hash
				const queryIndex = hash.indexOf('?')
				if (queryIndex > -1) {
					const queryString = hash.substring(queryIndex + 1)
					const urlParams = new URLSearchParams(queryString)
					code = urlParams.get('code')
				}
			}

			if (code) {
				this.tenantCode = code
			}
		},
		configDark(){
			this.config.dark = this.config.dark ? false : true
		},
		configLang(command){
			this.config.lang = command.value
		}
	}
}
</script>

<style scoped>
/* ========== 主容器 ========== */
.login-container {
	min-height: 100vh;
	display: flex;
	align-items: center;
	justify-content: center;
	background-color: #eef0f4;
	/* 点阵底纹，缓慢平移（24 的整数倍保证无缝循环） */
	background-image: radial-gradient(rgba(23, 24, 28, 0.05) 1px, transparent 1px);
	background-size: 24px 24px;
	animation: dots-pan 60s linear infinite;
	position: relative;
	overflow: hidden;
	padding: 40px 16px;
}

/* ========== 游动光球 ========== */
.bg-sphere {
	position: absolute;
	border-radius: 50%;
	filter: blur(70px);
	opacity: 0.6;
	will-change: transform;
}

.sphere-indigo {
	width: 540px;
	height: 540px;
	background: linear-gradient(135deg, #667eea, #818cf8);
	top: -180px;
	left: -140px;
	animation: sphere-drift-a 16s ease-in-out infinite;
}

.sphere-violet {
	width: 480px;
	height: 480px;
	background: linear-gradient(135deg, #8b5cf6, #c084fc);
	right: -160px;
	bottom: -160px;
	animation: sphere-drift-b 20s ease-in-out infinite;
}

.sphere-cyan {
	width: 400px;
	height: 400px;
	background: linear-gradient(135deg, #38bdf8, #67e8f9);
	left: 30%;
	bottom: -220px;
	opacity: 0.45;
	animation: sphere-drift-c 24s ease-in-out infinite;
}

@keyframes sphere-drift-a {
	0%, 100% { transform: translate(0, 0) scale(1); }
	33% { transform: translate(260px, 130px) scale(1.18); }
	66% { transform: translate(130px, 260px) scale(0.9); }
}

@keyframes sphere-drift-b {
	0%, 100% { transform: translate(0, 0) scale(1); }
	40% { transform: translate(-220px, -160px) scale(1.14); }
	70% { transform: translate(-70px, -260px) scale(0.88); }
}

@keyframes sphere-drift-c {
	0%, 100% { transform: translate(0, 0) scale(1); }
	50% { transform: translate(-160px, -120px) scale(1.22); }
}

@keyframes dots-pan {
	from { background-position: 0 0; }
	to { background-position: 240px 240px; }
}

/* ========== 飘浮粒子（外层锚点接受鼠标吸附位移，内层 core 保持漂移动画） ========== */
.particle {
	position: absolute;
	transition: transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
	will-change: transform;
}

.particle .core {
	display: block;
	width: 100%;
	height: 100%;
	border-radius: 50%;
}

.p1 { top: 22%; left: 12%; width: 10px; height: 10px; }
.p1 .core { background: #6366f1; box-shadow: 0 0 12px 2px rgba(99, 102, 241, 0.45); animation: drift-1 11s ease-in-out infinite; }

.p2 { top: 64%; left: 20%; width: 7px; height: 7px; }
.p2 .core { background: #8b5cf6; box-shadow: 0 0 10px 2px rgba(139, 92, 246, 0.4); animation: drift-2 14s ease-in-out infinite; animation-delay: -5s; }

.p3 { top: 16%; right: 15%; width: 12px; height: 12px; }
.p3 .core { background: #38bdf8; box-shadow: 0 0 14px 3px rgba(56, 189, 248, 0.4); animation: drift-3 12s ease-in-out infinite; }

.p4 { top: 72%; right: 22%; width: 6px; height: 6px; }
.p4 .core { background: #6366f1; box-shadow: 0 0 10px 2px rgba(99, 102, 241, 0.4); animation: drift-1 15s ease-in-out infinite; animation-delay: -8s; }

.p5 { top: 42%; left: 5%; width: 9px; height: 9px; }
.p5 .core { background: #c084fc; box-shadow: 0 0 12px 2px rgba(192, 132, 252, 0.4); animation: drift-3 13s ease-in-out infinite; animation-delay: -3s; }

.p6 { top: 82%; left: 46%; width: 8px; height: 8px; }
.p6 .core { background: #67e8f9; box-shadow: 0 0 12px 2px rgba(103, 232, 249, 0.4); animation: drift-2 16s ease-in-out infinite; animation-delay: -9s; }

.p7 { top: 10%; left: 44%; width: 6px; height: 6px; }
.p7 .core { background: #818cf8; box-shadow: 0 0 10px 2px rgba(129, 140, 248, 0.4); animation: drift-1 12s ease-in-out infinite; animation-delay: -6s; }

@keyframes drift-1 {
	0%, 100% { transform: translate(0, 0); opacity: 0.35; }
	25% { transform: translate(34px, -26px); opacity: 0.9; }
	50% { transform: translate(64px, 10px); opacity: 0.55; }
	75% { transform: translate(20px, 38px); opacity: 0.85; }
}

@keyframes drift-2 {
	0%, 100% { transform: translate(0, 0); opacity: 0.7; }
	30% { transform: translate(-42px, -30px); opacity: 0.35; }
	60% { transform: translate(-70px, 26px); opacity: 0.85; }
}

@keyframes drift-3 {
	0%, 100% { transform: translate(0, 0); opacity: 0.5; }
	35% { transform: translate(30px, 42px); opacity: 0.9; }
	70% { transform: translate(-36px, 58px); opacity: 0.4; }
}

/* ========== 背景装饰 ========== */
.bg-decor {
	position: absolute;
	inset: 0;
	pointer-events: none;
	overflow: hidden;
	z-index: 0;
}

.decor-rings {
	position: absolute;
	width: 420px;
	height: 420px;
	color: #6366f1;
	opacity: 0.5;
	animation: decor-float 9s ease-in-out infinite;
}

.rings-a {
	top: -150px;
	left: -130px;
}

.rings-b {
	right: -170px;
	bottom: -160px;
	width: 480px;
	height: 480px;
	color: #8b5cf6;
	opacity: 0.42;
	animation-delay: -7s;
}

/* 虚线圆环缓慢旋转 */
.decor-rings circle:last-child {
	transform-box: fill-box;
	transform-origin: center;
	animation: decor-spin 45s linear infinite;
}

.decor-square {
	position: absolute;
	width: 300px;
	height: 300px;
	border: 1.5px solid rgba(56, 189, 248, 0.35);
	border-radius: 56px;
	rotate: 16deg;
	right: -120px;
	top: 34%;
	animation: decor-float 11s ease-in-out infinite;
	animation-delay: -4s;
}

.decor-plus {
	position: absolute;
	width: 14px;
	height: 14px;
	opacity: 0.55;
	animation: plus-pulse 6s ease-in-out infinite;
}

.decor-plus::before,
.decor-plus::after {
	content: '';
	position: absolute;
	background: #6366f1;
	border-radius: 1px;
}

.decor-plus::before {
	left: 0;
	right: 0;
	top: 50%;
	height: 1.5px;
	transform: translateY(-50%);
}

.decor-plus::after {
	top: 0;
	bottom: 0;
	left: 50%;
	width: 1.5px;
	transform: translateX(-50%);
}

.plus-a { left: 9%; top: 58%; }
.plus-b { right: 7%; top: 26%; opacity: 0.4; }
.plus-c { left: 30%; bottom: 9%; opacity: 0.35; }

@keyframes decor-float {
	0%, 100% { transform: translateY(0); }
	50% { transform: translateY(-26px); }
}

@keyframes decor-spin {
	to { transform: rotate(360deg); }
}

@keyframes plus-pulse {
	0%, 100% { opacity: 0.3; }
	50% { opacity: 0.75; }
}

@media (prefers-reduced-motion: reduce) {
	.login-container,
	.decor-rings,
	.decor-square,
	.decor-plus,
	.decor-rings circle:last-child,
	.bg-sphere,
	.particle {
		animation: none;
	}
}

/* ========== 顶部配置按钮 ========== */
.config-panel {
	position: absolute;
	top: 20px;
	right: 24px;
	display: flex;
	gap: 10px;
	z-index: 10;
}

.config-btn {
	background: rgba(255, 255, 255, 0.75);
	backdrop-filter: blur(8px);
	-webkit-backdrop-filter: blur(8px);
	border: 1px solid rgba(23, 24, 28, 0.1);
	color: #4b5058;
	box-shadow: 0 1px 2px rgba(16, 24, 40, 0.05);
}

.config-btn:hover {
	border-color: rgba(23, 24, 28, 0.2);
	color: #17181c;
	background: #fff;
}

/* ========== 登录卡片 ========== */
.login-card {
	width: 420px;
	max-width: 100%;
	background: rgba(255, 255, 255, 0.82);
	backdrop-filter: blur(24px);
	-webkit-backdrop-filter: blur(24px);
	border: 1px solid rgba(255, 255, 255, 0.7);
	border-radius: 20px;
	padding: 40px 36px 24px;
	box-shadow: 0 1px 2px rgba(16, 24, 40, 0.04),
		0 12px 32px -8px rgba(16, 24, 40, 0.10),
		0 32px 64px -16px rgba(16, 24, 40, 0.12);
	position: relative;
	z-index: 1;
}

/* ========== 卡片头部 ========== */
.card-header {
	text-align: center;
	margin-bottom: 6px;
}

.logo-wrap {
	width: 48px;
	height: 48px;
	margin: 0 auto 14px;
}

.logo-wrap svg {
	width: 100%;
	height: 100%;
	display: block;
}

.login-title {
	font-size: 22px;
	font-weight: 600;
	color: #17181c;
	letter-spacing: 0.5px;
	margin: 0 0 6px;
}

.login-subtitle {
	font-size: 13px;
	color: #8a8f99;
	margin: 0 0 12px;
}

/* ========== 底部信息 ========== */
.login-footer {
	margin-top: 24px;
	text-align: center;
	font-size: 12px;
	color: #a0a4ad;
}

/* ========== 暗黑模式 ========== */
.dark .login-container {
	background-color: #0c0e13;
	background-image: radial-gradient(rgba(255, 255, 255, 0.05) 1px, transparent 1px);
}

.dark .bg-sphere {
	opacity: 0.3;
	filter: blur(100px);
}

.dark .config-btn {
	background: #1d2027;
	border-color: #2a2e37;
	color: #a7abb5;
}

.dark .decor-rings {
	opacity: 0.35;
}

.dark .decor-square {
	border-color: rgba(56, 189, 248, 0.22);
}

.dark .decor-plus {
	opacity: 0.3;
}

.dark .particle {
	opacity: 0.75;
}

.dark .config-btn:hover {
	border-color: #3a3f4b;
	color: #e7e9ee;
	background: #1d2027;
}

.dark .login-card {
	background: rgba(23, 25, 31, 0.78);
	backdrop-filter: blur(24px);
	-webkit-backdrop-filter: blur(24px);
	border-color: rgba(255, 255, 255, 0.06);
	box-shadow: 0 1px 2px rgba(0, 0, 0, 0.4),
		0 24px 64px -16px rgba(0, 0, 0, 0.5);
}

.dark .login-title {
	color: #e7e9ee;
}

.dark .login-subtitle {
	color: #8b909c;
}

.dark .login-footer {
	color: #6b7078;
}
</style>

<style>
/* 下拉菜单挂在 body 下，需全局样式 */
.el-dropdown-menu__item.selected {
	color: #6366f1;
	font-weight: 600;
}
</style>
