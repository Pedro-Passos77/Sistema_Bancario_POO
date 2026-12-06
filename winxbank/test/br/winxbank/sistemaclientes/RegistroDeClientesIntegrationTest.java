package br.winxbank.sistemaclientes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.winxbank.sistemabancario.Cartao;
import br.winxbank.sistemabancario.CartaoCredito;
import br.winxbank.sistemabancario.Conta;
import br.winxbank.sistemabancario.ContaCorrente;
import br.winxbank.sistemabancario.ContaPoupanca;
import br.winxbank.sistemabancario.Movimentacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Locale;

public class RegistroDeClientesIntegrationTest {
    RegistroDeClientes reg;
    PrintStream standardOut = System.out;
    ByteArrayOutputStream outputStreamCaptor;
    
    private InputStream criarInputStreamLinhaALinha(String texto) {
    byte[] dados = texto.getBytes(StandardCharsets.UTF_8);
    return new InputStream() {
        private int posicao = 0;

        @Override
        public int read() {
            if (posicao >= dados.length) {
                return -1;
            }
            return dados[posicao++] & 0xFF;
        }

        // Força o Scanner a ler byte a byte em vez de engolir os 1024 bytes de uma vez
        @Override
        public int read(byte[] b, int off, int len) {
            if (posicao >= dados.length) {
                return -1;
            }
            b[off] = dados[posicao++];
            return 1;
        }
    };
}

