package wildliferescue.model;

//Importing all relavent libraries
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.exception.TeamUnavailableException;
import wildliferescue.exception.UnableToEditTeamException;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.TeamStatus;

public class RescueTeam {

    //Defining the class variables and initializing them
    private final String teamID;
    private final List<TeamMember> members;
    private final Set<AnimalType> animalCategories;
    private final Set<String> skills;
    private final Set<Equipment> equipment;
    private final List<String> activeIncidentsIds;
    private TeamStatus status;
    private int maxNoSimulIncidents;

    //Construtor for the rescue team class
    public RescueTeam (String teamID, List<TeamMember> members, Set<AnimalType> animalCategories, Set<String> skills, 
                        Set<Equipment> equipment, int maxNoSimulIncidents) throws InvalidTeamInformationException {

        //Created a array list to store all the applicable errors
        ArrayList <String> errors = new ArrayList<>();

        //Added a validation check before the object is created to act as a rule set before creating an object
        if (teamID == null || teamID.isBlank()) {
            errors.add("Team ID is required");
        }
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
            errors.add("Max number of simultaneous incidents must be at least 1");
        }

        //Checks if any errors are detected
        //If errors are detected throw and exception
        if (!errors.isEmpty()) {
            throw new InvalidTeamInformationException (String.join("\n", errors));
        }

