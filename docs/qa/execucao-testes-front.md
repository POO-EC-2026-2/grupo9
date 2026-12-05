# Testes Manuais da Interface – Sistema de Adoção de Animais (Grupo 9)

**Responsável:** Mariano Gabriel de Aquino Santos (QA/Testes)

> **Instruções:** os passos e resultados esperados foram escritos a partir da leitura do código das telas (`frontend/src/main/java/com/grupo9/adocao/view/`). As colunas **Obtido** e **Status** estão em branco de propósito: preencha com o que realmente acontecer (Passou / Falhou / Bloqueado) e anexe prints em `docs/qa/img/`. Cada falha vira uma issue.

**Como iniciar o sistema (PowerShell, na raiz do projeto):**
```
.\mvnw install -DskipTests
.\mvnw -f frontend/pom.xml javafx:run
```
Para recomeçar do zero, feche o app e apague o arquivo `adocao.db`, que fica na pasta `frontend` (`grupo9-main\frontend\adocao.db`).

**Dados de demonstração:** administrador `admin` / `admin123` | adotante `adotante@exemplo.com` / `adotante123` | pets: Thor, Bidu, Pipoca (cachorros), Mel, Luna (gatos).

## 1. Área do adotante

| ID | Req. | Passos | Resultado esperado | Obtido | Status |
|---|---|---|---|---|---|
| TF01 | RF02 | Abrir o app; informar `adotante@exemplo.com` e `adotante123`; clicar **Entrar** | Abre a área do adotante com o menu: Escolher animal (Todos os pets, Cachorros, Gatos), Minha conta (Minhas solicitações, Editar cadastro) e Sair da conta; papel "Adotante" | Login com `adotante@exemplo.com` abriu a área do adotante ("Adotante de Demonstração / Adotante") com o menu esperado: Escolher animal (Todos os pets, Cachorros, Gatos), Minha conta (Minhas solicitações, Editar cadastro) e Sair da conta | Passou |
| TF02 | RF02 | Tentar entrar com: (a) campos vazios; (b) senha errada; (c) usuário inexistente | Mensagem "E-mail/usuário ou senha incorretos."; campo de senha é limpo; permanece no login | Nos três casos (campos vazios, senha errada, usuário inexistente `adotanteteste@exemplo.com`) apareceu "E-mail/usuário ou senha incorretos.", o campo de senha foi limpo e permaneceu no login | Passou |
| TF03 | RF03 | Clicar em **Todos os pets** | 5 pets em blocos, 3 por linha, com imagem, nome, espécie, sexo, porte e idade | 1ª execução, com o banco antigo: 4 pets (sem o Thor), porque o Thor já estava adotado por um pedido aprovado anteriormente (ver TF03-03). Após recriar o banco: 5 pets (Thor, Mel, Bidu, Luna, Pipoca), 3 por linha | Passou |
| TF04 | RF03 | Clicar em **Cachorros** | Título "Cachorros para adoção"; apenas Thor, Bidu e Pipoca | Título "Cachorros para adoção" com Thor, Bidu e Pipoca | Passou |
| TF05 | RF03 | Clicar em **Gatos** | Título "Gatos para adoção"; apenas Mel e Luna | Título "Gatos para adoção" com Mel e Luna | Passou |
| TF06 | RF03 | Clicar em um bloco de pet; observar o perfil; clicar **Voltar** | Perfil com fotos, dados, "Sobre", "Informações importantes" (castrado, vermifugado, convivência, vacinas) e botões Adotar/Voltar; Voltar retorna à lista de onde veio (ex.: Gatos) | Perfil da Luna com carrossel de fotos, espécie, sexo, porte, idade, "Sobre", botões Voltar e Adotar, "Informações importantes" (castrado, vermifugado, convivência), vacinas e "Bom saber"; **Voltar** retornou à lista "Gatos para adoção" | Passou |
| TF07 | RF01 | Em "Criar conta de adotante", preencher nome, telefone, endereço, e-mail novo, senha de 6+ caracteres e confirmação iguais; **Salvar** | Aviso "Conta criada!"; volta ao login; entrar com o novo e-mail e senha funciona | Aviso "Conta criada!" ("Tudo certo, Alan..."); de volta ao login, entrou com `alan@gmail.com` e a senha; abriu a área do adotante com nome "Alan / Adotante" e o menu esperado. Prints: `img/TF07-01-conta-criada.png`, `img/TF07-02-login-nova-conta.png`, `img/TF07-03-area-adotante.png` | Passou |
| TF08 | RF01 | Em "Criar conta", testar um por vez: (a) campos obrigatórios vazios; (b) e-mail sem "@"; (c) senha com 5 caracteres; (d) senha e confirmação diferentes; (e) e-mail `adotante@exemplo.com` (já existe) | (a) "O campo ... é obrigatório."; (b) "O e-mail informado não é válido."; (c) "A senha precisa ter pelo menos 6 caracteres."; (d) "As senhas não conferem."; (e) "Já existe um cadastro com este e-mail." | (a) todos os campos vazios: `O campo "e-mail" é obrigatório.`; (b) `barbaragmail.com`: "O e-mail informado não é válido."; (c) senha de 4 caracteres: "A senha precisa ter pelo menos 6 caracteres."; (d) senhas diferentes: "As senhas não conferem."; (e) `adotante@exemplo.com`: "Já existe um cadastro com este e-mail." Em todos nada foi salvo. Observação: com tudo vazio, a primeira mensagem é a do e-mail. Prints: `img/TF08a` a `img/TF08e` | Passou |
| TF09 | RF04 | Abrir um pet; clicar **Adotar**; clicar **Adotar** novamente no mesmo pet | 1ª vez: "Pedido enviado!"; 2ª vez: aviso "Você já pediu para adotar..." | 1ª vez: "Pedido enviado!" (pedido do Thor); 2ª vez: "Você já pediu para adotar o Thor..." | Passou |
| TF10 | RF05 | Abrir **Minhas solicitações** com e sem pedidos | Com pedidos: pets solicitados; sem pedidos: "Você ainda não pediu para adotar nenhum pet." | Com pedido: o card do Thor aparece em "Minhas solicitações"; sem pedidos (conta Alan): "Você ainda não pediu para adotar nenhum pet." | Passou |
| TF11 | RF06 | Em **Editar cadastro**, alterar telefone e endereço, senha em branco; **Salvar**; reabrir a tela | Aviso "Cadastro atualizado"; dados persistidos; senha antiga continua válida | Telefone alterado para `99 11111 1111` e endereço para `Rua Egito`; aviso "Cadastro atualizado"; ao reabrir a tela os novos dados estavam salvos | Passou |
| TF12 | RF06 | Com uma conta de teste (**não** a de demonstração), apagar o campo e-mail em Editar cadastro e salvar; sair e tentar entrar | O sistema impede salvar sem e-mail, já que o e-mail é o login do adotante. Se salvar, registrar se o adotante ainda consegue entrar | Com a conta Alan, o e-mail foi apagado e o sistema **permitiu salvar** ("Cadastro atualizado"). Em seguida o login com `alan@gmail.com` falhou ("E-mail/usuário ou senha incorretos."): o adotante **perdeu o acesso**. Defeito confirmado (severidade alta) | Falhou |
| TF13 | RF08 | No perfil de um pet: (a) **Enviar pergunta** com o campo vazio; (b) digitar uma pergunta e enviar | (a) Aviso "Escreva sua pergunta"; (b) "Pergunta enviada!" e a pergunta aparece listada abaixo | (a) Pergunta vazia: "Escreva sua pergunta"; (b) "Pergunta enviada!" e a pergunta aparece em "Suas perguntas" | Passou |
| TF14 | RF07 | Clicar em **Sair da conta**; escolher **Ficar**; clicar novamente e escolher **Sair** | Aparece confirmação "Já vai?"; **Ficar** mantém a sessão; **Sair** volta ao login e o menu lateral desaparece | "Já vai?": **Ficar** manteve a sessão; **Sair** voltou à tela de login e o menu lateral desapareceu | Passou |
| TF15 | RF04 | Com um pet já aprovado para o adotante (após TF18), abrir **Minhas solicitações** → perfil do pet → **Adotar** | Mensagem informando que o pet não está mais disponível para adoção | Com a conta demo, abriu o perfil da Mel (já adotada, pedido da demo recusado) e clicou em Adotar: apareceu "Você já pediu para adotar o Mel... Seu pedido está em análise", mensagem **incorreta** (o pet não está mais disponível e o pedido foi recusado) | Falhou |

