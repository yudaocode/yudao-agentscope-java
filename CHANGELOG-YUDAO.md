# 芋道兼容版变更记录

## 2.1.0-preview-20261218

- 目标环境为 Spring Boot 3／4 和 JDK 17、25。
- JDK 25 全量回归（2026-12-18）默认 121 个模块安装成功，15,041 项通过、250 项跳过。结果与同一源码线的 JDK 17 一致。启用 `-Ddocker.it=true` 后，真实容器文件传输、非 root 工作区权限恢复及记忆归档三组共 28 项通过，其中 12 项为默认跳过项。去重后15,053 项通过、238 项跳过。
- Durable 和 Redis 的 Durable 事件适配沿用源码构建的发行范围。
- 上游提交 `eac76b3fcb67`，兼容分支提交 `59cabf15a481`。

## 后续开发 · 2026-12-18

- JDK 25 全量回归（2026-12-18）默认 121 个模块安装成功，15,041 项通过、250 项跳过。结果与同一源码线的 JDK 17 一致。启用 `-Ddocker.it=true` 后，真实容器文件传输、非 root 工作区权限恢复及记忆归档三组共 28 项通过，其中 12 项为默认跳过项。去重后15,053 项通过、238 项跳过。

- JDK 17 全量回归（2026-12-18）默认 121 个模块安装成功，15,041 项通过、250 项跳过。包含 Harness、Durable 恢复和沙箱模块的默认测试。启用 `-Ddocker.it=true` 后，真实容器文件传输、非 root 工作区权限恢复及记忆归档三组共 28 项通过，其中 12 项为默认跳过项。去重后15,053 项通过、238 项跳过。

- 同步上游 `eac76b3fc`。2.1.0 开发版已回归 Durable 存储、Worker 和 RocketMQ 调度逻辑。RocketMQ 使用测试夹具。

## 2.1.0-preview-20261202
- 目标环境为 Spring Boot 3／4 和 JDK 17、25。
- 同步 Durable 单写入者模型、Harness 子任务唤醒、OpenAI 流恢复与 AgentRun 沙箱状态解析。
- Durable 和 Redis 的 Durable 事件适配沿用源码构建的发行范围。
- 上游提交 `9cfeaad4bff6`，兼容分支提交 `fd068468e65e`。

## 2.1.0-preview-20261128

- 目标环境为 Spring Boot 3／4 和 JDK 17、25。
- 更新 Durable 和 Harness。在 JDK 8 适配本地 Shell 进程回收及新版 HTTP 夹具。
- 沿用上一批公开模块范围。Durable 及 Redis 的 Durable 事件适配从开发分支源码构建。
- 上游提交 `5ef06fab959b`，兼容分支提交 `8e92f07544cd`。

## 2.1.0-preview-20261120 · 2026-11-20

[Git tag](https://github.com/yudaocode/yudao-agentscope-java/tree/v2.1.0-preview-20261120) · [Maven Central BOM](https://central.sonatype.com/artifact/cn.iocoder.agentscope/agentscope-bom/2.1.0-preview-20261120)

- 修复 Alpine BusyBox tar 在非 root 沙箱恢复工作区时丢失组和其他用户权限。解包子进程使用专用 umask，应用进程的 umask 保持原样。
- JDK 8、17、25 用真实非 root 容器验证冷恢复后目录、文本文件和脚本权限，并在恢复后的容器里成功执行脚本。

适用于 Spring Boot 3／4 和 JDK 17／25。

上游提交 `21be74a8a`，兼容分支源码 `a9aa17bef`。

公开制品沿用上一版范围。开发中的 Durable 模块继续从源码安装。
