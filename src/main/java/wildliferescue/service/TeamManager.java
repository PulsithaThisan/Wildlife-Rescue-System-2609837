package wildliferescue.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;

public class TeamManager {
    
    //Defining the varaibles to its initial state
    private Map <String, RescueTeam> teams;
    private final IdGenerator id;

    //No parameter constructor is made, used if no previous teams have been registered
    public TeamManager () {
        this.teams = new HashMap <>();
        this.id = new IdGenerator("TEAM", 0);
    }

    //This method registers a team into the Map
    public RescueTeam registerTeam (List<TeamMember> members, Set<AnimalType> animalCategories, Set<String> skills, 
                        Set<Equipment> equipment, int maxNoSimulIncidents) throws InvalidTeamInformationException {
        //Created a array list to store all the applicable errors
        ArrayList <String> errors = new ArrayList<>();

        //Added a validation check before the object is created to act as a rule set before creating an object
        if (members == null || members.isEmpty()) {
            errors.add("At least one member is required");
        }
        if (animalCategories == null || animalCategories.isEmpty()){
            errors.add("At least one animal category is required");
        }
        if (skills == null || skills.isEmpty()){
            errors.add("At least one rescue skill is required");
        }
        if (maxNoSimulIncidents < 1) {
            errors.add("Max number of simultaneous incidents may not be 0 or negative");
        }
        if (equipment == null){
            errors.add("Equpment may not be 0 or negative");
        }

        //Checks if any errors are detected
        //If errors are detected throw and exception
        if (!errors.isEmpty()) {
            throw new InvalidTeamInformationException (String.join("\n", errors));
        }
        
        //Generates a team ID
        String ID = id.nextId();

        //Create a new team object and save the value within the Map
        RescueTeam registerdTeam = new RescueTeam(ID, members, animalCategories, skills, equipment, maxNoSimulIncidents);
        teams.put(ID, registerdTeam);

        //Return the registered team
        return registerdTeam;
    }
}
