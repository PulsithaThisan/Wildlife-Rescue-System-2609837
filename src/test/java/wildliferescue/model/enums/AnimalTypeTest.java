package wildliferescue.model.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import wildliferescue.exception.InvalidAnimalTypeException;

class AnimalTypeTest {

    @Test
    void validatesTypeWithoutCaseOrWhitespaceSensitivity() throws Exception {
        assertEquals(AnimalType.BIRD, AnimalType.validateType(" bird "));
        assertEquals(AnimalType.MAMMAL, AnimalType.validateType("MAMMAL"));
        assertThrows(InvalidAnimalTypeException.class, () -> AnimalType.validateType(null));
        assertThrows(InvalidAnimalTypeException.class, () -> AnimalType.validateType(" "));
        assertThrows(InvalidAnimalTypeException.class, () -> AnimalType.validateType("fish"));
    }
}
