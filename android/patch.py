# Kopiert die Web-App (../index.html) in die App-Assets und ersetzt Google Fonts
# durch die mitgelieferten Offline-Schriften.
import os
import re

here = os.path.dirname(os.path.abspath(__file__))
src = os.path.join(here, '..', 'index.html')
dst = os.path.join(here, 'assets', 'index.html')
s = open(src, encoding='utf-8').read()
s = re.sub(r'<link rel="preconnect"[^>]*>\n?', '', s)
s = re.sub(r'<link href="https://fonts.googleapis.com[^>]*>', '<link href="fonts.css" rel="stylesheet">', s)
assert 'googleapis' not in s and 'window.appBack' in s
open(dst, 'w', encoding='utf-8').write(s)
print('assets/index.html aktualisiert')
