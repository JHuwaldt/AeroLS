<p align="center">
  <img src="misc/art/Icon1024x1024.png" alt="AeroLS icon" width="200" height="200">
</p>

# AeroLS

AeroLS is a Java desktop application that analyzes aerodynamic lifting surfaces with a vortex lattice method. It computes the forces, moments and stability derivatives of thin wings (planform and camber, no thickness) at small angles of attack and sideslip in subsonic, inviscid flow.

![AeroLS showing the VL0 Example 3 wing](misc/docs_dev/users_guide/figures/main_window.png)

- **Read** AeroLS XML (`.alsx`), VL0 (`.vl0`) and GGP (`.ggp`) geometry, or create trapezoidal wing segments.
- **Analyze** sweeps of Mach number and angle of attack at a sideslip angle.
- **View**, look up and plot the results, and save them as CSV, FDA or OTIS tables.

See the [Users Guide](misc/docs_dev/users_guide/AeroLS_Users_Guide.pdf), the [Theory Manual](misc/docs_dev/theory_manual/AeroLS_Theory_Manual.pdf) and [README.txt](README.txt) for installation and the revision history.

**Results from version 1.3.0 differ from those of earlier versions**, because errors in the solution were corrected.

## Limitations

The geometry must be a half model of a configuration that is symmetric about the XZ plane, so a surface in that plane (such as a single centerline fin) can't be analyzed.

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
