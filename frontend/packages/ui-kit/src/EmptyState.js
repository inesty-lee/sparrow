import { defineComponent, h } from 'vue'
import { tokens } from './tokens.js'

/**
 * 空状态：列表、表格、弹窗共用。
 */
export const EmptyState = defineComponent({
  name: 'SparrowEmptyState',
  props: {
    text: { type: String, default: '暂无数据' }
  },
  setup(props) {
    return () => h('div', {
      style: {
        padding: '32px 16px',
        textAlign: 'center',
        fontSize: '13px',
        color: tokens.color.textSecondary
      }
    }, props.text)
  }
})
