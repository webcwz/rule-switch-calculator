# rule-switch-calculator

根据用户请求的 `mode` 切换「常规 / 金融」两套计算规则，并提供计算服务。

## 部署准备

- 前端可部署到 Netlify：Base directory 为 `frontend`，构建命令为 `npm run build`，发布目录为 `dist`。设置 `VITE_API_BASE_URL` 为后端服务的根地址（例如 `https://api.example.com`，不要带 `/api`）。
- 后端可使用 `backend/Dockerfile` 部署到支持 Docker 的 Java 应用托管平台。服务使用平台提供的 `PORT` 环境变量；未设置时默认监听 `8080`。
- 后端设置 `CORS_ALLOWED_ORIGINS` 为允许访问 API 的前端来源。多个来源以逗号分隔，例如 `https://example.netlify.app,https://www.example.com`。默认仅允许本地开发地址 `http://localhost:5173`。
- 本地开发时不设置 `VITE_API_BASE_URL`，前端仍通过 Vite 将 `/api` 请求代理到本地后端。
- 健康检查地址为 `GET /api/health`，成功时返回 `{"status":"ok"}`。
