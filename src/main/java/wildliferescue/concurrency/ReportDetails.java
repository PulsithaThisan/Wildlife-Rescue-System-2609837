package wildliferescue.concurrency;

//Importing the relavent codes and libraries
import java.util.Set;

import wildliferescue.model.Reporter;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.RiskLevel;

//A record holds the details of one incoming report
//Records are immutable, so one can be passed safely between threads
public record ReportDetails(AnimalType animal, AnimalCondition condition, String location,
        RiskLevel risk, int noOfAnimals, boolean immediateDanger,
        Set<EquipmentType> equipment, Reporter reporter) {}