## 2. Área da equipe

| ID | Req. | Passos | Resultado esperado | Obtido | Status |
|---|---|---|---|---|---|
| TF16 | RF02, RF15 | Entrar com `admin` / `admin123` | Menu: Adoções (Solicitações), Cadastros (Pets, Adotantes), Saúde (Cuidados), Administração (Usuários), Sair da conta; papel "Administrador" | Login `admin` abriu a área da equipe ("Administrador") com o menu: Adoções (Solicitações), Cadastros (Pets, Adotantes), Saúde (Cuidados), Administração (Usuários) e Sair da conta | Passou |
| TF17 | RF09 | Em **Solicitações**: sem selecionar nada, observar os botões; filtrar por cada situação; selecionar um pedido pendente e clicar **Em análise** | Botões desabilitados sem seleção; filtro funciona; situação muda para "Em análise" e a coluna "Atualizado por" mostra o administrador | Tela "Solicitações de adoção" com a lista e o filtro "Todas as solicitações"; botões desabilitados sem seleção; ao selecionar um pedido pendente os botões habilitaram; **Em análise** mudou a situação e "Atualizado por" mostrou o administrador. O filtro por cada situação não foi registrado em print | Passou |
| TF18 | RF09 | Com 2 pedidos de adotantes diferentes para o mesmo pet: selecionar um, escrever observação e clicar **Aprovar adoção**; confirmar | Pedido "Aprovada"; pet "Adotado" (some das listas do adotante); o outro pedido vira "Recusada" com observação "Pet adotado por outro candidato."; botões desabilitados em pedidos encerrados | Confirmação "Aprovar a adoção de Mel?" (com observação "Já possui 3 gatos"); pedido do Alan ficou **Aprovada**, o pedido da conta demo para a Mel ficou **Recusada** ("Pet adotado por outro candidato."), os botões ficaram desabilitados e a Mel sumiu da lista do adotante | Passou |
| TF19 | RF09 | Selecionar outro pedido pendente e clicar **Recusar** | Situação "Recusada"; o pet continua disponível para os adotantes | Pedido do Alan para o Bidu ficou **Recusada** (Atualizado por Administrador); o Bidu continuou disponível na lista do adotante | Passou |
| TF20 | RF10 | Em **Pets** → **Novo pet**: preencher nome, espécie, sexo, porte, idade, descrição, marcar opções de saúde e adicionar 2 fotos; **Salvar** | Aviso "Pet cadastrado!"; pet na lista; aparece em Todos os pets e no filtro da espécie (área do adotante); fotos copiadas para a pasta `fotos/`; a 1ª foto é a principal | Novo pet com 2 fotos: "Pet cadastrado! (...) foi salvo com sucesso." O pet aparece na lista de Pets. A exibição na área do adotante e a pasta `fotos/` não foram registradas em print | Passou |
| TF21 | RF10 | Em **Novo pet**, tentar salvar: (a) nome vazio; (b) sem espécie, sexo ou porte | Mensagem "O campo ... é obrigatório." e nada é salvo | Mensagens de campo obrigatório para nome, espécie, sexo e porte: `O campo "nome" é obrigatório.` (e igual para os demais); nada foi salvo | Passou |
| TF22 | RF11 | Dar dois cliques em um pet; alterar nome e situação para **Indisponível**; usar **Tornar principal** em outra foto; **Salvar** | "Pet atualizado!"; alterações refletidas; pet indisponível não aparece mais para o adotante | "Pet atualizado!"; nome alterado, ordem das fotos trocada (Tornar principal) e situação alterada para **Indisponível**, refletida na lista de pets | Passou |
| TF23 | RF11 | **Remover** (a) um pet sem solicitações; (b) um pet com solicitação | (a) Confirmação e remoção; (b) "Este pet tem solicitações de adoção e não pode ser removido..." | Thor (com solicitações): "Não foi possível remover... Marque-o como indisponível."; Pipoca (sem solicitações): confirmação e remoção da lista | Passou |
| TF24 | RF12 | Em **Adotantes**: buscar por nome; **Novo adotante** sem e-mail; editar; remover um adotante com solicitação | Busca filtra a lista; novo adotante aparece com "Tem conta? Não"; edição salva; remoção bloqueada com mensagem | Busca por "alan" filtrou a lista; novo adotante salvo com "Tem conta? Não"; edição salva (e-mail adicionado); remover o Mariano (com solicitação): "Não foi possível remover... tem solicitações de adoção" | Passou |
| TF25 | RF13 | Em **Cuidados**: escolher um pet; registrar vacina com descrição; tentar registrar com "Próxima data" anterior à data; registrar com próxima data em até 30 dias; remover um registro | Registro listado; data inválida é rejeitada; retorno aparece em "Retornos e reforços nos próximos 30 dias"; remoção pede confirmação; a vacina aparece em "Vacinas tomadas" no perfil do pet (adotante) | Combo de pets; vacina registrada e listada; próxima data anterior à data: "A próxima data não pode ser anterior à data do registro."; retorno em até 30 dias listado em "Retornos e reforços"; remoção com confirmação. A vacina nova no perfil do pet (adotante) não foi registrada em print | Passou |
| TF26 | RF14 | Em **Usuários**: cadastrar voluntário válido; repetir o mesmo login; senha com 5 caracteres; desativar o usuário criado; tentar desativar o próprio; alterar senha de um usuário | Cadastro ok; login repetido e senha curta rejeitados; usuário desativado não consegue entrar; desativar a si mesmo é bloqueado; nova senha passa a valer | Usuário cadastrado ("Já pode entrar no sistema"); login repetido: `Já existe um usuário com o login "marcos".`; senha curta: "A senha precisa ter pelo menos 6 caracteres."; usuário desativado fica "Inativo"; desativar a si mesmo: "Você não pode desativar o seu próprio usuário."; "Senha alterada". Falta print de um usuário desativado tentando entrar | Passou |
| TF27 | RF15 | Entrar como (a) voluntário, (b) veterinário, (c) adotante | (a) só Solicitações e Adotantes; (b) só Cuidados; (c) nenhum menu da equipe | Voluntário (Marcos): só Solicitações e Adotantes; veterinário (Envy): só Cuidados; adotante (Alan): nenhum menu da equipe | Passou |
| TF28 | RF16 | Criar dados (pet, adotante), fechar o app e reabrir; depois fechar, apagar `adocao.db` e reabrir | Dados persistem entre execuções; sem o arquivo, os dados de exemplo (5 pets, admin e adotante demo) são recriados | Pets e adotantes continuaram iguais após fechar e reabrir. O arquivo `adocao.db` estava em `grupo9-main\frontend`; após apagar, o sistema recriou os 5 pets disponíveis e só o adotante de demonstração | Passou |

