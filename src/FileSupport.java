import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.*;
import java.util.List;

public class FileSupport {

    public static List<String> loadFile(Path path) throws IOException {
        return Files.readAllLines(path, Charset.defaultCharset());
    }

    public static void saveFile(Path path, List<String> lines) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, lines, Charset.defaultCharset(),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public static Path pathForBaseName(String baseName) {
        if (!baseName.toLowerCase().endsWith(".txt")) {
            baseName = baseName + ".txt";
        }
        return Paths.get("src").resolve(baseName);
    }
}
