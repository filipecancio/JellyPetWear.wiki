package com.cancio.jellypetwear

object JellyShader {
    const val AGSL_CODE = """
        uniform float2 iResolution;
        uniform float iTime;
        uniform float2 touchOffset;
        uniform float blendFactor;
        
        // Função Smooth Minimum polinomial (Inigo Quilez)
        float smin(float a, float b, float k) {
            float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
            return mix(b, a, h) - k * h * (1.0 - h);
        }
        
        // Signed Distance Field para um Círculo
        float sdCircle(float2 p, float r) {
            return length(p) - r;
        }
        
        // Signed Distance Field para uma Caixa Arredondada
        float sdRoundBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b;
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
        }
        
        half4 main(in float2 fragCoord) {
            float2 uv = (fragCoord.xy - 0.5 * iResolution.xy) / min(iResolution.x, iResolution.y);
            
            // Corpo Principal
            float mainBody = sdRoundBox(uv, float2(0.3, 0.3), 0.1);
            
            // Ouvidos ou Extensões orgânicas
            float2 earPos = uv - float2(0.2, -0.3);
            float ear = sdCircle(earPos, 0.15);
            
            float2 earPos2 = uv - float2(-0.2, -0.3);
            float ear2 = sdCircle(earPos2, 0.15);
            
            // Dedo/Interação elástica
            float2 interactionUv = uv - (touchOffset / iResolution.y);
            float interactionNode = sdCircle(interactionUv, 0.1);
            
            // Fusão de todas as partes usando smin para criar efeito de "Gota de Água" ou Gelatina
            float d = smin(mainBody, ear, blendFactor / 100.0);
            d = smin(d, ear2, blendFactor / 100.0);
            d = smin(d, interactionNode, blendFactor / 100.0);
            
            // Rosto simples (Olhos felizes Kawaii e boca)
            // Se estiver sendo puxado/pressionado, muda a expressão
            float isTouched = length(touchOffset) > 10.0 ? 1.0 : 0.0;
            
            float2 eyeRight = uv - float2(0.15, 0.0) - (touchOffset / iResolution.y)*0.2;
            float2 eyeLeft = uv - float2(-0.15, 0.0) - (touchOffset / iResolution.y)*0.2;
            
            float dEyes = sdCircle(eyeRight, 0.03);
            dEyes = min(dEyes, sdCircle(eyeLeft, 0.03));
            
            // Renderização das Cores (Liquid Glass Effect)
            float3 col = float3(0.0);
            
            if (d < 0.0) {
                // Interior da gelatina: Ciano escuro
                col = float3(0.1, 0.7, 0.9);
                
                if (dEyes < 0.0) {
                    col = float3(0.0); // Olhos pretos
                }
            } else {
                // Fundo preto
                col = float3(0.0);
                
                // Brilho de borda (Fresnel Rim) do vidro líquido
                float rim = exp(-d * 50.0);
                col += float3(0.1, 0.4, 0.9) * rim;
            }
            
            return half4(col, 1.0);
        }
    """
}
