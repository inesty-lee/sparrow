<template>
	<el-container>
		<el-header class="log-header">
			<div class="log-filter">
				<div class="log-filter-row">
					<el-select v-model="query.logType" placeholder="日志类型" clearable style="width: 120px;">
						<el-option label="全部日志" value=""></el-option>
						<el-option label="操作日志" value="0"></el-option>
						<el-option label="登录日志" value="1"></el-option>
					</el-select>
					<el-input v-model="query.title" placeholder="日志标题" clearable style="width: 170px;"></el-input>
					<el-input v-model="query.operator" placeholder="操作用户" clearable style="width: 130px;"></el-input>
					<el-select v-model="query.operateType" placeholder="操作类型" clearable style="width: 120px;">
						<el-option label="其他" :value="0"></el-option>
						<el-option label="查询" :value="1"></el-option>
						<el-option label="新增" :value="2"></el-option>
						<el-option label="修改" :value="3"></el-option>
						<el-option label="删除" :value="4"></el-option>
						<el-option label="导出" :value="5"></el-option>
						<el-option label="导入" :value="6"></el-option>
						<el-option label="授权" :value="7"></el-option>
						<el-option label="登录" :value="8"></el-option>
						<el-option label="上传" :value="9"></el-option>
						<el-option label="下载" :value="10"></el-option>
					</el-select>
					<el-date-picker
						v-model="dateRange"
						type="datetimerange"
						value-format="YYYY-MM-DD HH:mm:ss"
						range-separator="至"
						start-placeholder="开始时间"
						end-placeholder="结束时间"
						style="width: 360px;">
					</el-date-picker>
					<el-button type="primary" @click="searchLog">查询</el-button>
					<el-button @click="resetQuery">重置</el-button>
					<el-button link type="primary" @click="advancedVisible = !advancedVisible">
						{{ advancedVisible ? '收起' : '展开' }}
					</el-button>
				</div>
				<div class="log-filter-row" v-show="advancedVisible">
					<el-input v-model="query.targetId" placeholder="目标ID" clearable style="width: 170px;"></el-input>
					<el-input v-model="query.moduleName" placeholder="模块（如 system-user）" clearable style="width: 190px;"></el-input>
					<el-select v-model="query.requestState" placeholder="请求状态" clearable style="width: 120px;">
						<el-option label="成功" :value="1"></el-option>
						<el-option label="失败" :value="0"></el-option>
					</el-select>
				</div>
			</div>
			<div class="log-actions">
				<el-button v-auth="'system:log:clear'" type="danger" @click="clearLog">清空日志</el-button>
				<el-button v-auth="'system:log:delete'" type="danger" @click="deleteSelectedLogs"
						   :disabled="!selectedLogs.length">批量删除</el-button>
			</div>
		</el-header>
		<el-main class="nopadding">
			<scTable ref="logTable" :apiObj="apiObj" :params="params" :page-size="20"
					 :page-sizes="[10, 20, 50, 100, 200]" stripe highlightCurrentRow @row-dblclick="showDetail"
					 @selection-change="handleSelectionChange">
				<el-table-column type="selection" width="50"></el-table-column>
				<el-table-column label="日志类型" width="100">
					<template #default="scope">
						<el-tag :type="scope.row.logType === '0' ? 'primary' : 'success'" size="small">
							{{ scope.row.logTypeName }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作用户" prop="operator" width="120"></el-table-column>
				<el-table-column label="模块" prop="moduleName" width="140" show-overflow-tooltip>
					<template #default="scope">
						<el-tag v-if="getModuleName(scope.row)" size="small">{{ getModuleName(scope.row) }}</el-tag>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="日志标题" prop="title" width="200" show-overflow-tooltip></el-table-column>
				<el-table-column label="请求URI" prop="requestUri" width="250" show-overflow-tooltip></el-table-column>
				<el-table-column label="请求方法" prop="requestMethod" width="100">
					<template #default="scope">
						<el-tag :type="getMethodTagType(scope.row.requestMethod)" size="small">
							{{ scope.row.requestMethod }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作类型" prop="operateTypeName" width="100">
					<template #default="scope">
						<el-tag :type="getOperateTypeTag(scope.row.operateType)" size="small">
							{{ scope.row.operateTypeName }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="目标ID" prop="targetId" width="120" show-overflow-tooltip>
					<template #default="scope">
						<span v-if="scope.row.targetId">{{ scope.row.targetId }}</span>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column label="请求状态" width="100">
					<template #default="scope">
						<el-tag v-if="scope.row.requestState === 1" type="success" size="small">成功</el-tag>
						<el-tag v-else type="danger" size="small">失败</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="客户端IP" prop="remoteAddr" width="140"></el-table-column>
				<el-table-column label="耗时(ms)" prop="costTime" width="110"></el-table-column>
				<el-table-column label="创建时间" prop="createTime" width="170"></el-table-column>
			</scTable>
		</el-main>

		<!-- 日志详情弹窗 -->
		<el-dialog v-model="detailVisible" title="日志详情" fullscreen destroy-on-close @opened="refreshCodeEditors">
			<el-descriptions :column="2" border v-if="currentLog">
				<el-descriptions-item label="日志ID">{{ currentLog.id }}</el-descriptions-item>
				<el-descriptions-item label="操作用户">{{ currentLog.operator }}</el-descriptions-item>
				<el-descriptions-item label="用户ID">{{ currentLog.operatorId }}</el-descriptions-item>
				<el-descriptions-item label="日志类型">{{ currentLog.logTypeName }}</el-descriptions-item>
				<el-descriptions-item label="模块名称" v-if="getModuleName(currentLog)">{{ getModuleName(currentLog) }}
				</el-descriptions-item>
				<el-descriptions-item label="操作类型">{{ currentLog.operateTypeName }}</el-descriptions-item>
				<el-descriptions-item label="目标类型" v-if="currentLog.targetType">{{ currentLog.targetType }}
				</el-descriptions-item>
				<el-descriptions-item label="目标ID" v-if="currentLog.targetId">{{ currentLog.targetId }}
				</el-descriptions-item>
				<el-descriptions-item label="请求状态">
					<el-tag :type="currentLog.requestState === 1 ? 'success' : 'danger'" size="small">
						{{ currentLog.requestStateName }}
					</el-tag>
				</el-descriptions-item>
				<el-descriptions-item label="耗时">{{ currentLog.costTime }}ms</el-descriptions-item>
				<el-descriptions-item label="日志标题" :span="2">{{ currentLog.title }}</el-descriptions-item>
				<el-descriptions-item label="请求URI" :span="2">{{ currentLog.requestUri }}</el-descriptions-item>
				<el-descriptions-item label="请求方法">{{ currentLog.requestMethod }}</el-descriptions-item>
				<el-descriptions-item label="客户端IP">{{ currentLog.remoteAddr }}</el-descriptions-item>
				<el-descriptions-item label="创建时间">{{ currentLog.createTime }}</el-descriptions-item>
				<el-descriptions-item label="类名" :span="2" v-if="currentLog.className">{{ currentLog.className }}
				</el-descriptions-item>
				<el-descriptions-item label="方法名" :span="2" v-if="currentLog.methodName">{{ currentLog.methodName }}
				</el-descriptions-item>
				<el-descriptions-item label="客户端标识" :span="2">{{ currentLog.userAgent }}</el-descriptions-item>
			</el-descriptions>
			<div class="log-code-block" v-if="isUpdateLog && changeItems.length">
				<div class="log-code-title">修改前后对比（黄色为变更字段）</div>
				<div v-for="(item, idx) in changeItems" :key="idx" class="diff-item">
					<div class="diff-item-title">{{ item.table }} / ID：{{ item.id }}</div>
					<div class="diff-panes">
						<div class="diff-pane">
							<div class="diff-pane-title">修改前</div>
							<pre class="diff-pre"><div v-for="(row, i) in item.rows" :key="i"
								:class="{ 'diff-changed': row.changed }">{{ row.before || ' ' }}</div></pre>
						</div>
						<div class="diff-pane">
							<div class="diff-pane-title">修改后</div>
							<pre class="diff-pre"><div v-for="(row, i) in item.rows" :key="i"
								:class="{ 'diff-changed': row.changed }">{{ row.after || ' ' }}</div></pre>
						</div>
					</div>
				</div>
			</div>
			<div class="log-code-block" v-if="isUpdateLog && !changeItems.length">
				<div class="log-code-title">修改前后对比</div>
				<div class="diff-empty">该操作未采集到修改前数据（批量状态更新等操作暂不支持比对）</div>
			</div>
			<div class="log-code-block" v-if="currentLog && currentLog.requestParams">
				<div class="log-code-title">请求参数</div>
				<scCodeEditor ref="requestParamsEditor" :model-value="formatJson(currentLog.requestParams)" mode="javascript" :read-only="true" :height="300" />
			</div>
			<div class="log-code-block" v-if="currentLog && currentLog.responseResult">
				<div class="log-code-title">响应结果</div>
				<scCodeEditor ref="responseResultEditor" :model-value="formatJson(currentLog.responseResult)" mode="javascript" :read-only="true" :height="260" />
			</div>
			<div class="log-code-block" v-if="currentLog && currentLog.exception">
				<div class="log-code-title">异常信息</div>
				<scCodeEditor ref="exceptionEditor" :model-value="currentLog.exception" mode="javascript" :read-only="true" :height="200" />
			</div>
		</el-dialog>
	</el-container>
</template>

<script>
import scCodeEditor from '@/components/scCodeEditor'

// 框架自动维护的审计字段不参与变更高亮，避免只改一个字段却满屏黄色
const NON_DIFF_KEYS = ['updateTime', 'updateBy', 'version']

export default {
	name: 'LogManagement',
	components: { scCodeEditor },
	data() {
		return {
			apiObj: this.$API.system.log.page,
			query: {
				logType: '',
				title: '',
				operator: '',
				targetId: '',
				moduleName: '',
				operateType: null,
				requestState: null
			},
			dateRange: [],
			// 高级查询条件（目标ID、模块、请求状态）默认收起
			advancedVisible: false,
			params: {},
			// 批量选择
			selectedLogs: [],
			// 详情弹窗
			detailVisible: false,
			currentLog: null
		}
	},
	computed: {
		// 修改类型日志（OperateType.UPDATE = 3）才展示前后对比
		isUpdateLog() {
			return this.currentLog && this.currentLog.operateType === 3
		},
		// 将修改前/修改后快照按字段对齐，逐字段比较并标记变更
		changeItems() {
			const beforeList = this.parseArray(this.currentLog && this.currentLog.beforeParams)
			const afterList = this.parseArray(this.currentLog && this.currentLog.afterParams)
			if (!beforeList.length) return []
			return beforeList.map((item, index) => {
				const afterItem = afterList[index] || {}
				return { table: item.table, id: item.id, rows: this.buildDiffRows(item.data, afterItem.data) }
			})
		}
	},
	methods: {
		// 解析快照 JSON 数组，解析失败返回空数组
		parseArray(value) {
			if (!value) return []
			try {
				const result = JSON.parse(value)
				return Array.isArray(result) ? result : []
			} catch (e) {
				return []
			}
		},
		// 按字段对齐修改前后数据：同一字段在两侧渲染在同一行，只高亮真正发生变化的字段
		buildDiffRows(beforeData, afterData) {
			const before = beforeData || {}
			const after = afterData || {}
			const keys = Array.from(new Set([...Object.keys(before), ...Object.keys(after)]))
			return keys.map(key => {
				const hasBefore = Object.prototype.hasOwnProperty.call(before, key)
				const hasAfter = Object.prototype.hasOwnProperty.call(after, key)
				const beforeValue = this.formatDiffValue(before[key])
				const afterValue = this.formatDiffValue(after[key])
				const changed = !NON_DIFF_KEYS.includes(key)
					&& (hasBefore !== hasAfter || beforeValue !== afterValue)
				return {
					changed,
					before: hasBefore ? `"${key}": ${beforeValue}` : '',
					after: hasAfter ? `"${key}": ${afterValue}` : ''
				}
			})
		},
		// 字段值格式化为 JSON 片段，保证 null、数字、布尔等类型展示一致
		formatDiffValue(value) {
			if (value === undefined) return 'null'
			try {
				return JSON.stringify(value)
			} catch (e) {
				return String(value)
			}
		},
		// 弹窗打开动画结束后刷新代码编辑器，否则 CodeMirror 会因初始化时容器不可见而显示空白
		refreshCodeEditors() {
			['requestParamsEditor', 'responseResultEditor', 'exceptionEditor'].forEach(ref => {
				const editor = this.$refs[ref]
				if (editor && editor.refresh) {
					editor.refresh()
				}
			})
		},
		// 请求参数/响应结果一般是 JSON，解析后格式化美化；非 JSON 原样展示
		formatJson(value) {
			if (!value) return ''
			try {
				const obj = typeof value === 'string' ? JSON.parse(value) : value
				return JSON.stringify(obj, null, 2)
			} catch (e) {
				return value
			}
		},
		// 搜索日志
		searchLog() {
			this.params = {...this.query}
			if (this.dateRange && this.dateRange.length === 2) {
				this.params.startTime = this.dateRange[0]
				this.params.endTime = this.dateRange[1]
			}
			this.$refs.logTable.reload(this.params)
		},
		// 重置查询
		resetQuery() {
			this.query = {
				logType: '',
				title: '',
				operator: '',
				targetId: '',
				moduleName: '',
				operateType: null,
				requestState: null
			}
			this.dateRange = []
			this.params = {}
			this.$refs.logTable.reload({})
		},
		// 清空日志
		clearLog() {
			this.$confirm('此操作将清空30天之前的日志，是否继续？', '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				try {
					let res = await this.$API.system.log.clear.delete({days: 30, logType: this.query.logType})
					if (res.code === 200) {
						this.$message.success('清空成功')
						this.$refs.logTable.refresh()
					} else {
						this.$message.error(res.message || '清空失败')
					}
				} catch (error) {
					this.$message.error('清空失败')
				}
			}).catch(() => {
			})
		},
		// 批量选择变化
		handleSelectionChange(selection) {
			this.selectedLogs = selection
		},
		// 批量删除日志
		deleteSelectedLogs() {
			if (!this.selectedLogs.length) {
				this.$message.warning('请先选择要删除的日志')
				return
			}

			this.$confirm(`确定要删除选中的 ${this.selectedLogs.length} 条日志吗？`, '提示', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning'
			}).then(async () => {
				try {
					const ids = this.selectedLogs.map(log => log.id)
					let res = await this.$API.system.log.deleteBatch.delete(ids)
					if (res.code === 200) {
						this.$message.success('删除成功')
						this.selectedLogs = []
						this.$refs.logTable.refresh()
					} else {
						this.$message.error(res.message || '删除失败')
					}
				} catch (error) {
					this.$message.error('删除失败')
				}
			}).catch(() => {
			})
		},
		// 显示详情：先用列表数据渲染，再拉取详情补全修改前后快照等大字段
		async showDetail(row) {
			this.currentLog = row
			this.detailVisible = true
			try {
				const res = await this.$API.system.log.detail.get(row.id)
				if (res.code === 200 && res.data) {
					this.currentLog = res.data
				}
			} catch (e) {
				// 详情拉取失败不影响查看列表已有信息
			}
		},
		// 模块名称展示：历史日志只存了模块，这里用 模块-目标类型 补全，如 system-user
		getModuleName(row) {
			if (!row) return ''
			const moduleName = row.moduleName || ''
			if (!moduleName) return row.targetType || ''
			if (moduleName.includes('-')) return moduleName
			return row.targetType ? `${moduleName}-${row.targetType}` : moduleName
		},
		// 获取请求方法标签类型
		getMethodTagType(method) {
			const map = {
				'GET': 'success',
				'POST': 'primary',
				'PUT': 'warning',
				'DELETE': 'danger'
			}
			return map[method] || 'info'
		},
		// 获取操作类型标签
		getOperateTypeTag(type) {
			const map = {
				0: 'info',     // 其他
				1: '',         // 查询
				2: 'success',  // 新增
				3: 'warning',  // 修改
				4: 'danger',   // 删除
				5: 'primary',  // 导出
				6: 'primary',  // 导入
				7: 'warning',  // 授权
				8: 'success',  // 登录
				9: 'primary',  // 上传
				10: 'primary'  // 下载
			}
			return map[type] || 'info'
		}
	}
}
</script>

