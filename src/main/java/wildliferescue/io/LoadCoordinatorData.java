package wildliferescue.io;

//Import relavent classes and codes
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.CoordinatorLoadingException;
import wildliferescue.model.RescueCoordinator;
import wildliferescue.service.CoordinatorManager;

public class LoadCoordinatorData {

    private final Path path;

    public LoadCoordinatorData() {
        this(Path.of("data/coordinators.csv"));
    }

    public LoadCoordinatorData(Path path) {
        this.path = path;
    }

    //This method will allow to load the member CSV file when starting the systems
    public CoordinatorManager LoadCoordinatorData() throws IOException, CoordinatorLoadingException {
        //Initialize the path, buffered reader and max id
        Map<String, RescueCoordinator> coordinators = new HashMap<>();
        int maxIdNum = 0;

        //If there are records read the data and create a coordinator manager with the exisiting coordinators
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
                    throw new CoordinatorLoadingException(
                        "Row %d: expected 4 fields but found %d".formatted(rowNum, fields.length));
                }

                //Seperate each attribute
                String name  = fields[0].trim();
                String phone = fields[1].trim();
                String email = fields[2].trim();
                String id    = fields[3].trim();

                //Check each fields are invalid
                if (!isAlpha(name) || !isPhoneValid(phone) || !isEmailValid(email)
                        || !id.matches("SC-\\d{4}")) {
                    throw new CoordinatorLoadingException(
                        "Row %d contains invalid values".formatted(rowNum));
                }

                //Check if it is a duplicate ID
                if (coordinators.containsKey(id)) {
                    throw new CoordinatorLoadingException(
                        "Row %d: member %s is a duplicate ID".formatted(rowNum, id));
                }

                //If the values are valid create the member object
                coordinators.put(id, new RescueCoordinator(name, phone, email, id));
                maxIdNum = Math.max(maxIdNum, Integer.parseInt(id.substring(3)));
            }
        }

        //Create the member manager and return the new object
        return new CoordinatorManager(coordinators, maxIdNum, path);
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
