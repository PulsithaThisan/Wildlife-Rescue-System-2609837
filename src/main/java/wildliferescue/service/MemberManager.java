package wildliferescue.service;

//Importing relavent packages and codes
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.InvalidMemberInformationException;
import wildliferescue.exception.MemberNotFoundException;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;

public class MemberManager {

    //Initializing the varaibles
    private final Map<String, TeamMember> members;
    private final IdGenerator id;

    //This will act as a constructor for member manager if no records are added previously
    public MemberManager () {
        members = new HashMap<>();
        this.id = new IdGenerator ("STAFF", 0);
    }

    //This method will allow users to add members into the system
    public TeamMember addMember (String name, String phone, String email, String role) throws InvalidMemberInformationException {
        ArrayList <String> errors = new ArrayList<>();

        //Check if the values are valid
        if (name == null || name.isBlank()) {
            errors.add("Name is required");
        }
        if (phone == null || phone.isBlank() || !phone.matches("^07[01245678]\\\\d{7}$")) {
            errors.add("Phone number is required and with a valid format (Eg - 07XXXXXXXX)");
        }
        if (email == null || email.isBlank() || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            errors.add("Email must be provided and requires a valid format (Eg - example@xxx.xx)");
        }
        if (role == null || role.isBlank()) {
            errors.add("Role must be provided");
        }

        if (!errors.isEmpty()) {
            throw new InvalidMemberInformationException (String.join("\n", errors));
        }

        //Get the next valid member id
        String ID = id.nextId();

        //Create the new member object and add it to the hash map
        TeamMember member = new TeamMember(name, phone, email, ID, role);
        members.put(ID, member);

        return member;
    }

    //This method will return all the currently registerd member
    public Map<String, TeamMember> getAllMembers () { return Collections.unmodifiableMap(members); }

    //This method will search a member from the registered members list and throw a exception if the member is not found
    public TeamMember searchMember (String searchMemberID) throws MemberNotFoundException {
        //Condition to avoid blank or null crashes
        if (searchMemberID == null || searchMemberID.isBlank()) {
            throw new MemberNotFoundException ("Member staff ID is required");
        }

        //Clean the member ID before passing the value
        searchMemberID = searchMemberID.trim().toUpperCase();

        //This will obtain the rescue member and create an exception if the member is invalid
        TeamMember member = members.get(searchMemberID);
        if (member == null) {
            throw new MemberNotFoundException ("No member was found with the staff ID - " + searchMemberID);
        }

        return member;
    }

    //This method will allow the user to remove a member from the member list
    public synchronized TeamMember removeMember (String memberID, TeamManager teamManager) throws MemberNotFoundException {
        //Check if the member is registered
        TeamMember member = searchMember(memberID);

        //Check if the selected member is within a rescue team and if so remove the member
        boolean removed = false;
        Map<String, RescueTeam> teams = teamManager.getAllTeams ();
        for (RescueTeam current : teams.values()) {
            removed = current.getMembers().removeIf(currentMember -> currentMember.getStaffID().equals(member.getStaffID()));
            if (removed) { break; }
        }

        //Remove the member from the registered list if not registered within a team
        if (!removed) {
            members.remove(member.getStaffID());
        }

        return member;
    } 

}
