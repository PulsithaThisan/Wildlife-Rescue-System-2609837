package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.RiskLevel;

class GenerateIncidentReportTest {

    @TempDir
    Path tempDir;

    @Test
    void generatesSectionsForIncidentsInEveryStatusAndSafelyFormatsTableValues() throws Exception {
        TeamManager teams = new TeamManager(tempDir.resolve("teams.csv"));
        IncidentManager incidents = new IncidentManager(teams, tempDir.resolve("incidents.csv"));
        Reporter reporter = new Reporter("Alex", "0712345678", "alex@example.com", false);

        RescueIncident pending = incidents.reportIncident(AnimalType.BIRD, AnimalCondition.INJURED,
                "North|Park\nClosed", RiskLevel.HIGH, 1, true, Set.of(), reporter);
        RescueIncident completed = incidents.reportIncident(AnimalType.MAMMAL, AnimalCondition.TRAPPED,
                "South Park", RiskLevel.LOW, 2, false, Set.of(), reporter);
        RescueIncident canceled = incidents.reportIncident(AnimalType.REPTILE, AnimalCondition.ABANDONED,
                "West Park", RiskLevel.MEDIUM, 1, false, Set.of(), reporter);
        RescueIncident assigned = incidents.reportIncident(AnimalType.BIRD, AnimalCondition.DISPLACED,
                "East Park", RiskLevel.LOW, 1, false, Set.of(), reporter);

        completed.setStatus(IncidentStatus.COMPLETED);
        canceled.setStatus(IncidentStatus.CANCELED);
        assigned.setStatus(IncidentStatus.ASSIGNED);

        Path reportsDir = Path.of("reports");
        Files.createDirectories(reportsDir);
        Path report = reportsDir.resolve(LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm")) + "_report.txt");

        try {
            assertTrue(new GenerateIncidentReport(incidents).generateReport());

            String content = Files.readString(report);
            assertTrue(content.contains("## Pending incidents"));
            assertTrue(content.contains("## Completed incidents"));
            assertTrue(content.contains("## Canceled incidents"));
            assertTrue(content.contains("## Assigned incidents"));
            assertTrue(content.contains(pending.getIncidentID()));
            assertTrue(content.contains("North\\|Park Closed"));
            assertTrue(content.contains("Alex (Public Reporter"));
        } finally {
            Files.deleteIfExists(report);
        }
    }
}
