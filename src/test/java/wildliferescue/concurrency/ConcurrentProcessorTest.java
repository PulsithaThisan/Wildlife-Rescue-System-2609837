package wildliferescue.concurrency;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.io.LoadIncidentData;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.PriorityClassifier;
import wildliferescue.service.TeamManager;
import wildliferescue.service.TeamMatcher;

class ConcurrentProcessorTest {

    @TempDir
    Path tempDir;

    private TeamManager teamManager;
    private IncidentManager incidentManager;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        teamManager = new TeamManager(tempDir.resolve("teams.csv"));
        incidentManager = new IncidentManager(teamManager, tempDir.resolve("incidents.csv"));
    }

    private Reporter reporter() {
        return new Reporter("Alex", "0712345678", "alex@example.com", false);
    }

    private ReportDetails details(String location) {
        return new ReportDetails(AnimalType.BIRD, AnimalCondition.INJURED, location,
                RiskLevel.HIGH, 2, true, Set.of(EquipmentType.FIRST_AID), reporter());
    }

    @Test
    void reportTaskCallsIncidentManagerAndReturnsIncident() throws Exception {
        RescueIncident incident = new ReportTask(incidentManager, details("North Park")).call();

        assertEquals("I-0001", incident.getIncidentID());
        assertEquals("North Park", incident.getLocation());
        assertTrue(incident.getPriorityScore() > 0);
    }

    @Test
    void processorProcessesValidReportsAndSkipsInvalidReport() throws Exception {
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager, teamManager);

        List<RescueIncident> incidents = processor.processReports(List.of(
                details("North Park"),
                details(" "),
                details("South Park")));

        assertEquals(List.of("North Park", "South Park"),
                incidents.stream().map(RescueIncident::getLocation).toList());
        assertEquals(Set.of("I-0001", "I-0002"),
                incidents.stream().map(RescueIncident::getIncidentID).collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void processorReturnsEmptyListForEmptyBatch() throws Exception {
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager, teamManager);

        List<RescueIncident> incidents = processor.processReports(List.of());

        assertTrue(incidents.isEmpty());
    }

    @Test
    void processorCreatesUniqueIdsForConcurrentReports() throws Exception {
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager, teamManager);
        List<ReportDetails> reports = java.util.stream.IntStream.rangeClosed(1, 8)
                .mapToObj(index -> details("Park " + index))
                .toList();

        List<RescueIncident> incidents = processor.processReports(reports);
        Set<String> ids = new HashSet<>(incidents.stream()
                .map(RescueIncident::getIncidentID)
                .toList());

        assertEquals(8, incidents.size());
        assertEquals(8, ids.size());
    }

    @Test
    void priorityTaskReturnsIncidentIdScoreAndLevel() throws Exception {
        RescueIncident incident = incidentManager.reportIncident(AnimalType.MAMMAL,
                AnimalCondition.INJURED, "South Park", RiskLevel.HIGH, 7, true,
                Set.of(), reporter());

        PriorityResult result = new PriorityTask(new PriorityClassifier(), incident).call();

        assertEquals("I-0001", result.incidentID());
        assertEquals(100, result.score());
        assertEquals(PriorityLevel.CRITICAL, result.level());
    }

    @Test
    void processorClassifiesPendingIncidentsAndSavesUpdatedPriorities() throws Exception {
        RescueIncident low = incidentManager.reportIncident(AnimalType.BIRD,
                AnimalCondition.ABANDONED, "North Park", RiskLevel.LOW, 1, false,
                Set.of(), reporter());
        RescueIncident critical = incidentManager.reportIncident(AnimalType.MAMMAL,
                AnimalCondition.INJURED, "South Park", RiskLevel.HIGH, 7, true,
                Set.of(), reporter());

        List<PriorityResult> results =
                new ConcurrentProcessor(incidentManager, teamManager).classifyPriorities();

        assertEquals(List.of("I-0002", "I-0001"),
                results.stream().map(PriorityResult::incidentID).toList());
        assertEquals(100, results.get(0).score());
        assertEquals(PriorityLevel.CRITICAL, results.get(0).level());
        assertEquals(22, results.get(1).score());
        assertEquals(PriorityLevel.LOW, results.get(1).level());
        assertEquals(PriorityLevel.CRITICAL, critical.getPriorityLevel());
        assertEquals(PriorityLevel.LOW, low.getPriorityLevel());

        IncidentManager persisted =
                new LoadIncidentData(tempDir.resolve("incidents.csv"))
                        .loadIncidentCSV(new TeamManager(tempDir.resolve("teams.csv")));
        assertEquals(PriorityLevel.CRITICAL,
                persisted.searchIncident("I-0002").getPriorityLevel());
        assertEquals(PriorityLevel.LOW,
                persisted.searchIncident("I-0001").getPriorityLevel());
    }

    @Test
    void processorReturnsEmptyPriorityResultsWhenNoPendingIncidentsExist() throws Exception {
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager, teamManager);

        assertTrue(processor.classifyPriorities().isEmpty());
    }

    @Test
    void processorFindsTeamsForPendingIncidents() throws Exception {
        RescueTeam compatible = teamManager.registerTeam(
                List.of(TestFixtures.member("M1")),
                Set.of(AnimalType.BIRD),
                Set.of("capture"),
                Set.of(TestFixtures.equipment("E1", EquipmentType.NET)),
                2);
        teamManager.registerTeam(
                List.of(TestFixtures.member("M2")),
                Set.of(AnimalType.REPTILE),
                Set.of("capture"),
                Set.of(TestFixtures.equipment("E2", EquipmentType.NET)),
                2);

        RescueIncident incident = incidentManager.reportIncident(
                AnimalType.BIRD, AnimalCondition.INJURED, "Park", RiskLevel.HIGH,
                1, true, Set.of(EquipmentType.NET), reporter());

        Map<String, List<RescueTeam>> results =
                new ConcurrentProcessor(incidentManager, teamManager).findTeams();

        assertEquals(List.of(compatible), results.get(incident.getIncidentID()));
    }

    @Test
    void matchTaskReturnsSuitableTeamsForAnIncident() throws Exception {
        RescueTeam compatible = teamManager.registerTeam(
                List.of(TestFixtures.member("M1")),
                Set.of(AnimalType.BIRD),
                Set.of("capture"),
                Set.of(TestFixtures.equipment("E1", EquipmentType.NET)),
                2);
        RescueIncident incident = incidentManager.reportIncident(
                AnimalType.BIRD, AnimalCondition.INJURED, "Park", RiskLevel.HIGH,
                1, true, Set.of(EquipmentType.NET), reporter());

        List<RescueTeam> matches = new MatchTask(
                new TeamMatcher(incidentManager, teamManager), incident).call();

        assertEquals(List.of(compatible), matches);
    }

    @Test
    void processorReturnsEmptyTeamSearchMapWhenNoPendingIncidentsExist() throws Exception {
        RescueIncident incident = incidentManager.reportIncident(
                AnimalType.BIRD, AnimalCondition.INJURED, "Park", RiskLevel.HIGH,
                1, true, Set.of(), reporter());
        incident.setStatus(wildliferescue.model.enums.IncidentStatus.CANCELED);

        Map<String, List<RescueTeam>> results =
                new ConcurrentProcessor(incidentManager, teamManager).findTeams();

        assertTrue(results.isEmpty());
    }
}
