package wildliferescue.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.exception.CoordinatorLoadingException;
import wildliferescue.model.RescueCoordinator;
import wildliferescue.service.CoordinatorManager;

class LoadCoordinatorDataTest {

    private static final String HEADER = "name,phone,email,id";

    @TempDir
    Path tempDir;

    private Path csvFile;

    @BeforeEach
    void setUp() {
        csvFile = tempDir.resolve("coordinators.csv");
    }

    @Test
    void loadsCoordinatorsSkipsBlankRowsAndContinuesIdsAfterHighestLoadedId() throws Exception {
        CoordinatorManager manager = load(
                " Alex Rescue , 0712345678 , alex@example.com , SC-0002 ",
                "",
                "Sam Helper,0723456789,sam@example.com,SC-0009");

        assertEquals(2, manager.getAllCoordinators().size());
        RescueCoordinator coordinator = manager.searchRescueCoordinator("SC-0002");
        assertEquals("Alex Rescue", coordinator.getName());
        assertEquals("0712345678", coordinator.getPhone());
        assertEquals("alex@example.com", coordinator.getEmail());
        assertEquals("SC-0010", manager.addCoordinator("Casey Helper", "0745678901",
                "casey@example.com").getStaffID());
    }

    @Test
    void allowsAHeaderOnlyFile() throws Exception {
        CoordinatorManager manager = load("", "   ");

        assertTrue(manager.getAllCoordinators().isEmpty());
    }

    @Test
    void rejectsRowsWithAnIncorrectNumberOfFields() throws Exception {
        CoordinatorLoadingException exception = assertThrows(CoordinatorLoadingException.class,
                () -> load("Alex Rescue,0712345678"));

        assertTrue(exception.getMessage().contains("expected 4 fields"));
    }

    @Test
    void rejectsInvalidCoordinatorFields() throws Exception {
        assertRejected(0, "Alex1");
        assertRejected(1, "123");
        assertRejected(2, "not-an-email");
        assertRejected(3, "SC-1");
    }

    @Test
    void rejectsDuplicateCoordinatorIds() throws Exception {
        CoordinatorLoadingException exception = assertThrows(CoordinatorLoadingException.class,
                () -> load(row(), row()));

        assertTrue(exception.getMessage().contains("duplicate ID"));
    }

    private CoordinatorManager load(String... rows) throws Exception {
        String content = HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), rows) + System.lineSeparator();
        Files.writeString(csvFile, content);
        return new LoadCoordinatorData(csvFile).LoadCoordinatorData();
    }

    private void assertRejected(int field, String value) throws Exception {
        String[] fields = validFields();
        fields[field] = value;
        assertThrows(CoordinatorLoadingException.class, () -> load(String.join(",", fields)));
    }

    private static String row() {
        return String.join(",", validFields());
    }

    private static String[] validFields() {
        return new String[] {"Alex Rescue", "0712345678", "alex@example.com", "SC-0001"};
    }
}
