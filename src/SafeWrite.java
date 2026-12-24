import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Writes files so that an existing file is left as it was if writing fails: the output
 * goes to a new file beside it, which replaces it only when complete.
 */
final class SafeWrite {

    /** Writes the contents of a file. */
    interface Writer {
        void write(OutputStream out) throws IOException;
    }

    /**
     * Write the given file.
     *
     * @param file The file to create or replace.
     * @param writer Writes the contents.
     * @throws IOException if the file is write protected or can't be written.
     */
    static void write(File file, Writer writer) throws IOException {
        File target = file.getCanonicalFile();
        if (target.exists() && !target.canWrite())
            throw new IOException("Can not write to \"" + file.getName() + "\". It is write protected.");

        File temp = new File(target.getParentFile(), "." + target.getName() + "." + System.nanoTime() + ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp.toPath())) {
                writer.write(out);
            }
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp.toPath());
        }
    }

    private SafeWrite() { }
}
