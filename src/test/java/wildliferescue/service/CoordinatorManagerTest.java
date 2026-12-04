package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import org.junit.jupiter.api.io.TempDir;

import wildliferescue.exception.CoordinatorNotFoundException;
import wildliferescue.exception.InvalidCoordinatorInformationException;
import wildliferescue.exception.UnableToEditCoordinatorException;
import wildliferescue.exception.UnableToRemoveCoordinatorException;
import wildliferescue.io.LoadCoordinatorData;
import wildliferescue.model.RescueCoordinator;

class CoordinatorManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void addsSearchesEditsAndRemovesCoordinators() throws Exception {
        CoordinatorManager manager = newManager();
        RescueCoordinator active = manager.addCoordinator(" Alex Smith ", "0712345678", "alex@example.com");
        RescueCoordinator other = manager.addCoordinator("Sam Jones", "0712345677", "sam@example.com");

        assertEquals("SC-0001", active.getStaffID());
        assertEquals(active, manager.searchRescueCoordinator(" sc-0001 "));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllCoordinators().clear());
        assertEquals("Avery Smith", manager.editCoordinator(other.getStaffID(), "Avery Smith", 1).getName());
        assertEquals("avery@example.com", manager.editCoordinator(other.getStaffID(), "avery@example.com", 3).getEmail());
        CoordinatorManager edited = new LoadCoordinatorData(tempDir.resolve("coordinators.csv"))
                .LoadCoordinatorData();
        assertEquals("Avery Smith", edited.searchRescueCoordinator(other.getStaffID()).getName());
        assertEquals("avery@example.com", edited.searchRescueCoordinator(other.getStaffID()).getEmail());
        assertThrows(UnableToEditCoordinatorException.class,
                () -> manager.editCoordinator(other.getStaffID(), "not a phone", 2));
        assertThrows(UnableToRemoveCoordinatorException.class,
                () -> manager.removeCoordinator(active.getStaffID(), active.getStaffID()));
        assertEquals(other, manager.removeCoordinator(other.getStaffID(), active.getStaffID()));
        assertThrows(CoordinatorNotFoundException.class, () -> manager.searchRescueCoordinator(other.getStaffID()));

        CoordinatorManager persisted = new LoadCoordinatorData(tempDir.resolve("coordinators.csv"))
                .LoadCoordinatorData();
        assertEquals(1, persisted.getAllCoordinators().size());
        assertEquals(active.getName(), persisted.searchRescueCoordinator(active.getStaffID()).getName());
    }

    @Test
    void validatesCoordinatorInformation() {
        CoordinatorManager manager = newManager();
        assertThrows(InvalidCoordinatorInformationException.class,
                () -> manager.addCoordinator("Alex1", "0712345678", "alex@example.com"));
        assertThrows(InvalidCoordinatorInformationException.class,
                () -> manager.addCoordinator("Alex", "123", "alex@example.com"));
        assertThrows(InvalidCoordinatorInformationException.class,
                () -> manager.addCoordinator("Alex", "0712345678", "invalid-email"));
    }

    private CoordinatorManager newManager() {
        return new CoordinatorManager(tempDir.resolve("coordinators.csv"));
    }
}
