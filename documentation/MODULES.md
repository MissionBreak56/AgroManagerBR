# Módulos do AgroManager BR

## Organização funcional
1. Visão geral: indicadores locais e alertas operacionais.
2. Propriedades: identificação, localização, área e observações.
3. Talhões: divisão das propriedades em áreas produtivas.
4. Culturas: espécies, cultivares e ciclos.
5. Safras: planejamento, acompanhamento e encerramento.
6. Campo: atividades, aplicações e apontamentos de colheita.
7. Estoque: insumos, entradas, saídas, saldo e alerta de mínimo.
8. Máquinas: cadastro, horímetro/odômetro, abastecimento, consumo e manutenção.
9. Financeiro: receitas, despesas, competência e fluxo de caixa.
10. Mapas: limites, áreas e localização dos talhões.
11. Clima e sensores: registros ambientais e leituras locais.
12. Relatórios: produtividade e indicadores financeiros.
13. Assistente: apoio contextual com dados autorizados pelo usuário.
14. Backup: exportação e restauração local do SQLite.

## Regras
- Room/SQLite local é a fonte primária de dados.
- Relacionamentos usam IDs locais e chaves estrangeiras.
- Exclusões respeitam dependências.
- Movimentações de estoque que geram saldo negativo são bloqueadas transacionalmente.
- Leituras de horímetro/odômetro não podem retroceder.
- Nenhuma funcionalidade essencial depende de servidor ou internet.

## Estado na versão 0.8.0
Disponíveis: propriedades, talhões, culturas, safras, operações de campo, estoque, máquinas, combustível, manutenção, financeiro, relatórios iniciais e backup/restauração. Mapas, clima/sensores, exportação avançada de relatórios e assistente de IA permanecem no roadmap.
