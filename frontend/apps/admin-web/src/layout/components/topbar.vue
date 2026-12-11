<template>
	<div class="adminui-topbar">
		<div class="left-panel">
			<el-breadcrumb separator-icon="el-icon-arrow-right" class="hidden-sm-and-down">
				<transition-group name="breadcrumb" mode="out-in">
					<template v-for="item in breadList" :key="item.title" >
						<el-breadcrumb-item v-if="item.path!=='/' &&  !item.meta.hiddenBreadcrumb" :key="item.meta.title"><el-icon class="icon" v-if="item.meta.icon"><component :is="item.meta.icon" /></el-icon>{{item.meta.title}}</el-breadcrumb-item>
					</template>
				</transition-group>
			</el-breadcrumb>
		</div>
		<div class="center-panel"></div>
		<div class="right-panel">
			<slot></slot>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				breadList: []
			}
		},
		created() {
			this.getBreadcrumb();
		},
		watch: {
			$route() {
				this.getBreadcrumb();
			}
		},
		methods: {
			getBreadcrumb(){
				this.breadList = this.$route.meta.breadcrumb;
			}
		}
	}
</script>

<style scoped>
	.adminui-topbar {
		border-bottom: none;
	}
	.el-breadcrumb {margin-left: 0;}
	.el-breadcrumb .el-breadcrumb__inner {
		display: flex;
		align-items: center;
		color: var(--text-muted);
		font-weight: 500;
		font-size: 13px;
		transition: color 0.2s ease;
	}
	.el-breadcrumb .el-breadcrumb__inner:hover {color: var(--theme-primary);}
	.el-breadcrumb .el-breadcrumb__inner .icon {
		font-size: 14px;
		margin-right: 5px;
	}
	.el-breadcrumb .el-breadcrumb__separator {color: #cbd5e1;}
	.breadcrumb-enter-active,.breadcrumb-leave-active {transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);}
	.breadcrumb-enter-from,.breadcrumb-leave-active {opacity: 0;transform: translateX(12px);}
	.breadcrumb-leave-active {position: absolute;}

	.dark .el-breadcrumb .el-breadcrumb__inner {color: var(--text-secondary);}
	.dark .el-breadcrumb .el-breadcrumb__inner:hover {color: var(--theme-primary);}
	.dark .el-breadcrumb .el-breadcrumb__separator {color: #3f3f46;}
</style>
