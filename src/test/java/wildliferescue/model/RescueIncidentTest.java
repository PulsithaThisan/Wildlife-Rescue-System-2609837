package wildliferescue.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

class RescueIncidentTest {

    @Test
    void derivesSkillsAndProtectsRequirementCollections() {
        Set<EquipmentType> requirements = new HashSet<>(Set.of(EquipmentType.NET, EquipmentType.FIRST_AID));
        RescueIncident incident = new RescueIncident("I-1", AnimalType.BIRD, AnimalCondition.INJURED,
                "  Central Park  ", RiskLevel.HIGH, 2, true, requirements,
                new Reporter("Alex", "0712345678", "alex@example.com", false));
        requirements.clear();

        assertEquals("Central Park", incident.getLocation());
        assertEquals(Set.of(EquipmentType.NET, EquipmentType.FIRST_AID), incident.getRequiredEquipment());
        assertEquals(Set.of("capture", "first aid"), incident.getRequiredSkills());
        assertThrows(UnsupportedOperationException.class, () -> incident.getRequiredSkills().clear());
        assertThrows(UnsupportedOperationException.class, () -> incident.getRequiredEquipment().clear());

        incident.setPriority(PriorityLevel.HIGH, 70);
        incident.setStatus(IncidentStatus.ASSIGNED);
        incident.setTeamAssigned("TEAM-0001");
        assertEquals(70, incident.getPriorityScore());
        assertEquals(PriorityLevel.HIGH, incident.getPriorityLevel());
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals("TEAM-0001", incident.getRescueTeam());
    }
}
