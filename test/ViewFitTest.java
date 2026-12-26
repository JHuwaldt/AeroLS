import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.aero.panelgeom.GeomComponent;
import jahuwaldt.aero.panelgeom.GeomNetwork;
import jahuwaldt.aero.panelgeom.GeomVehicle;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

/** Tests of fitting the 3-view to the model. */
class ViewFitTest {

    @Test
    void fitScaleIsTheLargestThatFits() {
        Dimension panel = new Dimension(350, 250);    //  300 by 200 inside the margins.
        double perPixel = 1 / ViewPanel.DPM;

        //  Limited by the width, then by the height.
        assertEquals(100, ViewPanel.fitScale(299.999 * 100 * perPixel, 1 * perPixel, panel));
        assertEquals(100, ViewPanel.fitScale(1 * perPixel, 199.999 * 100 * perPixel, panel));

        //  A flat wing has no height in the front view.
        assertEquals(100, ViewPanel.fitScale(299.999 * 100 * perPixel, 0, panel));

        //  Anything more goes to the next scale in the 1, 2, 5 series.
        assertEquals(200, ViewPanel.fitScale(301 * 100 * perPixel, 0, panel));
        assertEquals(500, ViewPanel.fitScale(301 * 200 * perPixel, 0, panel));
        assertEquals(1000, ViewPanel.fitScale(301 * 500 * perPixel, 0, panel));

        assertEquals(0, ViewPanel.fitScale(0, 0, panel), "nothing to fit");
        assertEquals(1, ViewPanel.fitScale(1e-9, 1e-9, panel), "no larger than full size");
    }

    @Test
    void rescalingKeepsTheCenterLinePattern() {
        ViewPanel view = new TopViewPanel(new GeomVehicle());
        java.awt.Stroke initial = view.centerLine;
        view.setScale(view.getScale());
        assertEquals(initial, view.centerLine);
    }

    @Test
    void examplesFitInEveryView() throws Exception {
        ProjectData[] models = {
            TestSupport.loadXML("Examples/Simple Wing.alsx"),
            TestSupport.loadXML("Examples/Straight Tapered.alsx"),
            TestSupport.loadXML("Examples/VL0_Example_3/VL0 Example3.alsx"),
            TestSupport.loadVL0(),
            TestSupport.loadGGP()
        };
        for (ProjectData model : models) {
            GeomVehicle geom = model.geometry;

            //  Where each view draws a point, before the panel's transformation.
            List<Function<double[], Point2D>> projections = List.of(
                    p -> new Point2D.Double(p[0], p[1]),
                    p -> new Point2D.Double(p[2], p[1]),
                    p -> new Point2D.Double(p[0], p[2]));
            ViewPanel[] views = {new TopViewPanel(geom), new FrontViewPanel(geom),
                                 new SideViewPanel(geom)};
            check(views, geom, projections);
        }
    }

    //  Paint the views and check that they share one scale, the largest at which the
    //  model is centered inside the margins of every view.
    private static void check(ViewPanel[] views, GeomVehicle geom,
                              List<Function<double[], Point2D>> projections) {
        Dimension size = new Dimension(370, 230);
        for (ViewPanel view : views)
            view.setSize(size);
        ViewPanel.zoomToFit(views);
        Graphics2D g = new BufferedImage(size.width, size.height,
                BufferedImage.TYPE_INT_RGB).createGraphics();
        views[0].paint(g);
        g.dispose();

        int denom = views[0].getScale();
        int margin = ViewPanel.FIT_MARGIN;
        double fill = 0;
        for (int v = 0; v < views.length; ++v) {
            Rectangle2D bounds = bounds(views[v].getTransform(size), geom, projections.get(v));
            String name = views[v].getViewName() + " at 1/" + views[v].getScale() + " " + bounds;
            assertEquals(denom, views[v].getScale(), name);
            assertTrue(bounds.getMinX() >= margin - 1 && bounds.getMaxX() <= size.width - margin + 1, name);
            assertTrue(bounds.getMinY() >= margin - 1 && bounds.getMaxY() <= size.height - margin + 1, name);
            assertEquals(size.width / 2., bounds.getCenterX(), 1, name);
            assertEquals(size.height / 2., bounds.getCenterY(), 1, name);
            fill = Math.max(fill, Math.max(bounds.getWidth() / (size.width - 2 * margin),
                                           bounds.getHeight() / (size.height - 2 * margin)));
        }

        //  The scale is in the 1, 2, 5 series and the next larger one must not have fit.
        String digits = String.valueOf(denom);
        assertTrue(digits.matches("[125]0*"), "1/" + denom);
        double larger = digits.startsWith("5") ? denom * 2 / 5. : denom / 2.;
        assertTrue(denom == 1 || fill * denom / larger > 0.99, "1/" + denom);
    }

    //  The bounds of the model's points as drawn in a view.
    private static Rectangle2D bounds(AffineTransform transform, GeomVehicle geom,
                                      Function<double[], Point2D> project) {
        Rectangle2D bounds = null;
        for (Object comp : geom) {
            for (Object element : (GeomComponent)comp) {
                GeomNetwork net = (GeomNetwork)element;
                double[][] x = net.getAllX(), y = net.getAllY(), z = net.getAllZ();
                for (int i = 0; i < x.length; ++i) {
                    for (int j = 0; j < x[i].length; ++j) {
                        double[] point = {x[i][j], y[i][j], z[i][j]};
                        Point2D p = transform.transform(project.apply(point), null);
                        if (bounds == null)
                            bounds = new Rectangle2D.Double(p.getX(), p.getY(), 0, 0);
                        else
                            bounds.add(p);
                    }
                }
            }
        }
        return bounds;
    }
}
