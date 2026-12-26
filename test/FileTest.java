import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.aero.panelgeom.GeomComponent;
import jahuwaldt.aero.panelgeom.GeomNetwork;
import jahuwaldt.aero.panelgeom.GeomVehicle;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Reading and writing of the input file formats. */
class FileTest {

    private static List<GeomNetwork> networks(GeomVehicle vehicle) {
        List<GeomNetwork> result = new ArrayList<>();
        for (Object component : vehicle)
            for (Object network : (GeomComponent) component)
                result.add((GeomNetwork) network);
        return result;
    }

    private static void assertSameGeometry(GeomVehicle expected, GeomVehicle actual, double tol) {
        List<GeomNetwork> a = networks(expected), b = networks(actual);
        assertEquals(a.size(), b.size());
        for (int n = 0; n < a.size(); ++n) {
            assertDeepEquals(a.get(n).getAllX(), b.get(n).getAllX(), tol);
            assertDeepEquals(a.get(n).getAllY(), b.get(n).getAllY(), tol);
            assertDeepEquals(a.get(n).getAllZ(), b.get(n).getAllZ(), tol);
        }
    }

    private static void assertDeepEquals(double[][] a, double[][] b, double tol) {
        assertEquals(a.length, b.length);
        for (int i = 0; i < a.length; ++i)
            assertArrayEquals(a[i], b[i], tol);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Examples/Simple Wing.alsx", "Examples/Straight Tapered.alsx",
        "Examples/Wing and Tail.alsx", "Examples/VL0_Example_3/VL0 Example3.alsx"})
    void savedXMLReadsBackTheSame(String path) throws Exception {
        ProjectData first = TestSupport.loadXML(path);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XMLInterface.outputToXML(out, first);
        ProjectData second = XMLInterface.read(new ByteArrayInputStream(out.toByteArray()),
                new ProjectData().pdb);

        assertEquals(first.modelName, second.modelName);
        assertEquals(first.beta, second.beta);
        assertEquals(first.testConditions.keySet(), second.testConditions.keySet());
        first.testConditions.forEach((k, v) -> assertArrayEquals(v, second.testConditions.get(k)));
        for (String name : new String[]{"Sref", "cref", "bref", "Xmrc", "Ymrc", "Zmrc", "C.P."}) {
            assertEquals(first.pdb.get(name).getValue(), second.pdb.get(name).getValue(), name);
            assertEquals(first.pdb.get(name).getUnit(), second.pdb.get(name).getUnit(), name);
        }
        assertSameGeometry(first.geometry, second.geometry, 0);
    }

    @Test
    void theThreeFormatsOfExample3GiveTheSameGeometry() throws Exception {
        ProjectData xml = TestSupport.loadXML("Examples/VL0_Example_3/VL0 Example3.alsx");
        assertSameGeometry(xml.geometry, TestSupport.loadVL0().geometry, 1e-3);
        assertSameGeometry(xml.geometry, TestSupport.loadGGP().geometry, 1e-3);
    }
}
