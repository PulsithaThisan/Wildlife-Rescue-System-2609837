package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import wildliferescue.exception.UnableToCalculatePriorityException;
import wildliferescue.exception.UnableToCategorizePriorityException;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

class PriorityClassifierTest {
    private final PriorityClassifier classifier = new PriorityClassifier();

    @Test
    void calculatesScoresForConditionDangerQuantityAndRisk() throws Exception {
        assertEquals(86, classifier.priorityScore(AnimalCondition.INJURED, true, 4, RiskLevel.MEDIUM));
        assertEquals(48, classifier.priorityScore(AnimalCondition.DISPLACED, false, 2, RiskLevel.HIGH));
        assertEquals(22, classifier.priorityScore(AnimalCondition.ABANDONED, false, 1, RiskLevel.LOW));
    }

    @Test
    void validatesInputsAndCategorizesPriorityBoundaries() throws Exception {
        assertThrows(UnableToCalculatePriorityException.class,
                () -> classifier.priorityScore(null, false, 1, RiskLevel.LOW));
        assertThrows(UnableToCalculatePriorityException.class,
                () -> classifier.priorityScore(AnimalCondition.INJURED, false, 0, RiskLevel.LOW));
        assertThrows(UnableToCalculatePriorityException.class,
                () -> classifier.priorityScore(AnimalCondition.INJURED, false, 1, null));

        assertEquals(PriorityLevel.LOW, classifier.categorizeScore(34));
        assertEquals(PriorityLevel.MEDIUM, classifier.categorizeScore(35));
        assertEquals(PriorityLevel.HIGH, classifier.categorizeScore(60));
        assertEquals(PriorityLevel.CRITICAL, classifier.categorizeScore(80));
        assertThrows(UnableToCategorizePriorityException.class, () -> classifier.categorizeScore(-1));
        assertThrows(UnableToCategorizePriorityException.class, () -> classifier.categorizeScore(101));
    }
}
