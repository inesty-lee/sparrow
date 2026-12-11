<template>
	<div class="dash-page">
		<!-- 顶部欢迎区 -->
		<section class="hero">
			<div class="hero-glow hero-glow-a"></div>
			<div class="hero-glow hero-glow-b"></div>
			<div class="hero-main">
				<p class="hero-eyebrow">CONTROL CENTER</p>
				<h1 class="hero-title">{{ greeting }}，{{ displayName }}</h1>
				<p class="hero-sub">
					{{ dateText }}
					<span class="dot">·</span>
					{{ roleLabel }}
					<span v-if="user.clientId" class="dot">·</span>
					<span v-if="user.clientId">{{ user.clientId }}</span>
				</p>
			</div>
			<div class="hero-side">
				<div class="hero-clock">{{ timeText }}</div>
				<el-button class="hero-refresh" :loading="loading" @click="loadAll()">
					<el-icon><Refresh /></el-icon>
					<span>刷新数据</span>
				</el-button>
			</div>
		</section>

		<!-- 核心指标 -->
		<section class="kpi-grid">
			<article v-for="card in kpiCards" :key="card.label" class="kpi" :class="'tone-' + card.tone">
				<div class="kpi-icon">
					<el-icon><component :is="card.icon" /></el-icon>
				</div>
				<div class="kpi-body">
					<span class="kpi-label">{{ card.label }}</span>
					<strong class="kpi-value">
						{{ card.value === null || card.value === undefined ? '—' : card.value }}
					</strong>
					<span class="kpi-sub">{{ card.sub }}</span>
				</div>
			</article>
		</section>

		<!-- 运行状态 / 待办入口 -->
		<section class="main-grid">
			<article class="panel resource-panel">
				<header class="panel-head">
					<div>
						<h2>系统运行状态</h2>
						<p>JVM、CPU、数据库连接池与磁盘的实时采样</p>
					</div>
					<span class="live-chip"><i></i>实时</span>
				</header>

				<div v-if="monitor" class="resource-body">
					<div class="ring-wrap">
						<div class="ring" :style="heapRingStyle">
							<div class="ring-inner">
								<strong>{{ heapPercent }}<small>%</small></strong>
								<span>堆内存</span>
							</div>
						</div>
						<p class="ring-caption">{{ monitor.memory?.heapUsed ?? 0 }} / {{ monitor.memory?.heapMax ?? 0 }} MB</p>
					</div>

					<div class="metric-list">
						<div v-for="metric in resourceMetrics" :key="metric.label" class="metric">
							<div class="metric-head">
								<span>{{ metric.label }}</span>
								<b>{{ metric.value }}</b>
							</div>
							<div class="metric-track">
								<i :style="{ width: metric.percent + '%', background: metric.color }"></i>
							</div>
							<p class="metric-sub">{{ metric.sub }}</p>
						</div>
					</div>
				</div>
				<div v-else class="panel-empty">
					<el-icon><Monitor /></el-icon>
					<p>{{ monitorLocked ? '当前账号没有运行监控查看权限' : (loading ? '监控数据加载中' : '监控数据暂不可用') }}</p>
				</div>

				<footer v-if="monitor" class="resource-foot">
					<div><span>请求总数</span><b>{{ monitor.http?.totalRequests ?? 0 }}</b></div>
					<div><span>平均耗时</span><b>{{ monitor.http?.avgMs ?? 0 }} ms</b></div>
					<div><span>错误请求</span><b>{{ monitor.http?.errorRequests ?? 0 }}</b></div>
					<div><span>最大耗时</span><b>{{ monitor.http?.maxMs ?? 0 }} ms</b></div>
				</footer>
			</article>

			<article class="panel inbox-panel">
				<header class="panel-head">
					<div>
						<h2>待办与消息</h2>
						<p>需要你处理的事项</p>
					</div>
				</header>

				<div class="inbox-stats">
					<router-link to="/system/todo" class="inbox-item">
						<strong>{{ stats.todo ?? 0 }}</strong>
						<span>待办事项</span>
						<el-icon><ArrowRight /></el-icon>
					</router-link>
					<router-link to="/system/message" class="inbox-item">
						<strong>{{ stats.unread ?? 0 }}</strong>
						<span>未读消息</span>
						<el-icon><ArrowRight /></el-icon>
					</router-link>
				</div>

				<div class="quick-title">快捷入口</div>
				<div class="quick-grid">
					<button v-for="item in quickActions" :key="item.path" class="quick-item" @click="$router.push(item.path)">
						<el-icon><component :is="item.icon" /></el-icon>
						<span>{{ item.label }}</span>
					</button>
				</div>
			</article>
		</section>

		<!-- 最近操作 / 账号信息 -->
		<section class="bottom-grid">
			<article class="panel logs-panel">
				<header class="panel-head">
					<div>
						<h2>最近操作</h2>
						<p>系统内最新的操作与登录记录</p>
					</div>
					<router-link to="/setting/log" class="panel-link">查看全部</router-link>
				</header>

				<ul v-if="logs.length" class="log-list">
					<li v-for="log in logs" :key="log.id" class="log-item">
						<span class="log-state" :class="log.requestState === 0 ? 'is-error' : 'is-ok'"></span>
						<div class="log-main">
							<div class="log-title-row">
								<strong>{{ log.title || '未命名操作' }}</strong>
								<em>{{ log.operateTypeName || log.logTypeName || typeLabel(log.logType) }}</em>
							</div>
							<p>{{ log.operator || '未知用户' }}<span class="dot">·</span>{{ log.remoteAddr || '内网' }}</p>
						</div>
						<time>{{ formatTime(log.createTime) }}</time>
					</li>
				</ul>
				<div v-else class="panel-empty small">
					<el-icon><Document /></el-icon>
					<p>{{ logLoading ? '正在加载操作记录' : '暂无操作记录' }}</p>
				</div>
			</article>

			<article class="panel info-panel">
				<header class="panel-head">
					<div>
						<h2>账号与实例</h2>
						<p>当前登录环境</p>
					</div>
				</header>

				<dl class="info-list">
					<div><dt>当前账号</dt><dd>{{ user.username || '—' }}</dd></div>
					<div><dt>账号类型</dt><dd>{{ roleLabel }}</dd></div>
					<div><dt>所属客户端</dt><dd>{{ user.clientId || 'admin-web' }}</dd></div>
					<div><dt>服务实例</dt><dd>{{ monitor?.instance?.host || '—' }}</dd></div>
					<div><dt>运行时长</dt><dd>{{ uptimeText }}</dd></div>
					<div><dt>系统版本</dt><dd>{{ $CONFIG.APP_VER }}</dd></div>
				</dl>

				<div class="info-foot">
					<span>{{ lastRefresh ? '最近刷新 ' + lastRefresh : '等待数据刷新' }}</span>
					<span>每 60 秒自动刷新</span>
				</div>
			</article>
		</section>
	</div>
