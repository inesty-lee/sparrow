import { defineComponent, h } from 'vue'
import { tokens } from './tokens.js'

/**
 * 页面标题：统一标题、描述和右侧操作区的排版。
 */
export const PageHeader = defineComponent({
  name: 'SparrowPageHeader',
  props: {
    title: { type: String, required: true },
    description: { type: String, default: '' }
  },
  setup(props, { slots }) {
    return () => h('div', {
      style: {
        display: 'flex',
        alignItems: 'flex-start',
        justifyContent: 'space-between',
        gap: tokens.spacing.lg,
        marginBottom: tokens.spacing.lg
      }
    }, [
      h('div', null, [
        h('div', {
          style: {
            fontSize: '18px',
            fontWeight: 600,
            lineHeight: '26px',
            color: tokens.color.textPrimary
          }
        }, props.title),
        props.description
          ? h('div', {
              style: {
                marginTop: tokens.spacing.xs,
                fontSize: '13px',
                lineHeight: '20px',
                color: tokens.color.textSecondary
              }
            }, props.description)
          : null
      ]),
      slots.actions ? h('div', { style: { flex: 'none' } }, slots.actions()) : null
    ])
  }
})
