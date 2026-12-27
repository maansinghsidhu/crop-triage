# CropTriage — Registro de plagas, nutrientes y MIP orgánica

**Diagnostica plagas y carencias sin conexión con seguridad orgánica MIP y periodos de espera.**

CropTriage (`com.northfield.croptriage`) es una herramienta agronómica para Android que funciona completamente sin conexión, diseñada para horticultores caseros, fruticultores y agricultores urbanos. Combina un **Árbol de Decisión de Síntomas** determinista para **42 cultivos y frutales comestibles** con un **Atlas de Síntomas por Zona Foliar**, **Calculadoras de Dilución MIP con insumos listos para OMRI**, **Cuentas Regresivas de Seguridad de Cosecha (PHI)** y una **Retícula de Linterna Macro con CameraX** para inspección de plagas en el envés.

## Características principales

### Nivel gratuito (100% sin conexión, sin anuncios, sin inicio de sesión obligatorio)
- **Árbol de decisión de síntomas**: Distingue bloqueos de nutrientes móviles (`N`, `P`, `K`, `Mg`) frente a inmóviles (`Ca`, `Fe`, `B`), tizones fúngicos y plagas succionadoras en 42 cultivos y frutales.
- **Atlas visual por zona foliar**: Toca las zonas superior/nueva, inferior/vieja o tallo/envés para visualizar clorosis, anillos concéntricos, polvillo blanco y protecciones contra confusiones.
- **Calculadora de mezcla MIP orgánica**: Tasas exactas en sistema EE. UU. (`gal / fl oz / cda / cdta`) y Métrico (`L / mL`) para 12 insumos orgánicos OMRI con ventanas de seguridad para polinizadores al atardecer.
- **Retícula macro con linterna (CameraX)**: Lupa macro incorporada de 1x-4x con retícula milimétrica y control de linterna para verificar ácaros y esporas en el envés.
- **Registro de bancales y widget de cosecha segura**: Rastrea fechas de autorización de PHI con notificaciones, widget Glance en pantalla de inicio y exportación a CSV y texto plano.

### CropTriage Pro (Google Play Billing v8)
- **Triage de lesiones multimodal con Gemini 2.5 Flash**: Analiza fotos de hojas, tallos y frutos con recomendaciones estructuradas de IPM OMRI y límites de PHI.
- **Bancales y bloques de huerto ilimitados**: Registra la presión estacional recurrente de patógenos en múltiples bancales y años.
- **PDF de cumplimiento MIP imprimible**: Exporta registros limpios de pulverización y autorización de cosecha para mercados agrícolas.
- **Sincronización en la nube multidispositivo**: Inicio de sesión opcional con Google y copia de seguridad en Cloud Firestore con aislamiento por inquilino.

## Garantía de privacidad
- El triage principal, las calculadoras, la retícula de cámara y los registros de bancales operan **100% sin conexión** en almacenamiento local Room/DataStore.
- **Sin anuncios, sin SDKs de rastreo, sin muros de cuentas obligatorios**.
- La sincronización en la nube opcional y el triage fotográfico con IA se ejecutan únicamente cuando el usuario lo solicita explícitamente.
- Consulta la [Política de privacidad](PRIVACY_POLICY.md) o la [Política de privacidad en línea](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage).

## Compilación desde el código fuente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
