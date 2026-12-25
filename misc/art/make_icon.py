#!/usr/bin/env python3
"""Builds the AeroLS icon on a macOS rounded tile and writes it everywhere it is used.
Needs Pillow and macOS.  Output coordinates are on a 1024 grid; airplane features are traced
in pixels of avp512_1_transparent.png enlarged 3x."""
from pathlib import Path
import subprocess, tempfile
from PIL import Image, ImageChops, ImageDraw, ImageEnhance, ImageFilter

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
S = 2                                   # supersampling
N = 1024 * S
SCALE = 2.99                            # enlargement of the airplane photo
LEFT, TOP = 140, 12                     # where its bounding box lands

def layer(color=(0, 0, 0, 0)): return Image.new('RGBA', (N, N), color)
def P(pts):
    """3x photo pixels -> supersampled canvas."""
    return [((LEFT + (x/3 - 37)*SCALE)*S, (TOP + (y/3 - 11)*SCALE)*S) for x, y in pts]
def mask(pts):
    m = Image.new('L', (N, N), 0)
    ImageDraw.Draw(m).polygon(P(pts), fill=255)
    return m
def clip(img, m): img.putalpha(ImageChops.multiply(img.getchannel('A'), m))
def shadow(alpha, dx, dy, blur, strength):
    sh = layer()
    sh.paste((8, 16, 36, 255), (dx*S, dy*S), alpha.point(lambda v: int(v*strength)))
    return sh.filter(ImageFilter.GaussianBlur(blur*S))

# ---- airplane photo
photo = Image.open(HERE / 'avp512_1_transparent.png').convert('RGBA').crop((37, 11, 321, 345))
photo = photo.resize((round(284*SCALE*S), round(334*SCALE*S)), Image.LANCZOS)
rgb = photo.convert('RGB').filter(ImageFilter.UnsharpMask(radius=3*S, percent=45, threshold=3))
rgb = ImageEnhance.Brightness(rgb).enhance(1.04)
alpha = photo.getchannel('A').filter(ImageFilter.GaussianBlur(1.5*S))
alpha = alpha.point(lambda v: max(0, min(255, (v - 128)*3 + 118)))     # crisp, smooth edge
rgb.putalpha(alpha)
plane = layer()
plane.paste(rgb, (LEFT*S, TOP*S))

# ---- vortex lattice on the upper wing: paint fading into a white mesh
def lattice(outline, le, te, chord_f, rows, fade_from, fade_to, y_root):
    def edge(pts, y):
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            if y <= y1: return x0 + (x1 - x0)*(y - y0)/(y1 - y0)
        return pts[-1][0]
    top = le[0][1]
    def weight(y): return min(max((fade_to - y)/(fade_to - fade_from), 0), 1)
    white = layer((250, 251, 253, 0))
    lines = layer((34, 34, 38, 0))
    wa = Image.new('L', (N, N), 0); la = Image.new('L', (N, N), 0)
    wd = ImageDraw.Draw(wa); ld = ImageDraw.Draw(la)
    for y in range(top - 8, y_root):
        w = weight(y)
        wd.polygon(P([(0, y), (1024, y), (1024, y + 2), (0, y + 2)]), fill=int(245*w))
        a = int(235 * min(1, 0.25 + w))
        for f in chord_f:
            seg = [(edge(le, yy) + f*(edge(te, yy) - edge(le, yy)), yy) for yy in (y, y + 1)]
            ld.line(P(seg), fill=a, width=round(3.2*S))
    for y in rows:
        ld.line(P([(edge(le, y), y), (edge(te, y), y)]), fill=int(235*min(1, 0.25 + weight(y))),
                width=round(3.2*S))
    m = mask(outline)
    white.putalpha(wa); clip(white, m); plane.alpha_composite(white)
    lines.putalpha(la); clip(lines, m); plane.alpha_composite(lines)
    ImageDraw.Draw(plane).line(P(le + te[::-1] + [le[0]]), fill=(40, 40, 44, 150), width=round(2.5*S))

