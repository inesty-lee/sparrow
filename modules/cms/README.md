# CMS文章管理系统

## 功能特性

- 📝 文章管理：支持文章的增删改查、发布、下架、置顶、推荐等功能
- 📚 分类管理：支持文章分类的多级管理
- 🏷️ 标签管理：支持文章标签管理
- 🔍 搜索功能：支持按标题、状态、分类等条件搜索
- 🖼️ 封面图片：支持文章封面图片上传
- 📊 统计功能：支持浏览量、点赞数统计
- 📱 响应式设计：适配PC和移动端

## 技术架构

### 后端技术栈
- Spring Boot 3.5.0
- MyBatis-Flex 1.11.5
- Sa-Token 1.44.0
- MySQL 8.0+

### 前端技术栈
- Vue 3.2
- Element Plus 2.2.4
- SCUI Admin框架

## 数据库设计

### 核心表结构

1. **cms_article** - 文章表
   - 存储文章的基本信息、内容、状态等
   
2. **cms_category** - 文章分类表
   - 支持多级分类管理
   
3. **cms_tag** - 文章标签表
   - 支持标签管理

## API接口

### 文章管理接口
- `GET /cms/article/page` - 分页查询文章列表
- `GET /cms/article/{id}` - 获取文章详情
- `POST /cms/article` - 新增文章
- `PUT /cms/article` - 修改文章
- `DELETE /cms/article/{id}` - 删除文章
- `POST /cms/article/{id}/publish` - 发布文章
- `POST /cms/article/{id}/unpublish` - 下架文章
- `POST /cms/article/{id}/top` - 置顶文章
- `POST /cms/article/{id}/untop` - 取消置顶
- `POST /cms/article/{id}/recommend` - 推荐文章
- `POST /cms/article/{id}/unrecommend` - 取消推荐

### 分类管理接口
- `GET /cms/category/page` - 分页查询分类列表
- `GET /cms/category/list` - 查询所有启用分类
- `GET /cms/category/{id}` - 获取分类详情
- `POST /cms/category` - 新增分类
- `PUT /cms/category` - 修改分类
- `DELETE /cms/category/{id}` - 删除分类

### 标签管理接口
- `GET /cms/tag/page` - 分页查询标签列表
- `GET /cms/tag/list` - 查询所有启用标签
- `GET /cms/tag/{id}` - 获取标签详情
- `POST /cms/tag` - 新增标签
- `PUT /cms/tag` - 修改标签
- `DELETE /cms/tag/{id}` - 删除标签

## 前端页面

### 页面路径
- `/cms/article` - 文章管理列表页
- 文章编辑通过弹窗形式实现

### 组件结构
```
src/views/cms/
├── article/
│   ├── index.vue    # 文章列表页面
│   └── save.vue     # 文章编辑弹窗
```

## 快速开始

### 1. 数据库初始化
执行 `docs/article_management.sql` 文件创建相关表

### 2. 后端启动
```bash
cd web
mvn spring-boot:run
```

### 3. 前端启动
```bash
cd easy-ui
npm install
npm run serve
```

## 使用说明

### 文章管理
1. 进入文章管理页面
2. 点击"新增"按钮创建文章
3. 支持富文本编辑器撰写内容
4. 可设置封面图片、分类、标签等
5. 支持草稿保存和发布操作

### 分类管理
1. 在文章编辑时可选择已有分类
2. 或在后端接口中管理分类数据

### 标签管理
1. 在文章编辑时可选择已有标签
2. 支持多标签选择

## 注意事项

1. 文章内容使用富文本编辑器，支持HTML格式
2. 封面图片上传功能需配置文件存储服务
3. 分类和标签数据建议提前维护好
4. 生产环境需配置合适的权限控制

## 扩展建议

1. 添加文章评论功能
2. 实现文章访问统计图表
3. 添加文章版本管理
4. 支持文章定时发布
5. 添加文章SEO优化建议