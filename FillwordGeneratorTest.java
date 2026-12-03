package ru.fillword;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FillwordGeneratorTest {
    @Test
    void createsFullGridForSpecificationExample() {
        var result = new FillwordGenerator().generate(
                List.of("ловкость", "кнут", "бабочка", "ад", "гиря"), 5);
        assertEquals(5, result.grid().length);
        assertEquals(5, result.placements().size());
        assertEquals(25, result.placements().stream().mapToInt(p -> p.cells().size()).sum());
        assertTrue(result.placements().stream().allMatch(p -> p.cells().size() == p.word().length()));
    }

    @Test
    void rejectsWrongTotalLength() {
        assertThrows(IllegalArgumentException.class,
                () -> new FillwordGenerator().generate(List.of("кот", "дом"), 3));
    }
}
