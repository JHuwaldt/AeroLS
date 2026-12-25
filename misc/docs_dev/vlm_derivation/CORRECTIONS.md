# Corrections to the Classical VLM Derivation

Changes from the original `Classic VLM Derivation.pdf` (removed; see the git history). The derivation is of the classical, linearized
method, so most of these have no counterpart in the Java sources.

## Same corrections as the Theory Manual

| Eq. | Original | New |
|---|---|---|
| 8 | `V (cos a cos b, -cos a sin b, sin a)` | `V (cos a cos b, -sin b, sin a cos b)` |
| 9 | follows the old 8 | follows the new 8 |
| 32, 33, 35, 52, 56, 63 (now 67) | `[b]` inside the solve: `[W]{L} = [b]{a}` | solve `[W]{g} = {a}`, then multiply by `[b]` |
| 56-60 (now 60-64) | rate terms at an unspecified point `X` | at the control point `Xp` |

## Other errors

| Eq. | Original | New | Reason |
|---|---|---|---|
| 20 | scalar `V` | vector `V` | The right side is a vector |
| 21-23 | unnumbered; second `r1` | numbered; `r2` | Label typo |
| 24 | `[1 - (x-x1)/R]` | `[1 + (x-x1)/R]` | Wrong sign |
| 25 | positive | negative | Leading minus sign missing |
| 24, 25 | `-` between the squares, in the denominator and in `R` | `+` | `R` and the distance from the filament are Euclidean |
| 47 | `+sin g dZ - cos g dY`, factor 2 | `-(sin g dZ + cos g dY)`, factor `2/bref` | Sign of `ny`; missing `1/bref` |
| 49 | `-2 sum sin g dX` | `(2/bref) sum sin g dX` | Sign of `ny`; missing `1/bref` |
| 57 (now 61) | `[X - Xcg]{nz} Q` | `... Q/V` | Missing `1/V` |

24, 25, the signs in 9, the moment and anti-symmetric half-model forms and the wind-axis forces
(41-43) were checked numerically.

## Numbering

The original used 53 to 56 twice, in part. Equations 1 to 56 keep their numbers, the second 53
is now 57, and the original 54 to 64 of the rotary section are now 58 to 68.

## Not carried over from the Theory Manual

- The `Z` and `Y` moment arms of the axial force, and the `nx` term of the pitch rate, are zero
  here because this method takes `CA = 0` and `nx = 0`. A sentence says so.
- There are no yaw or roll rate sections in the original, and none were added.

## Text and figures

- Added: an opening paragraph saying how this differs from AeroLS; the direction of the
  segments `DA` and `BE`; the condition that 24 and 25 are for filaments parallel to `X`;
  that the half-model moments need `Ycg = 0`; that `{g}` is not the dihedral angle.
- The original cites References 1 and 4 but has no reference list. The two entries are
  **inferred**: Bertin and Smith for the semi-infinite filament, Melin for the finite one.
  They are numbered 1 and 2.
- Typos: "piece if data", "VML", "15 time", "anit-symmetry", "diagonal vector".
- Figures 2, 3 and 6 are the Theory Manual's figures 3.1, 4.1 and 7.1, used from its folder.
- Figures 1 and 4 are redrawn from `Normal Vector Def.cwk.pdf` and `Horseshoe Vortex.cwk.pdf` (also removed).
- Figure 5 is clipped in the original PDF. It is **reconstructed** from the visible parts and
  the text as three views; the labels `E (X4n, Y4n, Z4n)` are new.
