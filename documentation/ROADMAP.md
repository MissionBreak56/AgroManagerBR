# AgroManager BR â€” Roadmap Android

## Fase 1 â€” FundaÃ§Ã£o
- [x] Kotlin + Jetpack Compose e Material 3.
- [x] Room/SQLite como persistÃªncia local.
- [x] Cadastro de propriedades.
- [x] Build e testes unitÃ¡rios.
- [x] InstalaÃ§Ã£o e inicializaÃ§Ã£o no Samsung Galaxy A01.

## Fase 2 â€” Cadastros agrÃ­colas
- [x] Propriedades: cadastrar, editar e excluir com proteÃ§Ã£o de dependÃªncias.
- [x] TalhÃµes: cadastrar, editar e excluir respeitando relacionamentos.
- [x] Culturas: cadastrar, editar e excluir respeitando safras vinculadas.
- [x] Safras: cadastrar, editar e excluir respeitando aplicaÃ§Ãµes e colheitas vinculadas.
- [x] ValidaÃ§Ã£o de nomes, Ã¡reas, ciclos, datas e relacionamentos.
- [x] MigraÃ§Ãµes Room 1 â†’ 2 â†’ 3 â†’ 4 sem descarte de dados.

## Fase 3 â€” OperaÃ§Ã£o rural
- [x] Atividades agrÃ­colas vinculadas Ã  propriedade, talhÃ£o opcional e safra opcional.
- [x] AplicaÃ§Ãµes de fertilizantes/defensivos por safra.
- [x] Apontamentos de colheita.
- [x] Estoque com saldo derivado, transaÃ§Ãµes atÃ´micas e bloqueio de saldo negativo.
- [x] Alerta operacional de estoque no mÃ­nimo ou abaixo dele.
- [x] MÃ¡quinas, manutenÃ§Ã£o, abastecimento e histÃ³rico de combustÃ­vel.
- [x] Consumo mÃ©dio por intervalo tanque-cheio a tanque-cheio.
- [x] ValidaÃ§Ã£o monotÃ´nica do horÃ­metro/odÃ´metro.
- [x] Financeiro por competÃªncia separado do caixa efetivamente recebido/pago.

## Fase 4 â€” Recursos avanÃ§ados
- [ ] Mapas e geolocalizaÃ§Ã£o.
- [ ] Clima e sensores.
- [x] RelatÃ³rios locais de produtividade, competÃªncia e fluxo de caixa.
- [ ] ExportaÃ§Ã£o de relatÃ³rios.
- [x] Backup e restauraÃ§Ã£o SQLite local.
- [ ] Assistente de IA.

## Fase 5 â€” ExtensÃµes opcionais
- [ ] SincronizaÃ§Ã£o offline idempotente, se necessÃ¡ria.
- [ ] Painel Web complementar.

## Android 0.8.0 â€” validaÃ§Ã£o
- [x] 8 testes unitÃ¡rios.
- [x] 11 testes instrumentados no Samsung Galaxy A01 (Android 12).
- [x] CRUD de talhÃµes, culturas e safras preservando IDs e relacionamentos.
- [x] Teste de concorrÃªncia no estoque: duas saÃ­das simultÃ¢neas nÃ£o ultrapassam o saldo disponÃ­vel.
- [x] Teste de migraÃ§Ã£o Room 1 â†’ 4 preservando dados anteriores.
- [x] Teste de persistÃªncia de abastecimento e restriÃ§Ã£o de exclusÃ£o da mÃ¡quina referenciada.
- [x] SeparaÃ§Ã£o de resultado por competÃªncia e fluxo de caixa.
- [x] LÃ³gica de atualizaÃ§Ã£o de backup v3 para v4 no arquivo temporÃ¡rio.

A validaÃ§Ã£o runtime do fluxo completo de restauraÃ§Ã£o v3 â†’ v4 deve ser repetida no aparelho com um arquivo legado selecionado. Mapas, clima, exportaÃ§Ã£o avanÃ§ada e assistente de IA permanecem no roadmap.

