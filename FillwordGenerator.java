package ru.fillword;

import java.util.*;

/** Builds a completely filled square word-search path grid. */
public final class FillwordGenerator {
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public record Cell(int row, int col) {}
    public record Placement(String word, List<Cell> cells) {}
    public record Result(int size, char[][] grid, List<Placement> placements) {}

    private record Candidate(long mask, int[] path) {}
    private record WordOptions(String word, List<Candidate> candidates) {}

    public Result generate(List<String> dictionary, int size) {
        validate(dictionary, size);
        List<WordOptions> options = new ArrayList<>();
        for (String word : dictionary) {
            List<Candidate> candidates = new ArrayList<>();
            for (int start = 0; start < size * size; start++) {
                int[] path = new int[word.length()];
                path[0] = start;
                enumerate(word, size, 1, start, 1L << start, path, candidates);
            }
            if (candidates.isEmpty()) {
                throw new IllegalArgumentException("Не удалось построить путь для слова: " + word);
            }
            options.add(new WordOptions(word, candidates));
        }

        // Longer words are considered first: this usually reduces the search tree.
        options.sort(Comparator.comparingInt((WordOptions o) -> o.word().length()).reversed());
        Candidate[] chosen = new Candidate[options.size()];
        if (!solve(options, 0L, chosen, 0)) {
            throw new IllegalArgumentException("Для этих слов невозможно построить полностью заполненную сетку " + size + "x" + size + ".");
        }

        char[][] grid = new char[size][size];
        List<Placement> placements = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            WordOptions option = options.get(i);
            Candidate candidate = chosen[i];
            List<Cell> cells = new ArrayList<>();
            for (int j = 0; j < candidate.path().length; j++) {
                int index = candidate.path()[j];
                int row = index / size;
                int col = index % size;
                grid[row][col] = option.word().charAt(j);
                cells.add(new Cell(row, col));
            }
            placements.add(new Placement(option.word(), cells));
        }
        return new Result(size, grid, placements);
    }

    private boolean solve(List<WordOptions> options, long occupied, Candidate[] chosen, int index) {
        if (index == options.size()) return Long.bitCount(occupied) == options.stream()
                .mapToInt(o -> o.word().length()).sum();

        WordOptions current = options.get(index);
        for (Candidate candidate : current.candidates()) {
            if ((occupied & candidate.mask()) == 0) {
                chosen[index] = candidate;
                if (solve(options, occupied | candidate.mask(), chosen, index + 1)) return true;
            }
        }
        chosen[index] = null;
        return false;
    }

    private void enumerate(String word, int size, int position, int current,
                           long used, int[] path, List<Candidate> result) {
        if (position == word.length()) {
            result.add(new Candidate(used, path.clone()));
            return;
        }
        int row = current / size;
        int col = current % size;
        for (int[] direction : DIRECTIONS) {
            int nextRow = row + direction[0];
            int nextCol = col + direction[1];
            if (nextRow < 0 || nextRow >= size || nextCol < 0 || nextCol >= size) continue;
            int next = nextRow * size + nextCol;
            long bit = 1L << next;
            if ((used & bit) != 0) continue;
            path[position] = next;
            enumerate(word, size, position + 1, next, used | bit, path, result);
        }
    }

    private void validate(List<String> dictionary, int size) {
        if (size < 3 || size > 6) throw new IllegalArgumentException("Размер сетки должен быть от 3 до 6.");
        if (dictionary == null || dictionary.isEmpty()) throw new IllegalArgumentException("Список слов не должен быть пустым.");
        int total = 0;
        for (String raw : dictionary) {
            if (raw == null || raw.isBlank()) throw new IllegalArgumentException("В словаре найдено пустое слово.");
            String word = raw.trim().toUpperCase(Locale.forLanguageTag("ru"));
            if (!word.matches("[А-ЯЁ]+")) throw new IllegalArgumentException("Используйте только русские буквы: " + raw);
            total += word.length();
        }
        if (total != size * size) {
            throw new IllegalArgumentException("Сумма длин слов должна равняться числу клеток: нужно " + (size * size) + ", получено " + total + ".");
        }
    }
}
