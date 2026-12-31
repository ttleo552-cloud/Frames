<div align="center">

# 一 卷

### F R A M E S

**拍完这一卷，再看。**

一款带胶片滤镜的 Android 相机 —— 36 张一卷，拍满了才回看。

<br>

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![CameraX](https://img.shields.io/badge/CameraX-1.4-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)

</div>

---

## ✦ 这是什么

**一卷 Frames** 把胶片相机的仪式感装进手机：全屏取景、胶卷条选滤镜、36 张计数器、橙色日期水印。没有即时预览的焦虑，拍完这一卷，再慢慢看。

## ✦ 胶卷

| 胶卷 | 英文名 | 气质 |
| --- | --- | --- |
| 暖金日常 | WARM GOLD 200 | 阳光、日常、暖洋洋 |
| 清透人像 | PORTRAIT 400 | 柔和肤色，清透干净 |
| 青绿街景 | TEAL STREET | 街道、阴天、青绿色调 |
| 复古褪色 | FADED 1986 | 褪色、旧照片、时间感 |
| 黑白粗颗粒 | MONO HP5 | 高反差黑白，粗颗粒 |
| 夜晚霓虹 | NEON 800T | 夜晚、灯牌、蓝紫霓虹 |

每款胶卷 = **色彩矩阵 + 色彩罩 + 暗角 + 颗粒**，定义在 [`FilmFilter.kt`](app/src/main/java/com/yamamoto/filmcamera/filter/FilmFilter.kt)，成片由 [`FilterEngine.kt`](app/src/main/java/com/yamamoto/filmcamera/filter/FilterEngine.kt) 全分辨率处理。

## ✦ 功能

- 📷 全屏取景，前后镜头切换，闪光灯 关 / 开 / Auto
- 🎞️ 胶卷条式滤镜选择，带齿孔的那种
- 🔢 36 张计数器，拍满自动换新卷
- 🧡 橙色日期水印，右下角小小一行
- 🖼️ 照片直接保存到系统相册 `Pictures/FilmCamera/`
- 🌑 深炭黑 + 米白 + 橙色，克制的现代界面，一点胶片细节

## ✦ 技术栈

- **Kotlin + Jetpack Compose + Material 3** —— 声明式 UI，内容占满屏幕，控件退到边缘
- **CameraX** —— Preview + ImageCapture，生命周期自动管理
- **ColorMatrix 滤镜引擎** —— MVP 阶段 CPU 处理，下一步迁 OpenGL ES 实时管线

## ✦ 运行

1. 用 Android Studio 打开本目录
2. 等待 Sync 完成（首次打开会自动生成 Gradle Wrapper）
3. 连接真机（Android 10+），Run ▶

> 相机类 App 建议用真机体验，模拟器没有真实镜头和闪光灯。

## ✦ 路线图

- [ ] **OpenGL ES 实时滤镜管线** —— 预览与成片共用同一套 shader / LUT
- [ ] **胶卷相册** —— 照片按“卷”组织，拍满一卷再回看
- [ ] **视频模式** —— VideoCapture + 同款胶片滤镜
- [ ] **视频播放器** —— Media3 ExoPlayer，手势快进 / 倍速 / 画中画
- [ ] 滤镜强度滑杆、自定义 `.cube` LUT 导入
- [ ] 画幅切换（3:2 / 4:3 / 1:1 / 16:9）、网格线、点击对焦

## ✦ 项目结构

```
app/src/main/java/com/yamamoto/filmcamera/
├── MainActivity.kt          # 入口 + 主题
├── ui/
│   └── FilmCameraScreen.kt  # 取景器、胶卷条、快门
└── filter/
    ├── FilmFilter.kt        # 6 款胶卷定义
    └── FilterEngine.kt      # 成片滤镜处理
branding/
└── make_logo.py             # 文字 Logo 生成脚本
```

---

<div align="center">

**一卷 Frames** · 拍完这一卷，再看。

</div>
