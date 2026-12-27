import hashlib, os, shutil, subprocess, zipfile
from pathlib import Path

here = Path(__file__).resolve().parent
javac = shutil.which('javac', path=str(Path(os.environ['JAVA_HOME']) / 'bin')) if 'JAVA_HOME' in os.environ else shutil.which('javac')
out = here / 'out'
shutil.rmtree(out, ignore_errors=True)
subprocess.run([javac, '--release', '17', '-Xlint:all', '-g:none', '-d', str(out), *map(str, sorted((here / 'src').rglob('*.java')))], check=True)
extra = {n: here.parent / 'ui' / n for n in ('back.jpg', 'title.png', 'montserrat_bold.ttf', 'silkscreen.ttf', 'b612.ttf', 'Montserrat-OFL.txt', 'Silkscreen-OFL.txt', 'B612-OFL.txt')}
extra |= {'release.pub': here.parent / 'src/release.pub', 'icon.png': here.parent / 'icons/icon.png'}
jar = here / 'steelfront-launcher.jar'
with zipfile.ZipFile(jar, 'w', zipfile.ZIP_DEFLATED) as z:
    def add(name, data):
        info = zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        z.writestr(info, data)
    add('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\nMain-Class: steelfront.Main\r\n\r\n')
    for f in sorted(out.rglob('*.class')):
        add(f.relative_to(out).as_posix(), f.read_bytes())
    for n, f in extra.items():
        add(n, f.read_bytes())
sha = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()
text = (here / 'install.src.sh').read_text(encoding='utf-8').replace('@JAR@', sha(jar)).replace('@ICON@', sha(here.parent / 'icons/site.png'))
(here / 'install.sh').write_text(text, encoding='utf-8', newline='\n')
print(jar.stat().st_size, sha(jar))
