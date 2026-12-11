<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-tag type="success" effect="plain">
					<el-icon style="vertical-align: -2px;"><Monitor /></el-icon>
					{{ instance.host }}:{{ instance.pid }} · {{ instance.jvm }}
				</el-tag>
				<span class="refresh-tip">最后刷新：{{ lastRefresh || '—' }}（每 {{ intervalSec }}s 自动刷新）</span>
			</div>
			<div class="right-panel">
				<el-switch v-model="autoRefresh" active-text="自动刷新" style="margin-right: 12px;"></el-switch>
				<el-button type="primary" icon="el-icon-refresh" :loading="loading" @click="load">刷新</el-button>
			</div>
		</el-header>

		<el-main class="nopadding">
			<div class="monitor-body">
				<!-- 指标卡片 -->
				<el-row :gutter="12">
					<el-col :span="6" v-for="card in cards" :key="card.label">
						<div class="stat-card">
							<div class="stat-label">{{ card.label }}</div>
							<div class="stat-value">
								{{ card.value }}<span class="stat-unit">{{ card.unit }}</span>
							</div>
							<el-progress
								v-if="card.percent !== null"
								:percentage="Math.min(card.percent, 100)"
								:stroke-width="4"
								:show-text="false"
								:status="card.percent > 85 ? 'exception' : (card.percent > 60 ? 'warning' : 'success')"
							/>
							<div v-if="card.sub" class="stat-sub">{{ card.sub }}</div>
						</div>
					</el-col>
				</el-row>

				<!-- 趋势与 Top 接口 -->
				<el-row :gutter="12" style="margin-top: 12px;">
					<el-col :span="14">
						<el-card shadow="never">
							<template #header>
								<span class="card-title">堆内存 / 线程 / QPS 趋势（本次打开页面起的采样）</span>
							</template>
							<div ref="trendChart" style="height: 300px;"></div>
						</el-card>
					</el-col>
					<el-col :span="10">
						<el-card shadow="never">
							<template #header>
								<span class="card-title">请求量 Top {{ http.top ? http.top.length : 0 }} 接口</span>
							</template>
							<el-table :data="http.top || []" size="small" max-height="300">
								<el-table-column label="接口" min-width="180" show-overflow-tooltip>
									<template #default="scope">
										<span class="api-method">{{ scope.row.method }}</span>
										{{ scope.row.uri }}
									</template>
								</el-table-column>
								<el-table-column label="次数" prop="count" width="80" align="right"></el-table-column>
								<el-table-column label="平均耗时" width="100" align="right">
									<template #default="scope">{{ scope.row.avgMs }} ms</template>
								</el-table-column>
								<el-table-column label="最大耗时" width="100" align="right">
									<template #default="scope">{{ scope.row.maxMs }} ms</template>
								</el-table-column>
							</el-table>
						</el-card>
					</el-col>
				</el-row>

				<!-- 实例与运行时信息 -->
				<el-row :gutter="12" style="margin-top: 12px;">
					<el-col :span="12">
						<el-card shadow="never">
							<template #header><span class="card-title">实例信息</span></template>
							<el-descriptions :column="2" size="small" border>
								<el-descriptions-item label="主机">{{ instance.host }}</el-descriptions-item>
								<el-descriptions-item label="PID">{{ instance.pid }}</el-descriptions-item>
								<el-descriptions-item label="操作系统">{{ instance.os }}</el-descriptions-item>
								<el-descriptions-item label="架构">{{ instance.arch }}</el-descriptions-item>
								<el-descriptions-item label="JVM">{{ instance.jvm }}</el-descriptions-item>
								<el-descriptions-item label="CPU 核数">{{ instance.cpuCores }}</el-descriptions-item>
								<el-descriptions-item label="启动时间">{{ instance.startTime }}</el-descriptions-item>
								<el-descriptions-item label="已运行">{{ formatUptime(instance.uptimeSeconds) }}</el-descriptions-item>
							</el-descriptions>
						</el-card>
					</el-col>
					<el-col :span="12">
						<el-card shadow="never">
							<template #header><span class="card-title">资源明细</span></template>
							<el-descriptions :column="2" size="small" border>
								<el-descriptions-item label="堆内存">{{ memory.heapUsed }} / {{ memory.heapMax }} MB</el-descriptions-item>
								<el-descriptions-item label="非堆内存">{{ memory.nonHeapUsed }} MB</el-descriptions-item>
								<el-descriptions-item label="线程数">{{ threads.live }}（峰值 {{ threads.peak }}）</el-descriptions-item>
								<el-descriptions-item label="守护线程">{{ threads.daemon }}</el-descriptions-item>
								<el-descriptions-item label="GC 次数">{{ gc.pauseCount }}</el-descriptions-item>
								<el-descriptions-item label="GC 总耗时">{{ gc.pauseTotalMs }} ms</el-descriptions-item>
								<el-descriptions-item label="已加载类">{{ classes.loaded }}</el-descriptions-item>
								<el-descriptions-item label="磁盘路径">{{ disk.path }}</el-descriptions-item>
							</el-descriptions>
						</el-card>
					</el-col>
				</el-row>
			</div>
		</el-main>
	</el-container>
