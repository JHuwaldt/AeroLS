import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.aero.panelgeom.GeomComponent;
import jahuwaldt.aero.panelgeom.GeomNetwork;
import jahuwaldt.aero.panelgeom.GeomVehicle;
import jahuwaldt.js.ParamTools.AutoParam;
import jahuwaldt.js.ParamTools.Param;
import jahuwaldt.js.ParamTools.ParamDatabase;
import java.util.Map;
import javax.measure.unit.NonSI;
import javax.measure.unit.Unit;
import org.junit.jupiter.api.Test;

/** Models with a single vertical tail in the plane of symmetry, which has no mirror image. */
class CenterlineTest implements ParamNames {

    private static final String[] LONGITUDINAL = {"CN", "CA", "CMb", "CL", "CD", "CM",
        "CLalpha", "CMalpha", "Xac", "CLq", "CMq"};

    private static final String[] LATERAL = {"CYbeta", "Cnbeta", "Clbeta", "CYr", "Cnr", "Clr",
        "CYp", "Cnp", "Clp"};

    private static double value(Map<String, double[]> tables, String name) {
        return tables.get(name)[0];
    }

    private static Wings.Panel wing() {
        Wings.Panel wing = new Wings.Panel();
        wing.rootChord = 1.5;
        wing.tipLE = new double[] {1, 4, 0.3};
        wing.camber = 0.03;
        return wing;
    }

    /** A swept fin well behind the wing, above the moment reference point. */
    private static Wings.Panel fin() {
        Wings.Panel fin = new Wings.Panel();
        fin.rootLE = new double[] {5, 0, 0.2};
        fin.tipLE = new double[] {5.8, 0, 1.7};
        fin.rootChord = 1.2;
        fin.tipChord = 0.7;
        fin.cols = 6;
        return fin;
    }

    private static ProjectData model(Wings.Panel... panels) throws Exception {
        ProjectData data = Wings.project(10, 8, 1.25, panels);
        Wings.momentReference(data, 0.8, 0, 0);
        return data;
    }

    private static void assertSame(String[] names, Map<String, double[]> expected,
            Map<String, double[]> actual, double tol) {
        for (String name : names)
            assertEquals(value(expected, name), value(actual, name), tol, name);
    }

    /** A fin by itself is a wing turned on its side. */
    @Test
    void finAloneMatchesTheSameSurfaceAsAWing() throws Exception {
        Wings.Panel half = new Wings.Panel();
        Wings.Panel fin = new Wings.Panel();
        fin.tipLE = new double[] {0, 0, 6};
        fin.cols = 2 * half.cols;
        Map<String, double[]> wing = TestSupport.analyze(Wings.project(6, 6, 1, half));
        Map<String, double[]> tail = TestSupport.analyze(Wings.project(6, 6, 1, fin));
        assertEquals(-value(wing, "CLalpha"), value(tail, "CYbeta"), 1e-6);
        //  Cn is based on bref and Cm on cref.
        assertEquals(-value(wing, "CMalpha") / 6, value(tail, "Cnbeta"), 1e-6);
        assertEquals(0, value(tail, "CLalpha"), 1e-12);
    }

    /** The fin ends ahead of the wing's trailing edge, so that the wake length is the same. */
    @Test
    void finDoesNotChangeTheSymmetricResults() throws Exception {
        Wings.Panel fin = fin();
        fin.rootLE[0] = 0.5;
        fin.tipLE[0] = 1.2;
        assertSame(LONGITUDINAL, TestSupport.analyze(model(wing())),
                TestSupport.analyze(model(wing(), fin)), 1e-12);
    }

    /** A moment reference off the plane of symmetry makes AeroLS solve the whole model. */
    @Test
    void halfModelMatchesTheWholeModel() throws Exception {
        ProjectData whole = model(wing(), fin());
        Wings.momentReference(whole, 0.8, 1e-12, 0);
        Map<String, double[]> expected = TestSupport.analyze(whole);
        Map<String, double[]> actual = TestSupport.analyze(model(wing(), fin()));
        assertSame(LONGITUDINAL, expected, actual, 1e-9);
        assertSame(LATERAL, expected, actual, 1e-9);
    }

