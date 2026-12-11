<template>
	<div class="user-bar">
		<div class="panel-item hidden-sm-and-down" @click="search">
			<el-icon><el-icon-search /></el-icon>
		</div>
		<div class="screen panel-item hidden-sm-and-down" @click="screen">
			<el-icon><el-icon-full-screen /></el-icon>
		</div>
		<div class="todo panel-item" @click="showTodo">
			<el-badge :hidden="todoCount==0" :value="todoCount" class="badge" type="warning">
				<el-icon style="margin-top: 3px;"><el-icon-sort /></el-icon>
			</el-badge>
			<el-drawer title="任务中心" v-model="todoVisible" :size="450" append-to-body destroy-on-close>
				<el-container>
					<el-main class="nopadding">
						<el-scrollbar>
							<ul class="todo-list">
								<li v-for="item in todoList" :key="item.id">
									<a href="javascript:;" @click="handleTodoAction(item)">
										<div class="todo-list__icon">
											<el-tag v-if="item.todoType === 'approval'" type="warning" size="small">审批</el-tag>
											<el-tag v-else-if="item.todoType === 'task'" type="info" size="small">任务</el-tag>
										</div>
										<div class="todo-list__main">
											<h2>{{item.title}}</h2>
											<p>{{item.summary}}</p>
										</div>
										<div class="todo-list__time">
											<p><span v-time="item.createTime" format="MM-dd hh:mm"></span></p>
										</div>
									</a>
								</li>
								<el-empty v-if="todoList.length==0" description="暂无待办事项" :image-size="100"></el-empty>
							</ul>
						</el-scrollbar>
					</el-main>
					<el-footer>
						<el-button type="primary" @click="goTodoCenter">更多</el-button>
					</el-footer>
				</el-container>
			</el-drawer>
		</div>
		<div class="msg panel-item" @click="showMsg">
			<el-badge :hidden="msgList.length==0" :value="msgList.length" class="badge" type="danger">
				<el-icon style="margin-top: 3px;"><el-icon-chat-dot-round /></el-icon>
			</el-badge>
			<el-drawer title="新消息" v-model="msg" :size="400" append-to-body destroy-on-close>
				<el-container>
					<el-main class="nopadding">
						<el-scrollbar>
							<ul class="msg-list">
								<li v-for="item in msgList" v-bind:key="item.id">
									<a href="javascript:;" @click.stop="showDetail(item.id)">
										<div class="msg-list__icon">
											<el-badge is-dot type="danger">
												<el-avatar :size="40" :src="item.avatar"></el-avatar>
											</el-badge>
										</div>
										<div class="msg-list__main">
											<h2>{{item.title}}</h2>
											<div class="message-content" v-html="item.remark"></div>
										</div>
										<div class="msg-list__time">
											<p><span v-time="item.ctime" format="MM-dd hh:mm"></span></p>
										</div>
									</a>
								</li>
								<el-empty v-if="msgList.length===0" description="暂无新消息" :image-size="100"></el-empty>
							</ul>
						</el-scrollbar>
					</el-main>
					<el-footer>
						<el-button type="primary" @click="message">消息中心</el-button>
						<el-button @click="markRead">全部设为已读</el-button>
					</el-footer>
				</el-container>
			</el-drawer>
		</div>
		<div class="dept-switch panel-item" v-if="deptList.length > 1">
			<el-dropdown @command="switchDept">
				<span class="el-dropdown-link">
					<el-icon><el-icon-office-building /></el-icon>
					<span class="dept-name">{{ currentDeptName || '请选择部门' }}</span>
					<el-icon class="el-icon--right"><el-icon-arrow-down /></el-icon>
				</span>
				<template #dropdown>
					<el-dropdown-menu>
						<el-dropdown-item
							v-for="dept in deptList"
							:key="dept.id"
							:command="dept.id"
							:class="{ 'is-active': dept.id === currentDeptId }"
						>
							{{ dept.deptName }}
						</el-dropdown-item>
					</el-dropdown-menu>
				</template>
			</el-dropdown>
		</div>
		<div class="setting panel-item" title="布局设置" @click="openSetting">
			<el-icon><el-icon-brush-filled /></el-icon>
		</div>
		<el-dropdown class="user panel-item" placement="bottom-end" trigger="click" @command="handleUser">
			<div class="user-avatar">
				<el-avatar :size="30">
					<template v-if="avatar">
						<img :src="$TOOL.file.viewFile(avatar)" />
					</template>
					<template v-else>
						{{ name ? name.charAt(0) : 'U' }}
					</template>
				</el-avatar>
				<label><el-tag type="primary" round>{{ name }}</el-tag> ({{loginName}})</label>
				<el-icon class="el-icon--right"><el-icon-arrow-down /></el-icon>
			</div>
			<template #dropdown>
				<el-dropdown-menu>
					<el-dropdown-item command="uc">帐号信息</el-dropdown-item>
					<el-dropdown-item command="clearCache">清除缓存</el-dropdown-item>
					<el-dropdown-item divided command="outLogin">退出登录</el-dropdown-item>
				</el-dropdown-menu>
			</template>
		</el-dropdown>
	</div>

	<el-dialog v-model="searchVisible" :width="700"  title="搜索" custom-class="drawerBG" center destroy-on-close append-to-body>
		<search @success="searchVisible=false"></search>
	</el-dialog>

	<detail-dialog v-if="detailVisible" ref="detailDialog" @success="handleDetailSuccess" @closed="detailVisible=false"></detail-dialog>
