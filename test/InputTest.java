import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.js.ParamTools.ParamDatabase;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.measure.unit.NonSI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Reading, saving and checking user input. */
class InputTest implements ParamNames {

    private static String vl0() throws IOException {
        return new String(Files.readAllBytes(
                TestSupport.file("Examples/VL0_Example_3/VL0 Example3.vl0").toPath()),
                StandardCharsets.ISO_8859_1);
    }

    private static ProjectData readVL0(String text, ParamDatabase pdb) throws Exception {
        try (InputStream in = new ByteArrayInputStream(text.getBytes(StandardCharsets.ISO_8859_1))) {
            return VL0Reader.read(in, pdb, NonSI.FOOT);
        }
    }

    @Test
    void vl0AcceptsRepeatedSpacesInAnyLocale() throws Exception {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            ProjectData data = readVL0("  " + vl0().replace(" ", "   "), new ProjectData().pdb);
            assertEquals(212.52, data.pdb.get(SREF).getValue(), 1e-9);
            assertEquals(24, data.pdb.get(BREF).getValue(), 1e-9);
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void truncatedVl0ReportsTheLine() throws Exception {
        String text = vl0().substring(0, vl0().indexOf("3 3"));
        IOException e = assertThrows(IOException.class, () -> readVL0(text, new ProjectData().pdb));
        assertTrue(e.getMessage().contains("line"), e.getMessage());
    }

    @Test
    void importingDoesNotKeepThePreviousMomentReference() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        pdb.get(XMRC).setValue(5);
        pdb.get(ZMRC).setValue(2);
        ProjectData data = readVL0(vl0(), pdb);
        assertEquals(0, data.pdb.get(XMRC).getValue(), 0);
        assertEquals(0, data.pdb.get(ZMRC).getValue(), 0);
    }

    @Test
    void saveOnlyOverwritesOurOwnFiles() {
        assertEquals(new File("a.alsx"), AppWindow.saveTarget(new File("a.alsx")));
        assertNull(AppWindow.saveTarget(new File("a.vl0")));
        assertNull(AppWindow.saveTarget(new File("a.ggp")));
        assertEquals("a.alsx", AppWindow.saveName(new File("a.vl0")));
        assertEquals("Untitled.alsx", AppWindow.saveName(null));
    }

    @Test
    void failedWriteKeepsTheOldFile(@TempDir Path dir) throws Exception {
        Path file = Files.write(dir.resolve("table.csv"), "old".getBytes());
        assertThrows(IOException.class, () -> SafeWrite.write(file.toFile(), out -> {
            out.write('n');
            throw new IOException("disk full");
        }));
        assertEquals(List.of("old"), Files.readAllLines(file));

        assertTrue(file.toFile().setWritable(false));
        assertThrows(IOException.class, () -> SafeWrite.write(file.toFile(), out -> out.write('n')));
        assertEquals(List.of("old"), Files.readAllLines(file));

        assertTrue(file.toFile().setWritable(true));
        SafeWrite.write(file.toFile(), out -> out.write('n'));
        assertEquals(List.of("n"), Files.readAllLines(file));
        assertArrayEquals(new String[] {"table.csv"}, dir.toFile().list());
    }

    @Test
    void breakpointsAreSortedAndUnique() {
        assertArrayEquals(new double[] {-2, 0, 4},
                TestConditionsDialog.breakpoints(List.of(4.0, -2.0, 0.0, 4.0)));
    }

    @Test
    void panelCountsMustBePositiveWholeNumbers() throws Exception {
        ParamDatabase pdb = new ProjectData().pdb;
        assertTrue(NewWingSegDialog.validPanelCounts(pdb));
        for (double bad : new double[] {0, -1, 2.5}) {
            pdb.get(ROWS).setValue(bad);
            assertFalse(NewWingSegDialog.validPanelCounts(pdb), "rows " + bad);
        }
    }

    @Test
    void zeroReferenceAreaIsReported() throws Exception {
        ProjectData data = Wings.project(0, 6, 1, new Wings.Panel());
        assertThrows(IllegalStateException.class, () -> TestSupport.analyze(data));
    }
}
