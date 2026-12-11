<template>
	<el-container class="uc-page">
		<el-aside width="248px" class="uc-aside">
			<div class="uc-profile">
				<div class="uc-avatar">
					<sc-upload :width="72" :height="72" :limit="1" :cropper="true" :onSuccess="uploadSuccess" :maxSize="1" round :data="{bucketName: 'userHeadPic'}" v-model="avatar" draggable></sc-upload>
				</div>
				<div class="uc-profile-info">
					<h3 class="uc-name">{{ displayName }}</h3>
					<p class="uc-account">{{ userInfo.email || userInfo.username || '—' }}</p>
					<span class="uc-avatar-tip">点击头像更换</span>
				</div>
			</div>

			<nav class="uc-menu">
				<div class="uc-menu-group" v-for="group in menu" :key="group.groupName">
					<div class="uc-group-title">{{ group.groupName }}</div>
					<div class="uc-menu-list">
						<div
							class="uc-menu-item"
							v-for="item in group.list"
							:key="item.component"
							:class="{ active: page === item.component }"
							@click="openPage(item)">
							<el-icon class="uc-menu-icon">
								<component :is="item.icon"/>
							</el-icon>
							<span>{{ item.title }}</span>
						</div>
					</div>
				</div>
			</nav>
		</el-aside>

		<el-main class="uc-main">
			<Suspense>
				<template #default>
					<component :userInfo="userInfo" :is="page"/>
				</template>
				<template #fallback>
					<el-skeleton :rows="3"/>
				</template>
			</Suspense>
		</el-main>
	</el-container>
</template>

<script>
import {defineAsyncComponent} from 'vue'

export default {
	name: 'userCenter',
	components: {
		account: defineAsyncComponent(() => import('./user/account')),
		setting: defineAsyncComponent(() => import('./user/setting')),
		pushSettings: defineAsyncComponent(() => import('./user/pushSettings')),
		password: defineAsyncComponent(() => import('./user/password')),
		accountSetting: defineAsyncComponent(() => import('./user/accountSetting')),
		space: defineAsyncComponent(() => import('./user/space')),
		logs: defineAsyncComponent(() => import('./user/logs')),
		upToEnterprise: defineAsyncComponent(() => import('./user/upToEnterprise'))
	},
	data() {
		return {
			menu: [
				{
					groupName: "基本设置",
					list: [
						{
							icon: "el-icon-postcard",
							title: "账号信息",
							component: "account"
						},
						{
							icon: "el-icon-lock",
							title: "账号设置",
							component: "accountSetting"
						},
						{
							icon: "el-icon-operation",
							title: "系统设置",
							component: "setting"
						}
					]
				},
				{
					groupName: "数据管理",
					list: [
						{
							icon: "el-icon-clock",
							title: "操作日志",
							component: "logs"
						}
					]
				}
			],
			userInfo: {},
			avatar: null,
			page: "account"
		}
	},
	computed: {
		displayName() {
			return this.userInfo.realName || this.userInfo.nickname || this.userInfo.username || '用户'
		}
	},
	mounted() {
		this.userInfo = this.$TOOL.data.get("USER_INFO") || {}
		this.getInfo()
	},
	methods: {
		async getInfo() {
			try {
				const res = await this.$API.system.common.account.info.get();
				if (res.data) {
					this.avatar = res.data.avatar
					this.userInfo = Object.assign({}, this.userInfo, res.data)
				}
			} catch (e) {
				console.error("获取账号信息失败:", e)
			}
		},
		async uploadSuccess(res) {
			const attachmentId = res && res.data && res.data.id
			if (!attachmentId) return
			try {
				await this.$API.system.common.account.updateAvatar.get({fileName: attachmentId});
				this.avatar = attachmentId
				this.userInfo.avatar = attachmentId
				this.$TOOL.data.set("USER_INFO", this.userInfo)
				this.$message.success("头像更新成功")
			} catch (e) {
				this.$message.error("头像更新失败")
			}
		},
		openPage(item) {
			this.page = item.component
		}
	}
}
</script>

<style scoped>
.uc-page {
	display: flex;
	align-items: flex-start;
	gap: var(--space-md);
	min-height: 100%;
	background: transparent;
}

.uc-aside {
	flex-shrink: 0;
}

.uc-profile {
	position: relative;
	overflow: hidden;
	padding: 26px 16px 18px;
	text-align: center;
	background: var(--bg-surface);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-lg);
}

.uc-profile::before {
	content: '';
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	height: 64px;
	background: var(--theme-gradient);
	opacity: 0.12;
	pointer-events: none;
}

.uc-avatar {
	position: relative;
	z-index: 1;
	display: flex;
	justify-content: center;
	margin-bottom: 12px;
}

.uc-avatar :deep(.sc-upload) {
	border-radius: 50%;
	box-shadow: 0 0 0 4px var(--bg-surface), 0 6px 18px rgba(0, 0, 0, 0.08);
}

.uc-avatar :deep(.el-upload--picture-card) {
	width: 72px;
	height: 72px;
}

.uc-avatar :deep(.file-empty i) {
	font-size: 22px;
}

.uc-profile-info {
	position: relative;
	z-index: 1;
}

.uc-name {
	margin: 0 0 4px;
	font-size: 16px;
	font-weight: 600;
	color: var(--text-primary);
}

.uc-account {
	margin: 0;
	font-size: 12px;
	color: var(--text-muted);
	word-break: break-all;
}

.uc-avatar-tip {
	display: block;
	margin-top: 10px;
	font-size: 12px;
	color: var(--text-muted);
}

.uc-menu {
	margin-top: var(--space-sm);
	padding: 8px;
	background: var(--bg-surface);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-lg);
}

.uc-menu-group + .uc-menu-group {
	margin-top: 8px;
	padding-top: 8px;
	border-top: 1px solid var(--border-light);
}

.uc-group-title {
	padding: 8px 10px 6px;
	font-size: 11px;
	color: var(--text-muted);
	letter-spacing: 0.04em;
}

.uc-menu-list {
	display: flex;
	flex-direction: column;
	gap: 2px;
}

.uc-menu-item {
	display: flex;
	align-items: center;
	gap: 10px;
	padding: 10px 12px;
	border-radius: var(--radius-sm);
	color: var(--text-secondary);
	font-size: 13px;
	cursor: pointer;
	transition: background 0.2s ease, color 0.2s ease;
}

.uc-menu-item:hover {
	background: var(--bg-hover);
	color: var(--text-primary);
}

.uc-menu-item.active {
	background: var(--theme-gradient-active);
	color: var(--theme-primary);
	font-weight: 600;
}

.uc-menu-icon {
	font-size: 16px;
	color: currentColor;
}

.uc-main {
	padding: 0;
	min-width: 0;
	overflow: visible;
	background: transparent;
}

.uc-main :deep(.el-card) {
	border: 1px solid var(--border-light);
	border-radius: var(--radius-lg);
	box-shadow: none;
}

.uc-main :deep(.el-card__header) {
	padding: 16px 20px;
	font-weight: 600;
}

@media (max-width: 992px) {
	.uc-page {
		flex-direction: column;
	}

	.uc-aside {
		width: 100% !important;
	}

	.uc-profile {
		display: flex;
		align-items: center;
		gap: 16px;
		padding: 16px;
		text-align: left;
	}

	.uc-avatar {
		margin-bottom: 0;
	}

	.uc-avatar-tip {
		margin-top: 4px;
	}

	.uc-profile-info {
		min-width: 0;
	}
}
</style>
