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

## Open: for the author to decide

- **No unsaved changes prompt** on close, quit or open.
- **A surface in the plane of symmetry** (a single fin on the centerline) of a half
  model can't be analyzed: its mirror image coincides with it. It gave NaN before and
  is now reported as singular geometry.
- **Span from the root and tip Y locations** (`bfn_yrle_ytle`) ignores dihedral, unlike
  the other span relations.
- Geometry and references can be edited while an analysis is running.
- References are changed as they are typed; the dialog has no Cancel.
- Table views show at most 4 decimals, so small derivatives appear as zero.
- Unused classes in the bundled library could be removed.

## Fixed: in the bundled library

- `LinAlg.gesl`, transpose branch: the last row swap and elimination were skipped.
- `LinAlg.gefa` reported success for a zero pivot in column 0. It now returns the column
  number counting from 1, so 0 always means success.

Tests are in `test/LinAlgTest.java`. The solver only uses the non-transposed solve, so
results are unchanged.
