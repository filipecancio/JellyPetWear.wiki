package com.cancio.jellypetwear

object JellyShader {
    const val AGSL_CODE = """
        uniform float2 uResolution;
        uniform float2 uCenter;
        uniform float2 uTouch;
        uniform float uBlendK;
        uniform float uAnimTime;
        uniform float uPetting;
        uniform float uBlink;

        // Signed Distance Function para caixa arredondada
        float sdRoundBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + r;
            return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
        }

        half4 main(float2 fragCoord) {
            float minDim = min(uResolution.x, uResolution.y);
            float2 position = fragCoord;
            float2 uSize = uResolution;
            
            // O centro do pet acompanha parcialmente o toque (0.4) para dar elasticidade fluida idêntica ao iOS
            float2 u_pet_center = uCenter + uTouch * 0.4;
            float2 u_touch_center = uCenter + uTouch;
            
            // Animação de balanço das orelhas
            float earWiggle = sin(uAnimTime * 2.8) * (minDim * 0.005);
            float2 u_pet_half_size = float2(minDim * 0.11, minDim * 0.095);
            float u_pet_radius = minDim * 0.065;
            
            // Orelhinhas acompanham o movimento do corpo do pet
            float2 earPosL = u_pet_center + float2(-u_pet_half_size.x * 0.85 - earWiggle * 0.4, -u_pet_half_size.y - minDim * 0.05 + earWiggle);
            float2 earPosR = u_pet_center + float2( u_pet_half_size.x * 0.85 - earWiggle * 0.4, -u_pet_half_size.y - minDim * 0.05 - earWiggle);
            
            float safeK = max(uBlendK, 0.001);
            float earK = minDim * 0.025;
            float dist = 0.0;
            float blend = 0.0;
            float distX = 0.0;
            float distY = 0.0;

            // Loop de 3 amostras para normais analíticas
            for (int i = 0; i < 3; ++i) {
                float2 pt = position;
                if (i == 1) {
                    pt = position + float2(1.0, 0.0);
                } else if (i == 2) {
                    pt = position + float2(0.0, 1.0);
                }

                // 1. Corpo arredondado (agora rastreia u_pet_center)
                float2 q = abs(pt - u_pet_center) - u_pet_half_size + float2(u_pet_radius);
                float dBody = min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - u_pet_radius;

                // 2. Orelhinhas fundidas com smin
                float dEarL = length(pt - earPosL) - (minDim * 0.022);
                float hL = max(earK - abs(dBody - dEarL), 0.0) / earK;
                float dCreature = min(dBody, dEarL) - hL * hL * earK * 0.25;

                float dEarR = length(pt - earPosR) - (minDim * 0.022);
                float hR = max(earK - abs(dCreature - dEarR), 0.0) / earK;
                dCreature = min(dCreature, dEarR) - hR * hR * earK * 0.25;

                // 3. Toque / Carinho (Touch)
                float dTouch = length(pt - u_touch_center) - (minDim * 0.04);
                float hT = max(safeK - abs(dCreature - dTouch), 0.0) / safeK;
                float mT = hT * hT * 0.5;
                float sT = mT * safeK * 0.5;
                float dTotal = (dCreature < dTouch) ? (dCreature - sT) : (dTouch - sT);
                float bTotal = (dCreature < dTouch) ? mT : (1.0 - mT);

                if (i == 0) {
                    dist = dTotal;
                    blend = bTotal;
                } else if (i == 1) {
                    distX = dTotal;
                } else {
                    distY = dTotal;
                }
            }

            // Fundo atmosférico escuro com orbes luminosos e malha óptica
            float2 center = uSize * 0.5;
            float2 uv = position / max(uSize, float2(1.0));
            float3 bgBase = mix(
                float3(0.03, 0.04, 0.08),
                float3(0.07, 0.08, 0.14),
                clamp(uv.y * 0.7 + uv.x * 0.3, 0.0, 1.0)
            );

            float2 orb1 = center + float2(cos(uAnimTime * 0.7) * 26.0 - 20.0, sin(uAnimTime * 0.9) * 20.0 - 18.0);
            float2 orb2 = center + float2(sin(uAnimTime * 0.6) * 24.0 + 22.0, cos(uAnimTime * 0.8) * 18.0 + 16.0);
            float glow1 = smoothstep(85.0, 4.0, length(position - orb1)) * 0.40;
            float glow2 = smoothstep(80.0, 4.0, length(position - orb2)) * 0.34;

            float3 u_body_color = float3(0.1, 0.72, 0.98);
            float3 u_accent_color = float3(0.6, 0.2, 0.9);

            float2 grid0 = abs(fract(position / 20.0 - float2(0.5)) - float2(0.5)) * 20.0;
            float gridAlpha0 = 1.0 - smoothstep(0.0, 1.15, min(grid0.x, grid0.y));
            float3 bgOriginal = bgBase + u_body_color * glow1 + u_accent_color * glow2 + float3(gridAlpha0 * 0.055);

            float aa = clamp(0.5 - dist, 0.0, 1.0);
            float3 finalRGB = bgOriginal;

            if (aa > 0.0) {
                // Normais e Iluminação 3D
                float2 grad2D = normalize(float2(distX - dist, distY - dist) + float2(0.0001));
                float bevelThickness = 20.0;
                float edgeFactor = 1.0 - clamp(-dist / bevelThickness, 0.0, 1.0);
                float edgeCurve = edgeFactor * edgeFactor;
                float nz = sqrt(max(1.0 - edgeCurve * 0.85, 0.05));
                float3 normal3D = normalize(float3(grad2D * edgeCurve, nz));

                float3 baseTint = mix(u_body_color, u_accent_color, blend * 0.78);
                float coreDepth = clamp(-dist / 30.0, 0.0, 1.0);
                float3 jellyColor = baseTint + baseTint * (coreDepth * (0.18 + uPetting * 0.14));

                // Rosto Kawaii acompanha o u_pet_center
                float2 pullOffset = (u_touch_center - u_pet_center) * 0.28;
                float2 faceCenter = u_pet_center + pullOffset + float2(0.0, sin(uAnimTime * 3.0) * (minDim * 0.003));
                float2 fp = position - faceCenter;

                float dBlushL = length((fp - float2(-minDim * 0.05, minDim * 0.012)) * float2(1.0, 1.35));
                float dBlushR = length((fp - float2( minDim * 0.05, minDim * 0.012)) * float2(1.0, 1.35));
                float blushMask = smoothstep(minDim * 0.022, minDim * 0.004, min(dBlushL, dBlushR));
                float3 blushColor = float3(1.0, 0.30, 0.55);
                jellyColor = mix(jellyColor, blushColor, blushMask * (0.42 + uPetting * 0.35));

                float2 ep = float2(abs(fp.x) - minDim * 0.03, fp.y + minDim * 0.006);
                float eyeMask = 0.0;

                if (uPetting > 0.35) {
                    float arcY = -minDim * 0.006 + 0.095 * (ep.x * ep.x);
                    float dHappyEye = length(float2(max(abs(ep.x) - minDim * 0.013, 0.0), ep.y - arcY)) - minDim * 0.0045;
                    eyeMask = 1.0 - smoothstep(-0.5, 0.8, dHappyEye);
                } else {
                    float vScale = mix(0.88, 6.5, clamp(uBlink, 0.0, 1.0));
                    float dEye = length(float2(ep.x, ep.y * vScale)) - minDim * 0.011;
                    eyeMask = 1.0 - smoothstep(-0.5, 0.7, dEye);
                }

                float mouthY = minDim * 0.011 - (fp.x * fp.x) * (0.045 + uPetting * 0.02);
                float dMouth = length(float2(max(abs(fp.x) - (minDim * 0.011 + uPetting * minDim * 0.004), 0.0), fp.y - mouthY)) - minDim * 0.0036;
                float mouthMask = 1.0 - smoothstep(-0.5, 0.7, dMouth);

                float3 featureDark = float3(0.10, 0.05, 0.16);
                jellyColor = mix(jellyColor, featureDark, clamp(eyeMask + mouthMask, 0.0, 1.0) * 0.92);

                // Iluminação Especular Blinn-Phong + Borda Fresnel
                float3 lightDir = normalize(float3(-0.45, -0.65, 0.60));
                float3 viewDir = float3(0.0, 0.0, 1.0);
                float3 halfVec = normalize(lightDir + viewDir);
                float specAngle = max(dot(normal3D, halfVec), 0.0);
                float specular = pow(specAngle, 36.0) * 0.88;

                float fresnel = pow(edgeFactor, 2.2);
                float innerRim = smoothstep(0.0, 1.0, clamp(1.0 - abs(dist + 1.5) / 2.2, 0.0, 1.0));
                float3 rimHighlight = mix(float3(1.0), baseTint, 0.25) * (fresnel * 0.55 + innerRim * 0.45);

                float3 shaded = clamp(jellyColor + rimHighlight + float3(specular), float3(0.0), float3(1.0));
                finalRGB = mix(bgOriginal, shaded, aa);
            }

            return half4(finalRGB, 1.0);
        }
    """
}
