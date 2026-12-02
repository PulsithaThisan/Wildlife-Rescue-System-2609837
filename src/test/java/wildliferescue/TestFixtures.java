package wildliferescue;

import java.util.List;
import java.util.Set;

import wildliferescue.exception.InvalidTeamInformationException;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;

public final class TestFixtures {

    private TestFixtures() {}

    public static TeamMember member(String id) {
        return new TeamMember("Alex Rescue", "0712345678", "alex@example.com", id, "Handler");
    }

    public static Equipment equipment(String id, EquipmentType type) {
        return new Equipment(id, type.name(), "Model-" + id, type);
    }

    public static RescueTeam team(String id, int capacity, Set<AnimalType> animals, Set<String> skills,
            Set<Equipment> equipment) throws InvalidTeamInformationException {
        return new RescueTeam(id, List.of(member(id + "-MEMBER")), animals, skills, equipment, capacity);
    }
}
