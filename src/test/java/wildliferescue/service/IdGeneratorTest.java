package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IdGeneratorTest {

    @Test
    void generatesSequentialZeroPaddedIds() {
        IdGenerator generator = new IdGenerator("CASE", 0);

        assertEquals("CASE-0001", generator.nextId());
        assertEquals("CASE-0002", generator.nextId());
    }

    @Test
    void onlyAdvancesWhenExistingNumberIsHigher() {
        IdGenerator generator = new IdGenerator("CASE", 4);
        generator.updateIfHigher(2);
        assertEquals("CASE-0005", generator.nextId());

        generator.updateIfHigher(9);
        assertEquals("CASE-0010", generator.nextId());
    }
}