## 3. Resumo da execução

| Total | Passou | Falhou | Bloqueado | Em reteste | Não executado |
|---|---|---|---|---|---|
| 28 | 26 | 2 (TF12, TF15) | 0 | 0 | 0 |

## 4. Modelo de issue de defeito

```markdown
**Título:** [BUG][Tela] Descrição curta

**Teste relacionado:** TFxx / CTxx
**Severidade:** Crítica | Alta | Média | Baixa

**Passos para reproduzir:**
1. ...
2. ...

**Resultado esperado:** ...
**Resultado obtido:** ...

**Evidência:** (print anexado)
**Ambiente:** commit `xxxxxxx`, sistema operacional
```

## 5. Defeitos registrados

| Issue | Teste | Título | Severidade | Status |
|---|---|---|---|---|
| _(abrir e anotar o nº)_ | TF12 | [BUG][Editar cadastro] Adotante consegue salvar sem e-mail e perde o acesso | Alta | Aberto |
| _(abrir e anotar o nº)_ | TF15 | [BUG][Perfil do pet] Mensagem "Seu pedido está em análise" ao tentar adotar pet já adotado / pedido recusado | Média | Aberto |

## 6. Evidências (prints)

### TF01 – Login de adotante

![TF01-01-login-adotante-demo](img/TF01-01-login-adotante-demo.png)

