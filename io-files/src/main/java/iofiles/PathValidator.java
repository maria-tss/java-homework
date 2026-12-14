package iofiles;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public final class PathValidator {
    private PathValidator() {
    }

    public static Path resolveSafe(Path baseDir, String relativeFile) {
        if (baseDir == null || relativeFile == null || relativeFile.isEmpty()) {
            return null;
        }
        try {
            Path relative = baseDir.getFileSystem().getPath(relativeFile);
            if (relative.isAbsolute()) {
                return null;
            }
            Path result = baseDir.resolve(relativeFile).normalize();
            Path base = baseDir.toAbsolutePath().normalize();
            return result.toAbsolutePath().normalize().startsWith(base) ? result : null;
        } catch (InvalidPathException e) {
            return null;
        }
    }

    public static void main(String[] args) {
        Path base = Path.of("workspace", "reports").toAbsolutePath().normalize();
        System.out.println(resolveSafe(base, "2026/q1.txt"));
        System.out.println(resolveSafe(base, "../../etc/passwd"));
    }
}
