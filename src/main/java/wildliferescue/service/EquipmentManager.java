package wildliferescue.service;

//Importing the relavent packages and codes
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.InvalidEquipmentInformationException;
import wildliferescue.model.Equipment;
import wildliferescue.model.enums.EquipmentType;

public class EquipmentManager {

    //Initializing the varaibles
    private final Map<String, Equipment> equipments;
    private final IdGenerator id;

    //This method is used if no equipments are previously added
    public EquipmentManager () {
        equipments = new HashMap<>();
        this.id = new IdGenerator("E", 0);
    }

    //This method will allow the user to add an equipment
    public Equipment addeEquipment (String name, String model, EquipmentType type) throws InvalidEquipmentInformationException{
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
        Equipment equipment = new Equipment(name, model, type);
        String ID = id.nextId();

        //Add the equipment to the map and return the newly added equipment
        equipments.put(ID, equipment);
        return equipment;
    }

    //This method will allow the user to obtain all the currently registered equipment
    public Map<String, Equipment> getAllEquipment () { return Collections.unmodifiableMap(equipments); }

    //This method will allow a user to search for an equipment
    public Equipment searchEquipment (String searchID) {
        
    }

    

}
