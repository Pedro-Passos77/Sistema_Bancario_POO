package br.winxbank.sistemaclientes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import br.winxbank.sistemabancario.Banco;
import br.winxbank.sistemabancario.Cartao;
import br.winxbank.sistemabancario.CartaoCredito;
import br.winxbank.sistemabancario.Conta;
import br.winxbank.sistemabancario.ContaCorrente;
import br.winxbank.sistemabancario.ContaPoupanca;
import br.winxbank.sistemabancario.Movimentacao;
import br.winxbank.sistemabancario.Movimentacao.TipoDaMovimentacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;

public class RegistroDeClientesTest {
    RegistroDeClientes reg;
    PrintStream standardOut = System.out;
    ByteArrayOutputStream outputStreamCaptor;
    
    // Classe para testes em que o cliente não é da classe Cliente ou ClienteWinx
    private class ClienteDiferente extends Cliente {
        public ClienteDiferente(String nome, String cpf) {
            super(nome, cpf);
        }
    }

    @BeforeEach 
    void testSetup()
    {
        reg = RegistroDeClientes.getInstancia();
        reg.limparListaDeClientes(); // Inicia o registro vazio para cada teste

        // Usado para capturar os outputs de print
        outputStreamCaptor = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    @Test 
    void testCadastrarCliente_1() // CPF já existente
    {   
        // Cliente que estará no registro
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";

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
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
        
        // Definindo mocks da conta a ser criada
        Cartao cartao = mock(Cartao.class);
        CartaoCredito cartaoCredito = mock(CartaoCredito.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        when(cartaoCredito.getNumero()).thenReturn(87654321);
        when(cartaoCredito.getCsv()).thenReturn(222);
        when(cartaoCredito.getFatura()).thenReturn(350.00);

        ContaCorrente corrente = mock(ContaCorrente.class);
        when(corrente.getTipoDaConta()).thenReturn("Corrente");
        when(corrente.getNumeroConta()).thenReturn(123);
        when(corrente.getSaldo()).thenReturn(1500.50);
        when(corrente.getCartao()).thenReturn(cartao);
        when(corrente.getDividaDeEmprestimo()).thenReturn(0.0);
        when(corrente.getCartaoCredito()).thenReturn(cartaoCredito);

        Banco bancoMock = mock(Banco.class);

        try (MockedStatic<Banco> bancoStatic = mockStatic(Banco.class)) {
            bancoStatic.when(Banco::getInstancia).thenReturn(bancoMock);
            when(bancoMock.abrirNovaConta()).thenReturn(corrente);

            reg.cadastrarCliente();
        }

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, reg.getClientes().size());

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido atualizado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertNotNull(clienteCadastrado);
                assertInstanceOf(Cliente.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertTrue(clienteCadastrado.getContas().contains(corrente));

                break;            
            }
        }
    }

