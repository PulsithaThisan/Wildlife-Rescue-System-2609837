package wildliferescue.service;

//Import relavent codes and packages
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import wildliferescue.exception.IncidentNotFoundException;
import wildliferescue.exception.InvalidIncidentInformationException;
import wildliferescue.exception.TeamMatchException;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;

public class TeamMatch {

    private final IncidentManager incidentManager;
    private final TeamManager teamManager;

    public TeamMatch (IncidentManager incidentManager, TeamManager teamManager) {
        this.incidentManager = incidentManager;
        this.teamManager = teamManager;
    }

    public List<RescueTeam> matchTeam (String incidentID) 
        throws IncidentNotFoundException, InvalidIncidentInformationException, TeamMatchException {
        //Searches for the rescue incident
        RescueIncident incident = incidentManager.searchIncident(incidentID);
        
        //Check if the incident is a pending incident
        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new TeamMatchException ("Incident %s is not a pending assignment".formatted(incident.getIncidentID()));
        }

        //Taking the attributes of the incident that are considered when matching teams
        AnimalType animal_category = incident.getAnimal();
        Set<EquipmentType> required_equipment = incident.getRequiredEquipment();
        Set<String> required_skills = incident.getRequiredSkills();

        //This line will take all the teams that are able to take more incidents
        List<RescueTeam> availableTeams = teamManager.getAvailableTeams();

        //Check if there are available teams that are able to take new assignments
        if (availableTeams.isEmpty()) {
            throw new TeamMatchException ("There are no teams available to take new assignments");
        }

        //Filter out incompatible teams and all compatible teams into a new arraylist
        List<RescueTeam> suitable = new ArrayList<>();
        for (RescueTeam team : availableTeams) {
            if (team.canHandle(animal_category) && team.hasSkills(required_skills) && team.hasEquipment(required_equipment)) {
                suitable.add(team);
            }
        }

        suitable.sort(Comparator.comparingInt(RescueTeam::getActiveIncidentCount)
            .thenComparingInt(t -> -t.getSpareCapacity())
            .thenComparing(RescueTeam::getTeamID));

        return suitable;
    }
}
