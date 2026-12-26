import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.js.ParamTools.Param;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Checks of the vortex lattice solution that don't depend on saved results. */
class SolverTest {

    private static double value(Map<String, double[]> tables, String name) {
        return tables.get(name)[0];
    }

    /** An aspect ratio 6 rectangular wing with the given spanwise panel spacing. */
    private static Map<String, double[]> rectangularWing(int spacing) throws Exception {
        Wings.Panel panel = new Wings.Panel();
        panel.cols = 20;
        panel.spacing = spacing;
        return TestSupport.analyze(Wings.project(6, 6, 1, panel));
    }

    @Test
    void liftSlopeDoesNotDependOnSpanwiseSpacing() throws Exception {
        double uniform = value(rectangularWing(0), "CLalpha");
        for (int spacing = 1; spacing <= 3; ++spacing)
            assertEquals(uniform, value(rectangularWing(spacing), "CLalpha"), 0.03 * uniform,
                    "spacing option " + spacing);
    }

    /** Twin fins 5 m behind the moment reference point. */
    private static Wings.Panel aftFins() {
        Wings.Panel fin = new Wings.Panel();
        fin.rootLE = new double[] {5, 1, 0};
        fin.tipLE = new double[] {5, 1, 2};
        fin.cols = 6;
        return fin;
    }

    @Test
    void aftFinsAreStableAndDampYaw() throws Exception {
        Map<String, double[]> tables = TestSupport.analyze(Wings.project(4, 4, 1, aftFins()));
        assertTrue(value(tables, "Cnbeta") > 0, "Cnbeta " + value(tables, "Cnbeta"));
        assertTrue(value(tables, "Cnr") < 0, "Cnr " + value(tables, "Cnr"));
    }

    /** The aft wing's control point lies on a trailing vortex of the forward wing. */
    @Test
    void controlPointOnATrailingVortexGivesFiniteResults() throws Exception {
        Wings.Panel fore = new Wings.Panel();
        fore.tipLE = new double[] {0, 2, 0};
        fore.cols = 1;
        Wings.Panel aft = new Wings.Panel();
        aft.rootLE = new double[] {4, 1, 0};
        aft.tipLE = new double[] {4, 3, 0};
        aft.cols = 1;
        TestSupport.analyze(Wings.project(8, 6, 1, fore, aft)).forEach((name, values) ->
                assertTrue(Double.isFinite(values[0]), name + " " + values[0]));
    }

