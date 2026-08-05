# Bloqueio DDD — App Android

App que bloqueia automaticamente chamadas de qualquer DDD diferente do
**79 (Sergipe)**, exceto números salvos na sua agenda de contatos.

## ⚠️ Importante

Este é o **código-fonte completo** do app, pronto para compilar. Eu não
consigo gerar o arquivo `.apk` diretamente no meu ambiente (não tenho o
Android SDK instalado aqui). Mas você tem **duas opções fáceis e gratuitas**
para obter o `.apk` final — escolha a que preferir:

---

## Opção 1 (recomendada, sem instalar nada): GitHub Actions

1. Crie uma conta gratuita em https://github.com (se ainda não tiver).
2. Crie um repositório novo (pode ser privado) e envie todos estes arquivos
   para ele (pelo site mesmo, arrastando a pasta, ou via `git push`).
3. O arquivo `.github/workflows/build-apk.yml` já está configurado. Assim que
   você enviar os arquivos, o GitHub vai compilar o app automaticamente.
4. Vá na aba **Actions** do repositório, clique na execução mais recente e
   baixe o arquivo `app-debug-apk` em "Artifacts". Dentro tem o `app-debug.apk`.
5. Transfira esse `.apk` para o celular (Google Drive, WhatsApp, cabo USB
   etc.) e toque nele para instalar (pode ser necessário permitir
   "instalar de fontes desconhecidas").

## Opção 2: Android Studio no computador

1. Baixe o Android Studio: https://developer.android.com/studio
2. Abra o Android Studio → "Open" → selecione a pasta `CallBlockerApp`.
3. Aguarde o Gradle sincronizar (primeira vez demora alguns minutos).
4. Clique em **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.
6. Transfira para o celular e instale.

---

## Como usar o app depois de instalado

1. Abra o app **"Bloqueio DDD"**.
2. Toque em **"Ativar bloqueio"** — o Android vai perguntar se você quer
   definir este app como responsável pela triagem de chamadas. Confirme.
3. Toque em **"Permitir acesso aos contatos"** — assim, pessoas da sua
   agenda nunca serão bloqueadas, mesmo que sejam de outro DDD.
4. No campo de DDDs, o padrão já vem **79**. Se quiser liberar outro DDD
   também (ex: um familiar que mora em SP), digite "79, 11" e toque em
   **Salvar**.
5. Pronto! Chamadas de qualquer DDD fora da lista serão rejeitadas
   automaticamente, sem tocar o celular. Você pode ver o histórico de
   quem foi bloqueado na parte de baixo da tela.

## Requisitos do celular

- Android 10 ou superior (necessário para a função de triagem de chamadas
  usada pelo sistema).
- Em alguns aparelhos (Xiaomi, Samsung, etc.) pode ser necessário também
  liberar o app manualmente em Configurações > Apps > Bloqueio DDD >
  Bateria/Permissões, para o Android não "matar" o app em segundo plano.

## Estrutura do projeto

```
CallBlockerApp/
├── app/
│   ├── src/main/java/com/dddblocker/callblocker/
│   │   ├── MainActivity.kt              (tela principal)
│   │   ├── CallScreeningServiceImpl.kt  (lógica de bloqueio)
│   │   └── Prefs.kt                     (DDDs permitidos + histórico)
│   ├── src/main/res/                    (layout, ícone, textos)
│   └── build.gradle
├── .github/workflows/build-apk.yml      (compila o APK automaticamente)
└── build.gradle / settings.gradle
```

## Personalizações possíveis (posso ajudar a implementar)

- Bloquear também números com DDD desconhecido (hoje eles passam, por
  segurança, para não travar serviços/emergência).
- Enviar uma notificação silenciosa avisando "1 chamada bloqueada de tal
  DDD" em vez de simplesmente rejeitar.
- Publicar o app na Google Play (requer conta de desenvolvedor, custo
  único de ~US$25).
