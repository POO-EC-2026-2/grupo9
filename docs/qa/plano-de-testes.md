# Plano de Testes – Sistema de Adoção de Animais (Grupo 9)

**Responsável:** Mariano Gabriel de Aquino Santos (Engenheiro de QA/Testes)

## 1. Objetivo

Verificar se o Sistema de Adoção de Animais cumpre os requisitos do grupo, com foco nas regras de negócio da camada de serviço (módulo `backend`) e no comportamento das telas JavaFX (módulo `frontend`), registrando evidências e defeitos de forma rastreável.

## 2. O sistema testado

| Item | Descrição |
|---|---|
| Linguagem / build | Java 21, Maven (`mvnw`), projeto multimódulo (`pom.xml` pai) |
| `backend` | Entidades (`Pet`, `Adotante`, `Usuario`, `SolicitacaoAdocao`, `Cuidado`, `Pergunta`), banco SQLite com ORMLite, serviços (`CadastroPetService`, `AdotanteService`, `AdocaoService`, `CuidadoService`, `UsuarioService`, `AcessoService`, `PetServiceSqlite`, `DadosIniciais`) e `Sessao` (permissões) |
| `frontend` | Telas JavaFX: login, criar conta, área do adotante, área da equipe (Solicitações, Pets, Adotantes, Cuidados, Usuários) |
| Banco | Arquivo `adocao.db`, criado na pasta de onde o app é iniciado (ao rodar com `-f frontend/pom.xml`, fica em `frontend/adocao.db`). Nos testes automatizados usa-se SQLite **em memória** |
| Perfis | Adotante, Administrador, Voluntário, Veterinário |

## 3. Escopo

### Dentro do escopo
- Regras de negócio e persistência do `backend` (testes automatizados JUnit 5).
- Fluxos das telas do `frontend` (testes manuais, pois o módulo não possui testes automatizados).
- Controle de acesso por perfil (menus e permissões).

### Fora do escopo (nesta etapa)
- Testes de carga, desempenho e segurança avançada.
- Testes automatizados da interface JavaFX (ex.: TestFX).
- Compatibilidade entre sistemas operacionais.

## 4. Requisitos testados

| ID | Requisito | Ator |
|---|---|---|
| RF01 | Criar conta de adotante (nome, telefone, endereço, e-mail e senha com no mínimo 6 caracteres e confirmação) | Adotante |
| RF02 | Login único: e-mail (adotante) ou usuário (equipe) | Todos |
| RF03 | Escolher animal: Todos os pets, Cachorros, Gatos (somente disponíveis) e ver perfil do pet | Adotante |
| RF04 | Solicitar adoção de um pet | Adotante |
| RF05 | Minhas solicitações | Adotante |
| RF06 | Editar cadastro (dados pessoais e senha opcional) | Adotante |
| RF07 | Sair da conta (com confirmação) | Todos |
| RF08 | Enviar perguntas sobre o pet | Adotante |
| RF09 | Solicitações: filtrar, marcar Em análise, Aprovar, Recusar, com observação | Administrador / Voluntário |
| RF10 | Cadastrar pet (espécie, sexo, porte, idade, descrição, saúde/comportamento, fotos) | Administrador |
| RF11 | Editar e remover pet | Administrador |
| RF12 | Adotantes: cadastrar, buscar por nome, editar e remover (feito pela equipe) | Administrador / Voluntário |
| RF13 | Cuidados: registrar vacinas, medicamentos e atendimentos; próximos vencimentos | Administrador / Veterinário |
| RF14 | Usuários da equipe: cadastrar, ativar/desativar, alterar senha | Administrador |
| RF15 | Permissões e menus conforme o perfil | Sistema |
| RF16 | Dados iniciais de demonstração (5 pets, administrador e adotante demo) | Sistema |

## 5. Tipos e técnicas de teste

| Tipo | Técnica | Ferramenta |
|---|---|---|
| Teste unitário / de serviço | Caixa-preta e caixa-branca, casos positivos e negativos | JUnit 5 |
| Teste de integração | Serviços + banco SQLite em memória (`Banco.emMemoria()`) | JUnit 5 |
| Teste funcional manual | Roteiro por tela, com passos e resultado esperado | Execução manual + prints |
| Teste de regressão | Reexecução da suíte a cada mudança relevante | `mvnw test` |

Técnicas: partição de equivalência (dados válidos e inválidos), análise de valor limite (senha de 6 caracteres, datas), teste de transição de estado (PENDENTE → EM_ANALISE → APROVADA/RECUSADA) e teste baseado em perfis de acesso.

## 6. Ambiente e execução

- JDK 21; Maven Wrapper do projeto; JUnit 5 (`junit-jupiter` 5.11.3, escopo `test`, declarado em `backend/pom.xml`); `maven-surefire-plugin` 3.5.2 (declarado no `pom.xml` pai).
- Testes automatizados ficam em `backend/src/test/java/com/grupo9/adocao/service/ServicosTest.java` (24 testes).
- Rodar todos: `.\mvnw test` (o módulo `frontend` aparece com `Tests run: 0` por não ter testes).
- Rodar só o backend: `.\mvnw test -pl backend`.
- Rodar o sistema para os testes manuais (PowerShell, na raiz):
  ```
  .\mvnw install -DskipTests
  .\mvnw -f frontend/pom.xml javafx:run
  ```
- Para repetir os testes manuais do zero: fechar o app e apagar o arquivo `frontend/adocao.db` (os dados de exemplo são recriados).

**Dados de demonstração** (conferidos em `DadosIniciais.java`):

| Perfil | Acesso |
|---|---|
| Administrador | usuário `admin` / senha `admin123` |
| Adotante | `adotante@exemplo.com` / `adotante123` |
| Pets | Thor, Bidu, Pipoca (cachorros); Mel, Luna (gatos) |

## 7. Critérios de aceite

- 100% dos testes automatizados passando no `main`.
- Nenhum defeito de severidade **crítica** ou **alta** aberto.
- Todo requisito tem ao menos um caso de teste (ver `matriz-rastreabilidade.md`).
- Todos os roteiros manuais executados e registrados.

## 8. Classificação de defeitos

| Severidade | Descrição |
|---|---|
| Crítica | Impede o uso do sistema ou quebra segurança (ex.: adotante acessa função da equipe) |
| Alta | Regra de negócio incorreta (ex.: aprova adoção de pet já adotado) |
| Média | Comportamento incorreto com alternativa |
| Baixa | Texto, layout ou mensagem |

Cada defeito é aberto como issue no GitHub (modelo em `execucao-testes-front.md`).

## 9. Riscos

| Risco | Mitigação |
|---|---|
| Frontend sem testes automatizados | Roteiro manual detalhado (TF01 a TF28) |
| Dados do `adocao.db` interferirem nos testes manuais | Apagar o banco antes de cada rodada |
| Prazo curto (entrega em 05/12) | Priorizar login, adoção, permissões e cuidados |

## 10. Cronograma

| Data | Atividade |
|---|---|
| 04/12 | Plano, casos, matriz, execução da suíte, testes manuais, abertura de issues |
| 05/12 | Atualização da matriz com resultados reais, relatório individual, conferência do `.zip` |

## 11. Entregáveis

`docs/qa/` : `plano-de-testes.md`, `casos-de-teste.md`, `matriz-rastreabilidade.md`, `evidencia-execucao.md`, `execucao-testes-front.md`, `img/` (prints) e `backend/src/test/java/.../ServicosTest.java`.
