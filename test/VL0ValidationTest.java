import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.js.ParamTools.Param;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.measure.quantity.Length;
import javax.measure.unit.NonSI;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;
import org.junit.jupiter.api.Test;

/**
 * Compares AeroLS with results from VL0, a set of Fortran vortex lattice programs with
 * similar capabilities, for the models in Examples/vl0. See the README.md there.
 * <p>
 * Only quantities that should agree are checked. AeroLS puts its control points at
 * mid-span rather than at the centroid of the panel area, and takes the flow due to
 * rotation rates at the control points rather than at the quarter chord.
 * <p>
 * Run with -Dtest.vl0Report=true to print every compared quantity.
 */
class VL0ValidationTest implements ParamNames {

    private static final double DEG = 180 / Math.PI;    //  VL0 per degree to per radian.

    /** Allowed relative difference for untapered panels, where the control points agree. */
    private static final double SAME_POINTS = 0.001;

    /** Allowed relative difference for tapered panels on a finely paneled model. */
    private static final double TAPERED = 0.01;

    /** Quantities that don't depend on where the flow due to rotation rates is taken. */
    private static final String[] STATIC = {"CLalpha", "Xac", "CYbeta", "Cnbeta", "Clbeta"};

    /** Roll rate derivatives, which agree too if the panels are all at one height. */
    private static final String[] ROLL = {"CYp", "Cnp", "Clp"};

    @Test
    void boeingWing() throws Exception {
        compare("boeing_wing", NonSI.INCH, TAPERED, TAPERED, false);
    }

    @Test
    void vl0Example3Refined() throws Exception {
        //  The strip at the pointed tip is a triangle however fine the mesh is, so the control
        //  points still differ there, mostly affecting the sideslip derivatives.
        compare("vl0_example3_refined", NonSI.FOOT, 0.02, 0.07, false);
    }

    @Test
    void sweptWing() throws Exception {
        compare("swept_wing", SI.METER, SAME_POINTS, SAME_POINTS, true);
    }

    @Test
    void wingAndTail() throws Exception {
        compare("wing_tail", SI.METER, TAPERED, TAPERED, false);
    }

    /**
     * @param tol Allowed relative difference.
     * @param betaTol Allowed relative difference of the sideslip derivatives.
     * @param flat True if the model has no dihedral, so that the roll rate derivatives
     * of VL0, which omit a height term, can be compared.
     */
    private static void compare(String name, Unit<Length> unit, double tol, double betaTol,
            boolean flat) throws Exception {
        ProjectData data;
        try (InputStream in = new FileInputStream(TestSupport.file("Examples/vl0/" + name + ".vl0"))) {
            data = VL0Reader.read(in, new ProjectData().pdb, unit);
        }

        //  VL0 gives the aerodynamic center relative to the leading edge of cref, whose X
        //  location is the third number in the file. AeroLS does not read it.
        double xle = Double.parseDouble(Files.readAllLines(
                TestSupport.file("Examples/vl0/" + name + ".vl0").toPath(),
                StandardCharsets.ISO_8859_1).get(0).trim().split("\\s+")[2]);
        double cref = data.pdb.get(CREF).getValue();

        List<String> lines = Files.readAllLines(
                TestSupport.file("Examples/vl0/" + name + ".csv").toPath());
        List<String> names = List.of(lines.get(0).split(","));
        List<double[]> rows = new ArrayList<>();
        for (String line : lines.subList(1, lines.size()))
            rows.add(java.util.Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray());

        //  Columns 2 and 3 are the moment reference X and Z.
        setLength(data, XMRC, unit, rows.get(0)[2]);
        setLength(data, YMRC, unit, 0);
        setLength(data, ZMRC, unit, rows.get(0)[3]);
        data.testConditions.put("Mach", rows.stream().mapToDouble(r -> r[0]).toArray());
        data.testConditions.put("AOA", new double[] {rows.get(0)[1]});
        Map<String, double[]> tables = TestSupport.analyze(data);

        List<String> failures = new ArrayList<>();
        for (int i = 0; i < rows.size(); ++i) {
            double[] row = rows.get(i);
            double mach = row[0];
            for (String table : flat ? concat(STATIC, ROLL) : STATIC) {
                double actual = tables.get(table)[i];
                if (table.equals("Xac"))     //  AeroLS always gives Xac in meters.
                    actual = SI.METER.getConverterTo(unit).convert(actual);
                double expected;
                if (table.equals("Xac"))
                    expected = xle - cref * row[names.indexOf("Xac_cbar")];
                else if (names.contains(table + "_per_deg"))
                    expected = DEG * row[names.indexOf(table + "_per_deg")];
                else
                    expected = row[names.indexOf(table + "_per_rad")];

                //  The aerodynamic center is compared as a fraction of cref. Small lateral
                //  derivatives are compared absolutely.
                double scale = table.equals("Xac") ? cref : Math.max(Math.abs(expected), 0.01);
                double error = (actual - expected) / scale;

                if (Boolean.getBoolean("test.vl0Report"))
                    System.out.println(String.format(Locale.US,
                            "%-13s M=%.1f %-8s VL0 %12.6f  AeroLS %12.6f  diff %8.3f%%",
                            name, mach, table, expected, actual, 100 * error));
                if (!(Math.abs(error) <= (table.endsWith("beta") ? betaTol : tol)))
                    failures.add(String.format(Locale.US, "%s M=%.1f: VL0 %.6f, AeroLS %.6f (%.3f%%)",
                            table, mach, expected, actual, 100 * error));
            }
        }
        assertTrue(failures.isEmpty(), name + "\n" + String.join("\n", failures));
    }

    private static String[] concat(String[] a, String[] b) {
        String[] out = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    private static void setLength(ProjectData data, String name, Unit<Length> unit, double value)
            throws Exception {
        Param param = data.pdb.get(name);
        param.setUnit(unit);
        param.setValue(value);
    }
}
