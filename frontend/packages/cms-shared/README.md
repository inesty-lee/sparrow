# @sparrow/cms-shared

CMS 业务域共享常量与纯函数，不依赖 Vue / uni-app，可被管理端、H5、小程序、App 同时使用。

## 内容

- `ARTICLE_STATUS` / `COMMENT_STATUS`：与后端枚举保持一致
- `CMS_API`：公开接口路径
- `articleStatusLabel` / `commentStatusLabel`
- `plainSummary`：富文本转纯文本摘要
- `buildArticleUrl`：拼接文章地址

## 使用

```js
import { ARTICLE_STATUS, articleStatusLabel, plainSummary } from '@sparrow/cms-shared'

const label = articleStatusLabel(row.status)
const summary = plainSummary(row.content, 54)
```