    @Test
    void coincidentPanelsAreReported() throws Exception {
        ProjectData data = Wings.project(6, 6, 1, new Wings.Panel(), new Wings.Panel());
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> TestSupport.analyze(data));
        assertTrue(e.getMessage().contains("singular"), e.getMessage());
    }

    /** A half model may be drawn on either side of the plane of symmetry. */
    @Test
    void portSideHalfModelMatchesStarboard() throws Exception {
        Wings.Panel port = new Wings.Panel();
        port.rootLE = new double[] {0, -3, 0};
        port.tipLE = new double[] {0, 0, 0};
        double expected = value(TestSupport.analyze(Wings.project(6, 6, 1, new Wings.Panel())), "CLalpha");
        double actual = value(TestSupport.analyze(Wings.project(6, 6, 1, port)), "CLalpha");
        assertEquals(expected, actual, 1e-6);
    }

    @Test
    void controlPointLocationIsUsed() throws Exception {
        ProjectData data = Wings.project(6, 6, 1, new Wings.Panel());
        double threeQuarters = value(TestSupport.analyze(data), "CLalpha");
        Param cp = data.pdb.get(ParamNames.CP);
        cp.setValue(0.6);
        //  Closer to the bound vortex, less circulation is needed to turn the flow.
        assertTrue(value(TestSupport.analyze(data), "CLalpha") < 0.95 * threeQuarters);
    }

    /**
     * The free stream is (cos a cos b, -sin b, sin a cos b), as in AeroCoefficients, so the
     * flow normal to a flat wing, and its normal force, vary with cos b.
     */
    @Test
    void normalForceOfAFlatWingVariesWithCosineOfSideslip() throws Exception {
        ProjectData data = Wings.project(6, 6, 1, new Wings.Panel());
        data.testConditions.put("AOA", new double[] {5});
        double straight = value(TestSupport.analyze(data), "CN");
        data.beta = 10;
        assertEquals(straight * Math.cos(Math.toRadians(10)), value(TestSupport.analyze(data), "CN"),
                1e-9);
    }

    /**
     * The flow due to pitch rate is taken at the quarter chord of the panels. With one row of
     * panels and the reference half a chord ahead of it, a unit pitch rate therefore gives the
     * same flow as a unit angle of attack.
     */
    @Test
    void pitchRateActsAtTheQuarterChord() throws Exception {
        Wings.Panel panel = new Wings.Panel();
        panel.rows = 1;
        ProjectData data = Wings.project(6, 6, 1, panel);
        Wings.momentReference(data, -0.25, 0, 0);
        Map<String, double[]> tables = TestSupport.analyze(data);
        assertEquals(value(tables, "CLalpha"), value(tables, "CLq"), 1e-9);
    }

    /** A cambered wing, whose panel loads have axial components, in sideslip. */
    private static Map<String, double[]> camberedWing(double x, double y, double z) throws Exception {
        Wings.Panel panel = new Wings.Panel();
        panel.camber = 0.08;
        panel.tipLE = new double[] {1, 3, 0.4};
        ProjectData data = Wings.project(6, 6, 1, panel);
        data.testConditions.put("AOA", new double[] {5});
        data.beta = 6;
        Wings.momentReference(data, x, y, z);
        return TestSupport.analyze(data);
    }

    /** Moving the moment reference must transfer the moments exactly. */
    @Test
    void momentsTransferWithTheReferencePoint() throws Exception {
        double x = 1.5, z = 0.7;
        Map<String, double[]> origin = camberedWing(0, 0, 0);
        Map<String, double[]> moved = camberedWing(x, 0, z);
        double cn = value(origin, "CN"), ca = value(origin, "CA"), cy = value(origin, "CYb");
        assertEquals(value(origin, "CMb") + (cn * x - ca * z) / 1, value(moved, "CMb"), 1e-9, "CMb");
        assertEquals(value(origin, "Cnb") + cy * x / 6, value(moved, "Cnb"), 1e-9, "Cnb");
        assertEquals(value(origin, "Clb") - cy * z / 6, value(moved, "Clb"), 1e-9, "Clb");
    }

    /** The height of the quarter chord point above the reference adds to the flow due to pitch. */
    @Test
    void pitchRateIncludesTheHeightAboveTheReference() throws Exception {
        Wings.Panel panel = new Wings.Panel();
        panel.rows = 1;
        panel.rootInc = panel.tipInc = 10;
        ProjectData data = Wings.project(6, 6, 1, panel);
        Wings.momentReference(data, -0.25, 0, 1);
        Map<String, double[]> tables = TestSupport.analyze(data);
        double slope = Math.tan(Math.toRadians(10));
        double dz = -0.25 * slope - 1;
        assertEquals(2 * (0.5 - dz * slope), value(tables, "CLq") / value(tables, "CLalpha"), 1e-9);
    }

    /** A moment reference off the plane of symmetry gives moments even without sideslip. */
    @Test
    void offCenterMomentReferenceIsUsedWithoutSideslip() throws Exception {
        Wings.Panel panel = new Wings.Panel();
        panel.camber = 0.08;
        ProjectData data = Wings.project(6, 6, 1, panel);
        Wings.momentReference(data, 0, 1, 0);
        Map<String, double[]> tables = TestSupport.analyze(data);
        assertEquals(value(tables, "CN") * 1 / 6, value(tables, "Clb"), 1e-9, "Clb");
        assertEquals(-value(tables, "CA") * 1 / 6, value(tables, "Cnb"), 1e-9, "Cnb");
    }
}
