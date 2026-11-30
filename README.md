# Minecraft Mods

Yuashie 的 Minecraft Java 版 Fabric 模组开源项目集合。

首个项目是 **Yuashie Core**（模组 ID：`yuashie_core`）。当前开发候选为 **0.1.0-alpha.2**，提供模组加载入口、客户端隔离、配置文件和状态/重载命令；尚未加入物品、方块或玩法，未发布安装包。

## 开发环境

- JDK **25**（Java 11、17、21 均不适用）
- Minecraft **26.2**
- Fabric Loader **0.19.5**
- Fabric API **0.161.0+26.2**
- Fabric Loom **1.18.1**，Gradle **9.7.1**
- IntelliJ IDEA 或其他支持 Gradle 的 Java IDE

依赖版本统一放在 [gradle.properties](gradle.properties)。本项目沿用 26.2，其他 Minecraft 版本需单独迁移和验证。

## 快速开始

```bash
git clone https://github.com/southkite2023/Minecraft-Mods.git
cd Minecraft-Mods
java -version
./gradlew build
./gradlew :yuashie-core:runClient
```

Windows 使用 `gradlew.bat` 替换 `./gradlew`。IDE 中打开仓库根目录，并将项目 SDK 和 Gradle JVM 都设置为 JDK 25。第一次构建需联网下载 Gradle、Minecraft 和 Fabric 依赖。

生成的模组位于 `mods/yuashie-core/build/libs/`；安装时使用不带 `-sources` 后缀的 JAR，同时安装对应版本的 Fabric Loader 和 Fabric API。

## 仓库结构

```text
Minecraft-Mods/
├── mods/yuashie-core/
│   ├── build.gradle
│   └── src/
│       ├── main/      # 客户端和专用服务器共享的逻辑、模组元数据
│       └── client/    # 渲染、界面等客户端专用逻辑
├── docs/             # 架构及开发说明
├── gradle/wrapper/   # 固定版本的 Gradle Wrapper
└── .github/workflows/build.yml
```

## 自动构建

推送到 main 或提交 Pull Request 时，GitHub Actions 使用 Java 25 构建，并保存 JAR 构建产物。请以 [Actions 的实际结果](https://github.com/southkite2023/Minecraft-Mods/actions)判断是否通过；构建成功不等于已完成游戏内测试。当前没有自动发布版本或部署服务器的步骤。

## 状态命令与配置

- `/yuashie status`：所有玩家可查看模组版本、Minecraft 版本、专用/集成服务器类型及状态文案，不修改世界。
- `/yuashie reload`：需要 Minecraft 的 moderator 权限（通常为 OP 等级 2），重新读取配置，无需重启服务器。

首次加载会在 Fabric 配置目录创建 `yuashie_core.properties`：

```properties
status-message=Ready
```

`status-message` 支持 UTF-8 文本，须为 1–120 个字符的单行内容。已有文件及未知字段不会被重写。重载失败时保留上一份有效配置；首次加载失败时使用默认文案并记录日志，原文件保留供修正。配置不包含凭据，也不改变游戏规则。

构建中的 `configTest` 覆盖默认文件创建、UTF-8、保留未知字段、无效值与读取失败后的旧配置保留；可单独运行 `./gradlew :yuashie-core:configTest`。

## 运行验收

1. 启动开发客户端，确认日志出现 `Yuashie Core initialized.`。
2. 在本地启动专用服务器，验证共享逻辑不依赖客户端类。
3. 用 `/yuashie status` 检查当前版本与配置；修改文案后执行 `/yuashie reload`，再检查状态。无效配置应报告失败且继续显示旧文案。
4. 新增物品、方块或其他玩法前另行确定范围；当前模组不安装到既有纯净生产服。

架构约定见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)，贡献流程见 [CONTRIBUTING.md](CONTRIBUTING.md)。

## 许可证

本项目原创代码采用 [MIT](LICENSE) 许可证。Gradle Wrapper 等第三方文件保留各自许可证，见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

参考：[Fabric 官方 26.2 示例](https://github.com/FabricMC/fabric-example-mod/tree/26.2)、[Fabric 开发文档](https://docs.fabricmc.net/develop/getting-started/project-structure)。
