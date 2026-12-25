import static org.junit.jupiter.api.Assertions.*;

import javax.measure.quantity.Dimensionless;
import javax.measure.unit.NonSI;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;
import jahuwaldt.js.ParamTools.ParamDatabase;
import org.junit.jupiter.api.Test;

/** The wing segment parameters calculate each other consistently. */
class ParamMethodTest implements ParamNames {

    @SuppressWarnings("unchecked")
    private static void set(ParamDatabase pdb, String name, double value, Unit unit) {
        jahuwaldt.js.ParamTools.AutoParam p = (jahuwaldt.js.ParamTools.AutoParam) pdb.get(name);
        p.makeManuallyInput();
        p.setUnit(unit);
        p.setValue(value);
        p.updateChildren();
    }

    private static double get(ParamDatabase pdb, String name, Unit unit) {
        return pdb.get(name).get().doubleValue((Unit) unit);
    }

    @Test
    void incidencesAndTwistAreConsistent() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        set(pdb, I_ROOT, 3, NonSI.DEGREE_ANGLE);
        set(pdb, I_TIP, 1, NonSI.DEGREE_ANGLE);
        assertEquals(2, get(pdb, TWIST, NonSI.DEGREE_ANGLE), 1e-9);

        pdb = new ProjectData().pdb;
        set(pdb, I_ROOT, 3, NonSI.DEGREE_ANGLE);
        set(pdb, TWIST, 2, NonSI.DEGREE_ANGLE);
        assertEquals(1, get(pdb, I_TIP, NonSI.DEGREE_ANGLE), 1e-9);
    }

    @Test
    void tipLocationFollowsSpanSweepAndDihedral() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        set(pdb, XRLE, 1, SI.METER);
        set(pdb, YRLE, 0, SI.METER);
        set(pdb, ZRLE, 0, SI.METER);
        set(pdb, BSEG, 4, SI.METER);
        set(pdb, SWEEPLE_SEG, 45, NonSI.DEGREE_ANGLE);
        set(pdb, GAMSEG, 30, NonSI.DEGREE_ANGLE);
        //  The span is measured along the panel, and so is the leading edge sweep.
        assertEquals(1 + 4, get(pdb, XTLE, SI.METER), 1e-9);
        assertEquals(4 * Math.cos(Math.PI / 6), get(pdb, YTLE, SI.METER), 1e-9);
        assertEquals(2, get(pdb, ZTLE, SI.METER), 1e-9);
    }

    /** Dihedral from the tip height is the inverse of the tip height from dihedral. */
    @Test
    void dihedralFollowsFromTipHeight() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        set(pdb, BSEG, 4, SI.METER);
        set(pdb, ZRLE, 0, SI.METER);
        set(pdb, ZTLE, 2, SI.METER);
        assertEquals(30, get(pdb, GAMSEG, NonSI.DEGREE_ANGLE), 1e-9);
    }

    @Test
    void spanFromLeadingEdgePointsIncludesDihedral() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        set(pdb, YRLE, 1, SI.METER);
        set(pdb, YTLE, 4, SI.METER);
        set(pdb, ZRLE, 0, SI.METER);
        set(pdb, ZTLE, 4, SI.METER);
        assertEquals(5, get(pdb, BSEG, SI.METER), 1e-9);
    }

    @Test
    void spanFromYLocationsAndDihedralGivesTipHeight() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        set(pdb, YRLE, 0, SI.METER);
        set(pdb, YTLE, 10, SI.METER);
        set(pdb, GAMSEG, 60, NonSI.DEGREE_ANGLE);
        set(pdb, ZRLE, 1, SI.METER);
        assertEquals(20, get(pdb, BSEG, SI.METER), 1e-9);
        assertEquals(1 + 20 * Math.sin(Math.PI / 3), get(pdb, ZTLE, SI.METER), 1e-9);
    }

    /** A vertical fin, entered in feet so that the span is converted back and forth. */
    @Test
    void verticalSegmentHasNinetyDegreesOfDihedral() throws Exception {
        for (double height : new double[] {3, 0.1, 7.3, 123.456}) {
            ParamDatabase pdb = new ProjectData().pdb;
            set(pdb, YRLE, 2, NonSI.FOOT);
            set(pdb, YTLE, 2, NonSI.FOOT);
            set(pdb, ZRLE, 0, NonSI.FOOT);
            set(pdb, ZTLE, height, NonSI.FOOT);
            assertEquals(height, get(pdb, BSEG, NonSI.FOOT), 1e-9);
            assertEquals(90, get(pdb, GAMSEG, NonSI.DEGREE_ANGLE), 1e-6);
        }
    }

    //  A segment with a span of 10, a root chord of 3 and a tip chord of 1.5.
    private static final double TAN_LE = Math.tan(Math.PI / 6);
    private static final double SWEEP_C4 = Math.toDegrees(Math.atan(TAN_LE - 0.25 * 1.5 / 10));
    private static final double SWEEP_TE = Math.toDegrees(Math.atan(TAN_LE - 1.5 / 10));
    private static final double ASPECT_RATIO = 100 / 22.5;

    private static ParamDatabase sweeps(String aftSweep, double value) throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        set(pdb, SWEEPLE_SEG, 30, NonSI.DEGREE_ANGLE);
        set(pdb, aftSweep, value, NonSI.DEGREE_ANGLE);
        return pdb;
    }

    @Test
    void taperFollowsFromSweepsAndAspectRatio() throws Exception {
        for (ParamDatabase pdb : new ParamDatabase[] {
            sweeps(SWEEPC4_SEG, SWEEP_C4), sweeps(SWEEPTE_SEG, SWEEP_TE)}) {
            set(pdb, ARSEG, ASPECT_RATIO, Dimensionless.UNIT);
            assertEquals(0.5, get(pdb, TAPER_SEG, Dimensionless.UNIT), 1e-9);
        }
    }

    @Test
    void aspectRatioFollowsFromSweepsAndTaper() throws Exception {
        for (ParamDatabase pdb : new ParamDatabase[] {
            sweeps(SWEEPC4_SEG, SWEEP_C4), sweeps(SWEEPTE_SEG, SWEEP_TE)}) {
            set(pdb, TAPER_SEG, 0.5, Dimensionless.UNIT);
            assertEquals(ASPECT_RATIO, get(pdb, ARSEG, Dimensionless.UNIT), 1e-9);
        }
    }

    @Test
    void tipChordFollowsFromSpanRootChordAndTwoSweeps() throws Exception {
        String[][] pairs = {{SWEEPLE_SEG, SWEEPC4_SEG}, {SWEEPLE_SEG, SWEEPTE_SEG},
            {SWEEPC4_SEG, SWEEPTE_SEG}};
        for (String[] pair : pairs) {
            ParamDatabase pdb = new ProjectData().pdb;
            set(pdb, BSEG, 10, SI.METER);
            set(pdb, CRSEG, 3, SI.METER);
            for (String sweep : pair) {
                double value = sweep.equals(SWEEPLE_SEG) ? 30
                        : sweep.equals(SWEEPC4_SEG) ? SWEEP_C4 : SWEEP_TE;
                set(pdb, sweep, value, NonSI.DEGREE_ANGLE);
            }
            assertEquals(1.5, get(pdb, CTSEG, SI.METER), 1e-9);
            assertEquals(0.5, get(pdb, TAPER_SEG, Dimensionless.UNIT), 1e-9);
            assertEquals(ASPECT_RATIO, get(pdb, ARSEG, Dimensionless.UNIT), 1e-9);
            assertEquals(30, get(pdb, SWEEPLE_SEG, NonSI.DEGREE_ANGLE), 1e-9);
        }
    }

    @Test
    void sweepsThatCrossBeforeTheTipGiveNoTipChord() throws Exception {
        ParamDatabase pdb = sweeps(SWEEPTE_SEG, 0);
        set(pdb, BSEG, 10, SI.METER);
        set(pdb, CRSEG, 3, SI.METER);
        assertFalse(pdb.get(CTSEG).isDefined());
    }
}
