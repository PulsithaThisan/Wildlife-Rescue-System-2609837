package wildliferescue.service;

//Importing the relavent packages and codes
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.EquipmentNotFoundException;
import wildliferescue.exception.InvalidEquipmentInformationException;
import wildliferescue.exception.SaveEquipmentException;
import wildliferescue.exception.SaveTeamException;
import wildliferescue.exception.UnableToEditTeamException;
import wildliferescue.io.SaveEquipmentData;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.enums.EquipmentType;

public class EquipmentManager {

    //Initializing the varaibles
    private final Map<String, Equipment> equipments;
    private final IdGenerator id;
    private final SaveEquipmentData saveEquipmentData;

    //This constructor is used if no equipments are previously added
    public EquipmentManager () {
        this(Path.of("data/equipment.csv"));
    }

    public EquipmentManager(Path savePath) {
        this(new HashMap<>(), 0, savePath);
    }

    //This constructor is used if equipments are previously added
    public EquipmentManager (Map<String, Equipment> equipments, int value) {
        this(equipments, value, Path.of("data/equipment.csv"));
    }

    public EquipmentManager(Map<String, Equipment> equipments, int value, Path savePath) {
        this.equipments = equipments;
        this.id = new IdGenerator("E", value);
        saveEquipmentData = new SaveEquipmentData(savePath);
    }

    //This method will allow the user to add an equipment
    public Equipment addEquipment (String name, String model, EquipmentType type) throws InvalidEquipmentInformationException, SaveEquipmentException{
        //This array list stores all the errors
        ArrayList<String> errors = new ArrayList<>();

        //Check if the values are valid
        if (name == null || name.isBlank()) {
            errors.add("Name is required");
        }
        if (model == null || model.isBlank()) {
            errors.add("Model is required");
        }
        if (type == null) {
            errors.add("Equipment type is required");
        }

        //If any errors are detected throw an exception
        if (!errors.isEmpty()) {
            throw new InvalidEquipmentInformationException (String.join("\n", errors));
        }   

        //Create the object and obtain the next ID value
        String ID = id.nextId();
        Equipment equipment = new Equipment(ID, name, model, type);

        //Add the equipment to the map and return the newly added equipment
        equipments.put(ID, equipment);

        //Save equipments to the CSV file
        saveEquipmentData.saveEquipment(getAllEquipment().values());
        return equipment;
    }

    //This method will allow the user to obtain all the currently registered equipment
    public Map<String, Equipment> getAllEquipment () { return Collections.unmodifiableMap(equipments); }

    //This method will allow a user to search for an equipment
    public Equipment searchEquipment (String searchEquipmentId) throws EquipmentNotFoundException{
        //Check if the search ID is provided
        if (searchEquipmentId == null || searchEquipmentId.isBlank()) {
            throw new EquipmentNotFoundException ("Equipment ID is required");
        }

        //Clean the ID before searching the map
        searchEquipmentId = searchEquipmentId.trim().toUpperCase();

        //This will obtain the equipmetn and create an exception if the equipment is invalid
        Equipment equipment = equipments.get(searchEquipmentId);
        if (equipment == null) {
            throw new EquipmentNotFoundException ("Equipment with the ID (%s) was not found".formatted(searchEquipmentId));
        }

        return equipment;
    }

    //This method will allow the user to remove an equipment from the equipment list
    public synchronized Equipment removeEquipment (String equipmentID, TeamManager teamManager) throws UnableToEditTeamException, EquipmentNotFoundException, SaveEquipmentException, SaveTeamException{
        //Search for a valid equipment id
        Equipment equipment = searchEquipment(equipmentID);

        //Check if the selected equipment is within a team if so remove it from the team
        for (RescueTeam current : teamManager.getAllTeams()) {
            if (current.findEquipment(equipment) != null) {
                current.removeEquipment(equipment);

                //Save the updated team to the CSV file
                teamManager.saveAll();
                break;
            }
        }

        //Remove the equipment from the registered list 
        equipments.remove(equipment.getEquipmentId());

        //Save equipments to the CSV file
        saveEquipmentData.saveEquipment(getAllEquipment().values());
        return equipment;
    }

}