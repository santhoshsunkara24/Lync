"""Play Store screenshots, v2: one continuous light panorama (5 × 1080 = 5400 × 1920) sliced into
five 1080 × 1920 shots. Big headlines with one green word, large tilted Android phones running off
the edges (the designed screens from mockups.py, raw/), and Lync's Mac cards floating over them,
because the point of Lync is the phone on the Mac. Made-up names only.

Run from brand/store:  python3 mockups.py && python3 screens_v2.py   → out/screenshots-v2/"""
import os, subprocess, tempfile
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(HERE, 'out', 'screenshots-v2'); os.makedirs(OUT, exist_ok=True)
CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'
FONTS = os.path.join(ROOT, 'mac', 'Resources')
RAW = os.path.join(HERE, 'raw')
ICON = os.path.join(ROOT, 'brand', 'icon', 'out', 'lync-icon.svg')
# The Mac app's panel, rendered by mac/scripts/snapshots.sh (sample data), copied into assets/ (not raw/, which screenshots.py frames).
MACPANEL = os.path.join(HERE, 'assets', 'mac-panel.png')
W, H, N = 1080, 1920, 5

GREEN, DEEP, INK, SOFT = '#13875A', '#0B5A3A', '#0b0f0d', '#4d5a54'


def phone(screen, x, y, w, rot, z=1):
    """An Android phone (thin dark frame, punch-hole camera) at (x, y), w wide, turned rot°."""
    h = round(w * 2799 / 1260) + 28
    return f'''<div class="phone" style="left:{x}px;top:{y}px;width:{w}px;height:{h}px;transform:rotate({rot}deg);z-index:{z}">
  <img src="file://{os.path.join(RAW, screen + '.png')}"><span class="cam"></span></div>'''


def card(inner, x, y, w=620, rot=0, z=5):
    """Lync's Mac card: black, hanging from the notch (flat top, round bottom corners)."""
    return f'<div class="card" style="left:{x}px;top:{y}px;width:{w}px;transform:rotate({rot}deg);z-index:{z}">{inner}</div>'


def head(i, small, big, accent, sub, align='left'):
    x = i * W + 84
    return f'''<div class="head" style="left:{x}px;width:{W - 168}px;text-align:{align}">
  <div class="small">{small}</div>
  <div class="big">{big}<br><span>{accent}</span></div>
  <div class="sub">{sub}</div></div>'''


code_card = f'''<div class="row"><div class="tile code">OTP</div>
  <div class="grow"><div class="digits">482 913</div><div class="meta">Halo Bank · on your clipboard</div></div>
  <div class="chip">✓ Copied</div></div>'''

call_card = f'''<div class="row"><div class="avatar">MA</div>
  <div class="grow"><div class="name">Mi amor ❤️</div><div class="meta">Incoming call · SIM 1</div></div></div>
  <div class="btns"><div class="b red">Decline</div><div class="b green">Answer on phone</div></div>'''

files_card = f'''<div class="row"><div class="stack"><i style="background:linear-gradient(135deg,#4a2d86,#2fb57e)"></i><i style="background:linear-gradient(135deg,#e0386a,#f2a65a)"></i><i style="background:linear-gradient(135deg,#2fb57e,#7fe3b0)"></i></div>
  <div class="grow"><div class="name">3 photos</div><div class="meta">Copied · ⌘V to paste</div></div>
  <div class="chip ghost">Save</div></div>'''

reply_card = f'''<div class="row"><div class="avatar app">💬</div>
  <div class="grow"><div class="name">Design team</div><div class="meta">Can you share the new home screen?</div></div></div>
  <div class="reply">Sending it now!<span class="caret"></span><div class="send">↑</div></div>'''

keys = '<div class="keys"><b>⌘</b><b>V</b></div>'

pills = ''.join(f'<div class="pill"><span>{i}</span>{t}</div>' for i, t in [
    ('🔒', 'End-to-end encrypted'), ('👤', 'No account'), ('☁︎', 'No cloud, no server'), ('📶', 'Bluetooth when off Wi‑Fi')])

