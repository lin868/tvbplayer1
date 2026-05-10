# TVB翡翠台直播 App

📺 手机 + Android TV 都能看翡翠台高清直播

## 📲 快速获取APK（用手机操作）

**第1步：** 手机打开 https://github.com/new
- 仓库名填：`TVBPlayer`
- 勾选 Public
- 点 Create repository

**第2步：** 在这个页面点 **uploading an existing file**
- 把下面我给你的 `TVBPlayer.zip` 解压
- 拖进去全部文件
- 点 Commit changes

**第3步：** 等3分钟
- 点顶部 **Actions** 标签
- 能看到正在编译
- 完成后点进去 → 找到 **TVBPlayer-APK** → 下载 `.apk` 文件

## 📦 项目结构
```
TVBPlayer/
├── .github/workflows/build.yml   ← 自动打包脚本
├── app/src/main/java/.../         ← Java主程序（ExoPlayer播放器）
├── app/src/main/res/              ← 图标、布局、主题
└── build.gradle                   ← Gradle构建配置
```

## 🔧 功能
- ✅ 5个直播源自动切换
- ✅ 手机/电视双适配
- ✅ 全屏沉浸播放
- ✅ 加载失败自动换源
