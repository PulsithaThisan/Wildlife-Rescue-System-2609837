package wildliferescue.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.exception.MemberLoadingException;
import wildliferescue.model.TeamMember;
import wildliferescue.service.MemberManager;

class LoadMemberDataTest {

    private static final String HEADER = "name,phone,email,id,role";

    @TempDir
    Path tempDir;

    private Path csvFile;

    @BeforeEach
    void setUp() {
        csvFile = tempDir.resolve("members.csv");
    }

    @Test
    void loadsMembersSkipsBlankRowsAndContinuesIdsAfterHighestLoadedId() throws Exception {
        MemberManager manager = load(
                " Alex Rescue , 0712345678 , alex@example.com , SM-0002 , Handler ",
                "",
                "Sam Helper,0723456789,sam@example.com,SM-0009,Tracker");

        assertEquals(2, manager.getAllMembers().size());
        TeamMember member = manager.searchMember("SM-0002");
        assertEquals("Alex Rescue", member.getName());
        assertEquals("Handler", member.getRole());
        assertEquals("SM-0010",
                manager.addMember("Casey Helper", "0745678901", "casey@example.com", "Rescuer").getStaffID());
    }

    @Test
    void skipsBlankRecordsAndAllowsAHeaderOnlyFile() throws Exception {
        MemberManager manager = load("", "   ");

        assertTrue(manager.getAllMembers().isEmpty());
    }

    @Test
    void rejectsRowsWithAnIncorrectNumberOfFields() throws Exception {
        MemberLoadingException exception = assertThrows(MemberLoadingException.class,
                () -> load("Alex Rescue,0712345678"));

        assertTrue(exception.getMessage().contains("expected 5 fields"));
    }

    @Test
    void rejectsInvalidMemberFields() throws Exception {
        assertRejected(0, "Alex1");
        assertRejected(1, "123");
        assertRejected(2, "not-an-email");
        assertRejected(3, "SM-1");
        assertRejected(4, "Handler1");
    }

    @Test
    void rejectsDuplicateMemberIds() throws Exception {
        MemberLoadingException exception = assertThrows(MemberLoadingException.class,
                () -> load(row(), row()));

        assertTrue(exception.getMessage().contains("duplicate ID"));
    }

    private MemberManager load(String... rows) throws Exception {
        String content = HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), rows) + System.lineSeparator();
        Files.writeString(csvFile, content);
        return new LoadMemberData(csvFile).loadMemberCSV();
    }

    private void assertRejected(int field, String value) throws Exception {
        String[] fields = validFields();
        fields[field] = value;
        assertThrows(MemberLoadingException.class, () -> load(String.join(",", fields)));
    }

    private static String row() {
        return String.join(",", validFields());
    }

    private static String[] validFields() {
        return new String[] {
            "Alex Rescue", "0712345678", "alex@example.com", "SM-0001", "Handler"
        };
    }
}
