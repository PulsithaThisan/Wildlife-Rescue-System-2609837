package wildliferescue.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.InvlaidCoordinatorInformationException;
import wildliferescue.model.RescueCoordinator;

public class CoordinatorManager {

    //Initializing the varaibles
    private final Map<String, RescueCoordinator> coordinators;
    private final IdGenerator id;

    //This will act as a constructor for member manager if no records are added previously
    public CoordinatorManager () {
        coordinators = new HashMap<>();
        this.id = new IdGenerator ("STAFF-C", 0);
    }

    //This method will allow users to add members into the system
    public RescueCoordinator addCoordinator (String name, String phone, String email) throws InvlaidCoordinatorInformationException {
        ArrayList <String> errors = new ArrayList<>();

        //Check if the values are valid
        if (name == null || name.isBlank() || !isAlpha(name)) {
            errors.add("Name is required");
        }
        if (phone == null || phone.isBlank() || !isPhoneValid(phone)) {
            errors.add("Phone number is required and with a valid format (Eg - 07XXXXXXXX)");
        }
        if (email == null || email.isBlank() || !isEmailValid(email)) {
            errors.add("Email must be provided and requires a valid format (Eg - example@xxx.xx)");
        }

        if (!errors.isEmpty()) {
            throw new InvlaidCoordinatorInformationException (String.join("\n", errors));
        }

        //Get the next valid member id
        String ID = id.nextId();

        //Create the new member object and add it to the hash map
        RescueCoordinator coordinator = new RescueCoordinator(name, phone, email, ID);
        coordinators.put(ID, coordinator);

        return coordinator;
    }

    //Helper method which is used to validate email format
    private boolean isEmailValid (String email) {
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    //Helper method which is used to validate phone number format
    private boolean isPhoneValid (String phone) {
        return phone.matches("^07[01245678]\\d{7}$");
    }

    //Helper method which is used to validate text
    private boolean isAlpha (String text) {
        return text.matches("[a-zA-Z\\s]+");
    }

}