        this.teamID = teamID;
        this.members = new ArrayList <>(members);
        this.animalCategories = new HashSet<>(animalCategories);
        this.skills = new HashSet<>(skills);
        this.equipment = (equipment == null) ? new HashSet<>() : new HashSet<>(equipment);
        this.status = TeamStatus.AVAILABLE;
        this.maxNoSimulIncidents = maxNoSimulIncidents;
        this.activeIncidentsIds = new ArrayList <>();
    }

    //Constructor for the rescue team if teams have been previously loaded
    public RescueTeam (String teamID, List<TeamMember> members, Set<AnimalType> animalCategories, Set<String> skills, 
                        Set<Equipment> equipment, int maxNoSimulIncidents, List<String> activeIncidentsIds, TeamStatus status) {
        this.teamID = teamID;
        this.members = members;
        this.animalCategories = animalCategories;
        this.skills = skills;
        this.equipment = equipment;
        this.maxNoSimulIncidents = maxNoSimulIncidents;
        this.activeIncidentsIds = activeIncidentsIds;
        this.status = status;
    }

    //Getters and setters
    public String getTeamID () { return this.teamID; }
    public synchronized List<TeamMember> getMembers () { return new ArrayList<>(members); }
    public synchronized Set<AnimalType> getAnimalCategories () { return new HashSet<>(animalCategories); }
    public synchronized Set<String> getSkills () { return new HashSet<>(skills); }
    public synchronized Set<Equipment> getEquipment () { return new HashSet<>(equipment); }
    public synchronized TeamStatus getStatus () { return this.status; }
    public synchronized int getMaxNoSimulIncidents () { return this.maxNoSimulIncidents; }
    public synchronized List<String> getActiveIncidents () { return new ArrayList<>(activeIncidentsIds); }
    public synchronized int getActiveIncidentCount () { return  activeIncidentsIds.size(); }
    public synchronized int getSpareCapacity() { return maxNoSimulIncidents - activeIncidentsIds.size(); }

    //Checks if a team is able to undertake more incidentss
    public synchronized boolean hasCapacity () {
        return (status != TeamStatus.UNAVAILABLE && (maxNoSimulIncidents > activeIncidentsIds.size()));
    }

    //This method allows to add incidents id to a team in order to track its assignments
    public synchronized void addIncident (String incidentID)throws TeamUnavailableException{ 
        //Checks if the incident id is valid
        if (incidentID == null || incidentID.isBlank()) {
            throw new IllegalArgumentException ("Incident ID is required");
        }

        //Checks if the current icident is adde to the list
        if (activeIncidentsIds.contains(incidentID)) { return; }

        //Checks if the team is able to handel another incident
        if (!hasCapacity ()) {
            throw new TeamUnavailableException ("Team " + teamID + " is unavailable or at full capacity");
        }

        activeIncidentsIds.add(incidentID);
        status = TeamStatus.ASSIGNED;
    }

    //This method checks if an incident is added and removes if it is found
    public synchronized boolean removeIncident (String incidentID) throws IllegalArgumentException{
        //Checks if the incident id is valid
        if (incidentID == null || incidentID.isBlank()) {
            throw new IllegalArgumentException ("Incident ID is required");
        }

        //Removed the incident id if found
        boolean removed = activeIncidentsIds.remove(incidentID);

        //Sets the team status to available if the number of active incidents is 0
        if (removed && activeIncidentsIds.isEmpty() && status != TeamStatus.UNAVAILABLE) {
            status = TeamStatus.AVAILABLE; 
        }
        return removed;
    }

    //This method will add a skill to the exsisting teams skill set
    public synchronized boolean addSkill (String skill) throws UnableToEditTeamException {
        //Checks if the skill is either null or empty
        if (skill == null || skill.isBlank()) {
            throw new UnableToEditTeamException ("Skill is required");
        }

        skill = skill.trim().toLowerCase();
        if (!EquipmentType.isValidSkill(skill)) {
            throw new UnableToEditTeamException(
            "Unknown skill '%s'. Valid skills: %s".formatted(skill, EquipmentType.getAllSkills()));
        }
        
        return skills.add(skill);
    }

    //This method will remove a skill from the exsisting skill set
    public synchronized void removeSkill (String skill) throws UnableToEditTeamException {
        //Checks if the skill is either null or empty
        if (skill == null || skill.isBlank()) {
            throw new UnableToEditTeamException ("Skill is required");
        }

        //Checks if the skill is already in the set
        if (!skills.contains(skill.trim().toLowerCase())) {
            throw new UnableToEditTeamException ("Skill of %s not found in %s"
            .formatted(skill.trim().toLowerCase(), this.teamID));
        }

        //Checks if there is more than one skill available in the team after removal
        if (skills.size() == 1) {
            throw new UnableToEditTeamException ("Unable to remove the final skill");
        }

        skills.remove(skill.trim().toLowerCase());
    }

    //This method will allow to add members into an already existing team
    public synchronized void addMember (TeamMember member) throws UnableToEditTeamException{
        //Checks if the member is null
        if (member == null) {
            throw new UnableToEditTeamException ("Member is required");
        }

        //Check if the member is already added into the team
        if (findMember(member) != null) {
            throw new UnableToEditTeamException ("Member %s is already added to team %s"
                .formatted(member.getStaffID(), this.teamID));
        }

        members.add(member);
    }

    //This method will allow to remove members from the team
    public synchronized void removeMember (TeamMember member) throws UnableToEditTeamException {
        //Checks if the member is null
        if (member == null) {
            throw new UnableToEditTeamException ("Member is required");
        }

        //Checks if the team has this specific member
        TeamMember find = findMember(member);
        if (find == null) {
            throw new UnableToEditTeamException ("The member %s is not with the team %s"
                                            .formatted(member.getStaffID(), this.teamID));
        }

        //Checks if this is the last member
        if (members.size () == 1) {
            throw new UnableToEditTeamException ("Unable to remove the final team member");
        }

        members.remove(find);
    }

    //This is a helper method in order to find a team member exsist using staff id
    public synchronized TeamMember findMember (TeamMember find) {
        for (TeamMember current : members) {
            if (current.getStaffID().equals(find.getStaffID())) {
                return current;
            }
        }

        return null;
    }

    //This method will allow to add new animal categories for rescue teams
    public synchronized boolean addAnimalCategory (AnimalType category) throws UnableToEditTeamException{
        //Checks if the category is null
        if (category == null) {
            throw new UnableToEditTeamException ("Animal category is required");      
        }

        return animalCategories.add(category);
    }

    //This method will allow users to remove exsisting animal categories
    public synchronized void removeAnimalCategory (AnimalType category) throws UnableToEditTeamException {
        //Checks if the category is null
        if (category == null) {
            throw new UnableToEditTeamException ("Animal category is required");      
        }

        //Check if the animal category exist in this team
        if (!animalCategories.contains(category)) {
            throw new UnableToEditTeamException (
                "Animal category (%s) was not found in team %s".formatted(category, this.teamID));
        }

        //Check if this is the final animal category
        if (animalCategories.size() == 1) {
            throw new UnableToEditTeamException ("Unable to remove final animal category");
        }

        animalCategories.remove(category);
    }

    //This method will allow users to add equipment into a team
    public synchronized void addEquipment (Equipment newEquipment) throws UnableToEditTeamException{
        //Checks if the new equipment is null
        if (newEquipment == null) {
            throw new UnableToEditTeamException ("Equipment is required");
        }

        //Check if the equipment already exist in the team
        if (findEquipment(newEquipment) != null) {
            throw new UnableToEditTeamException (
                "Equipment (%s, %s) is already added to the team %s".formatted
                (newEquipment.getName(), newEquipment.getModel(), this.teamID));
        }

        equipment.add(newEquipment);
    }

    //This method will allow users to remove equipment into a team
    public synchronized void removeEquipment (Equipment removeEquipment) throws UnableToEditTeamException {
        //Checks if the new equipment is null
        if (removeEquipment == null) {
            throw new UnableToEditTeamException ("Equipment is required");
        }

        //Check if the equipment  exists in the team
        Equipment found = findEquipment(removeEquipment);
        if (found == null) {
            throw new UnableToEditTeamException (
                "Equipment (%s, %s) is not added to the team %s".formatted
                (removeEquipment.getName(), removeEquipment.getModel(), this.teamID));
        }

        equipment.remove(found);
    }

    //This is a helper method in order to check if the same equipment exsist
    public synchronized Equipment findEquipment (Equipment find) {
        for (Equipment current : equipment) {
            if (current.getEquipmentId().equals(find.getEquipmentId())) {
                    return current;
                }
        }

        return null;
    }

    //This method allows to set a rescue teams status as available
    public synchronized void markAvailable () {
        //Checks if the current team is doing any assignments
        status = activeIncidentsIds.isEmpty() ? TeamStatus.AVAILABLE : TeamStatus.ASSIGNED;
    }

    //This method allows a set a rescue teams status as unavailable
    public synchronized List<String> markUnavailable (){
        status = TeamStatus.UNAVAILABLE;
        return new ArrayList<>(activeIncidentsIds);
    }

    //This method allows to set a new maximum number of simultaneous incidents
    public synchronized void setMaxSimulIncidents (int value) throws UnableToEditTeamException{
        //Check if the value is valid
        if (value < 1) {
            throw new UnableToEditTeamException ("A valid value for maximum number of incidents is required");
        }

        //Check if the new value allows the current workload
        if (value < activeIncidentsIds.size()) {
            throw new UnableToEditTeamException (
                "Unable to set maximum incidents value to %d since team (%s) is handling %d incidents"
                    .formatted(value,this.teamID, activeIncidentsIds.size()));
        }

        maxNoSimulIncidents = value;
    }

    //This method will allow the user to check if an equipment type is valid
    public synchronized boolean hasEquipment(Set<EquipmentType> required) {
        Set<EquipmentType> owned = new HashSet<>();
        for (Equipment item : equipment) {
            owned.add(item.getType());
        }
        return owned.containsAll(required);
    }

    //Checks if the team can handle the given animal type
    public synchronized boolean canHandle(AnimalType animal) {
        return animal != null && animalCategories.contains(animal);
    }

    //Checks if the team has every required skill (an empty or null set always passes)
    public synchronized boolean hasSkills(Set<String> required) {
        if (required == null || required.isEmpty()) {
            return true;
        }
        return skills.containsAll(required);
    }

}