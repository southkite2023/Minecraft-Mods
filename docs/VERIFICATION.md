# 0.1.0-alpha.2 验证记录

日期：2026-11-30，Asia/Shanghai。此版本为未发布的开发候选。

## 环境与构建

- macOS ARM64，已有 Minecraft 运行时提供的 JDK 25.0.5.1。
- Minecraft 26.2、Fabric Loader 0.19.5、Fabric API 0.161.0+26.2、Loom 1.18.1、Gradle 9.7.1，均沿用仓库固定版本。
- `build` 成功，共用代码和客户端代码均编译通过，`configTest` 通过。
- 配置检查覆盖缺失文件创建、UTF-8 文案、保留未知字段、空值、超长内容、控制字符、无效转义和 I/O 失败；失败时保留上一份有效配置及原文件。
- 本机 Java 访问 Maven Central 返回 403，而系统 curl 正常。验证时通过仅监听本机的临时传输适配器读取同一官方仓库，保留 HTTPS 校验；适配器不在项目配置中，验证后已停止。

## 专用服务器实际运行

使用忽略的开发目录 `mods/yuashie-core/run` 和独立世界 `verification-world`，仅监听 `127.0.0.1:25569`。本地开发实例使用离线模式供开发客户端连接，不代表正版认证验收；没有连接或改动生产服务器。

实测结果：

1. Fabric 在 SERVER 环境加载 `yuashie_core 0.1.0-alpha.2`，世界加载完成。
2. 控制台 `yuashie status` 返回 `Yuashie Core 0.1.0-alpha.2 | Minecraft 26.2 | dedicated server | Ready`。
3. 将文案改为 `本机验证通过` 后执行 `yuashie reload` 成功，再次查询显示新文案。
4. 将文案改为空值，重载明确失败；再次查询仍显示上一份有效文案，原文件没有被覆盖。
5. 恢复有效文件后再次重载成功，最后正常 `stop` 保存并退出。验证端口已关闭。

## 客户端实际运行与限制

- 独立开发客户端在 CLIENT 环境启动，日志确认通用入口和客户端入口均完成初始化，图形纹理与音频资源加载完成。
- 启动资源复用了已安装游戏中 SHA-1 和大小匹配的素材，并复制到开发缓存；没有修改正式游戏资源、账号配置或存档。
- 自动界面工具未能识别 Gradle 启动的 Java 窗口，因此没有完成界面操作、实际入服或普通玩家权限验收，也不能声称已验证集成服务器命令。
- 开发客户端已退出。Minecraft 渲染器产生了驱动属性警告及开发账号 Realms 授权提示；这些信息不能视为真实账号登录测试。
- 生产服务器保持原版目标；本候选只针对 26.2，不代表兼容生产服的 26.3。

## 依据

- [Fabric 26.2 命令文档](https://docs.fabricmc.net/26.2/develop/commands/basics)
- [Fabric 26.2 官方命令示例](https://github.com/FabricMC/fabric-docs/blob/main/reference/26.2/src/main/java/com/example/docs/command/ExampleModCommands.java)

未加入物品、方块、玩法或自动部署流程。
