import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.js.tables.FTableList;
import jahuwaldt.js.tables.Float64Table;
import jahuwaldt.js.tables.CSVReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYDataset;
import org.jscience.mathematics.number.Integer64;
import org.junit.jupiter.api.Test;

/** The plots of result tables. */
class PlotTest {

    private static Float64Table oneDimensionalTable() throws Exception {
        String csv = "Test table\n\n\n\n4\nAlpha,CN\n-2.0,-0.1\n0.0,0.0\n2.0,0.1\n4.0,0.19\n";
        return new CSVReader().read(new java.io.ByteArrayInputStream(csv.getBytes("UTF-8"))).get(0);
    }

    private static Float64Table table(int dimensions) throws Exception {
        FTableList db;
        try (InputStream in = new FileInputStream(TestSupport.file("Examples/VL0_Example_3/Forces & Moments.csv"))) {
            db = new CSVReader().read(in);
        }
        for (int i = 0; i < db.size(); ++i) {
            if (db.get(i).getDimensions() == dimensions)
                return db.get(i);
        }
        throw new AssertionError("no table with " + dimensions + " dimensions");
    }

    private static JFreeChart chart(Float64Table table, boolean spline, double undefined) {
        List<Integer64> index = new ArrayList<>();
        int[] order = new int[table.getDimensions()];
        for (int i = 0; i < order.length; ++i) {
            index.add(Integer64.ZERO);
            order[i] = i;
        }
        return TablePlotWindow.createChart(table, java.text.NumberFormat.getInstance(),
                index, order, spline, undefined);
    }

    @Test
    void oneDimensionalTableIsOneCurveWithAnOptionalSpline() throws Exception {
        Float64Table table = oneDimensionalTable();
        XYDataset data = chart(table, false, Double.NaN).getXYPlot().getDataset();
        assertEquals(1, data.getSeriesCount());
        int n = table.getNumBreakpoints(0);
        assertEquals(n, data.getItemCount(0));
        for (int i = 0; i < n; ++i) {
            assertEquals(table.getBreakpoints(0).getValue(i), data.getXValue(0, i));
            assertEquals(table.getValue(List.of(Integer64.valueOf(i))), data.getYValue(0, i));
        }
        assertEquals(2, chart(table, true, Double.NaN).getXYPlot().getDataset().getSeriesCount());
    }

    @Test
    void twoDimensionalTableHasOneCurvePerFirstBreakpoint() throws Exception {
        Float64Table table = table(2);
        XYDataset data = chart(table, false, Double.NaN).getXYPlot().getDataset();
        assertEquals(table.getNumBreakpoints(0), data.getSeriesCount());
        for (int i = 0; i < data.getSeriesCount(); ++i) {
            for (int j = 0; j < table.getNumBreakpoints(1); ++j) {
                assertEquals(table.getValue(List.of(Integer64.valueOf(i), Integer64.valueOf(j))),
                        data.getYValue(i, j));
            }
        }
    }

    @Test
    void chartsCanBeWrittenAsPNGAndSVG() throws Exception {
        JFreeChart chart = chart(table(2), false, Double.NaN);
        java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
        ChartUtilities.writeChartAsPNG(png, chart, 640, 480);
        assertTrue(png.size() > 1000);
        String svg = AbstractPlotWindow.generateSVG(chart, 640, 480);
        assertTrue(svg.startsWith("<svg") && svg.contains("640") && svg.contains("480"));
    }
}
