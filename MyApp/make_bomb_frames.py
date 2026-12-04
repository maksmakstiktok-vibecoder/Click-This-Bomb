#!/usr/bin/env python3
"""Split BombAnim.png into its 5 separate animation frames."""
import sys

from crop_logo import read_png, write_png

# Bounds of the 5 opaque regions, in reading order (left-to-right, top-to-bottom).
FRAMES = [
    (0, 0, 406, 364),
    (416, 0, 818, 365),
    (848, 0, 1246, 372),
    (0, 383, 400, 777),
    (401, 390, 798, 743),
]


def main():
    src, out_dir = sys.argv[1], sys.argv[2]
    width, height, source_rows = read_png(src)

    for index, (x0, y0, x1, y1) in enumerate(FRAMES, 1):
        assert x1 <= width and y1 <= height, "frame outside sprite sheet"
        rows = [row[x0 * 4:x1 * 4] for row in source_rows[y0:y1]]
        path = "%s/bomb_frame_%d.png" % (out_dir.rstrip("/"), index)
        w, h = write_png(path, rows)
        print("%s: %dx%d" % (path, w, h))


if __name__ == "__main__":
    main()
