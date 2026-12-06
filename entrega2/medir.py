from argparse import ArgumentParser
from pathlib import Path
import hashlib
import io
import json
import os
import shutil
import subprocess
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / 'build'
LIB = ROOT / 'entrega2/lib'
TOOLS = ROOT / 'ferramentas'
SRC = ROOT / 'winxbank/src'
TEST = ROOT / 'winxbank/test'
PACOTE_CARTAO = 'br.winxbank.sistemabancario.'
PACOTE_CLIENTES = 'br.winxbank.sistemaclientes.'
PARTES = {
    'pedro': (PACOTE_CARTAO + 'CartaoCredito', [
        PACOTE_CARTAO + 'CartaoCreditoTest',
        PACOTE_CARTAO + 'CartaoLimitesTest',
        PACOTE_CARTAO + 'CartaoCreditoIntegrationTest',
    ]),
    'nick': (PACOTE_CLIENTES + 'RegistroDeClientes', [
        PACOTE_CLIENTES + 'RegistroDeClientesTest',
        PACOTE_CLIENTES + 'RegistroDeClientesIntegrationTest',
    ]),
}


def baixar(artefato, local=LIB):
    grupo, nome, versao, *sufixo = artefato.split(':')
    jar = '-'.join([nome, versao, *sufixo]) + '.jar'
    destino = local / jar
    if not destino.exists():
        url = f"https://repo.maven.apache.org/maven2/{grupo.replace('.', '/')}/{nome}/{versao}/{jar}"
        temporario = destino.with_suffix('.tmp')
        urllib.request.urlretrieve(url, temporario)
        temporario.replace(destino)
    return str(destino)


def executar(cmd, log, cwd=ROOT, env=None, check=True):
    with log.open('w', encoding='utf-8') as arquivo:
        resultado = subprocess.run(cmd, cwd=cwd, env=env, stdout=arquivo,
                                   stderr=subprocess.STDOUT)
    if check and resultado.returncode:
        raise SystemExit(f'Falha ao executar a ferramenta. Consulte {log}.')
    return resultado.returncode


