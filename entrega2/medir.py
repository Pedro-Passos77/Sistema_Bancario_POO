from pathlib import Path
import os,subprocess as sp,zipfile,io,urllib.request as u
os.chdir(Path(__file__).resolve().parents[1])
L=Path('entrega2/lib'); E=Path('entrega2/evidencias'); B=Path('build'); L.mkdir(exist_ok=True);E.mkdir(exist_ok=True)
coords=['org.mockito:mockito-core:5.12.0','net.bytebuddy:byte-buddy:1.14.15','net.bytebuddy:byte-buddy-agent:1.14.15','org.objenesis:objenesis:3.3','org.jacoco:org.jacoco.agent:0.8.12:runtime','org.jacoco:org.jacoco.cli:0.8.12:nodeps','org.pitest:pitest:1.17.4','org.pitest:pitest-entry:1.17.4','org.pitest:pitest-command-line:1.17.4','org.pitest:pitest-junit5-plugin:1.2.2']
coords += ['org.apache.commons:commons-text:1.12.0','org.apache.commons:commons-lang3:3.14.0']
jars=[]
for coord in coords:
 g,a,v,*suffix=coord.split(':');n='-'.join([a,v]+suffix)+'.jar';p=(Path("ferramentas") if coord in coords[:4] else L)/n
 if not p.exists(): u.urlretrieve('https://repo.maven.apache.org/maven2/'+g.replace('.','/')+'/'+a+'/'+v+'/'+n,p)
 jars.append(str(p.resolve()))
os.environ['JAVA_TOOL_OPTIONS'] = os.environ.get('JAVA_TOOL_OPTIONS','') + ' -javaagent:' + jars[2]
for n in ['classes','test-classes','lib']:(B/n).mkdir(parents=True,exist_ok=True)
with zipfile.ZipFile('original/sistema-original.zip') as z,zipfile.ZipFile(io.BytesIO(z.read(next(n for n in z.namelist() if n.endswith('/winxbank-1.0.jar'))))) as boot:
 for n in boot.namelist():
  if n.startswith('BOOT-INF/lib/') and n.endswith('.jar'):(B/'lib'/Path(n).name).write_bytes(boot.read(n))
junit=str(next(Path('ferramentas').glob('junit*.jar')).resolve()); prod=str((B/'classes').resolve());tests=str((B/'test-classes').resolve());cp=os.pathsep.join([prod,tests,junit,*jars,*map(lambda p:str(p.resolve()),(B/'lib').glob('*.jar'))])
for dest,src in [(prod,'src'),(tests,'test')]:sp.run(['java','-jar',str(next(Path('ferramentas').glob('ecj*.jar'))),'-17','-g','-nowarn','-encoding','UTF-8','-cp',cp,'-d',dest,*map(str,Path('winxbank',src).rglob('*.java'))],check=True)
def run(cmd,file):
 with (E/file).open('w') as log: sp.run(cmd,stdout=log,stderr=sp.STDOUT,check=True)
run(['java','-javaagent:'+jars[4]+'=includes=br.winxbank.*,append=false,destfile=build/test.exec','-cp',cp,'org.junit.platform.console.ConsoleLauncher','execute','--scan-class-path='+tests,'--include-engine=junit-jupiter','--disable-ansi-colors','--reports-dir='+str(E/'junit')],'junit.txt')
run(['java','-jar',jars[5],'report','build/test.exec','--classfiles',prod,'--sourcefiles','winxbank/src','--xml',str(E/'jacoco.xml'),'--html',str(E/'jacoco')],'cobertura.txt')
run(['java','-cp',cp,'org.pitest.mutationtest.commandline.MutationCoverageReport','--reportDir',str(E/'pit'),'--targetClasses','br.winxbank.sistemabancario.CartaoCredito,br.winxbank.sistemaclientes.RegistroDeClientes','--targetTests','br.winxbank.sistemabancario.CartaoCreditoTest,br.winxbank.sistemabancario.CartaoLimitesTest,br.winxbank.sistemaclientes.*Test','--sourceDirs','winxbank/src','--classPath',cp.replace(os.pathsep,','),'--mutableCodePaths',prod,'--outputFormats','XML,HTML','--timestampedReports','false','--threads','2'],'pit.txt')
for a in ['asm','asm-tree']:
 p=L/(a+'-9.7.jar')
 if not p.exists():u.urlretrieve('https://repo.maven.apache.org/maven2/org/ow2/asm/'+a+'/9.7/'+p.name,p)
 cp+=os.pathsep+str(p.resolve())
inst=(B/'arestas').resolve();inst.mkdir(exist_ok=True)
cp=str(inst)+os.pathsep+cp
sp.run(['java','-jar',str(next(Path('ferramentas').glob('ecj*.jar'))),'-17','-cp',cp,'-d',str(inst),'entrega2/Arestas.java'],check=True)
names=['CartaoCredito','RegistroDeClientes']
sp.run(['java','-cp',cp,'Arestas',*[str(next(Path(prod).rglob(n+'.class'))) for n in names]],check=True)
run(['java','-cp',cp,'org.junit.platform.console.ConsoleLauncher','execute','--scan-class-path='+tests,'--include-engine=junit-jupiter','--disable-ansi-colors'],'junit-arestas.txt')
all_edges=set((B/'possiveis.txt').read_text().splitlines());visited=set((B/'percorridas.txt').read_text().splitlines())
with (E/'arestas.txt').open('w') as out:
 for n in names:
  edges={e for e in all_edges if e.split()[0].endswith('/'+n)}
  print(f'{n}: {len(edges&visited)}/{len(edges)} ({100*len(edges&visited)/len(edges):.2f}%)',file=out)
  for edge in sorted(edges):print('sim' if edge in visited else 'não',edge,file=out)

import hashlib,json
(E/'integridade-fontes.json').write_text(json.dumps({str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted(Path('winxbank').rglob('*.java')) if p.parts[1] in ('src','test')},indent=2)+'\n')
