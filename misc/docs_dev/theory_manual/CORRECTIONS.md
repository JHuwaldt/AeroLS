# Corrections to the AeroLS Theory Manual (2002, v1.0.0 to v1.3.0)

"Code" says whether the Java sources **as they stood before the 1.3.0 fixes** already did what the new
text says. All "No" items had been fixed in `src/` when this file was written (24 December 2026),
going by a reading of the sources; they were not compiled or run as part of this work.

Notation: `n` = unit normal used in the flow analysis, `dX = X - X_CG` (same for Y, Z),
`dXp = Xp - X_CG` with `(Xp,Yp,Zp)` the panel control point.

## Front matter

| Item | Original | New | Reason |
|---|---|---|---|
| Version | 1.0.0 | 1.3.0 | This release |
| Date | December 21, 2002 | adds "Revised December 2026" | |
| Copyright | 2002 | 2002, 2026 | |
| License | GPL v2 or later, FSF postal address | GPL v3 or later, gnu.org/licenses | Relicensed |
| Web address | homepage.mac.com/... | https://github.com/JHuwaldt/AeroLS | Moved |

## Equations

### Section 2 (compared with `GeomPanel.java`, `VLGeometry.java`)

| Eq. | Original | New | Reason | Code |
|---|---|---|---|---|
| 2.2 (used twice) | two equations numbered 2.2 | 2.2a (average point), 2.2b (delta) | Unique numbers; 2.3 onward unchanged | n/a |
| 2.2b | `delta = abs(n . (xbar - x1))` | `delta = n . (xbar - x1)` (signed) | With the absolute value, 2.3 moves the corners the wrong way when the dot product is negative, and they do not lie in one plane | Yes |
| 2.6 | `xi_k = t1 . (xbar - x'_k)` | `xi_k = t1 . (x'_k - xbar)` | Sign reversed | Yes |
| 2.7 | `eta_k = t2 . (xbar - x'_k)` | `eta_k = t2 . (x'_k - xbar)` | Sign reversed | Yes |
| 2.13 | `A = 1/2 (xi'3 - xi'1)(eta'2 - eta'4)` | `A = 1/2 (xi'3 - xi'1)(eta'4 - eta'2)` | With `t2 = n x t1`, eta2 < 0 < eta4, so the original area is negative (code: `-0.5*xi3m1*eta2m4`) | Yes |

2.1, 2.3, 2.4, 2.5 and 2.8 to 2.12 were checked and are unchanged (2.8 matches the code because eta1 = eta3).

### Section 3 (freestream direction)

| Eq. | Original | New | Reason | Code |
|---|---|---|---|---|
| 3.6 | `V (cos a cos b, -cos a sin b, sin a)` | `V (cos a cos b, -sin b, sin a cos b)` | Matches `AeroCoefficients` (the wind-axis drag direction); the original is not a unit vector when a and b are both non-zero | No |
| 3.7, 3.8 | `cos a cos b nx - cos a sin b ny + sin a nz` | `cos a cos b nx - sin b ny + sin a cos b nz` | As above | No |
| 3.10 | same as 3.7 | same as new 3.7 | As above | No |

No difference at zero sideslip.

### Section 4 (compared with `VLDownwash.java`)

| Eq. | Original | New | Reason | Code |
|---|---|---|---|---|
| 4.4a-d | helper relations numbered 4.4a-d, followed by another 4.4 | helpers are 4.3a-d; the segment formula stays 4.4 | 4.4 was used twice; the text refers to the segment formula | n/a |
| 4.4 | scalar `V = Gamma_n ... = C Gamma` | vector `V = ... = C Gamma_n` | Right-hand side is a vector | Yes |
| 4.5c | `r1 = C - B` | `r2 = C - B` | Label typo | Yes |
| 4.6c | `r1 = C - A` | `r2 = C - A` | Label typo | Yes |
| 4.7c | `r1 = C - D` | `r2 = C - D` | Label typo | Yes |
| 4.8c | `r1 = C - E` | `r2 = C - E` | Label typo | Yes |

4.1 to 4.3 and 4.9 to 4.13 were checked and are unchanged.

