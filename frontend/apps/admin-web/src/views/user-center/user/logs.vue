<template>
	<el-card shadow="never" header="我的操作记录">
		<el-container>
			<el-header>
				<div class="left-panel">
				</div>
				<div class="right-panel">
					<div class="right-panel-search">
						<el-input class="input250" v-model="list.params.title" placeholder="操作标题" clearable @clear="clearSearch('title')"></el-input>
						<el-select v-model="list.params.logType" placeholder="日志类型" clearable style="width: 120px; margin-right: 10px;" @change="search">
							<el-option label="操作日志" value="0"></el-option>
							<el-option label="登录日志" value="1"></el-option>
						</el-select>
						<el-select v-model="list.params.requestState" placeholder="请求状态" clearable style="width: 120px; margin-right: 10px;" @change="search">
							<el-option label="成功" :value="1"></el-option>
							<el-option label="失败" :value="0"></el-option>
						</el-select>
						<el-button type="primary" @click="search">
							<el-icon><el-icon-search/></el-icon>
						</el-button>
					</div>
				</div>
			</el-header>
			<el-main class="nopadding">
				<scTable ref="table" :apiObj="list.apiObj" :params="list.params" row-key="id" stripe>
					<el-table-column label="操作标题" prop="title" min-width="200"></el-table-column>
					<el-table-column label="日志类型" prop="logTypeName" align="center" width="100">
						<template #default="{row}">
							<el-tag v-if="row.logType === '1'" type="warning" size="small">登录日志</el-tag>
							<el-tag v-else type="info" size="small">操作日志</el-tag>
						</template>
					</el-table-column>
					<el-table-column label="操作类型" prop="operateTypeName" align="center" width="100">
						<template #default="{row}">
							<el-tag v-if="row.operateTypeName" size="small">{{ row.operateTypeName }}</el-tag>
						</template>
					</el-table-column>
					<el-table-column label="状态" prop="requestStateName" align="center" width="80">
						<template #default="{row}">
							<el-tag v-if="row.requestState === 1" type="success" size="small">成功</el-tag>
							<el-tag v-else type="danger" size="small">失败</el-tag>
						</template>
					</el-table-column>
					<el-table-column label="耗时(ms)" prop="costTime" align="center" width="90"></el-table-column>
					<el-table-column label="IP" prop="remoteAddr" align="center" width="130"></el-table-column>
					<el-table-column label="客户端" prop="userAgent" align="center" min-width="260" show-overflow-tooltip></el-table-column>
					<el-table-column label="操作时间" prop="createTime" width="170">
						<template #default="{row}">
							<span v-time="row.createTime" format="yyyy-MM-dd hh:mm:ss"></span>
						</template>
					</el-table-column>
				</scTable>
			</el-main>
		</el-container>
	</el-card>
</template>

<script>
import listMix from '@/mixins/listMix'

export default {
	mixins: [listMix],
	data() {
		let userInfo = this.$TOOL.data.get('USER_INFO')
		return {
			list: {
				apiObj: this.$API.system.log.page,
				params: {
					operatorId: userInfo && userInfo.userId ? userInfo.userId : -1,
					title: '',
					logType: null,
					requestState: null
				},
			},
		}
	}
}
</script>

<style>
</style>