</template>

<script>
import {
	ArrowRight,
	ChatDotRound,
	Document,
	Menu as MenuIcon,
	Monitor,
	OfficeBuilding,
	Refresh,
	User,
	UserFilled
} from '@element-plus/icons-vue'

export default {
	name: 'dashboard',
	components: {
		ArrowRight,
		ChatDotRound,
		Document,
		MenuIcon,
		Monitor,
		OfficeBuilding,
		Refresh,
		User,
		UserFilled
	},
	data() {
		return {
			loading: false,
			logLoading: false,
			monitorLocked: false,
			user: {},
			now: new Date(),
			timer: null,
			clockTimer: null,
			lastRefresh: '',
			stats: {
				users: null,
				roles: null,
				depts: null,
				unread: null,
				todo: null
			},
			monitor: null,
			logs: []
		}
	},
	computed: {
		displayName() {
			return this.user.nickname || this.user.realName || this.user.username || '管理员'
		},
		greeting() {
			const hour = this.now.getHours()
			if (hour < 6) return '夜深了'
			if (hour < 12) return '上午好'
			if (hour < 14) return '中午好'
			if (hour < 18) return '下午好'
			return '晚上好'
		},
		timeText() {
			return this.pad(this.now.getHours()) + ':' + this.pad(this.now.getMinutes()) + ':' + this.pad(this.now.getSeconds())
		},
		dateText() {
			const week = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][this.now.getDay()]
			return `${this.now.getFullYear()} 年 ${this.now.getMonth() + 1} 月 ${this.now.getDate()} 日 ${week}`
		},
		roleLabel() {
			return { PLATFORM: '平台账号', B: '商家账号', C: '消费者' }[this.user.userCategory] || '平台账号'
		},
		heapPercent() {
			return this.clamp(this.monitor?.memory?.usagePercent)
		},
		heapColor() {
			if (this.heapPercent >= 85) return '#ef4444'
			if (this.heapPercent >= 70) return '#f59e0b'
			return '#22c55e'
		},
		heapRingStyle() {
			return {
				background: `conic-gradient(${this.heapColor} ${this.heapPercent * 3.6}deg, rgba(148, 163, 184, .18) 0deg)`
			}
		},
		resourceMetrics() {
			if (!this.monitor) return []
			const m = this.monitor
			return [
				{
					label: 'CPU 使用率',
					value: `${m.cpu?.systemUsage ?? 0}%`,
					percent: this.clamp(m.cpu?.systemUsage),
					color: '#6366f1',
					sub: `进程 ${m.cpu?.processUsage ?? 0}% · 负载 ${m.cpu?.loadAverage ?? '—'}`
				},
				{
					label: '堆内存',
					value: `${m.memory?.heapUsed ?? 0} MB`,
					percent: this.clamp(m.memory?.usagePercent),
					color: '#22c55e',
					sub: `已提交 ${m.memory?.heapCommitted ?? 0} MB · 非堆 ${m.memory?.nonHeapUsed ?? 0} MB`
				},
				{
					label: '数据库连接池',
					value: `${m.db?.active ?? 0} / ${m.db?.max ?? 0}`,
					percent: this.clamp(m.db?.usagePercent),
					color: '#f59e0b',
					sub: `空闲 ${m.db?.idle ?? 0} · 等待 ${m.db?.pending ?? 0}`
				},
				{
					label: '磁盘占用',
					value: `${m.disk?.usagePercent ?? 0}%`,
					percent: this.clamp(m.disk?.usagePercent),
					color: '#0ea5e9',
					sub: `剩余 ${m.disk?.free ?? 0} MB / 共 ${m.disk?.total ?? 0} MB`
				}
			]
		},
		uptimeText() {
			const seconds = Number(this.monitor?.instance?.uptimeSeconds ?? 0)
			if (!seconds) return '—'
			const d = Math.floor(seconds / 86400)
			const h = Math.floor((seconds % 86400) / 3600)
			const m = Math.floor((seconds % 3600) / 60)
			if (d > 0) return `${d} 天 ${h} 小时`
			if (h > 0) return `${h} 小时 ${m} 分`
			return `${m} 分钟`
		},
		kpiCards() {
			return [
				{
					label: '用户总数',
					value: this.stats.users,
					icon: 'User',
					sub: this.stats.users === null ? '暂无查看权限' : '平台与商家账号',
					tone: 'indigo'
				},
				{
					label: '角色总数',
					value: this.stats.roles,
					icon: 'UserFilled',
					sub: '权限与数据范围',
					tone: 'violet'
				},
				{
					label: '部门总数',
					value: this.stats.depts,
					icon: 'OfficeBuilding',
					sub: '组织架构节点',
					tone: 'emerald'
				},
				{
					label: '未读消息',
					value: this.stats.unread,
					icon: 'ChatDotRound',
					sub: `待办 ${this.stats.todo ?? 0} 项`,
					tone: 'amber'
				}
			]
		},
		quickActions() {
			const actions = [
				{ label: '用户管理', path: '/system/user', icon: 'User', perm: 'system:user:view' },
				{ label: '角色管理', path: '/system/role', icon: 'UserFilled', perm: 'system:role:view' },
				{ label: '部门管理', path: '/system/dept', icon: 'OfficeBuilding', perm: 'system:dept' },
				{ label: '菜单管理', path: '/system/menu', icon: 'MenuIcon', perm: 'system:menu:view' },
				{ label: '运行监控', path: '/system/monitor', icon: 'Monitor', perm: 'system:monitor:view' },
				{ label: '日志管理', path: '/setting/log', icon: 'Document', perm: 'system:log' }
			]
			return actions.filter(item => this.$AUTH(item.perm))
		}
	},
	async mounted() {
		this.user = this.$TOOL.data.get('USER_INFO') || {}
		this.tickClock()
		this.clockTimer = setInterval(this.tickClock, 1000)
		await this.loadAll()
		this.timer = setInterval(() => {
			if (document.visibilityState === 'visible' && this.$route.path === '/dashboard') {
				this.loadAll(true)
			}
		}, 60000)
	},
	beforeUnmount() {
		if (this.clockTimer) clearInterval(this.clockTimer)
		if (this.timer) clearInterval(this.timer)
	},
	methods: {
		tickClock() {
			this.now = new Date()
		},
		pad(value) {
			return String(value).padStart(2, '0')
		},
		clamp(value) {
			const num = Number(value)
			if (Number.isNaN(num)) return 0
			return Math.min(100, Math.max(0, Math.round(num)))
		},
		async loadAll(silent = false) {
			if (!silent) this.loading = true
			const tasks = [this.loadProfile(), this.loadLogs(), this.loadRoles(), this.loadDepts(), this.loadBadges()]
			if (this.$AUTH('system:user:view')) {
				tasks.push(this.loadUsers())
			}
			if (this.$AUTH('system:monitor:view')) {
				tasks.push(this.loadMonitor())
			} else {
				this.monitorLocked = true
			}
			await Promise.allSettled(tasks)
			this.lastRefresh = this.timeText
			this.loading = false
		},
		async loadProfile() {
			try {
				const res = await this.$API.system.login.userInfo.get()
				this.user = { ...this.user, ...(res.data || {}) }
			} catch (e) {
				// 使用登录时缓存的 USER_INFO 兜底
			}
		},
		async loadUsers() {
			try {
				const res = await this.$API.system.user.page.get({ pageNumber: 1, pageSize: 1 })
				this.stats.users = res.data?.totalRow ?? 0
			} catch (e) {
				this.stats.users = null
			}
		},
		async loadRoles() {
			try {
				const res = await this.$API.system.role.page.get({ pageNumber: 1, pageSize: 1 })
				this.stats.roles = res.data?.totalRow ?? 0
			} catch (e) {
				this.stats.roles = null
			}
		},
		async loadDepts() {
			try {
				const res = await this.$API.system.dept.list.get()
				this.stats.depts = Array.isArray(res.data) ? res.data.length : null
			} catch (e) {
				this.stats.depts = null
			}
		},
		async loadBadges() {
			const tasks = [
				this.$API.system.message.unreadCount.get().then(res => {
					this.stats.unread = Number(res.data ?? 0)
				}),
				this.$API.system.todo.count.get().then(res => {
					this.stats.todo = Number(res.data ?? 0)
				})
			]
			await Promise.allSettled(tasks)
		},
		async loadMonitor() {
			try {
				const res = await this.$API.system.monitor.overview.get()
				this.monitor = res.data || null
			} catch (e) {
				this.monitor = null
			}
		},
		async loadLogs() {
			this.logLoading = true
			try {
				const res = await this.$API.system.log.page.get({ pageNumber: 1, pageSize: 6 })
				this.logs = res.data?.records || []
			} catch (e) {
				this.logs = []
			} finally {
				this.logLoading = false
			}
		},
		formatTime(value) {
			if (!value) return '—'
			const text = String(value).replace('T', ' ')
			return text.length >= 16 ? text.slice(5, 16) : text
		},
		typeLabel(logType) {
			return logType === '1' ? '登录日志' : '操作日志'
		}
	}
}
</script>

