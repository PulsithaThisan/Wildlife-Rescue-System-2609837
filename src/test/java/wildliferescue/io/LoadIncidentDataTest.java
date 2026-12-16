package wildliferescue.io;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.exception.IncidentLoadingException;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.TeamManager;

class LoadIncidentDataTest {

    private static final String HEADER =
            "id,animal,condition,location,risk,animals,immediate,requirements,status,priority,score,team,name,phone,email,staff";

    @TempDir
    Path tempDir;

    private Path csvFile;
    private TeamManager teamManager;

    @BeforeEach
    void setUp() throws Exception {
        csvFile = tempDir.resolve("incidents.csv");
        teamManager = new TeamManager(tempDir.resolve("teams.csv"));
    }

    @Test
    void loadsValidIncidentsAndContinuesIdsAfterHighestLoadedId() throws Exception {
        RescueTeam team = registerTeam();
        String pending = row("I-0002", "bird", "injured", " North Park ", "low", "1",
                "TRUE", " net ; first_aid ", "pending_assignment", "low", "20", "",
                "Alex Rescue", "0712345678", "alex@example.com", "false");
        String assigned = row("I-0009", "MAMMAL", "TRAPPED", "South Park", "HIGH", "3",
                "false", "NET", "ASSIGNED", "CRITICAL", "80", team.getTeamID(),
                "Sam Helper", "0723456789", "sam@example.com", "true");

        IncidentManager manager = load(pending, "", assigned);
        RescueIncident loadedPending = manager.searchIncident("I-0002");
        RescueIncident loadedAssigned = manager.searchIncident("I-0009");

        assertEquals(2, manager.getAllIncidents().size());
        assertEquals("North Park", loadedPending.getLocation());
        assertEquals(Set.of(EquipmentType.NET, EquipmentType.FIRST_AID), loadedPending.getRequiredEquipment());
        assertTrue(loadedPending.getImmediateDanger());
        assertEquals(IncidentStatus.PENDING_ASSIGNMENT, loadedPending.getStatus());
        assertEquals(team.getTeamID(), loadedAssigned.getRescueTeam());
        assertEquals("Staff Reporter", loadedAssigned.getReporter().getRoleDescription());
        assertEquals(PriorityLevel.CRITICAL, loadedAssigned.getPriorityLevel());
        RescueIncident next = manager.reportIncident(AnimalType.BIRD, AnimalCondition.ABANDONED,
                "West Park", RiskLevel.LOW, 1, false, Set.of(), loadedPending.getReporter());
        assertEquals("I-0010", next.getIncidentID());
    }

    @Test
    void acceptsEmptyRequirementsAndSkipsBlankRows() throws Exception {
        IncidentManager manager = load("", row());
        RescueIncident incident = manager.searchIncident("I-0001");

        assertEquals(1, manager.getAllIncidents().size());
        assertTrue(incident.getRequiredEquipment().isEmpty());
        assertFalse(incident.getImmediateDanger());
        assertEquals("Public Reporter", incident.getReporter().getRoleDescription());
    }

    @Test
    void rejectsRowsWithAnIncorrectNumberOfFields() throws Exception {
        IncidentLoadingException exception = assertThrows(IncidentLoadingException.class,
                () -> load("I-0001,BIRD"));

        assertTrue(exception.getMessage().contains("expected 16 fields"));
    }

    @Test
    void rejectsInvalidEnumValues() throws Exception {
        for (int field : List.of(1, 2, 4, 8, 9)) {
            assertRejected(field, "NOT_A_VALUE");
        }
    }

    @Test
    void rejectsInvalidIdsReporterFieldsAndBlankLocations() throws Exception {
        assertRejected(0, "I-12");
        assertRejected(3, " ");
        assertRejected(12, "Alex1");
        assertRejected(13, "123");
        assertRejected(14, "not-an-email");
    }

    @Test
    void rejectsInvalidAndUnknownAssignedTeams() throws Exception {
        assertRejected(11, "TEAM-1");
        IncidentLoadingException exception = assertThrows(IncidentLoadingException.class,
                () -> load(row("I-0001", "BIRD", "INJURED", "Park", "LOW", "1", "false", "",
                        "ASSIGNED", "LOW", "20", "TEAM-9999", "Alex Rescue", "0712345678",
                        "alex@example.com", "false")));
        assertTrue(exception.getMessage().contains("team TEAM-9999 does not exist"));
    }

