package wildliferescue.concurrency;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.TeamManager;

class ConcurrentProcessorTest {

    @TempDir
    Path tempDir;

    private IncidentManager incidentManager() {
        return new IncidentManager(new TeamManager(tempDir.resolve("teams.csv")),
                tempDir.resolve("incidents.csv"));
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
        RescueIncident incident = new ReportTask(incidentManager(), details("North Park")).call();

        assertEquals("I-0001", incident.getIncidentID());
        assertEquals("North Park", incident.getLocation());
        assertTrue(incident.getPriorityScore() > 0);
    }

    @Test
    void processorProcessesValidReportsAndSkipsInvalidReport() throws Exception {
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager());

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
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager());

        List<RescueIncident> incidents = processor.processReports(List.of());

        assertTrue(incidents.isEmpty());
    }

    @Test
    void processorCreatesUniqueIdsForConcurrentReports() throws Exception {
        ConcurrentProcessor processor = new ConcurrentProcessor(incidentManager());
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
}
