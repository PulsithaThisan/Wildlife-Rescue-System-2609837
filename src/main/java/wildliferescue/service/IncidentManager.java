package wildliferescue.service;

//Importing relavent codes and libraries
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import wildliferescue.exception.InvalidIncidentInformationException;
import wildliferescue.exception.MissingLocationException;
import wildliferescue.exception.UnableToCalculatePriorityException;
import wildliferescue.exception.UnableToCategorizePriorityException;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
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

}
