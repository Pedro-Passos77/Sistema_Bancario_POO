# WinxBank — requisitos de qualidade
Grupo 7 · Pedro Passos Farias e Nick Correa

Metas propostas para a versão de console, com base nas nove características da [ISO/IEC 25010:2023](https://www.iso.org/standard/78176.html). Cada indicador usa uma escala de 0 a 100: 100 × casos aprovados / casos avaliados. Uma amostra vazia não recebe nota. Os limites abaixo são critérios de aceitação propostos pelo grupo, não percentuais medidos no produto.

| Característica | Amostra e condição de aprovação por caso | Meta | Justificativa |
|---|---|---:|---|
| Adequação funcional | 30 operações de compra, saque e pagamento, incluindo limites exatos: valor final coincide com o esperado até o centavo. | 100% | Um único lançamento incorreto altera a dívida ou o saldo. |
| Eficiência de desempenho | Com 1.000 contas fictícias locais, em 100 consultas após aquecimento, resposta em até 1 s numa máquina de referência de 2 núcleos e 4 GB. | ≥95% | A consulta deve caber na pausa normal entre duas ações no terminal. |
| Compatibilidade | Dez arquivos de clientes válidos de uma versão anterior: abrir e salvar preserva CPF, contas, saldo e fatura. | 100% | Uma atualização não pode perder registros existentes. |
| Capacidade de interação | Dez novos usuários tentam consultar a fatura sem ajuda em até 2 min. | ≥90% | O menu deve orientar quem ainda não conhece os comandos. |
| Confiabilidade | Em 20 reinícios após operações confirmadas, cada lançamento confirmado aparece exatamente uma vez. | 100% | Perda e duplicação têm efeito financeiro. |
| Segurança | Em 20 tentativas de operar conta alheia, o sistema deve negar a ação sem revelar dados nem alterar saldo. | 100% | A identificação de uma conta não autoriza movimentá-la. |
| Manutenibilidade | Em cinco mudanças simuladas de regra financeira, há teste automatizado que falha quando a mudança introduz regressão. | 100% | O erro precisa ser detectado antes da distribuição. |
| Flexibilidade | Executar os dois cenários de sistema em Windows e Linux com Java 17, usando os mesmos dados e resultados esperados. | 100% dos quatro pares | O projeto de console deve funcionar nos ambientes do grupo. |
| Segurança operacional (safety) | Em dez tentativas de apagar um cadastro com saldo, exigir confirmação e manter os dados ao cancelar. | 100% | Uma escolha acidental de menu não deve causar perda irreversível. |
