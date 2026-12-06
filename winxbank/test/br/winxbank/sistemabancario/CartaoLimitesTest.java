package br.winxbank.sistemabancario;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.winxbank.tempo.Ano;
class CartaoLimitesTest {
 @Test void receitaDeJurosIsoladaDoBanco(){
  CartaoCredito c=new CartaoCredito(200,0,false,1000,1,2);
  Banco banco=mock(Banco.class);
  Ano.getInstancia().setMesAtual("Fevereiro");
  try(var acesso=mockStatic(Banco.class)){
   acesso.when(Banco::getInstancia).thenReturn(banco);
   c.cobrarJurus(); c.cobrarJurus();
   verify(banco).setReceitas(25.5);
   assertEquals(225.5,c.getFatura(),0.00001);
  }
 }
 @Test void naoAceitaValoresNaoFinitos(){
  CartaoCredito c=new CartaoCredito(1,2);
  for(double v:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY})
   assertThrows(IllegalArgumentException.class,()->c.creditar(v));
  assertEquals(0,c.getFatura());
 }
 @Test void compraQueCompletaOLimite(){
  CartaoCredito c=new CartaoCredito(60,0,false,100,1,2);
  c.creditar(40);
  assertEquals(100,c.getFatura());
  c.setFatura(1);
  assertEquals(100,c.getFatura());
 }
 @Test void limiteZeroEhValido(){
  CartaoCredito c=new CartaoCredito(1,2);
  var entrada=System.in;
  try {
   System.setIn(new java.io.ByteArrayInputStream(new byte[]{48,10}));
   c.ajustarLimite();
   c.creditar(1);
   assertEquals(0,c.getFatura());
  } finally { System.setIn(entrada); }
 }
}
