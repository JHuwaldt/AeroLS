import static org.junit.jupiter.api.Assertions.*;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Compares every result table of the example models with the values saved in
 * test/baseline, so that no result changes unnoticed. After a change that is meant to
 * change results, run with -Dtest.updateBaseline=true and review the differences.
 */
class BaselineTest {

    private static ProjectData load(String name) throws Exception {
        switch (name) {
            case "simple_wing":
                return TestSupport.loadXML("Examples/Simple Wing.alsx");
            case "straight_tapered":
                return TestSupport.loadXML("Examples/Straight Tapered.alsx");
            case "vl0_example3":
                return TestSupport.loadXML("Examples/VL0_Example_3/VL0 Example3.alsx");
            case "wing_and_tail":    //  Has 5 degrees of sideslip.
                return TestSupport.loadXML("Examples/Wing and Tail.alsx");
            case "wing_and_tail_beta0":
                ProjectData tail = TestSupport.loadXML("Examples/Wing and Tail.alsx");
                tail.beta = 0;
                return tail;
            default:
                ProjectData data = TestSupport.loadXML("Examples/VL0_Example_3/VL0 Example3.alsx");
                data.beta = 5;
                return data;
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"simple_wing", "straight_tapered", "vl0_example3", "vl0_example3_beta5",
        "wing_and_tail", "wing_and_tail_beta0"})
    void resultsMatchBaseline(String name) throws Exception {
        Map<String, double[]> actual = TestSupport.analyze(load(name));
        java.nio.file.Path path = TestSupport.file("test/baseline/" + name + ".txt").toPath();

        if (Boolean.getBoolean("test.updateBaseline")) {
            try (PrintWriter out = new PrintWriter(path.toFile(), "UTF-8")) {
                actual.forEach((key, values) -> {
                    StringBuilder line = new StringBuilder(key);
                    for (double v : values)
                        line.append(' ').append(v);
                    out.println(line);
                });
            }
        }

        Map<String, double[]> expected = new LinkedHashMap<>();
        for (String line : Files.readAllLines(path)) {
            String[] parts = line.split(" ");
            double[] values = new double[parts.length - 1];
            for (int i = 1; i < parts.length; ++i)
                values[i - 1] = Double.parseDouble(parts[i]);
            expected.put(parts[0], values);
        }

        assertEquals(expected.keySet(), actual.keySet());
        assertEquals(32, actual.size());
        expected.forEach((key, values) -> assertArrayEquals(values, actual.get(key), 1e-9, key));
    }
}
