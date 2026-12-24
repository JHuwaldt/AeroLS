import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.Window;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** The application opens its main window. Skipped without a display. */
class AppTest {

    @Test
    void mainWindowOpens() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            try {
                new AeroLS();
                boolean found = false;
                for (Window w : Window.getWindows())
                    found |= w instanceof AppWindow && w.isShowing();
                assertTrue(found);
            } catch (Exception e) {
                throw new AssertionError(e);
            } finally {
                for (Window w : Window.getWindows())
                    w.dispose();
            }
        });
    }
}
