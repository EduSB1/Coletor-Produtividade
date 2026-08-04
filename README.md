# Coletor de Produtividade

App Android simples para bipagem de CDB (endereço) + EAN (produto) com registro de horário,
e geração de relatório diário exportável em CSV.

## Como funciona

1. **Tela principal**: bipe o CDB do endereço → o app trava esse campo e libera o campo de EAN.
2. Bipe quantos EANs quiser para aquele endereço — cada leitura já salva automaticamente
   (com data/hora) e o campo limpa sozinho para o próximo produto.
3. Ao chegar em um novo endereço, toque em **"Trocar Endereço"** e bipe o novo CDB.
4. No fim do dia, toque em **"Ver Relatório do Dia"** para ver o resumo (total de itens,
   endereços visitados, lista detalhada) e depois **"Compartilhar CSV"** para enviar o
   arquivo por WhatsApp, e-mail, etc.

O app funciona com qualquer leitor de código de barras que se comporte como teclado
("keyboard wedge"), que é o padrão da maioria dos coletores de dados (Zebra, Honeywell,
Urovo, Newland, etc.) — não depende de nenhum SDK específico de fabricante.

Todos os dados ficam salvos localmente no aparelho (banco SQLite via Room), sem necessidade
de internet.

## Como abrir e gerar o instalável (.apk)

1. Instale o [Android Studio](https://developer.android.com/studio) (gratuito).
2. Abra o Android Studio → **Open** → selecione a pasta `ColetorProdutividade` (esta pasta).
3. Na primeira abertura, o Android Studio vai pedir para sincronizar o Gradle e, se
   necessário, criar o `gradle wrapper` automaticamente — apenas aceite ("Sync Now" /
   "OK" em qualquer prompt).
4. Conecte o coletor de dados no PC via USB (com "Depuração USB" ativada nas opções de
   desenvolvedor do aparelho) e clique em **Run ▶** para instalar direto no aparelho.
5. Para gerar o `.apk` para instalar em vários aparelhos sem PC: menu **Build →
   Build Bundle(s) / APK(s) → Build APK(s)**. O arquivo fica em
   `app/build/outputs/apk/debug/app-debug.apk` — basta copiar para os coletores
   e instalar (permita "fontes desconhecidas" no Android).

## Estrutura do projeto

```
app/src/main/java/com/coletor/produtividade/
├── MainActivity.kt          → tela de bipagem
├── ReportActivity.kt        → relatório do dia + exportar CSV
├── ScanAdapter.kt           → lista de bipagens (RecyclerView)
├── CsvExporter.kt           → gera o arquivo CSV e compartilha
└── data/
    ├── ScanRecord.kt        → estrutura de cada bipagem (CDB, EAN, horário)
    ├── ScanDao.kt           → consultas ao banco
    └── AppDatabase.kt       → banco de dados local (Room/SQLite)
```

## Possíveis melhorias futuras (fáceis de adicionar depois)

- Identificar o operador/usuário logado, para relatório por pessoa.
- Impedir EAN duplicado no mesmo endereço no mesmo dia (alerta de bipagem repetida).
- Meta de produtividade por hora, com alerta visual.
- Enviar os dados automaticamente para uma planilha na nuvem (Google Sheets) quando
  tiver Wi-Fi, mantendo o funcionamento 100% offline como está hoje.
