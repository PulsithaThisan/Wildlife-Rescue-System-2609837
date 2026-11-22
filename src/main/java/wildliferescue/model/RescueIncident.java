package wildliferescue.model;

//Importing all relavent libraries
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import wildliferescue.exception.MissingLocationException;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

public class RescueIncident {
    
    //Defining the class variables and initializing them
    private final String incidentID;
    private final Animal animal;
    private final AnimalCondition condition;
    private final String location;
    private final RiskLevel risk;
    private final int noOfAnimals;
    private final boolean isImmediateDanger;
    private final Set<EquipmentType> requiredEquipment;
    private final Reporter reporter;
    private IncidentStatus status;
    private PriorityLevel priorityLevel;
    private int priorityScore;

    //Construtor for the rescue incident class
    public RescueIncident(String incidentID, Animal animal, AnimalCondition condition, String location, RiskLevel risk,
            int noOfAnimals, boolean isImmediateDanger, Set<EquipmentType> requiredEquipment, Reporter reporter) throws MissingLocationException{

        //Added a conditon to precheck if location is valid
        if (location == null || location.isBlank()) {
            throw new MissingLocationException ("Location is required");
        }

        this.incidentID = incidentID;
        this.animal = animal;
        this.condition = condition;
        this.location = location.trim();
        this.risk = risk;
        this.noOfAnimals = noOfAnimals;
        this.isImmediateDanger = isImmediateDanger;
        this.requiredEquipment = new HashSet<>(requiredEquipment);
        this.reporter = reporter;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;    
    }

    //Getters and setters
    public IncidentStatus getStatus() { return this.status; }
    public int getPriorityScore() { return this.priorityScore; }
    public PriorityLevel getPriorityLevel() { return this.priorityLevel; }
    public String getIncidentID() { return this.incidentID; }
    public Animal getAnimal() { return this.animal; }
    public AnimalCondition getCondition() { return this.condition; }
    public String getLocation() { return this.location; }
    public RiskLevel getRisk() { return this.risk; }
    public int getNoOfAnimals() { return this.noOfAnimals; }
    public boolean getImmediateDanger() { return this.isImmediateDanger; }
    public Set<EquipmentType> getRequiredEquipment() { return Collections.unmodifiableSet(requiredEquipment); }
    public Reporter getReporter() { return this.reporter; }
    public void setStatus(IncidentStatus status) { this.status = status; }
    public void setPriorityLevel(PriorityLevel priorityLevel) { this.priorityLevel = priorityLevel; }
    public void setPriorityScore(int priorityScore) { this.priorityScore = priorityScore; }

}