![TF01-02-area-adotante](img/TF01-02-area-adotante.png)

### TF02 – Login inválido

![TF02-01-campos-vazios](img/TF02-01-campos-vazios.png)

![TF02-02-senha-errada](img/TF02-02-senha-errada.png)

![TF02-03-usuario-inexistente](img/TF02-03-usuario-inexistente.png)

### TF03 – Todos os pets

![TF03-01-todos-os-pets](img/TF03-01-todos-os-pets.png)

### TF04 – Cachorros

![TF04-01-cachorros](img/TF04-01-cachorros.png)

### TF05 – Gatos

![TF05-01-gatos](img/TF05-01-gatos.png)

### TF06 – Perfil do pet

![TF06-01-perfil-luna](img/TF06-01-perfil-luna.png)

![TF06-02-perfil-luna-informacoes](img/TF06-02-perfil-luna-informacoes.png)

![TF06-03-voltar-para-gatos](img/TF06-03-voltar-para-gatos.png)

### TF07 – Criar conta válida

![TF07-01-conta-criada](img/TF07-01-conta-criada.png)

![TF07-02-login-nova-conta](img/TF07-02-login-nova-conta.png)

![TF07-03-area-adotante](img/TF07-03-area-adotante.png)

### TF08 – Criar conta inválida

