package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.exception.TeamMatchException;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.Reporter;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.RiskLevel;

class TeamMatcherTest {

    @TempDir
    Path tempDir;

    @Test
    void filtersIncompatibleTeamsAndRanksCompatibleTeamsByWorkloadAndCapacity() throws Exception {
        TeamManager teamManager = new TeamManager(tempDir.resolve("teams.csv"));
        RescueTeam first = teamManager.registerTeam(List.of(TestFixtures.member("M1")),
                Set.of(AnimalType.BIRD), Set.of("capture"), Set.of(TestFixtures.equipment("E1", EquipmentType.NET)), 2);
        RescueTeam second = teamManager.registerTeam(List.of(TestFixtures.member("M2")),
                Set.of(AnimalType.BIRD), Set.of("capture"), Set.of(TestFixtures.equipment("E2", EquipmentType.NET)), 3);
        RescueTeam third = teamManager.registerTeam(List.of(TestFixtures.member("M3")),
                Set.of(AnimalType.BIRD), Set.of("capture"), Set.of(TestFixtures.equipment("E3", EquipmentType.NET)), 2);
        teamManager.registerTeam(List.of(TestFixtures.member("M4")), Set.of(AnimalType.REPTILE),
                Set.of("capture"), Set.of(TestFixtures.equipment("E4", EquipmentType.NET)), 2);
        teamManager.registerTeam(List.of(TestFixtures.member("M5")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 2);
        RescueTeam idle = teamManager.registerTeam(List.of(TestFixtures.member("M6")),
                Set.of(AnimalType.BIRD), Set.of("capture"), Set.of(TestFixtures.equipment("E6", EquipmentType.NET)), 1);

        first.addIncident("OLD-1");
        second.addIncident("OLD-2");
        third.addIncident("OLD-3");
        IncidentManager incidentManager = new IncidentManager(teamManager, tempDir.resolve("incidents.csv"));
        RescueIncident incident = incidentManager.reportIncident(AnimalType.BIRD, AnimalCondition.INJURED,
                "Park", RiskLevel.HIGH, 1, true, Set.of(EquipmentType.NET),
                new Reporter("Alex", "0712345678", "alex@example.com", false));
        TeamMatcher matcher = new TeamMatcher(incidentManager, teamManager);

        assertEquals(List.of(idle, second, first, third), matcher.matchTeams(incident.getIncidentID()));
    }

    @Test
    void rejectsIncidentsThatAreNotPending() throws Exception {
        TeamManager teams = new TeamManager(tempDir.resolve("teams.csv"));
        IncidentManager incidents = new IncidentManager(teams, tempDir.resolve("incidents.csv"));
        RescueIncident incident = incidents.reportIncident(AnimalType.BIRD, AnimalCondition.INJURED,
                "Park", RiskLevel.HIGH, 1, true, Set.of(),
                new Reporter("Alex", "0712345678", "alex@example.com", false));
        incident.setStatus(IncidentStatus.ASSIGNED);

        assertThrows(TeamMatchException.class, () -> new TeamMatcher(incidents, teams).matchTeams(incident.getIncidentID()));
    }
}
