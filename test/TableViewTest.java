import static org.junit.jupiter.api.Assertions.*;

import java.text.NumberFormat;
import jahuwaldt.swing.DecimalField;
import org.junit.jupiter.api.Test;

/** Table views show small values, and take them back. */
class TableViewTest {

    @Test
    void smallValuesAreNotShownAsZero() throws Exception {
        NumberFormat format = TableViewWindow.valueFormat();
        for (double value : new double[] {0, 1.234567e-7, -0.000012345, 5.729577951, 12345678.9}) {
            String text = format.format(value);
            double shown = format.parse(text).doubleValue();
            assertEquals(value, shown, 1e-5 * Math.abs(value), text);
            //  The cell editor accepts the text it is given.
            DecimalField field = new DecimalField(8, format);
            field.setText(text);
            assertEquals(text, field.getText());
            assertEquals(shown, field.getValue());
        }
    }
}
