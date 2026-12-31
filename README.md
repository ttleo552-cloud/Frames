<div align="center">

# 一 卷

### F R A M E S

**拍完这一卷，再看。**

一款成熟的胶片拍摄软件 —— 89 款社区公开胶片 LUT、特色相机 + 减色密度管线、135 胶片条选卷、36 张一卷。

<br>

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![CameraX](https://img.shields.io/badge/CameraX-1.4-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Version](https://img.shields.io/badge/Version-0.4.0-FFC400?style=for-the-badge)

**[⬇ 下载最新版 APK](https://github.com/ttleo552-cloud/Frames/releases/latest)**

</div>

---

## ✦ 这是什么

**一卷 Frames** 把胶片相机的仪式感装进手机：全屏沉浸取景、奶油白控制舱、一条真正的 135 胶片条选滤镜——黑片基、双排齿孔、黄色边字、帧号递增，滑动吸附居中。换卷有帘幕、拍后有过片、拍满有回卷。没有即时预览的焦虑，拍完这一卷，再慢慢看。

## ✦ 特色相机 + 减色密度管线（主角）

胶卷 LUT 只是底层色彩库，特色来自整套人格——**相机决定性格、减色密度管线决定照片感、胶卷决定底色**，默认打开就是特色组合。颜色引擎不是 RGB 染色，而是自研减色密度模型：linear 输入 → 曝光/滤色增益（有界 auto-print ±0.7EV）→ 负片三层 H&D 密度曲线 + DIR 耦合 + 染料串扰 + 橙色遮罩 → 印相曲线 → 显示编码。饱和度随密度走、肤色与白位受遮罩补偿保护，预览 AGSL 与成片 CPU 共用同一公式：

- 📸 **相机货架 15 台**（参数化预设，自有名字）：**暖黄35**（默认）/ 绿调负片 / 蓝绿街头 / 夏日经典 / 日落夜景 / 一次性98 / CCD千禧 / 即时白边 / 半格双联（真两拍）/ 中画幅67 / 旁轴暖调 / 红外梦境 / 玩具120 / 齿孔全景 / 经典135。每台有配色机身卡 + 样张缩略图 + 一句话性格；切换自动带推荐胶卷 + 默认招牌色 + 画幅/边框/日期，改胶卷不重置相机。鱼眼为配件镜头
- 🎨 **九款印相滤色**：暖印 / 冷印 / 琥珀印 / 浓印 / 桃粉印 / 钨丝印 / 绿调印 / 蓝调印 / 红外印——放大机滤色与印相曝光差异，并入密度管线参数，不再整图染色；可切「无」
- ✨ **配件开关**：星芒、灰尘划痕、棱镜（RGB 分离）、鱼眼镜头、随机光漏，可与任意相机叠加
- 📷 **照片感觉层**：胶片影调曲线（抬黑 toe + 高光软肩 rolloff，压缩动态范围去 HDR 味）、高光扩散 glow、去锐化柔焦、边缘色散 CA、成团彩色银盐颗粒（暗部粗高光细、种子随机）、直闪 falloff；每台相机参数不同，配方里「感觉强度」可调。招牌色为选择性调色：肤色保护、白位奶油白、分离色调克制

## ✦ 胶卷：89 款社区公开 LUT，全原名

双来源社区公开集：t3mujinpack（MIT）51 款 + RawTherapee Film Simulation Collection 精选（Pat David 等，CC BY-SA 4.0）38 款，**保留原始胶片名，不自创滤镜名**。每款 = 真实胶片 LUT 查表 + 银盐颗粒 + 高光光晕 + 暗角，预览（AGSL 着色器）与成片共用同一套管线；胶片条每一帧都是内置样张套上该胶卷的真实效果，一眼看出区别。

| 分类 | 数量 | 代表 |
| --- | --- | --- |
| 彩负 COLOR NEGATIVE | 28 | Kodak Portra 400、Kodak Gold 200、Fuji Superia 400、Agfa Vista 200 |
| 反转 COLOR SLIDE | 18 | Fuji Velvia 50、Fuji Provia 100F、Kodak Ektachrome 100 VS、Kodak Kodakchrome 64 |
| 黑白 BLACK AND WHITE | 25 | Ilford HP5 Plus 400、Kodak Tri-X 400、Kodak HIE 红外、Fuji FP-3000b |
| 特色 SPECIAL | 18 | Polaroid PX-70、Fuji FP-100c、Lomography X-Pro / Redscale、CreativePack 六款 |

品牌色系统一眼分辨：**Kodak 黄→橙红、Fuji 绿→青、Ilford 黑→灰、Agfa 红→钴蓝**（黑白卷自动转为品牌暗色版）。

## ✦ 0.4.0 界面

- 🎞️ **135 胶片条选卷** —— 黑片基横贯、双排齿孔、黄色边字（品牌 / 帧号 12A / 系列 ISO），每帧是样张实拍效果；滑动带惯性、停下吸附居中并自动选中，选中帧放大抬起、金边亮起
- 🌕 **奶油白控制舱** —— 大圆角顶边、黑字大字重排版、等宽小标签、彩色贴纸徽章，与取景强对比
- 📷 **全屏沉浸取景** —— 画面铺满上部，顶部渐变暗罩 + 玻璃拟态圆钮（闪光灯 / 网格 / 定时 / 画幅），黄色「一卷 FRAMES」徽章
- 🔴 **橙红→金黄渐变快门** —— 黑圈 + 白环，按下缩放 + 震动
- 🎨 **四主题可切换**（设置页迷你预览卡，点选即时切换、持久化）：A 奶油潮流（默认）/ B 黑胶暗房 / C 包装 Y2K / D 极简专业（未选中帧灰阶、选中彩色）
- 🎬 **胶卷动画全套** —— 开机片头（leader）抽出、换卷帘幕合拢、拍后过片卷动 + 计数器翻牌 + 缩略图滑入、36 张拍满回卷动画

## ✦ 拍摄功能

- 🎯 **点击对焦**（对焦框动画）+ **曝光补偿滑杆**（对焦后出现，范围自动钳制）
- 🔍 **双指变焦** + 倍数指示（点按回 1.0×），切换镜头自动重置
- ▦ **网格线**（三分法）开关
- ⏱️ **定时拍摄** 0 / 3 / 10 秒，大数字倒计时，可取消
- 🖼️ **画幅切换** FULL / 3:2 / 1:1 / 16:9，取景框线提示，成片中心裁切
- 👈 **左右滑取景快速换胶卷**，胶卷名大字弹出；**长按取景看原图对比**
- ❤️ **收藏胶卷** + 分类 全部 / 收藏 / 彩负 / 反转 / 黑白
- 📚 **胶卷库**（接触印相式网格）：今日三卷（日期轮换）、场景快捷筛选（夜景 / 人像 / 街头）、搜索 89 款、随机一卷
- 🎲 **随机一卷** —— 老虎机式翻牌选卷，长按骰子只在收藏里抽
- ℹ️ **胶卷信息卡** —— 长按任意一帧：类型 / ISO / 适合场景 / 曝光建议 + 样张大图（长按看原图）

## ✦ 配方调节

设置弹层（齿轮钮）收纳四主题选择 + 配方调节 + 震动开关 + 关于；配方区含当前胶卷信息卡（名称 / 类型 / ISO / 颗粒与光晕强度条）+：

- **六轴配方**：滤镜强度 0–100%（默认 82%）、颗粒 0–200%、光晕 0–200%、暗角 0–200%、冷暖 Warmth -100..+100、褪色 Fade，预览（AGSL）与成片同步，默认中性不改变胶卷原味
- **我的配方**：胶卷 + 六轴 + 光漏/边框/日期印命名保存，一键套用、可删除，胶卷库也有入口
- **导入自定义 LUT**：胶卷库导入 .cube 文件，解析重采样后出现在「自定义」分类，样张缩略图同样生成，存本机
- **随机光漏** —— 边缘暖色漏光，每张位置不同
- **相框边框** 无 / 白边 / 黑边，底边印胶卷名 · 张数 · 日期
- **日期印**开关、网格线开关
- 全部设置**持久化**：胶卷、分类、收藏、画幅、闪光灯、配方……重启恢复

## ✦ 瑕疵种子

每张照片生成随机种子，驱动颗粒、光漏位置、暗角微差——每张都略有不同，像真胶片。种子写进文件名（`FILM_20261231_120000_s1234.jpg`），便于复现同一张的瑕疵。

## ✦ 技术栈

- **Kotlin + Jetpack Compose + Material 3** —— 声明式 UI，弹簧动画 + 分级震动
- **CameraX** —— Preview + ImageCapture，点击对焦 / 曝光补偿 / 变焦走 CameraControl
- **AGSL 实时预览管线**（API 33+）—— LUT 查表 + 颗粒 + 暗角 + 光晕近似；低版本退回色罩 + 颗粒覆盖，成片始终走完整管线
- **成片管线** —— LUT → 高光光晕（模糊叠加）→ 银盐颗粒 → 暗角 → 光漏 → 日期印 → 边框，全分辨率 CPU 处理
- **自动更新** —— 启动静默检查 GitHub Releases，有新版弹窗
- 照片保存到系统相册 `Pictures/FilmCamera/`，缩略图即时显示、点开进相册

## ✦ 运行

1. 用 Android Studio 打开本目录
2. 等待 Sync 完成
3. 连接真机（Android 10+），Run ▶

> 相机类 App 建议用真机体验，模拟器没有真实镜头和闪光灯。正式签名密钥在本地 `keystore.properties`（不入库），没有密钥时 release 自动退回 debug 签名，克隆下来也能编。

## ✦ 路线图

### 0.5 方向

- [ ] **可选冲洗模式**（招牌）—— 整卷拍完揭晓 / 次日揭晓，**默认即时、不强制等待**
- [ ] 双重曝光
- [ ] 导入照片套胶卷 + 重新冲洗
- [ ] 配方 Kit + 二维码分享
- [ ] 整卷接触印相长图导出
- [ ] 配件层（日期印样式、边框印字等）
- [ ] 桌面小组件
- [ ] Character + Warmth 双轴微调

### 明确不做

- ❌ 强制等待（拍完不让看）
- ❌ 整屏拟物机身
- ❌ 逐卷付费墙
- ❌ 社区点赞流
- ❌ CCD / VHS 大而全

## ✦ 项目结构

```
app/src/main/java/com/yamamoto/filmcamera/
├── MainActivity.kt            # 入口 + 主题 + 自动更新弹窗
├── ui/
│   └── FilmCameraScreen.kt    # 取景器、135 胶片条、控制舱、胶卷库、配方
├── filter/
│   ├── FilmFilter.kt          # 51 款社区胶片定义（原名）
│   ├── Lut.kt                 # LUT 加载与查表
│   ├── FilmShader.kt          # AGSL 预览着色器
│   └── FilterEngine.kt        # 成片管线（LUT/光晕/颗粒/光漏/边框/种子）
└── update/
    └── UpdateChecker.kt       # GitHub Releases 自动更新
app/src/main/assets/
├── luts/                      # t3mujinpack LUT 资产（MIT）
└── sample/                    # 内置样张（胶片条帧预览）
branding/
└── make_logo.py               # 文字 Logo 生成脚本
```

## ✦ 致谢

胶片 LUT 来自 t3mujinpack（MIT）与 RawTherapee Film Simulation Collection（CC BY-SA 4.0），保留原始胶片名。详见 `THIRD_PARTY_NOTICES.md`。

---

<div align="center">

**一卷 Frames** · 拍完这一卷，再看。

</div>