    @BeforeEach 
    void testSetup()
    {
        reg = RegistroDeClientes.getInstancia();
        reg.limparListaDeClientes(); // Inicia o registro vazio para cada teste

        // Usado para capturar os outputs de print
        outputStreamCaptor = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStreamCaptor));

        Locale.setDefault(Locale.US);
    }

    @Test 
    void integrationTestCadastrarCliente_1() // Cliente winx conta poupança
    // Testa integração com as classes Cliente, Conta, Banco, ClienteWinx, Movimentacao, ContaPoupança, Cartao
    {
        String entradaSimulada = "Jose\n123.456.789-10\n2\n100000.00\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
        
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, reg.getClientes().size()); // 1 Cliente foi cadastrado

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertNotNull(clienteCadastrado); // O cliente cadastrado não é nulo
                assertInstanceOf(ClienteWinx.class, clienteCadastrado); // O cliente cadastrado é ClienteWinx
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size()); // Uma conta foi adicionada através do Banco
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaPoupanca.class, contaCriada); // A conta adicionada é ContaPoupanca
                assertEquals(100000.00, contaCriada.getSaldo(), 0.001);

                assertNotNull(contaCriada.getCartao()); // Um cartão foi criado
                assertInstanceOf(Cartao.class, contaCriada.getCartao()); // O cartão é da classe Cartao

                ArrayList<Movimentacao> informeRendimentoCriado = ((ContaPoupanca)contaCriada).getInformeRendimento();
                assertEquals(1, informeRendimentoCriado.size());

                Movimentacao movimentoCriado = informeRendimentoCriado.get(0);
                assertNotNull(movimentoCriado);

                break;    
            }
        }
    }

    @Test 
    void integrationTestCadastrarCliente_2() // Cliente conta corrente
    // Testa integração com as classes Cliente, Conta, Banco, Cliente, ContaCorrente, Cartao, CartaoCredito
    {
        String entradaSimulada = "Jose\n123.456.789-10\n1\n99999.99\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
        
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, reg.getClientes().size()); // 1 Cliente foi cadastrado

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertNotNull(clienteCadastrado); // O cliente cadastrado não é nulo
                assertInstanceOf(Cliente.class, clienteCadastrado); // O cliente cadastrado é ClienteWinx
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size()); // Uma conta foi adicionada através do Banco
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaCorrente.class, contaCriada); // A conta adicionada é ContaCorrente
                assertEquals(99999.99, contaCriada.getSaldo(), 0.001);

                assertNotNull(contaCriada.getCartao()); // Um cartão foi criado
                assertInstanceOf(Cartao.class, contaCriada.getCartao()); // O cartão é da classe Cartao

                assertNotNull(((ContaCorrente)contaCriada).getCartaoCredito()); // Um cartão de crédito foi criado
                assertInstanceOf(CartaoCredito.class, ((ContaCorrente)contaCriada).getCartaoCredito()); // O cartão é da classe CartaoCredito


                break;    
            }
        }
    }

    @Test 
    void integrationTestAtualizarCliente_1() throws Exception // Cliente encontrado 
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Cliente que deverá ser atualizado
        Cliente clienteAtualizar = new Cliente("Maria", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        reg.atualizarCliente(clienteAtualizar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals(clienteAdicionado.cpf)){ // Se for o cliente que deve ter sido atualizado
                assertEquals(clienteAtualizar.nome, novosClientes.get(i).nome); // Ve se o nome foi atualizado
            }
        }
    }   

    @Test 
    void integrationTestRemoverCliente_1() // Cliente encontrado 
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        reg.removerCliente(clienteAdicionado);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        assertEquals(0, novosClientes.size()); // Verifica que não há clientes (o adicionado foi apagado)

    }   

    @Test 
    void integrationTestChecarCpf_1() // Cliente encontrado
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        boolean resultado = reg.checarCpf("123.456.789-10");

        assertTrue(resultado); // Verifica que o cpf existe
    }

    @Test 
    void integrationTestVisualizarContas_1() // Cliente com conta poupança
    {
        Cliente cliente = new Cliente("João", "123.456.789-10");
        Cartao cartao = new Cartao(12345678, 111);
        ContaPoupanca poupanca = new ContaPoupanca(123, 1500.50, cartao, 0.0);
        cliente.setContas(poupanca);

        reg.visualizarContas(cliente);
        DecimalFormat df = new DecimalFormat("0.00");
        String esperado = "[ ContaPoupanca no: 123" +
                " | Saldo: " + df.format(1500.50) +
                " | DividaEmprestimo: " + df.format(0.0) +
                " | Cartao Debito no: 12345678| csv: 111 ]";
        assertEquals(esperado, outputStreamCaptor.toString().trim());
    }

    @Test 
    void integrationTestVisualizarContas_2() // Cliente com conta corrente
    {
        Cliente cliente = new Cliente("João", "123.456.789-10");
        Cartao cartao = new Cartao(12345678, 111);
        CartaoCredito cartaoCredito = new CartaoCredito(87654321, 222);
        cartaoCredito.setFatura(350.00);
        ContaCorrente corrente = new ContaCorrente(123, 1500.50, cartao, 0.0, cartaoCredito);
        cliente.setContas(corrente);

        reg.visualizarContas(cliente);
        DecimalFormat df = new DecimalFormat("0.00");
        String esperado = "[ ContaCorrenteno: 123" +
                " | Saldo: " + df.format(1500.50) +
                " | DividaEmprestimo: " + df.format(0.0) +
                " | Cartao Debito no: 12345678| csv: 111" +
                " | Cartao Credito no: 87654321| csv: 222" +
                "| fatura: " + df.format(350.00) + " ]";
        assertEquals(esperado, outputStreamCaptor.toString().trim());
    }

    @Test 
    void integrationTestRetornarCliente_1() // Cliente encontrado
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        Cliente clienteRetornado = reg.retornarCliente("123.456.789-10");
        assertEquals(clienteAdicionado, clienteRetornado);

    }

    @Test 
    void integrationTestPrintarListaDeClientes_1() // Lista com um cliente winx
    {
        ClienteWinx clientWinx = new ClienteWinx("João", "123.456.789-10", 10);

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinx);
        reg.setClientes(clientes);

        reg.printarListaDeClientes();

        String esperado = "------------------ Clientes --------------------\n" +
        "Nome: João | CPF: 123.456.789-10 | Pontos por compra: 10\n" +
        "Contas:\n" +
        "------------------------------------------------";

        assertEquals(esperado, outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }

    @Test 
    void integrationTestPrintarListaDeClientes_2() // Lista com um cliente comum
    {
        Cliente client = new Cliente("João", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(client);
        reg.setClientes(clientes);

        reg.printarListaDeClientes();
        
        String esperado = "------------------ Clientes --------------------\n" +
        "Nome: João| CPF: 123.456.789-10\n" +
        "Contas:\n" +
        "------------------------------------------------";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }

    @Test 
    void integrationTestVisualizarDetalhesDoCliente_1() // Cliente winx encontrado
    {
        ClienteWinx clientWinx = new ClienteWinx("João", "123.456.789-10", 10);

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinx);
        reg.setClientes(clientes);

        reg.visualizarDetalhesDoCliente("123.456.789-10");

        String esperado = "Nome: João | CPF: 123.456.789-10 | Pontos por compra: 10\n" +
        "Contas:\n";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }

    @Test 
    void integrationTestVisualizarDetalhesDoCliente_2() // Cliente comum encontrado
    {
        Cliente client = new Cliente("João", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(client);
        reg.setClientes(clientes);

        reg.visualizarDetalhesDoCliente("123.456.789-10");

        String esperado = "Nome: João| CPF: 123.456.789-10\n" +
        "Contas:\n";
        
        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());

    }

}
