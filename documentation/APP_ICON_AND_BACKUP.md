# Ãcone e backup local â€” versÃ£o 0.8.0

## Ãcone Android
- Ãcone adaptativo vetorial em res/drawable/ic_agro_foreground.xml.
- Fundo em res/drawable/ic_agro_background.xml.
- Recursos adaptativos normal e circular em res/mipmap-anydpi/.
- Manifesto aponta para @mipmap/ic_launcher e @mipmap/ic_launcher_round.
- Identidade visual: trator verde, rodas amarelas, campos e sol sobre fundo verde-escuro.
- Vetor escalÃ¡vel, sem dependÃªncia de rede ou arquivos externos.

## Backup e restauraÃ§Ã£o
- ExportaÃ§Ã£o pelo seletor de documentos Android para arquivo SQLite.
- Checkpoint do WAL antes de copiar o banco.
- RestauraÃ§Ã£o pelo seletor de documentos, com confirmaÃ§Ã£o explÃ­cita.
- Integridade SQLite e chaves estrangeiras verificadas antes da substituiÃ§Ã£o.
- Backups v4 aceitos diretamente.
- Backups v3 recebem a migraÃ§Ã£o 3 â†’ 4 no arquivo temporÃ¡rio, adicionando a tabela de abastecimentos antes da validaÃ§Ã£o e restauraÃ§Ã£o.
- Outras versÃµes sÃ£o recusadas; o banco atual nÃ£o Ã© substituÃ­do por arquivo incompatÃ­vel.
- A restauraÃ§Ã£o fecha a instÃ¢ncia Room, substitui o arquivo interno e recria a Activity para reabrir o banco.
- allowBackup=false desativa backup automÃ¡tico gerenciado pelo Android; o backup manual local permanece disponÃ­vel.
- Nenhum servidor ou sincronizaÃ§Ã£o Ã© necessÃ¡rio.

## ValidaÃ§Ã£o de backup da versÃ£o 0.7.0
No Samsung Galaxy A01 (Android 12), o fluxo anterior gerou um SQLite de 139.264 bytes, com user_version=3, integrity_check=ok, 12 tabelas de domÃ­nio e foreign_key_check vazio. O arquivo vÃ¡lido foi restaurado e o app reabriu o banco; arquivo incompatÃ­vel de versÃ£o 0 foi recusado.

## ValidaÃ§Ã£o tÃ©cnica adicionada na versÃ£o 0.8.0
- MigraÃ§Ã£o automatizada Room 1 â†’ 4 aprovada em teste instrumentado.
- A lÃ³gica de restauraÃ§Ã£o atualiza arquivos temporÃ¡rios v3 para v4 antes de copiar para o banco ativo.
- A validaÃ§Ã£o runtime do fluxo completo de restauraÃ§Ã£o v3 â†’ v4 ainda deve ser repetida no aparelho com um arquivo legado selecionado.

## LimitaÃ§Ãµes
- NÃ£o foi simulada interrupÃ§Ã£o forÃ§ada durante cÃ³pia/restauraÃ§Ã£o.
- Anexos externos futuros precisarÃ£o ser incluÃ­dos no backup quando o app passar a armazenÃ¡-los.

