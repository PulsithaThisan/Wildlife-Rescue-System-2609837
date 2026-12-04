package wildliferescue.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.exception.EquipmentLoadingException;
import wildliferescue.model.Equipment;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.service.EquipmentManager;

class LoadEquipmentDataTest {

    private static final String HEADER = "id,name,model,type";

    @TempDir
    Path tempDir;

    private Path csvFile;

    @BeforeEach
    void setUp() {
        csvFile = tempDir.resolve("equipment.csv");
    }

    @Test
    void loadsEquipmentSkipsBlankRowsAndContinuesIdsAfterHighestLoadedId() throws Exception {
        EquipmentManager manager = load(
                "E-0002, Rescue Net , NET-1 , net ",
                "",
                "E-0009,Animal Carrier,AC-2,CARRIER");

        assertEquals(2, manager.getAllEquipment().size());
        Equipment equipment = manager.searchEquipment("E-0002");
        assertEquals("Rescue Net", equipment.getName());
        assertEquals("NET-1", equipment.getModel());
        assertEquals(EquipmentType.NET, equipment.getType());
        assertEquals("E-0010",
                manager.addEquipment("First Aid Kit", "FA-1", EquipmentType.FIRST_AID).getEquipmentId());
    }

    @Test
    void skipsBlankRecordsAndAllowsAHeaderOnlyFile() throws Exception {
        EquipmentManager manager = load("", "   ");

        assertTrue(manager.getAllEquipment().isEmpty());
    }

    @Test
    void rejectsRowsWithAnIncorrectNumberOfFields() throws Exception {
        EquipmentLoadingException exception = assertThrows(EquipmentLoadingException.class,
                () -> load("E-0001,Rescue Net"));

        assertTrue(exception.getMessage().contains("expected 4 fields"));
    }

    @Test
    void rejectsInvalidEquipmentFields() throws Exception {
        assertRejected(0, "E-1");
        assertRejected(1, " ");
        assertRejected(2, "");
        assertRejected(3, "UNKNOWN_TYPE");
    }

    @Test
    void rejectsDuplicateEquipmentIds() throws Exception {
        EquipmentLoadingException exception = assertThrows(EquipmentLoadingException.class,
                () -> load(row(), row()));

        assertTrue(exception.getMessage().contains("duplicate id"));
    }

    private EquipmentManager load(String... rows) throws Exception {
        String content = HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), rows) + System.lineSeparator();
        Files.writeString(csvFile, content);
        return new LoadEquipmentData(csvFile).loadEquipmentManager();
    }

    private void assertRejected(int field, String value) throws Exception {
        String[] fields = validFields();
        fields[field] = value;
        assertThrows(EquipmentLoadingException.class, () -> load(String.join(",", fields)));
    }

    private static String row() {
        return String.join(",", validFields());
    }

    private static String[] validFields() {
        return new String[] {"E-0001", "Rescue Net", "NET-1", "NET"};
    }
}
