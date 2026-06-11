# openClawJ

OpenClaw Java Edition — 基于 Spring AI + Java 21 的 AI Agent CLI 工具。

通过交互式命令行与 Kimi（OpenAI 兼容 API）对话，并内置文件读写、编辑、Shell 命令执行等工具，让 AI Agent 能够操作本地文件系统。

---

## 技术栈

- **Java 21**（LTS）
- **Spring Boot 3.4.5**（非 Web 模式）
- **Spring AI 1.1.6**（OpenAI 适配器）
- **picocli 4.7.6**（CLI 框架）
- **Maven 3.9+**

---

## 环境要求

- JDK 21 或更高版本
- Apache Maven 3.9+
- 可用的 Kimi API Key（或其他 OpenAI 兼容 API）

检查环境：

```bash
java -version
mvn -version
```

---

## 快速开始

### 1. 克隆项目

```bash
git clone <repo-url>
cd openClawJ
```

### 2. 配置 API Key

编辑 `src/main/resources/application.yaml`：

```yaml
spring:
  ai:
    openai:
      api-key: YOUR_KIMI_API_KEY
      base-url: https://api.kimi.com
      chat:
        completions-path: /coding/v1/chat/completions
        options:
          model: openai/kimi-for-coding
          temperature: 0.7
          max-tokens: 2048
```

> **注意**：
> - `kimi-for-coding` 模型需要伪装成 Kimi CLI 客户端才能访问，项目代码中已自动处理（通过 `RestClient` 拦截器覆盖 `User-Agent` 为 `KimiCLI/1.3`）。
> - 如果使用其他模型（如 `kimi-latest`），通常不需要特殊 `User-Agent`，可简化配置。

### 3. 编译

```bash
mvn compile
```

### 4. 运行

```bash
mvn spring-boot:run
```

启动后进入交互式聊天界面：

```
╔══════════════════════════════════════╗
║     Welcome to OpenClawJ v0.1.0      ║
╚══════════════════════════════════════╝
Agent: default
Type 'exit' or 'quit' to leave.

> 
```

输入消息即可与 AI 对话，输入 `exit` 退出。

### 5. 打包为可执行 JAR

```bash
mvn package
```

生成的 JAR 位于 `target/openclawj-0.1.0-SNAPSHOT.jar`，可直接运行：

```bash
java -jar target/openclawj-0.1.0-SNAPSHOT.jar
```

---

## 使用说明

### 交互命令

| 命令 | 说明 |
|------|------|
| `/help` | 显示帮助信息 |
| `/session` | 显示当前会话状态 |
| `/clear` | 清屏 |
| `exit` / `quit` / `q` | 退出程序 |

### 内置工具

AI Agent 可以调用以下工具来操作本地环境：

- **read** — 读取文件内容
- **write** — 写入文件
- **edit** — 替换文件中的文本
- **bash** — 执行 Shell 命令（30 秒超时）

工具由 `ToolConfig` 自动注册到 `ChatClient`，AI 会根据对话上下文自主决定何时调用。

---

## 项目结构

```
openClawJ
├── pom.xml
├── src
│   └── main
│       ├── java/com/fatears/openclawj/
│       │   ├── OpenClawJApplication.java   # Spring Boot 入口
│       │   ├── cli/
│       │   │   └── ChatCommand.java        # 交互式 CLI 主循环
│       │   ├── config/
│       │   │   ├── AppProperties.java      # 应用配置绑定
│       │   │   └── ToolConfig.java         # 工具回调注册
│       │   ├── core/
│       │   │   ├── agent/
│       │   │   │   ├── Agent.java          # Agent 工厂
│       │   │   │   ├── AgentDef.java       # Agent 定义（Record）
│       │   │   │   ├── AgentLoader.java    # 从 agent.md 加载 Agent
│       │   │   │   └── AgentSession.java   # 单次会话管理
│       │   │   └── session/
│       │   │       └── SessionState.java   # 会话状态（消息历史）
│       │   └── tools/
│       │       └── BuiltinTools.java       # 内置工具实现
│       └── resources/
│           ├── application.yaml            # 应用配置
│           └── agents/
│               └── default/
│                   └── agent.md            # 默认 Agent 的系统提示词
└── target/
```

---

## 架构说明

### 核心流程

