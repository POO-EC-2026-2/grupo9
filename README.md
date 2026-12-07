# grupo9
Repositório do grupo 9

# Sistema de Adoção de Animais Domésticos

> Aplicação web desenvolvida para gerenciar o cadastro, triagem e processo de adoção de animais resgatados de situações de abandono e maus-tratos.

## Objetivo
Este sistema tem como objetivo cadastrar e apresentar animais que ficarão visíveis para potenciais adotantes. A plataforma centraliza o histórico de saúde e as características físicas dos animais resgatados, além disso mantém o controle do fluxo de adoção, garantindo que cada pet encontre um lar compatível com suas necessidades.

## Características do Projeto

Este projeto foi desenvolvido com o objetivo acadêmico de consolidar na prática os fundamentos da **Programação Orientada a Objetos (POO)** utilizando a linguagem **Java**.

Os principais conceitos e práticas explorados na arquitetura do sistema incluem:

* **Fundamentos e Modelagem:** Definição de classes, instâncias, inicialização de objetos, troca de mensagens e tipos abstratos de dados.
* **Pilares da POO:** Aplicação prática de Abstração, Encapsulamento, Herança e Polimorfismo.
* **Arquitetura e Relacionamentos:** Uso de interfaces (contratos) e composição para estruturar o domínio do sistema.
* **Boas Práticas e Projeto:** Noções de modelagem UML (Diagrama de Classes) e aplicação introdutória de Padrões de Projeto (*Design Patterns*).

## Funcionalidades

- [x] Login para adotantes e para a equipe, com perfis de acesso
- [x] Catálogo de pets com filtros (todos, cachorros, gatos), perfil detalhado e galeria de fotos
- [x] Cadastro, edição e remoção de **pets**
- [x] Cadastro, edição e remoção de **adotantes**
- [x] Solicitação de adoção pelo adotante e controle do andamento pela equipe (pendente, em análise, aprovada, recusada, cancelada)
- [x] Registro de **cuidados** com a saúde dos pets (vacinas, medicamentos, atendimentos)
- [x] Gerenciamento de **usuários** da equipe (cadastro, desativação e reativação)
- [x] Persistência em banco de dados SQLite
- [x] Testes automatizados dos serviços

## Tecnologias

- Java 21
- JavaFX 21.0.5 (interface gráfica, estilizada com CSS)
- SQLite com ORMLite (persistência)
- JUnit 5 (testes)
- Maven (Maven Wrapper incluído, não precisa instalar o Maven)

## Como rodar

Precisa só do JDK 21. O Maven é baixado automaticamente pelo wrapper na primeira execução.

```
cd projetoAdocaoAnimais
.\mvnw.cmd javafx:run     # Windows (PowerShell)
./mvnw javafx:run      # Linux/Mac
```

Também dá para abrir a pasta `projetoAdocaoAnimais` como projeto Maven no IntelliJ/VS Code e rodar a classe `com.grupo9.adocao.Launcher`.

Para rodar os testes: `./mvnw test` (usam um SQLite em memória, sem mexer no `adocao.db`).

## Login e perfis

O app abre na tela de login. Dá para entrar com **e-mail** (adotante) ou **usuário** (equipe).

| Quem | Como entra | O que vê no menu |
|---|---|---|
| Adotante | cria a conta em "Criar conta de adotante" | Todos os pets, Cachorros, Gatos, Minhas solicitações, Editar cadastro |
| Administrador | usuário `admin` / `admin123` | Solicitações, Pets, Adotantes, Cuidados, Usuários |
| Voluntário | cadastrado pelo administrador | Solicitações e Adotantes |
| Veterinário | cadastrado pelo administrador | Cuidados |

Adotante de demonstração: `adotante@exemplo.com` / `adotante123`.

## Telas

A janela tem um **menu lateral** azul à esquerda, um **rodapé** verde embaixo e o conteúdo no centro. As cores ficam em `src/main/resources/com/grupo9/adocao/estilo.css`.

**Área do adotante**

- **Tela inicial** (`TelaInicialAdotante`): pets em blocos, três por linha, com imagem, nome, espécie, sexo, porte e idade. Com mais pets, aparece a barra de rolagem. O menu filtra por **Todos os pets**, **Cachorros** e **Gatos**.
- **Perfil do pet** (`PerfilPet`): abre ao clicar num bloco. Mostra mais informações, a descrição, a galeria de fotos e os botões **Adotar** e **Voltar**.
- **Minhas solicitações**: acompanha o andamento dos pedidos de adoção.
- **Editar cadastro** (`TelaCadastroAdotante`): atualiza os dados pessoais.

**Área da equipe** (de acordo com o perfil)

- **Solicitações** (`TelaSolicitacoes`): consulta os pedidos, coloca em análise, aprova, recusa ou exclui. Ao aprovar, o pet passa a "Adotado" e os outros pedidos abertos para ele são recusados.
- **Pets** (`TelaGerenciarPets` e `TelaFormularioPet`): cadastrar, editar e remover pets, com fotos.
- **Adotantes** (`TelaAdotantes`): cadastrar, editar e remover adotantes.
- **Cuidados** (`TelaCuidados`): registrar vacinas, medicamentos e atendimentos de cada pet.
- **Usuários** (`TelaUsuarios`): cadastrar, desativar e reativar membros da equipe.

## Imagens

- **Fotos de exemplo:** ficam em `src/main/resources/imagens/` e são referenciadas pelo caminho, por exemplo `"/imagens/thor-1.jpg"`.
- **Fotos escolhidas no cadastro de pet:** são copiadas para a pasta `fotos/`, ao lado do `adocao.db`.

## Banco de dados (SQLite + ORMLite)

Os dados ficam no arquivo `adocao.db`, criado na pasta de onde o programa é iniciado (as tabelas são criadas sozinhas). Na primeira execução o banco recebe dados de exemplo (`DadosIniciais`): 5 pets, um adotante de demonstração e o usuário `admin`.

| Funcionalidade | Entidade | Serviço |
|---|---|---|
| Cadastro de pets | `Pet` | `CadastroPetService` |
| Cadastro de adotantes | `Adotante` | `AdotanteService` |
| Controle das adoções | `SolicitacaoAdocao` | `AdocaoService` |
| Registro de cuidados | `Cuidado` | `CuidadoService` |
| Gerenciamento de usuários | `Usuario` | `UsuarioService` |

## Diagramas

### Caso de uso (Adotante)
![Diagrama de casos de uso](docs/diagramas/imagem/diagramaCasoDeUsoAdotante.png)

### Classes (Modelo)
![Diagrama de classes](docs/diagramas/imagem/diagramaDeClasseModelo.png)

Os demais diagramas (arquitetura e sequência) estão em [docs/diagramas/diagramas.md](docs/diagramas/diagramas.md).

## Participantes e Cargos

**Líder:** FILIPE SOUZA DA CRUZ SANTOS  
**Frontend:** ANNA CAROLINA TEIXEIRA LIMONTA  
**Backend:** MIGUEL CAMARGO DE ANDRADE  
**Engenheiro de QA/Testes:**  MARIANO GABRIEL DE AQUINO SANTOS  
**Arquiteto de Software:** TIAGO SOUSA GUIMARAES  

## Status

Em desenvolvimento.
