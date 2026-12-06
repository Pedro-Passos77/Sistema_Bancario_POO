# WinxBank — prioridades dos requisitos de qualidade

Grupo 7 · Pedro Passos Farias e Nick Correa

As prioridades consideram o impacto de cada característica no uso do WinxBank como aplicação de terminal. **Alta** indica risco de erro financeiro, perda de dados ou acesso indevido. **Média** indica impacto no uso ou na manutenção, com alternativa viável. **Baixa** indica uma necessidade fora do uso principal da versão atual.

| Característica | Prioridade | Justificativa |
|---|---|---|
| Adequação funcional | Alta | Compra, saque e pagamento precisam aplicar as regras do sistema sem alterar indevidamente o saldo ou a fatura. Um erro compromete a operação principal do WinxBank. |
| Eficiência de desempenho | Média | Respostas lentas atrapalham a navegação no terminal. O volume de dados e o uso local desta versão tornam o problema menos urgente que inconsistências financeiras. |
| Compatibilidade | Baixa | O uso atual não depende de integração com outros sistemas. A compatibilidade entre versões ganha peso quando houver dados reais para migrar. |
| Capacidade de interação | Média | Menus claros ajudam a identificar a operação certa e a entender por que uma tentativa foi recusada, mesmo sem uma interface gráfica. |
| Confiabilidade | Alta | Uma operação confirmada precisa continuar registrada depois de sair e abrir o programa. Perder ou duplicar um lançamento compromete a confiança no saldo. |
| Segurança | Alta | Cada cliente deve poder consultar e movimentar somente as contas autorizadas. Saldos e dados cadastrais precisam de proteção mesmo em uma aplicação local. |
| Manutenibilidade | Média | Separar regras financeiras, persistência e interface facilita alterar o sistema e executar os testes sem afetar fluxos já validados. |
| Flexibilidade | Baixa | A prioridade da entrega é executar o sistema no ambiente de referência. Suporte adicional a outros sistemas operacionais pode vir depois. |
| Segurança operacional (safety) | Alta | Ações irreversíveis, como excluir um cadastro com saldo, precisam exigir confirmação para evitar perda de dados por engano. |