body = (
    # 1 · Codes
    head(0, 'Codes', 'Your OTP,', 'already on your Mac.', 'A code lands on your phone. It’s on your Mac’s clipboard before you look. Just ⌘V.')
    + phone('01-home', 390, 880, 620, -7, 2)
    + card(code_card, 120, 700, 700, 0, 6) + f'<div style="position:absolute;left:96px;top:1010px;z-index:7">{keys}</div>'
    # 2 · Calls
    + head(1, 'Calls', 'See who’s calling', 'without your phone.', 'Calls show up on your Mac. Answer or decline right there.')
    + phone('02-activity', W + 330, 900, 620, 6, 2)
    + card(call_card, W + 110, 720, 720, 0, 6)
    # 3 · Files (a phone across the edge into 4)
    + head(2, 'Files', 'Photos and files,', 'both ways.', 'Share from your phone, or drop on the notch or the menu bar icon to send back.')
    + phone('03-send', 2 * W + 330, 860, 620, 8, 2)
    + card(files_card, 2 * W + 90, 690, 680, 0, 6)
    # 4 · Texts
    + head(3, 'Texts', 'Read and reply', 'from your Mac.', 'Your messages and the apps you choose, right where you’re working.')
    + phone('05-settings', 3 * W + 300, 960, 620, -6, 2)
    + card(reply_card, 3 * W + 110, 730, 720, 0, 6)
    # 5 · Private
    + head(4, 'Private by design', 'Just your', 'two devices.', 'Your phone talks only to your own Mac. Nothing goes to us, or anyone.')
    + f'<div class="pills" style="left:{4 * W + 84}px">{pills}</div>'
    + f'<div class="macpanel" style="left:{4 * W + 70}px;top:960px"><img src="file://{MACPANEL}"></div>'
    + phone('01-home', 4 * W + 560, 1010, 450, 7, 3)
    + f'<div class="brand" style="left:{4 * W + 84}px;top:800px"><img src="file://{ICON}">Lync <em>· free for Android and Mac</em></div>'
)

