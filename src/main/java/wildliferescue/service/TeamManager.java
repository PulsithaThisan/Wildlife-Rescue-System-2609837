package wildliferescue.service;

//Importing relavent packages and other codes
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import wildliferescue.exception.IncidentCompleteException;
import wildliferescue.exception.IncidentNotFoundException;
import wildliferescue.exception.InvalidIncidentInformationException;
import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.exception.SaveIncidentException;
import wildliferescue.exception.SaveTeamException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.exception.UnableToRemoveTeamException;
import wildliferescue.io.SaveTeamData;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;

public class TeamManager {
    
    //Defining the varaibles to its initial state
    private final Map <String, RescueTeam> teams;
    private final IdGenerator id;
    private final SaveTeamData saveTeamData;

    //No parameter constructor is made, used if no previous teams have been registered
    public TeamManager () {
        this(Path.of("data/teams.csv"));
    }

    public TeamManager(Path savePath) {
        this(new HashMap<>(), 0, savePath);
    }

    //Parameter constructor is made, used if previously teams have been registered
    public TeamManager (Map <String, RescueTeam> teams, int value) {
        this(teams, value, Path.of("data/teams.csv"));
    }

    public TeamManager(Map<String, RescueTeam> teams, int value, Path savePath) {
        this.teams = teams;
        this.id = new IdGenerator("TEAM", value);
        saveTeamData = new SaveTeamData(savePath);
    }

    //This method registers a team into the Map
    public RescueTeam registerTeam (List<TeamMember> members, Set<AnimalType> animalCategories, Set<String> skills, 
                        Set<Equipment> equipment, int maxNoSimulIncidents) throws InvalidTeamInformationException, SaveTeamException {
        //Created a array list to store all the applicable errors
        ArrayList <String> errors = new ArrayList<>();

        //Added a validation check before the object is created to act as a rule set before creating an object
        if (members == null || members.isEmpty()) {
            errors.add("At least one member is required");
        }
        if (animalCategories == null || animalCategories.isEmpty()){
            errors.add("At least one animal category is required");
        }
        Set<String> cleanSkills = new HashSet<>();
        if (skills == null || skills.isEmpty()){
            errors.add("At least one rescue skill is required");
        } else {
            for (String s : skills) {
                String clean = (s == null) ? "" : s.trim().toLowerCase();
                if (EquipmentType.isValidSkill(clean)) {
                    cleanSkills.add(clean);
                } else {
                    errors.add("Unknown skill '%s'. Valid skills: %s"
                        .formatted(clean, EquipmentType.getAllSkills()));
                }
            }
        }
        if (maxNoSimulIncidents < 1) {
            errors.add("Max number of simultaneous incidents must be at least 1");
        }

        //Checks if any errors are detected
        //If errors are detected throw and exception
        if (!errors.isEmpty()) {
            throw new InvalidTeamInformationException (String.join("\n", errors));
        }
        
        //Generates a team ID
        String ID = id.nextId();

        //Create a new team object and save the value within the Map
        RescueTeam registerdTeam = new RescueTeam(ID, members, animalCategories, cleanSkills, equipment, maxNoSimulIncidents);
        teams.put(ID, registerdTeam);

        //Save the teams to the CSV file
        saveTeamData.saveTeams(getAllTeams());

        //Return the registered team
        return registerdTeam;
    }

    //This method will provide a Map of all the registered teams
    public List<RescueTeam> getAllTeams () { return List.copyOf(teams.values()); }

    //This method will return all the available teams
    public List <RescueTeam> getAvailableTeams () {
        List <RescueTeam> availableTeams = new ArrayList<>();

        //This loop will loop through the registered team list and check if the status is available
        for (Map.Entry <String, RescueTeam> entry : teams.entrySet()) {
            if (entry.getValue().hasCapacity()) {
                availableTeams.add(entry.getValue());
            }
        }

        return availableTeams;
    }

    //This method will search a team from the registered team list and throw a exception if the team is not found
    public RescueTeam searchTeam (String searchTeamID) throws TeamNotFoundException{
        //Condition to avoid blank or null crashes
        if (searchTeamID == null || searchTeamID.isBlank()) {
            throw new TeamNotFoundException ("Team ID is required");
        }

        //Clean the team ID before passing the value
        searchTeamID = searchTeamID.trim().toUpperCase();

        //This will obtain the rescue team and create an exception if the team is invalid
        RescueTeam team = teams.get(searchTeamID);
        if (team == null) {
            throw new TeamNotFoundException ("No team was found with the ID - " + searchTeamID);
        }

        return team;
    }

    //This method will remove a given team from the registered teams
    public synchronized RescueTeam removeTeam (String teamID) throws TeamNotFoundException, UnableToRemoveTeamException, SaveTeamException {
        RescueTeam team = searchTeam(teamID);

        //Checks if the team has any pending assignments
        if (!team.getActiveIncidents().isEmpty()) {
            throw new UnableToRemoveTeamException ("Team " + team.getTeamID()
                + " cannot be removed: it still has " + team.getActiveIncidents().size() + " active incident(s)");
        }

        //Remove team from the saved list of teams
        teams.remove(team.getTeamID());

        //Save the teams to the CSV file
        saveTeamData.saveTeams(getAllTeams());
        return team;
    }

    //This method will allow the rescue team to mark an incident as completed
    public synchronized RescueIncident markIncidentComplete (String incidentID, IncidentManager incidentManager, String currentTeam) 
                        throws IncidentNotFoundException, InvalidIncidentInformationException, TeamNotFoundException, IncidentCompleteException, SaveTeamException, SaveIncidentException {
        //Search for the incident
        RescueIncident incident = incidentManager.searchIncident(incidentID);

        //Check if the incident is in the current team
        RescueTeam team = searchTeam(currentTeam);
        if (!team.getActiveIncidents().contains(incident.getIncidentID())) {
            throw new IncidentCompleteException ("The given incident (%s) is not an active incident of the team %s"
                        .formatted(incident.getIncidentID(), team.getTeamID()));
        }
        team.removeIncident(incident.getIncidentID());

        //Mark the incident status as complete
        incident.setStatus(IncidentStatus.COMPLETED);
        
        //Save the teams to the CSV file
        saveTeamData.saveTeams(getAllTeams());

        //Save the completed status of the incident to the CSV file
        incidentManager.saveAll();
        return incident;
    }

    //This method will save all the current teams to the CSV file
    public void saveAll () throws SaveTeamException {
        saveTeamData.saveTeams(getAllTeams());
    }
}
