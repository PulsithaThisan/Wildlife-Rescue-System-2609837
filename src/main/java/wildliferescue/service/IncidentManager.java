package wildliferescue.service;

//Importing relavent codes and libraries
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import wildliferescue.exception.IncidentNotFoundException;
import wildliferescue.exception.InvalidIncidentInformationException;
import wildliferescue.exception.MissingLocationException;
import wildliferescue.exception.UnableToCalculatePriorityException;
import wildliferescue.exception.UnableToCategorizePriorityException;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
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
    
    //Use this constructor if there are no previosuly stored incidents
    public IncidentManager () {
        incidents = new HashMap <>();
        this.id = new IdGenerator("I",0);
        this.classifier = new PriorityClassifier();
    }

    //This method will allow the users to report an incident
    public RescueIncident reportIncident (AnimalType animal, AnimalCondition condition, String location, RiskLevel risk,
            int noOfAnimals, boolean isImmediateDanger, Set<EquipmentType> requirements, 
            Reporter reporter) throws MissingLocationException,InvalidIncidentInformationException, 
            UnableToCalculatePriorityException, UnableToCategorizePriorityException {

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
            if (noOfAnimals == 0) {
                errors.add("Number of animals caught in the incident must be at least one");
            }
            if (requirements == null || requirements.isEmpty()) {
                errors.add("At least one reuqired skills must be provided");
            }
            if (reporter == null) {
                errors.add("Reporter details must be provided");
            }

            //Check if any errors were detected
            if (!errors.isEmpty()) {
                throw new InvalidIncidentInformationException (String.join("\n", errors));
            }

            //Generate the next ID for the incident
            String ID = id.nextId();
            RescueIncident incident = new RescueIncident(ID, animal, condition, location, risk, noOfAnimals, isImmediateDanger, requirements, reporter);

            //Set the priority level and score for the newly reported incident
            int priorityScore = classifier.priorityScore(condition, isImmediateDanger, noOfAnimals, risk);
            PriorityLevel level = classifier.categorizeScore(priorityScore);
            incident.setPriority(level, priorityScore);

            //Add the incident to the incident map
            incidents.put(ID, incident);
            return incident;
    }

    //This method will allow the user to get all the incidents
    public Map<String, RescueIncident> getAllIncidents () { return Collections.unmodifiableMap(incidents); }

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
    public synchronized ArrayList<RescueIncident> getAllPendingIncidents () {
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

    //This method will allow the user to sort incidents according to thier priority
    private ArrayList<RescueIncident> sortIncidents (ArrayList<RescueIncident> incidents) {
        //Check if incidents were obtained
        if (incidents == null || incidents.isEmpty()) {
            return null;
        }

        //Initialize 3 list to store each priority level incidents
        ArrayList<RescueIncident> criticalIncidents = new ArrayList<>();
        ArrayList<RescueIncident> highIncidents = new ArrayList<>();
        ArrayList<RescueIncident> mediumIncidents = new ArrayList<>();
        ArrayList<RescueIncident> lowIncidents = new ArrayList<>();

        //This for loop wil loop through the list and add them to each list according to thier priority level
        for (RescueIncident current : incidents) {
            switch (current.getPriorityLevel()) {
                case PriorityLevel.CRITICAL :
                    criticalIncidents.add(current);
                case PriorityLevel.HIGH :
                    highIncidents.add(current);
                case PriorityLevel.MEDIUM :
                    mediumIncidents.add(current);
                case PriorityLevel.LOW :
                    lowIncidents.add(current);
            }
        }

        //Combined the list into a single list
        ArrayList<RescueIncident> sortedIncidents = new ArrayList<>(criticalIncidents);
        sortedIncidents.addAll(highIncidents);
        sortedIncidents.addAll(mediumIncidents);
        sortedIncidents.addAll(lowIncidents);

        return sortedIncidents;
    }


}
