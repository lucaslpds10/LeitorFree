# LeitorFree — Projeto Android Pronto para Google Play Store

Este projeto foi estruturado com **Kotlin + Android TextToSpeech nativo + Design Moderno (Dark/Light)**, cumprindo os requisitos técnicos da Google Play Store (`targetSdk = 35`, 100% offline, sem coleta de dados).

## Como gerar o APK e o AAB (Sem pesar no seu PC)
Você pode compilar gratuitamente na nuvem usando o **GitHub Actions** que já está configurado neste ZIP:
1. Crie um repositório no seu GitHub (ex: `LeitorFree`).
2. Suba todos os arquivos deste ZIP para o repositório.
3. Vá na aba **Actions** do GitHub e clique em **Build LeitorFree APK & AAB** -> **Run workflow**.
4. Ao finalizar (~2 minutos), baixe os arquivos prontos em **Artifacts**:
   - `LeitorFree-APK-Debug` (instale direto no seu celular para testar).
   - `LeitorFree-AAB-Release` (formato exigido pela Google Play Store).

## Como publicar na Google Play Store
1. No Android Studio (**Build > Generate Signed Bundle / APK > Android App Bundle**), gere sua chave `.jks` (Keystore) e assine o arquivo `.aab`.
2. Na Google Play Console, crie o app **LeitorFree** (`com.leitorfree.app`), faça upload do `.aab` assinado e preencha a ficha da loja (ícone 512x512, capturas de tela e política de privacidade simples informando que o app funciona offline e não coleta dados).
