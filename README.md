# ai助手

本仓库保存 2026-11-30 整理的项目源码副本。

- `AiService/`：RAG、Agent Skills、工具调用、MCP、会话记忆及前端资源。
- `Common/`：AI 服务所依赖的公共模块。
- `pom.xml`：仅构建上述两个模块的父项目。

使用 Java 17 / Maven；在根目录运行 `mvn -pl AiService -am package -DskipTests`。运行前配置 Redis、PostgreSQL/ParadeDB、模型 API、邮箱及 Nacos 等服务。

## 配置与范围

上传副本已将发现的配置密码、API 密钥及 Java 密钥常量改为环境变量或占位符。变量清单见 `.env.example`；该文件不会自动被 Spring 加载，请在系统环境或 IDE 中设置。部分辅助脚本中的占位符需在本地补齐。原工程未被修改。

已排除构建输出、依赖目录、IDE/代理缓存、运行日志、部分测试数据与个人交接笔记。不包含原有 Git 历史。本副本尚未进行完整编译和集成运行验证。

## 仓库存储方式

当前上传的是 `ai-assistant-source.zip` 源码压缩包，解压后保留完整项目目录结构；仓库尚未按目录展开源码，后续可使用 Git 提交解压后的文件。
