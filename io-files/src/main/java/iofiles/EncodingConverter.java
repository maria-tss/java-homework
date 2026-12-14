package iofiles;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class EncodingConverter {
    private EncodingConverter() {
    }

    public static boolean convertToUtf8(Path source, Path target, Charset sourceCharset) throws IOException {
        if (source == null || target == null || sourceCharset == null) {
            return false;
        }
        String text;
        try {
            text = Files.readString(source, sourceCharset);
        } catch (NoSuchFileException | MalformedInputException e) {
            return false;
        }
        Files.writeString(target, text, UTF_8);
        return true;
    }

    public static void main(String[] args) throws IOException {
        Charset windows1251 = Charset.forName("Windows-1251");
        Path directory = Files.createTempDirectory("hw-encoding-");
        Path source = directory.resolve("legacy_1251.txt");
        Path target = directory.resolve("converted_utf8.txt");
        Path invalidTarget = directory.resolve("should_not_exist.txt");
        try {
            Files.writeString(source, "Привет, Java 21!", windows1251);
            boolean converted = convertToUtf8(source, target, windows1251);
            System.out.println("Успешно: " + converted);
            if (converted) {
                System.out.println(Files.readString(target, UTF_8));
            }
            boolean invalid = convertToUtf8(source, invalidTarget, UTF_8);
            System.out.println("Битая кодировка: " + invalid + ", файл создан: " + Files.exists(invalidTarget));
        } finally {
            Files.deleteIfExists(invalidTarget);
            Files.deleteIfExists(target);
            Files.deleteIfExists(source);
            Files.deleteIfExists(directory);
        }
    }
}
