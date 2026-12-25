# IP Widget

> 本项目是基于 [**w2sv/WiFi-Widget**](https://github.com/w2sv/WiFi-Widget) 修改而来的**非官方分支版本**。
>
> - 原作者：**w2sv**（GitHub: [@w2sv](https://github.com/w2sv)）
> - 原项目：<https://github.com/w2sv/WiFi-Widget>
> - 本分支维护者（修改者）：[@jinxiansheng007](https://github.com/jinxiansheng007)
> - 原项目版权归原作者所有；本衍生版本继续遵循原项目的 **GNU General Public License v3.0**。
> - 本项目**不是**原作者的官方版本，与原作者及原项目维护者无关。

## 简介

IP Widget 是一个 Android 桌面小组件，用于查看当前网络连接信息。它基于 WiFi Widget 修改，增加了蜂窝网络（5G/4G）、VPN 识别、简体中文和应用内语言选择等功能。

- 应用名：**IP Widget**
- 包名（Application ID）：`com.ipwidget`
- 最低系统版本：Android 8.0（API 26）
- 目标/编译版本：Android 16/17（API 37.1）
- 许可证：GNU GPLv3（见 [LICENSE](LICENSE)）

## 与原项目的关系

| 项目 | 说明 |
|---|---|
| 原项目 | [WiFi Widget](https://github.com/w2sv/WiFi-Widget) |
| 原作者 | w2sv |
| 本仓库 | IP Widget，基于原项目源码修改 |
| 关系 | 非官方衍生版本，不是原作者发布 |
| 许可证 | 原项目使用 GPLv3，本衍生版本同样使用 GPLv3 |

## 本版本的主要修改

- 应用名改为 **IP Widget**，包名改为 `com.ipwidget`。
- 新增**简体中文**界面，并可在「设置 → 语言」中选择：
  - 跟随系统
  - English
  - 简体中文
- 新增**蜂窝网络（5G/4G）属性**：
  - 运营商
  - 网络制式（5G NR / 4G LTE / 3G / 2G）
  - 信号强度（dBm）
  - 信号格数
  - 蜂窝本地 IP
- 小组件和 App 主页会根据当前默认网络，自动在 Wi-Fi 与蜂窝信息之间切换。
- 新增 **VPN** 识别：VPN 活动时显示「VPN：已连接」，并继续显示底层 Wi-Fi 或蜂窝信息。
- 移除了原版中的捐赠、评分、分享、反馈、帮助翻译、其他应用、源码入口和 Legal 分组等界面入口。
- 保留原有的 Wi-Fi 属性、IP 地址、公网 IP、IP 归属地、ISP、ASN 等功能。

## 下载

可以从 [GitHub Releases](https://github.com/jinxiansheng007/IP-Widget/releases) 下载已构建的 APK。

## 构建

### 要求

- JDK 25
- Android SDK（compileSdk 37.1）
- Gradle 由仓库自带的 wrapper 下载，无需单独安装

### 构建 Debug APK

```bash
export JAVA_HOME=/path/to/jdk-25
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

生成的 APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

> Release 构建需要在 `keystore.properties` 和 `keys.jks` 中提供签名配置；本仓库不包含签名密钥。

## 安装

1. 下载或自行构建 APK。
2. 在 Android 设备上允许安装未知来源应用。
3. 安装后打开 **IP Widget**，将小组件添加到桌面。
4. 在 App 设置中按需勾选要显示的 Wi-Fi、蜂窝、VPN 等属性。

## 许可证与合规

- 本项目使用 **GNU General Public License v3.0**，完整文本见 [LICENSE](LICENSE)。
- 原项目版权：© 2022–2026 **w2sv**。
- 本项目包含基于原项目的修改内容。根据 GPLv3，分发本项目的修改版本（包括 APK）时，必须：
  - 保留 GPLv3 许可证和原作者版权声明；
  - 提供对应的完整源代码。
- 原项目的 `PRIVACY-POLICY.md`、`LICENSE` 等文件保留在本仓库中。

## 致谢

感谢 **w2sv** 开发并开源了 [WiFi Widget](https://github.com/w2sv/WiFi-Widget)。本项目的绝大部分功能与设计来自原项目。

---

## English Summary

**IP Widget** is an unofficial fork of [w2sv/WiFi-Widget](https://github.com/w2sv/WiFi-Widget), originally created by **w2sv**.

It adds cellular (5G/4G) details, VPN detection, Simplified Chinese localization, and an in-app language selector, while reusing the original Wi-Fi/IP widget features. The original project and this fork are licensed under **GPL-3.0**. This repository is not affiliated with or endorsed by the original author. Fork maintained by [@jinxiansheng007](https://github.com/jinxiansheng007).
