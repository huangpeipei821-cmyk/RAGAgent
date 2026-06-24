# RAG Agent - 基于 Spring AI + Milvus 的知识库问答系统

一个完整的 RAG（Retrieval-Augmented Generation）知识库问答 Agent，支持 PDF/Markdown 文档导入、向量检索、工具调用和 Agent 链路追踪。

**后端：** Spring Boot 3.3 + Spring AI 1.0  
**向量库：** Milvus 2.4  
**大模型：** 通义千问 Qwen（DashScope，OpenAI 兼容协议）  
**前端：** Vue 3 + Vite

---

## 功能特性

- **文档导入流水线：** 上传 PDF / Markdown → 解析 → 段落感知分块（800 字 / 120 重叠）→ 向量化 → 存入 Milvus
- **Agent 智能问答：** 自动决策检索知识库 / 调用工具 / 直接回答，支持安全拦截
- **工具体系：** 可插拔的 Agent 工具（时间查询、数学计算、文件列表、网络搜索），新增工具只需实现一个接口
- **质量兜底：** 检索证据不足时自动降级，避免低质量上下文强行回答
- **来源引用：** 每次回答均附带来源文件名、Chunk ID 和相似度分数
- **链路追踪：** 完整的 Trace 记录（决策 → 检索 → 工具 → 生成），可追溯每一步输入输出
- **前端控制台：** 包含上传面板、问答界面、来源展示、Trace 时间线和 20+ 预置测试问题

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 框架 | Spring Boot 3.3.5, Java 21 |
| AI 框架 | Spring AI 1.0.0 |
| LLM | 通义千问 qwen-plus（DashScope API） |
| Embedding | text-embedding-v2（1536 维） |
| 向量数据库 | Milvus 2.4.15 (etcd + MinIO) |
| 文档解析 | Apache PDFBox 3.0, CommonMark 0.22 |
| 表达式计算 | exp4j 0.4.8 |
| 前端 | Vue 3 + Vite + Axios |

---

## 快速开始

### 环境要求

- JDK 21
- Maven 3.9+
- Docker（运行 Milvus）
- Node.js 18+（前端）
- DashScope API Key（[阿里云灵积](https://dashscope.aliyun.com) 新用户有免费额度）

### 1. 启动 Milvus

```bash
docker-compose up -d
```

这会启动 Milvus standalone（端口 19530）、etcd 和 MinIO。

### 2. 配置 API Key

编辑 `src/main/resources/application.properties`：

```properties
spring.ai.openai.api-key=你的DashScope_API_Key
spring.ai.openai.base-url=https://dashscope.aliyuncs.com/compatible-mode
spring.ai.openai.chat.options.model=qwen-plus
spring.ai.openai.embedding.options.model=text-embedding-v2
```

### 3. 启动后端

```bash
mvn clean compile spring-boot:run
```

后端运行在 `http://localhost:8080`。

### 4. 启动前端（可选）

```bash
cd frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`。

---

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/documents/upload` | 上传文档（multipart/form-data） |
| POST | `/api/documents/import/path` | 从服务器路径导入文档 |
| POST | `/api/agent/ask` | Agent 问答 `{"question": "..."}` |
| GET | `/api/traces/{traceId}` | 查看问答执行轨迹 |

---

## 项目结构

```
src/main/java/org/example/ragagent/
├── agent/          Agent 编排（决策 → 检索 → 工具 → LLM）
│   ├── AgentService.java          核心引擎
│   ├── AgentDecisionService.java  意图识别 & 工具匹配
│   └── AgentDecision/Response/TraceStep/SourceReference (DTO)
├── document/       文档导入流水线
│   ├── DocumentImportService.java   ETL 入口
│   ├── DocumentParseService.java    PDF/Markdown 解析
│   ├── DocumentChunkService.java    段落感知分块
│   └── DocumentMetadataService.java 元数据工厂
├── retrieval/      向量检索
│   ├── RetrievalService.java    Milvus 相似度搜索
│   └── RetrievalPolicy.java     证据充分性判断
├── llm/            LLM 调用
│   ├── LlmService.java              ChatClient 封装
│   └── PromptTemplateService.java   Prompt 工程
├── tool/           Agent 工具
│   ├── AgentTool.java        工具接口
│   ├── FileQueryTool.java    文件查询
│   ├── TimeTool.java         时间查询
│   ├── CalculatorTool.java   数学计算
│   └── WebSearchTool.java    网络搜索
├── controller/     REST 接口
├── config/         应用配置（AppProperties）
├── common/         统一响应 / 异常处理
└── trace/          链路追踪存储
```

---

## 配置参考

```properties
# 分块参数
rag.document.chunk-size=800        # 每块最大字符数
rag.document.chunk-overlap=120     # 块间重叠字符数

# 检索参数
rag.retrieval.top-k=5              # 每次检索返回数量
rag.retrieval.similarity-threshold=0.50  # 相似度阈值（低于此值触发降级）

# Agent
rag.agent.max-steps=5              # 最大步数（预留多轮循环）

# 网络搜索
rag.web-search.enabled=false       # 是否开启网络搜索
```

---

## 扩展指南

**新增 Agent 工具：**

实现 `AgentTool` 接口，添加 `@Component` 注解即可自动注册：

```java
@Component
public class MyTool implements AgentTool {
    public String name() { return "my_tool"; }
    public String description() { return "工具描述"; }
    public boolean canHandle(String question) { return question.contains("关键词"); }
    public ToolResult call(String input) { /* 执行逻辑 */ }
}
```

**切换模型：**

修改 `application.properties` 中的 `spring.ai.openai.chat.options.model`，可用：`qwen-turbo` / `qwen-plus` / `qwen-max`。
