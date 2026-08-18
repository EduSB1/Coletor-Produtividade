# Pipeline: app → API HTTP → Postgres → Metabase

Contexto registrado em 2026-08-13 a partir de uma discussão sobre como levar os dados
coletados pelo app (ColetorProdutividade) para um banco Postgres e, a partir dali,
alimentar um dashboard no Metabase.

**Atualizado em 2026-08-17**: a decisão original (pipeline baseado em CSV + Airflow lendo
uma pasta de rede) foi revista. O caminho escolhido agora é o app enviar os dados
diretamente via API HTTP para um backend que grava no Postgres — sem depender de
exportação manual de CSV nem de uma DAG de ingestão de arquivo.

## Estado atual do app (levantado no código)

- O app é **100% offline** hoje. Não há permissão `INTERNET` no `AndroidManifest.xml`,
  nem Retrofit/OkHttp/JDBC nas dependências — isso ainda precisa ser adicionado para o
  envio HTTP funcionar.
- Os dados coletados ficam num banco **Room local** (SQLite), tabela `scan_records`:
  - `id`, `cdb`, `os`, `ean`, `quantidadeCaixas`, `timestamp`
  - Definição em `app/src/main/java/com/coletor/produtividade/data/ScanRecord.kt`
- A exportação manual em CSV já existe (`CsvExporter.kt` + `ReportActivity.kt`,
  compartilhamento via `Intent.ACTION_SEND`) e continua útil como relatório do dia, mas
  deixou de ser o mecanismo de carga para o Postgres.

## Decisão de arquitetura

Caminhos avaliados para levar os dados ao Postgres:

1. **API HTTP intermediária** ✅ **escolhido** — o app envia via Retrofit/OkHttp para um
   backend, que grava no Postgres.
   - Não expõe credencial de banco no APK.
   - Lida melhor com Wi-Fi instável de armazém (retry no cliente, lote no envio).
   - O driver JDBC do Postgres não entra no app — só no backend.
2. **JDBC direto do app ao Postgres** — descartado: driver `org.postgresql:postgresql`
   não é oficialmente suportado em Android, exporia credencial de banco no APK, e sofre
   mais com instabilidade de Wi-Fi de armazém do que uma chamada HTTP com retry.
3. ~~Pipeline baseado em arquivo (CSV + Airflow lendo pasta de rede)~~ — descartado em
   2026-08-17 em favor do envio direto via API, para evitar a dependência de uma pasta de
   rede intermediária e de um passo manual/agendado de ingestão.

O Airflow deixa de ser o mecanismo de ingestão; seu papel futuro (se houver) fica restrito
a agregações/materializações sobre o Postgres, não à carga dos dados brutos.

## Backend (implementado)

- Stack: **Kotlin + Spring Boot** (Spring Boot 4.1, Gradle Kotlin DSL), pasta `backend/`
  na raiz do projeto.
- Endpoint `POST /api/scan-records`, aceita um lote de registros:
  ```json
  {
    "registros": [
      {
        "deviceId": "coletor-01",
        "cdb": "A01-02",
        "os": "12345",
        "ean": "7891000100103",
        "quantidadeCaixas": 3,
        "coletadoEm": "2026-08-17T11:00:00"
      }
    ]
  }
  ```
  Resposta: `{"salvos": [...], "duplicados": N}` — registros já existentes (mesma
  combinação `deviceId`+`cdb`+`os`+`ean`+`coletadoEm`) são ignorados, não duplicados.
- Persistência via Spring Data JPA (`ScanRecordEntity`, `ScanRecordRepository`), schema do
  banco é a fonte da verdade (`spring.jpa.hibernate.ddl-auto: validate`), não o Hibernate.
- Config local em `backend/src/main/resources/application.yml`, apontando para o Postgres
  do `db/docker-compose.yml`.

## Banco (implementado)

- `db/docker-compose.yml` + `db/init.sql`: Postgres 16 local de teste, container
  `coletor_produtividade_postgres`, porta `5432`, db `coletor_produtividade`, usuário/senha
  `coletor`/`coletor` (apenas ambiente local).
- Tabela `scan_records` espelha o payload da API (não o Room diretamente): `id` (serial),
  `device_id`, `cdb`, `os`, `ean`, `quantidade_caixas`, `coletado_em` (timestamp do scan),
  `recebido_em` (timestamp de chegada no servidor, `default now()`).
- `UNIQUE (device_id, cdb, os, ean, coletado_em)` garante idempotência: reenvio do mesmo
  lote (retry de rede) não duplica linhas.

## Pendências / próximos passos

- [ ] Adicionar permissão `INTERNET` e um client HTTP (Retrofit/OkHttp) no app Android,
      com fila local de envio e retry para tolerar Wi-Fi instável de armazém.
- [ ] Definir como o app obtém um `deviceId` estável (hoje o campo existe no schema e na
      API, mas o app não gera/envia esse identificador ainda).
- [ ] Adicionar autenticação/autorização no endpoint antes de expor o backend fora de
      `localhost` (hoje não há nenhuma).
- [ ] Migrar do Postgres local de teste para o Postgres já existente na empresa.
- [ ] Decidir onde o backend Spring Boot vai rodar em produção (container, VM, etc.).
- [ ] Metabase: nova conexão apontando para o Postgres, dashboard construído em cima da
      tabela `scan_records`.