### Section 5 (compared with `VLAnalysis.java`, `AeroCoefficients.java`)

| Eq. | Original | New | Reason | Code |
|---|---|---|---|---|
| 5.2 | `{G} = V [W]^-1 {aN0}` | adds `= V {g}`, `[W]{g} = {aN0}` | Defines the solved unknown | n/a |
| 5.3 | `[W]{LN} = 2q [b]{aN0}` | `{LN} = 2q [b]{g} = 2q [b][W]^-1 {aN0}` | `[b]` does not commute with `[W]`; original is wrong for unequal spans | No |
| 5.4 | `[W]{CLN} = (2/S)[b]{aN0}` | `[W]{g} = {aN0}`, then `{CLN} = (2/S)[b]{g}` | Span multiplies the circulation after the solve | No |
| 5.6 | `(2/S) sum [W]^-1 [b]{aN}{nz}` | `(2/S) sum b_n ([W]^-1 {aN})_n nz_n` | Same order error | No |
| 5.18 | `CD_SA = CD cos b - CY sin b` | `CD_SA = CD cos b + CY sin b` | Wind-to-stability rotation sign | Yes |
| 5.19 | `CY_SA = CY cos b + CD sin b` | `CY_SA = CY cos b - CD sin b` | Same | Yes |
| 5.20 | `M = -sum dX Fz` | `M = sum (dZ Fx - dX Fz)` | Z moment arm of the axial force was missing | No |
| 5.21 | `CMb = -(2/c) sum nz dX CLN` | `CMb = (2/c) sum (nx dZ - nz dX) CLN` | Same | No |
| 5.24 | `Clb = 2 sum (ny dZ - nz dY) CLN` | `Clb = (2/b) sum (...) CLN` | Missing 1/bref | Yes |
| 5.25 | `N = -sum dX Fy` | `N = sum (dY Fx - dX Fy)` | Y moment arm of the axial force was missing | No |
| 5.26 | `Cnb = -2 sum ny dX CLN` | `Cnb = (2/b) sum (nx dY - ny dX) CLN` | Missing 1/bref and dY term | 1/bref yes, dY term no |
| 5.30 | `CM_SA = CM cos b - Cl (b/c) sin b` | `CM_SA = CM cos b + Cl (b/c) sin b` | Wind-to-stability rotation sign | Yes |
| 5.31 | `Cl_SA = CM (c/b) sin b + Cl cos b` | `Cl_SA = Cl cos b - CM (c/b) sin b` | Same | Yes |

5.1, 5.5, 5.7 to 5.17, 5.22, 5.23, 5.27 to 5.29 and 5.32 were checked and are unchanged.

### Section 6

| Eq. | Original | New | Reason | Code |
|---|---|---|---|---|
| 6.3 | `[W]{dCLN/da} = (2/S)[b]{daN0/da}` | `[W]{dg/da} = {daN0/da}`, `{dCLN/da} = (2/S)[b]{dg/da}` | Span after solve | No |
| 6.4 | `-sin a cos b nx + sin a sin b ny + cos a nz` | `-sin a cos b nx + cos a cos b nz` | Derivative of the corrected 3.10 | No |
| 6.7 | as 6.3, for beta | as 6.3, for beta | Span after solve | No |
| 6.8 | `-cos a sin b nx - cos a cos b ny + 0 nz` | `-cos a sin b nx - cos b ny - sin a sin b nz` | Derivative of the corrected 3.10 | No |

The program evaluates 6.4 and 6.8 only at a = b = 0, where old and new agree, so the change of
freestream direction does not alter any reported stability derivative.

### Section 7 (rate terms)

All rate terms are now written at the **panel control point** (3/4 chord); moment arms stay at the
1/4 chord of the panel MGC. The original did not say which point it used; the old code used the MGC
1/4 chord (**Code: No**).