</template>

<script>
import search from './search.vue'
import detailDialog from '@/views/user-center/message/detail.vue'
import { connectSse, disconnectSse, onSseMessage } from '@/utils/sse'
import { ElNotification } from 'element-plus'

export default {
		components: {
			search,
			detailDialog
		},
		data(){
			return {
				name: "",
				loginName: "",
				avatar: "",
				searchVisible: false,
				msg: false,
				msgList: [],
				detailVisible: false,
				todoVisible: false,
				todoCount: 0,
				todoList: [],
				deptList: [],
				currentDeptId: null,
				currentDeptName: '',
				pollingTimer: null
			}
		},
		async created() {
			let userInfo = this.$TOOL.data.get("USER_INFO");
			this.name = userInfo.nickname || userInfo.username || "用户";
			this.loginName = userInfo.username || "";
			this.avatar = userInfo.avatar || "";

			await this.initDeptInfo();
			await this.loadUnreadMessages();
			await this.loadTodoCount();
			this.startPolling();
			this.startSse();
		},
		beforeUnmount() {
			this.stopPolling();
			disconnectSse();
		},
		methods: {
			openSetting() {
				this.$emit('open-setting')
			},
			// SSE 实时消息：收到推送时刷新未读列表并弹通知
			startSse() {
				onSseMessage((payload) => {
					this.loadUnreadMessages();
					this.loadTodoCount();
					if (payload && (payload.title || payload.content)) {
						ElNotification({
							title: payload.title || '新消息',
							message: payload.content || '',
							type: 'info',
							position: 'bottom-right',
							duration: 5000
						});
					}
				});
				connectSse();
			},
			startPolling() {
				// 120 秒低频兜底：准实时更新由 SSE 推送承担（收到推送即刷新），
				// 轮询仅作为连接异常时的最终一致性保险，频率不宜过高
				this.pollingTimer = setInterval(() => {
					this.loadTodoCount();
				}, 120000);
			},
			stopPolling() {
				if (this.pollingTimer) {
					clearInterval(this.pollingTimer);
					this.pollingTimer = null;
				}
			},
			handleUser(command) {
				if(command === "uc"){
					this.$router.push({path: '/usercenter'});
				}
				if(command === "cmd"){
					this.$router.push({path: '/cmd'});
				}
				if(command === "clearCache"){
					this.$confirm('清除缓存会将系统初始化，包括登录状态、主题、语言设置等，是否继续？','提示', {
						type: 'info',
					}).then(() => {
						const loading = this.$loading()
						this.$TOOL.data.clear()
						this.$router.replace({path: '/login'})
						setTimeout(()=>{
							loading.close()
							location.reload()
						},1000)
					}).catch(() => {})
				}
				if(command === "outLogin"){
					this.$confirm('确认是否退出当前用户？','提示', {
						type: 'warning',
						confirmButtonText: '退出',
						confirmButtonClass: 'el-button--danger'
					}).then(async () => {
						try {
							await this.$API.system.login.logout.delete();
						} catch (error) {
							console.error('后端退出登录失败:', error);
						} finally {
							disconnectSse();
							await this.$router.replace({path: '/login'});
						}
					}).catch(() => {})
				}
			},
			screen(){
				let element = document.documentElement;
				this.$TOOL.screen(element)
			},
			showMsg(){
				this.msg = true
			},
			showTodo(){
				this.todoVisible = true
				this.loadTodoList()
			},
			async loadUnreadMessages() {
				try {
					const { data } = await this.$API.system.message.unread.get();
					this.msgList = (data || []).map(item => ({
						id: item.id,
						title: item.title,
						remark: item.remark || item.content,
						avatar: item.avatar || '',
						link: item.link || '/userCenter/message',
						ctime: item.ctime
					}));
				} catch (e) {
					console.warn('加载消息失败:', e);
				}
			},
			async markRead(){
				try {
					await this.$API.system.message.readAll.post();
					this.msgList = [];
					this.$message.success('已全部标记为已读');
				} catch (e) {
					console.error('标记已读失败:', e);
				}
			},
			search(){
				this.searchVisible = true
			},
			async loadTodoCount() {
				try {
					const res = await this.$API.system.todo.count.get();
					this.todoCount = res.data || 0;
				} catch (e) {
					console.warn('加载待办数量失败:', e);
				}
			},
			async loadTodoList() {
				try {
					const { data } = await this.$API.system.todo.list.get();
					this.todoList = data || [];
				} catch (e) {
					console.warn('加载待办列表失败:', e);
				}
			},
			handleTodoAction(item) {
				this.todoVisible = false
				if (item.actionUrl) {
					this.$router.push(item.actionUrl)
				}
			},
			goTodoCenter() {
				this.todoVisible = false
				this.$router.push('/system/todo')
			},
			message(){
				this.msg = false
				this.$router.push({
					path: '/system/message',
				})
			},
			showDetail(id) {
				this.msg = false
				this.detailVisible = true
				this.$nextTick(() => {
					this.$refs.detailDialog.open(id)
				})
			},
			handleDetailSuccess() {
				this.loadUnreadMessages()
			},
			async initDeptInfo() {
				try {
					const res = await this.$API.system.userdeptswitch.list.get();
					this.deptList = res.data || [];
					const userInfo = this.$TOOL.data.get("USER_INFO");

					if (userInfo && userInfo.deptId) {
						this.currentDeptId = userInfo.deptId;
						const currentDept = this.deptList.find(dept => dept.id === userInfo.deptId);
						this.currentDeptName = currentDept ? currentDept.deptName : '';
					}
				} catch (error) {
					console.error('初始化部门信息失败:', error);
				}
			},
			async switchDept(deptId) {
				try {
					await this.$API.system.userdeptswitch.switch.post(deptId);
					const userInfo = this.$TOOL.data.get("USER_INFO");
					if (userInfo) {
						userInfo.deptId = deptId;
						this.$TOOL.data.set("USER_INFO", userInfo);
					}
					this.currentDeptId = deptId;
					const selectedDept = this.deptList.find(dept => dept.id === deptId);
					this.currentDeptName = selectedDept ? selectedDept.deptName : '';
					this.$message.success('部门切换成功');
				} catch (error) {
					this.$message.error('部门切换失败: ' + (error.message || '未知错误'));
				}
			},
		}
	}