<style scoped>
/* 查询条件较多，主条件一行展示，其余条件点击“展开”后再显示 */
.log-header {
	height: auto;
	align-items: flex-start;
}

.log-filter {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 10px;
}

.log-filter-row {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 10px;
}

.log-actions {
	display: flex;
	align-items: center;
	gap: 10px;
	margin-left: 16px;
}

.log-code-block {
	margin-top: 16px;
}

.log-code-title {
	margin-bottom: 8px;
	font-size: 14px;
	font-weight: 600;
	color: var(--el-text-color-primary);
}

.diff-item + .diff-item {
	margin-top: 16px;
}

.diff-item-title {
	margin-bottom: 6px;
	font-size: 13px;
	color: var(--el-text-color-secondary);
}

.diff-panes {
	display: flex;
	gap: 12px;
}

.diff-pane {
	flex: 1;
	min-width: 0;
	border: 1px solid var(--el-border-color);
	border-radius: 4px;
	overflow: hidden;
}

.diff-pane-title {
	padding: 6px 10px;
	font-size: 13px;
	font-weight: 600;
	background: var(--el-fill-color-light);
}

.diff-pre {
	margin: 0;
	padding: 8px 10px;
	max-height: 360px;
	overflow: auto;
	font-family: Consolas, Monaco, monospace;
	font-size: 13px;
	line-height: 1.6;
	white-space: pre;
}

.diff-pre .diff-changed {
	background: #fff3cd;
}

.diff-empty {
	padding: 12px;
	color: var(--el-text-color-secondary);
	background: var(--el-fill-color-light);
	border-radius: 4px;
}
</style>
