# AGENT.md

## 项目概览

这是一个前后端分离的计算器项目。Vue 3 前端通过 REST API 请求 Spring Boot 后端；后端根据请求中的 `mode` 选择计算策略。

## 目录结构

- `frontend/`：Vue 3 + Vite 前端。计算和模式选择界面在 `src/App.vue`。
- `backend/`：Spring Boot REST API。
  - `controller/`：HTTP 路由及请求处理。
  - `model/`：请求和响应记录类型。
  - `service/`：计算服务和策略实现。
  - `src/test/`：后端集成测试。
- `backend/schema.sql`：独立 SQL 示例；当前计算 API 不使用数据库。

## 主要行为和接口

- `POST /api/calculate` 接收 JSON：`a`、`b`、`operator`、`mode`。
- `mode` 当前支持 `standard` 和 `financial`；后端服务按策略注册表选择策略。
- 标准模式的除法保留 10 位；金融模式结果按 HALF_UP 保留 2 位。
- 运算符支持 `+`、`-`、`*`、`/` 及服务实现中列出的英文别名。非法模式、运算符及除数为零会返回 HTTP 400。
- `GET /api/health` 是健康检查接口。
- Vite 开发服务器运行在 5173 端口，并将 `/api` 代理到 `http://localhost:8080`。

## 开发和验证

- 前端：在 `frontend/` 执行 `npm install`，使用 `npm run dev` 启动开发服务器，使用 `npm run build` 验证构建。
- 后端：需要 JDK 25 和 Maven。在 `backend/` 执行 `mvn spring-boot:run` 启动，执行 `mvn test` 运行测试。仓库提供的 `backend/run.sh` 也可用于启动。
- 修改计算行为时，应更新或添加对应的后端测试；修改前端时，至少运行前端构建。

## 实现约定

- 遵循现有 Java 包结构和 Spring 构造器注入方式。
- 新增计算模式时，实现 `CalculationStrategy`，并补充相关测试和前端选项（如适用）。
- API 错误应沿用现有 `IllegalArgumentException` 到 HTTP 400 的处理方式，不要静默吞掉错误。
- 不要提交构建产物、依赖目录、macOS `.DS_Store` 文件或本地 `backend/calculator.db`。依赖清单及锁文件应保留在版本控制中。
