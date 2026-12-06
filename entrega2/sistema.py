from pathlib import Path
from time import perf_counter
import pexpect,tempfile,shutil,json,os
root=Path(__file__).resolve().parents[1]
cp=os.pathsep.join([str(root/'build/classes'),str(root/'build/lib/*')])
inicio=perf_counter()
for caso in ['compra','saque']:
 with tempfile.TemporaryDirectory() as temp,(root/f'entrega2/evidencias/e2e-{caso}.txt').open('w') as log:
  t=Path(temp)
  for f in (root/'fixtures/compra').iterdir():
   if f.is_file():shutil.copy(f,t)
  c=pexpect.spawn('java',['-Duser.language=en','-Duser.country=US','-cp',cp,'br.winxbank.Main'],cwd=temp,encoding='utf8',timeout=12);c.logfile=log
  def responder(prompt,valor):c.expect_exact(prompt);c.sendline(valor)
  responder('(logar em um usuario)','2');responder('Digite o cpf do usuario que deseja logar:', '00000000000')
  responder('visualizar dados do banco)', '7' if caso=='compra' else '9')
  responder('realizar a compra:' if caso=='compra' else 'gerar o extrato:', '12345')
  if caso=='compra':
   responder('valor da sua compra:', '250');responder('2 (credito)','2');responder('1 (confirmar)','1');c.expect_exact('Valor creditado.')
  else:
   responder('valor do saque:', '6000');c.expect_exact('maior que o saldo da conta')
  responder('visualizar dados do banco)','0');c.expect(pexpect.EOF);c.close();assert c.exitstatus==0
  conta=json.loads((t/'clientes.json').read_text())[0]['contas'][0]
  assert conta['cartaoCredito']['fatura']==(250 if caso=='compra' else 0)
  assert conta['saldo']==4987,conta
  print(caso,'PASSOU',file=log)

duracao = perf_counter() - inicio
limite = 15
resultado = 'APROVADO' if duracao <= limite else 'REPROVADO'
(root/'entrega2/evidencias/desempenho.txt').write_text(
 f'Lote: duas sessões completas de terminal, sequenciais, incluindo inicialização e persistência.\nTempo real: {duracao:.3f} s; limite: {limite} s; resultado: {resultado}.\n')
assert duracao <= limite, duracao
