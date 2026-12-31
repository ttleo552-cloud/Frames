package com.yamamoto.filmcamera.filter

/**
 * 预览 GPU 管线（AGSL，API 33+）：LUT 查表 + 银盐颗粒 + 暗角。
 * 与成片共用同一份 LUT 数据和参数；光晕在成片端做（需要模糊），
 * 预览用高光暖色溢出近似，强度一致。
 */
object FilmShader {
    const val AGSL = """
        uniform shader content;
        uniform shader lut;
        uniform shader specLut;
        uniform float spectral;
        uniform float2 resolution;
        uniform float grainAmount;
        uniform float vignetteAmount;
        uniform float halationAmount;
        uniform float strength;
        uniform float warmth;
        uniform float fade;
        uniform float fisheye;
        uniform float prism;
        uniform float ccd;
        uniform float saturation;
        uniform float centerFlash;
        uniform float3 sigRow0;
        uniform float3 sigRow1;
        uniform float3 sigRow2;
        uniform float sigContrast;
        uniform float sigLift;
        uniform float3 sigShadow;
        uniform float3 sigHighlight;
        uniform float feelToe;
        uniform float feelShoulder;
        uniform float feelSoft;
        uniform float feelCA;
        uniform float feelDiffusion;
        uniform float dExposure;
        uniform float dWarmth;
        uniform float dGamma;
        uniform float dDir;
        uniform float dDmax;
        uniform float dMask;
        uniform float dPrintExp;
        uniform float infrared;
        uniform float zebra;
        uniform float peaking;
        uniform float blackMist;
        uniform float softFocus;
        uniform float polarizer;

        float hash(float2 p) {
            return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
        }

        half4 lutLookup(half3 c) {
            float size = 33.0;
            float blue = clamp(c.b, 0.0, 1.0) * (size - 1.0);
            float b0 = floor(blue);
            float b1 = min(b0 + 1.0, size - 1.0);
            float fb = blue - b0;
            float2 uvBase = float2(clamp(c.r, 0.0, 1.0) * (size - 1.0) + 0.5,
                                   clamp(c.g, 0.0, 1.0) * (size - 1.0) + 0.5);
            float2 uv0 = float2(uvBase.x + b0 * size, uvBase.y);
            float2 uv1 = float2(uvBase.x + b1 * size, uvBase.y);
            half4 s0 = lut.eval(uv0);
            half4 s1 = lut.eval(uv1);
            return mix(s0, s1, half(fb));
        }

        half4 specLookup(half3 c) {
            float size = 33.0;
            float blue = clamp(c.b, 0.0, 1.0) * (size - 1.0);
            float b0 = floor(blue);
            float b1 = min(b0 + 1.0, size - 1.0);
            float fb = blue - b0;
            float2 uvBase = float2(clamp(c.r, 0.0, 1.0) * (size - 1.0) + 0.5,
                                   clamp(c.g, 0.0, 1.0) * (size - 1.0) + 0.5);
            float2 uv0 = float2(uvBase.x + b0 * size, uvBase.y);
            float2 uv1 = float2(uvBase.x + b1 * size, uvBase.y);
            half4 s0 = specLut.eval(uv0);
            half4 s1 = specLut.eval(uv1);
            return mix(s0, s1, half(fb));
        }

        float3 srgbToLin(float3 x) {
            return pow((x + 0.055) / 1.055, float3(2.4));
        }
        float3 linToSrgb(float3 x) {
            return 1.055 * pow(clamp(x, 0.0, 1.0), float3(1.0 / 2.4)) - 0.055;
        }
        // 减色密度管线：负片 H&D + DIR + 染料串扰 + 橙罩 + 印相 H&D
        half3 densityFilm(half3 srgb) {
            float3 lin = srgbToLin(float3(srgb)) * dExposure;
            float3 H = float3(
                lin.r + 0.06 * lin.g + 0.01 * lin.b,
                0.05 * lin.r + lin.g + 0.08 * lin.b,
                0.01 * lin.r + 0.10 * lin.g + lin.b
            );
            float3 logH = log10(max(H, float3(1e-5)));
            float3 dmin = float3(0.18, 0.16, 0.14);
            float3 dmax = float3(2.05, 1.95, 1.85) * dDmax;
            float3 mid = float3(-0.62, -0.60, -0.58);
            float3 slope = float3(1.10, 1.08, 1.06) / dGamma;
            float3 D = dmin + (dmax - dmin) /
                (1.0 + exp(-(logH - mid) / slope * 2.2));
            float dSum = D.r + D.g + D.b;
            D = clamp(D - dDir * (dSum - D) / 2.0 + dDir * 0.55, 0.05, 2.6);
            float3 Dneg = float3(
                D.r + 0.10 * D.g + 0.04 * D.b + 0.52 * dMask,
                0.16 * D.r + D.g + 0.10 * D.b + 0.30 * dMask,
                0.05 * D.r + 0.22 * D.g + D.b + 0.10 * dMask
            );
            float3 filt = float3(
                3.31 * (1.0 + dWarmth), 2.10, 1.10 * (1.0 - dWarmth * 1.5)
            );
            float3 logHp = log10(max(pow(float3(10.0), -Dneg) * filt *
                5.0 * dPrintExp, float3(1e-5)));
            float3 pdmin = float3(0.03, 0.035, 0.045);
            float3 pdmax = float3(2.15, 2.10, 2.05);
            float3 pmid = float3(0.02, 0.0, -0.02);
            float3 pslope = float3(0.65, 0.64, 0.63) / dGamma;
            float3 Dp = pdmin + (pdmax - pdmin) /
                (1.0 + exp(-(logHp - pmid) / pslope * 2.2));
            float3 refl = pow(float3(10.0), -Dp) *
                float3(1.02, 1.0, 0.96) / 0.92;
            return half3(linToSrgb(refl));
        }

        half4 main(float2 fragCoord) {
            float2 coord = fragCoord;
            float2 uv0 = fragCoord / resolution;
            float aspect = resolution.x / resolution.y;
            float2 centered = (uv0 - 0.5) * float2(aspect, 1.0);
            float r = length(centered) * 2.0;
            // 鱼眼：桶形畸变（中心放大、边缘压缩）
            if (fisheye > 0.5) {
                float factor = 0.68 + 0.32 * r * r;
                coord = (0.5 + (uv0 - 0.5) * factor) * resolution;
            }
            // CCD 轻像素感：坐标量化
            if (ccd > 0.5) {
                coord = floor(coord / 3.0) * 3.0 + 1.5;
            }
            half4 src = content.eval(coord);
            // 棱镜配件：RGB 分离（边缘更明显）
            if (prism > 0.5) {
                float shift = (uv0.x - 0.5) * 14.0;
                src.r = content.eval(coord + float2(shift, 0.0)).r;
                src.b = content.eval(coord - float2(shift, 0.0)).b;
            }
            // 边缘色散 CA + 去锐化柔焦（4 点采样混合）
            if (feelCA > 0.01) {
                float2 caOff = (uv0 - 0.5) * feelCA * 7.0;
                src.r = content.eval(coord + caOff).r;
                src.b = content.eval(coord - caOff).b;
            }
            // 柔焦镜配件：整体柔化（与相机去锐化叠加，成片同款混合）
            float softTotal = feelSoft + softFocus * 0.85;
            if (softTotal > 0.01) {
                half3 blur = (
                    content.eval(coord + float2(2.0, 0.0)).rgb +
                    content.eval(coord - float2(2.0, 0.0)).rgb +
                    content.eval(coord + float2(0.0, 2.0)).rgb +
                    content.eval(coord - float2(0.0, 2.0)).rgb
                ) * 0.25;
                src.rgb = mix(src.rgb, blur, half(min(softTotal, 1.2) * 0.38));
            }
            // 0.9.0 光谱实验引擎：烘焙 LUT（胶片+印相）替代密度管线，
            // 胶卷 LUT 强度已在 Kotlin 侧自动降低，避免双重调色
            half3 base = spectral > 0.5 ? specLookup(src.rgb).rgb
                                         : densityFilm(src.rgb);
            half3 col = mix(base, lutLookup(base).rgb, half(strength));
            // 红外印：绿植转粉红（与成片 FilterEngine 同一串扰矩阵，预览不再黑白）
            if (infrared > 0.5) {
                float3 ir = float3(
                    0.72 * col.r + 0.62 * col.g + 0.05 * col.b,
                    0.10 * col.r + 0.82 * col.g + 0.18 * col.b,
                    0.28 * col.r + 0.10 * col.g + 0.86 * col.b);
                float irLum = dot(ir, float3(0.299, 0.587, 0.114));
                ir = mix(float3(irLum), ir, 1.05);
                col = half3(clamp((ir - 0.5) * 0.97 + 0.5, 0.0, 1.0));
            }

            // 高光光晕近似：亮部向橙红溢出
            float lum = dot(col, half3(0.299, 0.587, 0.114));
            float hi = smoothstep(0.72, 1.0, lum);
            col += half3(0.55, 0.16, 0.03) * half(hi * halationAmount * 0.35);
            col += half3(0.30, 0.28, 0.24) * half(hi * feelDiffusion * 0.30);
            // 黑柔配件：高光柔光扩散加强（暖白，成片走 glow 叠加）
            if (blackMist > 0.5) {
                float hiMist = smoothstep(0.55, 1.0, lum);
                col += half3(0.34, 0.31, 0.27) * half(hiMist * hiMist * 0.42);
                col = mix(col, half3(lum), half(0.06 * hiMist));
            }
            // 偏振配件：蓝天压暗 + 整体饱和提升（成片同一规则）
            if (polarizer > 0.5) {
                float skyW = smoothstep(0.04, 0.22, col.b - max(col.r, col.g))
                    * smoothstep(0.25, 0.6, lum);
                col *= half(1.0 - 0.30 * skyW);
                float lumP = dot(col, half3(0.299, 0.587, 0.114));
                col = mix(half3(lumP), col, half(1.14));
            }

            // 银盐颗粒：暗部粗、亮部细，亮度相关
            float n = hash(fragCoord) - 0.5;
            float grainScale = mix(1.0, 0.35, lum);
            col += half(n * grainAmount * 0.09 * grainScale);

            // 暗角
            float2 uv = fragCoord / resolution;
            float d = distance(uv, float2(0.5));
            col *= half(1.0 - vignetteAmount * 0.75 * smoothstep(0.42, 0.85, d));

            // 相机性格：饱和度 + 中心闪光提亮
            float lum2 = dot(col, half3(0.299, 0.587, 0.114));
            col = mix(half3(lum2), col, half(saturation));
            float flashFall = clamp(1.0 - r * 0.85, 0.0, 1.0);
            col += half(centerFlash * 0.16 * flashFall * flashFall);

            // 冷暖 + 褪色（抬黑位）
            col.r += half(warmth * 0.08);
            col.b -= half(warmth * 0.08);
            col = col * half(1.0 - fade * 0.4) + half(fade * 0.22);

            // 胶片影调：抬黑位 toe + 高光软肩 rolloff，压缩动态范围
            float toeW = (1.0 - clamp(dot(col, half3(0.299, 0.587, 0.114)), 0.0, 1.0));
            col += half(feelToe * 0.10 * toeW * toeW);
            col = mix(col, half3(1.0) - (half3(1.0) - col) * half(1.0 - feelShoulder * 0.30),
                half(smoothstep(0.62, 1.0, dot(col, half3(0.299, 0.587, 0.114)))));

            // 对焦峰值：原始画面 Sobel 边缘检测，合焦边缘黄绿高亮，成片不带
            if (peaking > 0.5) {
                float2 px = float2(1.6, 0.0);
                float2 py = float2(0.0, 1.6);
                float l00 = dot(content.eval(coord - px - py).rgb, half3(0.299, 0.587, 0.114));
                float l10 = dot(content.eval(coord - py).rgb, half3(0.299, 0.587, 0.114));
                float l20 = dot(content.eval(coord + px - py).rgb, half3(0.299, 0.587, 0.114));
                float l01 = dot(content.eval(coord - px).rgb, half3(0.299, 0.587, 0.114));
                float l21 = dot(content.eval(coord + px).rgb, half3(0.299, 0.587, 0.114));
                float l02 = dot(content.eval(coord - px + py).rgb, half3(0.299, 0.587, 0.114));
                float l12 = dot(content.eval(coord + py).rgb, half3(0.299, 0.587, 0.114));
                float l22 = dot(content.eval(coord + px + py).rgb, half3(0.299, 0.587, 0.114));
                float gx = -l00 - 2.0 * l01 - l02 + l20 + 2.0 * l21 + l22;
                float gy = -l00 - 2.0 * l10 - l20 + l02 + 2.0 * l12 + l22;
                float edge = sqrt(gx * gx + gy * gy);
                float peakW = smoothstep(0.55, 1.15, edge);
                col = mix(col, half3(0.62, 1.0, 0.12), half(peakW * 0.85));
            }

            // 过曝标红（zebra）：原始画面亮度>0.97 处红色斜纹，成片不带
            if (zebra > 0.5) {
                float srcLum = dot(src.rgb, half3(0.299, 0.587, 0.114));
                if (srcLum > 0.97) {
                    float stripe = step(0.5, fract((fragCoord.x + fragCoord.y) / 14.0));
                    col = mix(col, half3(1.0, 0.08, 0.05), half(0.55 + 0.45 * stripe));
                }
            }

            // 鱼眼圆形画幅：圆外黑场
            if (fisheye > 0.5 && r > 1.02) {
                return half4(0.0, 0.0, 0.0, src.a);
            }
            return half4(clamp(col, 0.0, 1.0), src.a);
        }
    """
}
