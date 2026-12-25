# Arquitetura do AgroManager BR

## Princípios
1. Android nativo é a plataforma principal.
2. O aplicativo funciona offline e não depende de serviços externos.
3. Room/SQLite é a fonte local primária dos dados.
4. Regras de negócio ficam independentes da interface.
5. Operações de banco são assíncronas e nunca bloqueiam a thread principal.
6. Dados relacionados preservam integridade referencial.
7. Sincronização e painel Web são extensões futuras, não requisitos do produto.

## Componentes
- Android: Kotlin, Jetpack Compose e Material 3.
- Persistência: Room/SQLite, DAOs, repositórios e migrações versionadas.
- Domínio: validações, casos de uso e regras agrícolas.
- Tarefas futuras: WorkManager para backup ou sincronização opcional.
- Web: protótipo complementar separado do funcionamento do app.

## Segurança e integridade
- Não armazenar segredos no APK.
- Validar dados antes de gravar.
- Evitar exclusões que deixem registros órfãos.
- Implementar backup e restauração com validação antes de substituir dados.
- Usar migrações explícitas para mudanças no esquema Room.

## Estado
O app Android inicial contém cadastro local de propriedades com Room. Talhões, culturas, safras e demais módulos ainda estão no roadmap. Nenhum backend ou ambiente de servidor faz parte da configuração atual.