    @Test
    void rejectsStatusAndAssignmentMismatches() throws Exception {
        RescueTeam team = registerTeam();
        for (IncidentStatus status : List.of(IncidentStatus.ASSIGNED, IncidentStatus.COMPLETED,
                IncidentStatus.CANCELED)) {
            String[] fields = validFields();
            fields[8] = status.name();
            fields[11] = team.getTeamID();
            assertEquals(status, load(String.join(",", fields)).searchIncident("I-0001").getStatus());
            if (status != IncidentStatus.CANCELED) {
                assertRejected(8, status.name());
            }
        }
        assertRejected(8, "PENDING_ASSIGNMENT", 11, "TEAM-0001");
    }

    @Test
    void loadsCanceledIncidentsWithoutATeam() throws Exception {
        String[] fields = validFields();
        fields[8] = IncidentStatus.CANCELED.name();

        RescueIncident incident = load(String.join(",", fields)).searchIncident("I-0001");

        assertEquals(IncidentStatus.CANCELED, incident.getStatus());
        assertNull(incident.getRescueTeam());
    }

    @Test
    void rejectsInvalidAnimalCountsAndPriorityScores() throws Exception {
        assertRejected(5, "not-a-number");
        assertRejected(5, "0");
        assertRejected(10, "not-a-number");
        assertRejected(10, "-1");
        assertRejected(10, "101");
    }

    @Test
    void validatesPriorityLevelAgainstEachScoreBand() throws Exception {
        int[] scores = {0, 34, 35, 59, 60, 79, 80, 100};
        PriorityLevel[] levels = {
            PriorityLevel.LOW, PriorityLevel.LOW,
            PriorityLevel.MEDIUM, PriorityLevel.MEDIUM,
            PriorityLevel.HIGH, PriorityLevel.HIGH,
            PriorityLevel.CRITICAL, PriorityLevel.CRITICAL
        };

        for (int i = 0; i < scores.length; i++) {
            IncidentManager manager = load(row("I-0001", "BIRD", "INJURED", "Park", "LOW", "1",
                    "false", "", "PENDING_ASSIGNMENT", levels[i].name(), Integer.toString(scores[i]),
                    "", "Alex Rescue", "0712345678", "alex@example.com", "false"));
            assertEquals(levels[i], manager.searchIncident("I-0001").getPriorityLevel());
        }

        assertRejected(9, "CRITICAL", 10, "79");
    }

    @Test
    void rejectsBooleanValuesOtherThanTrueOrFalse() throws Exception {
        assertRejected(6, "yes");
        assertRejected(15, "1");
    }

    @Test
    void rejectsUnknownEquipmentRequirements() throws Exception {
        assertRejected(7, "UNKNOWN_EQUIPMENT");
    }

    @Test
    void rejectsDuplicateIncidentIds() throws Exception {
        IncidentLoadingException exception = assertThrows(IncidentLoadingException.class,
                () -> load(row(), row()));

        assertTrue(exception.getMessage().contains("duplicate ID"));
    }

    private IncidentManager load(String... rows) throws Exception {
        String content = HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), rows) + System.lineSeparator();
        Files.writeString(csvFile, content);
        return new LoadIncidentData(csvFile).loadIncidentCSV(teamManager);
    }

    private void assertRejected(int field, String value) throws Exception {
        assertRejected(field, value, -1, null);
    }

    private void assertRejected(int field, String value, int secondField, String secondValue) throws Exception {
        String[] fields = validFields();
        fields[field] = value;
        if (secondField >= 0) {
            fields[secondField] = secondValue;
        }

        assertThrows(IncidentLoadingException.class, () -> load(String.join(",", fields)));
    }

    private RescueTeam registerTeam() throws Exception {
        return teamManager.registerTeam(List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 2);
    }

    private static String row() {
        return String.join(",", validFields());
    }

    private static String row(String... fields) {
        return String.join(",", fields);
    }

    private static String[] validFields() {
        return new String[] {
            "I-0001", "BIRD", "INJURED", "Park", "LOW", "1", "false", "",
            "PENDING_ASSIGNMENT", "LOW", "20", "", "Alex Rescue", "0712345678",
            "alex@example.com", "false"
        };
    }
}
