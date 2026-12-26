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
 * Compares AeroLS with results from VL0, the Fortran vortex lattice programs it descends
 * from, for the models in Examples/vl0. See the README.md there.
 * <p>
 * Run with -Dtest.vl0Report=true to print every compared quantity, including those that
 * are expected to differ.
 */
class VL0ValidationTest implements ParamNames {

    private static final double DEG = 180 / Math.PI;    //  VL0 per degree to per radian.

    /** Allowed relative difference. VL0 writes its geometry to four decimals. */
    private static final double TOL = 0.001;

    @Test
    void boeingWing() throws Exception {
        compare("boeing_wing", NonSI.INCH, false);
    }

    @Test
    void vl0Example3() throws Exception {
        compare("vl0_example3", NonSI.FOOT, false);
    }

    @Test
    void sweptWing() throws Exception {
        compare("swept_wing", SI.METER, true);
    }

    @Test
    void wingAndTail() throws Exception {
        compare("wing_tail", SI.METER, false);
    }

    /**
     * @param flat True if the model has no dihedral, so that the roll rate derivatives
     * of VL0, which omit a height term, can be compared.
     */
    private static void compare(String name, Unit<Length> unit, boolean flat) throws Exception {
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
            for (String table : new String[] {"CLalpha", "Xac", "CYbeta", "Cnbeta", "Clbeta",
                "CLq", "CMq", "CYr", "Cnr", "Clr", "CYp", "Cnp", "Clp"}) {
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

                //  VL0 omits the height of the panels from the flow due to roll rate.
                boolean checked = !table.endsWith("p") || flat;

                if (Boolean.getBoolean("test.vl0Report"))
                    System.out.println(String.format(Locale.US,
                            "%-13s M=%.1f %-8s VL0 %12.6f  AeroLS %12.6f  diff %8.3f%%%s",
                            name, mach, table, expected, actual, 100 * error,
                            checked ? "" : "  (not checked)"));
                if (checked && !(Math.abs(error) <= TOL))
                    failures.add(String.format(Locale.US, "%s M=%.1f: VL0 %.6f, AeroLS %.6f (%.3f%%)",
                            table, mach, expected, actual, 100 * error));
            }
        }
        assertTrue(failures.isEmpty(), name + "\n" + String.join("\n", failures));
    }

    private static void setLength(ProjectData data, String name, Unit<Length> unit, double value)
            throws Exception {
        Param param = data.pdb.get(name);
        param.setUnit(unit);
        param.setValue(value);
    }
}