<style lang="scss" scoped>
.dash-page {
	--ink: #16181d;
	--muted: #7c828d;
	--line: #e9ebf1;
	--panel: #ffffff;
	--soft: #f6f7fb;
	--accent: #4f46e5;
	display: flex;
	flex-direction: column;
	gap: 16px;
	padding: 18px 20px 24px;
	min-height: 100%;
	background: var(--soft);
	animation: page-in 0.45s ease both;
}

@keyframes page-in {
	from { opacity: 0; transform: translateY(6px); }
	to { opacity: 1; transform: translateY(0); }
}

/* ========== Hero ========== */
.hero {
	position: relative;
	display: flex;
	align-items: flex-end;
	justify-content: space-between;
	gap: 24px;
	padding: 22px 26px;
	border-radius: 18px;
	background: #16181d;
	color: #fff;
	overflow: hidden;
}

.hero::before {
	content: '';
	position: absolute;
	inset: 0;
	background-image: radial-gradient(rgba(255, 255, 255, 0.09) 1px, transparent 1px);
	background-size: 18px 18px;
	opacity: 0.5;
	pointer-events: none;
}

.hero-glow {
	position: absolute;
	border-radius: 50%;
	filter: blur(60px);
	opacity: 0.55;
	pointer-events: none;
}

