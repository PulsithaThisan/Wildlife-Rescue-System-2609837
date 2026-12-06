package wildliferescue.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.stream.Collectors;

import wildliferescue.exception.SaveTeamException;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;

public class SaveTeamData {

    private final Path path;

    public SaveTeamData() {
        this(Path.of("data/teams.csv"));
    }

    public SaveTeamData(Path path) {
        this.path = path;
    }

    //Rewrites the whole teams file using the current teams
    public synchronized void saveTeams(Collection<RescueTeam> teams) throws SaveTeamException {
        //Write to a temporary file first so a failed save cannot damage the real file
        Path temp = Path.of(path + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(temp)) {
            //The header must match the one the loader skips
            bw.write("id,members,animalCategories,skills,equipment,activeIncidentIds,status,maxIncidents");
            bw.newLine();

            for (RescueTeam team : teams) {
                bw.write(toCsvRow(team));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SaveTeamException("Teams file cannot be saved: " + e.getMessage());
        }

        //Replace the old file only after the new one was written completely
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SaveTeamException("Teams file cannot be saved: " + e.getMessage());
        }
    }

    //Builds one CSV row in the same column order the loader reads
    private String toCsvRow(RescueTeam team) {
        String members = team.getMembers().stream()
                .map(TeamMember::getStaffID)
                .sorted()
                .collect(Collectors.joining(";"));

        String animalCategories = team.getAnimalCategories().stream()
                .map(Enum::name)
                .sorted()
                .collect(Collectors.joining(";"));

        String skills = team.getSkills().stream()
                .sorted()
                .collect(Collectors.joining(";"));

        String equipment = team.getEquipment().stream()
                .map(Equipment::getEquipmentId)
                .sorted()
                .collect(Collectors.joining(";"));

        //Keep the order the incidents were assigned in
        String activeIncidents = team.getActiveIncidents().stream()
                .sorted()
                .collect(Collectors.joining(";"));

        return String.join(",",
                team.getTeamID(),
                members,
                animalCategories,
                skills,
                equipment,
                activeIncidents,
                team.getStatus().name(),
                String.valueOf(team.getMaxNoSimulIncidents()));
    }
}