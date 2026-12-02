package br.winxbank.sistemaclientes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.winxbank.sistemabancario.Cartao;
import br.winxbank.sistemabancario.CartaoCredito;
import br.winxbank.sistemabancario.Conta;
import br.winxbank.sistemabancario.ContaCorrente;
import br.winxbank.sistemabancario.ContaPoupanca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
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
    
    // Classe para testes em que o cliente não é da classe Cliente ou ClienteWinx
    private class ClienteDiferente extends Cliente {
        public ClienteDiferente(String nome, String cpf) {
            super(nome, cpf);
        }
    }
    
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
    void testCadastrarCliente_1() // CPF já existente
    {   
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);
    
        // Simula a digitação do usuário no Scanner (nome + Enter + cpf + Enter)
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
       
        reg.cadastrarCliente();

        String esperado = "Usuario nao pode ser criado. CPF ja existente no registro.";

        assertEquals(1, reg.getClientes().size());
        assertTrue(outputStreamCaptor.toString().contains(esperado));    

    }

    @Test 
    void testCadastrarCliente_2() // Cadastro com lista vazia
    {
        String entradaSimulada = "Jose\n123.456.789-10\n2\n150000.50\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
                
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido atualizado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertEquals(1, reg.getClientes().size());

                assertNotNull(clienteCadastrado);
                assertInstanceOf(Cliente.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size());
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaPoupanca.class, contaCriada);
                assertEquals(150000.50, contaCriada.getSaldo(), 0.001);
                assertNotNull(contaCriada.getCartao());;

                break;            
            }
        }
    }

    @Test 
    void testCadastrarCliente_3() // Cliente winx conta corrente
    {
        String entradaSimulada = "Jose\n123.456.789-10\n1\n15000000.50\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
        
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertEquals(1, reg.getClientes().size());

                assertNotNull(clienteCadastrado);
                assertInstanceOf(ClienteWinx.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size());
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaCorrente.class, contaCriada);
                assertEquals(15000000.50, contaCriada.getSaldo(), 0.001);
                assertNotNull(contaCriada.getCartao());;

                break;    
            }
        }
                
    }

    @Test 
    void testCadastrarCliente_4() // Cliente winx conta poupança
    {
        String entradaSimulada = "Jose\n123.456.789-10\n2\n15000000.50\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
        
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertEquals(1, reg.getClientes().size());

                assertNotNull(clienteCadastrado);
                assertInstanceOf(ClienteWinx.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size());
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaPoupanca.class, contaCriada);
                assertEquals(15000000.50, contaCriada.getSaldo(), 0.001);
                assertNotNull(contaCriada.getCartao());;

                break;    
            }
        }
    }

    @Test 
    void testCadastrarCliente_5() // Cliente comum conta corrente
    {
        String entradaSimulada = "Jose\n123.456.789-10\n1\n150.50\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
        
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertEquals(1, reg.getClientes().size());

                assertNotNull(clienteCadastrado);
                assertInstanceOf(Cliente.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size());
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaCorrente.class, contaCriada);
                assertEquals(150.50, contaCriada.getSaldo(), 0.001);
                assertNotNull(contaCriada.getCartao());;

                break;    
            }
        }
    }

    @Test 
    void testCadastrarCliente_6() // Cliente comum conta poupança
    {
        String entradaSimulada = "Jose\n123.456.789-10\n2\n150.50\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));
        
        reg.cadastrarCliente();

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertEquals(1, reg.getClientes().size());

                assertNotNull(clienteCadastrado);
                assertInstanceOf(Cliente.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertEquals(1, clienteCadastrado.getContas().size());
                Conta contaCriada = clienteCadastrado.getContas().get(0);
                assertInstanceOf(ContaPoupanca.class, contaCriada);
                assertEquals(150.50, contaCriada.getSaldo(), 0.001);
                assertNotNull(contaCriada.getCartao());;

                break;    
            }
        }
    }

    @Test 
    void testCadastrarCliente_7() // Saldo Nan
    {
        String entradaSimulada = "Jose\n123.456.789-10\n1\nNaN\n";
        System.setIn(criarInputStreamLinhaALinha(entradaSimulada));

        reg.cadastrarCliente();
        assertEquals(0, reg.getClientes().size());
    }


    @Test 
    void testAtualizarCliente_1() throws Exception // Sem clientes 
    {
        // Cliente que deverá ser atualizado
        Cliente clienteAtualizar = new Cliente("Maria", "109.876.543-21");

        reg.atualizarCliente(clienteAtualizar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        assertEquals(0, novosClientes.size()); // Verifica que continua sem clientes 
    }   

    @Test 
    void testAtualizarCliente_2() throws Exception // Cliente não encontrado 
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Cliente que deverá ser atualizado
        Cliente clienteAtualizar = new Cliente("Maria", "109.876.543-21");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        reg.atualizarCliente(clienteAtualizar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals(clienteAdicionado.cpf)){ // Se for o cliente original
                assertEquals(clienteAdicionado.nome, novosClientes.get(i).nome); // Verifica que o nome não foi atualizado
            }
        }
    }   

    @Test 
    void testAtualizarCliente_3() throws Exception // Cliente encontrado 
    {
        // Cliente que estará no registro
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
    void testRemoverCliente_1() // Sem clientes 
    {
        // Cliente que deverá ser apagado
        Cliente clienteApagar = new Cliente("Maria", "109.876.543-21");

        reg.removerCliente(clienteApagar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        assertEquals(0, novosClientes.size()); // Verifica que continua sem clientes 
    }   

    @Test 
    void testRemoverCliente_2() // Cliente não encontrado 
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Cliente que deverá ser removido
        Cliente clienteApagar = new Cliente("Maria", "109.876.543-21");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        reg.removerCliente(clienteApagar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        assertEquals(clientes, novosClientes); // A lista de clientes não deve ter sido modificada
    }   

    @Test 
    void testRemoverCliente_3() // Cliente encontrado 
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
    void testChecarCpf_2() // Cliente não encontrado
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        boolean resultado = reg.checarCpf("109.876.543-21");

        assertFalse(resultado); // Verifica que o cpf não existe

    }

    @Test 
    void testChecarCpf_3() // Cliente encontrado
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
    void testVisualizarContas_1() // Cliente sem conta cadastrada
    {
        Cliente cliente = new Cliente("Jose", "123.456.789-10");

        reg.visualizarContas(cliente);

        assertEquals("", outputStreamCaptor.toString());
    }

    @Test 
    void testVisualizarContas_2() // Cliente com conta poupança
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
    void testVisualizarContas_3() // Cliente com conta corrente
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
    void testRetornarCliente_3() // Cliente não encontrado
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new Cliente("Jose", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        Cliente clienteRetornado = reg.retornarCliente("109.876.543-21");
        assertNull(clienteRetornado);

    }

    @Test 
    void testRetornarCliente_4() // Cliente encontrado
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
    void testPrintarListaDeClientes_2() // Lista com um cliente winx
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
    void testPrintarListaDeClientes_3() // Lista com um cliente comum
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
    void testPrintarListaDeClientes_4() // Lista com Cliente de outra classe base
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new ClienteDiferente("João", "123.4556.789-10") {};

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);
        
        reg.printarListaDeClientes();
        String esperado = "------------------ Clientes --------------------" +
        "\n------------------------------------------------" ;
        assertEquals(esperado, outputStreamCaptor.toString().replace("\r\n", "\n").trim());

    }

    @Test 
    void testVisualizarDetalhesDoCliente_2() // Cliente winx encontrado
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
    void testVisualizarDetalhesDoCliente_3() // Cliente winx não encontrado
    {
        ClienteWinx clientWinx = new ClienteWinx("João", "123.456.789-10", 10);

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinx);
        reg.setClientes(clientes);

        reg.visualizarDetalhesDoCliente("109.876.543-21");

        String esperado = "";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }   

    @Test 
    void testVisualizarDetalhesDoCliente_4() // Cliente comum encontrado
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

    @Test 
    void testVisualizarDetalhesDoCliente_5() // Cliente comum não encontrado
    {
        
        Cliente client = new Cliente("João", "123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(client);
        reg.setClientes(clientes);

        reg.visualizarDetalhesDoCliente("109.876.543-21");

        String esperado = "";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }

    @Test 
    void testVisualizarDetalhesDoCliente_6() // Cliente de outra classe base
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = new ClienteDiferente("João", "123.4556.789-10") {};

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        reg.visualizarDetalhesDoCliente("123.456.789-10");

        String esperado = "";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());

    }
}
