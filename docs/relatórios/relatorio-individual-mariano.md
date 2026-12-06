# Relatório Individual – Etapa 1

**Aluno:** Mariano Gabriel de Aquino Santos
**Cargo:** Engenheiro de QA/Testes
**Projeto:** Sistema de Adoção de Animais Domésticos (Grupo 9, POO 2026)
**Repositório:** [https://github.com/POO-EC-2026-2/grupo9](https://github.com/POO-EC-2026-2/grupo9)
**Data:** 05/12/2026

> Este relatório fica na pasta `docs/relatórios` do repositório do grupo. Todo o trabalho citado (código, testes e documentos) está nesse mesmo repositório.

---

## 1. Atribuição de cargo e tarefas

### O que foi atribuído a priori
Pelo `README.md` do projeto, fui designado **Engenheiro de QA/Testes**. As responsabilidades do cargo são:

- planejar a estratégia de testes do sistema;
- escrever e executar testes automatizados;
- executar testes funcionais na interface;
- registrar defeitos de forma reproduzível;
- manter a rastreabilidade entre requisitos, casos de teste e resultados.

### O que foi exercido na prática

| Responsabilidade | O que fiz | Evidência |
|---|---|---|
| Testes automatizados | Testes JUnit 5 da camada de serviço do backend (24 testes) | [`backend/src/test/java/com/grupo9/adocao/service/ServicosTest.java`](https://github.com/POO-EC-2026-2/grupo9/blob/main/backend/src/test/java/com/grupo9/adocao/service/ServicosTest.java) |
| Planejamento | Plano de testes com escopo, requisitos (RF01 a RF16), técnicas, ambiente, critérios de aceite e riscos | [`qa/plano-de-testes.md`](../qa/plano-de-testes.md) |
| Casos de teste | 24 casos automatizados (CT01 a CT24) e 28 manuais (TF01 a TF28), todos ligados a requisitos | [`qa/casos-de-teste.md`](../qa/casos-de-teste.md) |
| Rastreabilidade | Matriz requisito × caso de teste × método JUnit × status | [`qa/matriz-rastreabilidade.md`](../qa/matriz-rastreabilidade.md) |
| Execução e evidências | Duas execuções do `mvnw test` com prints e análise | [`qa/evidencia-execucao.md`](../qa/evidencia-execucao.md) |
| Testes manuais da interface | Execução dos 28 roteiros no JavaFX, com 85 prints ligados a cada teste | [`qa/execucao-testes-front.md`](../qa/execucao-testes-front.md) |
| Registro de defeitos | 2 defeitos reproduzidos e documentados (TF12 e TF15) | seção 5 de [`execucao-testes-front.md`](../qa/execucao-testes-front.md) |

---

## 2. Contribuição de acordo com a atribuição

### 2.1 O que foi cumprido

Resumo em números:

| Item | Resultado |
|---|---|
| Testes automatizados (JUnit 5) | **24 executados, 24 passaram, 0 falhas** (`Tests run: 24, Failures: 0, Errors: 0`) |
| Testes manuais da interface | **28 executados: 26 passaram e 2 falharam** |
| Requisitos cobertos | **16 de 16** (RF01 a RF16) |
| Defeitos encontrados | **2** (1 de severidade alta e 1 média) |
| Evidências | 85 prints organizados por teste em `docs/qa/img/` |

**Testes automatizados.** Escrevi testes de serviço que usam um banco SQLite **em memória** (`Banco.emMemoria()`) aberto e fechado a cada teste, o que isola os casos entre si. Eles cobrem:

- cadastro, filtro, edição e remoção de pets;
- validação de dados do adotante e criação de conta (e-mail normalizado e único);
- solicitação de adoção sem duplicidade, aprovação (o pet vira Adotado e os demais pedidos são recusados) e bloqueio de pedidos encerrados;
- registro de cuidados e próximos vencimentos;
- autenticação, usuário inativo, senha sem texto puro (hash) e permissões por perfil;
- carga de dados iniciais executada uma só vez.

Há casos negativos e de valor limite (por exemplo, senha curta, e-mail inválido e data de retorno anterior ao registro).

**Testes manuais.** Como o frontend em JavaFX não possui testes automatizados, escrevi 28 roteiros com passos e resultado esperado, e os executei. Cada resultado tem o print correspondente, organizado por teste.

### 2.2 Os 3 commits mais relevantes

| # | Commit | O que contém |
|---|---|---|
| 1 | [`b0b033d`](https://github.com/POO-EC-2026-2/grupo9/commit/b0b033d708f578b958bb867e89cc55ffa6f29afb) | Adição do `ServicosTest.java` (`backend/src/test/java/com/grupo9/adocao/service/`) com os 24 testes automatizados do backend |
| 2 | [`a664392`](https://github.com/POO-EC-2026-2/grupo9/commit/a664392540ec2e10e7a5dd77a9a0a56f6cd883bd) | Pasta `docs/qa` completa: plano de testes, casos de teste, matriz de rastreabilidade, evidências de execução dos testes automatizados e manuais, roteiro e resultados dos 28 testes manuais com os prints |
| 3 | [`230a0cf`](https://github.com/POO-EC-2026-2/grupo9/commit/230a0cf5236df121f675fcdc1b29182b272d219d) | Protótipo do `README.md` do projeto (contribuição além do cargo, ver seção 3) |

Os commits 1 e 2 foram enviados pela branch `Adição-dos-testes`, por meio de pull request, e o líder do grupo confirmou o merge na `main`. O print abaixo mostra a branch com o commit `a664392` (autor `MarianoGab8`, "Add files via upload"), a pasta `docs/qa` e a pasta de testes do backend, que contém o `ServicosTest.java`:

![Branch Adição-dos-testes com o commit a664392](img/branch-commit-a664392.png)

### 2.3 Documentos mais relevantes

1. [`qa/matriz-rastreabilidade.md`](../qa/matriz-rastreabilidade.md) – visão geral do estado da qualidade por requisito.
2. [`qa/execucao-testes-front.md`](../qa/execucao-testes-front.md) – 28 roteiros, resultados, defeitos e evidências.
3. [`qa/plano-de-testes.md`](../qa/plano-de-testes.md) – estratégia, ambiente e como executar o sistema.
4. [`qa/casos-de-teste.md`](../qa/casos-de-teste.md) e [`qa/evidencia-execucao.md`](../qa/evidencia-execucao.md).

### 2.4 Defeitos encontrados

| Teste | Defeito | Severidade |
|---|---|---|
| TF12 | Em "Editar cadastro", o adotante consegue **salvar sem e-mail**. Como o e-mail é o login, ele **perde o acesso à conta** (login falha em seguida) | Alta |
| TF15 | Ao tentar adotar um pet **já adotado** (com pedido recusado), o sistema exibe "Você já pediu para adotar... Seu pedido está em análise", mensagem incorreta | Média |

Os dois defeitos estão documentados com passos, resultado esperado, resultado obtido e prints na seção 5 de [`execucao-testes-front.md`](../qa/execucao-testes-front.md).

Sugestões que deixei para correção: exigir o e-mail ao salvar o cadastro de quem tem conta (validação no serviço e na tela) e diferenciar a mensagem de "pedido já existente" da de "pet indisponível".

### 2.5 O que não deu para cumprir

- **Testes automatizados da interface JavaFX:** ficaram apenas como testes manuais.
- **Testes automatizados para a atualização do cadastro do adotante (RF06) e para o logout (RF07):** esses requisitos estão cobertos somente por teste manual.
- **Correção dos defeitos TF12 e TF15:** fora do meu cargo; estão documentados na seção 5 de `execucao-testes-front.md` para o responsável pelo código.

### 2.6 Principais dificuldades

- **Leitura do resultado do Maven:** na primeira execução do `mvnw test` o terminal mostrou `Tests run: 0`. Descobri que esse bloco era do módulo `frontend`, que não possui testes, e que os testes do `backend` rodavam em outro bloco da saída. A segunda execução confirmou os 24 testes.
- **Estado persistente do banco:** o `adocao.db` guarda os dados entre execuções, e um pedido aprovado em teste anterior fez o pet Thor sumir da lista (TF03). Passei a apagar o `frontend/adocao.db` entre rodadas para repetir os testes de forma confiável.
- **Mudar de branch e sincronizar com a `main`:** a branch de testes ficou 30 commits atrás da `main` conforme o grupo avançava, exigindo atenção para não sobrescrever o trabalho dos colegas.

---

## 3. Contribuição além do atribuído

- **README.md do projeto:** escrevi o **protótipo (versão inicial) do `README.md` do repositório principal do grupo**. Ele reúne a descrição do sistema, o objetivo, as características acadêmicas do projeto (conceitos de POO aplicados) e a relação de participantes e cargos. Essa versão serviu de base para o [README atual](https://github.com/POO-EC-2026-2/grupo9/blob/main/README.md), a porta de entrada do projeto. Commit: [`230a0cf`](https://github.com/POO-EC-2026-2/grupo9/commit/230a0cf5236df121f675fcdc1b29182b272d219d).
- **Documentação para reproduzir o sistema:** registrei no plano de testes como compilar, rodar o app (`mvnw install -DskipTests` e `mvnw -f frontend/pom.xml javafx:run`), onde fica o banco, como reiniciá-lo e quais são os dados de demonstração (administrador e adotante). Isso ajuda qualquer colega a reproduzir os cenários.
- **Defeitos com passos de reprodução e prints:** deixei cada defeito pronto para o responsável (backend ou frontend) corrigir sem precisar redescobrir o problema.
- **Revisão de requisitos pelo código:** levantei os requisitos RF01 a RF16 a partir do comportamento real do sistema, o que serve de base também para a documentação do grupo.

---

## 4. Considerações gerais

### O que aprendi
- Escrever testes automatizados com **JUnit 5** (`@Test`, `@BeforeEach`, `@AfterEach`, `assertEquals`, `assertThrows`) e o valor de isolar cada teste com um banco em memória.
- Aplicar técnicas de teste: **partição de equivalência**, **valor limite**, **transição de estado** (pedido: pendente, em análise, aprovada ou recusada) e teste por **perfil de acesso**.
- Organizar um projeto **Maven multimódulo** e interpretar o *Reactor Summary* e os relatórios do Surefire.
- Manter **rastreabilidade** entre requisito, caso de teste, teste e resultado, e documentar tudo em Markdown.
- Usar **Git e GitHub** em equipe: branches, commits com mensagens claras e sincronização com a `main`.

### Trabalhos futuros pendentes
- Corrigir os defeitos TF12 e TF15 e repetir os testes (regressão).
- Criar testes automatizados para a atualização de adotante (RF06) e o logout (RF07).
- Avaliar testes automatizados da interface (por exemplo, TestFX).
- Integrar a execução dos testes ao GitHub (Actions) para rodar a cada alteração.

### Conclusões
O sistema está com as regras de negócio do backend sólidas (24 de 24 testes passando) e a interface cumpre 26 dos 28 cenários testados. Os dois defeitos encontrados são localizados e têm correção simples. A matriz de rastreabilidade mostra que todos os requisitos têm teste associado, o que permite repetir a verificação sempre que o código mudar.
