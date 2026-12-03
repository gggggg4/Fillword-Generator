package ru.fillword;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void main(String[] args) throws IOException {
        Path input = args.length > 0 ? Path.of(args[0]) : Path.of("input.json");
        if (!Files.exists(input)) {
            System.err.println("Файл не найден: " + input.toAbsolutePath());
            System.err.println("Создайте input.json по примеру из README.md.");
            System.exit(1);
        }
        Map<?, ?> data = GSON.fromJson(Files.readString(input, StandardCharsets.UTF_8), Map.class);
        List<String> dictionary = ((List<?>) data.get("dictionary")).stream().map(String::valueOf).toList();
        int size = ((Number) data.get("size")).intValue();

        FillwordGenerator.Result result = new FillwordGenerator().generate(dictionary, size);
        printGrid(result.grid());
        System.out.println("\nКоординаты слов (нумерация с 1):");
        for (FillwordGenerator.Placement placement : result.placements()) {
            System.out.print(placement.word() + ": ");
            System.out.println(placement.cells().stream()
                    .map(c -> "(" + (c.row() + 1) + "," + (c.col() + 1) + ")")
                    .reduce((a, b) -> a + " -> " + b).orElse(""));
        }
        System.out.println("\nJSON:");
        System.out.println(GSON.toJson(result));
    }

    private static void printGrid(char[][] grid) {
        System.out.println("Сетка:");
        for (char[] row : grid) {
            for (char cell : row) System.out.print(cell + " ");
            System.out.println();
        }
    }
}
