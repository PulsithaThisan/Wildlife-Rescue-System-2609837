package wildliferescue.service;

import java.util.HashMap;
//Importing the relavent packages and codes
import java.util.Map;

import wildliferescue.model.TeamMember;
import wildliferescue.service.IdGenerator;

public class MemberManager {

    //Initializing the varaibles
    private final Map<String, TeamMember> members;
    private final IdGenerator id;

    //This will act as a constructor for member manager if no records are added previously
    public MemberManager () {
        members = new HashMap<>();
        this.id = new IdGenerator ("STAFF", 0);
    }

    public TeamMember addMember (String name, String phone, String email, String role) {
        
    }

}
