import {createStore} from 'vuex';
import global from './modules/global'
import dict from './modules/dict'

export default createStore({
    modules: {
        global,
        dict
    }
});
