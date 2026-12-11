<template>
	<el-main>
		<!-- 系统公告 -->
		<el-alert
			title="欢迎使用 Clean Admin 管理系统"
			type="success"
			style="margin-bottom:20px;"
			show-icon
			description="系统持续更新中，为您提供更优质的管理体验">
		</el-alert>

		<el-row :gutter="15">
			<!-- 统计卡片 -->
			<el-col :lg="6" :md="12" :sm="24">
				<el-card shadow="hover" class="stat-card">
					<div class="stat-content">
						<div class="stat-icon bg-primary">
							<el-icon><el-icon-user /></el-icon>
						</div>
						<div class="stat-info">
							<div class="stat-number">{{ statistics.users.toLocaleString() }}</div>
							<div class="stat-label">用户总数</div>
						</div>
					</div>
				</el-card>
			</el-col>

			<el-col :lg="6" :md="12" :sm="24">
				<el-card shadow="hover" class="stat-card">
					<div class="stat-content">
						<div class="stat-icon bg-success">
							<el-icon><el-icon-office-building /></el-icon>
						</div>
						<div class="stat-info">
							<div class="stat-number">{{ statistics.departments }}</div>
							<div class="stat-label">部门数量</div>
						</div>
					</div>
				</el-card>
			</el-col>

			<el-col :lg="6" :md="12" :sm="24">
				<el-card shadow="hover" class="stat-card">
					<div class="stat-content">
						<div class="stat-icon bg-warning">
							<el-icon><el-icon-tickets /></el-icon>
						</div>
						<div class="stat-info">
							<div class="stat-number">{{ statistics.pendingTasks }}</div>
							<div class="stat-label">待办事项</div>
						</div>
					</div>
				</el-card>
			</el-col>

			<el-col :lg="6" :md="12" :sm="24">
				<el-card shadow="hover" class="stat-card">
					<div class="stat-content">
						<div class="stat-icon bg-danger">
							<el-icon><el-icon-data-line /></el-icon>
						</div>
						<div class="stat-info">
							<div class="stat-number">{{ statistics.systemHealth }}</div>
							<div class="stat-label">系统健康度</div>
						</div>
					</div>
				</el-card>
			</el-col>

			<!-- 快捷操作区 -->
			<el-col :lg="16">
				<el-card shadow="never" header="我的常用">
					<myapp></myapp>
				</el-card>

				<!-- 最新动态 -->
				<el-card shadow="never" header="最新动态" style="margin-top: 15px;">
					<div class="timeline">
						<div class="timeline-item" v-for="activity in recentActivities" :key="activity.id">
							<div class="timeline-dot" :class="'bg-' + activity.type"></div>
							<div class="timeline-content">
								<div class="timeline-title">{{ activity.title }}</div>
								<div class="timeline-desc">{{ activity.description }}</div>
								<div class="timeline-time">{{ activity.time }}</div>
							</div>
						</div>
					</div>
				</el-card>
			</el-col>

			<!-- 右侧信息区 -->
			<el-col :lg="8">
				<!-- 系统信息 -->
				<el-card shadow="never" header="系统信息">
					<div class="system-info">
						<div class="info-item">
							<span class="info-label">系统版本:</span>
							<span class="info-value">{{ systemInfo.version }}</span>
						</div>
						<div class="info-item">
							<span class="info-label">运行环境:</span>
							<span class="info-value">{{ systemInfo.environment }}</span>
						</div>
						<div class="info-item">
							<span class="info-label">数据库:</span>
							<span class="info-value">{{ systemInfo.database }}</span>
						</div>
						<div class="info-item">
							<span class="info-label">在线用户:</span>
							<span class="info-value">{{ systemInfo.onlineUsers }}人</span>
						</div>
						<div class="info-item">
							<span class="info-label">今日访问:</span>
							<span class="info-value">{{ systemInfo.todayVisits.toLocaleString() }}次</span>
						</div>
					</div>
				</el-card>

				<!-- 快捷链接 -->
				<el-card shadow="never" header="快捷链接" style="margin-top: 15px;">
					<div class="quick-links">
						<el-link type="primary" icon="el-icon-document" href="javascript:void(0)">
							帮助文档
						</el-link>
						<el-link type="success" icon="el-icon-setting" href="javascript:void(0)" style="margin-left: 15px;">
							系统设置
						</el-link>
						<el-link type="warning" icon="el-icon-bell" href="javascript:void(0)" style="margin-left: 15px; margin-top: 10px; display: block;">
							消息通知
						</el-link>
						<el-link type="danger" icon="el-icon-warning" href="javascript:void(0)" style="margin-left: 15px; margin-top: 10px; display: block;">
							系统监控
						</el-link>
					</div>
				</el-card>

				<!-- 天气信息 -->
				<el-card shadow="never" header="天气信息" style="margin-top: 15px;">
					<div class="weather-info">
						<div class="weather-main">
							<div class="weather-temp">{{ weather.temperature }}</div>
							<div class="weather-status">{{ weather.status }}</div>
							<div class="weather-location">{{ weather.location }}</div>
						</div>
						<div class="weather-details">
							<div class="weather-item">
								<span>湿度: {{ weather.humidity }}</span>
							</div>
							<div class="weather-item">
								<span>风力: {{ weather.wind }}</span>
							</div>
							<div class="weather-item">
								<span>空气质量: {{ weather.airQuality }}</span>
							</div>
						</div>
					</div>
				</el-card>
			</el-col>
		</el-row>
	</el-main>
