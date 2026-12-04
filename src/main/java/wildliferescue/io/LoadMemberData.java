package wildliferescue.io;

//Import relavent classes and codes
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.MemberLoadingException;
import wildliferescue.model.TeamMember;
import wildliferescue.service.MemberManager;

public class LoadMemberData {

    private final Path path;

    public LoadMemberData() {
        this(Path.of("urban_wildlife_rescue_system/data/members.csv"));
    }

    LoadMemberData(Path path) {
        this.path = path;
    }

    //This method will allow to load the member CSV file when starting the systems
    public MemberManager loadMemberCSV() throws IOException, MemberLoadingException {
        //Initialize the path, buffered reader and max id
        Map<String, TeamMember> members = new HashMap<>();
        int maxIdNum = 0;

        //If there are records read the data and create a member manager with the exisiting members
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
                if (fields.length != 5) {
                    throw new MemberLoadingException(
                        "Row %d: expected 5 fields but found %d".formatted(rowNum, fields.length));
                }

                //Seperate each attribute
                String name  = fields[0].trim();
                String phone = fields[1].trim();
                String email = fields[2].trim();
                String id    = fields[3].trim();
                String role  = fields[4].trim();

                //Check each fields are invalid
                if (!isAlpha(name) || !isPhoneValid(phone) || !isEmailValid(email)
                        || !id.matches("SM-\\d{4}") || !isAlpha(role)) {
                    throw new MemberLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Check if it is a duplicate ID
                if (members.containsKey(id)) {
                    throw new MemberLoadingException(
                        "Row %d: member %s is a duplicate ID".formatted(rowNum, id));
                }

                //If the values are valid create the member object
                members.put(id, new TeamMember(name, phone, email, id, role));
                maxIdNum = Math.max(maxIdNum, Integer.parseInt(id.substring(3)));
            }
        }

        //Create the member manager and return the new object
        return new MemberManager(members, maxIdNum);
    }

    //Helper method which is used to validate text
    private boolean isAlpha (String text) {
        return text.matches("[a-zA-Z\\s]+");
    }

    //Helper method which is used to validate phone number format
    private boolean isPhoneValid (String phone) {
        return phone.matches("^07[01245678]\\d{7}$");
    }

    //Helper method which is used to validate email format
    private boolean isEmailValid (String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

}
