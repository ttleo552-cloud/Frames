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
        uniform float2 resolution;
        uniform float grainAmount;
        uniform float vignetteAmount;
        uniform float halationAmount;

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

        half4 main(float2 fragCoord) {
            half4 src = content.eval(fragCoord);
            half3 col = mix(src.rgb, lutLookup(src.rgb).rgb, half(0.88));

            // 高光光晕近似：亮部向橙红溢出
            float lum = dot(col, half3(0.299, 0.587, 0.114));
            float hi = smoothstep(0.72, 1.0, lum);
            col += half3(0.55, 0.16, 0.03) * half(hi * halationAmount * 0.35);

            // 银盐颗粒：暗部粗、亮部细，亮度相关
            float n = hash(fragCoord) - 0.5;
            float grainScale = mix(1.0, 0.35, lum);
            col += half(n * grainAmount * 0.16 * grainScale);

            // 暗角
            float2 uv = fragCoord / resolution;
            float d = distance(uv, float2(0.5));
            col *= half(1.0 - vignetteAmount * 0.75 * smoothstep(0.42, 0.85, d));

            return half4(clamp(col, 0.0, 1.0), src.a);
        }
    """
}
