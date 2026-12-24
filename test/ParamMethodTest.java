import static org.junit.jupiter.api.Assertions.*;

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
}
