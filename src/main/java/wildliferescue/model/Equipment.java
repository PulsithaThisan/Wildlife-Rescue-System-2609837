package wildliferescue.model;

import wildliferescue.model.enums.EquipmentType;
public class Equipment {

    //Define the variables
    private final String equipmentID;
    private final String name;
    private final String model;
    private final EquipmentType type;

    //Define the constructor
    public Equipment (String equipmentID, String name, String model, EquipmentType type) {
        this.equipmentID = equipmentID;
        this.name = name;
        this.model = model;
        this.type = type;
    }

    //Getters and setters
    public String getEquipmentId () { return this.equipmentID; }
    public String getName () { return this.name; }
    public String getModel () { return this.model; }
    public EquipmentType getType () { return this.type; }

}
