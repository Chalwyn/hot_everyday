# 今日热点使用说明

## 安装要求

- Android 8.0（API 26）或更高版本
- 手机能够正常访问网络

## 安装方法

1. 在 GitHub Releases 页面下载最新版 APK。
2. 在手机上打开 APK。
3. 如果系统拦截安装，请允许浏览器或文件管理器“安装未知应用”。
4. 安装完成后，打开“今日热点”。

## 界面示例

| 微博热搜 | 知乎热榜 | 抖音完整榜单 |
| --- | --- | --- |
| <img src="assets/screenshot-weibo.png" width="280" alt="微博热搜页面"> | <img src="assets/screenshot-zhihu.png" width="280" alt="知乎热榜页面"> | <img src="assets/screenshot-douyin-list.png" width="280" alt="抖音完整榜单页面"> |

## 基本操作

### 查看不同平台

打开 App 后，点击页面顶部的平台标签，可以切换：

- 微博
- 知乎
- 百度
- B站
- 抖音

首次打开时只加载微博。切换平台后，App 才会加载对应平台的热榜。

### 刷新热榜

点击热榜右侧的“刷新”按钮，可以立即更新当前平台的数据。

同一平台的数据会缓存五分钟。五分钟内正常切换回来时使用缓存，不会重复请求；手动点击“刷新”会立即重新请求。

App 不会每天定时刷新，也不会在后台自动消耗接口额度。

### 打开热点

点击任意热点条目，App 会调用系统浏览器打开原始内容。如果手机没有可用浏览器，将显示提示信息。

## 是否需要 API Key

当前版本使用 UAPI 匿名访客接口：

- 不需要注册账号
- 不需要填写 API Key
- 安装后可以直接使用

访客额度通常按公网 IP 计算。同一家庭、公司、学校或公共 Wi-Fi 下的设备可能共用额度。手机流量也可能使用运营商共享出口。

接口额度、限流和匿名访问规则由 UAPI 决定，后续可能发生变化。

## 从源码构建

开发环境要求：

- Android Studio 当前稳定版
- JDK 17 或更高版本
- Android SDK 36

使用 Android Studio 打开项目根目录，等待 Gradle 同步完成后运行 `app`。

也可以使用命令行构建：

```bash
./gradlew assembleDebug
```

默认 APK 输出位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

执行测试、Lint 并生成用于 GitHub Releases 的 APK：

```bash
./gradlew clean testDebugUnitTest lintDebug packageVerifiedDebugApk
```

输出位置：

```text
dist/hot_everyday-v0.2.2-debug.apk
```

## 常见问题

### 热榜加载失败

请检查网络连接并点击“再试一次”。如果仍然失败，可能是 UAPI 临时不可用、当前 IP 额度耗尽或接口限流。

### 热榜没有立即变化

平台热榜由数据来源服务更新，App 刷新成功不代表榜单内容一定发生变化。

### 能否安装到 iPhone

不能。当前项目只支持 Android。
