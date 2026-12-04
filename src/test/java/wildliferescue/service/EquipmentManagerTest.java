package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.TestFixtures;
import wildliferescue.exception.EquipmentNotFoundException;
import wildliferescue.exception.InvalidEquipmentInformationException;
import wildliferescue.io.LoadEquipmentData;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;

class EquipmentManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void addsSearchesAndRemovesEquipmentFromRegisteredTeams() throws Exception {
        EquipmentManager equipmentManager = new EquipmentManager(tempDir.resolve("equipment.csv"));
        Equipment equipment = equipmentManager.addEquipment("Rescue net", "N-1", EquipmentType.NET);
        TeamManager teamManager = new TeamManager(tempDir.resolve("teams.csv"));
        RescueTeam team = teamManager.registerTeam(List.of(TestFixtures.member("M1")),
                Set.of(AnimalType.BIRD), Set.of("capture"), Set.of(equipment), 1);

        assertEquals("E-0001", equipment.getEquipmentId());
        assertEquals(equipment, equipmentManager.searchEquipment(" e-0001 "));
        assertEquals(equipment, team.findEquipment(equipment));
        assertThrows(UnsupportedOperationException.class, () -> equipmentManager.getAllEquipment().clear());
        EquipmentManager persistedAfterAdd =
                new LoadEquipmentData(tempDir.resolve("equipment.csv")).loadEquipmentManager();
        assertEquals("Rescue net", persistedAfterAdd.searchEquipment("E-0001").getName());

        assertEquals(equipment, equipmentManager.removeEquipment(equipment.getEquipmentId(), teamManager));
        assertTrue(team.getEquipment().isEmpty());
        assertThrows(EquipmentNotFoundException.class, () -> equipmentManager.searchEquipment(equipment.getEquipmentId()));
        assertTrue(new LoadEquipmentData(tempDir.resolve("equipment.csv"))
                .loadEquipmentManager().getAllEquipment().isEmpty());
    }

    @Test
    void rejectsInvalidEquipmentAndSearches() {
        EquipmentManager manager = new EquipmentManager(tempDir.resolve("equipment.csv"));
        assertThrows(InvalidEquipmentInformationException.class,
                () -> manager.addEquipment(" ", "N-1", EquipmentType.NET));
        assertThrows(InvalidEquipmentInformationException.class,
                () -> manager.addEquipment("Net", " ", EquipmentType.NET));
        assertThrows(InvalidEquipmentInformationException.class,
                () -> manager.addEquipment("Net", "N-1", null));
        assertThrows(EquipmentNotFoundException.class, () -> manager.searchEquipment(" "));
    }
}
