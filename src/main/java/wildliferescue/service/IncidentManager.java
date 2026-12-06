package wildliferescue.service;

//Importing relavent codes and libraries
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import wildliferescue.exception.IncidentCancelException;
import wildliferescue.exception.IncidentNotFoundException;
import wildliferescue.exception.InvalidIncidentInformationException;
import wildliferescue.exception.MissingLocationException;
import wildliferescue.exception.SaveIncidentException;
import wildliferescue.exception.SaveTeamException;
import wildliferescue.exception.TeamMatchException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.exception.TeamUnavailableException;
import wildliferescue.exception.UnableToCalculatePriorityException;
import wildliferescue.exception.UnableToCategorizePriorityException;
import wildliferescue.io.SaveIncidentData;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

public class IncidentManager {
    //Initializing the varaibles
    private final Map<String, RescueIncident> incidents;
    private final IdGenerator id;
    private final PriorityClassifier classifier;
    private final TeamManager teamManager;
    private final SaveIncidentData saveIncidentData;
    
    //Use this constructor if there are no previosuly stored incidents
    public IncidentManager (TeamManager teamManager) {
        this(teamManager, Path.of("data/incidents.csv"));
    }

    public IncidentManager(TeamManager teamManager, Path savePath) {
        this(teamManager, new ConcurrentHashMap<>(), 0, savePath);
    }

    //Use this constructor if there are previosuly stored incidents
    public IncidentManager (TeamManager teamManager, Map<String, RescueIncident> incidentManager, int value) {
        this(teamManager, incidentManager, value, Path.of("data/incidents.csv"));
    }

    public IncidentManager(TeamManager teamManager, Map<String, RescueIncident> incidentManager, int value,
            Path savePath) {
        incidents = incidentManager;
        this.id = new IdGenerator("I",value);
        this.classifier = new PriorityClassifier();
        this.teamManager = teamManager;
        saveIncidentData = new SaveIncidentData(savePath);
    }

    //This method will allow the users to report an incident
    public RescueIncident reportIncident (AnimalType animal, AnimalCondition condition, String location, RiskLevel risk,
            int noOfAnimals, boolean isImmediateDanger, Set<EquipmentType> requirements, 
            Reporter reporter) throws MissingLocationException,InvalidIncidentInformationException, 
            UnableToCalculatePriorityException, UnableToCategorizePriorityException, SaveIncidentException {

            //Check if the entered values are valid
            ArrayList<String> errors = new ArrayList<>();

            if (animal == null) {
                errors.add("Animal type is required");
            }
            if (condition == null) {
                errors.add("Animal condition is required");
            }
            if (location == null || location.isBlank()) {
                errors.add("Location is required and must not be empty");
            }
            if (risk == null) {
                errors.add("Risk level must be provided");
            }
            if (noOfAnimals < 1) {
                errors.add("Number of animals caught in the incident must be at least one");
            }
            if (reporter == null) {
                errors.add("Reporter details must be provided");
            }
            //Added a conditon to precheck if location is valid
            if (location == null || location.isBlank()) {
                throw new MissingLocationException ("Location is required");
            }

            //Check if any errors were detected
            if (!errors.isEmpty()) {
                throw new InvalidIncidentInformationException (String.join("\n", errors));
            }

            //Generate the next ID for the incident
            String ID = id.nextId();
            RescueIncident incident = new RescueIncident(ID, animal, condition, location.trim(), risk, noOfAnimals, isImmediateDanger, requirements, reporter);

            //Set the priority level and score for the newly reported incident
            int priorityScore = classifier.priorityScore(condition, isImmediateDanger, noOfAnimals, risk);
            PriorityLevel level = classifier.categorizeScore(priorityScore);
            incident.setPriority(level, priorityScore);

            //Add the incident to the incident map
            incidents.put(ID, incident);

            //Save the newly added record to the CSV file
            saveIncidentData.saveIncidents(getAllIncidents());
            return incident;
    }

    //This method will allow the user to get all the incidents
    public List<RescueIncident> getAllIncidents () { return List.copyOf(incidents.values()); }

