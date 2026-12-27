import base64
import hashlib
import json
import subprocess
import sys
import tempfile
import urllib.request
from pathlib import Path

root = Path(__file__).resolve().parent.parent
kept = root / 'launcher/dist/launcher'
host = 'https://mc.timorousshadow.xyz/'


def get(url):
    return urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'steelfront-check'}), timeout=120).read()


problems = []
body, mark = get(host + 'launcher/manifest.json'), get(host + 'launcher/manifest.sig')
if body != (kept / 'manifest.json').read_bytes() or mark != (kept / 'manifest.sig').read_bytes():
    problems.append('the live list is not the one in this repo')
with tempfile.TemporaryDirectory() as folder:
    folder = Path(folder)
    der = bytes.fromhex('302a300506032b6570032100') + (root / 'launcher/src/release.pub').read_bytes()
    (folder / 'key.pem').write_text('-----BEGIN PUBLIC KEY-----\n' + base64.b64encode(der).decode() + '\n-----END PUBLIC KEY-----\n')
    (folder / 'list').write_bytes(body)
    (folder / 'mark').write_bytes(mark)
    sure = subprocess.run(['openssl', 'pkeyutl', '-verify', '-rawin', '-pubin', '-inkey', str(folder / 'key.pem'), '-in', str(folder / 'list'), '-sigfile', str(folder / 'mark')], capture_output=True)
    if sure.returncode:
        problems.append('the signature is wrong')
    print('signature', 'ok' if sure.returncode == 0 else 'WRONG')
manifest = json.loads(body)
wanted = [(f['path'], f) for f in manifest['files']] + [('Forge installer', manifest['installer']), ('Java 17', manifest['java'])]
for name, file in wanted:
    data = get(file['url'])
    good = hashlib.sha256(data).hexdigest() == file['sha256'] and len(data) == file['size']
    print('ok   ' if good else 'WRONG', name)
    if not good:
        problems.append(name)
    if name == 'mods/steelfront.jar' and len(sys.argv) > 1:
        Path(sys.argv[1]).write_bytes(data)
listed = (root / 'DOWNLOADS.md').read_text(encoding='utf-8')
for name in ('Steelfront.exe', 'steelfront-launcher.jar', 'install.sh'):
    good = hashlib.sha256(get(host + 'install/' + name)).hexdigest() in listed
    print('ok   ' if good else 'WRONG', name)
    if not good:
        problems.append(name)
if problems:
    sys.exit('Problems: ' + ', '.join(problems))
print('Everything matches', manifest['version'])
