# Coletor de Produtividade

Aplicativo Android para registrar a produtividade de separação por meio de leitor de
código de barras. O operador informa o endereço (CDB), a ordem de serviço (O.S.), o
produto (EAN) e a quantidade de caixas. Os registros ficam armazenados localmente e
podem ser consultados e compartilhados em CSV.

O aplicativo funciona sem internet e não depende de SDK de fabricante. Ele aceita
leitores configurados como teclado (keyboard wedge), padrão comum em coletores Zebra,
Honeywell, Urovo, Newland e similares.

## Funcionalidades atuais

- Leitura sequencial de CDB, O.S., EAN e quantidade de caixas.
- Manutenção do mesmo CDB e da mesma O.S. para registrar vários produtos.
- Quantidade padrão de uma caixa quando o valor informado não é numérico.
- Confirmação por vibração e mensagem visual.
- Lista dos registros recentes.
- Edição e exclusão de registros.
- Limpeza do histórico mediante confirmação.
- Relatório diário com total de caixas e endereços distintos.
- Exportação e compartilhamento do relatório diário em CSV.
- Persistência local com Room/SQLite e migrações de banco de dados.
- Funcionamento a partir do Android 5.0 (API 21).

## Fluxo de uso

1. Bipe ou digite o CDB do endereço e pressione Enter.
2. Bipe ou digite o número da O.S. e pressione Enter.
3. Bipe o EAN do produto e pressione Enter.
4. Informe a quantidade de caixas e pressione Enter para salvar.
5. Continue bipando outros EANs para o mesmo endereço e O.S.
6. Use **Trocar Endereço** para iniciar uma nova sequência.
7. Use **Ver Relatório do Dia** para consultar e compartilhar o CSV.

Os dados permanecem somente no aparelho. A opção de limpar o histórico é
irreversível e deve ser usada apenas depois que os relatórios necessários forem
exportados.

## Tecnologias e configuração

- Kotlin 1.9.22
- Android Gradle Plugin 8.2.2
- Gradle Wrapper 8.7
- AndroidX, Material Components e View Binding
- Room 2.6.1 com KAPT
- Coroutines 1.7.3
- `compileSdk` e `targetSdk`: 34
- `minSdk`: 21
- Bytecode Java/Kotlin: JVM 11
- Banco de dados: `coletor_produtividade.db`, schema versão 4

## Pré-requisitos

- JDK 17 para executar o Android Gradle Plugin 8.x.
- Android SDK Platform 34 instalado.
- Android SDK Build Tools e Platform Tools (`adb`).
- Android Studio, opcional, para desenvolvimento pela interface gráfica.

Confirme o Java ativo:

```bash
java -version
```

No Linux/macOS, se o wrapper não estiver executável:

```bash
chmod +x gradlew
```

## Compilação pela linha de comando

Execute os comandos na raiz do projeto:

```bash
cd /caminho/para/ColetorProdutividade
```

Gerar o APK de desenvolvimento:

```bash
./gradlew assembleDebug
```

Arquivo gerado:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Limpar os artefatos e recompilar:

```bash
./gradlew clean assembleDebug
```

No Windows, substitua `./gradlew` por `gradlew.bat`.

## Testes e verificações

Executar os testes unitários:

```bash
./gradlew testDebugUnitTest
```

Executar a análise estática do Android:

```bash
./gradlew lintDebug
```

Executar testes, lint e compilação em uma única validação:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Os relatórios ficam, em geral, em `app/build/reports/`.

## Execução pelo Android Studio

1. Abra o Android Studio e selecione **Open**.
2. Escolha a pasta raiz deste projeto.
3. Aguarde o Gradle Sync e instale o SDK 34 se solicitado.
4. Ative as opções de desenvolvedor e a depuração USB no aparelho.
5. Conecte o aparelho, aceite a autorização USB e clique em **Run**.

## Deploy interno em aparelho Android

O fluxo atual recomendado para homologação e uso interno é gerar o APK debug e
instalá-lo via USB.

Confira se o aparelho foi reconhecido:

```bash
adb devices
```

Compile e instale diretamente com o Gradle:

```bash
./gradlew installDebug
```

Ou gere o APK e instale-o separadamente, preservando os dados de uma instalação
anterior:

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Se houver mais de um aparelho conectado, selecione-o pelo identificador exibido por
`adb devices`:

