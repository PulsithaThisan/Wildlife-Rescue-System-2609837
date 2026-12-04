package wildliferescue.service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import wildliferescue.exception.CoordinatorNotFoundException;
import wildliferescue.exception.InvalidCoordinatorInformationException;
import wildliferescue.exception.SaveCoordinatorException;
import wildliferescue.exception.UnableToEditCoordinatorException;
import wildliferescue.exception.UnableToRemoveCoordinatorException;
import wildliferescue.io.SaveCoordinatorData;
import wildliferescue.model.RescueCoordinator;

public class CoordinatorManager {

    //Initializing the varaibles
    private final Map<String, RescueCoordinator> coordinators;
    private final IdGenerator id;
    private final SaveCoordinatorData saveCoordinatorData;

    //This will act as a constructor for coordinator manager if no records are added previously
    public CoordinatorManager () {
        this(Path.of("data/coordinators.csv"));
    }

    public CoordinatorManager(Path savePath) {
        this(new HashMap<>(), 0, savePath);
    }

    //This will act as a constructor for coordinator manager if records are added previously
    public CoordinatorManager (Map<String, RescueCoordinator> coordinators, int value) {
        this(coordinators, value, Path.of("data/coordinators.csv"));
    }

    public CoordinatorManager(Map<String, RescueCoordinator> coordinators, int value, Path savePath) {
        this.coordinators = coordinators;
        this.id = new IdGenerator ("SC", value);
        saveCoordinatorData = new SaveCoordinatorData(savePath);
    }

    //This method will allow users to add coordinator into the system
    public RescueCoordinator addCoordinator (String name, String phone, String email) throws InvalidCoordinatorInformationException, SaveCoordinatorException {
        ArrayList <String> errors = new ArrayList<>();

        name = name.trim();
        phone = phone.trim();
        email = email.trim();

        //Check if the values are valid
        if (name == null || name.isBlank() || !isAlpha(name)) {
            errors.add("Name is required and must contain only letters");
        }
        if (phone == null || phone.isBlank() || !isPhoneValid(phone)) {
            errors.add("Phone number is required and with a valid format (Eg - 07XXXXXXXX)");
        }
        if (email == null || email.isBlank() || !isEmailValid(email)) {
            errors.add("Email must be provided and requires a valid format (Eg - example@xxx.xx)");
        }

        if (!errors.isEmpty()) {
            throw new InvalidCoordinatorInformationException (String.join("\n", errors));
        }

        //Get the next valid coordinator id
        String ID = id.nextId();

        //Create the new coordinator object and add it to the hash map
        RescueCoordinator coordinator = new RescueCoordinator(name, phone, email, ID);
        coordinators.put(ID, coordinator);

        //Save the newly added coordinator
        saveCoordinatorData.saveCoordinator(getAllCoordinators().values());

        return coordinator;
    }

    //This method will return all the currently registerd coordinators
    public Map<String, RescueCoordinator> getAllCoordinators () { return Collections.unmodifiableMap(coordinators); }

    //This method will search a coordinator from the registered coordinator list and throw a exception if the coordinator is not found
    public RescueCoordinator searchRescueCoordinator (String searchCoordinatorID) throws CoordinatorNotFoundException {
        //Condition to avoid blank or null crashes
        if (searchCoordinatorID == null || searchCoordinatorID.isBlank()) {
            throw new CoordinatorNotFoundException ("Coordinator ID is required");
        }

        //Clean the coordinator ID before passing the value
        searchCoordinatorID = searchCoordinatorID.trim().toUpperCase();

        //This will obtain the rescue coordinator and create an exception if the coordinator is invalid
        RescueCoordinator coordinator = coordinators.get(searchCoordinatorID);
        if (coordinator == null) {
            throw new CoordinatorNotFoundException ("No coordinator was found with the staff ID - " + searchCoordinatorID);
        }

        return coordinator;
    }

    //This method will allow the user to edit the coordinator details
    public RescueCoordinator editCoordinator (String coordinatorID, String value, int attribute) throws CoordinatorNotFoundException, UnableToEditCoordinatorException, SaveCoordinatorException{
        //Search for the team coordinator 
        RescueCoordinator coordinator = searchRescueCoordinator(coordinatorID);

        //Checks if the entered value is valid
        if (value == null || value.isBlank()) {
            throw new UnableToEditCoordinatorException ("Update value is required"); 
        }

        //Check validity according to the selected attribute
        boolean isValid = switch (attribute) {
            case 1 -> isAlpha(value);
            case 2 -> isPhoneValid(value);
            case 3 -> isEmailValid(value);
            default -> false;
        };

        //Check if validity check is passed
        if (!isValid) {
            throw new UnableToEditCoordinatorException ("The entered value is invalid please enter a valid value");
        }

        //Edit the current coordinator with the new attribute value
        value = value.trim();
        switch (attribute) {
            case 1 -> coordinator.setName(value);
            case 2 -> coordinator.setPhone(value);
            case 3 -> coordinator.setEmail(value);
        }

        //Save the newly added coordinator
        saveCoordinatorData.saveCoordinator(getAllCoordinators().values());
        
        return coordinator;
    }

    //This method will allow the user to remove a coordinator from the coordinator list
    public RescueCoordinator removeCoordinator (String coordinatorID, String currentCoordinatorID) throws CoordinatorNotFoundException, UnableToRemoveCoordinatorException, SaveCoordinatorException {
        //Check if the coordinator is registered
        RescueCoordinator coordinator = searchRescueCoordinator(coordinatorID);

        //Checks if the current logged in coordinator is being removed
        if (coordinator.getStaffID().equals(currentCoordinatorID)) {
            throw new UnableToRemoveCoordinatorException ("The logged in coordinator can not be removed");
        }

        //Remove the coordinator from the registered list 
        coordinators.remove(coordinator.getStaffID());

        //Save the newly added coordinator
        saveCoordinatorData.saveCoordinator(getAllCoordinators().values());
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
