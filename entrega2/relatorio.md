# WinxBank — Entrega 2
COS482 · Grupo 7 · Pedro Passos Farias e Nick Correa

## Responsabilidades

Pedro Passos Farias responde por CartaoCredito, pela compra no crédito e pela análise de RandomNumberGenerator. Nick Correa responde por RegistroDeClientes, pelo saque recusado e pela análise de Cliente. A divisão indica quem apresenta cada resultado; os commits originais identificam quem alterou o código.

## Testes de unidade e integração

A classe da primeira entrega, `CartaoCredito`, foi mantida. A segunda classe escolhida foi `RegistroDeClientes`, que decide quando aceitar um cadastro e como tratar clientes comuns e Winx. No bytecode compilado, o JaCoCo mediu complexidade ciclomática agregada de 17 e 38, respectivamente, somando os métodos de cada classe.

O JUnit executou **69 testes, todos aprovados**, incluindo 13 de integração. No teste isolado de juros, o Mockito substitui o banco: uma fatura de R$ 200,00 passa a R$ 225,50 e apenas R$ 25,50 devem entrar na receita, mesmo que a cobrança seja chamada duas vezes no mesmo mês. No cadastro integrado, o registro usa o banco e as contas reais da aplicação: um depósito inicial de R$ 100.000,00 em poupança deve criar um cliente Winx e registrar a movimentação no informe de rendimento.

No segundo teste de integração, uma conta com R$ 500,00 paga R$ 50,00 de uma fatura de R$ 120,00. A tarifa de R$ 13,00 reduz o saldo para R$ 437,00. Depois de gravar o banco, o teste altera a receita em memória, recarrega o arquivo e verifica que os R$ 13,00 foram preservados.

## Projeto dos casos e resultados

**Funcional.** Para a compra no cartão, foram separadas entradas válidas, valores negativos e valores não finitos. No limite exato, uma fatura de R$ 60,00 com limite de R$ 100,00 aceita R$ 40,00 e rejeita mais R$ 1,00. Para o CPF, os casos distinguem lista vazia, CPF ausente e CPF já registrado. A consulta agora retorna verdadeiro quando encontra o CPF; o cadastro continua impedindo duplicatas.

**Estrutural.** O grafo usa blocos básicos do bytecode de cada método. Contam-se os dois destinos de cada decisão, saltos, quedas para outro bloco e saídas explícitas. Não se contam exceções implícitas da JVM nem chamadas entre métodos. Uma segunda execução da mesma suíte registra cada aresta percorrida. O JaCoCo fornece, em separado, a cobertura dos ramos de decisão.

| Classe | Arestas percorridas | Ramos JaCoCo | Mutantes mortos / gerados |
|---|---:|---:|---:|
| CartaoCredito | 32/33 (96,97%) | 17/18 (94,44%) | 22/26 (84,62%) |
| RegistroDeClientes | 88/88 (100%) | 50/50 (100%) | 46/53 (86,79%) |

**Baseada em defeitos.** O PIT aplicou seus operadores padrão nas duas classes. A primeira execução no cartão matou 20 de 26 mutantes. Dois novos casos exercitaram a compra que completa o limite e o ajuste do limite para zero. A suíte passou a matar 22 mutantes. No registro, sobreviveram sete, entre eles remoções de mensagens do terminal. Os sobreviventes permanecem no denominador. A única aresta não exercitada no cartão corresponde ao ajuste de limite com valor não finito.

## Testes de sistema

O WinxBank usa um terminal. O Pexpect inicia a aplicação Java em outro processo, responde aos menus, verifica a mensagem, encerra a sessão e lê o arquivo de contas salvo. Cada cenário começa com uma cópia nova dos dados. O saldo inicial de R$ 5.000,00 passa a R$ 4.987,00 pela tarifa de R$ 13,00 no login.

| Cenário | Entrada e resultado esperado | Resultado |
|---|---|---|
| Compra no crédito | Entrar na conta 12345, comprar R$ 250,00 no crédito e confirmar. A mensagem confirma o crédito; após sair, fatura de R$ 250,00 e saldo de R$ 4.987,00. | Aprovado |
| Saque acima do saldo | Na mesma conta, solicitar R$ 6.000,00. O terminal recusa; após sair, saldo de R$ 4.987,00 e fatura zerada. | Aprovado |

**Desempenho.** O requisito para o lote local é concluir as duas sessões em até 15 s, incluindo inicialização e persistência. Tempo observado: 1,291 s. O resultado vale para esta execução; não estima um percentil de produção.

## Inspeção de código

Na análise inicial do SonarQube compartilhada pelo grupo, havia cinco apontamentos de confiabilidade. Quatro de gravidade alta indicavam criação repetida de objetos Random: três em RandomNumberGenerator e um em Banco. As classes passaram a reutilizar o gerador. O apontamento médio estava em Cliente.acessarContas(): o retorno na primeira iteração fazia o laço terminar imediatamente. O método agora devolve a primeira conta diretamente ou null se não houver lista ou se ela estiver vazia.

O painel posterior registra **zero apontamentos de confiabilidade**. Os 12 de segurança permanecem abertos. As capturas são da análise compartilhada em 3 de dezembro; a cobertura global de 25,5% naquele painel tem escopo diferente da medição das duas classes acima.

![SonarQube antes das correções](evidencias/sonar-antes.png)

![Antes: RandomNumberGenerator (três achados) e Banco (um)](evidencias/sonar-random.png)

![Antes: retorno no laço de Cliente.acessarContas](evidencias/sonar-cliente.png)

![Depois das duas classes: painel global sem achados de confiabilidade. SonarQube depois das correções](evidencias/sonar-depois.png)
