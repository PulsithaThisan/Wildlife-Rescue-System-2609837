package wildliferescue.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;

import wildliferescue.exception.SaveMemberException;
import wildliferescue.model.TeamMember;

public class SaveMemberData {

    private final Path path;

    public SaveMemberData() {
        this(Path.of("data/members.csv"));
    }

    public SaveMemberData(Path path) {
        this.path = path;
    }

    //Rewrites the whole member file using the current members
    public synchronized void saveMember(Collection<TeamMember> members) throws SaveMemberException {
        //Write to a temporary file first so a failed save cannot damage the real file
        Path temp = Path.of(path + ".tmp");

        try (BufferedWriter bw = Files.newBufferedWriter(temp)) {
            //The header must match the one the loader skips
            bw.write("name,phone,email,id,role");
            bw.newLine();

            for (TeamMember i : members) {
                bw.write(toCsvRow(i));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new SaveMemberException("Member file cannot be saved: " + e.getMessage());
        }

        //Replace the old file only after the new one was written completely
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new SaveMemberException("Member file cannot be saved: " + e.getMessage());
        }
    }

    //Builds one CSV row in the same column order the loader reads
    private String toCsvRow(TeamMember i) {
        return String.join(",",
                i.getName(),
                i.getPhone(),
                i.getEmail(),
                i.getStaffID(),
                i.getRole());
    }

}
