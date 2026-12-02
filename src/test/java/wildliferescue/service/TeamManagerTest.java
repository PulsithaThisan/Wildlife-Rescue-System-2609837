package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import wildliferescue.TestFixtures;
import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.exception.UnableToRemoveTeamException;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalType;

class TeamManagerTest {

    @Test
    void registersSearchesAndListsTeamsWithNormalizedSkills() throws Exception {
        TeamManager manager = new TeamManager();
        RescueTeam team = manager.registerTeam(List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                Set.of("  CAPTURE  "), Set.of(), 1);

        assertEquals("TEAM-0001", team.getTeamID());
        assertEquals(Set.of("capture"), team.getSkills());
        assertEquals(team, manager.searchTeam(" team-0001 "));
        assertEquals(List.of(team), manager.getAvailableTeams());
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllTeams().clear());
        assertThrows(TeamNotFoundException.class, () -> manager.searchTeam("missing"));
        assertThrows(InvalidTeamInformationException.class,
                () -> manager.registerTeam(List.of(TestFixtures.member("M2")), Set.of(AnimalType.BIRD),
                        Set.of("unknown"), Set.of(), 1));
    }

    @Test
    void removesIdleTeamsAndRejectsRemovingTeamsWithAssignments() throws Exception {
        TeamManager manager = new TeamManager();
        RescueTeam team = manager.registerTeam(List.of(TestFixtures.member("M1")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 1);
        team.addIncident("I-1");

        assertTrue(manager.getAvailableTeams().isEmpty());
        assertThrows(UnableToRemoveTeamException.class, () -> manager.removeTeam(team.getTeamID()));
        team.removeIncident("I-1");

        assertEquals(team, manager.removeTeam(team.getTeamID()));
        assertTrue(manager.getAllTeams().isEmpty());
    }
}
