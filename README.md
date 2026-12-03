# Fillword Generator (Java)

A Java 17 console application that generates a completely filled square Fillword grid from a list of Russian words.

## Assignment rules implemented

- Supported grid sizes: 3x3, 4x4, 5x5 and 6x6.
- Every dictionary word is placed exactly once.
- Letters of a word occupy consecutive orthogonally adjacent cells (up, down, left or right).
- A word may turn at any cell.
- Diagonal moves are forbidden.
- A cell cannot be used more than once, either within one word or by different words.
- The grid contains no empty cells and no random filler characters.
- The program prints the grid and the ordered coordinates of every word.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer

## Input

Edit `input.json`:

```json
{
  "size": 5,
  "dictionary": ["ловкость", "кнут", "бабочка", "ад", "гиря"]
}
```

The sum of all word lengths must equal `size * size`. Words must contain Russian letters only.

## Run

```bash
mvn clean test
mvn package
java -jar target/fillword-generator-1.0.0.jar input.json
```

If no file argument is supplied, the application reads `input.json` from the project directory.

## Output

The console displays the generated grid, then each word's path. Coordinates are one-based: `(row, column)`. A JSON representation of the result is printed at the end. A sample result for the included input is saved in `example-output.txt`.

## Algorithm

For each word, the program enumerates every self-avoiding path of the required length on the square grid. A path can move only to an orthogonal neighbour. It then uses backtracking to select one path per word so that selected paths do not overlap. Because the total number of letters is checked against the number of cells, a successful non-overlapping placement fills the entire grid.

The search is exponential in the worst case, as expected for a combinatorial placement problem. The implementation is intended for the assignment's small grids (up to 6x6).

## Example from the assignment

The supplied example uses a 5x5 grid and the words `ловкость`, `кнут`, `бабочка`, `ад`, `гиря` (25 letters in total). Run it with the included `input.json`.