.hero-glow-a {
	width: 260px;
	height: 260px;
	top: -130px;
	right: 18%;
	background: #6366f1;
}

.hero-glow-b {
	width: 220px;
	height: 220px;
	bottom: -150px;
	right: -40px;
	background: #0ea5e9;
	opacity: 0.35;
}

.hero-main,
.hero-side {
	position: relative;
	z-index: 1;
}

.hero-eyebrow {
	margin: 0 0 8px;
	font-size: 11px;
	letter-spacing: 0.22em;
	color: rgba(255, 255, 255, 0.5);
}

.hero-title {
	margin: 0;
	font-size: 26px;
	font-weight: 600;
	letter-spacing: 0.02em;
}

.hero-sub {
	margin: 8px 0 0;
	font-size: 13px;
	color: rgba(255, 255, 255, 0.62);
}

.dot {
	margin: 0 7px;
	color: rgba(148, 163, 184, 0.7);
}

.hero-side {
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	gap: 10px;
}

.hero-clock {
	font-size: 26px;
	font-weight: 300;
	font-variant-numeric: tabular-nums;
	letter-spacing: 0.08em;
}

.hero-refresh {
	border-color: rgba(255, 255, 255, 0.18);
	background: rgba(255, 255, 255, 0.06);
	color: #fff;
}

