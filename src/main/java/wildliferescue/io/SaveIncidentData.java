package wildliferescue.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.stream.Collectors;

import wildliferescue.exception.SaveIncidentException;
import wildliferescue.model.RescueIncident;

public class SaveIncidentData {

    private final Path path;

    public SaveIncidentData() {
        this(Path.of("data/incidents.csv"));
    }

    public SaveIncidentData(Path path) {
        this.path = path;
    }

    //Rewrites the whole incident file using the current incidents
    public synchronized void saveIncidents(Collection<RescueIncident> incidents) throws SaveIncidentException {
        //Write to a temporary file first so a failed save cannot damage the real file
        Path temp = Path.of(path + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(temp)) {
            //The header must match the one the loader skips
            bw.write("id,animal,condition,location,risk,numberOfAnimals,immediateDanger,requirements,"
                   + "status,priorityLevel,priorityScore,assignedTeamId,reporterName,reporterPhone,"
                   + "reporterEmail,reporterIsStaff");
            bw.newLine();

            for (RescueIncident i : incidents) {
                bw.write(toCsvRow(i));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SaveIncidentException("Incident file cannot be saved: " + e.getMessage());
        }

        //Replace the old file only after the new one was written completely
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SaveIncidentException("Incident file cannot be saved: " + e.getMessage());
        }
    }

    //Builds one CSV row in the same column order the loader reads
    private String toCsvRow(RescueIncident i) {
        String requirements = i.getRequiredEquipment().stream()
                .map(Enum::name)
                .sorted()
                .collect(Collectors.joining(";"));
        String teamId = (i.getRescueTeam() == null) ? "" : i.getRescueTeam();

        return String.join(",",
                i.getIncidentID(),
                i.getAnimal().name(),
                i.getCondition().name(),
                i.getLocation(),
                i.getRisk().name(),
                String.valueOf(i.getNoOfAnimals()),
                String.valueOf(i.getImmediateDanger()),
                requirements,
                i.getStatus().name(),
                i.getPriorityLevel().name(),
                String.valueOf(i.getPriorityScore()),
                teamId,
                i.getReporter().getName(),
                i.getReporter().getPhone(),
                i.getReporter().getEmail(),
                String.valueOf(i.getReporter().getIsStaff()));
    }
}