import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Closing, quitting and opening offer to save changes. Skipped without a display. */
class UnsavedChangesTest {

    @TempDir
    Path dir;

    private interface Body {
        void run() throws Exception;
    }

    private static void onEventThread(Body body) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            try {
                body.run();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
    }

    private AppWindow openExample() throws Exception {
        File copy = dir.resolve("model.alsx").toFile();
        Files.copy(new File("Examples/VL0_Example_3/VL0 Example3.alsx").toPath(), copy.toPath());
        return AppWindow.newWindowFromDataFiles(copy);
    }

    private static void close(AppWindow window) {
        window.dispatchEvent(new WindowEvent(window, WindowEvent.WINDOW_CLOSING));
    }

    @Test
    void newAndOpenedModelsAreUnchanged() throws Exception {
        onEventThread(() -> {
            AppWindow blank = new AppWindow();
            AppWindow opened = openExample();
            try {
                assertFalse(blank.isModified());
                assertFalse(opened.isModified());
                opened.savePrompt = () -> fail("nothing to ask about");
                close(opened);
                assertFalse(opened.isDisplayable());
            } finally {
                blank.dispose();
                opened.dispose();
            }
        });
    }

    @Test
    void changedModelIsKeptOnCancelAndSavedOnSave() throws Exception {
        onEventThread(() -> {
            AppWindow window = openExample();
            try {
                File file = dir.resolve("model.alsx").toFile();
                byte[] original = Files.readAllBytes(file.toPath());
                window.setModelName("changed");
                assertTrue(window.isModified());

                window.savePrompt = () -> AppWindow.CANCEL;
                close(window);
                assertTrue(window.isDisplayable());
                assertFalse(window.mayDiscard(), "cancels a quit");

                window.savePrompt = () -> AppWindow.DONT_SAVE;
                assertTrue(window.mayDiscard());
                assertArrayEquals(original, Files.readAllBytes(file.toPath()));

                window.savePrompt = () -> AppWindow.SAVE;
                close(window);
                assertFalse(window.isDisplayable());
                assertTrue(Files.readString(file.toPath()).contains("changed"));
                assertFalse(window.isModified());
            } finally {
                window.dispose();
            }
        });
    }
}
