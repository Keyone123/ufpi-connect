# Prompt para iniciar a etapa 1 no Claude Code

Na raiz do repositório UFPI Connect, leia `CLAUDE.md` e `docs/plano_de_desenvolvimento.md`. Consulte o modelo de dados em `docs/documentacao_tcc_smart_campus.md`. Implemente a **etapa 1 — Banco de dados e consulta pública por zona** e encerre após verificar os critérios de aceite dessa etapa.

1. Comece por `git status` e pelo diff atual. Confira o Docker Compose, o POM, o datasource e os testes existentes. Incorpore as configurações e alterações locais já presentes, preservando o trabalho do usuário.
2. Implemente as migrações e a consulta pública por local no backend Spring Boot, respeitando os nomes de domínio em português e o prefixo `/api`. Concilie as migrações com a configuração atual do Hibernate e preserve os dados existentes. Use dados de teste isolados para as duas salas e os avisos.
3. Aplique no servidor os filtros de local, visibilidade, estado e vigência. Teste os limites de tempo com um instante controlado. Cubra todos os casos de aceite descritos no plano.
4. Valide as migrações em PostgreSQL e execute os testes do backend pelo Maven Wrapper. Descreva uma chamada reproduzível à API e o resultado esperado. Ao concluir, informe os arquivos alterados, a rota, as decisões sobre o esquema e os testes efetivamente executados. Se alguma verificação depender de um recurso indisponível, identifique a pendência.
