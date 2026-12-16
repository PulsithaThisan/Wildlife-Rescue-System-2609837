package wildliferescue.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import wildliferescue.exception.IncidentLoadingException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.exception.UnableToCategorizePriorityException;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.PriorityClassifier;
import wildliferescue.service.TeamManager;

public class LoadIncidentData {

    private final Path path;

    public LoadIncidentData() {
        this(Path.of("data/incidents.csv"));
    }

    public LoadIncidentData(Path path) {
        this.path = path;
    }

    public IncidentManager loadIncidentCSV (TeamManager teamManager) throws IOException, IncidentLoadingException {
        //Initialize the path, buffered reader and max id
        Map<String, RescueIncident> incidents = new ConcurrentHashMap<>();
        int maxidNum = 0;

        //If there are records read the data and create a incident manager with the exisiting incident
        try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {
            //Skip the header row
            br.readLine(); 

            String line;
            int rowNum = 1;

            //Read line by line of the CSV file
            while ((line = br.readLine()) != null) {
                rowNum++;

                //Skip if the record is blank
                if (line.isBlank()) { continue; }

                //Split the fields and allow empty fields
                String[] fields = line.split(",", -1);
                if (fields.length != 16) {
                    throw new IncidentLoadingException(
                        "Row %d: expected 16 fields but found %d".formatted(rowNum, fields.length));
                }

                //Seperate each attribute
                String id = fields[0].trim();
                String animal = fields[1].trim().toUpperCase();
                String condition = fields[2].trim().toUpperCase();
                String location = fields[3].trim();
                String risk = fields[4].trim().toUpperCase();
                String noOfAnimals = fields[5].trim();
                String isImmediateDanger = fields[6].trim();
                String requirements = fields[7].trim();
                String status = fields[8].trim().toUpperCase();
                String priorityLevel = fields[9].trim().toUpperCase();
                String priorityScore = fields[10].trim();
                String assignedTeamID = fields[11].trim();
                String reporterName = fields[12].trim();
                String reporterPhone = fields[13].trim();
                String reporterEmail = fields[14].trim();
                String reporterIsStaff = fields[15].trim();

                //Obtain the values with ENUMS and validate them
                AnimalType formatAnimal = null;
                AnimalCondition formatCondition = null;
                RiskLevel formatRisk = null;
                IncidentStatus formatStatus = null;
                PriorityLevel formatLevel = null;
                try {
                    formatAnimal = AnimalType.valueOf(animal);
                    formatCondition = AnimalCondition.valueOf(condition);
                    formatRisk = RiskLevel.valueOf(risk);
                    formatStatus = IncidentStatus.valueOf(status);
                    formatLevel = PriorityLevel.valueOf(priorityLevel);
                } catch (IllegalArgumentException | NullPointerException e) {
                    throw new IncidentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Validate the string values which are strings
                if (!isIDValid(id) || !isAlpha(reporterName) || !isEmailValid(reporterEmail)
                        || !isPhoneValid(reporterPhone) || location.isBlank()) {
                    throw new IncidentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                assignedTeamID = (assignedTeamID.isBlank()) ? null : assignedTeamID;
                if (assignedTeamID != null && !isTeamValid(assignedTeamID)) {
                    throw new IncidentLoadingException(
                        "Row %d: invalid team ID '%s' (expected TEAM-0001 format)".formatted(rowNum, assignedTeamID));
                }

                //Check if the team exsist within the registered teams
                //Only assigned incidents need a live team, completed or canceled incidents are kept as history even if the team was removed
                if (assignedTeamID != null && formatStatus == IncidentStatus.ASSIGNED) {
                    try {
                        teamManager.searchTeam(assignedTeamID);
                    } catch (TeamNotFoundException e) {
                        throw new IncidentLoadingException(
                            "Row %d: team %s does not exist".formatted(rowNum, assignedTeamID));
                    }
                }

                //Check if the status and team id matches to valid states
                if (formatStatus == IncidentStatus.PENDING_ASSIGNMENT && assignedTeamID != null) {
                    throw new IncidentLoadingException(
                        "Row %d: a pending incident cannot have a team".formatted(rowNum));
                }
                if (formatStatus != IncidentStatus.PENDING_ASSIGNMENT
                        && formatStatus != IncidentStatus.CANCELED && assignedTeamID == null) {
                    throw new IncidentLoadingException(
                        "Row %d: a %s incident must have a team".formatted(rowNum, formatStatus));
                }

                //Validate the integer values
                int formatNoOfAnimals = 0;
                int formatPriorityScore = 0;
                try {
                    formatNoOfAnimals = Integer.parseInt(noOfAnimals);
                    formatPriorityScore = Integer.parseInt(priorityScore);
                } catch (NumberFormatException e){
                    throw new IncidentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Added validation checks to see if the numerical values are in range
                if (formatNoOfAnimals < 1) {
                    throw new IncidentLoadingException(
                        "Row %d: number of animals must be at least 1 (found %d)".formatted(rowNum, formatNoOfAnimals));
                }
                if (formatPriorityScore < 0 || formatPriorityScore > 100) {
                    throw new IncidentLoadingException(
                        "Row %d: priority score must be 0-100 (found %d)".formatted(rowNum, formatPriorityScore));
                }
                //Check the stored level against the same cut-offs the priority classifier uses
                PriorityLevel expectedLevel;
                try {
                    expectedLevel = new PriorityClassifier().categorizeScore(formatPriorityScore);
                } catch (UnableToCategorizePriorityException e) {
                    throw new IncidentLoadingException(
                        "Row %d: %s".formatted(rowNum, e.getMessage()));
                }
                if (expectedLevel != formatLevel) {
                    throw new IncidentLoadingException(
                        "Row %d: priority level %s doesn't match score %d".formatted(rowNum, formatLevel, formatPriorityScore));
                }

                //Validate boolean values
                boolean formatImmediateDanger = false;
                boolean formatIsStaff = false;
                try {
                    formatImmediateDanger = parseStrictBoolean(isImmediateDanger);
                    formatIsStaff = parseStrictBoolean(reporterIsStaff);
                } catch (IllegalArgumentException e) {
                    throw new IncidentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Derive the requirements field
                Set<EquipmentType> formattedRequirements = null;
                if (!requirements.isBlank()) {
                    formattedRequirements = new HashSet<>();
                    String [] splitRequirements = requirements.split(";");
                    for (String currentRequirement : splitRequirements) {
                        EquipmentType formatRequirement;
                        try {
                            formatRequirement = EquipmentType.valueOf(currentRequirement.trim().toUpperCase());
                            formattedRequirements.add(formatRequirement);
                        } catch (IllegalArgumentException | NullPointerException e) {
                            throw new IncidentLoadingException(
                                "Row %d contains invalid values".formatted(rowNum));
                        }
                    }
                }

                //Create the reporter object and the incident
                Reporter reporter = new Reporter(reporterName, reporterPhone, reporterEmail,formatIsStaff);
                RescueIncident incident = new RescueIncident(id, formatAnimal, formatCondition, location, formatRisk, formatNoOfAnimals, 
                                            formatImmediateDanger, formattedRequirements, reporter, formatStatus, formatPriorityScore,
                                            formatLevel, assignedTeamID);

                //Check if it is a duplicate ID
                if (incidents.containsKey(id)) {
                    throw new IncidentLoadingException(
                        "Row %d: member %s is a duplicate ID".formatted(rowNum, id));
                }

                //Add the records to the incident map
                incidents.put(id, incident);
                maxidNum = Math.max(maxidNum, Integer.parseInt(id.substring(2)));
            }
        }

        //Create the manager and return it
        IncidentManager incidentManager = new IncidentManager(teamManager, incidents, maxidNum, path);
        return incidentManager;
    }

    //Helper method used to validate the used incident ID
    private boolean isIDValid (String id) {
        return (id.matches("I-\\d{4}"));
    }

    //Helper method used to validate the used team ID
    private boolean isTeamValid (String id) {
        return (id.matches("TEAM-\\d{4}"));
    }

    //Helper method which is used to validate email format
    private boolean isEmailValid (String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    //Helper method which is used to validate phone number format
    private boolean isPhoneValid (String phone) {
        return phone.matches("^07[01245678]\\d{7}$");
    }

    //Helper method which is used to validate text
    private boolean isAlpha (String text) {
        return text.matches("[a-zA-Z\\s]+");
    }

    //Helper method to validate boolean values and parse them
    private boolean parseStrictBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) { return true; }
        if ("false".equalsIgnoreCase(value)) { return false; }
        throw new IllegalArgumentException();
    }

}
