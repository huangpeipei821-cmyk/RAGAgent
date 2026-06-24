# RAG Agent Console

这是配套当前 Spring Boot 后端的前端控制台，用于演示：

- Markdown / PDF 文档上传
- 服务器路径导入
- Agent 问答
- 来源引用展示
- Agent Trace 时间线
- 20+ 测试问题快速评估

## 启动方式

先启动后端，确保后端运行在：

```bash
http://localhost:8080
```

然后启动前端：

```bash
cd frontend
npm install
npm run dev
```

访问：

```bash
http://localhost:5173
```

## 接口说明

前端通过 Vite 代理访问后端：

- `POST /api/documents/upload`
- `POST /api/documents/import/path`
- `POST /api/agent/ask`
- `GET /api/traces/{traceId}`

代理配置在 `vite.config.js` 中。

## 上传内容

支持：

- `.md`
- `.markdown`
- `.pdf`

前端限制单文件最大 50MB。
