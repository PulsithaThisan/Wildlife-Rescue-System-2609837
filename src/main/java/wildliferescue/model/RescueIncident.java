package wildliferescue.model;

//Importing all relavent libraries
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

public final class RescueIncident {
    
    //Defining the class variables and initializing them
    private final String incidentID;
    private final AnimalType animal;
    private final AnimalCondition condition;
    private final String location;
    private final RiskLevel risk;
    private final int noOfAnimals;
    private final boolean isImmediateDanger;
    private final Set<EquipmentType> requirements;
    private final Reporter reporter;
    private IncidentStatus status;
    private PriorityLevel priorityLevel;
    private int priorityScore;
    private String assignedTeamID;
    private final Set<String> requiredSkills;

    //Construtor for the rescue incident class
    public RescueIncident(String incidentID, AnimalType animal, AnimalCondition condition, String location, RiskLevel risk,
            int noOfAnimals, boolean isImmediateDanger, Set<EquipmentType> requirements, Reporter reporter) {

        this.incidentID = incidentID;
        this.animal = animal;
        this.condition = condition;
        this.location = location.trim();
        this.risk = risk;
        this.noOfAnimals = noOfAnimals;
        this.isImmediateDanger = isImmediateDanger;
        this.requirements = (requirements == null) ? new HashSet<>() : new HashSet<> (requirements);
        this.reporter = reporter;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;    
        this.assignedTeamID = null;
        this.requiredSkills = deriveSkills();
    }

    //Construtor for the rescue incident class when loading from exsisting records
    public RescueIncident(String incidentID, AnimalType animal, AnimalCondition condition, String location, RiskLevel risk,
            int noOfAnimals, boolean isImmediateDanger, Set<EquipmentType> requirements, Reporter reporter, IncidentStatus status
            ,int priorityScore, PriorityLevel priorityLevel, String assignedTeamID) {

        this.incidentID = incidentID;
        this.animal = animal;
        this.condition = condition;
        this.location = location.trim();
        this.risk = risk;
        this.noOfAnimals = noOfAnimals;
        this.isImmediateDanger = isImmediateDanger;
        this.requirements = (requirements == null) ? new HashSet<>() : new HashSet<>(requirements);
        this.reporter = reporter;
        this.status = status;    
        this.assignedTeamID = assignedTeamID;
        this.requiredSkills = deriveSkills();
        this.priorityLevel = priorityLevel;
        this.priorityScore = priorityScore;
    }

    //Getters and setters
    public IncidentStatus getStatus() { return this.status; }
    public int getPriorityScore() { return this.priorityScore; }
    public PriorityLevel getPriorityLevel() { return this.priorityLevel; }
    public String getIncidentID() { return this.incidentID; }
    public AnimalType getAnimal() { return this.animal; }
    public AnimalCondition getCondition() { return this.condition; }
    public String getLocation() { return this.location; }
    public RiskLevel getRisk() { return this.risk; }
    public int getNoOfAnimals() { return this.noOfAnimals; }
    public boolean getImmediateDanger() { return this.isImmediateDanger; }
    public Set<EquipmentType> getRequiredEquipment() { return Collections.unmodifiableSet(requirements); }
    public Reporter getReporter() { return this.reporter; }
    public String getRescueTeam () { return this.assignedTeamID; }
    public Set<String> getRequiredSkills () { return Collections.unmodifiableSet(requiredSkills); }
    public void setStatus(IncidentStatus status) { this.status = status; }
    public void setTeamAssigned (String rescueTeam) { this.assignedTeamID = rescueTeam; }
    public void setPriority(PriorityLevel priorityLevel, int priorityScore) { 
        this.priorityLevel = priorityLevel; 
        this.priorityScore = priorityScore;
    }

    //This method will derive the required skills into the incident
    public Set<String> deriveSkills () {
        Set<String> skills = new HashSet<>();
        for (EquipmentType current : requirements) {
            skills.add(current.getSkill().toLowerCase());
        }
        return skills;
    }

}