```bash
adb -s IDENTIFICADOR_DO_APARELHO install -r app/build/outputs/apk/debug/app-debug.apk
```

Também é possível copiar `app-debug.apk` para o coletor e abri-lo no próprio
aparelho. Nesse caso, o Android pode solicitar permissão para instalar aplicativos
desconhecidos a partir do gerenciador de arquivos utilizado.

### Atualização de uma instalação existente

Use `adb install -r` ou instale o novo APK sobre o anterior. Para que o Android aceite
a atualização e preserve o banco local, o novo APK precisa manter o mesmo
`applicationId` (`com.coletor.produtividade`) e a mesma chave de assinatura.

Não desinstale o aplicativo antes da atualização, pois a desinstalação remove os
dados locais. Exporte o CSV antes de qualquer reinstalação ou limpeza planejada.

## Build e deploy de release

O tipo `release` utiliza minificação, redução de recursos e as regras do ProGuard:

```bash
./gradlew assembleRelease
```

Os artefatos são gerados em:

```text
app/build/outputs/apk/release/
```

Atualmente o projeto **não possui uma chave de assinatura release configurada no
Gradle**. Portanto, `assembleRelease` não produz, por si só, um APK pronto para deploy
em produção. Para distribuir uma versão release:

1. Crie e proteja um keystore da organização.
2. Configure um `signingConfig` para `release` sem versionar senhas ou o keystore.
3. Atualize `versionCode` e `versionName` em `app/build.gradle.kts`.
4. Execute testes, lint e `assembleRelease`.
5. Valide a assinatura e instale o APK em um aparelho de homologação.
6. Guarde a chave com backup seguro; futuras atualizações exigem a mesma chave.

Para gerar a chave manualmente, um exemplo é:

```bash
keytool -genkeypair -v -keystore coletor-produtividade.jks -alias coletor-produtividade -keyalg RSA -keysize 2048 -validity 10000
```

O keystore e suas credenciais nunca devem ser adicionados ao Git. Para publicação
na Google Play, gere também um Android App Bundle depois de configurar a assinatura:

```bash
./gradlew bundleRelease
```

O bundle será criado em `app/build/outputs/bundle/release/`. A Google Play não aceita
APK debug como versão de produção.

## Solução de problemas

### `Permission denied: ./gradlew`

```bash
chmod +x gradlew
```

### Java incompatível

Selecione um JDK 17 no `JAVA_HOME` ou, no Android Studio, em **Gradle JDK**. Embora o
código gere bytecode compatível com Java 11, o Android Gradle Plugin precisa do JDK 17
para executar.

### SDK 34 não encontrado

Instale **Android SDK Platform 34** pelo SDK Manager do Android Studio e confirme que
`ANDROID_HOME` ou `local.properties` aponta para o SDK correto.

### Aparelho não aparece no `adb devices`

- Confirme que a depuração USB está habilitada.
- Aceite a chave RSA exibida no aparelho.
- Troque o cabo ou o modo USB.
- No Windows, instale o driver USB do fabricante.

### `INSTALL_FAILED_UPDATE_INCOMPATIBLE`

O APK instalado foi assinado com outra chave. Para preservar dados, use um APK com a
assinatura original. Desinstalar resolve o conflito, mas apaga o banco local.

## Estrutura principal

```text
app/src/main/java/com/coletor/produtividade/
├── MainActivity.kt          # fluxo de bipagem e registros recentes
├── ReportActivity.kt        # relatório diário
├── ScanAdapter.kt           # lista, edição e exclusão
├── CsvExporter.kt           # geração e compartilhamento do CSV
└── data/
    ├── ScanRecord.kt        # entidade persistida
    ├── ScanDao.kt           # consultas e operações do banco
    └── AppDatabase.kt       # Room e migrações
```

Os schemas exportados pelo Room ficam em `app/schemas/` e devem acompanhar alterações
de estrutura do banco.

## Dados e privacidade

- Não há permissão de internet no manifesto.
- Os registros são armazenados no banco privado do aplicativo.
- O backup do aplicativo está desabilitado.
- O CSV é criado temporariamente no cache e compartilhado por `FileProvider`.
- Antes de entregar ou substituir um aparelho, exporte o necessário e limpe os dados.