![TF08a-campos-vazios](img/TF08a-campos-vazios.png)

![TF08b-email-invalido](img/TF08b-email-invalido.png)

![TF08c-senha-curta](img/TF08c-senha-curta.png)

![TF08d-senhas-diferentes](img/TF08d-senhas-diferentes.png)

![TF08e-email-repetido](img/TF08e-email-repetido.png)

### TF09 – Solicitar adoção

![TF09-01-pedido-enviado](img/TF09-01-pedido-enviado.png)

![TF09-02-pedido-duplicado](img/TF09-02-pedido-duplicado.png)

### TF10 – Minhas solicitações

![TF10-01-com-pedidos](img/TF10-01-com-pedidos.png)

![TF10-02-sem-pedidos](img/TF10-02-sem-pedidos.png)

### TF11 – Editar cadastro

![TF11-01-editar-cadastro](img/TF11-01-editar-cadastro.png)

![TF11-02-cadastro-atualizado](img/TF11-02-cadastro-atualizado.png)

![TF11-03-dados-persistidos](img/TF11-03-dados-persistidos.png)

### TF12 – Editar cadastro sem e-mail (falhou)

![TF12-01-salvou-sem-email](img/TF12-01-salvou-sem-email.png)

![TF12-02-login-falha](img/TF12-02-login-falha.png)

### TF13 – Perguntas

![TF13-01-pergunta-vazia](img/TF13-01-pergunta-vazia.png)

![TF13-02-pergunta-enviada](img/TF13-02-pergunta-enviada.png)

### TF14 – Sair da conta

![TF14-01-confirmacao-sair](img/TF14-01-confirmacao-sair.png)

![TF14-02-ficar-na-conta](img/TF14-02-ficar-na-conta.png)

![TF14-03-confirmacao-sair-de-novo](img/TF14-03-confirmacao-sair-de-novo.png)

![TF14-04-login-apos-sair](img/TF14-04-login-apos-sair.png)

### TF15 – Adotar pet indisponível (falhou)

![TF15-01-mensagem-pet-indisponivel](img/TF15-01-mensagem-pet-indisponivel.png)

### TF16 – Login do administrador

![TF16-01-login-admin](img/TF16-01-login-admin.png)

![TF16-02-area-equipe](img/TF16-02-area-equipe.png)

### TF17 – Solicitações

![TF17-01-sem-selecao](img/TF17-01-sem-selecao.png)

![TF17-02-pedido-selecionado](img/TF17-02-pedido-selecionado.png)

![TF17-03-em-analise](img/TF17-03-em-analise.png)

### TF18 – Aprovar adoção

![TF18-01-confirmar-aprovacao](img/TF18-01-confirmar-aprovacao.png)

![TF18-02-aprovada-e-outro-recusado](img/TF18-02-aprovada-e-outro-recusado.png)

### TF19 – Recusar pedido

