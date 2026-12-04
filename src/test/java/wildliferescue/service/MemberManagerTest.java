package wildliferescue.service;

import java.util.List;
import java.util.Set;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import wildliferescue.exception.InvalidMemberInformationException;
import wildliferescue.exception.MemberNotFoundException;
import wildliferescue.exception.UnableToEditMemberException;
import wildliferescue.io.LoadMemberData;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;

class MemberManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void addsSearchesEditsAndRemovesMembersFromTheRegistryAndTeam() throws Exception {
        MemberManager manager = new MemberManager(tempDir.resolve("members.csv"));
        TeamMember member = manager.addMember("Alex Smith", "0712345678", "alex@example.com", "Handler");
        TeamMember teammate = manager.addMember("Sam Jones", "0712345677", "sam@example.com", "Tracker");
        TeamManager teamManager = new TeamManager(tempDir.resolve("teams.csv"));
        RescueTeam team = teamManager.registerTeam(List.of(member, teammate), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 1);

        assertEquals("SM-0001", member.getStaffID());
        assertEquals(member, manager.searchMember(" sm-0001 "));
        assertEquals("Alex New", manager.editMember(member.getStaffID(), "Alex New", 1).getName());
        assertEquals("New Role", manager.editMember(member.getStaffID(), "New Role", 4).getRole());
        MemberManager edited = new LoadMemberData(tempDir.resolve("members.csv")).loadMemberCSV();
        assertEquals("Alex New", edited.searchMember(member.getStaffID()).getName());
        assertEquals("New Role", edited.searchMember(member.getStaffID()).getRole());
        assertThrows(UnableToEditMemberException.class,
                () -> manager.editMember(member.getStaffID(), "not an email", 3));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllMembers().clear());

        assertEquals(member, manager.removeMember(member.getStaffID(), teamManager));
        assertEquals(List.of(teammate), team.getMembers());
        assertThrows(MemberNotFoundException.class, () -> manager.searchMember(member.getStaffID()));

        MemberManager persisted = new LoadMemberData(tempDir.resolve("members.csv")).loadMemberCSV();
        assertEquals(1, persisted.getAllMembers().size());
        assertEquals(teammate.getRole(), persisted.searchMember(teammate.getStaffID()).getRole());
    }

    @Test
    void rejectsInvalidMemberInformation() {
        MemberManager manager = new MemberManager(tempDir.resolve("members.csv"));
        assertThrows(InvalidMemberInformationException.class,
                () -> manager.addMember("Alex1", "0712345678", "alex@example.com", "Handler"));
        assertThrows(InvalidMemberInformationException.class,
                () -> manager.addMember("Alex", "123", "alex@example.com", "Handler"));
        assertThrows(InvalidMemberInformationException.class,
                () -> manager.addMember("Alex", "0712345678", "invalid-email", "Handler"));
        assertThrows(InvalidMemberInformationException.class,
                () -> manager.addMember("Alex", "0712345678", "alex@example.com", "Handler1"));
    }
}
