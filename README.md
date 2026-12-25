# AgroManager BR

Aplicativo Android nativo para gestão agrícola, com funcionamento **offline-first**. Os dados são mantidos localmente no dispositivo por Room/SQLite; o funcionamento principal não depende de internet, conta ou servidor.

![Ícone do aplicativo AgroManager BR](documentation/images/app-icon.png)

## Versão 0.9.0

- Interface em tema escuro, com painel inicial resumido e navegação agrupada.
- Kotlin, Jetpack Compose e Material 3.
- Room/SQLite, Coroutines e Flow.
- Android mínimo: API 26. Compilação e alvo: API 37.
- Gradle 9.9.4 e Android Gradle Plugin 9.1.1.

## Funcionalidades

| Módulo | Recursos |
|---|---|
| Propriedades | Cadastro, edição e exclusão protegida por dependências. |
| Talhões, culturas e safras | Cadastros, edição, IDs e vínculos preservados. |
| Campo | Atividades, aplicações de insumos e apontamentos de colheita. |
| Estoque | Itens, entradas e saídas, saldo calculado, alerta de mínimo e movimentações transacionais para impedir saldo negativo. |
| Máquinas | Equipamentos, manutenção, abastecimento e histórico de combustível; validação de horímetro/odômetro. |
| Financeiro | Receitas e despesas por competência, fluxo de caixa realizado e contas pendentes. |
| Relatórios | Produtividade por safra e indicadores financeiros. |
| Backup | Exportação e restauração local pelo seletor Android. |

A migração do esquema do banco Room até a versão 4 possui testes automatizados. A restauração manual de um arquivo de backup legado v3 ainda precisa de validação prática adicional.

## Testes e validação

- 8 testes unitários aprovados.
- 11 testes instrumentados aprovados em Samsung Galaxy A01 (SM-A015M, Android 12).
- Cobertura de cálculos financeiros e de combustível, regras de estoque, CRUD, integridade relacional, restrições de exclusão e migração Room.
- Lint Android sem avisos ou erros.
- APK 0.9.0 instalado e iniciado no dispositivo de teste.

## Baixar

Consulte a seção [Releases](../../releases) para baixar o APK disponível. A publicação inicial 0.9.0 utiliza um APK de depuração destinado a testes; ainda não é um pacote assinado para distribuição de produção.

## Créditos

A referência funcional ao projeto farmOS e as atribuições de tecnologias de terceiros estão documentadas em [Créditos e atribuições](documentation/CREDITS.md). O ícone exibido acima foi renderizado dos arquivos vetoriais originais do AgroManager BR.
## Estrutura do projeto

- `android/`: aplicativo Android nativo.
- `frontend/`: protótipo web complementar.
- `documentation/`: arquitetura, modelo de dados, módulos, roadmap e imagens do aplicativo.
- `tests/`: testes e recursos auxiliares.

## Compilar no Windows

Instale o Android SDK e configure o caminho do SDK em `android/local.properties` (arquivo local, não versionado). Em seguida:

```powershell
cd android
.\gradlew.bat testDebugUnitTest assembleDebug
```

Para executar os testes instrumentados, conecte um dispositivo Android com depuração USB habilitada:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

O APK de depuração é gerado em `android/app/build/outputs/apk/debug/app-debug.apk`.