html = f'''<html><head><style>
@font-face {{ font-family: Figtree; src: url("file://{FONTS}/Figtree.ttf"); font-weight: 100 900; }}
@font-face {{ font-family: Galindo; src: url("file://{FONTS}/Galindo.ttf"); }}
html, body {{ margin: 0; width: {W * N}px; height: {H}px; overflow: hidden; font-family: Figtree; -webkit-font-smoothing: antialiased; }}
body {{ position: relative; background: linear-gradient(180deg, #f3faf6 0%, #e6f4ec 55%, #d8eee2 100%); }}
.blob {{ position: absolute; border-radius: 50%; filter: blur(90px); opacity: .55; }}
.head {{ position: absolute; top: 118px; z-index: 8; }}
.small {{ font: 700 30px Figtree; color: {GREEN}; letter-spacing: .4px; text-transform: none; margin-bottom: 18px; display: inline-flex; align-items: center; gap: 10px; }}
.small::before {{ content: ''; width: 12px; height: 12px; border-radius: 50%; background: {GREEN}; }}
.big {{ font: 800 92px/1.02 Figtree; color: {INK}; letter-spacing: -2.6px; }}
.big span {{ color: {GREEN}; }}
.sub {{ margin-top: 26px; font: 500 36px/1.38 Figtree; color: {SOFT}; max-width: 860px; }}
.phone {{ position: absolute; border-radius: 74px; background: #101413; padding: 14px; box-sizing: border-box; transform-origin: 50% 0;
  box-shadow: 0 0 0 2px #2a312e inset, 0 60px 120px -30px rgba(11,60,40,.45), 0 24px 48px -20px rgba(0,0,0,.35); }}
.phone img {{ width: 100%; height: 100%; border-radius: 62px; display: block; object-fit: cover; object-position: top; }}
.phone .cam {{ position: absolute; top: 34px; left: 50%; width: 24px; height: 24px; margin-left: -12px; border-radius: 50%; background: #050707; box-shadow: 0 0 0 3px #1b201e; }}
.card {{ position: absolute; background: #050605; color: #fff; border-radius: 44px; padding: 34px 34px 32px; box-sizing: border-box;
  box-shadow: 0 40px 80px -20px rgba(0,0,0,.45), 0 0 0 1px rgba(255,255,255,.06) inset; }}
.row {{ display: flex; align-items: center; gap: 22px; }}
.grow {{ flex: 1; min-width: 0; }}
.tile {{ width: 72px; height: 72px; border-radius: 22px; display: grid; place-items: center; font: 800 26px Figtree; }}
.tile.code {{ background: #0F2E24; color: #7FE3B0; font-size: 22px; letter-spacing: .5px; }}
.digits {{ font: 700 54px/1 Figtree; letter-spacing: 3px; font-variant-numeric: tabular-nums; }}
.name {{ font: 700 34px/1.2 Figtree; }}
.meta {{ margin-top: 8px; font: 500 24px Figtree; color: rgba(255,255,255,.62); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }}
.chip {{ padding: 12px 22px; border-radius: 99px; background: #7FE3B0; color: #08281b; font: 700 24px Figtree; white-space: nowrap; }}
.chip.ghost {{ background: #dafbee; color: #165a3e; }}
.avatar {{ width: 76px; height: 76px; border-radius: 50%; background: #2b2f2d; display: grid; place-items: center; font: 700 28px Figtree; }}
.avatar.app {{ background: #1f3a2e; font-size: 34px; }}
.btns {{ display: flex; gap: 16px; margin-top: 28px; }}
.b {{ flex: 1; height: 76px; border-radius: 99px; display: grid; place-items: center; font: 700 28px Figtree; }}
.b.red {{ background: #ff6b61; color: #3b0907; }} .b.green {{ background: #5CD680; color: #06280f; }}
.stack {{ position: relative; width: 84px; height: 72px; }}
.stack i {{ position: absolute; inset: 0; border-radius: 14px; border: 3px solid #fff; }}
.stack i:nth-child(1) {{ transform: rotate(-9deg); }} .stack i:nth-child(2) {{ transform: rotate(4deg) translateX(6px); }} .stack i:nth-child(3) {{ transform: rotate(12deg) translateX(12px); }}
.reply {{ margin-top: 26px; height: 76px; border-radius: 99px; background: rgba(255,255,255,.1); display: flex; align-items: center; padding: 0 12px 0 30px; font: 500 28px Figtree; }}
.caret {{ width: 3px; height: 34px; background: #7FE3B0; margin-left: 4px; }}
.send {{ margin-left: auto; width: 56px; height: 56px; border-radius: 50%; background: #7FE3B0; color: #08281b; display: grid; place-items: center; font: 800 30px Figtree; }}
.keys {{ display: flex; gap: 14px; }}
.keys b {{ width: 104px; height: 104px; border-radius: 26px; background: #fff; color: {INK}; display: grid; place-items: center; font: 700 46px Figtree;
  box-shadow: 0 2px 0 #c9d6cf, 0 20px 40px -12px rgba(11,60,40,.35); }}
.pills {{ position: absolute; top: 640px; display: flex; flex-wrap: wrap; gap: 16px; max-width: 900px; z-index: 8; }}
.pill {{ display: inline-flex; align-items: center; gap: 12px; padding: 18px 28px; border-radius: 99px; background: #fff; font: 700 30px Figtree; color: {INK};
  box-shadow: 0 1px 0 rgba(0,0,0,.04), 0 14px 30px -14px rgba(11,60,40,.3); }}
.pill span {{ font-size: 28px; }}
.brand {{ position: absolute; z-index: 9; display: flex; align-items: center; gap: 16px; font: 46px Galindo; color: {INK};
  background: rgba(255,255,255,.86); padding: 14px 30px 14px 16px; border-radius: 99px; box-shadow: 0 14px 30px -14px rgba(11,60,40,.3); }}
.brand img {{ width: 64px; height: 64px; }}
.macpanel {{ position: absolute; width: 520px; height: 1300px; transform: rotate(-4deg); transform-origin: 50% 0; z-index: 2; border-radius: 0 0 44px 44px; overflow: hidden;
  background: #0b0b0c; box-shadow: 0 60px 120px -30px rgba(11,60,40,.45), 0 24px 48px -20px rgba(0,0,0,.35); }}
.macpanel img {{ width: 100%; display: block; }}
.brand em {{ font: 600 26px Figtree; font-style: normal; color: {SOFT}; }}
</style></head><body>
<div class="blob" style="left:-200px;top:900px;width:900px;height:900px;background:#7FE3B0"></div>
<div class="blob" style="left:1500px;top:-200px;width:800px;height:800px;background:#bff0d8"></div>
<div class="blob" style="left:2500px;top:1100px;width:1000px;height:900px;background:#8fe0bb"></div>
<div class="blob" style="left:3700px;top:200px;width:800px;height:800px;background:#c8f3df"></div>
<div class="blob" style="left:4600px;top:1200px;width:900px;height:800px;background:#7FE3B0"></div>
{body}
</body></html>'''

with tempfile.TemporaryDirectory() as tmp:
    page = os.path.join(tmp, 'p.html'); open(page, 'w').write(html)
    wide = os.path.join(tmp, 'wide.png')
    subprocess.run([CHROME, '--headless=new', '--disable-gpu', '--hide-scrollbars', '--force-device-scale-factor=1',
                    '--allow-file-access-from-files', f'--window-size={W * N},{H}', f'--screenshot={wide}', f'file://{page}'],
                   check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    im = Image.open(wide).convert('RGB')
    im.save(os.path.join(OUT, 'panorama.png'))
    names = ['01-codes', '02-calls', '03-files', '04-texts', '05-private']
    for i, n in enumerate(names):
        im.crop((i * W, 0, (i + 1) * W, H)).save(os.path.join(OUT, n + '.png'))
        print(os.path.join(OUT, n + '.png'))
