from pathlib import Path
import runpy
# O executor da Entrega 2 compila e roda a suíte completa com Mockito no classpath.
runpy.run_path(str(Path(__file__).resolve().parents[1] / 'entrega2/medir.py'), run_name='__main__')
