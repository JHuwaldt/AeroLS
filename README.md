<p align="center">
  <img src="misc/art/Icon1024x1024.png" alt="AeroLS icon" width="200" height="200">
</p>

# AeroLS

AeroLS is a Java desktop application that analyzes aerodynamic lifting surfaces with a vortex lattice method. It computes the forces, moments and stability derivatives of thin wings (planform and camber, no thickness) at small angles of attack and sideslip in subsonic, inviscid flow.

![AeroLS showing the VL0 Example 3 wing](misc/docs_dev/users_guide/figures/main_window.png)

AeroLS is meant for first-order estimates of how a wing, or a combination of wings, tails and canards, behaves: how much lift it makes, where its aerodynamic center is and how stable it is. It is intended for educational and entertainment purposes. It runs on macOS, Windows and Linux, and analyses typically take seconds.

## Features

**Geometry**

- Read AeroLS XML (`.alsx`), VL0 (`.vl0`) and GGP (`.ggp`) files. AeroLS saves in its XML format.
- Create trapezoidal, uncambered wing segments from parameters such as span, chords, sweep, dihedral and twist. The dialog calculates the other parameters where it can.
- Import camber and continuous dihedral changes as paneled geometry from XML or GGP files.
- View the configuration from the top, front and side. AeroLS can't edit existing geometry.

**Analysis**

- Sweep angle of attack at a list of Mach numbers (subsonic only), all at one sideslip angle.
- Account approximately for compressibility with a Prandtl-Glauert transformation.

**Results**

- Force and moment coefficients in body, wind and stability axes.
- Lift and pitching moment slopes, aerodynamic center, and derivatives due to sideslip and to pitch, yaw and roll rates.
- View the tables, look up interpolated values and plot them. Plots can be zoomed, printed, copied, and saved as PNG or SVG.
- Save tables as CSV, FDA or OTIS files.

## Getting started

Build and start the program (see [Building](#building)):

```bash
ant jar
```

```bash
java -jar jars/AeroLS.jar
```

Then open one of the models in [Examples](Examples), choose **Analysis > Test Conditions** to set the Mach numbers and angles of attack, and choose **Analysis > Analyze**.

## Method

AeroLS is a linear aerodynamics code. It models each surface as a lattice of quadrilateral panels carrying vortices, and solves for the flow that doesn't pass through the surface at each panel's control point. It assumes thin wings at small angles of attack and sideslip in steady, subsonic, inviscid, irrotational flow. It does not model thickness, viscous effects, leading edge suction, tip vortex roll-up, wake distortion or transonic effects, and it can't analyze bodies such as fuselages.

See the [Users Guide](docs/AeroLS%20Users%20Guide.pdf), the [Theory Manual](docs/AeroLS%20Theory%20Manual.pdf) and [README.txt](README.txt) for installation and the revision history.

**Results from version 1.3.0 differ from those of earlier versions**, because errors in the solution were corrected.

## Limitations

The geometry must be a half model of a configuration that is symmetric about the XZ plane. A surface in that plane, such as a single center-line vertical tail, is counted once; it can't be cambered or turned to the side.

## Building

You need Java 11 or later and [Apache Ant](https://ant.apache.org/).

```bash
ant compile
```

```bash
ant test
```

`ant install` also builds `dist/AeroLS.jar` and, on macOS, the application bundle, which needs a JRE to bundle (see `build.xml`).

## License

GPL version 3 or later; some source files are under the LGPL version 3 or later. See [Licenses](Licenses) and the header of each file.
