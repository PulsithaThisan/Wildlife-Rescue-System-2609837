package wildliferescue.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import wildliferescue.exception.IncidentLoadingException;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.TeamManager;

public class LoadIncidentData {

    public IncidentManager loadIncidentData (TeamManager teamManager) throws IOException, IncidentLoadingException {
        //Initialize the path, buffered reader and max id
        String path = "urban_wildlife_rescue_system/data/incidents.csv";
        Map<String, RescueIncident> incidents = new ConcurrentHashMap<>();
        int maxidNum = 0;

        //If there are records read the data and create a equipment manager with the exisiting equipments
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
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
                String condition = fields[2].trim();
                String location = fields[3].trim();
                String risk = fields[4].trim();
                String noOfAnimals = fields[5].trim();
                String isImmediateDanger = fields[6].trim();
                String requirements = fields[7].trim();
                String status = fields[8].trim();
                String priorityLevel = fields[9].trim();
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
                if (!isIDValid(id) || !isTeamValid(assignedTeamID) || isAlpha(reporterName) || isEmailValid(reporterEmail)
                        || isPhoneValid(reporterPhone) || location.isBlank()) {
                    throw new IncidentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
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
                        EquipmentType formatRequirement = null;
                        try {
                            formatRequirement = EquipmentType.valueOf(currentRequirement);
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

                //Add the records to the incident map
                incidents.put(id, incident);
                maxidNum = Math.max(maxidNum, Integer.parseInt(id.substring(2)));
            }
        }

        //Create the manager and return it
        IncidentManager incidentManager = new IncidentManager(teamManager, incidents, maxidNum);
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

    private boolean parseStrictBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) { return true; }
        if ("false".equalsIgnoreCase(value)) { return false; }
        throw new IllegalArgumentException();
    }

}
