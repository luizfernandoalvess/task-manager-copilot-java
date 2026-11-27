# Relatório da atividade
## Integrantes
Luiz Fernando Alves e Silva
## Prompts utilizados

Use a Skill code-review. Analise somente o git diff atual e não edite arquivos.
Classifique achados em CRITICAL, HIGH, MEDIUM, LOW ou SUGGESTION.
Para cada achado, mostre arquivo, evidência, impacto e correção recomendada.
Verifique aderência ao AGENTS.md e testes faltantes.

Use a Skill code-review. Analise somente o git diff atual e não edite arquivos.
Classifique achados em CRITICAL, HIGH, MEDIUM, LOW ou SUGGESTION.
Para cada achado, mostre arquivo, evidência, impacto e correção recomendada.
Verifique aderência ao AGENTS.md e testes faltantes.

Leia AGENTS.md e use backend-java, frontend e testing.
Novo requisito: GET /api/tasks deve aceitar os parâmetros opcionais title
(busca parcial, ignorando maiúsculas/minúsculas) e status (PENDING, IN_PROGRESS ou DONE),
usados juntos ou separados. O frontend deve ter campos para esses filtros.
Não implemente ainda. Analise impactos em controller, service, repository,
frontend e testes. Apresente um plano incremental e os arquivos afetados.

Implemente o plano em pequenas etapas. Preserve a arquitetura.
Ao final de cada etapa, compile ou execute os testes relevantes.
Não adicione frameworks nem dependências desnecessárias.

Use a Skill testing. Crie testes para os filtros: só título, só status,
os dois juntos, nenhum filtro e busca sem diferenciar maiúsculas de minúsculas.
Use Arrange, Act, Assert. Não enfraqueça asserções existentes.

## Plano proposto pelo Copilot
Plano incremental
Etapa 1 — Contrato da API
Alterar TaskController.java:
Adicionar @RequestParam(required = false) String title.
Adicionar @RequestParam(required = false) TaskStatus status.
Manter GET /api/tasks como endpoint único.
Permitir que os parâmetros sejam usados isoladamente ou combinados.
Manter validação automática do enum: status desconhecido deve retornar 400 com JSON existente.
Comportamento esperado:

Sem filtros: todas as tarefas.
Apenas título: correspondência parcial case-insensitive.
Apenas status: igualdade exata.
Ambos: filtros combinados com AND.
Etapa 2 — Regras no Service
Alterar TaskService.java:
Ampliar findAll(...) para receber title e status.
Delegar a consulta ao repository.
Tratar title vazio ou composto apenas por espaços como ausência de filtro.
Não incluir regras de filtro no controller; o service permanece responsável pela coordenação das regras.
Etapa 3 — Consulta no Repository
Alterar TaskRepository.java.
Adicionar uma consulta JPA que:
Combine título e status opcionalmente.
Faça busca parcial case-insensitive no título.
Preserve os resultados atuais quando os parâmetros forem omitidos.
Uma consulta @Query com parâmetros nullable é mais simples que quatro métodos derivados separados.
Etapa 4 — Frontend
Alterar index.html:
Campo textual para título.
Select para status com opção “Todos”.
Botões de aplicar filtro e limpar filtros.
Alterar app.js:
Construir a URL com URLSearchParams.
Omitir parâmetros vazios.
Enviar filtros como ?title=...&status=....
Preservar o tratamento atual de loading e erro.
Reutilizar load() para listar os resultados filtrados.
O layout de styles.css pode precisar de ajustes responsivos mínimos para os novos controles.

Testes necessários
Controller
Ampliar TaskControllerTest.java:

GET sem parâmetros.
GET somente por título.
GET somente por status.
GET por título e status simultaneamente.
Status desconhecido retorna 400.
Confirmar os parâmetros recebidos pelo service.
Service
Ampliar TaskServiceTest.java:

Delegação dos parâmetros ao repository.
Sem filtros.
Título vazio convertido em filtro ausente.
Combinação de título e status.
Preservação de item inexistente e demais comportamentos atuais.
Repository
Ampliar TaskRepositoryTest.java:

Busca parcial.
Busca case-insensitive.
Filtro apenas por status.
Combinação título/status.
Resultado vazio.
Sem filtros.
Arquivos afetados
TaskController.java
TaskService.java
TaskRepository.java
index.html
app.js
styles.css, somente se necessário para responsividade
TaskControllerTest.java
TaskServiceTest.java
TaskRepositoryTest.java

