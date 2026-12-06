# COS482 · Grupo 7 · WinxBank

## Entrega 2

[Relatório no Google Docs](https://docs.google.com/document/d/16rnFLodW5CMxpwBVKa0nTKB3ziT6-QD5UEKVMNilpcw/edit)

[Relatório completo em PDF](entrega2/Grupo7-Entrega2.pdf) · [Versão editável para Google Docs](entrega2/Grupo7-Entrega2.odt) · [Requisitos de qualidade](entrega2/qualidade.md) · [Relatório de testes e inspeção](entrega2/relatorio.md)

Os relatórios e as evidências abaixo registram a versão anterior à restauração, no commit [`aa0cf8a`](https://github.com/Pedro-Passos77/Sistema_Bancario_POO/tree/aa0cf8a). Na versão atual, `RegistroDeClientes.java` e `pom.xml` voltaram ao estado de [`9a4b8b1`](https://github.com/Pedro-Passos77/Sistema_Bancario_POO/tree/9a4b8b1), com os testes originais preservados. A reexecução registrou 65 de 69 testes aprovados; três testes unitários e um de integração falharam por esperarem o significado inverso do retorno de `checarCpf()`. Os números anteriores de cobertura e mutação não foram recalculados para esta versão.

**Classes sob teste e correções:** [CartaoCredito.java](winxbank/src/br/winxbank/sistemabancario/CartaoCredito.java) · [RegistroDeClientes.java](winxbank/src/br/winxbank/sistemaclientes/RegistroDeClientes.java) · [Cliente.java](winxbank/src/br/winxbank/sistemaclientes/Cliente.java) · [Banco.java](winxbank/src/br/winxbank/sistemabancario/Banco.java) · [RandomNumberGenerator.java](winxbank/src/br/winxbank/random/RandomNumberGenerator.java)

**Responsabilidades.** Pedro Passos Farias responde por CartaoCredito, pela compra no crédito e pela análise de RandomNumberGenerator. Nick Correa responde por RegistroDeClientes, pelo saque recusado e pela análise de Cliente. A divisão indica quem apresenta cada resultado; os commits originais identificam quem alterou o código.

**Integração do cartão:** [CartaoCreditoIntegrationTest.java](winxbank/test/br/winxbank/sistemabancario/CartaoCreditoIntegrationTest.java). **Evidências:** [desempenho](entrega2/evidencias/desempenho.txt) · [SHA-256 dos fontes e testes](entrega2/evidencias/integridade-fontes.json).

**Testes:** [CartaoCreditoTest.java](winxbank/test/br/winxbank/sistemabancario/CartaoCreditoTest.java) · [CartaoLimitesTest.java](winxbank/test/br/winxbank/sistemabancario/CartaoLimitesTest.java) · [RegistroDeClientesIntegrationTest.java](winxbank/test/br/winxbank/sistemaclientes/RegistroDeClientesIntegrationTest.java) · [RegistroDeClientesTest.java](winxbank/test/br/winxbank/sistemaclientes/RegistroDeClientesTest.java)

**Execução e dados:** [medir.py](entrega2/medir.py) · [Arestas.java](entrega2/Arestas.java) · [sistema.py](entrega2/sistema.py) · [pom.xml](winxbank/pom.xml) · [banco.txt](fixtures/compra/banco.txt) · [clientes.json](fixtures/compra/clientes.json) · [mesAtual.txt](fixtures/compra/mesAtual.txt)

**Resultados:** [junit.txt](entrega2/evidencias/junit.txt) · [TEST-junit-jupiter.xml](entrega2/evidencias/junit/TEST-junit-jupiter.xml) · [e2e-compra.txt](entrega2/evidencias/e2e-compra.txt) · [e2e-saque.txt](entrega2/evidencias/e2e-saque.txt) · [arestas.txt](entrega2/evidencias/arestas.txt) · [junit-arestas.txt](entrega2/evidencias/junit-arestas.txt) · [jacoco.xml](entrega2/evidencias/jacoco.xml) · [jacoco HTML](entrega2/evidencias/jacoco/index.html) · [mutations.xml](entrega2/evidencias/pit/mutations.xml) · [pit HTML](entrega2/evidencias/pit/index.html) · [pit.txt](entrega2/evidencias/pit.txt) · [cobertura.txt](entrega2/evidencias/cobertura.txt)

**Inspeção SonarQube:** [sonar-antes.png](entrega2/evidencias/sonar-antes.png) · [sonar-random.png](entrega2/evidencias/sonar-random.png) · [sonar-cliente.png](entrega2/evidencias/sonar-cliente.png) · [sonar-depois.png](entrega2/evidencias/sonar-depois.png)

Reprodução em Linux com Java 17 ou 21 e Python 3: na raiz, execute `python3 entrega2/medir.py`, depois `python3 -m pip install pexpect` e `python3 entrega2/sistema.py`. A primeira execução baixa os JARs do Maven Central. Os relatórios HTML do JaCoCo e PIT abrem localmente após extrair o ZIP. Os testes do registro e as correções do gerador partem da contribuição de Nick Correa em `test/nick` (9a4b8b1).

# COS482 Entrega 1 WinxBank

Responsável: **Pedro Passos Farias**. Sistema: WinxBank. Classe sob teste: `CartaoCredito`. Aplicação de terminal em Java 17.

Repositório: [Sistema_Bancario_POO](https://github.com/Pedro-Passos77/Sistema_Bancario_POO)

Código de origem: [repo-software-testing-courses/Sistema_Bancario_POO](https://github.com/repo-software-testing-courses/Sistema_Bancario_POO)

## Artefatos

| Artefato | Link direto |
|---|---|
| Código original em ZIP | [original/sistema-original.zip](original/sistema-original.zip) |
| Código-fonte | [winxbank/src](winxbank/src) |
| Classe sob teste | [CartaoCredito.java](winxbank/src/br/winxbank/sistemabancario/CartaoCredito.java) |
| Suíte unitária | [CartaoCreditoTest.java](winxbank/test/br/winxbank/sistemabancario/CartaoCreditoTest.java) |
| Configuração Maven | [pom.xml](winxbank/pom.xml) |
| Plano de teste | [Google Docs](https://docs.google.com/document/d/1ZbUfH4EGb4da2JDa25mZYcJYYoeTr_uW22I-1rRWO7o/edit?usp=sharing) |
| Casos de teste e resultados | [Google Docs](https://docs.google.com/document/d/15Tl3rXBkSUz9PZY-uR96zCSwDr7nNxzXSnIafC8ULx4/edit?usp=sharing) |
| Relatório unitário completo | [testes-unitarios.txt](evidencias/testes-unitarios.txt) |
| Relatório de 13 casos sem tag defeito | [testes-sem-defeitos.txt](evidencias/testes-sem-defeitos.txt) |
| Relatórios XML da suíte completa | [evidencias/junit](evidencias/junit) |
| Relatórios XML dos casos filtrados | [evidencias/junit-sem-defeitos](evidencias/junit-sem-defeitos) |
| Complexidade | [complexidade.json](evidencias/complexidade.json) |
| Integridade dos 27 fontes | [integridade-fontes.json](evidencias/integridade-fontes.json) |
| Ambiente executado | [ambiente.txt](evidencias/ambiente.txt) |
| Log da interface | [manual-compra.txt](evidencias/manual-compra.txt) |
| Estado final da sessão manual | [manual-estado-final.json](evidencias/manual-estado-final.json) |
| Dados de teste fictícios | [fixtures/compra](fixtures/compra) |
| Relatos de incidentes | [issues/README.md](issues/README.md) |
| Execução interativa dos casos manuais | [executar_manual.py](scripts/executar_manual.py) |
| Execução reproduzível | [executar_testes.py](scripts/executar_testes.py) |
| Medição reproduzível | [medir_complexidade.py](scripts/medir_complexidade.py) |
| Versões e atribuições dos JARs | [ferramentas/README.md](ferramentas/README.md) |

## TestLink

O cenário WB-1 foi cadastrado na instalação local TestLink 1.9.20 e registrado com resultado Passed. Projeto WinxBank; plano Plano de Teste - Entrega 1; build Execução manual - Entrega 1. Na execução, o sistema recusou o saque de R$ 150,00 e preservou o saldo de R$ 100,00.

- [Registro original exportado do TestLink](evidencias/testlink-WB-1.pdf)
- [Log da execução do cenário WB-1](evidencias/saque/execucao-wb1.txt)
- [Dados anteriores à sessão de saque](evidencias/saque/clientes-antes.json)
- [Dados persistidos após a sessão de saque](evidencias/saque/clientes.json)

## Resultados

19 testes unitários: 13 aprovados e 6 reprovados. Cinco casos manuais: quatro aprovados e um reprovado. As falhas encontradas estão documentadas nos relatos de incidentes. Hipóteses financeiras estão identificadas nos documentos para revisão. Complexidade agregada de CartaoCredito: 12 incluindo construtores e 10 sem construtores.

## Reprodução

Para reproduzir a versão original da Entrega 1, use o commit `5c4c44a`. Com Java 17 e Python 3, execute na raiz dessa versão:

```sh
python scripts/executar_testes.py
```

O retorno 1 corresponde às seis asserções reprovadas no código original. A configuração Maven também está incluída; a execução registrada utilizou ECJ e JUnit Console. Os 27 fontes Java originais estão preservados.
