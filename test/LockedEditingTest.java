import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import jahuwaldt.swing.MDIApplication;
import javax.swing.AbstractButton;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** The model can't be changed while it is being analyzed. Skipped without a display. */
class LockedEditingTest {

    @Test
    void editingIsDisabledUntilTheAnalysisEnds() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        AppWindow[] window = new AppWindow[1];
        List<AbstractButton> editing = new ArrayList<>();
        List<AbstractButton> other = new ArrayList<>();

        //  The results window creates the application object, of which there may be only one,
        //  so put back whatever was there for the other tests.
        Field instance = MDIApplication.class.getDeclaredField("instance");
        instance.setAccessible(true);
        Object previous = instance.get(null);
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    window[0] = AppWindow.newWindowFromDataFiles(
                            new File("Examples/VL0_Example_3/VL0 Example3.alsx"));
                } catch (Exception e) {
                    throw new AssertionError(e);
                }
                findControls(window[0], editing, other);
                assertEquals(8, editing.size());
                editing.forEach(b -> assertTrue(b.isEnabled(), b.getText()));

                window[0].handleAnalyze(null);

                //  Nothing can be enabled again before this event has been handled.
                editing.forEach(b -> assertFalse(b.isEnabled(), b.getText()));
                other.forEach(b -> assertTrue(b.isEnabled(), b.getText()));
            });
            window[0].analysisThread.join();
            SwingUtilities.invokeAndWait(
                    () -> editing.forEach(b -> assertTrue(b.isEnabled(), b.getText())));

        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window w : Window.getWindows())
                    if (w == window[0] || w instanceof TableWindow)
                        w.dispose();
            });
            instance.set(null, previous);
        }
    }

    /** Sort the toolbar buttons and the main menu items by whether they change the model. */
    private static void findControls(AppWindow window, List<AbstractButton> editing,
            List<AbstractButton> other) {
        List<String> names = List.of("Set Refs", "Add Comp", "Del Comp", "Add Wing Seg",
                "Del Segment", "Open...", "Test Conditions", "Analyze");
        List<AbstractButton> all = new ArrayList<>();
        Container content = window.getContentPane();
        for (Component c : content.getComponents())
            if (c instanceof JToolBar)
                for (Component b : ((JToolBar)c).getComponents())
                    all.add((AbstractButton)b);
        for (int i = 0; i < window.getJMenuBar().getMenuCount(); ++i) {
            JMenu menu = window.getJMenuBar().getMenu(i);
            for (int j = 0; j < menu.getItemCount(); ++j) {
                JMenuItem item = menu.getItem(j);
                if (item != null && List.of("Save", "Close", "Open...", "Test Conditions",
                        "Analyze").contains(item.getText()))
                    all.add(item);
            }
        }
        all.forEach(b -> (names.contains(b.getText()) ? editing : other).add(b));
    }
}
