#!/usr/bin/env bash
# Re-download the self-hosted webfonts from Google Fonts and rebuild
# assets/css/fonts.css. Run from the website/ directory.
#
# All three families are variable fonts, so each ships as one file per
# unicode subset and every weight is interpolated from it.
set -euo pipefail

UA='Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/121.0.0.0 Safari/537.36'
API='https://fonts.googleapis.com/css2?family=Familjen+Grotesk:wght@400;500;600;700&family=Newsreader:opsz,wght@6..72,400;6..72,500&family=Azeret+Mono:wght@400;500;600&display=swap'

mkdir -p assets/fonts
curl -sS --fail -A "$UA" "$API" -o /tmp/gf.css

python3 - "$@" <<'PY'
import re, subprocess, pathlib, hashlib

raw = pathlib.Path('/tmp/gf.css').read_text(encoding='utf-8')
UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/121.0.0.0 Safari/537.36'
out_dir = pathlib.Path('assets/fonts')

ranges = {}
for subset, block in re.findall(r'/\*\s*([a-z-]+)\s*\*/\s*(@font-face\s*\{.*?\})', raw, re.S):
    if subset not in ('latin', 'latin-ext'):
        continue
    fam = re.search(r"font-family:\s*'([^']+)'", block).group(1)
    url = re.search(r'url\((https://[^)]+)\)', block).group(1)
    ur  = re.search(r'unicode-range:\s*([^;]+);', block).group(1).strip()
    name = f"{fam.lower().replace(' ', '-')}-400-{subset}.woff2"
    if name in ranges:
        continue
    subprocess.run(['curl', '-sS', '--fail', '-A', UA, url, '-o', str(out_dir / name)], check=True)
    ranges[name] = (fam, subset, ur)

families = {'Familjen Grotesk': '400 700', 'Newsreader': '200 800', 'Azeret Mono': '100 900'}
parts = ["""/* Self-hosted variable webfonts.
   Kept local rather than hotlinked from Google: one less render-blocking
   third-party connection, and no visitor IPs handed to a US ad company —
   the defensible position for an EU site. Each family ships as a single
   variable file per subset, declared with a weight range so the browser
   interpolates every weight from one download.
   Regenerate with tools/fetch-fonts.sh. */
"""]
for name, (fam, subset, ur) in sorted(ranges.items(), key=lambda kv: (kv[1][0], kv[1][1])):
    parts.append(f"""
/* {fam} — {subset} */
@font-face {{
  font-family: '{fam}';
  font-style: normal;
  font-weight: {families[fam]};
  font-display: swap;
  src: url(/assets/fonts/{name}) format('woff2');
  unicode-range: {ur};
}}""")

pathlib.Path('assets/css/fonts.css').write_text('\n'.join(parts) + '\n', encoding='utf-8')
print(f'{len(ranges)} font files, fonts.css rebuilt')
PY
