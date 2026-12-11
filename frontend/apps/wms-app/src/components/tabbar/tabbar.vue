<template>
	<view class="custom-tabbar">
		<uv-tabbar :value="tabbarActive" :border="false" :placeholder="true" @change="tabbarChange" :activeColor="activeColor" :inactiveColor="inactiveColor" :bgColor="bgColor">
			<uv-tabbar-item :text="item.text" :name="item.name" :dot="item.dot" v-for="item in tabbarArray" :key="item.name">
				<template v-slot:icon>
					<uv-icon :name="item.icon" size="22" :color="tabbarActive === item.name ? activeColor : inactiveColor"></uv-icon>
				</template>
			</uv-tabbar-item>
		</uv-tabbar>
	</view>
</template>

<script>
import tabbarData from './data/index.js'
import { mapGetters } from 'vuex'

export default {
	data() {
		return {
			tabbarActive: '',
			tabbarArray: []
		}
	},
	computed: {
		...mapGetters('global', ['isDarkMode']),
		activeColor() {
			return '#3B82F6'
		},
		inactiveColor() {
			return this.isDarkMode ? '#808080' : '#94A3B8'
		},
		bgColor() {
			return this.isDarkMode ? '#1e293b' : '#ffffff'
		}
	},
	methods: {
		init() {
			const pages = getCurrentPages()
			const currentRoute = pages[pages.length - 1].route
			this.tabbarArray = tabbarData['default'].map(item => ({
				name: item.pagePath,
				text: item.text,
				icon: currentRoute === item.pagePath ? item.activeIcon : item.icon,
				dot: false
			}))
			this.tabbarActive = currentRoute
		},
		tabbarChange(name) {
			uni.reLaunch({ url: '/' + name })
		}
	}
}
</script>

<style scoped lang="scss">
.custom-tabbar {
	:deep(.uv-tabbar) {
		border-top: 1rpx solid #F1F5F9;
	}
}
</style>
