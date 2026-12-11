<script>
import routerIntercept from '@/router/index.js'
import store from '@/store'

export default {
        onLaunch: function(e) {
            routerIntercept(e)
            this.initApp()
            this.initDarkMode()
        },
        onShow: function() {},
        onHide: function() {},
        methods: {
            initApp() {
                // #ifdef H5
                let favicon = document.querySelector('link[rel="icon"]');
                if (!favicon) {
                    favicon = document.createElement("link");
                    favicon.rel = "icon";
                    favicon.href = import.meta.env.VITE_APP_LOGO_URL ? import.meta.env.VITE_APP_LOGO_URL :'/h5/static/favicon.ico';
                    document.head.appendChild(favicon);
                }
                // #endif
            },
            initDarkMode() {
                store.dispatch('global/initDarkMode')
                this.applyDarkMode(store.getters['global/isDarkMode'])
                
                store.subscribe((mutation, state) => {
                    if (mutation.type === 'global/setDarkMode') {
                        this.applyDarkMode(state.global.darkMode)
                    }
                })
            },
            applyDarkMode(isDark) {
                // #ifdef H5
                if (isDark) {
                    document.documentElement.classList.add('dark-mode')
                } else {
                    document.documentElement.classList.remove('dark-mode')
                }
                // #endif
                
                // #ifndef H5
                const pages = getCurrentPages()
                pages.forEach(page => {
                    if (page.$vm && page.$vm.$forceUpdate) {
                        page.$vm.$forceUpdate()
                    }
                })
                // #endif
            }
        },
        computed: {
            darkMode() {
                return this.$store.getters['global/isDarkMode']
            }
        },
        watch: {
            darkMode(newVal) {
                this.applyDarkMode(newVal)
            }
        }
    }
</script>

<style lang="scss">
    @import '@/uni_modules/uv-ui-tools/index.scss';
    @import '@/static/styles/index.scss';
    
    page {
        background-color: var(--bg-color);
        color: var(--text-color);
        transition: background-color 0.3s ease, color 0.3s ease;
    }
</style>
