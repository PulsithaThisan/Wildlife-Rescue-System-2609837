package wildliferescue.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import wildliferescue.TestFixtures;
import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.exception.TeamUnavailableException;
import wildliferescue.exception.UnableToEditTeamException;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.TeamStatus;

class RescueTeamTest {

    @Test
    void validatesConstructionAndReturnsDefensiveCollections() throws Exception {
        assertThrows(InvalidTeamInformationException.class,
                () -> new RescueTeam(" ", List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                        Set.of("capture"), Set.of(), 1));

        RescueTeam team = TestFixtures.team("T1", 2, Set.of(AnimalType.BIRD), Set.of("capture"),
                Set.of(TestFixtures.equipment("E1", EquipmentType.NET)));
        List<TeamMember> members = team.getMembers();
        Set<AnimalType> animals = team.getAnimalCategories();
        Set<String> skills = team.getSkills();
        Set<Equipment> equipment = team.getEquipment();
        members.clear();
        animals.clear();
        skills.clear();
        equipment.clear();

        assertEquals(1, team.getMembers().size());
        assertTrue(team.canHandle(AnimalType.BIRD));
        assertTrue(team.hasSkills(Set.of("capture")));
        assertTrue(team.hasEquipment(Set.of(EquipmentType.NET)));
        assertNotSame(members, team.getMembers());
    }

    @Test
    void tracksCapacityAndStatusAcrossAssignments() throws Exception {
        RescueTeam team = TestFixtures.team("T1", 1, Set.of(AnimalType.BIRD), Set.of("capture"), Set.of());

        team.addIncident("I-1");
        team.addIncident("I-1");
        assertEquals(1, team.getActiveIncidentCount());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertFalse(team.hasCapacity());
        assertThrows(TeamUnavailableException.class, () -> team.addIncident("I-2"));

        assertTrue(team.removeIncident("I-1"));
        assertFalse(team.removeIncident("I-1"));
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
        assertTrue(team.hasCapacity());
    }

    @Test
    void preventsRemovingFinalCapabilityAndProtectsReturnedWorkload() throws Exception {
        RescueTeam team = TestFixtures.team("T1", 2, Set.of(AnimalType.BIRD), Set.of("capture"), Set.of());
        team.addIncident("I-1");

        List<String> returnedAssignments = team.markUnavailable();
        returnedAssignments.clear();
        assertEquals(List.of("I-1"), team.getActiveIncidents());
        assertEquals(TeamStatus.UNAVAILABLE, team.getStatus());
        assertFalse(team.hasCapacity());
        assertThrows(UnableToEditTeamException.class, () -> team.removeSkill("capture"));
        assertThrows(UnableToEditTeamException.class, () -> team.removeAnimalCategory(AnimalType.BIRD));
        assertThrows(UnableToEditTeamException.class, () -> team.removeMember(team.getMembers().getFirst()));

        team.markAvailable();
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
    }

    @Test
    void normalizesSkillsAndReportsTeamCompatibility() throws Exception {
        RescueTeam team = TestFixtures.team("T1", 2, Set.of(AnimalType.MAMMAL), Set.of("capture"), Set.of());

        assertTrue(team.addSkill("  first aid "));
        assertFalse(team.addSkill("first aid"));
        assertThrows(UnableToEditTeamException.class, () -> team.addSkill("unknown"));
        assertTrue(team.canHandle(AnimalType.MAMMAL));
        assertFalse(team.canHandle(AnimalType.REPTILE));
        assertTrue(team.hasSkills(null));
        assertFalse(team.hasSkills(Set.of("water rescue")));

        Set<String> source = new HashSet<>(Set.of("handling"));
        RescueTeam copied = new RescueTeam("T2", List.of(TestFixtures.member("M2")),
                Set.of(AnimalType.BIRD), source, null, 1);
        source.clear();
        assertEquals(Set.of("handling"), copied.getSkills());
        assertTrue(copied.getEquipment().isEmpty());
    }

    @Test
    void refusesInvalidIncidentIdsAndWorkloadReduction() throws Exception {
        RescueTeam team = TestFixtures.team("T1", 2, Set.of(AnimalType.BIRD), Set.of("capture"), Set.of());
        assertThrows(IllegalArgumentException.class, () -> team.addIncident(" "));
        assertThrows(IllegalArgumentException.class, () -> team.removeIncident(null));

        team.addIncident("I-1");
        team.addIncident("I-2");
        assertThrows(UnableToEditTeamException.class, () -> team.setMaxSimulIncidents(1));
        team.setMaxSimulIncidents(3);
        assertEquals(1, team.getSpareCapacity());
    }
}
