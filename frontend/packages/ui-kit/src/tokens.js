/** Sparrow 设计变量：供 PC / H5 共享，避免各端颜色和间距漂移 */
export const tokens = {
  color: {
    primary: '#409eff',
    success: '#67c23a',
    warning: '#e6a23c',
    danger: '#f56c6c',
    info: '#909399',
    textPrimary: 'var(--el-text-color-primary, #303133)',
    textSecondary: 'var(--el-text-color-secondary, #909399)',
    border: 'var(--el-border-color-lighter, #ebeef5)'
  },
  spacing: {
    xs: '4px',
    sm: '8px',
    md: '12px',
    lg: '16px',
    xl: '24px'
  },
  radius: {
    sm: '4px',
    md: '8px'
  }
}
