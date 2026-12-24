import static org.junit.jupiter.api.Assertions.*;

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
}
