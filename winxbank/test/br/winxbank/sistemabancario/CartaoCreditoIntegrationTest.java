package br.winxbank.sistemabancario;

import br.winxbank.repository.ArquivoBanco;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CartaoCreditoIntegrationTest {
    @Test void pagamentoETarifaSaoRefletidosNaContaENoBancoPersistido() throws Exception {
        Banco banco = Banco.getInstancia();
        double receita = banco.receitas, despesa = banco.despesas;
        Path arquivo = Path.of("banco.txt");
        byte[] anterior = Files.exists(arquivo) ? Files.readAllBytes(arquivo) : null;
        try {
            CartaoCredito cartao = new CartaoCredito(120, 0, false, 1000, 1, 2);
            ContaCorrente conta = new ContaCorrente(12345, 500, new Cartao(123, 456), 0, cartao);
            conta.pagarFatura(50);
            assertEquals(70, cartao.getFatura(), 0.001);
            assertEquals(450, conta.getSaldo(), 0.001);
            conta.descontarTaxa();
            assertEquals(437, conta.getSaldo(), 0.001);
            assertEquals(receita + 13, banco.getReceitas(), 0.001);
            ArquivoBanco.getInstancia().atualizarArquivo(banco);
            banco.receitas = -1;
            ArquivoBanco.getInstancia().construirBanco();
            assertEquals(receita + 13, banco.getReceitas(), 0.001);
        } finally {
            banco.receitas = receita;
            banco.despesas = despesa;
            if (anterior == null) Files.deleteIfExists(arquivo);
            else Files.write(arquivo, anterior);
        }
    }
}