wing_le = [(366, 44), (352, 150), (343, 250), (332, 345), (322, 420), (297, 492)]
wing_te = [(461, 52), (478, 180), (490, 270), (501, 380), (515, 480), (519, 510)]
lattice([(297, 492), (322, 420), (332, 345), (343, 250), (352, 150), (361, 58), (372, 43),
         (395, 41), (450, 49), (464, 62), (478, 180), (490, 270), (501, 380), (516, 490),
         (420, 515)],
        wing_le, wing_te, (0.02, 0.10, 0.21, 0.36, 0.55, 0.77, 0.98),
        (45, 58, 78, 106, 144, 192, 250, 316, 388, 452), 255, 480, 505)

# ---- propeller blades, which the cut-out lacks
blades = layer()
bd = ImageDraw.Draw(blades)
hub = (150, 515)
for tip, color in (((94, 428), (226, 228, 232, 200)), ((174, 430), (214, 216, 222, 190)),
                   ((90, 602), (40, 36, 34, 205)), ((178, 594), (48, 42, 40, 185))):
    dx, dy = tip[0] - hub[0], tip[1] - hub[1]
    n = (dx*dx + dy*dy)**0.5
    ox, oy = -dy/n, dx/n
    at = lambda f, w: (hub[0] + dx*f + ox*w, hub[1] + dy*f + oy*w)
    bd.polygon(P([at(0.12, 5), at(0.55, 14), at(0.9, 12), at(1.0, 3), at(1.0, -3),
                  at(0.9, -12), at(0.55, -12), at(0.12, -5)]), fill=color)
blades = blades.filter(ImageFilter.GaussianBlur(2.4*S))
spinner = plane.copy()
clip(spinner, mask([(110, 480), (178, 480), (178, 555), (110, 555)]))
plane.alpha_composite(blades)
plane.alpha_composite(spinner)

# ---- rounded tile: sky with a raised bevel, as on the current icon
box = [v*S for v in (100, 100, 924, 924)]
tm = Image.new('L', (N, N), 0)
ImageDraw.Draw(tm).rounded_rectangle(box, radius=186*S, fill=255)
sky = Image.open(HERE / 'Clouds & Sky 26.jpg').convert('RGB')
sky = sky.crop((220, 30, 1000, 810)).resize((824*S, 824*S), Image.LANCZOS)
sky = ImageEnhance.Color(ImageEnhance.Brightness(sky).enhance(1.16)).enhance(1.15)
tile = layer()
tile.paste(sky, (100*S, 100*S))
tile.putalpha(tm)

inner = Image.new('L', (N, N), 0)
ImageDraw.Draw(inner).rounded_rectangle([box[0] + 22*S, box[1] + 22*S, box[2] - 22*S, box[3] - 22*S],
                                        radius=166*S, fill=255)
rim = ImageChops.subtract(tm, inner).filter(ImageFilter.GaussianBlur(2*S))
for offset, color, strength in ((14, (255, 255, 255), 0.85), (-14, (30, 44, 80), 0.55)):
    edge_band = ImageChops.subtract(tm, ImageChops.offset(tm, offset*S, offset*S))
    edge_band = edge_band.filter(ImageFilter.GaussianBlur(5*S)).point(lambda v: min(255, v*2))
    side = ImageChops.multiply(rim, edge_band)
    bevel = layer(color + (0,))
    bevel.putalpha(side.point(lambda v: int(v*strength)))
    clip(bevel, tm)
    tile.alpha_composite(bevel)

icon = layer()
icon.alpha_composite(shadow(tm, 0, 12, 14, 0.38))
icon.alpha_composite(tile)
icon.alpha_composite(shadow(plane.getchannel('A'), 10, 16, 12, 0.35))
icon.alpha_composite(plane)

def sized(n): return icon.resize((n, n), Image.LANCZOS)
sized(1024).save(HERE / 'Icon1024x1024.png')
sized(128).save(HERE / 'Icon128x128.png')
sized(64).save(ROOT / 'resources' / 'images' / 'Icon64x64.png')
with tempfile.TemporaryDirectory() as tmp:       # iconutil (macOS) writes every size
    iconset = Path(tmp) / 'AeroLS.iconset'
    iconset.mkdir()
    for n in (16, 32, 128, 256, 512):
        sized(n).save(iconset / f'icon_{n}x{n}.png')
        sized(2*n).save(iconset / f'icon_{n}x{n}@2x.png')
    subprocess.run(['iconutil', '-c', 'icns', str(iconset),
                    '-o', str(ROOT / 'resources_macosx' / 'AeroLS.icns')], check=True)
