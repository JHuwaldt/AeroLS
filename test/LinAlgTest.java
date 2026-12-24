import static org.junit.jupiter.api.Assertions.*;

import jahuwaldt.tools.math.LinAlg;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** The linear algebra routines of the bundled library.  Matrices are indexed [column][row]. */
class LinAlgTest {

    /** A matrix with no particular structure, so that factoring it swaps rows. */
    private static double[][] matrix(int n, Random random) {
        double[][] a = new double[n][n];
        for (double[] column : a)
            for (int i = 0; i < n; ++i)
                column[i] = 2 * random.nextDouble() - 1;
        return a;
    }

    private static float[] toFloat(double[] v) {
        float[] out = new float[v.length];
        for (int i = 0; i < v.length; ++i)
            out[i] = (float) v[i];
        return out;
    }

    private static float[][] toFloat(double[][] a) {
        float[][] out = new float[a.length][];
        for (int i = 0; i < a.length; ++i)
            out[i] = toFloat(a[i]);
        return out;
    }

    @Test
    void solvesTheSystemAndItsTranspose() {
        Random random = new Random(1);
        for (int n = 1; n <= 6; ++n) {
            for (int trial = 0; trial < 20; ++trial) {
                double[][] a = matrix(n, random);
                double[] x = new double[n], b = new double[n], bt = new double[n];
                for (int i = 0; i < n; ++i)
                    x[i] = i + 1;
                for (int j = 0; j < n; ++j) {
                    for (int i = 0; i < n; ++i) {
                        b[i] += a[j][i] * x[j];
                        bt[j] += a[j][i] * x[i];
                    }
                }

                double[][] lu = java.util.Arrays.stream(a).map(double[]::clone).toArray(double[][]::new);
                float[][] luf = toFloat(a);
                float[] bf = toFloat(b), btf = toFloat(bt);
                int[] ipvt = new int[n], ipvtf = new int[n];
                assertEquals(0, LinAlg.gefa(lu, n, n, ipvt));
                assertEquals(0, LinAlg.gefa(luf, n, n, ipvtf));
                LinAlg.gesl(lu, n, n, ipvt, b, 0);
                LinAlg.gesl(lu, n, n, ipvt, bt, 1);
                LinAlg.gesl(luf, n, n, ipvtf, bf, 0);
                LinAlg.gesl(luf, n, n, ipvtf, btf, 1);

                assertArrayEquals(x, b, 1e-8, "a*x=b, n=" + n);
                assertArrayEquals(x, bt, 1e-8, "trans(a)*x=b, n=" + n);
                assertArrayEquals(toFloat(x), bf, 0.05f, "float a*x=b, n=" + n);
                assertArrayEquals(toFloat(x), btf, 0.05f, "float trans(a)*x=b, n=" + n);
            }
        }
    }

    @Test
    void gefaReportsAZeroPivotInAnyColumn() {
        //  A zero column k makes u[k][k] zero; the result is k+1 so that 0 means success.
        for (int n = 1; n <= 4; ++n) {
            for (int k = 0; k < n; ++k) {
                double[][] a = new double[n][n];
                for (int i = 0; i < n; ++i) {
                    if (i != k)
                        a[i][i] = 1;
                }
                assertEquals(k + 1, LinAlg.gefa(toFloat(a), n, n, new int[n]), "float, n=" + n);
                assertEquals(k + 1, LinAlg.gefa(a, n, n, new int[n]), "n=" + n);
            }
        }
    }

    @Test
    void invertRejectsASingularMatrix() {
        assertThrows(IllegalArgumentException.class,
                () -> LinAlg.invert(new double[][]{{0, 0}, {1, 1}}));
        assertThrows(IllegalArgumentException.class,
                () -> LinAlg.invert(new float[][]{{0, 0}, {1, 1}}));
    }
}
