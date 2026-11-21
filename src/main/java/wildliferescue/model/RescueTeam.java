package wildliferescue.model;

//Importing all relavent libraries
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.TeamStatus;

public class RescueTeam {

    //Defining the class variables and initializing them
    private final String teamID;
    private final List<TeamMember> members;
    private final Set<AnimalType> animalCategories;
    private final Set<String> skills;
    private final Set<Equipment> equipment;
    private TeamStatus status;
    private int maxNoSimulIncidents;

    //Construtor for the rescue team class
    public RescueTeam (String teamID, List<TeamMember> members, Set<AnimalType> animalCategories, Set<String> skills, 
                        Set<Equipment> equipment, TeamStatus status, int maxNoSimulIncidents) {
        this.teamID = teamID;
        this.members = new ArrayList <>(members);
        this.animalCategories = new HashSet<>(animalCategories);
        this.skills = new HashSet<>(skills);
        this.equipment = new HashSet<>(equipment);
        this.status = status;
        this.maxNoSimulIncidents = maxNoSimulIncidents;
    }

    //Getters and setters
    public String getTeamID () { return this.teamID; }
    public List<TeamMember> getMembers () { return Collections.unmodifiableList(members); }
    public Set<AnimalType> getAnimalCategories () { return Collections.unmodifiableSet(animalCategories); }
    public Set<String> getSkills () { return Collections.unmodifiableSet(skills); }
    public Set<Equipment> getEquipment () { return Collections.unmodifiableSet(equipment); }
    public TeamStatus getStatus () { return this.status; }
    public int getMaxNoSimulIncidents () { return this.maxNoSimulIncidents; }
    public void setStatus (TeamStatus status) { this.status = status; }
    public void setMaxNoSimulIncidents (int maxNoSimulIncidents) { this.maxNoSimulIncidents = maxNoSimulIncidents; }

}
