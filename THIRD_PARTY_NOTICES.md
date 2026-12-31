# 第三方声明

## 胶片 LUT

`app/src/main/assets/luts/` 下的胶片模拟 HaldCLUT 来自
[t3mujinpack](https://github.com/t3mujin/t3mujinpack)（作者 João Almeida），
以 MIT License 发布，许可证全文见 `app/src/main/assets/luts/LICENSE-t3mujinpack.txt`。
本项目将其重采样为 Hald-6 尺寸，保留原始胶片名；与任何胶片厂商无关，
未获其背书。

## 胶片 LUT（RawTherapee 精选）

`app/src/main/assets/luts/` 下部分胶片模拟 HaldCLUT 来自
[RawTherapee Film Simulation Collection](https://rawpedia.pixls.us/film_simulation/)
（作者 Pat David、Pavlov Dmitry、Michael Ezra，版本 2015-09-20），
以 [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) 发布。
本项目将其从 Hald-12 重采样为 Hald-6 并以 base64 文本打包；
这些 LUT 文件本身仍以 CC BY-SA 4.0 分享。胶片商标名仅用于说明
模拟对象，与任何胶片厂商无关，未获其背书。
许可证声明见 `app/src/main/assets/luts/LICENSE-rawtherapee-cc-by-sa.txt`。

## 光谱烘焙 LUT（spectral_film_lut）

`app/src/main/assets/spectral/` 下的 33³ LUT 由
[spectral_film_lut](https://github.com/JanLohse/spectral_film_lut)
（作者 Jan Lohse）以 MIT License 发布的光谱胶片模拟离线烘焙生成：
逐台相机映射真实胶片 stock 与印相纸/印相光参数，烘焙为 LUT 后以
base64 文本打包。胶片商标名仅用于说明模拟对象，与任何胶片厂商无关，
未获其背书。

## AndroidX 库

本项目使用 AndroidX（Jetpack Compose、CameraX、ExifInterface 等），
以 Apache License 2.0 发布，版权归 The Android Open Source Project。

## ZXing

配方二维码生成使用 [ZXing](https://github.com/zxing/zxing) core 3.5.3，
以 Apache License 2.0 发布，版权归 ZXing 项目作者。
