package wildliferescue.model.enums;

import java.util.ArrayList;
import java.util.List;

//Defining an ENUM for equipment type
public enum EquipmentType {
    CLIMBING("climbing"),
    CARRIER("handling"),
    NET("capture"),
    TRAP("trapping"),
    PROTECTIVE_GEAR("hazard handling"),
    FIRST_AID("first aid"),
    WATER_RESCUE("water rescue"),
    LIGHTING("night rescue");

    //Initialize skill value
    private final String skill;

    //Constructor for the skill
    EquipmentType(String skill) { this.skill = skill; }

    //Getter for a single skill
    public String getSkill() { return skill; }

    //This method is used to validate a skill
    public static boolean isValidSkill(String skill) {
        for (EquipmentType type : values()) {
            if (type.skill.equals(skill)) return true;
        }
        return false;
    }

    //This method is used to get all the valid skills
    public static List<String> getAllSkills() {
        List<String> all = new ArrayList<>();
        for (EquipmentType type : values()) all.add(type.skill);
        return all;
    }
}
