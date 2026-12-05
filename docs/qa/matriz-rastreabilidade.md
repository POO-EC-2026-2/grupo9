# Matriz de Rastreabilidade – Requisito × Caso de Teste × Teste

**Responsável:** Mariano Gabriel de Aquino Santos (QA/Testes)

> **Resultado da execução 2 (04/12/2026 18:23):** `Tests run: 24, Failures: 0, Errors: 0, Skipped: 0` em `com.grupo9.adocao.service.ServicosTest` (ver `evidencia-execucao.md`). Todos os testes automatizados estão **Passou**.
> **Testes manuais (04 e 05/12/2026):** 28 executados em `execucao-testes-front.md`: **26 passaram e 2 falharam** (TF12 e TF15).

## 1. Testes automatizados (JUnit)

| Requisito | Caso | Teste (`ServicosTest.método`) | Status |
|---|---|---|---|
| RF10 Cadastrar pet | CT01 | `cadastraEBuscaPetComFotos` | Passou |
| RF10 | CT02 | `rejeitaPetSemNome` | Passou |
| RF03 Escolher animal | CT03 | `filtraPorStatusEEspecie` | Passou |
| RF11 Editar/remover pet | CT04 | `atualizaERemovePet` | Passou |
| RF11 | CT05 | `naoRemovePetComSolicitacao` | Passou |
| RF12 Adotantes (equipe) | CT06 | `cadastraAdotanteEBuscaPorNome` | Passou |
| RF01, RF12 | CT07 | `validaDadosDoAdotante` | Passou |
| RF04, RF05, RF09 | CT08 | `solicitaAdocaoEImpedePedidoDuplicado` | Passou |
| RF09 Solicitações (equipe) | CT09 | `aprovarMarcaPetComoAdotadoERecusaOsOutrosPedidos` | Passou |
| RF09, RF04 | CT10 | `solicitacaoEncerradaNaoMudaMaisENaoAceitaPetIndisponivel` | Passou |
| RF09, RF15 | CT11 | `exigeResponsavelAtivoParaAtualizar` | Passou |
| RF13 Cuidados | CT12 | `registraCuidadosEListaPorTipo` | Passou |
| RF13 | CT13 | `encontraProximosVencimentos` | Passou |
| RF13 | CT14 | `rejeitaProximaDataAnteriorAoRegistro` | Passou |
| RF02, RF14 Usuários da equipe | CT15 | `autenticaComSenhaCorretaEBloqueiaInativos` | Passou |
| RF14 | CT16 | `impedeLoginRepetidoESenhaCurta` | Passou |
| RF14 | CT17 | `alteraSenhaSemGuardarTextoPuro` | Passou |
| RF03, RF04, RF05, RF08 | CT18 | `servicoDasTelasUsaOBanco` | Passou |
| RF16 Dados iniciais | CT19 | `dadosIniciaisSaoCriadosUmaVezSo` | Passou |
| RF01, RF02 Conta e login do adotante | CT20 | `adotanteCriaContaEEntraComEmailESenha` | Passou |
| RF01 | CT21 | `contaExigeEmailSenhaValidaEEmailUnico` | Passou |
| RF02, RF12 | CT22 | `adotanteCadastradoPelaEquipeNaoTemLogin` | Passou |
| RF02 Login único | CT23 | `acessoServiceEntraComoEquipeOuComoAdotante` | Passou |
| RF15 Permissões | CT24 | `permissoesDependemDoPerfil` | Passou |

## 2. Testes manuais da interface

| Requisito | Testes manuais (`execucao-testes-front.md`) | Status |
|---|---|---|
| RF01 Criar conta | TF07, TF08 | Passou |
| RF02 Login | TF01, TF02, TF16 | Passou |
| RF03 Escolher animal | TF03, TF04, TF05, TF06 | Passou |
| RF04 Solicitar adoção | TF09, TF15 | **Falhou** (TF15) |
| RF05 Minhas solicitações | TF10 | Passou |
| RF06 Editar cadastro | TF11, TF12 | **Falhou** (TF12) |
| RF07 Sair da conta | TF14 | Passou |
| RF08 Perguntas | TF13 | Passou |
| RF09 Solicitações (equipe) | TF17, TF18, TF19 | Passou |
| RF10 Cadastrar pet | TF20, TF21 | Passou |
| RF11 Editar/remover pet | TF22, TF23 | Passou |
| RF12 Adotantes (equipe) | TF24 | Passou |
| RF13 Cuidados | TF25 | Passou |
| RF14 Usuários | TF26 | Passou |
| RF15 Permissões | TF16, TF27 | Passou |
| RF16 Dados iniciais | TF28 | Passou |

## 3. Cobertura por requisito

| Requisito | Automatizado | Manual | Situação |
|---|---|---|---|
| RF01 | CT07, CT20, CT21 | TF07, TF08 | Coberto |
| RF02 | CT15, CT20, CT22, CT23 | TF01, TF02, TF16 | Coberto |
| RF03 | CT03, CT18 | TF03 a TF06 | Coberto |
| RF04 | CT08, CT10, CT18 | TF09, TF15 | Coberto |
| RF05 | CT08, CT18 | TF10 | Coberto |
| RF06 | – | TF11, TF12 | Coberto (manual) |
| RF07 | – | TF14 | Coberto (manual) |
| RF08 | CT18 | TF13 | Coberto |
| RF09 | CT08 a CT11 | TF17 a TF19 | Coberto |
| RF10 | CT01, CT02 | TF20, TF21 | Coberto |
| RF11 | CT04, CT05 | TF22, TF23 | Coberto |
| RF12 | CT06, CT07, CT22 | TF24 | Coberto |
| RF13 | CT12 a CT14 | TF25 | Coberto |
| RF14 | CT15 a CT17 | TF26 | Coberto |
| RF15 | CT11, CT24 | TF16, TF27 | Coberto |
| RF16 | CT19 | TF28 | Coberto |

## 4. Totais

- Automatizados executados: **24** (24 passaram, 0 falharam).
- Manuais executados: **28** (TF01 a TF28): **26 passaram, 2 falharam** (TF12 e TF15, defeitos a registrar como issues).
- Requisitos cobertos: **16 de 16** (RF01 a RF16).
