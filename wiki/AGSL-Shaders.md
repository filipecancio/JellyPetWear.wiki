# Entendendo AGSL e SDFs

Nenhum arquivo PNG é usado no JellyPetWear. O corpo do pet é formado através de **Signed Distance Fields (SDF)** — uma técnica matemática onde para cada pixel na tela nós calculamos a menor distância para a superfície de uma forma geométrica.

Se a distância for menor que `0`, o pixel está *dentro* do pet.

## O Segredo do Efeito Gelatina: `smin`

Se apenas combinarmos dois SDFs (como o corpo e um braço elástico) pegando a menor distância `min(d1, d2)`, nós teríamos uma junção dura em formato de V.

Para criar o efeito orgânico, de que o corpo é de água ou gelatina, nós utilizamos a função polinomial de mínimo suave (`smin`) criada por Inigo Quilez:

```glsl
float smin(float a, float b, float k) {
    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);
    return mix(b, a, h) - k * h * (1.0 - h);
}
```

O valor de `k` define o quão elástica a membrana é. No nosso código, controlamos esse `k` através do parâmetro `blendFactor`, que o usuário altera utilizando a **Coroa Digital** do relógio.

## Ótica de Vidro Líquido (Liquid Glass)

Em AGSL, o shader simula efeitos de refração e luz. Nas bordas da gelatina, nós utilizamos o cálculo da distância (`d`) para emitir uma luz neon brilhante (Fresnel effect) no fundo preto.

```glsl
float rim = exp(-d * 50.0);
col += float3(0.1, 0.4, 0.9) * rim;
```

---
**Navegação:**
⬅️ Anterior: [Arquitetura do Projeto](Architecture) | ➡️ Próximo: [Física e Feedback Tátil](Physics-and-Haptics)
<br>🏠 [Home](Home)
