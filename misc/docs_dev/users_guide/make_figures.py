#!/usr/bin/env python3
"""Draw figures/fig3_2.svg and fig3_3.svg.  Only needed if they are to be regenerated;
the SVG files can also be edited with Inkscape."""
import math
import os

FIG = os.path.join(os.path.dirname(os.path.abspath(__file__)), "figures")
FONT = "font-family='Helvetica' font-size='11'"


def svg(name, width, height, body):
    with open(os.path.join(FIG, name), "w") as f:
        f.write("<?xml version='1.0' encoding='UTF-8'?>\n"
                f"<svg xmlns='http://www.w3.org/2000/svg' width='{width}pt' height='{height}pt' "
                f"viewBox='0 0 {width} {height}'>\n"
                "<defs><marker id='a' viewBox='0 0 10 10' refX='9' refY='5' markerWidth='8' "
                "markerHeight='8' orient='auto'><path d='M0,1 L10,5 L0,9 z'/></marker></defs>\n"
                + "\n".join(body) + "\n</svg>\n")


def line(x1, y1, x2, y2, width=0.7, arrow=False):
    end = " marker-end='url(#a)'" if arrow else ""
    return (f"<line x1='{x1:.2f}' y1='{y1:.2f}' x2='{x2:.2f}' y2='{y2:.2f}' "
            f"stroke='black' stroke-width='{width}'{end}/>")


def text(x, y, s, anchor="start"):
    return f"<text x='{x:.1f}' y='{y:.1f}' {FONT} text-anchor='{anchor}'>{s}</text>"


def point_ordering():
    """A wing made of two networks, showing the order of the points."""
    # (spanwise station, leading edge, trailing edge)
    nets = [((50, 50, 160), (185, 110, 175)), ((185, 110, 175), (260, 170, 210))]
    ncols = [6, 3]
    # A typical panel, shaded first so that the grid lines are drawn over it
    body = ["<polygon points='140,110 162.5,118.125 162.5,136.25 140,130' fill='#d9d9d9'/>"]
    for ((y0, le0, te0), (y1, le1, te1)), n in zip(nets, ncols):
        def pt(s, c):
            le = le0 + (le1 - le0) * s
            te = te0 + (te1 - te0) * s
            return y0 + (y1 - y0) * s, le + (te - le) * c
        for j in range(n + 1):
            body.append(line(*pt(j / n, 0), *pt(j / n, 1), width=2.5 if j in (0, n) else 0.7))
        for i in range(5):
            body.append(line(*pt(0, i / 4), *pt(1, i / 4), width=2.5 if i in (0, 4) else 0.7))
    # Axes
    body += [line(50, 30, 290, 30, arrow=True), line(50, 30, 50, 220, arrow=True),
             text(294, 34, "Y"), text(46, 232, "X"), text(36, 28, "Z"),
             "<circle cx='50' cy='30' r='2.5'/>"]
    # The first point, and the points that start row 3 and column 3
    for x, y in ((50, 50), (50, 105), (95, 70)):
        body.append(f"<circle cx='{x}' cy='{y}' r='3'/>")
    body += [line(96, 14, 53, 47, arrow=True), text(98, 14, "Column #1"),
             line(150, 24, 98, 67, arrow=True), text(152, 24, "Column #3"),
             line(16, 50, 46, 50, arrow=True), text(2, 44, "Row #1"),
             line(16, 100, 47, 105, arrow=True), text(2, 96, "Row #3"),
             "<rect x='80' y='114' width='60' height='13' fill='white'/>",
             "<rect x='193' y='166' width='62' height='13' fill='white'/>",
             text(83, 124, "Network #1"), text(196, 176, "Network #2"),
             line(198, 84, 154, 121, arrow=True),
             text(200, 76, "Typical"), text(200, 88, "Panel")]
    svg("fig3_2.svg", 310, 240, body)


def distribution(n, kind):
    """The panel edge positions, as computed by NewWingSegDialog.createDistribution."""
    t = [i / (n - 1) for i in range(n)]
    if kind == "1 - Cosine":
        return [1 - math.cos(x * math.pi / 2) for x in t]
    if kind == "Sine":
        return [math.sin(x * math.pi / 2) for x in t]
    if kind == "Arc Cosine":
        return [1 - math.acos(x) / math.pi * 2 for x in t]
    return t


def distributions():
    body = []
    n = 9
    for k, kind in enumerate(["Linear", "1 - Cosine", "Sine", "Arc Cosine"]):
        x0, y0, w, h = 20 + 105 * k, 24, 70, 130
        body.append(text(x0 + w / 2, 14, kind, "middle"))
        for d in distribution(n, kind):
            body.append(line(x0, y0 + d * h, x0 + w, y0 + d * h))
        for j in range(5):
            body.append(line(x0 + w * j / 4, y0, x0 + w * j / 4, y0 + h))
        body += [text(x0 + w / 2, y0 + h + 14, "Top View", "middle")]
    body += [line(9, 24, 9, 74, arrow=True), text(2, 88, "LE to TE").replace("<text", "<text transform='rotate(-90 9 116)'")
             .replace("x='2.0' y='88.0'", "x='9' y='119'")]
    svg("fig3_3.svg", 430, 175, body)


point_ordering()
distributions()
