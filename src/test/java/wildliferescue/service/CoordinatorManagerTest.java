package wildliferescue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import wildliferescue.exception.CoordinatorNotFoundException;
import wildliferescue.exception.InvalidCoordinatorInformationException;
import wildliferescue.exception.UnableToEditCoordinatorException;
import wildliferescue.exception.UnableToRemoveCoordinatorException;
import wildliferescue.model.RescueCoordinator;

class CoordinatorManagerTest {

    @Test
    void addsSearchesEditsAndRemovesCoordinators() throws Exception {
        CoordinatorManager manager = new CoordinatorManager();
        RescueCoordinator active = manager.addCoordinator(" Alex Smith ", "0712345678", "alex@example.com");
        RescueCoordinator other = manager.addCoordinator("Sam Jones", "0712345677", "sam@example.com");

        assertEquals("STAFF-C-0001", active.getStaffID());
        assertEquals(active, manager.searchRescueCoordinator(" staff-c-0001 "));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllCoordinators().clear());
        assertEquals("Avery Smith", manager.editCoordinator(other.getStaffID(), "Avery Smith", 1).getName());
        assertEquals("avery@example.com", manager.editCoordinator(other.getStaffID(), "avery@example.com", 3).getEmail());
        assertThrows(UnableToEditCoordinatorException.class,
                () -> manager.editCoordinator(other.getStaffID(), "not a phone", 2));
        assertThrows(UnableToRemoveCoordinatorException.class,
                () -> manager.removeCoordinator(active.getStaffID(), active.getStaffID()));
        assertEquals(other, manager.removeCoordinator(other.getStaffID(), active.getStaffID()));
        assertThrows(CoordinatorNotFoundException.class, () -> manager.searchRescueCoordinator(other.getStaffID()));
    }

    @Test
    void validatesCoordinatorInformation() {
        CoordinatorManager manager = new CoordinatorManager();
        assertThrows(InvalidCoordinatorInformationException.class,
                () -> manager.addCoordinator("Alex1", "0712345678", "alex@example.com"));
        assertThrows(InvalidCoordinatorInformationException.class,
                () -> manager.addCoordinator("Alex", "123", "alex@example.com"));
        assertThrows(InvalidCoordinatorInformationException.class,
                () -> manager.addCoordinator("Alex", "0712345678", "invalid-email"));
    }
}
