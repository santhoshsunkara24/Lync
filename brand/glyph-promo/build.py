# Builds index.html: the template with the real Matrix frames and the Lync icon inlined.
import base64
t = open('template.html').read()
icon = 'data:image/png;base64,' + base64.b64encode(open('lync-icon.png', 'rb').read()).decode()
open('index.html', 'w').write(t.replace('__FRAMES__', open('frames.json').read()).replace('src="lync-icon.png"', f'src="{icon}"'))
