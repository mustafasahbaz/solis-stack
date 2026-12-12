# www/ klasorunden telefona gonderilecek guncelleme paketini hazirlar.
# Kullanim: once www/index.html icindeki WEB_VERSION sayisini artir, sonra: python3 guncelleme/hazirla.py
import hashlib, json, pathlib, re, zipfile

root = pathlib.Path(__file__).resolve().parent.parent
out = root / 'guncelleme'
version = int(re.search(r'const WEB_VERSION = (\d+);', (root / 'www/index.html').read_text(encoding='utf-8')).group(1))
name = f'solis-{version}.zip'
for old in out.glob('solis-*.zip'):
    old.unlink()
with zipfile.ZipFile(out / name, 'w', zipfile.ZIP_DEFLATED) as z:
    for f in sorted((root / 'www').rglob('*')):
        if f.is_file():
            z.write(f, f.relative_to(root / 'www').as_posix())
info = {
    'version': version,
    'url': f'https://raw.githubusercontent.com/mustafasahbaz/solis-stack/main/guncelleme/{name}',
    'checksum': hashlib.sha256((out / name).read_bytes()).hexdigest(),
}
(out / 'version.json').write_text(json.dumps(info, indent=2) + '\n')
print(info)
