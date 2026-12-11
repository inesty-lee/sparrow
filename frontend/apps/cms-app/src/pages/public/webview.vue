<template>
    <web-view :src="link" :webview-styles="{'width': '100%','height': '100%'}"></web-view>
</template>

<script>
    export default {
        data() {
            return {
                link: ''
            }
        },
        onLoad(options) {
            this.link = options.link ? decodeURIComponent(options.link) : '';
            if (options.title) {
                uni.setNavigationBarTitle({
                    title: options.title
                })
            }
        },
        methods: {

        }
    }
</script>

<style scoped lang="scss">

</style>