</template>
<script>
import myapp from './components/myapp';
import {homeDemoData} from './data.js';

export default {
		components: {
			myapp
		},
		data() {
			return {
				statistics: homeDemoData.statistics,
				recentActivities: homeDemoData.recentActivities,
				systemInfo: homeDemoData.systemInfo,
				weather: homeDemoData.weather
			}
		},
		mounted(){
			this.$emit('on-mounted')
		},
		methods: {
			// 可以在这里添加交互方法
		}
	}
</script>

<style scoped>
/* 统计卡片样式 */
.stat-card {
	border-radius: 8px;
	transition: all 0.3s ease;
}

.stat-card:hover {
	transform: translateY(-5px);
	box-shadow: 0 10px 20px rgba(0,0,0,0.1);
}

.stat-content {
	display: flex;
	align-items: center;
}

.stat-icon {
	width: 60px;
	height: 60px;
	border-radius: 12px;
	display: flex;
	align-items: center;
	justify-content: center;
	margin-right: 15px;
}

.stat-icon i {
	font-size: 24px;
	color: white;
}

.bg-primary {
	background: linear-gradient(135deg, #409eff, #66b1ff);
}

.bg-success {
	background: linear-gradient(135deg, #67c23a, #85ce61);
}

.bg-warning {
	background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.bg-danger {
	background: linear-gradient(135deg, #f56c6c, #f78989);
}

.stat-info {
	flex: 1;
}

.stat-number {
	font-size: 24px;
	font-weight: bold;
	color: #303133;
	margin-bottom: 5px;
}

.stat-label {
	font-size: 14px;
	color: #909399;
}

/* 时间线样式 */
.timeline {
	position: relative;
	padding-left: 20px;
}

.timeline::before {
	content: '';
	position: absolute;
	left: 8px;
	top: 0;
	bottom: 0;
	width: 2px;
	background: #e4e7ed;
}

.timeline-item {
	position: relative;
	margin-bottom: 20px;
	display: flex;
	align-items: flex-start;
}

.timeline-dot {
	width: 16px;
	height: 16px;
	border-radius: 50%;
	position: absolute;
	left: -28px;
	top: 4px;
	z-index: 1;
}

.timeline-content {
	flex: 1;
	padding-left: 15px;
}

.timeline-title {
	font-size: 14px;
	font-weight: 500;
	color: #303133;
	margin-bottom: 5px;
}

.timeline-desc {
	font-size: 12px;
	color: #909399;
	margin-bottom: 3px;
}

.timeline-time {
	font-size: 12px;
	color: #c0c4cc;
}

/* 系统信息样式 */
.system-info {
	padding: 10px 0;
}

.info-item {
	display: flex;
	justify-content: space-between;
	margin-bottom: 12px;
	padding-bottom: 12px;
	border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
	border-bottom: none;
	margin-bottom: 0;
	padding-bottom: 0;
}

.info-label {
	font-size: 14px;
	color: #606266;
}

.info-value {
	font-size: 14px;
	color: #303133;
	font-weight: 500;
}

/* 快捷链接样式 */
.quick-links {
	padding: 10px 0;
}

/* 天气信息样式 */
.weather-info {
	padding: 10px 0;
}

.weather-main {
	text-align: center;
	margin-bottom: 15px;
	padding-bottom: 15px;
	border-bottom: 1px solid #f0f0f0;
}

.weather-temp {
	font-size: 32px;
	font-weight: bold;
	color: #303133;
	margin-bottom: 5px;
}

.weather-status {
	font-size: 16px;
	color: #606266;
	margin-bottom: 5px;
}

.weather-location {
	font-size: 14px;
	color: #909399;
}

.weather-details {
	display: flex;
	justify-content: space-around;
}

.weather-item {
	text-align: center;
}

.weather-item span {
	font-size: 12px;
	color: #606266;
}

/* 响应式调整 */
@media (max-width: 768px) {
	.stat-content {
		flex-direction: column;
		text-align: center;
	}

	.stat-icon {
		margin-right: 0;
		margin-bottom: 10px;
	}

	.timeline {
		padding-left: 15px;
	}

	.timeline-dot {
		left: -23px;
	}
}
</style>
