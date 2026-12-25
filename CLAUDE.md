# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

AeroLS is a Java 11 Swing app that analyzes lifting surfaces with a vortex lattice method.

## Build and test

```bash
env -u LD -u CC -u CXX ant test      # compile and run the JUnit 5 tests
env -u LD -u CC -u CXX ant install   # also build dist/AeroLS.jar and the macOS app
```

- `ant install` needs a JRE under `../MyJavaLib` for the app bundle (see `build.xml`).
- NetBeans uses `nbbuild.xml` and `nbproject/` (output in `build/` and `nbdist/`). A new jar in `lib/` must also be added to `nbproject/project.properties`.
- For a class path outside Ant use `bin:src:resources:lib/*`; the `.properties` files stay in `src/`.

## Layout

- `src/*.java` (default package): the application. `AeroLS` is the entry point, `AppWindow` the document window, `AnalysisThread` sets up a run. The solver is `VLGeometry`, `VLDownwash` and `VLAnalysis`. The `*fn_*` classes are the parameter relations of the wing segment dialog.
- `src/jahuwaldt/`: a subset of the shared library in `../jahuwaldt-java-lib`. Sync it with the `synch-java-lib` skill; ask before committing in the library.
- `test/`: JUnit 5 tests. `test/baseline/` holds solver results, `test/loaded/` what each example `.alsx` file loads to.
- `misc/docs_dev/theory_manual/`, `users_guide/` and `vlm_derivation/` (which shares figures with the Theory Manual): LaTeX sources; `./build.sh` needs Inkscape and latexmk. `docs/` holds the released PDFs.

## Rules

- The solver results are checked against `test/baseline/`. If a change is meant to alter results, run the tests with `-Dtest.updateBaseline=true` and explain the differences. That also rewrites the Example 3 CSV.
- The `.alsx` format must stay readable by older versions. XML arrays are in meters.
- Theory Manual equations and the solver must agree; change both together.
- Geometry is always mirrored: models are half models.
