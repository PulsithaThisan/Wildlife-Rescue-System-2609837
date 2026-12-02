package wildliferescue.service;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import wildliferescue.exception.InvalidMemberInformationException;
import wildliferescue.exception.MemberNotFoundException;
import wildliferescue.exception.UnableToEditMemberException;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;

class MemberManagerTest {

    @Test
    void addsSearchesEditsAndRemovesMembersFromTheRegistryAndTeam() throws Exception {
        MemberManager manager = new MemberManager();
        TeamMember member = manager.addMember("Alex Smith", "0712345678", "alex@example.com", "Handler");
        TeamMember teammate = manager.addMember("Sam Jones", "0712345677", "sam@example.com", "Tracker");
        TeamManager teamManager = new TeamManager();
        RescueTeam team = teamManager.registerTeam(List.of(member, teammate), Set.of(AnimalType.BIRD),
                Set.of("capture"), Set.of(), 1);

        assertEquals("STAFF-M-0001", member.getStaffID());
        assertEquals(member, manager.searchMember(" staff-m-0001 "));
        assertEquals("Alex New", manager.editMember(member.getStaffID(), "Alex New", 1).getName());
        assertEquals("New Role", manager.editMember(member.getStaffID(), "New Role", 4).getRole());
        assertThrows(UnableToEditMemberException.class,
                () -> manager.editMember(member.getStaffID(), "not an email", 3));
        assertThrows(UnsupportedOperationException.class, () -> manager.getAllMembers().clear());

        assertEquals(member, manager.removeMember(member.getStaffID(), teamManager));
        assertEquals(List.of(teammate), team.getMembers());
        assertThrows(MemberNotFoundException.class, () -> manager.searchMember(member.getStaffID()));
    }

    @Test
    void rejectsInvalidMemberInformation() {
        MemberManager manager = new MemberManager();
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
