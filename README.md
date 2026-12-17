# Coogle

让国行版ColorOS更加Google，适配ColorOS 16 / 17。

## 功能

- **Hey Google**：补全国行系统的 Google 语音唤醒支持。
- **Google 智能镜头**：补全「说话」与「创建」、快捷键智能镜头及相机相册智能镜头入口。
- **系统导航方式**：补全设置中的导航选项，支持圈定即搜和左/右下角向内滑动呼出数字助理。
- **Google 搜索框**：启用桌面底部 Google 搜索框。
- **Google 钱包**：支持双击电源键呼出 Google 钱包卡片，需将 Google 钱包设置为默认付款应用。
- **Android Auto**：通过附属模块按需将完整版 Android Auto 固化为特权系统应用，并补全车载投屏权限配置与「连接与共享」原生入口。
- **锁屏快捷入口**：补全 Google 数字助理（支持原生 Gemini 图标）、电子钱包、扫描二维码和家居控制。
- **控制中心**：补全原生钱包、二维码扫描入口。
- **移除 GMS 对国行的使用限制**：移除国行 GMS 限制标记。
- **设置底部显示 Google 服务**：补全系统设置底部及顶层 Google 服务入口。
- **作用域自检**：自动检测已启用功能的 LSPosed 缺失作用域并支持一键补全。

## Coogle 附属模块

整合 Google 系统应用固化、Android Auto 按需特权固化、Hotword 注册组件和圈定即搜实时翻译配置（KernelSU 常规挂载，以及 NoMount / Hybrid Mount 的 VFS 运行时方案）。

可在应用主页或设置页独立管理附属模块安装与更新，开启 Hey Google 或 Android Auto 时自动同步附属模块组件配置。

Google 固化与圈定即搜实时翻译配置默认开启，语音组件与 Android Auto 固化由应用内对应开关同步控制；关闭开关后，重启即停止挂载对应可选组件。首次安装时可选组件默认关闭，避免未与开关同步就执行挂载。

## ColorOS 16 注意事项（踩坑记录）

- 本仓库是在上游 v1.5.3（仅 ColorOS 17）基础上重新移植的 ColorOS 16 / 17 版本，附属模块 `payloadRevision=12`。
- 附属模块在 metamodule 下**不要挂载静态 `/product/overlay/CoogleContextualSearch`**。ColorOS 16 应用命名空间看不到它时，zygote 会因 `Failed open(/product/overlay/CoogleContextualSearch/CoogleContextualSearch.apk)` 反复崩溃，表现为黑屏/无 UI。脚本已自动将静态 overlay 停放，开机后由 `runtime-translate.sh` 使用 `cmd overlay fabricate` 启用运行时 overlay，不要改回静态挂载。
- Hybrid Mount 的 `magic` 模式挂载在 ColorOS 16 的 app mount namespace 中不可见（`ResourcesManager failed to add asset path`，HotwordEnrollment 会因 `GraphicsEnvironment` 空指针崩溃）。请将附属模块切到 VFS：
  ```toml
  # /data/adb/hybrid-mount/config.toml
  [rules.coogle_companion]
  default_mode = "vfs"
  ```
- VFS 与 magic 不能在同一父目录冲突：若同时启用了 magic 挂载 `/system/etc` 的模块（如 `coloros_telemetry_blocker` 的 hosts），也要将该模块设为 VFS，否则 Hybrid Mount 会报 `plan conflict at "/system/etc"` 并中止全部挂载：
  ```toml
  [rules.coloros_telemetry_blocker]
  default_mode = "vfs"
  ```
- Vector 必须同时启用 NeoZygisk（`zygisksu`）和 `zygisk_vector`。只启用 `zygisk_vector` 会导致 VectorService 注入 system_server 失败并反复重启 system_server（表现为 SIM 卡密码页反复软重启或黑屏）。
- ColorOS 16 上 DSP 音频补丁（`system/odm/etc/resourcemanager.xml`）默认停放不启用，避免 OPLUS HAL 死锁；Hey Google 使用软件唤醒检测。
- 模块导致无法开机时，可在开机出现标志后连按音量下键 3 次以上进入 KernelSU 内置安全模式（全部模块禁用），再逐个排查。

## 致谢

部分代码参考 [ONextBox](https://github.com/MiToverG422/ONextBox) 和 [LuckyTool](https://github.com/luckyzyx/LuckyTool)。

UI 设计参考 [KernelSU](https://github.com/tiann/KernelSU) 和 [LSPosed](https://github.com/LSPosed/LSPosed)，COUI 风格界面使用 [COUI](https://github.com/suqi8/coui) 组件库。

感谢以上项目的开发者与贡献者。

作者：**zopulus**\
开源协议：**GPL-3.0**
