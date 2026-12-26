import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.aero.panelgeom.GeomComponent;
import jahuwaldt.aero.panelgeom.GeomNetwork;
import jahuwaldt.js.ParamTools.AutoParam;
import jahuwaldt.js.ParamTools.Param;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The .alsx format. test/loaded holds everything that was loaded from each shipped file
 * by the reader of version 1.2.2c (1.3.0 for wing_and_tail, which is newer).
 */
class XMLTest {

    private static List<String> describe(ProjectData data) {
        List<String> out = new ArrayList<>();
        out.add("model " + data.modelName);
        out.add("beta " + data.beta);
        new TreeMap<>(data.testConditions).forEach((k, v) -> out.add(k + " " + Arrays.toString(v)));
        TreeMap<String, String> params = new TreeMap<>();
        for (Param<?> p : data.pdb) {
            boolean manual = !(p instanceof AutoParam) || ((AutoParam<?>) p).isManuallyInput();
            params.put(p.getLabel(), p.getValue() + " " + p.getUnit() + " " + manual);
        }
        params.forEach((k, v) -> out.add("param " + k + " = " + v));
        out.add("vehicle " + data.geometry.getName());
        for (Object c : data.geometry) {
            out.add("component " + ((GeomComponent) c).getName());
            for (Object n : (GeomComponent) c) {
                GeomNetwork net = (GeomNetwork) n;
                out.add("network " + net.getName() + " " + Arrays.deepToString(net.getAllX()) + " "
                        + Arrays.deepToString(net.getAllY()) + " " + Arrays.deepToString(net.getAllZ()));
            }
        }
        return out;
    }

    private static ProjectData read(byte[] xml) throws Exception {
        return XMLInterface.read(new ByteArrayInputStream(xml), new ProjectData().pdb);
    }

    private static byte[] write(ProjectData data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        XMLInterface.outputToXML(out, data);
        return out.toByteArray();
    }

    @ParameterizedTest
    @CsvSource({"Examples/Simple Wing.alsx,simple_wing",
        "Examples/Straight Tapered.alsx,straight_tapered",
        "Examples/Wing and Tail.alsx,wing_and_tail",
        "Examples/VL0_Example_3/VL0 Example3.alsx,vl0_example3"})
    void shippedFilesLoadAsBefore(String path, String name) throws Exception {
        java.nio.file.Path expected = TestSupport.file("test/loaded/" + name + ".txt").toPath();
        Locale original = Locale.getDefault();
        try {
            //  Numbers in the files always use ".", whatever the locale.
            for (Locale locale : new Locale[] {Locale.US, Locale.GERMANY}) {
                Locale.setDefault(locale);
                ProjectData data = TestSupport.loadXML(path);
                if (Boolean.getBoolean("test.recordLoaded") && locale == Locale.US)
                    Files.write(expected, describe(data), StandardCharsets.UTF_8);
                assertEquals(Files.readAllLines(expected), describe(data), locale.toString());
                assertEquals(Files.readAllLines(expected), describe(read(write(data))),
                        "saved and reloaded, " + locale);
            }
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void specialCharactersSurviveSaving() throws Exception {
        ProjectData data = new ProjectData();
        data.modelName = "Wing <A&B> \"1\" café ²";
        data.geometry.setName(data.modelName);
        Wings.Panel panel = new Wings.Panel();
        GeomComponent comp = new GeomComponent("a & 'b' > c");
        comp.add(panel.network());
        data.geometry.add(comp);
        assertEquals(describe(data), describe(read(write(data))));
    }

    @Test
    void damagedFilesAreReportedAsIOExceptions() throws Exception {
        String xml = new String(write(new ProjectData()), StandardCharsets.UTF_8);
        for (String bad : new String[] {"", "not xml", xml.substring(0, xml.length() / 2)}) {
            assertThrows(IOException.class, () -> read(bad.getBytes(StandardCharsets.UTF_8)), bad);
        }
    }

    /** Other parsers, including the one in version 1.2.2c, must accept the output. */
    @Test
    void outputIsWellFormedAndIndented() throws Exception {
        byte[] xml = write(TestSupport.loadXML("Examples/Simple Wing.alsx"));
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(xml));
        String text = new String(xml, StandardCharsets.UTF_8);
        assertTrue(text.contains("\n  <modelName>Simple Wing</modelName>\n"), text);
    }
}
