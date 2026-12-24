import jahuwaldt.js.tables.FTableList;
import jahuwaldt.js.tables.Float64Table;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.measure.unit.NonSI;
import javolution.util.FastTable;
import org.jscience.mathematics.number.Integer64;

/** Helpers shared by the tests. */
final class TestSupport {

    static File file(String relativePath) {
        return new File(System.getProperty("test.baseDir", "."), relativePath);
    }

    /** Load one of the example .alsx files. */
    static ProjectData loadXML(String relativePath) throws Exception {
        try (InputStream in = new FileInputStream(file(relativePath))) {
            return XMLInterface.read(in, new ProjectData().pdb);
        }
    }

    static ProjectData loadVL0() throws Exception {
        try (InputStream in = new FileInputStream(file("Examples/VL0_Example_3/VL0 Example3.vl0"))) {
            return VL0Reader.read(in, new ProjectData().pdb, NonSI.FOOT);
        }
    }

    static ProjectData loadGGP() throws Exception {
        try (InputStream in = new FileInputStream(file("Examples/VL0_Example_3/VL0 Example3.ggp"))) {
            return GGPReader.read(in, new ProjectData().pdb, NonSI.FOOT);
        }
    }

    /**
     * Run an analysis and return each table as its values in row-major order, keyed by
     * table name.
     */
    static Map<String, double[]> analyze(ProjectData data) throws Exception {
        FTableList tables = AnalysisThread.analyze(data, null);
        Map<String, double[]> result = new LinkedHashMap<>();
        for (Float64Table table : tables)
            result.put(table.getName().toString(), values(table));
        return result;
    }

    static double[] values(Float64Table table) {
        int dim = table.getDimensions();
        List<Integer64> pos = FastTable.newInstance();
        for (int i = 0; i < dim; ++i)
            pos.add(Integer64.ZERO);
        List<Double> out = new ArrayList<>();
        collect(table, pos, 0, out);
        return out.stream().mapToDouble(Double::doubleValue).toArray();
    }

    private static void collect(Float64Table table, List<Integer64> pos, int d, List<Double> out) {
        for (int i = 0; i < table.getNumBreakpoints(d); ++i) {
            pos.set(d, Integer64.valueOf(i));
            if (d == table.getDimensions() - 1)
                out.add(table.get(pos).doubleValue());
            else
                collect(table, pos, d + 1, out);
        }
    }
}
