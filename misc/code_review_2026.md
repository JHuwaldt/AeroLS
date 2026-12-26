# AeroLS code review, December 2026

## Fixed: solver (one commit each, each with a test)

| Problem | Effect |
|---|---|
| Panel span applied before the solve instead of after | Wrong loads with unequal panel spans (VL0 Example 3 CL_alpha 6% high) |
| Yaw rate sidewash had the wrong sign | An aft fin gave positive (undamping) Cnr |
| No singularity checks | NaN tables without warning |
| Wake length was 100 x max Y | Port side half model: lift slope 8.15 instead of 4.35 |
| Control point setting ignored | No effect from C.P. |
| Sideslip defined two ways | Cases with both alpha and beta |
| Rate derivatives evaluated at the quarter chord | All p, q, r derivatives |
| Missing moment arm terms | CM, Cn and pitch rate with camber or incidence |
| Ymrc ignored in symmetric cases | Lateral results forced to zero |
| Dihedral from tip height used atan instead of asin | 26.6 instead of 30 degrees |

A surface in the plane of symmetry (a single fin on the centerline) could not be analyzed,
because its mirror image coincides with it. It gave NaN, and later a singular geometry
error. Such a surface is now counted once. Tests are in `test/CenterlineTest.java`.

## Fixed: files and GUI

- Save overwrote imported `.vl0` and `.ggp` files with XML.
- A failed export over a write protected file deleted it.
- Imported files kept the previous model's moment reference point.
- Stale component list after opening a file into a window.
- VL0 parsing: repeated spaces, locale, early end of file.
- Double dot in default file names.
- Exceptions: empty selections, zoom in at 1/1, zero panel counts, test condition rows.
- Zero reference values not reported; results windows created off the event thread.
- Table edits rounded to single precision.
- No unsaved changes prompt on close, quit or open (added after the review).
- New Wing Segment dialog calculated no parameters (also true of 1.2.2c), and opened too
  small to show the panel counts (both found after the review).
- Span from the root and tip leading edges ignored dihedral (now uses Y and Z, or Y and
  dihedral).
- Taper from the leading edge and quarter chord sweeps used the full wing formula with a
  segment aspect ratio (0.71 instead of 0.5). Added AR and taper from the trailing edge sweep.
- Added the tip chord from the span, root chord and any two sweep angles.
- The references dialog changed values as they were typed; it now has a Cancel button.
- Table views showed small values as zero; they now show significant digits.
- Removed 32 classes of the bundled library that nothing referenced.

## Open: for the author to decide

- Geometry and references can be edited while an analysis is running.

## Fixed: in the bundled library

- `LinAlg.gesl`, transpose branch: the last row swap and elimination were skipped.
- `LinAlg.gefa` reported success for a zero pivot in column 0. It now returns the column
  number counting from 1, so 0 always means success.

Tests are in `test/LinAlgTest.java`. The solver only uses the non-transposed solve, so
results are unchanged.