![TF19-01-pedido-recusado](img/TF19-01-pedido-recusado.png)

![TF19-02-pet-continua-disponivel](img/TF19-02-pet-continua-disponivel.png)

### TF20 – Novo pet

![TF20-01-pet-cadastrado](img/TF20-01-pet-cadastrado.png)

### TF21 – Novo pet inválido

![TF21-01-nome-obrigatorio](img/TF21-01-nome-obrigatorio.png)

![TF21-02-especie-obrigatoria](img/TF21-02-especie-obrigatoria.png)

![TF21-03-sexo-obrigatorio](img/TF21-03-sexo-obrigatorio.png)

![TF21-04-porte-obrigatorio](img/TF21-04-porte-obrigatorio.png)

### TF22 – Editar pet

![TF22-01-pet-atualizado](img/TF22-01-pet-atualizado.png)

![TF22-02-lista-de-pets](img/TF22-02-lista-de-pets.png)

### TF23 – Remover pet

![TF23-01-confirmar-remover-thor](img/TF23-01-confirmar-remover-thor.png)

![TF23-02-remocao-bloqueada](img/TF23-02-remocao-bloqueada.png)

![TF23-03-confirmar-remover-pipoca](img/TF23-03-confirmar-remover-pipoca.png)

![TF23-04-pipoca-removida](img/TF23-04-pipoca-removida.png)

### TF24 – Adotantes

![TF24-01-busca-alan](img/TF24-01-busca-alan.png)

![TF24-02-novo-adotante-salvo](img/TF24-02-novo-adotante-salvo.png)

![TF24-03-lista-de-adotantes](img/TF24-03-lista-de-adotantes.png)

![TF24-04-adotante-editado](img/TF24-04-adotante-editado.png)

![TF24-05-confirmar-remover-mariano](img/TF24-05-confirmar-remover-mariano.png)

![TF24-06-remocao-bloqueada](img/TF24-06-remocao-bloqueada.png)

### TF25 – Cuidados

![TF25-01-escolher-pet](img/TF25-01-escolher-pet.png)

![TF25-02-novo-registro](img/TF25-02-novo-registro.png)

![TF25-03-registro-listado](img/TF25-03-registro-listado.png)

![TF25-04-data-invalida](img/TF25-04-data-invalida.png)

![TF25-05-retornos-30-dias](img/TF25-05-retornos-30-dias.png)

![TF25-06-confirmar-remocao](img/TF25-06-confirmar-remocao.png)

![TF25-07-registro-removido](img/TF25-07-registro-removido.png)

### TF26 – Usuários

![TF26-01-usuario-cadastrado](img/TF26-01-usuario-cadastrado.png)

![TF26-02-login-repetido](img/TF26-02-login-repetido.png)

![TF26-03-senha-curta](img/TF26-03-senha-curta.png)

![TF26-04-usuario-inativo](img/TF26-04-usuario-inativo.png)

![TF26-05-desativar-proprio-bloqueado](img/TF26-05-desativar-proprio-bloqueado.png)

![TF26-06-senha-alterada](img/TF26-06-senha-alterada.png)

### TF27 – Permissões por perfil

![TF27-01-voluntario](img/TF27-01-voluntario.png)

![TF27-02-veterinario](img/TF27-02-veterinario.png)

![TF27-03-adotante](img/TF27-03-adotante.png)

### TF28 – Persistência e dados iniciais

![TF28-01-pets-antes-de-fechar](img/TF28-01-pets-antes-de-fechar.png)

![TF28-02-adotantes-antes-de-fechar](img/TF28-02-adotantes-antes-de-fechar.png)

![TF28-03-fechando-o-app](img/TF28-03-fechando-o-app.png)

![TF28-04-pets-apos-reabrir](img/TF28-04-pets-apos-reabrir.png)

![TF28-05-adotantes-apos-reabrir](img/TF28-05-adotantes-apos-reabrir.png)

![TF28-06-localizando-e-apagando-adocao-db](img/TF28-06-localizando-e-apagando-adocao-db.png)

![TF28-07-pets-banco-recriado](img/TF28-07-pets-banco-recriado.png)

![TF28-08-adotantes-banco-recriado](img/TF28-08-adotantes-banco-recriado.png)
