# AgroManager BR — Modelo de dados Android

## Fonte de dados
Room/SQLite no dispositivo é a fonte primária. O aplicativo funciona sem servidor e sem internet.

## Entidades implementadas
- PropertyEntity: nome, município, UF, área, observações e data de criação.
- PlotEntity: propriedade, nome, área, tipo de solo e observações.
- CropEntity: espécie, cultivar, ciclo e observações.
- HarvestEntity: propriedade, cultura, talhão opcional, nome, datas, área e estado.
- FieldActivityEntity: atividade agrícola associada à propriedade, talhão opcional e safra opcional.
- InputApplicationEntity: aplicação de fertilizante/defensivo vinculada à safra.
- HarvestRecordEntity: produção colhida por data, quantidade, unidade e umidade opcional.
- InventoryEntity e InventoryMovementEntity: itens e movimentações; saldo derivado do histórico, sem duplicação.
- MachineryEntity e MaintenanceEntity: máquinas e histórico de manutenção.
- FuelRecordEntity: litros, custo, data, leitura de horímetro/odômetro, indicador de tanque cheio e observações.
- FinancialEntryEntity: receitas e despesas vinculadas à propriedade, com situação de pagamento.

## Integridade referencial
- Talhões referenciam propriedades.
- Safras referenciam propriedade e cultura com exclusão restrita; talhão é opcional.
- Atividades referenciam propriedade; talhão e safra são opcionais.
- Aplicações e apontamentos de colheita referenciam safra com exclusão restrita.
- Movimentações de estoque referenciam itens com exclusão restrita.
- Manutenções e abastecimentos referenciam máquinas com exclusão restrita.
- Lançamentos financeiros referenciam propriedades com exclusão restrita.

## Regras de domínio
- Nome com pelo menos dois caracteres.
- Áreas finitas e não negativas; talhão com área positiva e limitada à área informada da propriedade.
- Ciclo de cultura entre 0 e 2000 dias.
- Datas ISO 8601 válidas; quando ambas são informadas, data final não pode anteceder a inicial.
- Saídas e exclusões de movimentações de estoque são verificadas dentro de transações SQLite.
- Leituras de horímetro/odômetro são finitas, não negativas e monotônicas.
- Consumo médio usa intervalos entre abastecimentos marcados como tanque cheio; L/h para horímetro e L/100 km para odômetro.
- Resumo financeiro separa receitas/despesas por competência de valores efetivamente recebidos/pagos e contas pendentes.

## Migrações
- MIGRATION_1_2: adiciona observações à propriedade e cria talhões, culturas e safras.
- MIGRATION_2_3: cria tabelas operacionais, estoque, máquinas, manutenção e financeiro.
- MIGRATION_3_4: cria fuel_records e seus índices.
- Migrações preservam as tabelas e dados anteriores; não existe fallback destrutivo.

## Backup
Backups Room v3 podem ser atualizados no arquivo temporário para v4 durante a restauração. Backups v4 passam pela verificação de integridade SQLite, chaves estrangeiras e tabelas obrigatórias antes de substituir o banco ativo.