    @Test
    void sideslipForcesMatchTheDerivatives() throws Exception {
        double beta = 0.01;
        double[] loads = new double[3];
        Map<String, double[]> tables = null;
        String[] names = {"CYb", "Cnb", "Clb"};
        for (int sign = -1; sign <= 1; sign += 2) {
            ProjectData data = model(wing(), fin());
            data.testConditions.put("AOA", new double[] {0});
            data.beta = sign * beta;
            tables = TestSupport.analyze(data);
            for (int i = 0; i < 3; ++i)
                loads[i] += sign * value(tables, names[i]) / (2 * Math.toRadians(beta));
        }
        for (int i = 0; i < 3; ++i)
            assertEquals(value(tables, LATERAL[i]), loads[i], 1e-6, LATERAL[i]);
    }

    @Test
    void aftFinIsStableAndDampsYawAndRoll() throws Exception {
        Map<String, double[]> tables = TestSupport.analyze(model(fin()));
        assertTrue(value(tables, "CYbeta") < 0);
        assertTrue(value(tables, "Cnbeta") > 0);
        assertTrue(value(tables, "Clbeta") < 0);
        assertTrue(value(tables, "Cnr") < 0);
        assertTrue(value(tables, "Clp") < 0);
    }

    @Test
    void orderAndDirectionOfTheFinDoNotMatter() throws Exception {
        Wings.Panel flipped = fin();
        flipped.rootLE = fin().tipLE;
        flipped.tipLE = fin().rootLE;
        flipped.rootChord = fin().tipChord;
        flipped.tipChord = fin().rootChord;
        for (double beta : new double[] {0, 5}) {
            ProjectData data = model(wing(), fin());
            data.beta = beta;
            Map<String, double[]> expected = TestSupport.analyze(data);
            for (Wings.Panel fin : new Wings.Panel[] {fin(), flipped}) {
                data = model(fin, wing());
                data.beta = beta;
                Map<String, double[]> actual = TestSupport.analyze(data);
                expected.forEach((name, values) ->
                        assertArrayEquals(values, actual.get(name), 1e-9, name));
            }
        }
    }

    private static void set(ParamDatabase pdb, String name, double value, Unit unit) throws Exception {
        Param param = pdb.get(name);
        if (param instanceof AutoParam)
            ((AutoParam) param).makeManuallyInput();
        param.setUnit(unit);
        param.setValue(value);
        if (param instanceof AutoParam)
            ((AutoParam) param).updateChildren();
    }

    private static VLGeometry geometry(GeomNetwork network) {
        GeomComponent comp = new GeomComponent("Tail");
        comp.add(network);
        GeomVehicle vehicle = new GeomVehicle("Tail");
        vehicle.add(comp);
        return new VLGeometry(vehicle, 0.75, true);
    }

    /** The dialog finds the tip from the span and dihedral, which leaves some round off. */
    @Test
    void segmentWithNinetyDegreesOfDihedralIsNotMirrored() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        for (String name : new String[] {XRLE, YRLE, ZRLE})
            set(pdb, name, 0, NonSI.FOOT);
        set(pdb, BSEG, 7.3, NonSI.FOOT);
        set(pdb, GAMSEG, 90, NonSI.DEGREE_ANGLE);
        set(pdb, SWEEPLE_SEG, 35, NonSI.DEGREE_ANGLE);
        set(pdb, CRSEG, 4, NonSI.FOOT);
        set(pdb, CTSEG, 2, NonSI.FOOT);
        set(pdb, I_ROOT, 0, NonSI.DEGREE_ANGLE);
        set(pdb, I_TIP, 0, NonSI.DEGREE_ANGLE);
        VLGeometry geom = geometry(NewWingSegDialog.createSegment(pdb, "Fin", 0, 0));
        assertEquals(16, geom.getNumberOfPanels());
        assertTrue(geom.isCenterline(0));
    }

    @Test
    void finsBesideTheCenterlineAreMirrored() {
        Wings.Panel fin = fin();
        fin.rootLE[1] = fin.tipLE[1] = 0.01;
        VLGeometry geom = geometry(fin.network());
        assertEquals(2 * fin.cols * fin.rows, geom.getNumberOfPanels());
        assertFalse(geom.isCenterline(0));
    }
}
