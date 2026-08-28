MEUWORLD - Projeto Android com GitHub Actions

COMO GERAR O APK PELO GITHUB
1. Crie um repositório no GitHub.
2. Extraia este ZIP.
3. Envie todos os arquivos da pasta MeuWorld para o repositório.
4. O GitHub Actions executará a compilação automaticamente.
5. Abra a aba Actions e entre no workflow "Build MeuWorld APK".
6. Quando aparecer concluído, abra o resultado e baixe o artifact "MeuWorld-APK".

O arquivo APK gerado será:
app-debug.apk

A workflow também pode ser executada manualmente pela aba Actions.

IMPORTANTE
Este projeto inclui a configuração do Gradle Wrapper e do GitHub Actions.
O gradle-wrapper.jar é necessário para ./gradlew funcionar. Se ele não estiver
presente no projeto, o GitHub Actions não conseguirá iniciar a compilação.
