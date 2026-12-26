# VL0 validation models

Each `.vl0` file here has a `.csv` file of results for the same geometry from VL0, Gary
Letsinger's vortex lattice programs (Boeing, 1987-89), which AeroLS is similar to in capabilities.
`test/VL0ValidationTest.java` compares AeroLS with these files.

## Using a model

Open a `.vl0` file in AeroLS and choose its units. The file does not hold a moment
reference point, so set Xmrc and Zmrc (Ymrc = 0) from the table with the reference
dialog, then set the test conditions.

| Model | Units | Xmrc | Zmrc | Mach | What it is |
|---|---|---|---|---|---|
| `swept_wing` | meters | 1.5 | 0 | 0 | 45 deg swept, aspect ratio 5 wing from Bertin & Smith, 4 x 1 panels per side |
| `wing_tail` | meters | 1.1977 | 0 | 0, 0.6 | Tapered swept wing with a separate tail 1 m above it |
| `boeing_wing` | inches | 1528.32 | 199.8 | 0, 0.6 | Letsinger's example wing, 170 panels per side |
| `vl0_example3` | feet | 7.899 | 1.32 | 0, 0.3, 0.6, 0.8 | The `VL0_Example_3` configuration, coarsely paneled |
| `vl0_example3_refined` | feet | 7.899 | 1.32 | 0, 0.3, 0.6, 0.8 | The same shape with 280 panels per side instead of 20, mostly at the tip |

## Reading the `.csv` files

One row per Mach number. Column names end in the unit: `_per_deg` must be multiplied by
57.2958 to compare with AeroLS, which works per radian. `Xac_cbar` is the aerodynamic
center as a fraction of cref from the leading edge of cref, negative aft; the X location
of that leading edge is the third number in the `.vl0` file. AeroLS gives Xac as an X
location in meters.

`CL_drag`, `CD_drag`, `full_*` and `*delta*` columns are not compared. Do not use
`CD_drag`: VL0's induced drag method fails with more than one chordwise row of panels.
`full_*` values come from both sides paneled; their CD omits leading edge suction.

## How the two codes compare

The two codes differ in two ways:

* AeroLS puts each control point at mid-span of its panel. VL0 puts it at the spanwise
  centroid of the panel area, which differs on tapered panels.
* AeroLS takes the flow due to rotation rates at the control points. VL0 takes it at the
  panel quarter chord.

The test therefore checks only what should agree. It does not compare the pitch and yaw rate
derivatives, or `vl0_example3`, whose coarsely paneled pointed tips make the control point
positions matter. Refining the mesh (`vl0_example3_refined`) brings the two codes much
closer. They still differ most in the sideslip derivatives, because the strip at the pointed
tip is a triangle however fine the mesh is.

`Examples/VL0_Example_3/VL0 Example3 Refined.alsx` is the same refined model in the AeroLS
format.

| Model | Checked | Allowed difference |
|---|---|---|
| `swept_wing` | CL_alpha, Xac, sideslip and roll rate derivatives | 0.1% (untapered panels) |
| `wing_tail`, `boeing_wing` | CL_alpha, Xac and sideslip derivatives | 1% |
| `vl0_example3_refined` | CL_alpha and Xac; sideslip derivatives | 2%; 7% |
| `vl0_example3` | nothing; kept for reference | |

## Effect of the mesh

CL_alpha of `vl0_example3` at Mach 0, refining the strips:

| Spanwise strips | Control points at area centroid (VL0) | At mid-span (AeroLS) |
|---|---|---|
| as shipped | 3.306 | 2.952 |
| x 2 | 3.097 | 2.895 |
| x 4 | 2.983 | 2.887 |
| x 8 | 2.924 | 2.915 |
