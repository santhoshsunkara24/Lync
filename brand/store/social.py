"""A minimal post image, 1920 × 1080 on white: the wordmark and one line, then four of the store's
designed phone screens (raw/, from mockups.py) in a row. For Reddit and similar.

Run from brand/store:  python3 mockups.py && python3 social.py   → out/social.png"""
import os, subprocess, tempfile
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(HERE, 'out'); os.makedirs(OUT, exist_ok=True)
CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'
FONTS = os.path.join(ROOT, 'mac', 'Resources')
ICON = os.path.join(ROOT, 'brand', 'icon', 'out', 'lync-icon.svg')
SCREENS = ['03-send', '01-home', '02-activity', '05-settings']

phones = ''.join(
    f'<div class="phone" style="--i:{i}"><img src="file://{os.path.join(HERE, "raw", n + ".png")}"></div>'
    for i, n in enumerate(SCREENS))

html = f'''<html><head><style>
@font-face {{ font-family: Galindo; src: url("file://{FONTS}/Galindo.ttf"); }}
@font-face {{ font-family: Figtree; src: url("file://{FONTS}/Figtree.ttf"); font-weight: 100 900; }}
html, body {{ margin: 0; width: 1920px; height: 1080px; overflow: hidden; background: #fff; font-family: Figtree; color: #0b0b0c; }}
.head {{ position: absolute; top: 74px; left: 0; right: 0; text-align: center; }}
.brand {{ display: inline-flex; align-items: center; gap: 18px; font: 64px/1 Galindo; letter-spacing: -.5px; }}
.brand img {{ width: 64px; height: 64px; }}
.line {{ margin-top: 18px; font: 500 30px/1.3 Figtree; color: #5b615e; }}
.line b {{ color: #13875A; font-weight: 600; }}
.row {{ position: absolute; top: 252px; left: 0; right: 0; display: flex; justify-content: center; gap: 44px; }}
.phone {{ width: 322px; height: 716px; border-radius: 50px; background: #0b0b0c; padding: 10px; box-sizing: border-box;
  box-shadow: 0 1px 0 rgba(0,0,0,.04), 0 30px 60px -20px rgba(16,40,30,.28), 0 12px 24px -12px rgba(0,0,0,.18); }}
.phone img {{ width: 100%; height: 100%; border-radius: 41px; object-fit: cover; object-position: top; display: block; }}
.foot {{ position: absolute; bottom: 44px; left: 0; right: 0; text-align: center; font: 500 22px Figtree; color: #8a908d; letter-spacing: .2px; }}
</style></head><body>
<div class="head"><div class="brand"><img src="file://{ICON}">Lync</div>
<div class="line">Codes, calls and texts from your Android, <b>right on your Mac.</b></div></div>
<div class="row">{phones}</div>
<div class="foot">Free · No account · No cloud · lyncapp.vercel.app</div>
</body></html>'''

with tempfile.TemporaryDirectory() as tmp:
    page = os.path.join(tmp, 'p.html'); open(page, 'w').write(html)
    png = os.path.join(OUT, 'social.png')
    subprocess.run([CHROME, '--headless=new', '--disable-gpu', '--hide-scrollbars', '--force-device-scale-factor=1',
                    '--allow-file-access-from-files', '--window-size=1920,1080', f'--screenshot={png}', f'file://{page}'],
                   check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
from PIL import Image
Image.open(png).convert('RGB').save(png)
print(png)
