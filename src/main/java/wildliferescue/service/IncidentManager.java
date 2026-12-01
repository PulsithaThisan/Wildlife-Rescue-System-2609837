package wildliferescue.service;

//Importing relavent codes and libraries
import java.util.Set;

import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.exception.MissingLocationException;

public class IncidentManager {

    public RescueIncident reportIncident (String incidentID, AnimalType animal, AnimalCondition condition, String location, RiskLevel risk,
            int noOfAnimals, boolean isImmediateDanger, Set<EquipmentType> requirements, Reporter reporter) throws MissingLocationException {
        if ()
    }

}
