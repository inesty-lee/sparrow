# 贡献指南

感谢你愿意为 Sparrow 做出贡献。参与前请先阅读本指南与 [开发指南](docs/开发指南.md)。

## 行为准则

- 尊重不同经验水平的贡献者，讨论对事不对人。
- 不提交他人隐私数据、真实密钥、生产环境地址。
- 涉及安全漏洞时不要公开 Issue，按 [SECURITY.md](SECURITY.md) 的方式反馈。

## 开发流程

1. Fork 仓库并从 `master` 创建分支：

```bash
git checkout -b feat/contract-module
```

2. 本地完成开发，确保通过检查（见下）。
3. 提交并推送分支，向 `master` 发起 Pull Request。
4. PR 描述中说明：改动目的、影响范围、验证方式、是否涉及数据库迁移。

## 分支与提交规范

分支前缀：`feat/`、`fix/`、`docs/`、`refactor/`、`test/`、`chore/`。

提交信息使用 Conventional Commits：

```
feat(contract): 新增合同管理模块
fix(auth): 修复登录失败计数未清零
docs: 补充系统模块设计文档
test(system): 增加登录锁定集成测试
```

## 本地检查

提交前必须通过：

```bash
# 后端：单元测试 + 覆盖率门禁（有 Docker 时会跑集成测试）
mvn -B verify -Pcoverage-check

# 前端：lint 与构建
cd frontend
npm --workspace @sparrow/admin-web run lint
npm run build:admin
```

## 数据库迁移

- 当前基线为 `web/src/main/resources/db/migration/V1__init.sql`。
- 新增变更从 `V2` 开始递增，命名 `V<版本>__简短描述.sql`。
- **禁止修改已提交的迁移脚本**，Flyway 会校验 checksum。
- 演示数据放 `web/src/main/resources/db/demo/`，不要混入正式迁移。

## 新增权限

涉及新接口时，请同步提供：

1. 后端 `@SaCheckPermission("模块:资源:动作")`；
2. `sys_menu` 按钮/菜单数据（迁移脚本）；
3. 前端按钮权限判断。

否则默认只有超级管理员可以访问。

## PR 检查清单

- [ ] 代码通过编译与测试
- [ ] 新增/修改的逻辑有对应测试（核心安全逻辑有覆盖率要求）
- [ ] 数据库变更使用新的迁移版本
- [ ] 没有提交密码、Token、真实域名、内网地址
- [ ] 文档已同步更新（设计、配置或使用说明）
- [ ] 前端改动通过 lint 与 build

## 文档

- 系统设计：`docs/系统模块设计.md`、`docs/账号体系设计.md`
- 开发规范：`docs/开发指南.md`
- 使用部署：`docs/使用与部署指南.md`
- 文档索引：`docs/README.md`
