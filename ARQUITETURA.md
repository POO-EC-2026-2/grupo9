# Arquitetura (Arquiteto de Software)

As classes de arquitetura usam os mesmos tipos do frontend (`Pet`, `Adotante`, `SolicitacaoAdocao`,
`StatusPet`, `StatusAdocao`, ...), no pacote `com.grupo9.adocao`. Nada de banco ou de tela foi alterado.

## Pacotes novos
| Pacote | Classes | Papel |
|---|---|---|
| `contrato` | `Identificavel`, `Adotavel`, `Repositorio<T>` | Interfaces (contratos) |
| `model` | `Especie` | Enum polimórfico (`emitirSom()` por constante) |
| `fabrica` | `PetFactory` | Padrão Factory: cria `Pet` por espécie e valida sexo/porte |
| `triagem` | `CriterioTriagem`, `CriterioAbstrato`, 3 critérios, `Triagem` | Padrão Strategy + herança (Template Method) + composição |
| `persistencia` | `RepositorioOrmlite<T>` | Implementa `Repositorio` usando os DAOs do `Banco` |

## Mudanças em classes existentes (só `implements` e métodos novos)
- `Pet implements Identificavel, Adotavel`: ganha `estaDisponivel()`, `marcarComoAdotado()`, `marcarComoIndisponivel()`,
  `marcarComoDisponivel()`, `getTipoEspecie()` e `emitirSom()`.
- `Adotante`, `SolicitacaoAdocao`, `Usuario`, `Cuidado`, `Pergunta` implementam `Identificavel` (já tinham `getId()`).

## O que mudou em relação ao esqueleto antigo (arquiteturaint)
| Antes | Agora |
|---|---|
| `Animal`, `Cachorro`, `Gato` | `Pet` + `Especie` (o banco guarda a espécie como texto) |
| `Pessoa`, `Adotante` | `Adotante` do frontend |
| `Adocao`, `StatusAdocao` | `SolicitacaoAdocao`, `StatusAdocao` (PENDENTE, EM_ANALISE, APROVADA, RECUSADA, CANCELADA) |
| `RegistroSaude`, `TipoRegistro` | `Cuidado`, `TipoCuidado` |
| `StatusAnimal` | `StatusPet` (DISPONIVEL, ADOTADO, INDISPONIVEL) |
| `AdocaoService` do esqueleto | `AdocaoService` do frontend (já faz solicitar e aprovar) |
| `RepositorioEmMemoria`, `GeradorId` (Singleton) | removidos: o banco gera os ids |
| Critérios por idade e quintal | critérios com os dados que existem (pet disponível, vermifugado, e-mail do adotante) |

## Como usar a triagem (opcional, ainda não ligada às telas)
```java
List<String> alertas = Triagem.padrao().avaliar(pet, adotante);
```
Ela só devolve alertas para a equipe; não aprova nem recusa. Para um critério novo, estenda `CriterioAbstrato`
(ou implemente `CriterioTriagem`) e use `triagem.adicionar(...)`.

## Diagrama de classes
```mermaid
classDiagram
    class Identificavel { <<interface>> +getId() int }
    class Adotavel { <<interface>> +estaDisponivel() +marcarComoAdotado() +marcarComoIndisponivel() +marcarComoDisponivel() }
    class Repositorio~T~ { <<interface>> +salvar(T) +buscarPorId(int) +listarTodos() +remover(int) }
    class RepositorioOrmlite~T~
    class Especie { <<enumeration>> CACHORRO GATO OUTRA +emitirSom()* }
    class Pet { -especie -sexo -porte -status +getTipoEspecie() +emitirSom() }
    class Adotante
    class SolicitacaoAdocao { -status }
    class Cuidado
    class PetFactory { +criarCachorro() +criarGato() +criar() }
    class CriterioTriagem { <<interface>> +avaliar(Pet, Adotante) }
    class CriterioAbstrato { <<abstract>> #atende()* #alerta()* }
    class Triagem { +padrao() +avaliar(Pet, Adotante) }
    Identificavel <|.. Pet
    Adotavel <|.. Pet
    Identificavel <|.. Adotante
    Identificavel <|.. SolicitacaoAdocao
    Identificavel <|.. Cuidado
    Repositorio <|.. RepositorioOrmlite
    Pet ..> Especie
    PetFactory ..> Pet
    SolicitacaoAdocao --> Pet
    SolicitacaoAdocao --> Adotante
    Cuidado --> Pet
    CriterioTriagem <|.. CriterioAbstrato
    CriterioAbstrato <|-- CriterioPetDisponivel
    CriterioAbstrato <|-- CriterioPetVermifugado
    CriterioAbstrato <|-- CriterioContatoDoAdotante
    Triagem o-- CriterioTriagem
```
