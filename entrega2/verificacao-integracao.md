# WinxBank — verificação após restaurar o registro de clientes

A classe `RegistroDeClientes.java` e o `pom.xml` foram restaurados a partir de [`test/nick` em `9a4b8b1`](https://github.com/Pedro-Passos77/Sistema_Bancario_POO/tree/9a4b8b1). Os testes de registro e as correções de `Banco.java` e `RandomNumberGenerator.java` estão idênticos aos dessa versão. Os resultados anteriores da [Entrega 2 em `aa0cf8a`](https://github.com/Pedro-Passos77/Sistema_Bancario_POO/tree/aa0cf8a/entrega2) foram mantidos. As medições abaixo foram feitas em Linux com Java 21 e as versões de ferramentas fixadas no executor.

| Parte | JUnit | Ramos JaCoCo | Arestas de fluxo | PIT | Teste de sistema |
|---|---:|---:|---:|---:|---|
| Pedro — CartaoCredito, versão da entrega | 24/24 aprovados | 17/18 (94,44%) | 32/33 (96,97%) | 22/26 (84,62%) | Compra no crédito aprovada |
| Nick — RegistroDeClientes, versão original | 41/45 aprovados | 51/52 (98,08%) | 89/90 (98,89%) | Não medido nesta execução | Saque acima do saldo recusado, como esperado |

As quatro falhas do registro são `testChecarCpf_1`, `testChecarCpf_2`, `testChecarCpf_3` e `integrationTestChecarCpf_1`. Os testes esperam que o método devolva `true` para CPF já cadastrado. O código original usa `true` para CPF disponível. A execução mantém essa divergência visível e registra cobertura mesmo com falhas no JUnit. O PIT exige uma suíte de referência que passe; portanto, o resultado anterior do PIT para o registro não deve ser usado como medida desta revisão.

## Reproduzir

Use, na raiz do repositório, `python3 entrega2/medir.py --parte pedro` ou `python3 entrega2/medir.py --parte nick`. A primeira execução baixa dependências do Maven Central. Os relatórios novos são gravados em `build/evidencias/pedro/` e `build/evidencias/nick/`. O comando do Nick retorna código 1 por causa das quatro falhas, depois de gravar JUnit, JaCoCo e arestas. O PIT de Pedro usa os testes unitários; o teste de integração com arquivo roda no JUnit.

Após a compilação, instale `pexpect` e execute `python3 entrega2/sistema.py --parte pedro` ou `python3 entrega2/sistema.py --parte nick`. Os cenários de sistema são independentes do resultado dos testes unitários.