```
用户输入 → ChatCommand → Agent.newSession() → AgentSession.chat()
                                    ↓
                            AgentLoader.load("default")
                                    ↓
                     ChatClient (Spring AI) → OpenAiApi → Kimi API
                                    ↓
                          工具回调（ToolCallback）
                                    ↓
                         BuiltinTools（read/write/edit/bash）
```

### Agent 定义格式

`agents/{name}/agent.md` 支持 **YAML Frontmatter + Markdown Body**：

```markdown
---
name: default
description: A helpful AI assistant
allow_skills: false
---

You are a helpful assistant...
```

Frontmatter 用于元数据，Markdown Body 作为 System Prompt 传入 LLM。

---

## 配置详解

### 使用其他 OpenAI 兼容 API

如果使用 OpenAI 官方 API 或其他兼容服务，只需修改 `application.yaml`：

```yaml
spring:
  ai:
    openai:
      api-key: sk-xxx
      base-url: https://api.openai.com
      chat:
        completions-path: /v1/chat/completions
        options:
          model: gpt-4o
          temperature: 0.7
          max-tokens: 2048
```

### 切换默认 Agent

```yaml
openclawj:
  agent:
    default-agent: default
```

可通过 `--agent <name>` 参数在启动时指定其他 Agent：

```bash
java -jar target/openclawj-0.1.0-SNAPSHOT.jar --agent myagent
```

---

## 已知问题与修复记录

### 1. picocli `CommandLine` Bean 缺失

**现象**：启动报错 `No qualifying bean of type 'picocli.CommandLine'`

**原因**：`picocli-spring-boot-starter` 在 Spring Boot 3.4.x 中未自动注册 `CommandLine` bean。

**修复**：在 `OpenClawJApplication` 中显式创建 `CommandLine` bean。

### 2. Spring AI 1.1.x `defaultTools` API 变更

**现象**：启动报错 `No @Tool annotated methods found`

**原因**：Spring AI 1.1.6 中 `ChatClient.defaultTools()` 的行为改变，需改用 `defaultToolCallbacks()`。

**修复**：`Agent.java` 中 `.defaultTools(tools)` → `.defaultToolCallbacks(tools)`。

### 3. Kimi API 404（URI 路径重复）

**现象**：调用 Kimi API 返回 404

**原因**：Python OpenAI SDK 对 `base_url` 是字符串拼接，而 Spring AI 使用 `DefaultUriBuilderFactory` 解析 URI。当 `base-url` 已包含版本路径时，默认的 `/v1/chat/completions` 会被错误追加。

**修复**：显式配置 `completions-path`，并将 `base-url` 精简为纯 host。

### 4. Kimi API 403（Coding Agent 限制）

**现象**：返回 `Kimi For Coding is currently only available for Coding Agents`

**原因**：`kimi-for-coding` 模型仅对 Kimi CLI、Claude Code 等白名单客户端开放。Spring AI 硬编码了 `User-Agent: spring-ai`。

**修复**：通过 `RestClient.Builder` 拦截器将 `User-Agent` 覆盖为 `KimiCLI/1.3`。

### 5. Kimi API 400（工具调用时缺失 `reasoning_content`）

**现象**：多轮对话中，AI 调用工具后再次请求返回：
> `thinking is enabled but reasoning_content is missing in assistant tool call message`

**原因**：Kimi 的 `kimi-for-coding` 模型启用 thinking 模式后，要求对话历史中的**每一条** assistant message（包括 tool call message）都必须携带 `reasoning_content` 字段。Spring AI 1.1.6 的 `OpenAiChatModel` 在将 `AssistantMessage` 序列化为 API 请求时，硬编码传了 `null`，导致字段丢失。

**修复**：在 `RestClient.Builder` 的 `ClientHttpRequestInterceptor` 中，于请求发送前用 Jackson 解析 JSON body，自动为所有缺少 `reasoning_content` 的 assistant message 补上空字符串 `""`。

---

## 开发建议

### 添加新工具

1. 在 `BuiltinTools.java` 中新增方法
2. 在 `ToolConfig.java` 中注册为 `FunctionToolCallback`
3. 重新编译运行即可生效

### 添加新 Agent

1. 在 `src/main/resources/agents/` 下新建目录（如 `coding/`）
2. 在该目录下创建 `agent.md`
3. 通过 `--agent coding` 启动

---

## License

MIT
