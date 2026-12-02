package wildliferescue.model.enums;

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

    private final String skill;

    EquipmentType(String skill) { this.skill = skill; }

    public String getSkill() { return skill; }
}
