import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Compares the analysis of VL0 Example 3 with the results file shipped beside it. After a
 * change that is meant to change results, -Dtest.updateBaseline=true rewrites its values.
 */
class Example3Test {

    @Test
    void forcesAndMomentsMatchTheShippedCSV() throws Exception {
        List<String> lines = Files.readAllLines(
                TestSupport.file("Examples/VL0_Example_3/Forces & Moments.csv").toPath(),
                StandardCharsets.ISO_8859_1);
        int header = 0;
        while (!lines.get(header).startsWith("Mach,"))
            ++header;
        String[] names = lines.get(header).split(",");
        List<String> rows = lines.subList(header + 1, lines.size());

        double[] mach = {0, 0.6, 0.8};
        double[] alpha = {-2, 0, 2, 4, 6, 10, 12, 14, 16};
        ProjectData data = TestSupport.loadXML("Examples/VL0_Example_3/VL0 Example3.alsx");
        data.testConditions.put("Mach", mach);
        data.testConditions.put("AOA", alpha);
        Map<String, double[]> tables = TestSupport.analyze(data);

        if (Boolean.getBoolean("test.updateBaseline")) {
            for (int row = 0; row < mach.length * alpha.length; ++row) {
                String[] cells = rows.get(row).split(",");
                for (int col = 2; col < names.length; ++col) {
                    //  Adding zero keeps "-0.00000" out of the file.
                    double rounded = Math.round(tables.get(names[col])[row] * 1e5) / 1e5 + 0.0;
                    cells[col] = String.format(Locale.US, "%.5f", rounded);
                }
                rows.set(row, String.join(",", cells));
            }
            Files.write(TestSupport.file("Examples/VL0_Example_3/Forces & Moments.csv").toPath(),
                    lines, StandardCharsets.ISO_8859_1);
        }

        for (int row = 0; row < mach.length * alpha.length; ++row) {
            String[] cells = rows.get(row).split(",");
            for (int col = 2; col < names.length; ++col)
                assertEquals(Double.parseDouble(cells[col]), tables.get(names[col])[row], 2e-5,
                        names[col] + " at " + cells[0] + ", " + cells[1]);
        }
    }
}