</template>

<script>
import * as echarts from 'echarts'
import { Monitor } from '@element-plus/icons-vue'

export default {
	name: 'SysMonitor',
	components: { Monitor },
	data() {
		return {
			loading: false,
			autoRefresh: true,
			intervalSec: 10,
			lastRefresh: '',
			timer: null,
			chart: null,
			// 后端返回的原始数据
			instance: {},
			cpu: {},
			memory: {},
			threads: {},
			classes: {},
			gc: {},
			disk: {},
			db: {},
			http: {},
			// 趋势采样（前端累积，最多 60 个点）
			samples: { time: [], heap: [], threads: [], qps: [] },
			lastTotalRequests: null
		}
	},
	computed: {
		cards() {
			return [
				{
					label: '堆内存', value: this.memory.heapUsed, unit: 'MB',
					percent: this.memory.usagePercent,
					sub: `上限 ${this.memory.heapMax} MB · 已用 ${this.memory.usagePercent}%`
				},
				{
					label: 'CPU 使用率', value: this.cpu.systemUsage, unit: '%',
					percent: this.cpu.systemUsage,
					sub: `进程 ${this.cpu.processUsage}% · 负载 ${this.cpu.loadAverage === null || this.cpu.loadAverage === undefined ? '—' : this.cpu.loadAverage}`
				},
				{
					label: '数据库连接池', value: `${this.db.active ?? 0}/${this.db.max ?? 0}`, unit: '',
					percent: this.db.usagePercent,
					sub: `空闲 ${this.db.idle ?? 0} · 等待 ${this.db.pending ?? 0}`
				},
				{
					label: '请求总数', value: this.http.totalRequests ?? 0, unit: '',
					percent: null,
					sub: `错误 ${this.http.errorRequests ?? 0} · 平均 ${this.http.avgMs ?? 0} ms · 最大 ${this.http.maxMs ?? 0} ms`
				}
			]
		}
	},
	watch: {
		autoRefresh(val) {
			if (val) {
				this.startTimer()
			} else {
				this.stopTimer()
			}
		}
	},
	async mounted() {
		await this.load()
		this.initChart()
		this.startTimer()
	},
	beforeUnmount() {
		this.stopTimer()
		if (this.chart) {
			this.chart.dispose()
			this.chart = null
		}
	},
	methods: {
		async load() {
			this.loading = true
			try {
				const res = await this.$API.system.monitor.overview.get()
				const d = res.data || {}
				this.instance = d.instance || {}
				this.cpu = d.cpu || {}
				this.memory = d.memory || {}
				this.threads = d.threads || {}
				this.classes = d.classes || {}
				this.gc = d.gc || {}
				this.disk = d.disk || {}
				this.db = d.db || {}
				this.http = d.http || {}
				this.lastRefresh = this.nowText()
				this.collectSample()
				this.renderChart()
			} catch (e) {
				this.$message.error(e?.message || '获取监控数据失败')
			} finally {
				this.loading = false
			}
		},
		/** 采样一个趋势点（QPS 由请求总数增量与间隔计算；后端 Long 序列化为字符串，这里统一转数字） */
		collectSample() {
			const total = Number(this.http.totalRequests ?? 0)
			let qps = 0
			if (this.lastTotalRequests !== null) {
				qps = Math.max(0, Math.round((total - this.lastTotalRequests) / this.intervalSec * 100) / 100)
			}
			this.lastTotalRequests = total
			this.samples.time.push(this.nowTime())
			this.samples.heap.push(Number(this.memory.heapUsed ?? 0))
			this.samples.threads.push(Number(this.threads.live ?? 0))
			this.samples.qps.push(qps)
			const MAX = 60
			Object.keys(this.samples).forEach(k => {
				if (this.samples[k].length > MAX) {
					this.samples[k] = this.samples[k].slice(-MAX)
				}
			})
		},
		initChart() {
			if (this.$refs.trendChart) {
				this.chart = echarts.init(this.$refs.trendChart)
				this.renderChart()
			}
		},
		renderChart() {
			if (!this.chart) {
				return
			}
			this.chart.setOption({
				tooltip: { trigger: 'axis' },
				legend: { data: ['堆内存(MB)', '活跃线程', 'QPS'], top: 0, right: 10 },
				grid: { left: 56, right: 56, top: 64, bottom: 32 },
				xAxis: { type: 'category', data: this.samples.time, boundaryGap: false },
				yAxis: [
					{ type: 'value', name: 'MB / 个', nameGap: 16 },
					{ type: 'value', name: 'QPS', nameGap: 16, splitLine: { show: false } }
				],
				series: [
					{ name: '堆内存(MB)', type: 'line', smooth: true, showSymbol: false, areaStyle: { opacity: 0.12 }, data: this.samples.heap },
					{ name: '活跃线程', type: 'line', smooth: true, showSymbol: false, data: this.samples.threads },
					{ name: 'QPS', type: 'line', smooth: true, showSymbol: false, yAxisIndex: 1, data: this.samples.qps }
				]
			})
		},
		startTimer() {
			this.stopTimer()
			this.timer = setInterval(() => this.load(), this.intervalSec * 1000)
		},
		stopTimer() {
			if (this.timer) {
				clearInterval(this.timer)
				this.timer = null
			}
		},
		nowText() {
			const d = new Date()
			const pad = n => String(n).padStart(2, '0')
			return `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
		},
		nowTime() {
			return this.nowText()
		},
		formatUptime(seconds) {
			if (!seconds && seconds !== 0) {
				return '—'
			}
			const d = Math.floor(seconds / 86400)
			const h = Math.floor((seconds % 86400) / 3600)
			const m = Math.floor((seconds % 3600) / 60)
			if (d > 0) {
				return `${d} 天 ${h} 小时`
			}
			if (h > 0) {
				return `${h} 小时 ${m} 分`
			}
			return `${m} 分钟`
		}
	}
}
</script>

<style scoped>
.refresh-tip {
	margin-left: 12px;
	font-size: 12px;
	color: #8a8f99;
}

.monitor-body {
	padding: 12px;
}

.stat-card {
	background: #fff;
	border: 1px solid #eef0f3;
	border-radius: 10px;
	padding: 14px 16px;
}

.stat-label {
	font-size: 13px;
	color: #8a8f99;
}

.stat-value {
	font-size: 24px;
	font-weight: 600;
	color: #17181c;
	margin: 6px 0 8px;
}

.stat-unit {
	font-size: 13px;
	font-weight: 400;
	color: #8a8f99;
	margin-left: 4px;
}

.stat-sub {
	font-size: 12px;
	color: #a0a4ad;
	margin-top: 6px;
}

.card-title {
	font-size: 14px;
	font-weight: 600;
	color: #17181c;
}

.api-method {
	display: inline-block;
	min-width: 46px;
	color: #6366f1;
	font-weight: 600;
	font-size: 12px;
	margin-right: 4px;
}

/* 暗黑模式 */
.dark .stat-card {
	background: #1d2027;
	border-color: #2a2e37;
}

.dark .stat-value {
	color: #e7e9ee;
}
</style>
