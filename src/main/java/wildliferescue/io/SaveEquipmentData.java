package wildliferescue.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;

import wildliferescue.exception.SaveEquipmentException;
import wildliferescue.model.Equipment;

public class SaveEquipmentData {

    private final Path path;

    public SaveEquipmentData() {
        this(Path.of("data/equipment.csv"));
    }

    public SaveEquipmentData(Path path) {
        this.path = path;
    }

    //Rewrites the whole equipment file using the current equipments
    public synchronized void saveEquipment(Collection<Equipment> equipments) throws SaveEquipmentException {
        //Write to a temporary file first so a failed save cannot damage the real file
        Path temp = Path.of(path + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(temp)) {
            //The header must match the one the loader skips
            bw.write("id,name,model,type");
            bw.newLine();

            for (Equipment i : equipments) {
                bw.write(toCsvRow(i));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SaveEquipmentException("Equipment file cannot be saved: " + e.getMessage());
        }

        //Replace the old file only after the new one was written completely
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SaveEquipmentException("Equipment file cannot be saved: " + e.getMessage());
        }
    }

    //Builds one CSV row in the same column order the loader reads
    private String toCsvRow(Equipment i) {
        return String.join("," ,
                i.getEquipmentId(),
                i.getName(),
                i.getModel(),
                i.getType().name());           
    }
}
