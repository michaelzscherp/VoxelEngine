#!/usr/bin/env python3
"""Generates the block textures in res/ (16 x 16 pixel tiles, seamless).

    python3 tools/make_textures.py

res/blockAtlas.png (32 x 32) holds the textures of a grass block:
    top left: side (dirt with a grass fringe)   top right: bottom (dirt)
    bottom left: top (grass)                    bottom right: unused (white)
res/dirt.png (16 x 16) is the plain dirt block below the surface.
Requires Pillow.
"""
import random
from pathlib import Path

from PIL import Image

TILE = 16

# Palettes, dark to light.
DIRT = [(84, 58, 38), (101, 70, 45), (115, 81, 52), (128, 92, 60)]
PEBBLE = [(150, 128, 98), (171, 150, 118)]
GRASS = [(62, 112, 38), (74, 128, 44), (86, 142, 50), (101, 156, 60)]


def noise_field(rng, size, cells):
    """Smooth, tileable value noise: random values on a coarse wrapped grid, bilinearly interpolated."""
    grid = [[rng.random() for _ in range(cells)] for _ in range(cells)]
    field = []
    for y in range(size):
        row = []
        for x in range(size):
            gx, gy = x * cells / size, y * cells / size
            x0, y0 = int(gx), int(gy)
            fx, fy = gx - x0, gy - y0
            x1, y1 = (x0 + 1) % cells, (y0 + 1) % cells
            top = grid[y0][x0] * (1 - fx) + grid[y0][x1] * fx
            bottom = grid[y1][x0] * (1 - fx) + grid[y1][x1] * fx
            row.append(top * (1 - fy) + bottom * fy)
        field.append(row)
    return field


def shade(rng, palette, base):
    """Picks a palette entry around a noise value, with per-pixel jitter for the pixel-art look."""
    index = round(base * (len(palette) - 1) + rng.uniform(-0.9, 0.9))
    return palette[max(0, min(len(palette) - 1, index))]


def dirt_tile(rng):
    field = noise_field(rng, TILE, 4)
    tile = [[shade(rng, DIRT, field[y][x]) for x in range(TILE)] for y in range(TILE)]
    # A few small pebbles: single pixels or two-pixel pairs.
    for _ in range(7):
        x, y = rng.randrange(TILE), rng.randrange(TILE)
        tile[y][x] = rng.choice(PEBBLE)
        if rng.random() < 0.5:
            tile[y][(x + 1) % TILE] = PEBBLE[0]
    return tile


def grass_tile(rng):
    field = noise_field(rng, TILE, 4)
    tile = [[shade(rng, GRASS, field[y][x]) for x in range(TILE)] for y in range(TILE)]
    # Lighter blades.
    for _ in range(10):
        tile[rng.randrange(TILE)][rng.randrange(TILE)] = GRASS[-1]
    return tile


def side_tile(rng, dirt, grass):
    tile = [row[:] for row in dirt]
    depth = 2
    for x in range(TILE):
        # Fringe depth walks randomly between 2 and 5 pixels, with a few longer strands.
        depth = max(2, min(5, depth + rng.choice((-1, 0, 0, 1))))
        strand = depth + (rng.randrange(1, 3) if rng.random() < 0.15 else 0)
        for y in range(strand):
            tile[y][x] = grass[y][x] if y < strand - 1 else GRASS[0]
    return tile


def paste(image, tile, ox, oy):
    for y, row in enumerate(tile):
        for x, colour in enumerate(row):
            image.putpixel((ox + x, oy + y), colour + (255,))


def main():
    rng = random.Random(2016)
    res = Path(__file__).resolve().parent.parent / "res"

    dirt, bottom, grass = dirt_tile(rng), dirt_tile(rng), grass_tile(rng)
    atlas = Image.new("RGBA", (2 * TILE, 2 * TILE), (255, 255, 255, 255))
    paste(atlas, side_tile(rng, dirt, grass), 0, 0)
    paste(atlas, bottom, TILE, 0)
    paste(atlas, grass, 0, TILE)
    atlas.save(res / "blockAtlas.png")

    plain = Image.new("RGBA", (TILE, TILE))
    paste(plain, dirt_tile(rng), 0, 0)
    plain.save(res / "dirt.png")


if __name__ == "__main__":
    main()