    @Test 
    void testCadastrarCliente_3() // Cliente winx conta corrente
    {
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
        
        // Definindo mocks da conta a ser criada
        Cartao cartao = mock(Cartao.class);
        CartaoCredito cartaoCredito = mock(CartaoCredito.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        when(cartaoCredito.getNumero()).thenReturn(87654321);
        when(cartaoCredito.getCsv()).thenReturn(222);
        when(cartaoCredito.getFatura()).thenReturn(350.00);

        ContaCorrente corrente = mock(ContaCorrente.class);
        when(corrente.getTipoDaConta()).thenReturn("Corrente");
        when(corrente.getNumeroConta()).thenReturn(123);
        when(corrente.getSaldo()).thenReturn(100000.00);
        when(corrente.getCartao()).thenReturn(cartao);
        when(corrente.getDividaDeEmprestimo()).thenReturn(0.0);
        when(corrente.getCartaoCredito()).thenReturn(cartaoCredito);

        Banco bancoMock = mock(Banco.class);
        
        try (MockedStatic<Banco> bancoStatic = mockStatic(Banco.class)) {
            bancoStatic.when(Banco::getInstancia).thenReturn(bancoMock);
            when(bancoMock.abrirNovaConta()).thenReturn(corrente);
            reg.cadastrarCliente();
        }

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, novosClientes.size());

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertNotNull(clienteCadastrado);
                assertInstanceOf(ClienteWinx.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertTrue(clienteCadastrado.getContas().contains(corrente));
                verify(corrente).setExtrato(any(Movimentacao.class));

                break;
            }
        }
                
    }

    @Test 
    void testCadastrarCliente_4() // Cliente winx conta poupança
    {
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
        
        // Definindo mocks da conta a ser criada
        Cartao cartao = mock(Cartao.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        ContaPoupanca poupanca = mock(ContaPoupanca.class);
        when(poupanca.getTipoDaConta()).thenReturn("Poupanca");
        when(poupanca.getNumeroConta()).thenReturn(123);
        when(poupanca.getSaldo()).thenReturn(100000.00);
        when(poupanca.getCartao()).thenReturn(cartao);
        when(poupanca.getDividaDeEmprestimo()).thenReturn(0.0);        

        Banco bancoMock = mock(Banco.class);

        try (MockedStatic<Banco> bancoStatic = mockStatic(Banco.class)) {
            bancoStatic.when(Banco::getInstancia).thenReturn(bancoMock);
            when(bancoMock.abrirNovaConta()).thenReturn(poupanca);

            reg.cadastrarCliente();
        }

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, reg.getClientes().size());

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);

                assertNotNull(clienteCadastrado);
                assertInstanceOf(ClienteWinx.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertTrue(clienteCadastrado.getContas().contains(poupanca));
                verify(poupanca).setExtrato(any(Movimentacao.class));
                verify(poupanca).setInformeRendimento(any(Movimentacao.class));

                break;
            }
        }
    }

    @Test 
    void testCadastrarCliente_5() // Cliente comum conta corrente
    {
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
        
        // Definindo mocks da conta a ser criada
        Cartao cartao = mock(Cartao.class);
        CartaoCredito cartaoCredito = mock(CartaoCredito.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        when(cartaoCredito.getNumero()).thenReturn(87654321);
        when(cartaoCredito.getCsv()).thenReturn(222);
        when(cartaoCredito.getFatura()).thenReturn(350.00);

        ContaCorrente corrente = mock(ContaCorrente.class);
        when(corrente.getTipoDaConta()).thenReturn("Corrente");
        when(corrente.getNumeroConta()).thenReturn(123);
        when(corrente.getSaldo()).thenReturn(99999.99);
        when(corrente.getCartao()).thenReturn(cartao);
        when(corrente.getDividaDeEmprestimo()).thenReturn(0.0);
        when(corrente.getCartaoCredito()).thenReturn(cartaoCredito);

        Banco bancoMock = mock(Banco.class);

        try (MockedStatic<Banco> bancoStatic = mockStatic(Banco.class)) {
            bancoStatic.when(Banco::getInstancia).thenReturn(bancoMock);
            when(bancoMock.abrirNovaConta()).thenReturn(corrente);

            reg.cadastrarCliente();
        }

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, reg.getClientes().size());

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);

                assertNotNull(clienteCadastrado);
                assertInstanceOf(Cliente.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertTrue(clienteCadastrado.getContas().contains(corrente));
                verify(corrente).setExtrato(any(Movimentacao.class));

                break;
            }
        }
    }

    @Test 
    void testCadastrarCliente_6() // Cliente comum conta poupança
    {
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
        
        // Definindo mocks da conta a ser criada
        Cartao cartao = mock(Cartao.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        ContaPoupanca poupanca = mock(ContaPoupanca.class);
        when(poupanca.getTipoDaConta()).thenReturn("Poupanca");
        when(poupanca.getNumeroConta()).thenReturn(123);
        when(poupanca.getSaldo()).thenReturn(99999.99);
        when(poupanca.getCartao()).thenReturn(cartao);
        when(poupanca.getDividaDeEmprestimo()).thenReturn(0.0);

        Banco bancoMock = mock(Banco.class);

        try (MockedStatic<Banco> bancoStatic = mockStatic(Banco.class)) {
            bancoStatic.when(Banco::getInstancia).thenReturn(bancoMock);
            when(bancoMock.abrirNovaConta()).thenReturn(poupanca);

            reg.cadastrarCliente();
        }

        // Lista com os clientes cadastrados
        ArrayList<Cliente> novosClientes = reg.getClientes();
        assertEquals(1, reg.getClientes().size());

        for(int i = 0; i < novosClientes.size(); i++){
            if(novosClientes.get(i).cpf.equals("123.456.789-10")){ // Se for o cliente que deve ter sido cadastrado
                Cliente clienteCadastrado = novosClientes.get(i);
                
                assertNotNull(clienteCadastrado);
                assertInstanceOf(Cliente.class, clienteCadastrado);
                assertEquals("Jose", clienteCadastrado.getNome());
                assertEquals("123.456.789-10", clienteCadastrado.getCpf());

                assertTrue(clienteCadastrado.getContas().contains(poupanca));
                verify(poupanca).setExtrato(any(Movimentacao.class));
                verify(poupanca).setInformeRendimento(any(Movimentacao.class));
                break;
            }
        }
    }

    @Test 
    void testCadastrarCliente_7() // Saldo Nan
    {
        String entradaSimulada = "Jose\n123.456.789-10\n";
        System.setIn(new ByteArrayInputStream(entradaSimulada.getBytes(StandardCharsets.UTF_8)));
        
        // Definindo mocks da conta a ser criada
        Cartao cartao = mock(Cartao.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        ContaPoupanca poupanca = mock(ContaPoupanca.class);
        when(poupanca.getTipoDaConta()).thenReturn("Poupanca");
        when(poupanca.getNumeroConta()).thenReturn(123);
        when(poupanca.getSaldo()).thenReturn(Double.NaN);
        when(poupanca.getCartao()).thenReturn(cartao);
        when(poupanca.getDividaDeEmprestimo()).thenReturn(0.0);

        Banco bancoMock = mock(Banco.class);
        when(bancoMock.abrirNovaConta()).thenReturn(poupanca);

        try (MockedStatic<Banco> bancoStatic = mockStatic(Banco.class)) {
            bancoStatic.when(Banco::getInstancia).thenReturn(bancoMock);

            reg.cadastrarCliente();
        }

        assertEquals(0, reg.getClientes().size());
    }


    @Test 
    void testAtualizarCliente_1() throws Exception // Sem clientes 
    {
        // Cliente que deverá ser atualizado
        Cliente clienteAtualizar = mock(Cliente.class);
        clienteAtualizar.cpf = "109.876.543-21";
        clienteAtualizar.nome = "Maria";

        reg.atualizarCliente(clienteAtualizar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        assertEquals(0, novosClientes.size()); // Verifica que continua sem clientes 
    }   

    @Test 
    void testAtualizarCliente_2() throws Exception // Cliente não encontrado 
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";

        // Cliente que deverá ser atualizado
        Cliente clienteAtualizar = mock(Cliente.class);
        clienteAtualizar.cpf = "109.876.543-21";
        clienteAtualizar.nome = "Maria";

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
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";

        // Cliente que deverá ser atualizado
        Cliente clienteAtualizar = mock(Cliente.class);
        clienteAtualizar.cpf = "123.456.789-10";
        clienteAtualizar.nome = "Maria";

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
        Cliente clienteApagar = mock(Cliente.class);
        clienteApagar.cpf = "109.876.543-21";
        clienteApagar.nome = "Maria";

        reg.removerCliente(clienteApagar);

        // Pega a lista de clientes após a atualização
        ArrayList<Cliente> novosClientes = reg.getClientes();

        assertEquals(0, novosClientes.size()); // Verifica que continua sem clientes 
    }   

    @Test 
    void testRemoverCliente_2() // Cliente não encontrado 
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";

        // Cliente que deverá ser removido
        Cliente clienteApagar = mock(Cliente.class);
        clienteApagar.cpf = "109.876.543-21";
        clienteApagar.nome = "Maria";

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
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";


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
    void testChecarCpf_1() // Sem clientes
    {
        
        boolean resultado = reg.checarCpf("123.456.789-10");

        assertFalse(resultado); // Verifica que o cpf não existe

    }

    @Test 
    void testChecarCpf_2() // Cliente não encontrado
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";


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
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";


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
        Cliente cliente = mock(Cliente.class);
        when(cliente.getContas()).thenReturn(new ArrayList<>()); //Lista de contas vazia

        reg.visualizarContas(cliente);

        assertEquals("", outputStreamCaptor.toString());
    }

    @Test 
    void testVisualizarContas_2() // Cliente com conta poupança
    {
        Cliente cliente = mock(Cliente.class);
        Cartao cartao = mock(Cartao.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        ContaPoupanca poupanca = mock(ContaPoupanca.class);
        when(poupanca.getTipoDaConta()).thenReturn("Poupanca");
        when(poupanca.getNumeroConta()).thenReturn(123);
        when(poupanca.getSaldo()).thenReturn(1500.50);
        when(poupanca.getCartao()).thenReturn(cartao);
        when(poupanca.getDividaDeEmprestimo()).thenReturn(0.0);

        ArrayList<Conta> contas = new ArrayList<>();
        contas.add(poupanca); 

        when(cliente.getContas()).thenReturn(contas);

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
        Cliente cliente = mock(Cliente.class);
        Cartao cartao = mock(Cartao.class);
        CartaoCredito cartaoCredito = mock(CartaoCredito.class);

        when(cartao.getNumero()).thenReturn(12345678);
        when(cartao.getCsv()).thenReturn(111);

        when(cartaoCredito.getNumero()).thenReturn(87654321);
        when(cartaoCredito.getCsv()).thenReturn(222);
        when(cartaoCredito.getFatura()).thenReturn(350.00);

        ContaCorrente corrente = mock(ContaCorrente.class);
        when(corrente.getTipoDaConta()).thenReturn("Corrente");
        when(corrente.getNumeroConta()).thenReturn(123);
        when(corrente.getSaldo()).thenReturn(1500.50);
        when(corrente.getCartao()).thenReturn(cartao);
        when(corrente.getDividaDeEmprestimo()).thenReturn(0.0);
        when(corrente.getCartaoCredito()).thenReturn(cartaoCredito);

        ArrayList<Conta> contas = new ArrayList<>();
        contas.add(corrente);

        when(cliente.getContas()).thenReturn(contas);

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
    void testRetornarCliente_1() // Sem clientes - lista vazia
    {
        Cliente clienteRetornado = reg.retornarCliente("123.456.789-10");
        assertNull(clienteRetornado);
    }

    @Test 
    void testRetornarCliente_2() // Lista com null
    {
        reg.getClientes().add(null);

        // Act & Assert: verifica se a exceção esperada é lançada
        NullPointerException exception = assertThrows(
            NullPointerException.class,
            () -> reg.retornarCliente("123.456.789-10")
        );

        // Valida a mensagem exata definida no código
        assertEquals("A lista esta nula, nao foi possivel buscar cliente", exception.getMessage());
    }

    @Test 
    void testRetornarCliente_3() // Cliente não encontrado
    {
        // Cliente que estará no registro
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";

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
        Cliente clienteAdicionado = mock(Cliente.class);
        clienteAdicionado.cpf = "123.456.789-10";
        clienteAdicionado.nome= "Jose";

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        reg.setClientes(clientes);

        Cliente clienteRetornado = reg.retornarCliente("123.456.789-10");
        assertEquals(clienteAdicionado, clienteRetornado);

    }

    @Test 
    void testPrintarListaDeClientes_1() // Lista vazia
    {
        RegistroDeClientes regSpy = spy(reg);
        
        regSpy.printarListaDeClientes();

        String esperado = "------------------ Clientes --------------------";
        assertEquals(esperado, outputStreamCaptor.toString().trim());


    }

    @Test 
    void testPrintarListaDeClientes_2() // Lista com um cliente winx
    {   
        RegistroDeClientes regSpy = spy(reg);

        ClienteWinx clientWinxMock = mock(ClienteWinx.class);
        when(clientWinxMock.getNome()).thenReturn("João");
        when(clientWinxMock.getCpf()).thenReturn("123.456.789-10");
        when(clientWinxMock.getPontosDeCompra()).thenReturn(10);

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinxMock);
        regSpy.setClientes(clientes);

        regSpy.printarListaDeClientes();

        String esperado = "------------------ Clientes --------------------\n" +
        "Nome: João | CPF: 123.456.789-10 | Pontos por compra: 10\n" +
        "Contas:\n" +
        "------------------------------------------------";

        assertEquals(esperado, outputStreamCaptor.toString().replace("\r\n", "\n").trim());
        verify(regSpy).visualizarContas(any(Cliente.class));

    }

    @Test 
    void testPrintarListaDeClientes_3() // Lista com um cliente comum
    {
        RegistroDeClientes regSpy = spy(reg);

        Cliente clientWinxMock = mock(Cliente.class);
        when(clientWinxMock.getNome()).thenReturn("João");
        when(clientWinxMock.getCpf()).thenReturn("123.456.789-10");

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinxMock);
        regSpy.setClientes(clientes);

        regSpy.printarListaDeClientes();
        
        String esperado = "------------------ Clientes --------------------\n" +
        "Nome: João| CPF: 123.456.789-10\n" +
        "Contas:\n" +
        "------------------------------------------------";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
        verify(regSpy).visualizarContas(any(Cliente.class));
    }

    @Test 
    void testPrintarListaDeClientes_4() // Lista com Cliente de outra classe base
    {
        RegistroDeClientes regSpy = spy(reg);

        // Cliente que estará no registro
        Cliente clienteAdicionado = new ClienteDiferente("João", "123.4556.789-10") {};

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clienteAdicionado);
        regSpy.setClientes(clientes);
        
        regSpy.printarListaDeClientes();
        String esperado = "------------------ Clientes --------------------" +
        "\n------------------------------------------------" ;
        assertEquals(esperado, outputStreamCaptor.toString().replace("\r\n", "\n").trim());
        verify(regSpy).visualizarContas(any(Cliente.class));

    }

    @Test 
    void testVisualizarDetalhesDoCliente_1() // Lista vazia
    {
        reg.visualizarDetalhesDoCliente("123.456.789-10");
        String esperado = "";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }

    @Test 
    void testVisualizarDetalhesDoCliente_2() // Cliente winx encontrado
    {   
        RegistroDeClientes regSpy = spy(reg);

        ClienteWinx clientWinxMock = mock(ClienteWinx.class);
        when(clientWinxMock.getNome()).thenReturn("João");
        when(clientWinxMock.getCpf()).thenReturn("123.456.789-10");
        when(clientWinxMock.getPontosDeCompra()).thenReturn(10);
        clientWinxMock.cpf = "123.456.789-10";

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinxMock);

        regSpy.setClientes(clientes);
        regSpy.visualizarDetalhesDoCliente("123.456.789-10");

        String esperado = "Nome: João | CPF: 123.456.789-10 | Pontos por compra: 10\n" +
        "Contas:\n";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
        verify(regSpy).visualizarContas(any(Cliente.class));
    }

    @Test 
    void testVisualizarDetalhesDoCliente_3() // Cliente winx não encontrado
    {
        ClienteWinx clientWinxMock = mock(ClienteWinx.class);
        when(clientWinxMock.getNome()).thenReturn("João");
        when(clientWinxMock.getCpf()).thenReturn("123.456.789-10");
        when(clientWinxMock.getPontosDeCompra()).thenReturn(10);
        clientWinxMock.cpf = "123.456.789-10";

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientWinxMock);
        reg.setClientes(clientes);

        reg.visualizarDetalhesDoCliente("109.876.543-21");

        String esperado = "";

        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
    }   

    @Test 
    void testVisualizarDetalhesDoCliente_4() // Cliente comum encontrado
    {
        RegistroDeClientes regSpy = spy(reg);

        Cliente clientMock = mock(Cliente.class);
        when(clientMock.getNome()).thenReturn("João");
        when(clientMock.getCpf()).thenReturn("123.456.789-10");
        clientMock.cpf = "123.456.789-10";

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientMock);

        regSpy.setClientes(clientes);
        regSpy.visualizarDetalhesDoCliente("123.456.789-10");

        String esperado = "Nome: João| CPF: 123.456.789-10\n" +
        "Contas:\n";
        
        assertEquals(esperado.trim(), outputStreamCaptor.toString().replace("\r\n", "\n").trim());
        verify(regSpy).visualizarContas(any(Cliente.class));
    }

    @Test 
    void testVisualizarDetalhesDoCliente_5() // Cliente comum não encontrado
    {
        
        Cliente clientMock = mock(Cliente.class);
        when(clientMock.getNome()).thenReturn("João");
        when(clientMock.getCpf()).thenReturn("123.456.789-10");
        clientMock.cpf = "123.456.789-10";

        // Adiciona o cliente base ao registro
        ArrayList<Cliente> clientes = new ArrayList<Cliente>();
        clientes.add(clientMock);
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