    //This method will allow the user to search a icnident from the incident list
    public RescueIncident searchIncident (String searchIncidentID) throws IncidentNotFoundException, InvalidIncidentInformationException {
        //Check if the search incident is valid
        if (searchIncidentID == null || searchIncidentID.isBlank()) {
            throw new InvalidIncidentInformationException ("Incident ID must be provided");
        }

        //Clean the ID before searching the map
        searchIncidentID = searchIncidentID.trim().toUpperCase();
        
        //Get the rescue incident from the incident map
        RescueIncident incident = incidents.get(searchIncidentID);
        if (incident == null) {
            throw new IncidentNotFoundException ("Incident with an ID of %s was not found".formatted(searchIncidentID));
        }

        return incident;
    }

    //This method will allow the user to get all pending incidents
    public ArrayList<RescueIncident> getAllPendingIncidents () {
        //Create an empty arraylist to store pending incidents
        ArrayList<RescueIncident> pendingIncidents = new ArrayList<>();

        //Loop through the existing incident list to obtain current incidents
        for (RescueIncident current : incidents.values()) {
            if (current.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pendingIncidents.add(current);
            }
        }

        //Sort the incidets according to priority
        pendingIncidents = sortIncidents(pendingIncidents);
        return pendingIncidents;
    }

    //This method will allow the user to sort the incidents according to piroirty score and id
    private ArrayList<RescueIncident> sortIncidents(ArrayList<RescueIncident> list) {
        ArrayList<RescueIncident> sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparingInt(RescueIncident::getPriorityScore).reversed()
                .thenComparing(RescueIncident::getIncidentID));
        return sorted;
    }

    //This method will allow the user to assign an incident to a given team
    public synchronized RescueTeam assignIncident (List<RescueTeam> teams, String teamID, String incidentID) 
        throws IncidentNotFoundException, InvalidIncidentInformationException, 
            TeamNotFoundException, TeamMatchException, TeamUnavailableException, SaveIncidentException, SaveTeamException {
        //Obtain the incident using incident search
        RescueIncident assignIncident = searchIncident(incidentID);

        // Only pending incidents can be assigned
        if (assignIncident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new InvalidIncidentInformationException(
                "Incident %s is not pending assignment (status: %s)"
                    .formatted(assignIncident.getIncidentID(), assignIncident.getStatus()));
        }

        //Obtain the rescue team using team search
        RescueTeam selectedTeam = teamManager.searchTeam(teamID);

        //Check if the selected team is within the selectable teams list
        if (!teams.contains(selectedTeam)) {
            throw new TeamMatchException ("The team %s can not be assigned into the incident %s".formatted(selectedTeam.getTeamID(), assignIncident.getIncidentID()));
        }

        //Add the assigned incident to the selected team
        selectedTeam.addIncident(assignIncident.getIncidentID());

        //Save the updated team workload to the CSV file
        teamManager.saveAll();

        //Update the incident status and add assigned team id into the incident
        assignIncident.setStatus(IncidentStatus.ASSIGNED);
        assignIncident.setTeamAssigned(selectedTeam.getTeamID());

        //Save the edited record to the CSV file
        saveIncidentData.saveIncidents(getAllIncidents());
        return selectedTeam;
    }

    //This method will allow the coordinator to cancel an incident
    public synchronized RescueIncident cancelIncident (String incidentID) 
        throws IncidentNotFoundException, InvalidIncidentInformationException, IncidentCancelException, SaveIncidentException, SaveTeamException{
        //Search for the incident
        RescueIncident incident = searchIncident(incidentID);

        //Set an incident to cancel state only if it can be canceled
        if (incident.getStatus() == IncidentStatus.CANCELED || incident.getStatus() == IncidentStatus.COMPLETED) {
            throw new IncidentCancelException ("Incident (%s) can not be canceled".formatted(incident.getIncidentID()));
        }

        //Remove the incident from active incidents within a team if assigned
        if (incident.getStatus() == IncidentStatus.ASSIGNED) {
            for (RescueTeam i : teamManager.getAllTeams()) {
                if (i.getActiveIncidents().contains(incident.getIncidentID())) {
                    i.removeIncident(incidentID);
                    break;
                }
            }

            //Save the updated team workload to the CSV file
            teamManager.saveAll();
        }

        //Mark the incident as canceled in incidents
        incident.setStatus(IncidentStatus.CANCELED);

        //Save the incidents to the CSV file
        saveIncidentData.saveIncidents(getAllIncidents());
        return incident;
    }

    //This method will save all the current incidents to the CSV file
    public void saveAll () throws SaveIncidentException {
        saveIncidentData.saveIncidents(getAllIncidents());
    }
}
