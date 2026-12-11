<template>
	<el-container>
		<el-header>
			<div class="left-panel">
				<el-tabs v-model="activeTab" @tab-change="handleTabChange">
					<el-tab-pane label="待办" name="todo">
						<template #label>
							<span>待办 <el-badge v-if="todoCount > 0" :value="todoCount" type="warning" /></span>
						</template>
					</el-tab-pane>
					<el-tab-pane label="已办" name="done"></el-tab-pane>
					<el-tab-pane label="异步任务" name="task"></el-tab-pane>
				</el-tabs>
			</div>
		</el-header>
		<el-main class="nopadding">
			<div v-show="activeTab === 'todo'" class="tab-content">
				<todo-list ref="todoRef" @count-change="handleTodoCountChange" />
			</div>
			<div v-show="activeTab === 'done'" class="tab-content">
				<done-list ref="doneRef" />
			</div>
			<div v-show="activeTab === 'task'" class="tab-content">
				<task-list ref="taskRef" />
			</div>
		</el-main>
	</el-container>
</template>

<script>
import {defineAsyncComponent} from 'vue'

const TodoList = defineAsyncComponent(() => import('./components/TodoList.vue'))
const DoneList = defineAsyncComponent(() => import('./components/DoneList.vue'))
const TaskList = defineAsyncComponent(() => import('./components/TaskList.vue'))

export default {
	name: 'TodoCenter',
	components: {
		TodoList,
		DoneList,
		TaskList
	},
	data() {
		return {
			activeTab: 'todo',
			todoCount: 0
		}
	},
	mounted() {
		this.loadTodoCount()
	},
	methods: {
		async loadTodoCount() {
			try {
				const res = await this.$API.system.todo.count.get()
				this.todoCount = res.data || 0
			} catch (e) {
				console.warn('加载待办数量失败', e)
			}
		},
		handleTabChange(tab) {
			this.$nextTick(() => {
				if (tab === 'todo' && this.$refs.todoRef) {
					this.$refs.todoRef.refresh()
				} else if (tab === 'done' && this.$refs.doneRef) {
					this.$refs.doneRef.refresh()
				} else if (tab === 'task' && this.$refs.taskRef) {
					this.$refs.taskRef.refresh()
				}
			})
		},
		handleTodoCountChange(count) {
			this.todoCount = count
		}
	}
}
</script>

<style scoped>
.left-panel {
	display: flex;
	align-items: center;
}
.tab-content {
	height: 100%;
}
:deep(.el-tabs__header) {
	margin: 0;
}
:deep(.el-tabs__nav-wrap::after) {
	display: none;
}
</style>
