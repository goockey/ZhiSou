# v0.1 历史源码

初次开发的 Java / WebView 工程，并非 v1.3 的原生播放器工程。
原构建脚本依赖本地 Android SDK、ECJ、D8、aapt、zipalign 及 apksigner；需自行安装依赖与生成签名密钥。发布时仅替换了签名参数与输出路径，不含私有签名密钥。生成的自签名 APK 不保证可覆盖历史版本。
