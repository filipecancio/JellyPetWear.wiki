# Bem-vindo à Wiki do JellyPetWear 🐾💧

O **JellyPetWear** é a versão nativa para Wear OS do clássico [JellyPetWatch](https://github.com/filipecancio/JellyPetWatch) (desenvolvido originalmente para Apple Watch), um Tamagotchi interativo, minimalista e orgânico.

Diferente dos jogos convencionais, o JellyPetWear não utiliza imagens PNG ou modelos 3D. A criatura inteira e seu ambiente são renderizados matematicamente em tempo real na GPU do relógio utilizando **AGSL (Android Graphics Shading Language)** e **SDFs (Signed Distance Fields)**.

## 🌟 Principais Funcionalidades

- **Renderização AGSL & Jetpack Compose:** Todo o visual é desenhado usando Shaders através do `RuntimeShader` no Compose.
- **Ótica de Vidro Líquido (Liquid Glass):** Simulação de 3D a partir de 2D com cálculos de refração cromática, brilho especular e luz de borda (Fresnel).
- **Fusão Orgânica (Smooth Minimum):** O corpo do pet se funde com outros elementos perfeitamente, graças à fórmula matemática de curva suave (smin).
- **Física de Molas (Spring Physics):** Usando as animações elásticas do Jetpack Compose para simular um corpo gelatinoso.
- **Integração com Coroa Digital (Rotary Input):** Interaja com a membrana do pet girando a coroa do seu smartwatch Wear OS.
- **Feedback Tátil (Haptics):** Resposta tátil a cada interação, trazendo a sensação de tocar na gelatina diretamente no pulso.

## 📖 Navegue pela Wiki

1. 🏗️ **[Arquitetura do Projeto](Architecture)**
2. 🎨 **[Entendendo os Shaders AGSL e SDF](AGSL-Shaders)**
3. 🧲 **[Física e Feedback Tátil](Physics-and-Haptics)**

---
*Projeto original e referências do watchOS:* [filipecancio/JellyPetWatch](https://github.com/filipecancio/JellyPetWatch)
