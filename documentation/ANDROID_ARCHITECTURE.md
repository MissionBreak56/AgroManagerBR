# AgroManager BR — Arquitetura Android

## Direção
Android nativo é a plataforma principal. O app é offline-first e não depende de servidor.

## Stack
- Kotlin, Android SDK e Jetpack Compose/Material 3.
- Room/SQLite como persistência local.
- Coroutines e Flow para operações assíncronas.
- Navigation Compose e componentes Material 3.

## Camadas
- UI: telas Compose.
- Domain: validações e regras de negócio.
- Data: entidades Room e DAOs.
- Futuro: repositórios, casos de uso, backup e sincronização opcional.

## Persistência
O banco local contém propriedades, talhões, culturas e safras. As relações usam chaves estrangeiras e índices. Migrações Room são explícitas, sem fallback destrutivo.

## Integridade
- Talhões pertencem a uma propriedade.
- Safras pertencem a uma propriedade e a uma cultura.
- Safra pode estar vinculada a um talhão.
- Exclusões de propriedades e culturas usadas por safras são bloqueadas pelo banco.
- Área e ciclos são validados antes da gravação.
- Datas de safra usam formato ISO 8601 (AAAA-MM-DD).

## Estado
CRUD inicial de propriedades, talhões, culturas e safras. Edição de propriedades disponível. Edição avançada de talhões/culturas/safras, repositórios dedicados e validação em dispositivo seguem pendentes.