## Alterações aceitas e rejeitadas
| Origem | Sugestão do Copilot | Decisão | Motivo |
|---|---|---|---|
| Plano | Criar enum Priority com LOW, MEDIUM, HIGH | Aceita | Segue o requisito e as regras do AGENTS.md |
| Plano | Adicionar biblioteca nova para validação | Rejeitada | O AGENTS.md proíbe dependência sem justificativa |
| Código | Controller chamando o Repository | Rejeitada | Viola a arquitetura Controller → Service → Repository |
| Testes | Teste de prioridade nula | Aceita com ajuste | Ajustei a mensagem esperada de erro |
| Code review | [MEDIUM] Falta teste de prioridade inválida | Aceita | Adicionei o teste |
| Code review | [SUGGESTION] Renomear método | Rejeitada | Mudaria o padrão do projeto sem ganho real |

## Evidências de testes
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 4.263 s -- in br.edu.taskmanager.repository.TaskRepositoryTest
[INFO] Running br.edu.taskmanager.service.TaskServiceTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.094 s -- in br.edu.taskmanager.service.TaskServiceTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 19, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS

## Erro investigado e causa raiz
**Erro provocado:** alterei `/api/tasks` para `/api/task` em `app.js`.

**Sintoma:** a lista de tarefas não carregou no navegador.

**Evidência:** requisição `GET /api/task` retornou 404 (print da aba Network).

**Investigação com o Copilot:** [prompt usado e resumo do diagnóstico dele]

**Causa raiz:** o frontend chamava uma rota inexistente. O backend expõe
`/api/tasks`, então o servidor respondeu 404.

**Correção aplicada:** restaurei `/api/tasks` no `app.js` (mudança de uma linha).

**Verificação:** reiniciei a aplicação e a listagem voltou a funcionar.
Não commitei o erro proposital.

<img width="1600" height="852" alt="Captura de tela 2026-11-27 122816" src="https://github.com/user-attachments/assets/84f67bed-157d-4578-9d66-3e36788d83eb" />


## Resultado do code review
Achados
MEDIUM — Double submit pode criar tarefas duplicadas
Arquivo: app.js
Evidência: o handler de submit aguarda a requisição, mas não desabilita o botão nem mantém estado de envio, permitindo múltiplos submits rápidos.
Impacto: chamadas POST repetidas podem criar registros duplicados; PUTs concorrentes também podem gerar atualizações fora de ordem.
Correção recomendada: adicionar um bloqueio isSubmitting e desabilitar o botão durante a requisição, sempre liberando-o no finally.
LOW — Atualizações da lista podem ficar obsoletas
Arquivo: app.js
Evidência: load() permite chamadas concorrentes sem invalidação ou cancelamento das respostas anteriores.
Impacto: uma requisição GET iniciada antes de criar, editar ou excluir pode concluir depois e restaurar dados antigos na interface.
Correção recomendada: usar AbortController ou um contador de requisição para aceitar apenas a resposta mais recente.
SUGGESTION — Faltam testes automatizados do frontend
Arquivo: app.js
Evidência: não há configuração ou arquivos de teste JavaScript associados à alteração. Os testes atuais cobrem apenas backend em TaskControllerTest.java, TaskServiceTest.java e TaskRepositoryTest.java.
Impacto: regressões em criação, edição, exclusão, loading e tratamento de erros podem passar sem detecção.
Correção recomendada: adicionar testes do frontend com Jest/Vitest ou Playwright cobrindo submit único, cancelamento de edição, exclusão confirmada e respostas HTTP de erro.
Aderência ao AGENTS.md
Arquitetura backend e uso de DTOs não foram alterados na alteração revisada.
Frontend continua consumindo /api/tasks.
Não foram encontrados segredos, stack traces expostos ou alterações de dependências no diff indicado.
A alteração usa textContent ao renderizar título e descrição, evitando inserção HTML.

## Aprendizados
Com essa atividade, aprendi como é feito o desenvolvimento de uma aplicação Java Full Stack com o auxílio do GitHub Copilot. Pude perceber como é supervisionar e validar um código gerado por inteligência artificial. Também aprendi como integrar o Git ao Visual Studio Code a fim de otimizar o trabalho.
