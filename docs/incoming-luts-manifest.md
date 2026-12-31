# incoming-luts 精选清单（38 款）

来源：RawTherapee Film Simulation Collection 2015-09-20（官方包 https://rawtherapee.com/shared/HaldCLUT.zip ，说明页 https://rawpedia.pixls.us/film_simulation/ ），作者 Pat David、Pavlov Dmitry、Michael Ezra。
许可：CC BY-SA 4.0（包内 README.txt 明示）。可商用、可再分发、可改编；条件：署名、附许可链接、说明改动，改编后的 LUT 文件本身须以 CC BY-SA 4.0 分享（ShareAlike 只及于 LUT 数据，不及于 App 代码与用户照片）。
处理：从官方包分段下载精选 38 款（未下 402MB 全包），Hald-12（1728×1728，144³ 网格）经立方空间三线性重采样为 Hald-6（216×216，36³ 网格），与现有 t3mujinpack 资产同格式，base64 文本存 `<id>.b64`；已逐个按 Lut.kt 逻辑验证可解码（边长 216=6³，像素序 r→g→b）。
分类统计：{'特色': 18, '反转': 3, '黑白': 13, '彩负': 4}。与现有 51 款无重名（现有为 t3mujinpack 的 Portra/Gold/Velvia 等，本批补即时片/撕拉片/Lomography/交叉冲洗/CreativePack/红外与经典黑白）。
注意：CreativePack-1 六款效果偏强，建议默认强度 0.5–0.65（其余 0.82 与现有管线一致）；BleachBypass1 在样张上高光易爆，强度务必调低。
包内没有 CineStill、Agfa Scala；Cinestill 风格需另寻（见文末评估）。

