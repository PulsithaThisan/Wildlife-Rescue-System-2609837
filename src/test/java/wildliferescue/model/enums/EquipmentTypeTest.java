package wildliferescue.model.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class EquipmentTypeTest {

    @Test
    void exposesSkillsForEveryEquipmentType() {
        assertEquals(List.of(
                "climbing", "handling", "capture", "trapping",
                "hazard handling", "first aid", "water rescue", "night rescue"),
                EquipmentType.getAllSkills());
    }

    @Test
    void recognizesOnlyExactEquipmentSkills() {
        assertTrue(EquipmentType.isValidSkill("capture"));
        assertTrue(EquipmentType.isValidSkill("first aid"));
        assertFalse(EquipmentType.isValidSkill("Capture"));
        assertFalse(EquipmentType.isValidSkill("unknown"));
    }
}
