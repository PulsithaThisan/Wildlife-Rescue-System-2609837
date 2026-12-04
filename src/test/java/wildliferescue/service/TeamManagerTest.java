package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.exception.UnableToRemoveTeamException;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalType;

class TeamManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void registersSearchesAndListsTeamsWithNormalizedSkills() throws Exception {
        TeamManager manager = new TeamManager(tempDir.resolve("teams.csv"));
        RescueTeam team = manager.registerTeam(List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                Set.of("  CAPTURE  "), Set.of(), 1);

        assertEquals("TEAM-0001", team.getTeamID());
        assertEquals(Set.of("capture"), team.getSkills());
        assertEquals(team, manager.searchTeam(" team-0001 "));
        assertEquals(List.of(team), manager.getAvailableTeams());
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllTeams().clear());
        assertThrows(TeamNotFoundException.class, () -> manager.searchTeam("missing"));
        assertTrue(Files.readString(tempDir.resolve("teams.csv")).contains("TEAM-0001,M1,BIRD,capture,,,AVAILABLE,1"));
        assertThrows(InvalidTeamInformationException.class,
                () -> manager.registerTeam(List.of(TestFixtures.member("M2")), Set.of(AnimalType.BIRD),
                        Set.of("unknown"), Set.of(), 1));
    }

    @Test
    void removesIdleTeamsAndRejectsRemovingTeamsWithAssignments() throws Exception {
        TeamManager manager = new TeamManager(tempDir.resolve("teams.csv"));
        RescueTeam team = manager.registerTeam(List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 1);
        team.addIncident("I-1");

        assertTrue(manager.getAvailableTeams().isEmpty());
        assertThrows(UnableToRemoveTeamException.class, () -> manager.removeTeam(team.getTeamID()));
        team.removeIncident("I-1");

        assertEquals(team, manager.removeTeam(team.getTeamID()));
        assertTrue(manager.getAllTeams().isEmpty());
        assertEquals(1, Files.readAllLines(tempDir.resolve("teams.csv")).size());
    }
}