def main():
    parser = ArgumentParser(description='Mede cada parte da Entrega 2 separadamente.')
    parser.add_argument('--parte', choices=['todos', *PARTES], default='todos')
    args = parser.parse_args()
    for caminho in (LIB, BUILD / 'classes', BUILD / 'test-classes', BUILD / 'lib'):
        caminho.mkdir(parents=True, exist_ok=True)

    mockito = [baixar(x, TOOLS) for x in [
        'org.mockito:mockito-core:5.12.0',
        'net.bytebuddy:byte-buddy:1.14.15',
        'net.bytebuddy:byte-buddy-agent:1.14.15',
        'org.objenesis:objenesis:3.3',
    ]]
    agente = baixar('org.jacoco:org.jacoco.agent:0.8.12:runtime')
    jacoco = baixar('org.jacoco:org.jacoco.cli:0.8.12:nodeps')
    asm = [baixar(f'org.ow2.asm:{a}:9.7') for a in ('asm', 'asm-tree')]
    with zipfile.ZipFile(ROOT / 'original/sistema-original.zip') as original:
        nome = next(n for n in original.namelist() if n.endswith('/winxbank-1.0.jar'))
        with zipfile.ZipFile(io.BytesIO(original.read(nome))) as boot:
            for nome in boot.namelist():
                if nome.startswith('BOOT-INF/lib/') and nome.endswith('.jar'):
                    (BUILD / 'lib' / Path(nome).name).write_bytes(boot.read(nome))

    junit = next(TOOLS.glob('junit*.jar'))
    ecj = next(TOOLS.glob('ecj*.jar'))
    prod, tests = BUILD / 'classes', BUILD / 'test-classes'
    classpath = [str(prod), str(tests), str(junit), *mockito,
                 *sorted(map(str, (BUILD / 'lib').glob('*.jar')))]
    cp = os.pathsep.join(classpath)
    for origem, destino in ((SRC, prod), (TEST, tests)):
        subprocess.run(['java', '-jar', str(ecj), '-17', '-g', '-nowarn',
                        '-encoding', 'UTF-8', '-cp', cp, '-d', str(destino),
                        *map(str, sorted(origem.rglob('*.java')))], cwd=ROOT, check=True)

    selecao = PARTES if args.parte == 'todos' else [args.parte]
    falhou = False
    for parte in selecao:
        alvo, classes = PARTES[parte]
        saida = BUILD / 'evidencias' / parte
        trabalho = BUILD / 'execucao' / parte
        saida.mkdir(parents=True, exist_ok=True)
        instrumentadas = trabalho / 'build/arestas'
        instrumentadas.mkdir(parents=True, exist_ok=True)
        (saida / 'status.txt').unlink(missing_ok=True)
        for nome in ('possiveis.txt', 'percorridas.txt'):
            (trabalho / 'build' / nome).unlink(missing_ok=True)
        dados = saida / 'test.exec'
        dados.unlink(missing_ok=True)

        filtros = [f'--select-class={nome}' for nome in classes]

        def junit_cmd(classpath_junit, cobertura=None):
            opcoes = [f'-javaagent:{mockito[2]}']
            if cobertura:
                opcoes.append(f'-javaagent:{agente}=includes=br.winxbank.*,append=false,destfile={dados}')
            return ['java', *opcoes, '-cp', classpath_junit,
                    'org.junit.platform.console.ConsoleLauncher', 'execute',
                    '--include-engine=junit-jupiter', '--disable-ansi-colors',
                    *filtros]

        rc = executar(junit_cmd(cp, cobertura=True) +
                      [f'--reports-dir={saida / "junit"}'], saida / 'junit.txt',
                      cwd=trabalho, check=False)
        if rc not in (0, 1) or not dados.exists():
            raise SystemExit(f'JUnit não completou em {parte}. Consulte {saida / "junit.txt"}.')
        falhou |= rc != 0
        executar(['java', '-jar', jacoco, 'report', str(dados), '--classfiles',
                  str(prod / Path(*alvo.split('.')).with_suffix('.class')),
                  '--sourcefiles', str(SRC), '--xml', str(saida / 'jacoco.xml'),
                  '--html', str(saida / 'jacoco')], saida / 'cobertura.txt')

        cp_arestas = os.pathsep.join([str(instrumentadas), *classpath, *asm])
        executar(['java', '-jar', str(ecj), '-17', '-cp', cp_arestas, '-d',
                  str(instrumentadas), str(ROOT / 'entrega2/Arestas.java')],
                 saida / 'compilar-arestas.txt')
        executar(['java', '-cp', cp_arestas, 'Arestas',
                  str(prod / Path(*alvo.split('.')).with_suffix('.class'))],
                 saida / 'instrumentar-arestas.txt', cwd=trabalho)
        rc_arestas = executar(junit_cmd(cp_arestas), saida / 'junit-arestas.txt',
                              cwd=trabalho, check=False)
        if rc_arestas != rc:
            raise SystemExit(f'A instrumentação alterou o resultado do JUnit em {parte}.')
        possiveis = set((trabalho / 'build/possiveis.txt').read_text().splitlines())
        percorridas = set((trabalho / 'build/percorridas.txt').read_text().splitlines())
        arestas = f'{alvo}: {len(percorridas & possiveis)}/{len(possiveis)}'
        (saida / 'arestas.txt').write_text(arestas + '\n' + '\n'.join(
            f'{"sim" if a in percorridas else "não"} {a}' for a in sorted(possiveis)
        ) + '\n', encoding='utf-8')

        if rc:
            if (saida / 'pit').exists():
                shutil.rmtree(saida / 'pit')
            (saida / 'pit.txt').write_text(
                'PIT não executado porque a suíte de referência contém falhas.\n',
                encoding='utf-8')
            status = 'JUnit: há falhas; JaCoCo e arestas medem a execução com falhas. PIT não executado.'
        else:
            dependencias = [baixar(x) for x in [
                'org.pitest:pitest:1.17.4', 'org.pitest:pitest-entry:1.17.4',
                'org.pitest:pitest-command-line:1.17.4', 'org.pitest:pitest-junit5-plugin:1.2.2',
                'org.apache.commons:commons-text:1.12.0', 'org.apache.commons:commons-lang3:3.14.0',
            ]]
            env = dict(os.environ)
            env['JAVA_TOOL_OPTIONS'] = (env.get('JAVA_TOOL_OPTIONS', '') +
                                        f' "-javaagent:{mockito[2]}"')
            # A integração do cartão grava em arquivo. Rode-a no JUnit, fora dos workers do PIT.
            classes_pit = [c for c in classes if c != PACOTE_CARTAO + 'CartaoCreditoIntegrationTest']
            cp_pit = [*classpath, *dependencias]
            executar(['java', '-cp', os.pathsep.join(cp_pit),
                      'org.pitest.mutationtest.commandline.MutationCoverageReport',
                      '--reportDir', str(saida / 'pit'), '--targetClasses', alvo,
                      '--targetTests', ','.join(classes_pit), '--sourceDirs', str(SRC),
                      '--classPath', ','.join(cp_pit), '--mutableCodePaths', str(prod),
                      '--outputFormats', 'XML,HTML', '--timestampedReports', 'false',
                      '--threads', '2'], saida / 'pit.txt', cwd=trabalho, env=env)
            status = 'JUnit: todos aprovados. JaCoCo, arestas e PIT executados.'
        (saida / 'status.txt').write_text(status + '\n', encoding='utf-8')
        hashes = {str(p.relative_to(ROOT)): hashlib.sha256(p.read_bytes()).hexdigest()
                  for p in sorted([*SRC.rglob('*.java'), *TEST.rglob('*.java')])}
        (saida / 'integridade-fontes.json').write_text(json.dumps(hashes, indent=2) + '\n',
                                                      encoding='utf-8')
        print(f'{parte}: {status} Arestas {arestas}. Evidências: {saida}')

    return int(falhou)


if __name__ == '__main__':
    raise SystemExit(main())
