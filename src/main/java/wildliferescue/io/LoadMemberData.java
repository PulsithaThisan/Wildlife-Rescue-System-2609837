package wildliferescue.io;

//Import relavent classes and codes
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.MemberLoadingException;
import wildliferescue.model.TeamMember;
import wildliferescue.service.MemberManager;

public class LoadMemberData {

    //This method will allow to load the 4 CSV files when starting the system
    public MemberManager loadMemberCSV () throws IOException, MemberLoadingException{

        //Initialize the path, buffered reader and data list
        String path = "urban_wildlife_rescue_system/data/members.csv";
        BufferedReader br = new BufferedReader(new FileReader (path));
        ArrayList<String> data = new ArrayList<>();

        //Read line by line of the CSV file
        String line;
        while ((line = br.readLine()) != null) {
            data.add(line);
        }
        br.close();

        //Create a empty member manager if there are no records
        if (data.isEmpty()) {
            MemberManager memberManager = new MemberManager();
            return memberManager;
        }

        //If there are records read the data and create a member manager with the exisiting members
        Map<String, TeamMember> members = new HashMap<>();
        for (String currentLine : data) {
            String [] fields = currentLine.split(",");

            //Skip the header row
            if (currentLine.equals(data.get(0))) { continue; }

            //Create an exception if it is an empty record
            if (fields.length != 5 || fields[0].isBlank() || fields[1].isBlank() || fields[2].isBlank()
                || fields[3].isBlank() || fields[4].isBlank()) {
                throw new MemberLoadingException ("Member CSV file contains an empty record(s)");
            }

            //Seperate each attribute
            String name = fields[0].trim();
            String phone = fields[1].trim();
            String email = fields[2].trim();
            String ID = fields[3].trim();
            String role = fields[4].trim();

            //Check each fields are invalid
            if ((((!isAlpha(name) || !isPhoneValid(phone)) || !isEmailValid(email)) || !ID.matches("SM-\\d{4}")) || !isAlpha(role)) {
                throw new MemberLoadingException ("The row (%s) contains invalid values".formatted(data.indexOf(currentLine) + 1));
            } 

            //Check if it is a duplicate ID
            if (members.containsKey(ID)) {
                throw new MemberLoadingException ("Member (%s) is a duplicate ID".formatted(ID));
            }

            //If the values are valid create the member object
            TeamMember member = new TeamMember(name, phone, email, ID, role);
            members.put(ID, member);
        }

        //Finding the highest ID within the map
        int maxIDVal = 0;
        for (String currentId : members.keySet()) {
            int currentNum = Integer.parseInt(currentId.substring(3));
                if (currentNum > maxIDVal) {
                    maxIDVal = currentNum;
                }
        }

        //Create the new member manager for the system and return it
        MemberManager memberManager = new MemberManager(members,maxIDVal);
        return memberManager;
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
