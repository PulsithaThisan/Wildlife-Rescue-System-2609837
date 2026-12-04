package wildliferescue.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.exception.TeamLoadingException;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.TeamStatus;
import wildliferescue.service.EquipmentManager;
import wildliferescue.service.MemberManager;
import wildliferescue.service.TeamManager;

class LoadTeamDataTest {

    private static final String HEADER =
            "id,members,animalCategories,skills,equipment,activeIncidentIds,status,maxIncidents";

    @TempDir
    Path tempDir;

    private Path csvFile;
    private MemberManager memberManager;
    private EquipmentManager equipmentManager;

    @BeforeEach
    void setUp() throws Exception {
        csvFile = tempDir.resolve("teams.csv");
        memberManager = new MemberManager(tempDir.resolve("members.csv"));
        equipmentManager = new EquipmentManager(tempDir.resolve("equipment.csv"));
        memberManager.addMember("Alex Rescue", "0712345678", "alex@example.com", "Handler");
        memberManager.addMember("Sam Helper", "0723456789", "sam@example.com", "Tracker");
        equipmentManager.addEquipment("Rescue Net", "NET-1", EquipmentType.NET);
    }

    @Test
    void loadsTeamRelationsAndSavedStateAndContinuesIdsAfterHighestLoadedId() throws Exception {
        TeamManager manager = load(
                " TEAM-0009 , SM-0001;SM-0002 , mammal;BIRD , Capture; handling , E-0001 , I-0012;I-0013 , ASSIGNED , 3 ");

        RescueTeam team = manager.searchTeam("TEAM-0009");
        assertEquals(Set.of(memberManager.searchMember("SM-0001"), memberManager.searchMember("SM-0002")),
                Set.copyOf(team.getMembers()));
        assertEquals(Set.of(AnimalType.MAMMAL, AnimalType.BIRD), team.getAnimalCategories());
        assertEquals(Set.of("capture", "handling"), team.getSkills());
        Equipment equipment = equipmentManager.searchEquipment("E-0001");
        assertEquals(Set.of(equipment), team.getEquipment());
        assertEquals(java.util.List.of("I-0012", "I-0013"), team.getActiveIncidents());
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertEquals(3, team.getMaxNoSimulIncidents());
        assertEquals("TEAM-0010", manager.registerTeam(
                java.util.List.of(memberManager.searchMember("SM-0001")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 1).getTeamID());
    }

    @Test
    void acceptsEmptyEquipmentAndActiveIncidentsAndSkipsBlankRows() throws Exception {
        TeamManager manager = load("", "   ",
                "TEAM-0001,SM-0001,REPTILE,handling,,,AVAILABLE,1");
        RescueTeam team = manager.searchTeam("TEAM-0001");

        assertEquals(1, manager.getAllTeams().size());
        assertTrue(team.getEquipment().isEmpty());
        assertTrue(team.getActiveIncidents().isEmpty());
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
        assertEquals(1, team.getMaxNoSimulIncidents());
    }

    @Test
    void rejectsRowsWithAnIncorrectNumberOfFields() throws Exception {
        TeamLoadingException exception = assertThrows(TeamLoadingException.class,
                () -> load("TEAM-0001,SM-0001"));

        assertTrue(exception.getMessage().contains("expected 8 fields"));
    }

    @Test
    void rejectsInvalidIdsReferencesCategoriesSkillsStatusAndCapacity() throws Exception {
        assertRejected(0, "TEAM-1");
        assertRejected(1, "SM-9999");
        assertRejected(2, "UNKNOWN_ANIMAL");
        assertRejected(3, "unknown-skill");
        assertRejected(4, "E-9999");
        assertRejected(6, "NOT_A_STATUS");
        assertRejected(7, "not-a-number");
        assertRejected(7, "0");
    }

    @Test
    void rejectsDuplicateTeamIds() throws Exception {
        TeamLoadingException exception = assertThrows(TeamLoadingException.class,
                () -> load(row(), row()));

        assertTrue(exception.getMessage().contains("duplicate ID"));
    }

    private TeamManager load(String... rows) throws Exception {
        String content = HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), rows) + System.lineSeparator();
        Files.writeString(csvFile, content);
        return new LoadTeamData(csvFile).LoadTeamData(memberManager, equipmentManager);
    }

    private void assertRejected(int field, String value) throws Exception {
        String[] fields = validFields();
        fields[field] = value;
        assertThrows(TeamLoadingException.class, () -> load(String.join(",", fields)));
    }

    private static String row() {
        return String.join(",", validFields());
    }

    private static String[] validFields() {
        return new String[] {
            "TEAM-0001", "SM-0001", "MAMMAL", "handling", "", "", "AVAILABLE", "2"
        };
    }
}
