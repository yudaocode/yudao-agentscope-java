# 芋道兼容版变更记录

## 2.1.0-jdk8-preview-20261218

- 目标环境为 Spring Boot 2.7.18 和 JDK 8。
- JDK 8 全量回归（2026-12-18）覆盖 105 个模块，修复后分批安装通过，默认构建 14,558 项通过、142 项跳过。移除 Harness 测试中的 Java 17 编译参数。使用配套 Spring AI HTTP 兼容层的取消死锁修复，Kubernetes 沙箱模块 115 项测试通过，聚合包已安装。另跑 Durable 的 Alibaba AI 适配器 8 项和 Boot 2 消费测试 2 项，全部通过。启用 `-Ddocker.it=true` 后，真实容器文件传输、非 root 工作区权限恢复及记忆归档三组共 28 项通过，其中 12 项为默认跳过项。去重后14,570 项通过、130 项跳过。
- Durable 和 Redis 的 Durable 事件适配沿用源码构建的发行范围。
- 上游提交 `eac76b3fcb67`，兼容分支提交 `311e7fb0b8cf`。

## 后续开发 · 2026-12-18

- JDK 8 全量回归（2026-12-18）覆盖 105 个模块，修复后分批安装通过，默认构建 14,558 项通过、142 项跳过。移除 Harness 测试中的 Java 17 编译参数。使用配套 Spring AI HTTP 兼容层的取消死锁修复，Kubernetes 沙箱模块 115 项测试通过，聚合包已安装。另跑 Durable 的 Alibaba AI 适配器 8 项和 Boot 2 消费测试 2 项，全部通过。启用 `-Ddocker.it=true` 后，真实容器文件传输、非 root 工作区权限恢复及记忆归档三组共 28 项通过，其中 12 项为默认跳过项。去重后14,570 项通过、130 项跳过。

- 同步上游 `eac76b3fc`。2.1.0 开发版已回归 Durable 存储、Worker 和 RocketMQ 调度逻辑。RocketMQ 使用测试夹具。原 `agentscope-extensions-durable-http` 的协议实现已迁入 `agentscope-durable-runtime`，包名改为 `io.agentscope.durable.http`。服务端用 WebMVC 或 WebFlux starter 显式注册路由和授权策略，见 [Boot 2 示例](compatibility-tests/boot2-durable)。JDK 8 分支适配了 Durable Web 自动配置和 OpenAI Java SDK 5.0.1，部分 JFR 诊断事件改用 java.util.logging，未提供完整 JFR 事件。Durable 的 Spring AI 适配器需要先安装芋道 Spring AI `2.1.2-jdk8-SNAPSHOT`，可选的 `-Pdurable-saa` 还需要芋道 Alibaba AI `2.1.0.2-jdk8-SNAPSHOT`。两组适配器测试分别通过 12 和 8 项。

## 2.1.0-jdk8-preview-20261202
- 目标环境为 Spring Boot 2.7.18 和 JDK 8。
- 同步 Durable 单写入者模型、Harness 子任务唤醒、OpenAI 流恢复与 AgentRun 沙箱状态解析。
- Durable 和 Redis 的 Durable 事件适配沿用源码构建的发行范围。
- 上游提交 `9cfeaad4bff6`，兼容分支提交 `d5d888beda87`。

## 2.1.0-jdk8-preview-20261128

- 目标环境为 Spring Boot 2.7.18 和 JDK 8。
- 更新 Durable 和 Harness。在 JDK 8 适配本地 Shell 进程回收及新版 HTTP 夹具。
- 沿用上一批公开模块范围。Durable 及 Redis 的 Durable 事件适配从开发分支源码构建。
- 上游提交 `5ef06fab959b`，兼容分支提交 `2bce485596ac`。

## 2.1.0-jdk8-preview-20261120 · 2026-11-20

[Git tag](https://github.com/yudaocode/yudao-agentscope-java/tree/v2.1.0-jdk8-preview-20261120) · [Maven Central BOM](https://central.sonatype.com/artifact/cn.iocoder.agentscope/agentscope-bom/2.1.0-jdk8-preview-20261120)

- 修复 Alpine BusyBox tar 在非 root 沙箱恢复工作区时丢失组和其他用户权限。解包子进程使用专用 umask，应用进程的 umask 保持原样。
- JDK 8、17、25 用真实非 root 容器验证冷恢复后目录、文本文件和脚本权限，并在恢复后的容器里成功执行脚本。

适用于 Spring Boot 2.7.18 和 JDK 8。

上游提交 `21be74a8a`，兼容分支源码 `22cffb604`。

公开制品沿用上一版范围。开发中的 Durable 模块继续从源码安装。

Java 8 的 Spring AI JSON、HTTP 与 MCP 兼容依赖使用 Central 已有的 `2.1.0-jdk8-preview-20261119`。
