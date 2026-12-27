# Política de privacidad — CropTriage (`com.northfield.croptriage`)

**Fecha de entrada en vigencia:** 27 de diciembre de 2026
**Desarrollador:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido
**Contacto de soporte:** maanindersinghsidhu@gmail.com
**URL de la política canónica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. Arquitectura sin conexión y datos locales
CropTriage está diseñado para funcionar completamente sin conexión para el triage de síntomas esencial, matemáticas de dilución MIP orgánica, inspección macro con CameraX y registro de tratamientos por bancal. Los bancales, diagnósticos y programas de pulverización se almacenan localmente en tu dispositivo mediante Android Room y DataStore. No recopilamos, vendemos ni compartimos tus registros locales de huerto con anunciantes ni corredores de datos externos.

## 2. Permiso de cámara (`android.permission.CAMERA`)
El acceso a la cámara se solicita únicamente cuando abres la **Retícula de Linterna Macro** para inspeccionar el envés de las hojas o capturar una foto de lesión. Los fotogramas de vista previa permanecen estrictamente en el dispositivo y nunca se suben a menos que actives explícitamente el **Triage Fotográfico con IA**.

## 3. Servicios Pro Opcionales (Google Sign-In, Cloud Firestore y Firebase AI Logic)
- **Inicio de sesión con Google y sincronización (Opcional):** Si decides iniciar sesión mediante Google Credential Manager, tu UID de autenticación de Firebase y los registros del huerto se almacenan en tu árbol de documentos aislado (`/users/{uid}/...`) dentro de nuestra base de datos Cloud Firestore con aislamiento de inquilino (`crop-triage`).
- **Triage fotográfico con Gemini 2.5 Flash (Pro):** Cuando tocas explícitamente **Capturar y analizar hoja**, la foto seleccionada y la nota de síntomas se envían de forma segura a través de HTTPS a Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para devolver tu diagnóstico MIP estructurado.
- **Google Play Billing:** Las suscripciones y compras vitalicias (`croptriage_pro_monthly`, `croptriage_pro_yearly`, `croptriage_pro_lifetime`) son procesadas exclusivamente por Google Play Billing; Northfield Software LTD nunca recibe los datos de tu tarjeta de pago.

## 4. Exportación y eliminación de datos
Puedes exportar tu registro en cualquier momento como CSV, texto plano, JSON o PDF. Puedes eliminar cualquier registro individual dentro de la aplicación o solicitar la eliminación completa de los registros sincronizados en la nube contactando a `maanindersinghsidhu@gmail.com` o cerrando sesión y borrando los datos locales de la aplicación.
