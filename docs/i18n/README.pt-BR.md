# CropTriage — Livro-razão de Pragas, Nutrientes e MIP Orgânica

**Diagnostique pragas e deficiências em hortas offline com segurança MIP orgânica e períodos de carência.**

CropTriage (`com.northfield.croptriage`) é uma ferramenta agronômica para Android que funciona inteiramente offline, construída para horticultores caseiros, fruticultores e agricultores urbanos. Ela combina uma **Árvore de Decisão de Sintomas** determinista para **42 culturas e árvores frutíferas comestíveis** com um **Atlas de Sintomas por Zona Foliar**, **Calculadoras de Diluição MIP com insumos OMRI**, **Contagens Regressivas de Segurança de Colheita (IP)** e uma **Retícula de Lanterna Macro com CameraX** para inspeção de pragas na parte inferior das folhas.

## Principales Recursos

### Versão Gratuita (100% Offline, Sem Anúncios, Sem Login Obrigatório)
- **Árvore de Decisão de Sintomas**: Separa bloqueios de nutrientes móveis (`N`, `P`, `K`, `Mg`) de imóveis (`Ca`, `Fe`, `B`), míldios fúngicos e pragas sugadoras em 42 culturas e frutíferas.
- **Atlas Visual por Zona Foliar**: Toque nas zonas superior/nova, inferior/vieja ou caule/parte inferior para visualizar clorose, anéis concêntricos, pó branco e proteções contra confusões.
- **Calculadora de Calda MIP Orgânica**: Taxas exatas em US (`gal / fl oz / colher`) e Métrico (`L / mL`) para 12 insumos orgánicos OMRI com janelas de segurança para polinizadores ao entardecer.
- **Retícula com Lanterna Macro (CameraX)**: Lupa macro integrada de 1x-4x com retícula milimétrica e controle de lanterna para verificação de ácaros e esporos.
- **Registro de Canteiros e Widget de Colheita Segura**: Acompanhe as datas de liberação de carência com notificações, widget Glance na tela inicial e exportação para CSV e texto simples.

### CropTriage Pro (Google Play Billing v8)
- **Triagem de Lesões Multimodal com Gemini 2.5 Flash**: Analise fotos de folhas, caules e frutos com recomendações estruturadas de MIP OMRI e limites de carência.
- **Canteiros e Blocos de Pomar Ilimitados**: Registre a pressão sazonal de patógenos ao longo de múltiplos canteiros e anos.
- **PDF de Conformidade MIP Imprimível**: Exporte registros limpos de pulverização e liberação de colheita para mercados agrícolas.
- **Sincronização em Nuvem Multidispositivo**: Login opcional com Google e backup isolado no Cloud Firestore.

## Garantia de Privacidade
- A triagem principal, as calculadoras, a retícula de câmera e os registros de canteiros operam **100% offline** no armazenamento local Room/DataStore.
- **Sem anúncios, sem SDKs de rastreamento, sem barreiras de contas obrigatórias**.
- A sincronização opcional em nuvem e a triagem por foto com IA são acionadas apenas quando explicitamente solicitadas pelo usuário.
- Consulte a [Política de Privacidade](PRIVACY_POLICY.md) ou a [Política de Privacidade Online](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage).

## Compilação a partir do Código-Fonte
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
