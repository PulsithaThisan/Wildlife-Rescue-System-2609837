package wildliferescue.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.exception.SaveCoordinatorException;
import wildliferescue.exception.SaveEquipmentException;
import wildliferescue.exception.SaveIncidentException;
import wildliferescue.exception.SaveMemberException;
import wildliferescue.exception.SaveTeamException;
import wildliferescue.model.Equipment;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueCoordinator;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.model.enums.TeamStatus;
import wildliferescue.service.CoordinatorManager;
import wildliferescue.service.EquipmentManager;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.MemberManager;
import wildliferescue.service.TeamManager;

class SaveDataTest {

    @TempDir
    Path tempDir;

    @Test
    void savesCoordinatorsThatCanBeLoadedAgain() throws Exception {
        Path csvFile = tempDir.resolve("coordinators.csv");
        RescueCoordinator coordinator =
                new RescueCoordinator("Alex Rescue", "0712345678", "alex@example.com", "SC-0001");

        new SaveCoordinatorData(csvFile).saveCoordinator(List.of(coordinator));

        CoordinatorManager loaded = new LoadCoordinatorData(csvFile).LoadCoordinatorData();
        assertEquals(1, loaded.getAllCoordinators().size());
        assertEquals(coordinator.getEmail(), loaded.searchRescueCoordinator("SC-0001").getEmail());
    }

    @Test
    void savesMembersThatCanBeLoadedAgain() throws Exception {
        Path csvFile = tempDir.resolve("members.csv");
        TeamMember member = new TeamMember("Alex Rescue", "0712345678",
                "alex@example.com", "SM-0001", "Handler");

        new SaveMemberData(csvFile).saveMember(List.of(member));

        MemberManager loaded = new LoadMemberData(csvFile).loadMemberCSV();
        assertEquals(1, loaded.getAllMembers().size());
        assertEquals(member.getRole(), loaded.searchMember("SM-0001").getRole());
    }

    @Test
    void savesEquipmentThatCanBeLoadedAgain() throws Exception {
        Path csvFile = tempDir.resolve("equipment.csv");
        Equipment equipment = new Equipment("E-0001", "Rescue Net", "NET-1", EquipmentType.NET);

        new SaveEquipmentData(csvFile).saveEquipment(List.of(equipment));

        EquipmentManager loaded = new LoadEquipmentData(csvFile).loadEquipmentManager();
        assertEquals(1, loaded.getAllEquipment().size());
        assertEquals(EquipmentType.NET, loaded.searchEquipment("E-0001").getType());
    }

    @Test
    void savesTeamAssociationsAndStateThatCanBeLoadedAgain() throws Exception {
        Path csvFile = tempDir.resolve("teams.csv");
        TeamMember member = new TeamMember("Alex Rescue", "0712345678",
                "alex@example.com", "SM-0001", "Handler");
        Equipment equipment = new Equipment("E-0001", "Rescue Net", "NET-1", EquipmentType.NET);
        RescueTeam team = new RescueTeam("TEAM-0001", List.of(member), Set.of(AnimalType.MAMMAL),
                Set.of("capture", "handling"), Set.of(equipment), 3);
        team.addIncident("I-0002");
        MemberManager members = new MemberManager(Map.of(member.getStaffID(), member), 1,
                tempDir.resolve("members.csv"));
        EquipmentManager equipments = new EquipmentManager(Map.of(equipment.getEquipmentId(), equipment), 1,
                tempDir.resolve("equipment.csv"));

        new SaveTeamData(csvFile).saveTeams(List.of(team));

        RescueTeam loaded = new LoadTeamData(csvFile).LoadTeamData(members, equipments)
                .searchTeam("TEAM-0001");
        assertEquals(List.of(member.getStaffID()), loaded.getMembers().stream().map(TeamMember::getStaffID).toList());
        assertEquals(Set.of(AnimalType.MAMMAL), loaded.getAnimalCategories());
        assertEquals(Set.of("capture", "handling"), loaded.getSkills());
        assertEquals(Set.of(equipment.getEquipmentId()),
                loaded.getEquipment().stream().map(Equipment::getEquipmentId).collect(Collectors.toSet()));
        assertEquals(List.of("I-0002"), loaded.getActiveIncidents());
        assertEquals(TeamStatus.ASSIGNED, loaded.getStatus());
        assertEquals(3, loaded.getMaxNoSimulIncidents());
    }

    @Test
    void savesIncidentValuesThatCanBeLoadedAgain() throws Exception {
        Path csvFile = tempDir.resolve("incidents.csv");
        RescueTeam team = new RescueTeam("TEAM-0001",
                List.of(TestFixtures.member("SM-0001")), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 2);
        TeamManager teams = new TeamManager(Map.of(team.getTeamID(), team), 1,
                tempDir.resolve("teams.csv"));
        Reporter reporter = new Reporter("Alex Rescue", "0712345678", "alex@example.com", true);
        RescueIncident incident = new RescueIncident("I-0007", AnimalType.MAMMAL, AnimalCondition.TRAPPED,
                "North Park", RiskLevel.HIGH, 7, true, Set.of(EquipmentType.NET), reporter,
                IncidentStatus.ASSIGNED, 82, PriorityLevel.CRITICAL, team.getTeamID());

        new SaveIncidentData(csvFile).saveIncidents(List.of(incident));

        IncidentManager loadedManager = new LoadIncidentData(csvFile).loadIncidentData(teams);
        RescueIncident loaded = loadedManager.searchIncident("I-0007");
        assertEquals(1, loadedManager.getAllIncidents().size());
        assertEquals(7, loaded.getNoOfAnimals());
        assertEquals(AnimalType.MAMMAL, loaded.getAnimal());
        assertEquals(IncidentStatus.ASSIGNED, loaded.getStatus());
        assertEquals(PriorityLevel.CRITICAL, loaded.getPriorityLevel());
        assertEquals(82, loaded.getPriorityScore());
        assertEquals(team.getTeamID(), loaded.getRescueTeam());
        assertEquals("Alex Rescue", loaded.getReporter().getName());
        assertTrue(loaded.getReporter().getIsStaff());
    }

    @Test
    void reportsSaveFailuresForEveryDataType() {
        Path csvFile = tempDir.resolve("missing/data.csv");

        SaveCoordinatorException coordinatorError = assertThrows(SaveCoordinatorException.class,
                () -> new SaveCoordinatorData(csvFile).saveCoordinator(List.of()));
        SaveMemberException memberError = assertThrows(SaveMemberException.class,
                () -> new SaveMemberData(csvFile).saveMember(List.of()));
        SaveEquipmentException equipmentError = assertThrows(SaveEquipmentException.class,
                () -> new SaveEquipmentData(csvFile).saveEquipment(List.of()));
        SaveTeamException teamError = assertThrows(SaveTeamException.class,
                () -> new SaveTeamData(csvFile).saveTeams(List.of()));
        SaveIncidentException incidentError = assertThrows(SaveIncidentException.class,
                () -> new SaveIncidentData(csvFile).saveIncidents(List.of()));

        assertTrue(coordinatorError.getMessage().contains("cannot be saved"));
        assertTrue(memberError.getMessage().contains("cannot be saved"));
        assertTrue(equipmentError.getMessage().contains("cannot be saved"));
        assertTrue(teamError.getMessage().contains("cannot be saved"));
        assertTrue(incidentError.getMessage().contains("cannot be saved"));
    }
}
