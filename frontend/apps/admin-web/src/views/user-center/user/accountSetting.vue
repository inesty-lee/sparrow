<template>
	<el-card shadow="never" header="账号设置">
		<div class="setting-body">
			<div class="setting-aside">
				<div class="setting-icon">
					<el-icon><el-icon-lock/></el-icon>
				</div>
				<h3>安全设置</h3>
				<p>修改您的登录密码，确保账号安全。密码修改成功后需要重新登录。</p>
			</div>
			<div class="setting-main">
				<tab-three></tab-three>
			</div>
		</div>
	</el-card>
</template>
<script>
import tabThree from "./components/tab_three.vue"

export default {
	components: {
		tabThree
	}
}
</script>

<style scoped>
.setting-body {
	display: flex;
	gap: 48px;
	padding: 8px 4px;
}

.setting-aside {
	width: 220px;
	flex-shrink: 0;
	padding-top: 8px;
}

.setting-icon {
	width: 56px;
	height: 56px;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 16px;
	background: var(--theme-gradient-active);
	color: var(--theme-primary);
	font-size: 28px;
	margin-bottom: 16px;
}

.setting-aside h3 {
	margin: 0 0 8px;
	font-size: 16px;
	font-weight: 600;
	color: var(--text-primary);
}

.setting-aside p {
	margin: 0;
	font-size: 12px;
	line-height: 1.8;
	color: var(--text-muted);
}

.setting-main {
	flex: 1;
	min-width: 0;
	max-width: 720px;
}

@media (max-width: 768px) {
	.setting-body {
		flex-direction: column;
		gap: 16px;
	}

	.setting-aside {
		width: auto;
		padding-top: 0;
	}
}
</style>
