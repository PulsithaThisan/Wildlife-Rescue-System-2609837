package wildliferescue.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PersonTest {

    @Test
    void exposesSubclassRolesAndMutableContactDetails() {
        TeamMember member = new TeamMember("Alex", "0712345678", "alex@example.com", "M1", "Handler");
        RescueCoordinator coordinator = new RescueCoordinator("Sam", "0712345677", "sam@example.com", "C1");
        Reporter staffReporter = new Reporter("Pat", "0712345676", "pat@example.com", true);
        Reporter publicReporter = new Reporter("Lee", "0712345675", "lee@example.com", false);

        assertEquals("Team Member - Handler", member.getRoleDescription());
        assertEquals("Rescue Cordinator", coordinator.getRoleDescription());
        assertEquals("Staff Reporter", staffReporter.getRoleDescription());
        assertEquals("Public Reporter", publicReporter.getRoleDescription());

        member.setName("Alex New");
        member.setPhone("0711111111");
        member.setEmail("new@example.com");
        member.setRole("Tracker");
        assertEquals("Alex New", member.getName());
        assertEquals("0711111111", member.getPhone());
        assertEquals("new@example.com", member.getEmail());
        assertEquals("Team Member - Tracker", member.getRoleDescription());
        assertEquals("C1", coordinator.getStaffID());
        assertEquals("M1", member.getStaffID());
    }
}
