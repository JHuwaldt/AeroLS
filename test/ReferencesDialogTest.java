import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** The references dialog changes nothing unless "Done" is clicked. Skipped without a display. */
class ReferencesDialogTest implements ParamNames {

    private static <T> void find(Container container, Class<T> type, List<T> found) {
        for (Component child : container.getComponents()) {
            if (type.isInstance(child))
                found.add(type.cast(child));
            else if (child instanceof Container)
                find((Container) child, type, found);
        }
    }

    //  Type a new name and reference area without pressing Enter, then click the button.
    private static void typeAndClick(AppWindow window, ProjectData data, String button)
            throws Exception {
        ReferencesDialog dialog = new ReferencesDialog(window, "Set References", data.pdb);
        List<JTextField> fields = new ArrayList<>();
        find(dialog.getContentPane(), JTextField.class, fields);
        fields.get(0).setText("renamed");
        fields.get(1).setText("42");    //  Sref is the first parameter after the name.
        List<JButton> buttons = new ArrayList<>();
        find(dialog.getContentPane(), JButton.class, buttons);
        buttons.stream().filter(b -> button.equals(b.getText()))
                .findFirst().ifPresent(AbstractButton::doClick);
        assertFalse(dialog.isDisplayable(), button + " closes the dialog");
    }

    @Test
    void everyInputHasAToolTip() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            AppWindow window = null;
            try {
                window = new AppWindow();
                ReferencesDialog dialog = new ReferencesDialog(window, "Set References",
                        new ProjectData().pdb);
                List<JLabel> labels = new ArrayList<>();
                find(dialog.getContentPane(), JLabel.class, labels);
                long tips = labels.stream().filter(l -> l.getToolTipText() != null).count();
                assertEquals(7, tips, "model name and six references");
                dialog.dispose();
            } catch (Exception e) {
                throw new AssertionError(e);
            } finally {
                if (window != null)
                    window.dispose();
            }
        });
    }

    @Test
    void onlyDoneChangesTheReferences() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            AppWindow window = null;
            try {
                window = new AppWindow();
                ProjectData data = new ProjectData();
                String name = window.getModelName();
                double area = data.pdb.get(SREF).getValue();

                typeAndClick(window, data, "Cancel");
                assertEquals(area, data.pdb.get(SREF).getValue());
                assertEquals(name, window.getModelName());

                typeAndClick(window, data, "Done");
                assertEquals(42, data.pdb.get(SREF).getValue());
                assertEquals("renamed", window.getModelName());
            } catch (Exception e) {
                throw new AssertionError(e);
            } finally {
                if (window != null)
                    window.dispose();
            }
        });
    }
}
