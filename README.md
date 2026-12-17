# Rastreamento

App Android em Kotlin para rastreamento de encomendas.

## Funcionalidades
- Cadastro manual de encomendas (código, transportadora, descrição)
- Armazenamento local com Room (SQLite)
- Integração com Mercado Livre:
  - API oficial de shipments (opcional, via clientId/clientSecret)
  - Fallback via consulta pública HTML
- Backup e restauração em JSON (exportar/importar)
- Sem anúncios, sem Firebase, sem telemetria, sem rastreamento de usuário

## Como compilar
```bash
./gradlew assembleDebug