</script>

<style scoped>
	.user-bar {display: flex;align-items: center;height: 100%;gap: 2px;}
	.user-bar .panel-item {padding: 0 14px;cursor: pointer;height: 36px;display: flex;align-items: center;transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);position: relative;border-radius: var(--radius-sm);}
	.user-bar .panel-item i {font-size: 17px;color: var(--text-muted);transition: all 0.2s ease;}
	.user-bar .panel-item:hover i {color: var(--theme-primary);transform: scale(1.1);}
	.user-bar .panel-item:hover {background: var(--bg-hover);}
	.user-bar .user-avatar {height: 36px;display: flex;align-items: center;padding: 0 12px;gap: 8px;cursor: pointer;transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);border-radius: var(--radius-sm);}
	.user-bar .user-avatar:hover {background: var(--bg-hover);}
	.user-bar .avatar-img {background: var(--theme-gradient);font-weight: 600;}
	.user-bar .user-name {font-size: 13px;color: var(--text-primary);font-weight: 600;}
	.user-bar .user-avatar .el-icon--right {color: var(--text-muted);font-size: 11px;}

	.msg-list li {border-top: 1px solid var(--border-light);}
	.msg-list li:first-child {border-top: none;}
	.msg-list li a {display: flex;padding: 12px 14px;align-items: flex-start;transition: background 0.15s ease;}
	.msg-list li a:hover {background: var(--bg-muted);}
	.msg-list__icon {width: 40px;margin-right: 10px;flex-shrink: 0;}
	.msg-list__main {flex: 1;min-width: 0;}
	.msg-list__main h2 {font-size: 13px;font-weight: 600;color: var(--text-primary);margin-bottom: 3px;}
	.msg-list__main p, .msg-list__main .message-content {font-size: 12px;color: var(--text-muted);line-height: 1.5;}
	.msg-list__time {width: 60px;text-align: right;color: var(--text-muted);font-size: 11px;flex-shrink: 0;}

	.todo-list li {border-top: 1px solid var(--border-light);}
	.todo-list li:first-child {border-top: none;}
	.todo-list li a {display: flex;padding: 10px 14px;align-items: center;transition: background 0.15s ease;}
	.todo-list li a:hover {background: var(--bg-muted);}
	.todo-list__icon {margin-right: 10px;flex-shrink: 0;}
	.todo-list__main {flex: 1;min-width: 0;}
	.todo-list__main h2 {font-size: 13px;font-weight: 600;color: var(--text-primary);margin-bottom: 2px;}
	.todo-list__main p {font-size: 12px;color: var(--text-muted);}
	.todo-list__time {width: 60px;text-align: right;color: var(--text-muted);font-size: 11px;flex-shrink: 0;}

	.dept-switch {display: flex;align-items: center;padding: 0 12px;border-right: 1px solid var(--border-light);margin-right: 4px;}
	.dept-switch .el-dropdown-link {display: flex;align-items: center;cursor: pointer;color: var(--text-muted);font-size: 12px;font-weight: 500;transition: color 0.2s ease;}
	.dept-switch .el-dropdown-link:hover {color: var(--theme-primary);}
	.dept-switch .dept-name {margin: 0 5px;max-width: 80px;overflow: hidden;text-overflow: ellipsis;white-space: nowrap;}
	.dept-switch .el-icon {font-size: 14px;}

	.dark .msg-list__main h2 {color: var(--text-primary);}
	.dark .msg-list li {border-top-color: var(--border-light);}
	.dark .msg-list li a:hover {background: var(--bg-hover);}
	.dark .todo-list li {border-top-color: var(--border-light);}
	.dark .todo-list li a:hover {background: var(--bg-hover);}
	.dark .todo-list__main h2 {color: var(--text-primary);}
	.dark .user-bar .panel-item i {color: var(--text-muted);}
	.dark .user-bar .panel-item:hover i {color: var(--theme-primary);}
	.dark .user-bar .panel-item:hover {background: var(--bg-hover);}
	.dark .user-bar .user-name {color: var(--text-primary);}
	.dark .user-bar .user-avatar:hover {background: var(--bg-hover);}
	.dark .user-bar .user-avatar .el-icon--right {color: var(--text-muted);}
	.dark .dept-switch {border-right-color: var(--border-light);}
	.dark .dept-switch .el-dropdown-link {color: var(--text-muted);}
	.dark .dept-switch .el-dropdown-link:hover {color: var(--theme-primary);}

	:deep(.el-dropdown-menu__item) {display: flex;align-items: center;gap: 8px;padding: 8px 16px;border-radius: var(--radius-sm);font-weight: 500;}
	:deep(.el-dropdown-menu__item .el-icon) {font-size: 15px;}
</style>
