package wildliferescue.io;

//Import relavent classes and codes
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import wildliferescue.exception.EquipmentNotFoundException;
import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.exception.MemberNotFoundException;
import wildliferescue.exception.TeamLoadingException;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.TeamStatus;
import wildliferescue.service.EquipmentManager;
import wildliferescue.service.MemberManager;
import wildliferescue.service.TeamManager;

public class LoadTeamData {

    private final Path path;

    public LoadTeamData() {
        this(Path.of("data/teams.csv"));
    }

    public LoadTeamData(Path path) {
        this.path = path;
    }

    public TeamManager LoadTeamData (MemberManager memberManager, EquipmentManager equipmentManager) throws IOException, 
                                                            TeamLoadingException, InvalidTeamInformationException {
        //Initialize the path, buffered reader and max id
        Map<String, RescueTeam> teams = new HashMap<>();
        int maxidNum = 0;

        //If there are records read the data and create a team manager with the exisiting teams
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
                if (fields.length != 8) {
                    throw new TeamLoadingException(
                        "Row %d: expected 8 fields but found %d".formatted(rowNum, fields.length));
                }

                //Seperate each attribute
                String id = fields[0].trim();
                String members = fields[1].trim();
                String animalCategories = fields[2].trim().toUpperCase();
                String skills = fields[3].trim();
                String equipment = fields[4].trim();
                String activeIncidentsIds = fields[5].trim();
                String status = fields[6].trim();
                String maxNoSimulIncidents = fields[7].trim();

                //Validate if the ID is valid
                if (!isIDValid(id)) {
                    throw new TeamLoadingException ("Row %d contains invalid values".formatted(rowNum));
                }

                //Obtian all the member objects using the saved member ids
                String [] memberIds = members.split(";");
                List<TeamMember> memberObjList = new ArrayList<>();
                for (String current : memberIds) {
                    try {
                        TeamMember search = memberManager.searchMember(current);
                        memberObjList.add(search);
                    } catch (MemberNotFoundException e) {
                        throw new TeamLoadingException ("Row %d contains invalid values".formatted(rowNum));
                    }
                }

                //Obtain all the animal categories from the saved list
                String [] animalCategoriesSplit = animalCategories.split(";");
                Set<AnimalType> animalCategorSet = new HashSet<>();
                for (String animal : animalCategoriesSplit) {
                    AnimalType formatAnimalCategory = null;
                    try {
                        formatAnimalCategory = AnimalType.valueOf(animal);
                        animalCategorSet.add(formatAnimalCategory);
                    } catch (IllegalArgumentException | NullPointerException e) {
                        throw new TeamLoadingException(
                            "Row %d contains invalid values".formatted(rowNum));
                    }
                }

                //Obtain all the skills from the saved list
                String [] skillsSplit = skills.split(";");
                Set<String> cleanSkills = new HashSet<>();
                for (String s : skillsSplit) {
                    String clean = (s == null) ? "" : s.trim().toLowerCase();
                    if (EquipmentType.isValidSkill(clean)) {
                        cleanSkills.add(clean);
                    } else {
                        throw new TeamLoadingException("Row %d contains invalid values".formatted(rowNum));
                    }
                }

                //Obtian all the equipment objects using the saved equipment ids
                Set<Equipment> equipmentListObj = new HashSet<>();
                if (!equipment.isBlank()) {
                    for (String current : equipment.split(";")) {
                        try {
                            Equipment search = equipmentManager.searchEquipment(current);
                            equipmentListObj.add(search);
                        } catch (EquipmentNotFoundException e) {
                            throw new TeamLoadingException ("Row %d contains invalid values".formatted(rowNum));
                        }
                    }
                }
                
                //Obtain all the active incidents from the given string
                List<String> acitveIncidentList = new ArrayList<>();
                if (!activeIncidentsIds.isBlank()) {
                    acitveIncidentList.addAll(Arrays.asList(activeIncidentsIds.split(";")));
                }

                //Validate the team status and derive the status value
                TeamStatus formatStatus = null;
                try {
                    formatStatus = TeamStatus.valueOf(status);
                } catch (IllegalArgumentException | NullPointerException e) {
                    throw new TeamLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Cover the maximum number of simulatenous incidents into a number
                int formatMaxSimul = 0;
                try {
                    formatMaxSimul = Integer.parseInt(maxNoSimulIncidents);
                } catch (NumberFormatException e) {
                    throw new TeamLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Check if the maximum number of simulataneous incidents are valid
                if (formatMaxSimul < 1) {
                    throw new TeamLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Check if it is a duplicate ID
                if (teams.containsKey(id)) {
                    throw new TeamLoadingException(
                        "Row %d: member %s is a duplicate ID".formatted(rowNum, id));
                }

                //Create the team object and add it to the map
                RescueTeam team = new RescueTeam(id, memberObjList, animalCategorSet, cleanSkills, equipmentListObj,
                        formatMaxSimul, acitveIncidentList, formatStatus);
                teams.put(id, team);
                maxidNum = Math.max(maxidNum, Integer.parseInt(id.substring(5)));
            }
            
            //Create the team manager object
            TeamManager teamManager = new TeamManager(teams, maxidNum, path);
            return teamManager;
        }
    }

    //Helper method used to validate the used team ID
    private boolean isIDValid (String id) {
        return (id.matches("TEAM-\\d{4}"));
    }
}
