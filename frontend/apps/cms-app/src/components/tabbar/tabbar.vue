<template>
    <view class="custom-tabbar">
        <uv-gap height="80"></uv-gap>
        <uv-tabbar :value="tabbarActive" :border="false" :placeholder="false" @change="tabbarChange" :activeColor="activeColor" :inactiveColor="inactiveColor" :bgColor="bgColor">
            <uv-tabbar-item :text="item.text" :icon="$FILTER.staticFilter(item.icon)" :name="item.name" :dot="item.dot"
                v-for="item in tabbarArray" :key="item.name"></uv-tabbar-item>
        </uv-tabbar>
    </view>
</template>

<script>
import tabbarData from './data/index.js'
import {mapGetters} from 'vuex'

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
            return '#667eea'
        },
        inactiveColor() {
            return this.isDarkMode ? '#808080' : '#999999'
        },
        bgColor() {
            return this.isDarkMode ? '#16213e' : '#ffffff'
        }
    },
    methods: {
        init() {
            const pages = getCurrentPages();
            let tabbarActive = pages[pages.length - 1].route;
            let newTabbarArray = [];
            let tabbarArray = [];
            tabbarArray = tabbarData['common'];
            tabbarArray.forEach((item, index) => {
                newTabbarArray.push({
                    name: item.pagePath,
                    text: item.text,
                    icon: tabbarActive == item.pagePath ? item.selectedIconPath : item.iconPath,
                    dot: false
                });
            })
            this.tabbarArray = newTabbarArray;
            this.tabbarActive = tabbarActive;
        },
        tabbarChange(name) {
            uni.$uv.route({
                url: '/' + name,
                type: 'redirectTo'
            });
        }
    }
}
</script>

<style scoped lang="scss">
.custom-tabbar {
    :deep(.uv-tabbar) {
        border-top: 1px solid var(--border-color);
        transition: background-color 0.3s ease, border-color 0.3s ease;
    }
}
</style>
