package wildliferescue.io;

//Import relavent classes and codes
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.EquipmentLoadingException;
import wildliferescue.model.Equipment;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.service.EquipmentManager;

public class LoadEquipmentData {

    private final Path path;

    public LoadEquipmentData() {
        this(Path.of("urban_wildlife_rescue_system/data/equipment.csv"));
    }

    LoadEquipmentData(Path path) {
        this.path = path;
    }

    //This method will allow to load the equipment CSV file when starting the systems
    public EquipmentManager loadEquipmentManager() throws IOException, EquipmentLoadingException {
        //Initialize the path, buffered reader and max id
        Map<String, Equipment> equipments = new HashMap<>();
        int maxidNum = 0;

        //If there are records read the data and create a equipment manager with the exisiting equipments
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
                if (fields.length != 4) {
                    throw new EquipmentLoadingException(
                        "Row %d: expected 4 fields but found %d".formatted(rowNum, fields.length));
                }

                //Seperate each attribute
                String id = fields[0].trim();
                String name = fields[1].trim();
                String model = fields[2].trim();
                String type = fields[3].trim().toUpperCase();

                //Check each fields are invalid
                if ((name.isBlank()) || (model.isBlank()) || !id.matches("E-\\d{4}")) {
                    throw new EquipmentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Conver the type into a equipment type attribute and if conversion fails display invalid values
                EquipmentType convertedType = null;
                try {
                    convertedType= EquipmentType.valueOf(type);
                } catch (IllegalArgumentException | NullPointerException e) {
                    throw new EquipmentLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Check if it is a duplicate id
                if (equipments.containsKey(id)) {
                    throw new EquipmentLoadingException(
                        "Row %d: equipment %s is a duplicate id".formatted(rowNum, id));
                }

                //If the values are valid create the equipment object
                equipments.put(id, new Equipment(id, name, model, convertedType));
                maxidNum = Math.max(maxidNum, Integer.parseInt(id.substring(2)));
            }
        }

        //Create the equipment manager and return the new object
        return new EquipmentManager(equipments, maxidNum);
    }
}
