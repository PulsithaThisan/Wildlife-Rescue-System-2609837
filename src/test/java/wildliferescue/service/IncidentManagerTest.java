package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.exception.IncidentNotFoundException;
import wildliferescue.exception.InvalidIncidentInformationException;
import wildliferescue.exception.MissingLocationException;
import wildliferescue.exception.TeamMatchException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.io.LoadIncidentData;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

class IncidentManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void reportsIncidentsWithPriorityAndReturnsPendingIncidentsByPriority() throws Exception {
        TeamManager teams = new TeamManager(tempDir.resolve("teams.csv"));
        IncidentManager manager = new IncidentManager(teams, tempDir.resolve("incidents.csv"));
        Reporter reporter = new Reporter("Alex", "0712345678", "alex@example.com", false);
        RescueIncident low = manager.reportIncident(AnimalType.BIRD, AnimalCondition.ABANDONED,
                "North Park", RiskLevel.LOW, 1, false, Set.of(), reporter);
        RescueIncident urgent = manager.reportIncident(AnimalType.MAMMAL, AnimalCondition.INJURED,
                "South Park", RiskLevel.HIGH, 7, true, Set.of(EquipmentType.FIRST_AID), reporter);

        assertEquals("I-0001", low.getIncidentID());
        assertEquals(PriorityLevel.CRITICAL, urgent.getPriorityLevel());
        assertTrue(urgent.getPriorityScore() > low.getPriorityScore());
        assertEquals(List.of(urgent, low), manager.getAllPendingIncidents());
        assertEquals(urgent, manager.searchIncident(" i-0002 "));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllIncidents().clear());
        assertThrows(IncidentNotFoundException.class, () -> manager.searchIncident("I-9999"));

        IncidentManager persisted = new LoadIncidentData(tempDir.resolve("incidents.csv")).loadIncidentData(teams);
        assertEquals(2, persisted.getAllIncidents().size());
        assertEquals(7, persisted.searchIncident(urgent.getIncidentID()).getNoOfAnimals());
    }

    @Test
    void rejectsInvalidReportsAndAssignmentAttempts() throws Exception {
        TeamManager teams = new TeamManager(tempDir.resolve("teams.csv"));
        IncidentManager incidents = new IncidentManager(teams, tempDir.resolve("incidents.csv"));
        Reporter reporter = new Reporter("Alex", "0712345678", "alex@example.com", false);

        assertThrows(MissingLocationException.class, () -> incidents.reportIncident(AnimalType.BIRD,
                AnimalCondition.INJURED, " ", RiskLevel.LOW, 1, false, Set.of(), reporter));
        assertThrows(InvalidIncidentInformationException.class, () -> incidents.reportIncident(null,
                AnimalCondition.INJURED, "Park", RiskLevel.LOW, 1, false, Set.of(), reporter));
        assertThrows(InvalidIncidentInformationException.class, () -> incidents.searchIncident(" "));
        assertThrows(IncidentNotFoundException.class, () -> incidents.assignIncident(List.of(), "TEAM-0001", "I-9999"));

        RescueIncident incident = incidents.reportIncident(AnimalType.BIRD, AnimalCondition.INJURED,
                "Park", RiskLevel.HIGH, 1, true, Set.of(), reporter);
        RescueTeam team = teams.registerTeam(List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 1);
        assertThrows(TeamMatchException.class,
                () -> incidents.assignIncident(List.of(), team.getTeamID(), incident.getIncidentID()));
        assertThrows(TeamNotFoundException.class,
                () -> incidents.assignIncident(List.of(team), "TEAM-9999", incident.getIncidentID()));

        assertEquals(team, incidents.assignIncident(List.of(team), team.getTeamID(), incident.getIncidentID()));
        assertEquals(IncidentStatus.ASSIGNED, incident.getStatus());
        assertEquals(team.getTeamID(), incident.getRescueTeam());
        assertThrows(InvalidIncidentInformationException.class,
                () -> incidents.assignIncident(List.of(team), team.getTeamID(), incident.getIncidentID()));

        RescueIncident persisted = new LoadIncidentData(tempDir.resolve("incidents.csv"))
                .loadIncidentData(teams).searchIncident(incident.getIncidentID());
        assertEquals(IncidentStatus.ASSIGNED, persisted.getStatus());
        assertEquals(team.getTeamID(), persisted.getRescueTeam());
    }
}
