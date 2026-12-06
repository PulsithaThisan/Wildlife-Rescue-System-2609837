package wildliferescue.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;

import wildliferescue.exception.SaveCoordinatorException;
import wildliferescue.model.RescueCoordinator;

public class SaveCoordinatorData {

    private final Path path;

    public SaveCoordinatorData() {
        this(Path.of("data/coordinators.csv"));
    }

    public SaveCoordinatorData(Path path) {
        this.path = path;
    }

    //Rewrites the whole coordinator file using the current coordinators
    public synchronized void saveCoordinator(Collection<RescueCoordinator> coordinators) throws SaveCoordinatorException {
        //Write to a temporary file first so a failed save cannot damage the real file
        Path temp = Path.of(path + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(temp)) {
            //The header must match the one the loader skips
            bw.write("name,phone,email,id");
            bw.newLine();

            for (RescueCoordinator i : coordinators) {
                bw.write(toCsvRow(i));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SaveCoordinatorException("Coordinator file cannot be saved: " + e.getMessage());
        }

        //Replace the old file only after the new one was written completely
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SaveCoordinatorException("Coordinator file cannot be saved: " + e.getMessage());
        }
    }

    //Builds one CSV row in the same column order the loader reads
    private String toCsvRow(RescueCoordinator i) {
        return String.join(",",
                i.getName(),
                i.getPhone(),
                i.getEmail(),
                i.getStaffID());
    }
}
