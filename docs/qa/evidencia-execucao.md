# Evidência de Execução dos Testes Automatizados

**Responsável:** Mariano Gabriel de Aquino Santos (QA/Testes)

**Onde estão os testes:** `backend/src/test/java/com/grupo9/adocao/service/ServicosTest.java` (24 testes JUnit 5).
**Configuração conferida no repositório:** `backend/pom.xml` declara `org.junit.jupiter:junit-jupiter` 5.11.3 (escopo `test`) e o `pom.xml` pai define `maven-surefire-plugin` 3.5.2. O módulo `frontend` não possui pasta `src/test`.

## 1. Execução 1 – 04/12/2026 17:59 (UTC-3)

**Comando:** `.\mvnw test` (raiz do projeto `grupo9-main`)

**Resultado observado no print (trecho final do terminal):**

```
Tests run: 0, Failures: 0, Errors: 0, Skipped: 0

Reactor Summary for Sistema de Adocao 0.1.0:
Sistema de Adocao ............. SUCCESS [  0.005 s]
Sistema de Adocao - Backend ... SUCCESS [ 13.695 s]
Sistema de Adocao - Frontend .. SUCCESS [  1.454 s]
BUILD SUCCESS   Total time: 15.332 s
```

**Print:** `docs/qa/img/execucao-01-mvnw-test.png`

![Execução 1](img/execucao-01-mvnw-test.png)

**Análise:** o `Tests run: 0` visível no print pertence ao **último módulo executado, o Frontend**, que não tem testes automatizados (confirmado: não existe `frontend/src/test`). Os testes do Backend foram executados no bloco anterior, que não aparece na captura (o módulo levou 13,7 s). Esta execução **não** é falha de configuração; serve para documentar que o frontend não possui cobertura automatizada, justificando os testes manuais.

## 2. Execução 2 – 04/12/2026 18:23 (UTC-3)

**Comando:** `.\mvnw test` (ajuste aqui se tiver usado `.\mvnw test -pl backend`)

**Resultado observado no print:**

```
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 5.621 s
  -- in com.grupo9.adocao.service.ServicosTest

Results:
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS   Total time: 8.153 s
```

**Print:** `docs/qa/img/execucao-02-junit.png`

![Execução 2](img/execucao-02-junit.png)

**Análise:** os 24 métodos de `ServicosTest` foram detectados e executados sem falhas, erros ou testes ignorados. Isso valida as regras de negócio cobertas (pets, adotantes, adoções, cuidados, usuários, acesso e permissões) e confirma que o ambiente de testes funciona.

## 3. Histórico de execuções

| Data/hora | Commit testado | Módulo | Testes | Falhas | Erros | Resultado |
|---|---|---|---|---|---|---|
| 04/12/2026 17:59 | _(hash)_ | frontend (bloco visível) | 0 | 0 | 0 | Sem testes no módulo |
| 04/12/2026 18:23 | _(hash)_ | backend | 24 | 0 | 0 | **Passou** |

Para obter o hash: `git log -1 --format=%h`.

## 4. Falhas encontradas

Nenhuma falha nos testes automatizados até o momento. Se uma execução futura falhar, registrar aqui e abrir uma issue por falha.

| Teste | Mensagem de erro | Causa provável | Issue |
|---|---|---|---|
| | | | |

## 5. Como reproduzir e gerar evidência

1. Na raiz do projeto: `.\mvnw test` (ou `.\mvnw test -pl backend` para só o backend).
2. Tirar print do resumo `Tests run: X, Failures: Y, Errors: Z`.
3. Salvar em `docs/qa/img/` e fazer commit, por exemplo: `docs(qa): adiciona evidência de execução dos testes`.
4. Relatórios detalhados ficam em `backend/target/surefire-reports/` (a pasta `target/` não vai para o Git, pois está no `.gitignore`).