| id | 原名 | 分类 | grain | halation | 推荐理由 | 源文件 |
|---|---|---|---|---|---|---|
| polaroid_px70 | Polaroid PX-70 | 特色 | 0.45 | 0.55 | SX-70即时片招牌奶油褪色 | HaldCLUT/Color/Polaroid/Polaroid PX-70 3.png |
| polaroid_px680 | Polaroid PX-680 | 特色 | 0.45 | 0.55 | 600系即时片暖黄绿 | HaldCLUT/Color/Polaroid/Polaroid PX-680 3.png |
| polaroid_690 | Polaroid 690 | 特色 | 0.4 | 0.5 | 撕拉片浓郁复古 | HaldCLUT/Color/Polaroid/Polaroid 690 3.png |
| polaroid_669 | Polaroid 669 | 特色 | 0.4 | 0.5 | 撕拉片冷调柔和 | HaldCLUT/Color/Polaroid/Polaroid 669 3.png |
| polaroid_time_zero_expired | Polaroid Time Zero (Expired) | 特色 | 0.55 | 0.6 | 过期即时片梦幻偏色 | HaldCLUT/Color/Polaroid/Polaroid Time Zero (Expired) 3 -.png |
| polaroid_polachrome | Polaroid Polachrome | 反转 | 0.35 | 0.4 | 即时反转片独特颗粒色彩 | HaldCLUT/Color/Polaroid/Polaroid Polachrome.png |
| polaroid_px100uv_warm | Polaroid PX-100UV+ Warm | 黑白 | 0.45 | 0.55 | 即时黑白暖调（PX-100本为黑白即时片） | HaldCLUT/Color/Polaroid/Polaroid PX-100UV+ Warm 3.png |
| fuji_fp100c | Fuji FP-100c | 特色 | 0.35 | 0.45 | 撕拉片天花板清透肤色 | HaldCLUT/Color/Fuji/Fuji FP-100c 3.png |
| fuji_fp100c_cool | Fuji FP-100c Cool | 特色 | 0.35 | 0.45 | FP-100c冷调版 | HaldCLUT/Color/Fuji/Fuji FP-100c Cool 3.png |
| fuji_fp100c_negative | Fuji FP-100c Negative | 特色 | 0.4 | 0.45 | FP-100c负片回收质感 | HaldCLUT/Color/Fuji/Fuji FP-100c Negative 3.png |
| lomography_xpro_slide_200 | Lomography X-Pro Slide 200 | 特色 | 0.5 | 0.45 | 交叉冲洗黄绿高反差 | HaldCLUT/Color/Lomography/Lomography X-Pro Slide 200.png |
| lomography_redscale_100 | Lomography Redscale 100 | 特色 | 0.55 | 0.6 | 红鳞片火红夕阳感 | HaldCLUT/Color/Lomography/Lomography Redscale 100.png |
| agfa_precisa_100 | Agfa Precisa 100 | 反转 | 0.25 | 0.35 | CT Precisa清透蓝绿 | HaldCLUT/Color/Agfa/Agfa Precisa 100.png |
| agfa_ultra_color_100 | Agfa Ultra Color 100 | 彩负 | 0.3 | 0.45 | 高饱和浓烈色彩 | HaldCLUT/Color/Agfa/Agfa Ultra Color 100.png |
| kodak_elite_100_xpro | Kodak Elite 100 XPRO | 特色 | 0.35 | 0.4 | 交叉冲洗经典蓝调 | HaldCLUT/Color/Kodak/Kodak Elite 100 XPRO.png |
| kodak_elite_extracolor_100 | Kodak Elite ExtraColor 100 | 反转 | 0.25 | 0.4 | ExtraColor艳丽反转 | HaldCLUT/Color/Kodak/Kodak Elite ExtraColor 100.png |
| kodak_elite_color_200 | Kodak Elite Color 200 | 彩负 | 0.35 | 0.45 | Elite日常彩负 | HaldCLUT/Color/Kodak/Kodak Elite Color 200.png |
| fuji_superia_200_xpro | Fuji Superia 200 XPRO | 特色 | 0.45 | 0.45 | Superia交叉冲洗 | HaldCLUT/Color/Fuji/Fuji Superia 200 XPRO.png |
| fuji_superia_reala_100 | Fuji Superia Reala 100 | 彩负 | 0.25 | 0.4 | Reala真实肤色口碑款 | HaldCLUT/Color/Fuji/Fuji Superia Reala 100.png |
| fuji_superia_xtra_800 | Fuji Superia X-Tra 800 | 彩负 | 0.55 | 0.55 | 高感夜景彩负 | HaldCLUT/Color/Fuji/Fuji Superia X-Tra 800.png |
| creative_teal_orange | TealOrange (CreativePack-1) | 特色 | 0.3 | 0.4 | 电影青橙招牌 | HaldCLUT/Color/CreativePack-1/TealOrange.png |
| creative_bleach_bypass | BleachBypass1 (CreativePack-1) | 特色 | 0.45 | 0.3 | 漂白旁路银盐电影感 | HaldCLUT/Color/CreativePack-1/BleachBypass1.png |
| creative_foggy_night | FoggyNight (CreativePack-1) | 特色 | 0.5 | 0.65 | 雾夜氛围 | HaldCLUT/Color/CreativePack-1/FoggyNight.png |
| creative_late_sunset | LateSunset (CreativePack-1) | 特色 | 0.35 | 0.6 | 晚霞暖金 | HaldCLUT/Color/CreativePack-1/LateSunset.png |
| creative_candle_light | CandleLight (CreativePack-1) | 特色 | 0.45 | 0.65 | 烛光暖调夜景 | HaldCLUT/Color/CreativePack-1/CandleLight.png |
| creative_fall_colors | FallColors (CreativePack-1) | 特色 | 0.3 | 0.45 | 秋色浓郁 | HaldCLUT/Color/CreativePack-1/FallColors.png |
| kodak_hie_infrared | Kodak HIE (HS Infra) | 黑白 | 0.6 | 0.3 | 红外黑白梦幻高光 | HaldCLUT/Black-and-White/Kodak/Kodak HIE (HS Infra).png |
| kodak_tmax_100 | Kodak T-Max 100 | 黑白 | 0.2 | 0.25 | 细腻现代黑白 | HaldCLUT/Black-and-White/Kodak/Kodak T-Max 100.png |
| kodak_tmax_400 | Kodak T-Max 400 | 黑白 | 0.35 | 0.3 | T-Max400均衡黑白 | HaldCLUT/Black-and-White/Kodak/Kodak T-Max 400.png |
| kodak_bw400cn | Kodak BW 400 CN | 黑白 | 0.35 | 0.35 | C41黑白柔和灰阶 | HaldCLUT/Black-and-White/Kodak/Kodak BW 400 CN.png |
| ilford_pan_f_plus_50 | Ilford Pan F Plus 50 | 黑白 | 0.15 | 0.25 | 超细颗粒低感黑白 | HaldCLUT/Black-and-White/Ilford/Ilford Pan F Plus 50.png |
| ilford_hps_800 | Ilford HPS 800 | 黑白 | 0.65 | 0.35 | 高感纪实黑白 | HaldCLUT/Black-and-White/Ilford/Ilford HPS 800.png |
| rollei_retro_80s | Rollei Retro 80s | 黑白 | 0.4 | 0.3 | Retro80s复古黑白 | HaldCLUT/Black-and-White/Rollei/Rollei Retro 80s.png |
| rollei_ortho_25 | Rollei Ortho 25 | 黑白 | 0.25 | 0.2 | 正色片独特影调 | HaldCLUT/Black-and-White/Rollei/Rollei Ortho 25.png |
| rollei_ir_400 | Rollei IR 400 | 黑白 | 0.5 | 0.3 | 红外黑白 | HaldCLUT/Black-and-White/Rollei/Rollei IR 400.png |
| polaroid_664 | Polaroid 664 | 黑白 | 0.4 | 0.35 | 即时黑白撕拉 | HaldCLUT/Black-and-White/Polaroid/Polaroid 664.png |
| polaroid_667 | Polaroid 667 | 黑白 | 0.4 | 0.35 | 即时黑白高感 | HaldCLUT/Black-and-White/Polaroid/Polaroid 667.png |
| fuji_fp3000b | Fuji FP-3000b | 黑白 | 0.55 | 0.35 | FP-3000b即时黑白传奇 | HaldCLUT/Black-and-White/Fuji/Fuji FP-3000b 3.png |

