# Discador Simulado

Aplicativo Android nativo em Kotlin que reproduz uma interface de discador para fins demonstrativos. **Não realiza chamadas telefônicas reais.**

## Comportamento
- Toque nas teclas para inserir números no visor.
- Toque no botão verde para exibir a mensagem `Discando: <número>`.
- Após 4 segundos, o aplicativo retorna ao teclado.
- Toque prolongado no visor limpa o número digitado.

## Compilação automática
O workflow `Gerar APK Android` em `.github/workflows/build-apk.yml` compila um APK de depuração a cada `push` na branch `main` ou manualmente pela aba **Actions**. O arquivo gerado é publicado como artefato `DiscadorSimulado-debug-apk`.

## Requisitos do projeto
- Android Gradle Plugin 8.7.3
- Kotlin Android 2.0.21
- Java 17
- Android SDK 35
- minSdk 23
