#!/bin/sh
# Export the SVG figures to PDF with Inkscape, then build the derivation with latexmk.
set -eu
cd "$(dirname "$0")"

INKSCAPE=$(command -v inkscape || true)
[ -n "$INKSCAPE" ] || INKSCAPE=/Applications/Graphics-Video/Inkscape.app/Contents/MacOS/inkscape
if [ ! -x "$INKSCAPE" ]; then
    echo "build.sh: inkscape not found (put it on PATH)" >&2
    exit 1
fi

command -v latexmk >/dev/null || PATH="$PATH:/Library/TeX/texbin"

for svg in figures/*.svg; do
    "$INKSCAPE" "$svg" --export-type=pdf --export-filename="${svg%.svg}.pdf"
done

latexmk -pdf -interaction=nonstopmode -halt-on-error Classic_VLM_Derivation.tex
