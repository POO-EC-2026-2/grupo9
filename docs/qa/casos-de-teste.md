# Casos de Teste – Sistema de Adoção de Animais (Grupo 9)

**Responsável:** Mariano Gabriel de Aquino Santos (QA/Testes)
Requisitos RF01 a RF16: ver `plano-de-testes.md`.

**Convenção:** os casos **CT01 a CT24** correspondem, na mesma ordem, aos 24 métodos de `ServicosTest` (JUnit). Os casos manuais da interface (**TF01 a TF28**) estão em `execucao-testes-front.md`.

## 1. Casos automatizados (JUnit – `ServicosTest`)

### Pets (RF03, RF10, RF11)

| ID | Req. | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|---|
| CT01 | RF10 | Cadastrar e buscar pet com fotos | Pet "Thor", Cachorro, Macho, Médio, 2 fotos | ID > 0; status DISPONIVEL; fotos preservadas; imagem principal = 1ª foto | `cadastraEBuscaPetComFotos` |
| CT02 | RF10 | Cadastrar pet sem nome | `new Pet()` | `IllegalArgumentException` | `rejeitaPetSemNome` |
| CT03 | RF03 | Filtrar por status e espécie (sem diferenciar maiúsculas) | Thor ADOTADO, Mel disponível | DISPONIVEL = 1; "gato" = 1; ADOTADO + Gato = vazio | `filtraPorStatusEEspecie` |
| CT04 | RF11 | Atualizar e remover pet | Nome "Thor II"; remover | Nome atualizado; busca após remoção vazia | `atualizaERemovePet` |
| CT05 | RF11 | Remover pet que já tem solicitação | Pet com pedido de adoção | `IllegalStateException` | `naoRemovePetComSolicitacao` |

### Adotantes e contas (RF01, RF02, RF12)

| ID | Req. | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|---|
| CT06 | RF12 | Cadastrar e buscar por nome parcial | "Maria Silva", "João Souza"; busca "silva" | Lista = 2; busca = 1 | `cadastraAdotanteEBuscaPorNome` |
| CT07 | RF01, RF12 | Validar dados obrigatórios e e-mail | Nome vazio; telefone vazio; e-mail "sem-arroba" | `IllegalArgumentException` nos 3 casos | `validaDadosDoAdotante` |
| CT20 | RF01, RF02 | Criar conta e entrar (e-mail normalizado) | `"  Maria@Exemplo.COM "` + "segredo1" | E-mail salvo em minúsculas e sem espaços; `temConta` verdadeiro; login ok em qualquer caixa; senha errada negada | `adotanteCriaContaEEntraComEmailESenha` |
| CT21 | RF01 | Conta exige e-mail, senha válida e e-mail único | Sem e-mail; senha "123"; e-mail repetido | `IllegalArgumentException` nos 3 casos | `contaExigeEmailSenhaValidaEEmailUnico` |
| CT22 | RF02, RF12 | Adotante cadastrado pela equipe não tem login | "carlos" / "qualquer" | Autenticação vazia; `temConta` falso | `adotanteCadastradoPelaEquipeNaoTemLogin` |

### Adoções (RF04, RF05, RF09)

| ID | Req. | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|---|
| CT08 | RF04, RF05, RF09 | Solicitar e impedir pedido duplicado | Mesmo adotante pede o mesmo pet 2 vezes | 1º: PENDENTE; 2º: `IllegalStateException`; 1 pendente; 1 por adotante | `solicitaAdocaoEImpedePedidoDuplicado` |
| CT09 | RF09 | Aprovar pedido | 2 pedidos para o mesmo pet; aprovar o 1º | 1º APROVADA; 2º RECUSADA (com responsável); pet ADOTADO | `aprovarMarcaPetComoAdotadoERecusaOsOutrosPedidos` |
| CT10 | RF09, RF04 | Pedido encerrado não muda mais; pet adotado não recebe pedido | PENDENTE → EM_ANALISE → APROVADA; depois RECUSADA; novo pedido | Ambos lançam `IllegalStateException` | `solicitacaoEncerradaNaoMudaMaisENaoAceitaPetIndisponivel` |
| CT11 | RF09, RF15 | Atualizar exige responsável ativo | Responsável nulo; responsável desativado | `IllegalArgumentException`; `IllegalStateException` | `exigeResponsavelAtivoParaAtualizar` |

### Cuidados (RF13)

| ID | Req. | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|---|
| CT12 | RF13 | Registrar e listar por pet e por tipo | 2 vacinas + 1 medicamento | Total = 3; vacinas = 2; nomes de vacinas = 2 | `registraCuidadosEListaPorTipo` |
| CT13 | RF13 | Próximos vencimentos (30 dias) | Vacina em 5 dias; atendimento em 60 dias | Só "V10 reforço" | `encontraProximosVencimentos` |
| CT14 | RF13 | Próxima data anterior ao registro | Próxima data = registro − 1 s | `IllegalArgumentException` | `rejeitaProximaDataAnteriorAoRegistro` |

### Usuários da equipe e acesso (RF02, RF14, RF15)

| ID | Req. | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|---|
| CT15 | RF02, RF14 | Login, senha errada, inativo, reativado | "ANA"/"senha123"; "ana"/"errada"; desativar; reativar | Ok; negado; negado; ok | `autenticaComSenhaCorretaEBloqueiaInativos` |
| CT16 | RF14 | Login repetido e senha curta | Login "ana" repetido; senha "123" | `IllegalArgumentException` nos 2 casos | `impedeLoginRepetidoESenhaCurta` |
| CT17 | RF14 | Alterar senha sem guardar texto puro | "novaSenha1" | Senha antiga negada; nova aceita; hash ≠ texto puro | `alteraSenhaSemGuardarTextoPuro` |
| CT23 | RF02 | Login único entra como equipe ou adotante | Ana; Maria; senha errada; vazio | Papéis corretos; negados quando inválidos | `acessoServiceEntraComoEquipeOuComoAdotante` |
| CT24 | RF15 | Permissões por perfil | ADMINISTRADOR, VOLUNTARIO, VETERINARIO, adotante | Cada perfil só acessa o permitido | `permissoesDependemDoPerfil` |

### Integração e dados iniciais (RF03, RF04, RF05, RF08, RF16)

| ID | Req. | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|---|
| CT18 | RF03, RF04, RF05, RF08 | Serviço das telas usa o banco | Listar disponíveis; solicitar 2x; enviar pergunta | Lista com vacinas; 1ª true, 2ª false; 1 solicitação; pergunta listada | `servicoDasTelasUsaOBanco` |
| CT19 | RF16 | Dados iniciais criados uma só vez | `semearSeVazio` 2x | Mesmo adotante; 5 pets; admin e demo autenticam | `dadosIniciaisSaoCriadosUmaVezSo` |

## 2. Casos manuais (interface)

TF01 a TF28 em `execucao-testes-front.md`.

## 3. Resumo

| Tipo | Quantidade |
|---|---|
| Automatizados (JUnit) | 24 (CT01 a CT24) |
| Manuais | 28 (TF01 a TF28) |
