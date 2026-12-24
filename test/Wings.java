import jahuwaldt.aero.panelgeom.GeomComponent;
import jahuwaldt.aero.panelgeom.GeomNetwork;
import jahuwaldt.js.ParamTools.Param;
import java.util.function.DoubleUnaryOperator;
import javax.measure.unit.SI;

/** Builds simple wing models, in meters, for the solver tests. */
final class Wings implements ParamNames {

    /** A flat or cambered trapezoidal wing panel, from root (lower y) to tip. */
    static final class Panel {
        double[] rootLE = {0, 0, 0};
        double[] tipLE = {0, 3, 0};
        double rootChord = 1, tipChord = 1;
        /** Root and tip incidence in degrees. */
        double rootInc = 0, tipInc = 0;
        /** Camber height as a fraction of chord (parabolic camber line). */
        double camber = 0;
        int cols = 10, rows = 4;
        int spacing = 0;    //  Spanwise option of NewWingSegDialog.createDistribution.

        GeomNetwork network() {
            double[] colDist = NewWingSegDialog.createDistribution(cols + 1, spacing);
            double[] rowDist = NewWingSegDialog.createDistribution(rows + 1, 0);
            double[][] x = new double[cols + 1][rows + 1];
            double[][] y = new double[cols + 1][rows + 1];
            double[][] z = new double[cols + 1][rows + 1];
            for (int i = 0; i <= cols; ++i) {
                double s = colDist[i];
                DoubleUnaryOperator span = k -> rootLE[(int)k] + s * (tipLE[(int)k] - rootLE[(int)k]);
                double chord = rootChord + s * (tipChord - rootChord);
                double inc = Math.toRadians(rootInc + s * (tipInc - rootInc));
                for (int j = 0; j <= rows; ++j) {
                    double t = rowDist[j];
                    x[i][j] = span.applyAsDouble(0) + t * chord;
                    y[i][j] = span.applyAsDouble(1);
                    z[i][j] = span.applyAsDouble(2) - t * chord * Math.tan(inc)
                            + 4 * camber * chord * t * (1 - t);
                }
            }
            return new GeomNetwork(x, y, z, "Wing");
        }
    }

    /** A project holding the given panels and references, analyzed at M=0, alpha=2. */
    static ProjectData project(double sref, double bref, double cref, Panel... panels) throws Exception {
        ProjectData data = new ProjectData();
        Param area = data.pdb.get(SREF);
        area.setUnit(SI.SQUARE_METRE);
        area.setValue(sref);
        for (String name : new String[] {BREF, CREF, XMRC, YMRC, ZMRC}) {
            Param length = data.pdb.get(name);
            length.setUnit(SI.METER);
        }
        data.pdb.get(BREF).setValue(bref);
        data.pdb.get(CREF).setValue(cref);
        GeomComponent comp = new GeomComponent("Wing");
        for (Panel panel : panels)
            comp.add(panel.network());
        data.geometry.add(comp);
        data.testConditions.put("Mach", new double[] {0});
        data.testConditions.put("AOA", new double[] {2});
        return data;
    }

    static void momentReference(ProjectData data, double x, double y, double z) {
        data.pdb.get(XMRC).setValue(x);
        data.pdb.get(YMRC).setValue(y);
        data.pdb.get(ZMRC).setValue(z);
    }
}
