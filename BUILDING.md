# 纯净B站 · ZhiSou v1.5

非官方 Android 客户端，围绕搜索和播放设计。支持相关度排序、下拉换一批、触底加载、收藏与观看历史、弹幕、字幕、分 P、合集、长按二倍速及后台播放。剪贴板视频链接经确认后才打开。

## 工程

- `src/AndroidManifest.xml` 记录 Android 版本、权限、组件与链接入口。versionCode 41，最低 API 26，目标 API 35。
- `src/*.java` 包含应用、播放器、后台服务、网络、字幕、弹幕、进度和链接处理等源码。Java 包名为 app.focus.bsearch。
- `src/assets/focus.js` 负责页面适配、搜索、收藏等功能。`src/res/` 包含图标。
- `build.sh` 和 `dependencies.py` 是命令行构建配置。本项目原本使用 ECJ、D8、AAPT 和 zipalign，无需 Gradle。公开版去掉了私有签名步骤。

## 从源码构建

在 Linux 或 WSL 的 Linux 文件系统内安装 JDK 21、Python 3.9+、Bash、zip、Android SDK Platform 35 和 Build Tools 35.0.0。将 ANDROID_HOME 指向 SDK 根目录。例如已安装 Android 命令行工具后运行

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
sdkmanager --sdk_root="$ANDROID_HOME" "platforms;android-35" "build-tools;35.0.0"
bash build.sh
```

首次构建需要连接 Google Maven 与 Maven Central。脚本校验 SHA-256，并将下载文件缓存在 build/cache。可通过 BUILD_TOOLS 和 ANDROID_JAR 分别指定工具目录和平台 android.jar。生成文件为 `build/ZhiSou-1.5-unsigned.apk`。

APK 需要使用自己的密钥签名后才能安装。使用 Android Build Tools 的 apksigner，密钥文件请保存在仓库外，通过交互提示输入口令。

```bash
"$ANDROID_HOME/build-tools/35.0.0/apksigner" sign --ks "$KEYSTORE" --out build/local.apk build/ZhiSou-1.5-unsigned.apk
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose build/local.apk
```

KEYSTORE 为个人签名文件的绝对路径。不同签名无法覆盖原发布版。v1.5 的应用 ID tv.danmaku.bili 与官方客户端相同，签名不同，不能并存。独立开发时建议修改清单中的 package 为自己的应用 ID，保留组件完整类名。修改后部分外部应用的定向跳转可能无法使用。

## 依赖和限制

`dependencies.json` 逐项列出 group:artifact:version:类型 和对应下载文件的 SHA-256。编译器为 ECJ 3.36.0，Java 源级别 8。运行依赖包括 AndroidX Media3 1.5.1、Core、Annotation、Collection、ExifInterface、Tracing、Guava、FailureAccess 与 Kotlin 标准库。AAR 按原工程仅提取 classes.jar。随应用分发的声明保留于 src/assets/NOTICE.txt 和 Apache-2.0.txt。

搜索和登录依赖站点网页、网络与系统 WebView，页面改版或请求受限可能导致结果不完整。画质受账号权限和片源限制，倍速流畅度取决于硬件和缓冲。登录状态由使用者在设备上建立，源码未附用户会话。请勿提交 build 目录、签名文件、个人配置或登录信息。
