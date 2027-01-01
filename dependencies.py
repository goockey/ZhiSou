"""Fetch the pinned Maven artifacts and extract the same JVM inputs as v1.4."""
from pathlib import Path
import hashlib, json, urllib.request, zipfile

base = Path(__file__).resolve().parent
cache = base / 'build' / 'cache'
cache.mkdir(exist_ok=True, parents=True)
for spec, expected in json.loads((base / 'dependencies.json').read_text()).items():
    group, artifact, version, ext = spec.split(':')
    repo = 'https://dl.google.com/dl/android/maven2' if group.startswith('androidx.') else 'https://repo.maven.apache.org/maven2'
    url = f"{repo}/{group.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}.{ext}"
    path = cache / (artifact + '.' + ext)
    if not path.exists():
        with urllib.request.urlopen(url, timeout=60) as response:
            data = response.read()
    else:
        data = path.read_bytes()
    if hashlib.sha256(data).hexdigest() != expected:
        raise SystemExit('Checksum mismatch: ' + spec)
    if not path.exists():
        path.write_bytes(data)
    if artifact != 'ecj':
        if ext == 'aar':
            with zipfile.ZipFile(path) as archive:
                data = archive.read('classes.jar')
        (base / 'build' / 'libs' / (artifact + '.jar')).write_bytes(data)
