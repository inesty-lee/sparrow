const DARK_MODE_KEY = 'darkMode'

export default {
    namespaced: true,
    state: {
        darkMode: uni.getStorageSync(DARK_MODE_KEY) === 'true'
    },
    getters: {
        isDarkMode: state => state.darkMode
    },
    mutations: {
        setDarkMode(state, value) {
            state.darkMode = value
            uni.setStorageSync(DARK_MODE_KEY, value.toString())
        },
        toggleDarkMode(state) {
            state.darkMode = !state.darkMode
            uni.setStorageSync(DARK_MODE_KEY, state.darkMode.toString())
        }
    },
    actions: {
        initDarkMode({ commit }) {
            const savedMode = uni.getStorageSync(DARK_MODE_KEY)
            if (savedMode !== undefined && savedMode !== '') {
                commit('setDarkMode', savedMode === 'true')
            } else {
                const systemInfo = uni.getSystemInfoSync()
                const isDark = systemInfo.osTheme === 'dark'
                commit('setDarkMode', isDark)
            }
        }
    }
}
