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
}