.hero-refresh:hover {
	background: rgba(255, 255, 255, 0.12);
	border-color: rgba(255, 255, 255, 0.32);
	color: #fff;
}

/* ========== KPI ========== */
.kpi-grid {
	display: grid;
	grid-template-columns: repeat(4, minmax(0, 1fr));
	gap: 14px;
}

.kpi {
	display: flex;
	align-items: center;
	gap: 14px;
	padding: 18px;
	background: var(--panel);
	border: 1px solid var(--line);
	border-radius: 16px;
	transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.kpi:hover {
	transform: translateY(-2px);
	border-color: #dfe3ec;
	box-shadow: 0 10px 24px -14px rgba(22, 24, 29, 0.22);
}

.kpi-icon {
	width: 46px;
	height: 46px;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 13px;
	font-size: 21px;
	flex-shrink: 0;
}

.tone-indigo .kpi-icon { color: #4f46e5; background: #eef0ff; }
.tone-violet .kpi-icon { color: #7c3aed; background: #f4edff; }
.tone-emerald .kpi-icon { color: #059669; background: #e9f9f2; }
.tone-amber .kpi-icon { color: #d97706; background: #fdf4e3; }

.kpi-body {
	display: flex;
	flex-direction: column;
	min-width: 0;
}

.kpi-label {
	font-size: 12px;
	color: var(--muted);
}

.kpi-value {
	margin-top: 2px;
	font-size: 26px;
	line-height: 1.15;
	font-weight: 650;
	color: var(--ink);
	font-variant-numeric: tabular-nums;
}

.kpi-sub {
	margin-top: 3px;
	font-size: 11px;
	color: #a0a4ad;
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

/* ========== Panels ========== */
.panel {
	display: flex;
	flex-direction: column;
	background: var(--panel);
	border: 1px solid var(--line);
	border-radius: 16px;
	padding: 18px 20px;
	min-width: 0;
}

.panel-head {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 12px;
	margin-bottom: 16px;
}

.panel-head h2 {
	margin: 0;
	font-size: 15px;
	font-weight: 600;
	color: var(--ink);
}

.panel-head p {
	margin: 4px 0 0;
	font-size: 12px;
	color: var(--muted);
}

.panel-link {
	font-size: 12px;
	color: var(--accent);
	text-decoration: none;
	white-space: nowrap;
}

.panel-link:hover {
	color: #6d66f0;
}

.live-chip {
	display: inline-flex;
	align-items: center;
	gap: 6px;
	padding: 3px 9px;
	border-radius: 999px;
	background: #e9f9f2;
	color: #059669;
	font-size: 11px;
	white-space: nowrap;
}

.live-chip i {
	width: 6px;
	height: 6px;
	border-radius: 50%;
	background: #10b981;
	animation: pulse 1.8s ease-in-out infinite;
}

@keyframes pulse {
	0%, 100% { opacity: 0.4; transform: scale(0.85); }
	50% { opacity: 1; transform: scale(1); }
}

.main-grid,
.bottom-grid {
	display: grid;
	grid-template-columns: minmax(0, 1.7fr) minmax(0, 1fr);
	gap: 16px;
}

/* ========== Resource ========== */
.resource-body {
	display: flex;
	align-items: center;
	gap: 28px;
}

.ring-wrap {
	flex: 0 0 150px;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 10px;
}

.ring {
	width: 132px;
	height: 132px;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	position: relative;
}

.ring::after {
	content: '';
	position: absolute;
	inset: 12px;
	border-radius: 50%;
	background: var(--panel);
}

.ring-inner {
	position: relative;
	z-index: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 2px;
}

.ring-inner strong {
	font-size: 26px;
	font-weight: 650;
	color: var(--ink);
	font-variant-numeric: tabular-nums;
}

.ring-inner strong small {
	font-size: 13px;
	font-weight: 500;
	margin-left: 1px;
}

.ring-inner span {
	font-size: 11px;
	color: var(--muted);
}

.ring-caption {
	margin: 0;
	font-size: 11px;
	color: var(--muted);
}

.metric-list {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 12px;
	min-width: 0;
}

.metric-head {
	display: flex;
	align-items: baseline;
	justify-content: space-between;
	font-size: 12px;
	color: var(--muted);
}

.metric-head b {
	font-size: 12px;
	font-weight: 600;
	color: var(--ink);
	font-variant-numeric: tabular-nums;
}

.metric-track {
	margin-top: 5px;
	height: 6px;
	border-radius: 999px;
	background: #f0f2f7;
	overflow: hidden;
}

.metric-track i {
	display: block;
	height: 100%;
	border-radius: 999px;
	transition: width 0.6s ease;
}

.metric-sub {
	margin: 4px 0 0;
	font-size: 11px;
	color: #a0a4ad;
}

.resource-foot {
	display: grid;
	grid-template-columns: repeat(4, minmax(0, 1fr));
	gap: 10px;
	margin-top: 16px;
	padding-top: 14px;
	border-top: 1px dashed var(--line);
}

.resource-foot div {
	display: flex;
	flex-direction: column;
	gap: 3px;
}

.resource-foot span {
	font-size: 11px;
	color: var(--muted);
}

.resource-foot b {
	font-size: 13px;
	font-weight: 600;
	color: var(--ink);
	font-variant-numeric: tabular-nums;
}

/* ========== Inbox ========== */
.inbox-stats {
	display: grid;
	grid-template-columns: repeat(2, minmax(0, 1fr));
	gap: 10px;
}

.inbox-item {
	position: relative;
	display: flex;
	flex-direction: column;
	gap: 2px;
	padding: 14px 15px;
	border-radius: 12px;
	background: #f8f9fc;
	border: 1px solid #eef0f6;
	text-decoration: none;
	transition: border-color 0.2s ease, background 0.2s ease;
}

.inbox-item:hover {
	background: #f3f4fb;
	border-color: #dfe3f5;
}

.inbox-item strong {
	font-size: 24px;
	font-weight: 650;
	color: var(--ink);
	font-variant-numeric: tabular-nums;
}

.inbox-item span {
	font-size: 12px;
	color: var(--muted);
}

.inbox-item .el-icon {
	position: absolute;
	right: 12px;
	top: 12px;
	color: #b6bac4;
	font-size: 14px;
}

.quick-title {
	margin: 18px 0 10px;
	font-size: 12px;
	color: var(--muted);
}

.quick-grid {
	display: grid;
	grid-template-columns: repeat(3, minmax(0, 1fr));
	gap: 8px;
}

.quick-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 7px;
	padding: 11px 6px;
	border: 1px solid var(--line);
	border-radius: 11px;
	background: var(--panel);
	color: var(--ink);
	font-size: 12px;
	cursor: pointer;
	transition: all 0.2s ease;
}

.quick-item:hover {
	border-color: #cfd5e6;
	background: #f8f9ff;
	color: var(--accent);
	transform: translateY(-1px);
}

.quick-item .el-icon {
	font-size: 17px;
}

/* ========== Logs ========== */
.log-list {
	list-style: none;
	margin: 0;
	padding: 0;
	display: flex;
	flex-direction: column;
}

.log-item {
	display: flex;
	align-items: center;
	gap: 12px;
	padding: 9px 0;
	border-bottom: 1px solid #f1f3f7;
}

.log-item:last-child {
	border-bottom: none;
}

.log-state {
	width: 7px;
	height: 7px;
	border-radius: 50%;
	flex-shrink: 0;
}

.log-state.is-ok { background: #10b981; box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.12); }
.log-state.is-error { background: #ef4444; box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.12); }

.log-main {
	flex: 1;
	min-width: 0;
}

.log-title-row {
	display: flex;
	align-items: center;
	gap: 8px;
	min-width: 0;
}

.log-title-row strong {
	font-size: 13px;
	font-weight: 500;
	color: var(--ink);
	white-space: nowrap;
	overflow: hidden;
	text-overflow: ellipsis;
}

.log-title-row em {
	flex-shrink: 0;
	font-style: normal;
	font-size: 10px;
	padding: 1px 6px;
	border-radius: 5px;
	color: #6366f1;
	background: #eef0ff;
}

.log-main p {
	margin: 2px 0 0;
	font-size: 11px;
	color: var(--muted);
}

.log-item time {
	flex-shrink: 0;
	font-size: 11px;
	color: #a0a4ad;
	font-variant-numeric: tabular-nums;
}

/* ========== Info ========== */
.info-list {
	margin: 0;
	display: flex;
	flex-direction: column;
}

.info-list div {
	display: flex;
	justify-content: space-between;
	gap: 16px;
	padding: 9px 0;
	border-bottom: 1px dashed #f0f2f7;
}

.info-list div:last-child {
	border-bottom: none;
}

.info-list dt {
	font-size: 12px;
	color: var(--muted);
}

.info-list dd {
	margin: 0;
	font-size: 12px;
	font-weight: 500;
	color: var(--ink);
	text-align: right;
	word-break: break-all;
}

.info-foot {
	display: flex;
	justify-content: space-between;
	gap: 10px;
	margin-top: auto;
	padding-top: 14px;
	font-size: 11px;
	color: #a0a4ad;
}

/* ========== Empty ========== */
.panel-empty {
	flex: 1;
	min-height: 180px;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 10px;
	color: #a0a4ad;
	font-size: 12px;
}

.panel-empty .el-icon {
	font-size: 26px;
	opacity: 0.6;
}

.panel-empty.small {
	min-height: 120px;
}

/* ========== Dark ========== */
.dark .dash-page {
	--ink: #e7e9ee;
	--muted: #8b909c;
	--line: #242835;
	--panel: #151821;
	--soft: #0c0e13;
}

.dark .hero {
	background: #101218;
	border: 1px solid #22262f;
}

.dark .kpi:hover {
	border-color: #2e3440;
	box-shadow: 0 10px 24px -14px rgba(0, 0, 0, 0.6);
}

.dark .metric-track {
	background: #22262f;
}

.dark .inbox-item {
	background: #1b1f29;
	border-color: #242835;
}

.dark .inbox-item:hover {
	background: #202532;
	border-color: #303646;
}

.dark .quick-item:hover {
	background: #1c2130;
	border-color: #303646;
}

.dark .log-item {
	border-bottom-color: #22262f;
}

.dark .log-title-row em {
	background: rgba(99, 102, 241, 0.16);
}

.dark .info-list div {
	border-bottom-color: #22262f;
}

.dark .live-chip {
	background: rgba(16, 185, 129, 0.12);
}

.dark .tone-indigo .kpi-icon { background: rgba(79, 70, 229, 0.16); }
.dark .tone-violet .kpi-icon { background: rgba(124, 58, 237, 0.16); }
.dark .tone-emerald .kpi-icon { background: rgba(5, 150, 105, 0.16); }
.dark .tone-amber .kpi-icon { background: rgba(217, 119, 6, 0.16); }

/* ========== Responsive ========== */
@media (max-width: 1200px) {
	.kpi-grid {
		grid-template-columns: repeat(2, minmax(0, 1fr));
	}
	.main-grid,
	.bottom-grid {
		grid-template-columns: minmax(0, 1fr);
	}
}

@media (max-width: 768px) {
	.dash-page {
		padding: 12px;
	}
	.hero {
		flex-direction: column;
		align-items: flex-start;
	}
	.hero-side {
		align-items: flex-start;
	}
	.resource-body {
		flex-direction: column;
		align-items: stretch;
	}
	.ring-wrap {
		flex: none;
	}
	.resource-foot {
		grid-template-columns: repeat(2, minmax(0, 1fr));
	}
}
</style>