| Eq. | Original | New | Reason | Code |
|---|---|---|---|---|
| 7.3 | `{X - X_CG} Q/V` | `{Xp - X_CG} Q/V` | Control point | No |
| 7.4-7.6, 7.11 | `dX nz` | `dXp nz - dZp nx` | Rigid-body kinematics: a panel above or below the CG sees an X velocity change | No |
| 7.10 | span inside the solve | solve for g, then multiply by span | As 5.4 | No |
| 7.14 | `{beta_R} = -{sqrt(dX^2+dY^2)} R/V` | `{beta_R} = {sqrt(dXp^2+dYp^2)} R/V`, described as a magnitude, with components given in the text | A square root cannot carry the sign of a flow angle | n/a |
| 7.15-7.17, 7.22 | `-(dX ny + dY nx)` | `dXp ny - dYp nx` | See below | No |
| 7.21 | span inside the solve | span after the solve | As 5.4 | No |
| 7.25-7.27, 7.32 | `dY nz - dZ ny` | `dYp nz - dZp ny` | Signs verified correct; only the point changes | point: No |
| 7.31 | span inside the solve | span after the solve | As 5.4 | No |

**Yaw-rate sign.** For nose-right yaw rate R, `omega = -R k`. The flow relative to a point moves at
`-(omega x d) = R(-dY, +dX, 0)`, so `aN = (R/V)(ny dX - nx dY)`. Compared with the original, the
sign of the `dX ny` term (the dominant one, e.g. a fin) is reversed; the sign of the `dY nx` term
is unchanged. With the old sign a fin aft of the CG gives positive Cnr (anti-damping).
The pitch and roll signs follow the same way from `omega = Q j` and `omega = -P i`.

## Additions to the text

- Section 2: corner numbering; a paragraph saying that the analysis normal is the negative of 2.1
  (`VLGeometry` negates the library normal) and how mirrored normals are formed.
- Figure 2.2 caption: the element is seen from the side opposite to n of 2.1 (eta points down the page).
- Section 3: control point location (3/4 chord, mid-panel).
- Section 4: handling of points on a vortex line and the bound-vortex tolerance (`cref/20`, since reduced to `cref * 1e-6`); location
  of the far wake point F. The original said 100 times the largest Y coordinate (used as an X
  coordinate); the code now uses `Xmax + 100 max(2|Y|max, Xmax - Xmin, Zmax - Zmin, cref)`.
- Section 5: `[b]` is a diagonal *matrix* (the original said "diagonal vector"), how the span is
  measured, the moment reference point and load application point, and that the half-model moment
  forms need `Y_CG = 0` (otherwise the full model is analyzed).
- Section 5: panels in the plane of symmetry (a single center-line vertical tail) have no mirror
  image and are counted once. The original program could not analyze them.
- Section 6: AeroLS reports `CN_alpha` as the lift curve slope, neglecting `-CA` in `dCL/da`.
- Section 7: rotation changes only the normal-flow boundary condition; the change of local speed in
  the load formula is neglected.
- New Section 8: Prandtl-Glauert scaling, equations 8.1 to 8.3 (the original omitted it).

## Wording and typos

- "it's documentation" to "its documentation"; "who's" to "whose"; "it's own length" to "its own length".
- "straight forward" to "straightforward"; "are the equal" to "are equal"; "Reference 1 and 2" to
  "References 1 and 2"; "Classical VLM's" to "classical VLMs"; stray comma after "AeroLS," removed.
- Section 4: "segment AB in Figure 4.4" to "Figure 4.2" (there is no Figure 4.4).
- Section 5 introductions to 5.20 and 5.25 reworded for the added terms; the text after 5.4 reworded.
- Section 6: "derivatives as the lateral-directional forces" to "derivatives as for the ...".
- Section 7.2: "phenomena is similar ... is the in the X-Y plane" to "phenomenon ... is in the X-Y plane";
  "R = yaw rate" now says "positive nose right".
- Reference 4: "AerodynamicWing" to "Aerodynamic Wing".

## Figures

- All redrawn as SVG with live text; 2.1 and 2.2 traced by eye from the bitmaps.
- Labels that were clipped in the original PDF ("Trailing Vorte", "Control Poin") are complete.
- Jagged angle arcs in Figure 4.1 replaced by smooth curves.
- The equations above Figure 7.1 are now typeset in the text; those inside Figure 7.2 remain in the figure.
- Figures 7.1 and 7.2 keep the original labels c-bar/2 and b/2 although the text calls these cref/2 and bref/2.
