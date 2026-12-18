"""Builds the Hearth & Wool textures from the design sprites.

Usage: python3 tools/make_textures.py <design textures dir> <assets/hearthandwool dir>

- Drinks, mug, fur lining, fur boots and the Warmth icon are copied as drawn.
- Wool clothing is split into a dyeable grayscale layer and an untinted overlay (cream
  bands, navy pattern), like vanilla leather. The grayscale is scaled so that the default
  tint WOOL_RED gives back the drawn red.
- Worn armor layers (64x32) are drawn here from scratch.
"""
import os
import shutil
import sys
from PIL import Image

WOOL_RED = (220, 76, 72)
# Untinted colors in the design sprites: cream and navy.
OVERLAY = {(240, 232, 216), (200, 190, 172), (40, 50, 90), (66, 80, 130)}


def gray_for(rgb):
    g = min(255, round(rgb[0] * 255 / WOOL_RED[0]))
    return (g, g, g, 255)


def split_dyeable(src):
    im = Image.open(src).convert('RGBA')
    base = Image.new('RGBA', im.size, (0, 0, 0, 0))
    over = Image.new('RGBA', im.size, (0, 0, 0, 0))
    for y in range(im.height):
        for x in range(im.width):
            p = im.getpixel((x, y))
            if p[3] == 0:
                continue
            if p[:3] in OVERLAY:
                over.putpixel((x, y), p)
            base.putpixel((x, y), gray_for(p[:3]) if p[:3] not in OVERLAY else (255, 255, 255, 255))
    return base, over


# --- worn layers -----------------------------------------------------------------------
O, D, M, L, H = (gray_for(c) for c in [(70, 20, 24), (130, 34, 38), (170, 48, 50), (206, 72, 68), (232, 112, 100)])
CREAM, CREAM2 = (240, 232, 216, 255), (200, 190, 172, 255)
NAVY, NAVY2 = (40, 50, 90, 255), (66, 80, 130, 255)
BROWN, BROWN2, BROWN3 = (122, 82, 50, 255), (96, 62, 38, 255), (70, 44, 28, 255)


def knit(x, y):
    # Columns of little V stitches.
    return L if (x + y // 2) % 2 == 0 else M


def box(u, v, w, h, d):
    """Face rectangles of a model cube in the usual 64x32 layout: name -> (x0, y0, x1, y1)."""
    return {
        'top': (u + d, v, u + d + w, v + d),
        'bottom': (u + d + w, v, u + d + 2 * w, v + d),
        'right': (u, v + d, u + d, v + d + h),
        'front': (u + d, v + d, u + d + w, v + d + h),
        'left': (u + d + w, v + d, u + 2 * d + w, v + d + h),
        'back': (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
    }


SIDES = ('right', 'front', 'left', 'back')
HEAD = box(0, 0, 8, 8, 8)
BODY = box(16, 16, 8, 12, 4)
ARM = box(40, 16, 4, 12, 4)
LEG = box(0, 16, 4, 12, 4)


def fill(im, rect, fn, rows=None):
    x0, y0, x1, y1 = rect
    for y in range(y0, y1):
        if rows is not None and (y - y0) not in rows:
            continue
        for x in range(x0, x1):
            c = fn(x, y, y - y0)
            if c:
                im.putpixel((x, y), c)


def worn_wool():
    base = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    over = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    # Beanie: crown on top, knit on the upper half of the sides, cream cuff band.
    fill(base, HEAD['top'], lambda x, y, r: knit(x, y))
    fill(over, HEAD['top'], lambda x, y, r: CREAM if 3 <= x - 8 <= 4 and 3 <= r <= 4 else None)
    for s in SIDES:
        fill(base, HEAD[s], lambda x, y, r: knit(x, y) if r < 3 else D, rows=range(0, 4))
        fill(over, HEAD[s], lambda x, y, r: (CREAM if x % 2 == 0 else CREAM2), rows=range(3, 4))
    # Sweater: knit body and arms, a navy and cream band across the chest, ribbed cuffs and hem.
    for part in (BODY, ARM):
        for name, rect in part.items():
            fill(base, rect, lambda x, y, r: knit(x, y))
        for s in SIDES:
            rect = part[s]
            fill(base, rect, lambda x, y, r: D if x % 2 == 0 else M, rows=range(10, 12))
            fill(over, rect, lambda x, y, r: (NAVY if r != 3 else (CREAM if x % 2 == 0 else NAVY2)), rows=range(2, 5))
    return base, over


def worn_trousers():
    base = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    for name, rect in LEG.items():
        fill(base, rect, lambda x, y, r: knit(x, y))
    for s in SIDES:
        fill(base, LEG[s], lambda x, y, r: D if x % 2 == 0 else M, rows=range(10, 12))
        fill(base, BODY[s], lambda x, y, r: knit(x, y) if r < 11 else D, rows=range(7, 12))
    fill(base, BODY['bottom'], lambda x, y, r: knit(x, y))
    return base


def worn_fur():
    im = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    for s in SIDES:
        def boot(x, y, r):
            if r == 6:
                return CREAM if x % 2 == 0 else CREAM2
            if r == 7:
                return CREAM2 if x % 2 == 0 else CREAM
            if r == 11:
                return BROWN3
            return BROWN if (x + y) % 3 else BROWN2
        fill(im, LEG[s], boot, rows=range(6, 12))
    fill(im, LEG['bottom'], lambda x, y, r: BROWN3)
    return im


def worn_scarf():
    im = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    for s in SIDES:
        fill(im, HEAD[s], lambda x, y, r: knit(x, y) if r == 6 else (D if x % 2 == 0 else M), rows=range(6, 8))
    x0, y0, x1, y1 = HEAD['bottom']
    for y in range(y0, y1):
        for x in range(x0, x1):
            if x in (x0, x1 - 1) or y in (y0, y1 - 1):
                im.putpixel((x, y), knit(x, y))
    return im


def main(src, out):
    item = os.path.join(out, 'textures/item')
    eq = os.path.join(out, 'textures/entity/equipment')
    for d in (item, os.path.join(out, 'textures/mob_effect'), eq + '/humanoid', eq + '/humanoid_leggings'):
        os.makedirs(d, exist_ok=True)
    for name in ['mug', 'mug_of_water', 'mug_of_hot_water', 'hot_cocoa', 'spiced_cider', 'pine_needle_tea',
                 'honey_milk', 'fur_boots', 'fur_lining']:
        shutil.copy(os.path.join(src, 'item', name + '.png'), os.path.join(item, name + '.png'))
    shutil.copy(os.path.join(src, 'mob_effect/warmth.png'), os.path.join(out, 'textures/mob_effect/warmth.png'))
    for name in ['knit_beanie', 'wool_sweater', 'wool_trousers', 'wool_scarf']:
        base, over = split_dyeable(os.path.join(src, 'item', name + '.png'))
        base.save(os.path.join(item, name + '.png'))
        over.save(os.path.join(item, name + '_overlay.png'))
    base, over = worn_wool()
    base.save(eq + '/humanoid/wool.png')
    over.save(eq + '/humanoid/wool_overlay.png')
    worn_trousers().save(eq + '/humanoid_leggings/wool.png')
    worn_fur().save(eq + '/humanoid/fur.png')
    worn_scarf().save(eq + '/humanoid/wool_scarf.png')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
