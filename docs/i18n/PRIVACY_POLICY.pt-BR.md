# Política de Privacidade — CropTriage (`com.northfield.croptriage`)

**Data de Vigência:** 27 de dezembro de 2026
**Desenvolvedor:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido
**Contato de Suporte:** maanindersinghsidhu@gmail.com
**URL da Política Canônica:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. Arquitetura 100% Offline e Dados Locais
O CropTriage foi projetado para funcionar inteiramente offline na triagem essencial de sintomas, cálculos de diluição MIP orgânica, inspeção macro com CameraX e registro de tratamentos por canteiro. Canteiros, diagnósticos e agendas de pulverização são armazenados localmente em seu dispositivo usando o Android Room e DataStore. Não coletamos, vendemos ou compartilhamos seus registros locais de horta com anunciantes terceiros ou corretores de dados.

## 2. Permissão de Câmera (`android.permission.CAMERA`)
O acesso à câmera é solicitado apenas quando você abre a **Retícula de Lanterna Macro** para inspecionar a parte inferior das folhas ou capturar uma foto de lesão. Os quadros de pré-visualização permanecem estritamente no dispositivo e nunca são enviados para a nuvem, a menos que você acione explicitamente a **Triagem Fotográfica com IA**.

## 3. Serviços Pro Opcionais (Google Sign-In, Cloud Firestore e Firebase AI Logic)
- **Login com o Google e Sincronização em Nuvem (Opcional):** Se você optar por entrar via Google Credential Manager, seu UID de Autenticação do Firebase e os registros da horta serão armazenados em sua árvore de documentos isolada (`/users/{uid}/...`) dentro de nosso banco de dados Cloud Firestore com isolamento de inquilino (`crop-triage`).
- **Triagem Fotográfica com Gemini 2.5 Flash (Pro):** Quando você toca explicitamente em **Capturar & Analisar Folha**, a foto selecionada e a nota de sintomas são enviadas com segurança via HTTPS para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para retornar o diagnóstico estruturado de MIP.
- **Google Play Billing:** Assinaturas e compras vitalícias (`croptriage_pro_monthly`, `croptriage_pro_yearly`, `croptriage_pro_lifetime`) são processadas exclusivamente pelo Google Play Billing; a Northfield Software LTD nunca recebe os dados do seu cartão de pagamento.

## 4. Exportação e Exclusão de Dados
Você pode exportar seu livro-razão a qualquer momento como CSV, texto simples, JSON ou PDF. Você pode excluir qualquer registro individual no aplicativo ou solicitar a exclusão completa dos registros sincronizados na nuvem entrando em contato com `maanindersinghsidhu@gmail.com` ou saindo da conta e limpando os dados locais do aplicativo.
