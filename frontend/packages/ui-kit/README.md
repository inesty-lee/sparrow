# @sparrow/ui-kit

Web 端通用组件与设计变量（Vue 3）。uni-app 端不使用该包，移动端组件放在业务域 app 内。

## 组件

- `PageHeader`：统一页面标题、描述、右侧操作区
- `EmptyState`：空状态
- `tokens`：颜色、间距、圆角设计变量

## 使用

```js
import { PageHeader, EmptyState, tokens } from '@sparrow/ui-kit'

export default {
  components: { PageHeader, EmptyState }
}
```

```html
<PageHeader title="仓库管理" description="维护仓库与库位信息">
  <template #actions>
    <el-button type="primary">新增</el-button>
  </template>
</PageHeader>
```

## 说明

`ui-kit` 只承载与业务无关的展示组件；业务组件留在各自 `apps/*` 内，避免共享包变成大杂烩。
