# Diagramas UML
 
Documentação visual do **Sistema de Adoção de Animais Domésticos** (Grupo 9). Os diagramas foram feitos em [PlantUML](https://plantuml.com/); o código-fonte de todos está em [`diagramas.puml`](diagramas.puml) e as imagens ficam em [`imagem/`](imagem/).
## 1. Casos de uso
 
Mostra o que cada tipo de usuário pode fazer no sistema. O adotante usa a área pública (catálogo, perfil do pet e pedidos de adoção), e a equipe (administrador, voluntário e veterinário) usa a área de gestão, de acordo com o perfil.

### Caso de uso - Adotante
![Diagrama de casos de uso](imagem/diagramaCasoDeUsoAdotante.png)
---
### Caso de uso - Administrador
![Diagrama de casos de uso](imagem/diagramasCasoDeUsoAdm.png)
---
### Caso de uso - Voluntário
![Diagrama de casos de uso](imagem/diagramaCasoDeUsoVoluntario.png)
---
### Caso de uso - Veterinário
![Diagrama de casos de uso](imagem/diagramaCasoDeUsoVeterinario.png)
---
**Permissões da equipe**
 
| Caso de uso | Administrador | Voluntário | Veterinário |
|---|:---:|:---:|:---:|
| Controlar solicitações de adoção | ✔ | ✔ | |
| Gerenciar adotantes | ✔ | ✔ | |
| Registrar cuidados de saúde | ✔ | | ✔ |
| Gerenciar pets | ✔ | | |
| Gerenciar usuários da equipe | ✔ | | |
 
---
## 2. Classes: modelo
 
As entidades guardadas no banco de dados (pacote `model`), com seus atributos, enumerações e relacionamentos (uma solicitação liga um pet a um adotante e, depois de analisada, a um usuário responsável).
 
![Diagrama de classes do domínio](imagem/diagramaDeClasseModelo.png)
 
---

## 3. Sequência: login
 
O mesmo formulário atende a equipe (por usuário) e o adotante (por e-mail). O sistema tenta primeiro como equipe e, se não encontrar, como adotante.
 
![Diagrama de sequência do login](imagem/diagramaSequenciaLogin.png)
 
---
## 4. Sequência: solicitar adoção
 
O adotante clica em **Adotar** no perfil do pet. O sistema recusa o pedido se o pet estiver indisponível ou se já existir um pedido em andamento do mesmo adotante.
 
![Diagrama de sequência de solicitar adoção](imagem/diagramaSequenciaAdocao.png)
 
---

## 5. Sequência: aprovar adoção
 
A equipe aprova um pedido. Numa única transação, a solicitação passa a **Aprovada**, o pet passa a **Adotado** e os outros pedidos abertos para o mesmo pet são recusados.
 
![Diagrama de sequência de aprovar adoção](imagem/diagramaSequenciaAprovarAdocao.png)
 
---