## 署名与许可文件（接入时必须做）

1. 新增 `app/src/main/assets/luts/LICENSE-rawtherapee-cc-by-sa.txt`：放 CC BY-SA 4.0 全文或至少许可声明+链接 https://creativecommons.org/licenses/by-sa/4.0/ ，并注明作者与改动（重采样为 Hald-6、base64 编码）。
2. `THIRD_PARTY_NOTICES.md` 追加文案：

> ## 胶片 LUT（RawTherapee 精选）
>
> `app/src/main/assets/luts/` 下部分胶片模拟 HaldCLUT 来自
> [RawTherapee Film Simulation Collection](https://rawpedia.pixls.us/film_simulation/)
> （作者 Pat David、Pavlov Dmitry、Michael Ezra，版本 2015-09-20），
> 以 [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) 发布。
> 本项目将其从 Hald-12 重采样为 Hald-6 并以 base64 文本打包；
> 这些 LUT 文件本身仍以 CC BY-SA 4.0 分享。胶片商标名仅用于说明
> 模拟对象，与任何胶片厂商无关，未获其背书。

3. App 内「关于/开源许可」页同样展示上述署名（CC BY-SA 要求合理署名，仓库文件+应用内双保险）。
4. 仓库若将来改闭源/收费：CC BY-SA 允许商用，但这 38 个 LUT 文件（含改编版）必须继续可自由获取并同许可分享，不能锁进付费墙独占。

## 其他来源评估（未纳入，原因）

- G'MIC Color Presets（gmic.eu）：Pat David 胶片包与 RawTherapee 同源；其余作者包许可逐包不一、页面未统一明示再分发条件，不单独取。
- YahiaAngelo/Film-Luts（GitHub，标 MIT）：内容为 G'MIC/Pat David 表的转制，上游 CC BY-SA 不能被转制者改成 MIT；按 CC BY-SA 对待且与本批重复，不取。
- spektrafilm（Andrea Volpato）：代码 GPLv3，profiles/LUT 为 CC BY-SA 4.0 且署名要求严格；无现成 LUT 文件、需跑其管线生成，含 Vision3 系列，适合后续专门做一版电影卷时再评估。
- Spectral Film LUT（Jan Lohse，MIT）：工具本身 MIT、无现成 LUT 包，需生成；含 Vision3/Aerocolor/Eterna/Instax/Double-X，是补 CineStill 风格（Vision3 500T/200T）的合法路线，建议下一批用它生成并保留 MIT 声明。
- 各种「免费 LUT 站」（FreshLUTs、EditorHub、MonoLUTs 等）：免费下载≠可打包再分发，许可不清或为自有条款，全部不取。

