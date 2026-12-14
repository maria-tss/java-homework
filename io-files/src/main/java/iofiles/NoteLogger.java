package iofiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

public final class NoteLogger {
    private NoteLogger() {
    }

    public static void appendLine(Path file, String line) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, line + System.lineSeparator(), UTF_8, CREATE, APPEND);
    }

    public static List<String> readAll(Path file) throws IOException {
        try {
            return Files.readAllLines(file, UTF_8);
        } catch (NoSuchFileException e) {
            return List.of();
        }
    }

    public static void main(String[] args) throws IOException {
        Path directory = Files.createTempDirectory("hw-notes-");
        Path log = directory.resolve("diary.txt");
        try {
            appendLine(log, "Первая запись");
            appendLine(log, "Вторая запись");
            System.out.println(readAll(log));
        } finally {
            Files.deleteIfExists(log);
            Files.deleteIfExists(directory);
        }
    }
}
