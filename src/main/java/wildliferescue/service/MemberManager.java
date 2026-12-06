package wildliferescue.service;

//Importing relavent packages and codes
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.InvalidMemberInformationException;
import wildliferescue.exception.MemberNotFoundException;
import wildliferescue.exception.SaveMemberException;
import wildliferescue.exception.SaveTeamException;
import wildliferescue.exception.UnableToEditMemberException;
import wildliferescue.exception.UnableToEditTeamException;
import wildliferescue.io.SaveMemberData;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;

public class MemberManager {

    //Initializing the varaibles
    private final Map<String, TeamMember> members;
    private final IdGenerator id;
    private final SaveMemberData saveMemberData;

    //This will act as a constructor for member manager if no records are added previously
    public MemberManager () {
        this(Path.of("data/members.csv"));
    }

    public MemberManager(Path savePath) {
        this(new HashMap<>(), 0, savePath);
    }

    //This will act as a constructor for member manager when there are previous records
    public MemberManager (Map<String, TeamMember> members, int val) {
        this(members, val, Path.of("data/members.csv"));
    }

    public MemberManager(Map<String, TeamMember> members, int val, Path savePath) {
        this.members = members;
        this.id = new IdGenerator ("SM", val);
        saveMemberData = new SaveMemberData(savePath);
    }

    //This method will allow users to add members into the system
    public TeamMember addMember (String name, String phone, String email, String role) throws InvalidMemberInformationException, SaveMemberException {
        ArrayList <String> errors = new ArrayList<>();

        name = name.trim();
        phone = phone.trim();
        email = email.trim();
        role = role.trim();

        //Check if the values are valid
        if (name == null || name.isBlank() || !isAlpha(name)) {
            errors.add("Name is required and must contain only letters");
        }
        if (phone == null || phone.isBlank() || !isPhoneValid(phone)) {
            errors.add("Phone number is required and with a valid format (Eg - 07XXXXXXXX)");
        }
        if (email == null || email.isBlank() || !isEmailValid(email)) {
            errors.add("Email must be provided and requires a valid format (Eg - example@xxx.xx)");
        }
        if (role == null || role.isBlank() || !isAlpha(role)) {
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

        //Save member data to the CSV file
        saveMemberData.saveMember(getAllMembers().values());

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
    public synchronized TeamMember removeMember (String memberID, TeamManager teamManager) throws MemberNotFoundException, UnableToEditTeamException, SaveMemberException, SaveTeamException {
        //Check if the member is registered
        TeamMember member = searchMember(memberID);

        //Check if the selected member is within a rescue team and if so remove the member
        for (RescueTeam current : teamManager.getAllTeams()) {
            if (current.findMember(member) != null) {
                current.removeMember(member);

                //Save the updated team to the CSV file
                teamManager.saveAll();
                break;
            }
        }

        //Remove the member from the registered list 
        members.remove(member.getStaffID());
        
        //Save member data to the CSV file
        saveMemberData.saveMember(getAllMembers().values());
        return member;
    } 

    //This method will allow the user to edit the member details
    public TeamMember editMember (String memberID, String value, int attribute) throws MemberNotFoundException, UnableToEditMemberException, SaveMemberException{
        //Search for the team member 
        TeamMember member = searchMember(memberID);

        //Checks if the entered value is valid
        if (value == null || value.isBlank()) {
            throw new UnableToEditMemberException ("Update value is required"); 
        }

        //Check validity according to the selected attribute
        boolean isValid = switch (attribute) {
            case 1, 4 -> isAlpha(value);
            case 2 -> isPhoneValid(value);
            case 3 -> isEmailValid(value);
            default -> false;
        };

        //Check if validity check is passed
        if (!isValid) {
            throw new UnableToEditMemberException ("The entered value is invalid please enter a valid value");
        }

        //Edit the current member with the new attribute value
        value = value.trim();
        switch (attribute) {
            case 1 -> member.setName(value);
            case 2 -> member.setPhone(value);
            case 3 -> member.setEmail(value);
            case 4 -> member.setRole(value);
        }

        //Save member data to the CSV file
        saveMemberData.saveMember(getAllMembers().values());

        return member;
    }

    //Helper method which is used to validate email format
    private boolean isEmailValid (String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    //Helper method which is used to validate phone number format
    private boolean isPhoneValid (String phone) {
        return phone.matches("^07[01245678]\\d{7}$");
    }

    //Helper method which is used to validate text
    private boolean isAlpha (String text) {
        return text.matches("[a-zA-Z\\s]+");
    }

}
